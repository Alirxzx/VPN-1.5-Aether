package com.cluvexstudio.aetherandroid

import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.cluvexstudio.aetherandroid.core.AetherProtocol
import com.cluvexstudio.aetherandroid.core.AetherRuntimeState
import com.cluvexstudio.aetherandroid.core.AetherVpnService
import com.cluvexstudio.aetherandroid.core.RouteDiscoveryConfig
import com.cluvexstudio.aetherandroid.core.RouteDiscoveryManager
import com.cluvexstudio.aetherandroid.core.VpnPreferences
import com.cluvexstudio.aetherandroid.core.VpnState
import com.cluvexstudio.aetherandroid.data.AppDatabase
import com.cluvexstudio.aetherandroid.data.DataUsageRepository
import com.cluvexstudio.aetherandroid.ui.AetherAppScreen
import com.cluvexstudio.aetherandroid.ui.MyApplicationTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var preferences: VpnPreferences
    private lateinit var discoveryManager: RouteDiscoveryManager
    private lateinit var dataUsageRepository: DataUsageRepository

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            startVpnServiceInternal()
        } else {
            AetherRuntimeState.addLog("VPN Permission denied by user.")
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            AetherRuntimeState.addLog("Notification permission not granted.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = VpnPreferences(this)
        val db = AppDatabase.getDatabase(applicationContext)
        dataUsageRepository = DataUsageRepository(db.dataUsageDao())
        lifecycleScope.launch {
            dataUsageRepository.seedSampleDataIfEmpty()
        }

        AetherRuntimeState.updateBypassedAppPackages(preferences.bypassedAppPackages)
        AetherRuntimeState.updateAutoSelectEnabled(preferences.autoSelectProtocolEnabled)
        AetherRuntimeState.updateNetworkLockEnabled(preferences.networkLockEnabled)

        discoveryManager = RouteDiscoveryManager(
            preferences = preferences,
            config = RouteDiscoveryConfig(
                autoDiscoverOnForeground = preferences.autoDiscoverOnForeground,
                autoApplyBestRoute = preferences.autoApplyBestRoute
            )
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        // Add lifecycle observer for app-foreground discovery trigger
        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                if (preferences.autoDiscoverOnForeground) {
                    performRouteDiscovery(isManual = false)
                }
            }
        })

        setContent {
            MyApplicationTheme {
                AetherAppScreen(
                    onToggleVpn = { toggleVpnState() },
                    onTriggerDiscovery = { performRouteDiscovery(isManual = true) },
                    preferences = preferences,
                    dataUsageRepository = dataUsageRepository
                )
            }
        }
    }

    private fun toggleVpnState() {
        val currentState = AetherRuntimeState.vpnState.value
        if (currentState == VpnState.CONNECTED || currentState == VpnState.CONNECTING || currentState == VpnState.RECOVERING) {
            val intent = Intent(this, AetherVpnService::class.java).apply {
                action = AetherVpnService.ACTION_DISCONNECT
            }
            startService(intent)
        } else {
            val prepareIntent = VpnService.prepare(this)
            if (prepareIntent != null) {
                vpnPermissionLauncher.launch(prepareIntent)
            } else {
                startVpnServiceInternal()
            }
        }
    }

    private fun startVpnServiceInternal() {
        val intent = Intent(this, AetherVpnService::class.java).apply {
            action = AetherVpnService.ACTION_CONNECT
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun performRouteDiscovery(isManual: Boolean) {
        AetherRuntimeState.updateDiscovering(true)
        val candidates = discoveryManager.discoverRoutes(isManualRefresh = isManual)
        val suggestion = discoveryManager.getBestRouteSuggestion(candidates)
        AetherRuntimeState.updateRouteCandidates(candidates, suggestion)
        AetherRuntimeState.updateDiscovering(false)

        if (suggestion != null && discoveryManager.shouldAutoApplySuggestion(AetherRuntimeState.vpnState.value)) {
            preferences.selectedProtocol = suggestion.suggestedRoute.protocol
            if (suggestion.suggestedRoute.transport != null) {
                preferences.selectedMasqueTransport = suggestion.suggestedRoute.transport
            }
            AetherRuntimeState.updateProtocol(
                suggestion.suggestedRoute.protocol,
                suggestion.suggestedRoute.transport ?: com.cluvexstudio.aetherandroid.core.MasqueTransport.HTTP_3
            )
            AetherRuntimeState.addLog("Auto-applied best route suggestion: ${suggestion.suggestedRoute.name}")
        }
    }
}
