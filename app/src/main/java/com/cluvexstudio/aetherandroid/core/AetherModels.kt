package com.cluvexstudio.aetherandroid.core

enum class AetherProtocol(val displayName: String) {
    MASQUE("MASQUE (HTTP/3 & HTTP/2)"),
    WIREGUARD("WireGuard"),
    GOOL("gool (Cloudflare Warp)"),
    IRONCLAD("Ironclad Anti-Censorship")
}

enum class MasqueTransport(val displayName: String) {
    HTTP_3("HTTP/3 (QUIC)"),
    HTTP_2("HTTP/2 (TCP)")
}

enum class VpnState(val label: String) {
    DISCONNECTED("Disconnected"),
    CONNECTING("Connecting..."),
    CONNECTED("Connected (Tunnel Active)"),
    RECOVERING("Recovering Route..."),
    STALLED("Connection Stalled"),
    NETWORK_LOCKED("Network Lock Engaged (Traffic Blocked)"),
    DISCONNECTING("Disconnecting...")
}

data class RouteCandidate(
    val id: String,
    val name: String,
    val protocol: AetherProtocol,
    val transport: MasqueTransport?,
    val pingMs: Int,
    val location: String = "Global",
    val serverLoadPercent: Int = 30,
    val successCount: Int = 0,
    val failureCount: Int = 0,
    val avgStartupMs: Int = 0,
    val lastSuccessTimestamp: Long = 0L,
    val lastFailureTimestamp: Long = 0L,
    val score: Int = 50,
    val cachedOnly: Boolean = true,
    val failureReason: String? = null
)

data class RouteSuggestion(
    val suggestedRoute: RouteCandidate,
    val reason: String,
    val confidenceScore: Int
)

data class IdleWatchdogConfig(
    val enabled: Boolean = true,
    val noTrafficSeconds: Int = 30,
    val evaluationIntervalSeconds: Int = 5,
    val dozeThresholdSeconds: Int = 15,
    val maxBackoffSeconds: Int = 300,
    val forceMasqueSwitch: Boolean = false
)

data class RouteDiscoveryConfig(
    val autoDiscoverOnForeground: Boolean = true,
    val autoApplyBestRoute: Boolean = false,
    val cooldownSeconds: Long = 180L,
    val budgetSeconds: Int = 20
)

data class ConnectionStats(
    val uploadBytes: Long = 0L,
    val downloadBytes: Long = 0L,
    val uploadRateBps: Long = 0L,
    val downloadRateBps: Long = 0L,
    val pingMs: Int = 42,
    val packetLossPercent: Float = 0.2f,
    val durationSeconds: Long = 0L,
    val connectedTimestamp: Long = 0L
)

data class ProtocolTelemetry(
    val protocol: AetherProtocol,
    val transport: MasqueTransport? = null,
    val latencyMs: Int,
    val packetLossPercent: Float,
    val qualityScore: Int,
    val status: String,
    val lastMeasuredTimestamp: Long = System.currentTimeMillis()
)

data class AppBypassItem(
    val packageName: String,
    val appName: String,
    val category: String,
    val isBypassed: Boolean = false,
    val isSystemApp: Boolean = false,
    val description: String = ""
)

