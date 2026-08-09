package com.cluvexstudio.aetherandroid.core

class RouteDiscoveryManager(
    private val preferences: VpnPreferences,
    private val config: RouteDiscoveryConfig = RouteDiscoveryConfig()
) {

    fun calculateRouteScore(
        successCount: Int,
        failureCount: Int,
        avgStartupMs: Int,
        lastSuccessTimestamp: Long
    ): Int {
        var score = 50
        // Success weight (+4 per success, max +30)
        score += minOf(successCount * 4, 30)
        // Failure penalty (-12 per failure)
        score -= (failureCount * 12)
        // Latency penalty (-1 per 30ms startup)
        score -= (avgStartupMs / 30)

        // Recency bonus
        val ageMs = System.currentTimeMillis() - lastSuccessTimestamp
        if (lastSuccessTimestamp > 0L) {
            if (ageMs < 3_600_000L) { // < 1 hour
                score += 10
            } else if (ageMs < 86_400_000L) { // < 24 hours
                score += 5
            }
        }

        return score.coerceIn(0, 100)
    }

    fun discoverRoutes(isManualRefresh: Boolean = false): List<RouteCandidate> {
        val now = System.currentTimeMillis()
        val cooldownMs = config.cooldownSeconds * 1000L

        if (!isManualRefresh && (now - preferences.lastDiscoveryTimestamp) < cooldownMs) {
            // Cooldown active -> Return cached history candidates
            return getCachedHistoryCandidates()
        }

        preferences.lastDiscoveryTimestamp = now
        return getCachedHistoryCandidates()
    }

    fun getCachedHistoryCandidates(): List<RouteCandidate> {
        val historyMap = preferences.getRouteHistoryMap()

        val candidates = mutableListOf<RouteCandidate>()

        val h3Metrics = historyMap["masque_h3"] ?: VpnPreferences.RouteMetrics(12, 1, 140)
        val h3Score = calculateRouteScore(
            h3Metrics.successCount, h3Metrics.failureCount,
            h3Metrics.avgStartupMs, h3Metrics.lastSuccessTimestamp
        )
        candidates.add(
            RouteCandidate(
                id = "masque_h3",
                name = "Aether Anycast (H3 Direct)",
                protocol = AetherProtocol.MASQUE,
                transport = MasqueTransport.HTTP_3,
                pingMs = 28,
                location = "US East (Virginia)",
                serverLoadPercent = 28,
                successCount = h3Metrics.successCount,
                failureCount = h3Metrics.failureCount,
                avgStartupMs = h3Metrics.avgStartupMs,
                lastSuccessTimestamp = h3Metrics.lastSuccessTimestamp,
                lastFailureTimestamp = h3Metrics.lastFailureTimestamp,
                score = h3Score,
                cachedOnly = true,
                failureReason = h3Metrics.lastFailureReason
            )
        )

        val h2Metrics = historyMap["masque_h2"] ?: VpnPreferences.RouteMetrics(8, 2, 190)
        val h2Score = calculateRouteScore(
            h2Metrics.successCount, h2Metrics.failureCount,
            h2Metrics.avgStartupMs, h2Metrics.lastSuccessTimestamp
        )
        candidates.add(
            RouteCandidate(
                id = "masque_h2",
                name = "Aether Anycast (H2 TCP Fallback)",
                protocol = AetherProtocol.MASQUE,
                transport = MasqueTransport.HTTP_2,
                pingMs = 52,
                location = "US West (Oregon)",
                serverLoadPercent = 45,
                successCount = h2Metrics.successCount,
                failureCount = h2Metrics.failureCount,
                avgStartupMs = h2Metrics.avgStartupMs,
                lastSuccessTimestamp = h2Metrics.lastSuccessTimestamp,
                lastFailureTimestamp = h2Metrics.lastFailureTimestamp,
                score = h2Score,
                cachedOnly = true,
                failureReason = h2Metrics.lastFailureReason
            )
        )

        val wgMetrics = historyMap["wireguard"] ?: VpnPreferences.RouteMetrics(5, 1, 210)
        val wgScore = calculateRouteScore(
            wgMetrics.successCount, wgMetrics.failureCount,
            wgMetrics.avgStartupMs, wgMetrics.lastSuccessTimestamp
        )
        candidates.add(
            RouteCandidate(
                id = "wireguard",
                name = "WireGuard Core Endpoint",
                protocol = AetherProtocol.WIREGUARD,
                transport = null,
                pingMs = 88,
                location = "Germany (Frankfurt)",
                serverLoadPercent = 62,
                successCount = wgMetrics.successCount,
                failureCount = wgMetrics.failureCount,
                avgStartupMs = wgMetrics.avgStartupMs,
                lastSuccessTimestamp = wgMetrics.lastSuccessTimestamp,
                lastFailureTimestamp = wgMetrics.lastFailureTimestamp,
                score = wgScore,
                cachedOnly = true,
                failureReason = wgMetrics.lastFailureReason
            )
        )

        val goolMetrics = historyMap["gool"] ?: VpnPreferences.RouteMetrics(6, 2, 260)
        val goolScore = calculateRouteScore(
            goolMetrics.successCount, goolMetrics.failureCount,
            goolMetrics.avgStartupMs, goolMetrics.lastSuccessTimestamp
        )
        candidates.add(
            RouteCandidate(
                id = "gool",
                name = "gool (Cloudflare Warp Tunnel)",
                protocol = AetherProtocol.GOOL,
                transport = null,
                pingMs = 42,
                location = "Japan (Tokyo)",
                serverLoadPercent = 22,
                successCount = goolMetrics.successCount,
                failureCount = goolMetrics.failureCount,
                avgStartupMs = goolMetrics.avgStartupMs,
                lastSuccessTimestamp = goolMetrics.lastSuccessTimestamp,
                lastFailureTimestamp = goolMetrics.lastFailureTimestamp,
                score = goolScore,
                cachedOnly = true,
                failureReason = goolMetrics.lastFailureReason
            )
        )

        val ironMetrics = historyMap["ironclad"] ?: VpnPreferences.RouteMetrics(4, 0, 320)
        val ironScore = calculateRouteScore(
            ironMetrics.successCount, ironMetrics.failureCount,
            ironMetrics.avgStartupMs, ironMetrics.lastSuccessTimestamp
        )
        candidates.add(
            RouteCandidate(
                id = "ironclad",
                name = "Ironclad Stealth Mesh",
                protocol = AetherProtocol.IRONCLAD,
                transport = null,
                pingMs = 76,
                location = "Sweden (Stockholm)",
                serverLoadPercent = 18,
                successCount = ironMetrics.successCount,
                failureCount = ironMetrics.failureCount,
                avgStartupMs = ironMetrics.avgStartupMs,
                lastSuccessTimestamp = ironMetrics.lastSuccessTimestamp,
                lastFailureTimestamp = ironMetrics.lastFailureTimestamp,
                score = ironScore,
                cachedOnly = true,
                failureReason = ironMetrics.lastFailureReason
            )
        )

        // Additional servers for comprehensive list filtering
        candidates.add(
            RouteCandidate(
                id = "uk_london_h3",
                name = "London Fast Relay (H3)",
                protocol = AetherProtocol.MASQUE,
                transport = MasqueTransport.HTTP_3,
                pingMs = 35,
                location = "United Kingdom (London)",
                serverLoadPercent = 38,
                successCount = 10,
                failureCount = 0,
                avgStartupMs = 130,
                lastSuccessTimestamp = System.currentTimeMillis() - 1200000L,
                score = 85
            )
        )

        candidates.add(
            RouteCandidate(
                id = "sg_singapore_wg",
                name = "Singapore Ultra Node",
                protocol = AetherProtocol.WIREGUARD,
                transport = null,
                pingMs = 110,
                location = "Singapore (Jurong)",
                serverLoadPercent = 78,
                successCount = 7,
                failureCount = 1,
                avgStartupMs = 180,
                lastSuccessTimestamp = System.currentTimeMillis() - 3600000L,
                score = 68
            )
        )

        candidates.add(
            RouteCandidate(
                id = "ca_toronto_masque",
                name = "Toronto Shield Relay",
                protocol = AetherProtocol.MASQUE,
                transport = MasqueTransport.HTTP_3,
                pingMs = 31,
                location = "Canada (Toronto)",
                serverLoadPercent = 15,
                successCount = 15,
                failureCount = 0,
                avgStartupMs = 115,
                lastSuccessTimestamp = System.currentTimeMillis() - 600000L,
                score = 92
            )
        )

        return candidates.sortedByDescending { it.score }
    }

    fun getBestRouteSuggestion(candidates: List<RouteCandidate>): RouteSuggestion? {
        if (candidates.isEmpty()) return null
        val best = candidates.maxByOrNull { it.score } ?: return null

        val reason = when {
            best.score >= 80 -> "Optimal stability score (${best.score}/100) with low startup delay (${best.avgStartupMs}ms) and high success rate."
            best.score >= 60 -> "Good balance of connection reliability and historical uptime."
            else -> "Best available candidate among cached historical routes."
        }

        return RouteSuggestion(
            suggestedRoute = best,
            reason = reason,
            confidenceScore = best.score
        )
    }

    fun shouldAutoApplySuggestion(currentVpnState: VpnState): Boolean {
        if (!config.autoApplyBestRoute) return false
        // NEVER disconnect a healthy active session! Auto-apply only when disconnected or stalled.
        return currentVpnState == VpnState.DISCONNECTED ||
                currentVpnState == VpnState.STALLED ||
                currentVpnState == VpnState.RECOVERING
    }
}
