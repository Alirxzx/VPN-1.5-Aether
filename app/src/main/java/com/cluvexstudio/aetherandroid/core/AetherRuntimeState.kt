package com.cluvexstudio.aetherandroid.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AetherRuntimeState {

    private val _vpnState = MutableStateFlow(VpnState.DISCONNECTED)
    val vpnState: StateFlow<VpnState> = _vpnState.asStateFlow()

    private val _currentProtocol = MutableStateFlow(AetherProtocol.MASQUE)
    val currentProtocol: StateFlow<AetherProtocol> = _currentProtocol.asStateFlow()

    private val _currentTransport = MutableStateFlow(MasqueTransport.HTTP_3)
    val currentTransport: StateFlow<MasqueTransport> = _currentTransport.asStateFlow()

    private val _stats = MutableStateFlow(ConnectionStats())
    val stats: StateFlow<ConnectionStats> = _stats.asStateFlow()

    private val _suggestedRoute = MutableStateFlow<RouteSuggestion?>(null)
    val suggestedRoute: StateFlow<RouteSuggestion?> = _suggestedRoute.asStateFlow()

    private val _routeCandidates = MutableStateFlow<List<RouteCandidate>>(emptyList())
    val routeCandidates: StateFlow<List<RouteCandidate>> = _routeCandidates.asStateFlow()

    private val _isDiscovering = MutableStateFlow(false)
    val isDiscovering: StateFlow<Boolean> = _isDiscovering.asStateFlow()

    private val _idleWatchdogStatus = MutableStateFlow("Idle Watchdog Active")
    val idleWatchdogStatus: StateFlow<String> = _idleWatchdogStatus.asStateFlow()

    private val _isPingingIcmp = MutableStateFlow(false)
    val isPingingIcmp: StateFlow<Boolean> = _isPingingIcmp.asStateFlow()

    private val _pingingCandidateId = MutableStateFlow<String?>(null)
    val pingingCandidateId: StateFlow<String?> = _pingingCandidateId.asStateFlow()

    private val _icmpLastTestedTimestamp = MutableStateFlow(0L)
    val icmpLastTestedTimestamp: StateFlow<Long> = _icmpLastTestedTimestamp.asStateFlow()

    private val _icmpResultsSummary = MutableStateFlow("ICMP Ping Test ready. Tap 'Run ICMP Ping' to measure live server latencies.")
    val icmpResultsSummary: StateFlow<String> = _icmpResultsSummary.asStateFlow()

    private val _isCheckingLeaks = MutableStateFlow(false)
    val isCheckingLeaks: StateFlow<Boolean> = _isCheckingLeaks.asStateFlow()

    private val _leakCheckResult = MutableStateFlow(LeakCheckResult())
    val leakCheckResult: StateFlow<LeakCheckResult> = _leakCheckResult.asStateFlow()

    fun setIsCheckingLeaks(checking: Boolean) {
        _isCheckingLeaks.value = checking
    }

    fun updateLeakCheckResult(result: LeakCheckResult) {
        _leakCheckResult.value = result
    }

    fun setIsPingingIcmp(pinging: Boolean) {
        _isPingingIcmp.value = pinging
        if (pinging) {
            _icmpLastTestedTimestamp.value = System.currentTimeMillis()
        }
    }

    fun setPingingCandidateId(candidateId: String?) {
        _pingingCandidateId.value = candidateId
    }

    fun updateIcmpResultsSummary(summary: String) {
        _icmpResultsSummary.value = summary
    }

    fun updateRouteCandidatePing(candidateId: String, newPingMs: Int) {
        val current = _routeCandidates.value.map { candidate ->
            if (candidate.id == candidateId) {
                candidate.copy(
                    pingMs = newPingMs,
                    lastSuccessTimestamp = System.currentTimeMillis()
                )
            } else {
                candidate
            }
        }
        _routeCandidates.value = current
    }

    private val _autoSelectEnabled = MutableStateFlow(false)
    val autoSelectEnabled: StateFlow<Boolean> = _autoSelectEnabled.asStateFlow()

    private val _isBenchmarking = MutableStateFlow(false)
    val isBenchmarking: StateFlow<Boolean> = _isBenchmarking.asStateFlow()

    private val _protocolTelemetries = MutableStateFlow<List<ProtocolTelemetry>>(defaultTelemetries())
    val protocolTelemetries: StateFlow<List<ProtocolTelemetry>> = _protocolTelemetries.asStateFlow()

    private val _autoSelectLastReason = MutableStateFlow("Auto-Select standby.")
    val autoSelectLastReason: StateFlow<String> = _autoSelectLastReason.asStateFlow()

    private val _bypassedAppPackages = MutableStateFlow<Set<String>>(
        setOf(
            "com.netflix.mediaclient",
            "com.spotify.music",
            "com.paypal.android.p2pmobile"
        )
    )
    val bypassedAppPackages: StateFlow<Set<String>> = _bypassedAppPackages.asStateFlow()

    fun updateBypassedAppPackages(packages: Set<String>) {
        _bypassedAppPackages.value = packages
    }

    private val _networkLockEnabled = MutableStateFlow(true)
    val networkLockEnabled: StateFlow<Boolean> = _networkLockEnabled.asStateFlow()

    fun updateNetworkLockEnabled(enabled: Boolean) {
        _networkLockEnabled.value = enabled
    }

    private val _isKillSwitchEngaged = MutableStateFlow(false)
    val isKillSwitchEngaged: StateFlow<Boolean> = _isKillSwitchEngaged.asStateFlow()

    fun setKillSwitchEngaged(engaged: Boolean) {
        _isKillSwitchEngaged.value = engaged
    }

    private val _logs = MutableStateFlow<List<String>>(
        listOf("[${currentTimeStr()}] Aether Android 0.7.0 core state initialized.")
    )
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    fun updateAutoSelectEnabled(enabled: Boolean) {
        _autoSelectEnabled.value = enabled
        if (enabled) {
            addLog("Auto-Select Protocol enabled: Telemetry engine measuring latency & packet loss...")
        } else {
            addLog("Auto-Select Protocol disabled: Using manual protocol choice.")
        }
    }

    fun updateProtocolTelemetries(telemetries: List<ProtocolTelemetry>) {
        _protocolTelemetries.value = telemetries
    }

    fun setBenchmarking(benchmarking: Boolean) {
        _isBenchmarking.value = benchmarking
    }

    fun updateAutoSelectLastReason(reason: String) {
        _autoSelectLastReason.value = reason
    }

    fun setAutoSelectLastReason(reason: String) {
        _autoSelectLastReason.value = reason
    }

    private fun defaultTelemetries(): List<ProtocolTelemetry> {
        return listOf(
            ProtocolTelemetry(AetherProtocol.MASQUE, MasqueTransport.HTTP_3, latencyMs = 28, packetLossPercent = 0.0f, qualityScore = 98, status = "Optimal"),
            ProtocolTelemetry(AetherProtocol.MASQUE, MasqueTransport.HTTP_2, latencyMs = 52, packetLossPercent = 0.2f, qualityScore = 86, status = "Good"),
            ProtocolTelemetry(AetherProtocol.WIREGUARD, null, latencyMs = 88, packetLossPercent = 1.4f, qualityScore = 72, status = "Moderate"),
            ProtocolTelemetry(AetherProtocol.GOOL, null, latencyMs = 42, packetLossPercent = 0.5f, qualityScore = 90, status = "Good"),
            ProtocolTelemetry(AetherProtocol.IRONCLAD, null, latencyMs = 76, packetLossPercent = 2.1f, qualityScore = 68, status = "Degraded")
        )
    }

    fun updateVpnState(newState: VpnState) {
        _vpnState.value = newState
        addLog("VPN State changed: ${newState.label}")
    }

    fun updateProtocol(protocol: AetherProtocol, transport: MasqueTransport = MasqueTransport.HTTP_3) {
        _currentProtocol.value = protocol
        _currentTransport.value = transport
        addLog("Protocol updated to ${protocol.displayName} ($transport)")
    }

    fun updateStats(newStats: ConnectionStats) {
        _stats.value = newStats
    }

    fun updateRouteCandidates(candidates: List<RouteCandidate>, suggestion: RouteSuggestion?) {
        _routeCandidates.value = candidates
        _suggestedRoute.value = suggestion
    }

    fun updateDiscovering(discovering: Boolean) {
        _isDiscovering.value = discovering
    }

    fun updateIdleWatchdogStatus(status: String) {
        _idleWatchdogStatus.value = status
    }

    fun dismissSuggestion() {
        _suggestedRoute.value = null
    }

    fun addLog(message: String) {
        val entry = "[${currentTimeStr()}] $message"
        val currentList = _logs.value.toMutableList()
        currentList.add(0, entry)
        if (currentList.size > 150) {
            currentList.removeAt(currentList.lastIndex)
        }
        _logs.value = currentList
    }

    private fun currentTimeStr(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    }
}
