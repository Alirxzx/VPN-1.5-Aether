package com.cluvexstudio.aetherandroid.core

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class VpnPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("aether_vpn_prefs", Context.MODE_PRIVATE)

    var selectedProtocol: AetherProtocol
        get() {
            val name = prefs.getString("selected_protocol", AetherProtocol.MASQUE.name)
            return try {
                AetherProtocol.valueOf(name ?: AetherProtocol.MASQUE.name)
            } catch (e: Exception) {
                AetherProtocol.MASQUE
            }
        }
        set(value) {
            prefs.edit().putString("selected_protocol", value.name).apply()
        }

    var selectedMasqueTransport: MasqueTransport
        get() {
            val name = prefs.getString("selected_masque_transport", MasqueTransport.HTTP_3.name)
            return try {
                MasqueTransport.valueOf(name ?: MasqueTransport.HTTP_3.name)
            } catch (e: Exception) {
                MasqueTransport.HTTP_3
            }
        }
        set(value) {
            prefs.edit().putString("selected_masque_transport", value.name).apply()
        }

    var idleSwitchEnabled: Boolean
        get() = prefs.getBoolean("idle_route_switch_enabled", true)
        set(value) {
            prefs.edit().putBoolean("idle_route_switch_enabled", value).apply()
        }

    var persistentConnectionEnabled: Boolean
        get() = prefs.getBoolean("persistent_connection_enabled", true)
        set(value) {
            prefs.edit().putBoolean("persistent_connection_enabled", value).apply()
        }

    var networkLockEnabled: Boolean
        get() = prefs.getBoolean("network_lock_enabled", true)
        set(value) {
            prefs.edit().putBoolean("network_lock_enabled", value).apply()
        }

    var autoSelectProtocolEnabled: Boolean
        get() = prefs.getBoolean("auto_select_protocol_enabled", false)
        set(value) {
            prefs.edit().putBoolean("auto_select_protocol_enabled", value).apply()
        }

    var forceMasqueSwitchEnabled: Boolean
        get() = prefs.getBoolean("force_idle_switch_enabled", false)
        set(value) {
            prefs.edit().putBoolean("force_idle_switch_enabled", value).apply()
        }

    var idleNoTrafficSeconds: Int
        get() = prefs.getInt("idle_no_traffic_seconds", 30)
        set(value) {
            prefs.edit().putInt("idle_no_traffic_seconds", value).apply()
        }

    var autoDiscoverOnForeground: Boolean
        get() = prefs.getBoolean("auto_discover_on_foreground", true)
        set(value) {
            prefs.edit().putBoolean("auto_discover_on_foreground", value).apply()
        }

    var autoApplyBestRoute: Boolean
        get() = prefs.getBoolean("auto_apply_best_route", false)
        set(value) {
            prefs.edit().putBoolean("auto_apply_best_route", value).apply()
        }

    var bypassedAppPackages: Set<String>
        get() = prefs.getStringSet("bypassed_app_packages", defaultBypassedPackages()) ?: defaultBypassedPackages()
        set(value) {
            prefs.edit().putStringSet("bypassed_app_packages", value).apply()
        }

    private fun defaultBypassedPackages(): Set<String> {
        return setOf(
            "com.netflix.mediaclient",
            "com.spotify.music",
            "com.paypal.android.p2pmobile"
        )
    }

    var lastDiscoveryTimestamp: Long
        get() = prefs.getLong("last_discovery_timestamp", 0L)
        set(value) {
            prefs.edit().putLong("last_discovery_timestamp", value).apply()
        }

    var lastForcedSwitchTimestamp: Long
        get() = prefs.getLong("last_forced_switch_timestamp", 0L)
        set(value) {
            prefs.edit().putLong("last_forced_switch_timestamp", value).apply()
        }

    fun recordRouteSuccess(routeId: String, startupMs: Int) {
        val history = getRouteHistoryMap().toMutableMap()
        val current = history[routeId] ?: RouteMetrics()
        val newSuccess = current.successCount + 1
        val newAvgStartup = if (current.avgStartupMs == 0) startupMs else (current.avgStartupMs + startupMs) / 2
        history[routeId] = current.copy(
            successCount = newSuccess,
            avgStartupMs = newAvgStartup,
            lastSuccessTimestamp = System.currentTimeMillis()
        )
        saveRouteHistoryMap(history)
    }

    fun recordRouteFailure(routeId: String, reason: String? = null) {
        val history = getRouteHistoryMap().toMutableMap()
        val current = history[routeId] ?: RouteMetrics()
        history[routeId] = current.copy(
            failureCount = current.failureCount + 1,
            lastFailureTimestamp = System.currentTimeMillis(),
            lastFailureReason = reason
        )
        saveRouteHistoryMap(history)
    }

    fun getRouteHistoryMap(): Map<String, RouteMetrics> {
        val jsonStr = prefs.getString("route_history_json", null) ?: return defaultInitialHistory()
        return try {
            val json = JSONObject(jsonStr)
            val map = mutableMapOf<String, RouteMetrics>()
            json.keys().forEach { key ->
                val obj = json.getJSONObject(key)
                map[key] = RouteMetrics(
                    successCount = obj.optInt("successCount", 0),
                    failureCount = obj.optInt("failureCount", 0),
                    avgStartupMs = obj.optInt("avgStartupMs", 180),
                    lastSuccessTimestamp = obj.optLong("lastSuccessTimestamp", 0L),
                    lastFailureTimestamp = obj.optLong("lastFailureTimestamp", 0L),
                    lastFailureReason = obj.optString("lastFailureReason", null)
                )
            }
            if (map.isEmpty()) defaultInitialHistory() else map
        } catch (e: Exception) {
            defaultInitialHistory()
        }
    }

    private fun saveRouteHistoryMap(map: Map<String, RouteMetrics>) {
        val json = JSONObject()
        map.forEach { (key, metrics) ->
            val obj = JSONObject().apply {
                put("successCount", metrics.successCount)
                put("failureCount", metrics.failureCount)
                put("avgStartupMs", metrics.avgStartupMs)
                put("lastSuccessTimestamp", metrics.lastSuccessTimestamp)
                put("lastFailureTimestamp", metrics.lastFailureTimestamp)
                if (metrics.lastFailureReason != null) {
                    put("lastFailureReason", metrics.lastFailureReason)
                }
            }
            json.put(key, obj)
        }
        prefs.edit().putString("route_history_json", json.toString()).apply()
    }

    private fun defaultInitialHistory(): Map<String, RouteMetrics> {
        val now = System.currentTimeMillis()
        return mapOf(
            "masque_h3" to RouteMetrics(successCount = 12, failureCount = 1, avgStartupMs = 140, lastSuccessTimestamp = now - 300000),
            "masque_h2" to RouteMetrics(successCount = 8, failureCount = 2, avgStartupMs = 190, lastSuccessTimestamp = now - 600000),
            "wireguard" to RouteMetrics(successCount = 5, failureCount = 1, avgStartupMs = 210, lastSuccessTimestamp = now - 1200000),
            "gool" to RouteMetrics(successCount = 6, failureCount = 2, avgStartupMs = 260, lastSuccessTimestamp = now - 1800000),
            "ironclad" to RouteMetrics(successCount = 4, failureCount = 0, avgStartupMs = 320, lastSuccessTimestamp = now - 2400000)
        )
    }

    data class RouteMetrics(
        val successCount: Int = 0,
        val failureCount: Int = 0,
        val avgStartupMs: Int = 180,
        val lastSuccessTimestamp: Long = 0L,
        val lastFailureTimestamp: Long = 0L,
        val lastFailureReason: String? = null
    )
}
