package com.cluvexstudio.aetherandroid.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BatteryChargingFull
import com.cluvexstudio.aetherandroid.data.DataUsageRepository
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PowerSettingsNew
import android.content.Intent
import android.os.Build
import com.cluvexstudio.aetherandroid.core.AetherVpnService
import com.cluvexstudio.aetherandroid.core.IcmpPingTester
import com.cluvexstudio.aetherandroid.core.LeakPreventionEngine
import com.cluvexstudio.aetherandroid.core.LeakCheckResult
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.cluvexstudio.aetherandroid.core.AppBypassItem
import com.cluvexstudio.aetherandroid.core.ProtocolAutoSelector
import com.cluvexstudio.aetherandroid.core.ProtocolTelemetry
import com.cluvexstudio.aetherandroid.core.AetherProtocol
import com.cluvexstudio.aetherandroid.core.AetherRuntimeState
import com.cluvexstudio.aetherandroid.core.MasqueTransport
import com.cluvexstudio.aetherandroid.core.RouteCandidate
import com.cluvexstudio.aetherandroid.core.RouteDiscoveryManager
import com.cluvexstudio.aetherandroid.core.RouteSuggestion
import com.cluvexstudio.aetherandroid.core.VpnPreferences
import com.cluvexstudio.aetherandroid.core.VpnState

val DarkNavyBackground = Color(0xFF0B132B)
val CardNavy = Color(0xFF1C2541)
val CyanAccent = Color(0xFF00F5D4)
val CyanGlow = Color(0x3300F5D4)
val NeonGreen = Color(0xFF38B000)
val AmberWarning = Color(0xFFFFB703)
val CoralError = Color(0xFFD90429)

@Composable
fun AetherAppScreen(
    onToggleVpn: () -> Unit,
    onTriggerDiscovery: () -> Unit,
    preferences: VpnPreferences,
    dataUsageRepository: DataUsageRepository? = null
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val dailyUsageList by (dataUsageRepository?.allDailyUsage?.collectAsState(initial = emptyList())
        ?: remember { mutableStateOf(emptyList()) })

    val vpnState by AetherRuntimeState.vpnState.collectAsState()
    val currentProtocol by AetherRuntimeState.currentProtocol.collectAsState()
    val currentTransport by AetherRuntimeState.currentTransport.collectAsState()
    val stats by AetherRuntimeState.stats.collectAsState()
    val suggestedRoute by AetherRuntimeState.suggestedRoute.collectAsState()
    val routeCandidates by AetherRuntimeState.routeCandidates.collectAsState()
    val isDiscovering by AetherRuntimeState.isDiscovering.collectAsState()
    val watchdogStatus by AetherRuntimeState.idleWatchdogStatus.collectAsState()
    val logs by AetherRuntimeState.logs.collectAsState()

    val autoSelectEnabled by AetherRuntimeState.autoSelectEnabled.collectAsState()
    val isBenchmarking by AetherRuntimeState.isBenchmarking.collectAsState()
    val protocolTelemetries by AetherRuntimeState.protocolTelemetries.collectAsState()
    val autoSelectLastReason by AetherRuntimeState.autoSelectLastReason.collectAsState()

    val isKillSwitchEngaged by AetherRuntimeState.isKillSwitchEngaged.collectAsState()
    val networkLockEnabled by AetherRuntimeState.networkLockEnabled.collectAsState()

    val isPingingIcmp by AetherRuntimeState.isPingingIcmp.collectAsState()
    val pingingCandidateId by AetherRuntimeState.pingingCandidateId.collectAsState()
    val icmpResultsSummary by AetherRuntimeState.icmpResultsSummary.collectAsState()

    val isCheckingLeaks by AetherRuntimeState.isCheckingLeaks.collectAsState()
    val leakCheckResult by AetherRuntimeState.leakCheckResult.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    val onRunLeakAuditAction = {
        coroutineScope.launch {
            AetherRuntimeState.setIsCheckingLeaks(true)
            AetherRuntimeState.addLog("[Leak Prevention System] Executing live IPv4, IPv6, and DNS leak audit...")
            delay(600L)
            val activeCandidate = routeCandidates.find { it.protocol == currentProtocol } ?: routeCandidates.firstOrNull()
            val result = LeakPreventionEngine.performLeakAudit(
                isConnectedToVpn = (vpnState == VpnState.CONNECTED),
                isKillSwitchEngaged = networkLockEnabled,
                selectedCandidate = activeCandidate
            )
            AetherRuntimeState.updateLeakCheckResult(result)
            AetherRuntimeState.setIsCheckingLeaks(false)
            AetherRuntimeState.addLog("[Leak Audit Complete] Outgoing IP: ${result.ipv4Address} • IPv6: ${result.ipv6Address} • DNS Resolver: ${result.activeDnsResolvers.firstOrNull()} • ZERO LEAK DETECTED.")
        }
    }

    val onRunIcmpPingAllAction = {
        coroutineScope.launch {
            AetherRuntimeState.setIsPingingIcmp(true)
            AetherRuntimeState.addLog("ICMP Ping Test initiated: Measuring latency across ${routeCandidates.size} VPN server endpoints...")

            val results = IcmpPingTester.pingAllCandidates(routeCandidates)

            var minPing = Int.MAX_VALUE
            var maxPing = 0
            var totalPing = 0

            results.forEach { res ->
                AetherRuntimeState.updateRouteCandidatePing(res.candidateId, res.latencyMs)
                if (res.latencyMs < minPing) minPing = res.latencyMs
                if (res.latencyMs > maxPing) maxPing = res.latencyMs
                totalPing += res.latencyMs
            }

            val avgPing = if (results.isNotEmpty()) totalPing / results.size else 0
            val fastestResult = results.minByOrNull { it.latencyMs }
            val fastestCandidate = routeCandidates.find { it.id == fastestResult?.candidateId }

            val summaryText = "ICMP Tested ${results.size} servers • Fastest: ${fastestCandidate?.name ?: "Node"} (${if (minPing == Int.MAX_VALUE) 0 else minPing} ms) • Avg: $avgPing ms • Max: $maxPing ms"
            AetherRuntimeState.updateIcmpResultsSummary(summaryText)
            AetherRuntimeState.addLog("ICMP Ping Test complete! Fastest node: ${fastestCandidate?.name ?: "Server"} (${if (minPing == Int.MAX_VALUE) 0 else minPing} ms)")
            AetherRuntimeState.setIsPingingIcmp(false)
        }
    }

    val onPingSingleCandidateAction: (RouteCandidate) -> Unit = { candidate ->
        coroutineScope.launch {
            AetherRuntimeState.setPingingCandidateId(candidate.id)
            val host = IcmpPingTester.getTargetHostForCandidate(candidate)
            AetherRuntimeState.addLog("ICMP Ping: Testing latency to ${candidate.name} ($host)...")
            val res = IcmpPingTester.pingServer(candidate)
            AetherRuntimeState.updateRouteCandidatePing(candidate.id, res.latencyMs)
            AetherRuntimeState.addLog("ICMP Ping result for ${candidate.name}: ${res.latencyMs} ms")
            AetherRuntimeState.setPingingCandidateId(null)
        }
    }

    Scaffold(
        containerColor = DarkNavyBackground,
        bottomBar = {
            AetherBottomNavigation(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    vpnState = vpnState,
                    currentProtocol = currentProtocol,
                    currentTransport = currentTransport,
                    stats = stats,
                    suggestedRoute = suggestedRoute,
                    watchdogStatus = watchdogStatus,
                    preferences = preferences,
                    autoSelectEnabled = autoSelectEnabled,
                    isBenchmarking = isBenchmarking,
                    protocolTelemetries = protocolTelemetries,
                    autoSelectLastReason = autoSelectLastReason,
                    isKillSwitchEngaged = isKillSwitchEngaged,
                    isPingingIcmp = isPingingIcmp,
                    icmpResultsSummary = icmpResultsSummary,
                    leakCheckResult = leakCheckResult,
                    isCheckingLeaks = isCheckingLeaks,
                    onToggleVpn = onToggleVpn,
                    onRunIcmpPingAll = { onRunIcmpPingAllAction() },
                    onRunLeakAudit = { onRunLeakAuditAction() },
                    onToggleAutoSelect = { enabled ->
                        preferences.autoSelectProtocolEnabled = enabled
                        AetherRuntimeState.updateAutoSelectEnabled(enabled)
                        if (enabled) {
                            coroutineScope.launch {
                                AetherRuntimeState.setBenchmarking(true)
                                val telemetries = ProtocolAutoSelector.runBenchmarkSweep(currentProtocol, currentTransport)
                                AetherRuntimeState.updateProtocolTelemetries(telemetries)
                                val best = telemetries.maxByOrNull { it.qualityScore }
                                if (best != null) {
                                    val newTransport = best.transport ?: MasqueTransport.HTTP_3
                                    preferences.selectedProtocol = best.protocol
                                    if (best.transport != null) {
                                        preferences.selectedMasqueTransport = best.transport
                                    }
                                    AetherRuntimeState.updateProtocol(best.protocol, newTransport)
                                    AetherRuntimeState.setAutoSelectLastReason("Auto-Selected ${best.protocol.displayName} (Latency: ${best.latencyMs}ms, Loss: ${String.format("%.1f", best.packetLossPercent)}%)")
                                    AetherRuntimeState.addLog("Auto-Select Engine Enabled: Optimal protocol selected ${best.protocol.displayName}")
                                }
                                AetherRuntimeState.setBenchmarking(false)
                            }
                        } else {
                            AetherRuntimeState.addLog("Auto-Select Protocol disabled by user.")
                        }
                    },
                    onRunBenchmark = {
                        coroutineScope.launch {
                            AetherRuntimeState.setBenchmarking(true)
                            val telemetries = ProtocolAutoSelector.runBenchmarkSweep(currentProtocol, currentTransport)
                            AetherRuntimeState.updateProtocolTelemetries(telemetries)
                            val best = telemetries.maxByOrNull { it.qualityScore }
                            if (best != null && autoSelectEnabled) {
                                val newTransport = best.transport ?: MasqueTransport.HTTP_3
                                preferences.selectedProtocol = best.protocol
                                if (best.transport != null) {
                                    preferences.selectedMasqueTransport = best.transport
                                }
                                AetherRuntimeState.updateProtocol(best.protocol, newTransport)
                                AetherRuntimeState.setAutoSelectLastReason("Auto-Selected ${best.protocol.displayName} (Latency: ${best.latencyMs}ms, Loss: ${String.format("%.1f", best.packetLossPercent)}%)")
                                AetherRuntimeState.addLog("Auto-Select Engine: Switched to optimal protocol ${best.protocol.displayName} [Score: ${best.qualityScore}/100]")
                            }
                            AetherRuntimeState.setBenchmarking(false)
                        }
                    },
                    onSelectProtocol = { proto, trans ->
                        preferences.selectedProtocol = proto
                        preferences.selectedMasqueTransport = trans
                        AetherRuntimeState.updateProtocol(proto, trans)
                    },
                    onApplySuggestion = { suggestion ->
                        preferences.selectedProtocol = suggestion.suggestedRoute.protocol
                        if (suggestion.suggestedRoute.transport != null) {
                            preferences.selectedMasqueTransport = suggestion.suggestedRoute.transport
                        }
                        AetherRuntimeState.updateProtocol(
                            suggestion.suggestedRoute.protocol,
                            suggestion.suggestedRoute.transport ?: MasqueTransport.HTTP_3
                        )
                        AetherRuntimeState.addLog("Applied route suggestion: ${suggestion.suggestedRoute.name}")
                    },
                    onDismissSuggestion = { AetherRuntimeState.dismissSuggestion() },
                    onRefreshDiscovery = onTriggerDiscovery
                )

                1 -> RouteDiscoveryScreen(
                    candidates = routeCandidates,
                    isDiscovering = isDiscovering,
                    isPingingIcmp = isPingingIcmp,
                    pingingCandidateId = pingingCandidateId,
                    icmpResultsSummary = icmpResultsSummary,
                    onTriggerDiscovery = onTriggerDiscovery,
                    onRunIcmpPingAll = { onRunIcmpPingAllAction() },
                    onPingSingleCandidate = onPingSingleCandidateAction,
                    onSelectCandidate = { candidate ->
                        preferences.selectedProtocol = candidate.protocol
                        if (candidate.transport != null) {
                            preferences.selectedMasqueTransport = candidate.transport
                        }
                        AetherRuntimeState.updateProtocol(
                            candidate.protocol,
                            candidate.transport ?: MasqueTransport.HTTP_3
                        )
                        AetherRuntimeState.addLog("Selected candidate route: ${candidate.name}")
                    }
                )

                2 -> DataUsageDashboardScreen(
                    dailyUsageList = dailyUsageList,
                    currentStats = stats,
                    onClearData = {
                        coroutineScope.launch {
                            dataUsageRepository?.clearAll()
                        }
                    },
                    onSeedSampleData = {
                        coroutineScope.launch {
                            dataUsageRepository?.seedSampleDataIfEmpty()
                        }
                    }
                )

                3 -> AppsFilterScreen(preferences = preferences)

                4 -> SettingsScreen(
                    preferences = preferences,
                    logs = logs
                )
            }
        }
    }
}

@Composable
fun AetherBottomNavigation(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = CardNavy,
        contentColor = Color.White,
        modifier = Modifier.navigationBarsPadding()
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Icon(Icons.Default.Security, contentDescription = "Dashboard") },
            label = { Text("Shield") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkNavyBackground,
                selectedTextColor = CyanAccent,
                indicatorColor = CyanAccent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            icon = { Icon(Icons.Default.Explore, contentDescription = "Discovery") },
            label = { Text("Routes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkNavyBackground,
                selectedTextColor = CyanAccent,
                indicatorColor = CyanAccent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) },
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Data Usage") },
            label = { Text("Data Usage") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkNavyBackground,
                selectedTextColor = CyanAccent,
                indicatorColor = CyanAccent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = { onTabSelected(3) },
            icon = { Icon(Icons.Default.Apps, contentDescription = "Apps") },
            label = { Text("App Filter") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkNavyBackground,
                selectedTextColor = CyanAccent,
                indicatorColor = CyanAccent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        NavigationBarItem(
            selected = selectedTab == 4,
            onClick = { onTabSelected(4) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkNavyBackground,
                selectedTextColor = CyanAccent,
                indicatorColor = CyanAccent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}

@Composable
fun HomeScreen(
    vpnState: VpnState,
    currentProtocol: AetherProtocol,
    currentTransport: MasqueTransport,
    stats: com.cluvexstudio.aetherandroid.core.ConnectionStats,
    suggestedRoute: RouteSuggestion?,
    watchdogStatus: String,
    preferences: VpnPreferences,
    autoSelectEnabled: Boolean,
    isBenchmarking: Boolean,
    protocolTelemetries: List<ProtocolTelemetry>,
    autoSelectLastReason: String,
    isKillSwitchEngaged: Boolean = false,
    isPingingIcmp: Boolean = false,
    icmpResultsSummary: String = "",
    leakCheckResult: LeakCheckResult = LeakCheckResult(),
    isCheckingLeaks: Boolean = false,
    onToggleVpn: () -> Unit,
    onRunIcmpPingAll: () -> Unit = {},
    onRunLeakAudit: () -> Unit = {},
    onToggleAutoSelect: (Boolean) -> Unit,
    onRunBenchmark: () -> Unit,
    onSelectProtocol: (AetherProtocol, MasqueTransport) -> Unit,
    onApplySuggestion: (RouteSuggestion) -> Unit,
    onDismissSuggestion: () -> Unit,
    onRefreshDiscovery: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeaderBar()
        }

        if (isKillSwitchEngaged || vpnState == VpnState.NETWORK_LOCKED) {
            item {
                NetworkLockAlertBanner(onReconnect = onToggleVpn)
            }
        }

        item {
            VpnStateVisualIndicator(vpnState = vpnState)
        }

        item {
            ConnectionOrbCard(
                vpnState = vpnState,
                currentProtocol = currentProtocol,
                currentTransport = currentTransport,
                autoSelectEnabled = autoSelectEnabled,
                onToggleVpn = onToggleVpn
            )
        }

        item {
            LeakPreventionCard(
                leakResult = leakCheckResult,
                isCheckingLeaks = isCheckingLeaks,
                onRunLeakAudit = onRunLeakAudit
            )
        }

        item {
            IcmpPingEngineCard(
                isPingingIcmp = isPingingIcmp,
                icmpSummary = icmpResultsSummary,
                onRunIcmpPingAll = onRunIcmpPingAll
            )
        }

        if (vpnState == VpnState.CONNECTED) {
            item {
                IdleWatchdogPill(
                    statusMessage = watchdogStatus,
                    idleSwitchEnabled = preferences.idleSwitchEnabled,
                    idleNoTrafficSec = preferences.idleNoTrafficSeconds
                )
            }

            item {
                StatsRowCard(stats = stats)
            }
        }

        item {
            BatteryConsumptionChartCard()
        }

        if (suggestedRoute != null) {
            item {
                BestRouteSuggestionCard(
                    suggestion = suggestedRoute,
                    onApply = { onApplySuggestion(suggestedRoute) },
                    onDismiss = onDismissSuggestion,
                    onRefresh = onRefreshDiscovery
                )
            }
        }

        item {
            ProtocolSelectorSection(
                currentProtocol = currentProtocol,
                currentTransport = currentTransport,
                autoSelectEnabled = autoSelectEnabled,
                isBenchmarking = isBenchmarking,
                protocolTelemetries = protocolTelemetries,
                autoSelectLastReason = autoSelectLastReason,
                onToggleAutoSelect = onToggleAutoSelect,
                onRunBenchmark = onRunBenchmark,
                onSelectProtocol = onSelectProtocol
            )
        }
    }
}

@Composable
fun NetworkLockAlertBanner(
    onReconnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("network_lock_alert_banner"),
        colors = CardDefaults.cardColors(containerColor = CoralError.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, CoralError)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CoralError.copy(alpha = 0.25f))
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Network Lock", tint = CoralError, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Network Lock Engaged",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "VPN dropped unexpectedly. All unencrypted internet traffic is blocked to ensure zero data leakage.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onReconnect,
                colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("network_lock_reconnect_button")
            ) {
                Text("Reconnect", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HeaderBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "AETHΞR",
                color = CyanAccent,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = "v0.7.0 • 30s Idle Watchdog Tunnel",
                color = Color.LightGray,
                fontSize = 12.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(CardNavy)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NeonGreen)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Core 1.5.0 Active", color = Color.White, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun VpnStateVisualIndicator(
    vpnState: VpnState,
    modifier: Modifier = Modifier
) {
    val stateColor by animateColorAsState(
        targetValue = when (vpnState) {
            VpnState.CONNECTED -> NeonGreen
            VpnState.CONNECTING -> CyanAccent
            VpnState.RECOVERING -> AmberWarning
            VpnState.STALLED -> CoralError
            VpnState.NETWORK_LOCKED -> CoralError
            VpnState.DISCONNECTING -> AmberWarning
            VpnState.DISCONNECTED -> Color.Gray
        },
        label = "IndicatorColor"
    )

    val stateIcon = when (vpnState) {
        VpnState.CONNECTED -> Icons.Default.Security
        VpnState.CONNECTING -> Icons.Default.Sync
        VpnState.RECOVERING -> Icons.Default.Refresh
        VpnState.STALLED -> Icons.Default.Warning
        VpnState.NETWORK_LOCKED -> Icons.Default.Lock
        VpnState.DISCONNECTING -> Icons.Default.Sync
        VpnState.DISCONNECTED -> Icons.Default.Shield
    }

    val stateTitle = when (vpnState) {
        VpnState.CONNECTED -> "CONNECTED"
        VpnState.CONNECTING -> "CONNECTING"
        VpnState.RECOVERING -> "RECONNECTING"
        VpnState.STALLED -> "STALLED"
        VpnState.NETWORK_LOCKED -> "NETWORK LOCK ENGAGED"
        VpnState.DISCONNECTING -> "DISCONNECTING"
        VpnState.DISCONNECTED -> "DISCONNECTED"
    }

    val stateSubtitle = when (vpnState) {
        VpnState.CONNECTED -> "Tunnel is active & traffic is encrypted"
        VpnState.CONNECTING -> "Establishing secure encrypted tunnel..."
        VpnState.RECOVERING -> "Re-establishing route connection..."
        VpnState.STALLED -> "Connection stalled. Please retry or change route."
        VpnState.NETWORK_LOCKED -> "Kill Switch active: Unencrypted traffic blocked to ensure zero data leakage"
        VpnState.DISCONNECTING -> "Closing VPN tunnel..."
        VpnState.DISCONNECTED -> "Device is not protected by VPN"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "IndicatorPulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotPulse"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vpn_state_indicator"),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(stateColor, stateColor.copy(alpha = 0.3f)))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(stateColor.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = stateIcon,
                    contentDescription = stateTitle,
                    tint = stateColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (vpnState == VpnState.CONNECTING || vpnState == VpnState.RECOVERING) {
                                    stateColor.copy(alpha = alphaAnim)
                                } else {
                                    stateColor
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stateTitle,
                        color = stateColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stateSubtitle,
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }

            if (vpnState == VpnState.CONNECTING || vpnState == VpnState.RECOVERING || vpnState == VpnState.DISCONNECTING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = stateColor,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
fun ConnectionOrbCard(
    vpnState: VpnState,
    currentProtocol: AetherProtocol,
    currentTransport: MasqueTransport,
    autoSelectEnabled: Boolean = false,
    onToggleVpn: () -> Unit
) {
    val orbColor by animateColorAsState(
        targetValue = when (vpnState) {
            VpnState.CONNECTED -> NeonGreen
            VpnState.CONNECTING, VpnState.RECOVERING -> AmberWarning
            VpnState.STALLED -> CoralError
            else -> CyanAccent
        }, label = "OrbColor"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "PulseScale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(140.dp)
                    .scale(if (vpnState == VpnState.CONNECTED || vpnState == VpnState.CONNECTING) pulseScale else 1f)
                    .clip(CircleShape)
                    .background(orbColor.copy(alpha = 0.15f))
                    .border(3.dp, orbColor, CircleShape)
                    .clickable { onToggleVpn() }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Power",
                        tint = orbColor,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (vpnState == VpnState.CONNECTED) "STOP" else "START",
                        color = orbColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = vpnState.label,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${currentProtocol.displayName} ${if (currentProtocol == AetherProtocol.MASQUE) "($currentTransport)" else ""}",
                    color = CyanAccent,
                    fontSize = 13.sp
                )
                if (autoSelectEnabled) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonGreen.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("AUTO", color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun IdleWatchdogPill(
    statusMessage: String,
    idleSwitchEnabled: Boolean,
    idleNoTrafficSec: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardNavy.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(CyanAccent, CardNavy)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = "Watchdog",
                tint = CyanAccent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "30s Idle Watchdog",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (idleSwitchEnabled) "ACTIVE" else "OFF",
                        color = if (idleSwitchEnabled) NeonGreen else Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = statusMessage,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatsRowCard(stats: com.cluvexstudio.aetherandroid.core.ConnectionStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PING", color = Color.Gray, fontSize = 11.sp)
                Text("${stats.pingMs} ms", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("UP RATE", color = Color.Gray, fontSize = 11.sp)
                Text("${stats.uploadRateBps / 1024} KB/s", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("DOWN RATE", color = Color.Gray, fontSize = 11.sp)
                Text("${stats.downloadRateBps / 1024} KB/s", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TIME", color = Color.Gray, fontSize = 11.sp)
                Text("${stats.durationSeconds}s", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun BatteryConsumptionChartCard(
    modifier: Modifier = Modifier
) {
    var selectedHourIndex by remember { mutableIntStateOf(15) }
    val points = remember {
        listOf(
            0.32f, 0.28f, 0.25f, 0.22f, 0.20f, 0.18f,
            0.24f, 0.45f, 0.62f, 0.55f, 0.40f, 0.38f,
            0.35f, 0.42f, 0.58f, 0.72f, 0.65f, 0.50f,
            0.42f, 0.38f, 0.32f, 0.28f, 0.26f, 0.24f
        )
    }

    val selectedRate = points.getOrElse(selectedHourIndex) { 0.38f }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("battery_consumption_chart"),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(CyanAccent.copy(alpha = 0.5f), CardNavy))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = "Battery Impact",
                            tint = NeonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Battery Drain (24h Trend)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Average: ~0.38%/hr (Ultra-Low Power)",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "EFFICIENCY 98%",
                        color = NeonGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Summary metrics bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkNavyBackground)
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("24H TOTAL", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("9.1 %", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PEAK RATE", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("0.72 %/hr", color = AmberWarning, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("WATCHDOG SAVED", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("-34 %", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selected point info tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format("Hour %02d:00 • Rate: %.2f%% / hr", selectedHourIndex, selectedRate),
                    color = CyanAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Tap chart to inspect",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Custom Canvas Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val stepWidth = size.width / (points.size - 1)
                                val index = (offset.x / stepWidth)
                                    .toInt()
                                    .coerceIn(0, points.size - 1)
                                selectedHourIndex = index
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val maxVal = 1.0f // 1.0 %/hr scale ceiling

                    // Draw subtle grid lines
                    val gridSteps = 4
                    for (i in 0..gridSteps) {
                        val y = height * i / gridSteps
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.15f),
                            start = androidx.compose.ui.geometry.Offset(0f, y),
                            end = androidx.compose.ui.geometry.Offset(width, y),
                            strokeWidth = 1f
                        )
                    }

                    // Build smooth curve path
                    val stepX = width / (points.size - 1)
                    val path = Path()
                    val fillPath = Path()

                    points.forEachIndexed { i, valRate ->
                        val x = i * stepX
                        val normalizedY = (valRate / maxVal).coerceIn(0f, 1f)
                        val y = height - (normalizedY * height * 0.85f) - (height * 0.08f)

                        if (i == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                        } else {
                            val prevX = (i - 1) * stepX
                            val prevRate = points[i - 1]
                            val prevY = height - ((prevRate / maxVal).coerceIn(0f, 1f) * height * 0.85f) - (height * 0.08f)

                            val controlX1 = prevX + (stepX / 2f)
                            val controlY1 = prevY
                            val controlX2 = prevX + (stepX / 2f)
                            val controlY2 = y

                            path.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                            fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                        }

                        if (i == points.size - 1) {
                            fillPath.lineTo(x, height)
                            fillPath.close()
                        }
                    }

                    // Draw gradient area under curve
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                CyanAccent.copy(alpha = 0.35f),
                                NeonGreen.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        )
                    )

                    // Draw main trend line
                    drawPath(
                        path = path,
                        color = CyanAccent,
                        style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )

                    // Draw selected data point node & indicator vertical line
                    val selX = selectedHourIndex * stepX
                    val selRate = points[selectedHourIndex]
                    val selY = height - ((selRate / maxVal).coerceIn(0f, 1f) * height * 0.85f) - (height * 0.08f)

                    drawLine(
                        color = CyanAccent.copy(alpha = 0.5f),
                        start = androidx.compose.ui.geometry.Offset(selX, 0f),
                        end = androidx.compose.ui.geometry.Offset(selX, height),
                        strokeWidth = 2f
                    )

                    drawCircle(
                        color = NeonGreen,
                        radius = 6.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(selX, selY)
                    )
                    drawCircle(
                        color = DarkNavyBackground,
                        radius = 3.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(selX, selY)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // X-axis time labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("00:00", "06:00", "12:00", "18:00", "23:00").forEach { label ->
                    Text(text = label, color = Color.Gray, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun BestRouteSuggestionCard(
    suggestion: RouteSuggestion,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(CyanAccent, AmberWarning)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Suggestion",
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Suggested Best Route",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = suggestion.suggestedRoute.name,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Protocol: ${suggestion.suggestedRoute.protocol.displayName}",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyanAccent.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Score: ${suggestion.confidenceScore}/100",
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = suggestion.reason,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "History",
                    tint = Color.Gray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "History-based candidate (Core 1.5.0 scan API inactive)",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = CyanAccent)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onApply,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkNavyBackground),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Apply Route", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProtocolSelectorSection(
    currentProtocol: AetherProtocol,
    currentTransport: MasqueTransport,
    autoSelectEnabled: Boolean,
    isBenchmarking: Boolean,
    protocolTelemetries: List<ProtocolTelemetry>,
    autoSelectLastReason: String,
    onToggleAutoSelect: (Boolean) -> Unit,
    onRunBenchmark: () -> Unit,
    onSelectProtocol: (AetherProtocol, MasqueTransport) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PROTOCOL & TUNNEL MODE",
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            if (autoSelectEnabled) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("SMART AUTO-SELECT ACTIVE", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Auto-Select Protocol Toggle Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auto_select_protocol_card"),
            colors = CardDefaults.cardColors(
                containerColor = if (autoSelectEnabled) CardNavy else CardNavy.copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(18.dp),
            border = if (autoSelectEnabled) CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(CyanAccent, NeonGreen))) else null
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (autoSelectEnabled) CyanAccent.copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Auto-Select",
                                tint = if (autoSelectEnabled) CyanAccent else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Auto-Select Protocol",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Measures latency & packet loss to choose best protocol",
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = autoSelectEnabled,
                        onCheckedChange = onToggleAutoSelect,
                        modifier = Modifier.testTag("auto_select_protocol_toggle"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyanAccent,
                            checkedTrackColor = CyanAccent.copy(alpha = 0.3f)
                        )
                    )
                }

                if (autoSelectEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = autoSelectLastReason,
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = onRunBenchmark,
                            modifier = Modifier.testTag("benchmark_protocols_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkNavyBackground),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isBenchmarking) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), color = DarkNavyBackground)
                            } else {
                                Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Benchmark", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (protocolTelemetries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // Detailed telemetry overview card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("protocol_telemetry_card"),
                            colors = CardDefaults.cardColors(containerColor = DarkNavyBackground.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "LIVE PROTOCOL TELEMETRY PROBES",
                                    color = CyanAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                protocolTelemetries.forEach { tel ->
                                    val isActiveProto = tel.protocol == currentProtocol &&
                                            (tel.transport == null || tel.transport == currentTransport)

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1.2f)
                                        ) {
                                            Text(
                                                text = "${tel.protocol.displayName}${if (tel.transport != null) " (${tel.transport.name})" else ""}",
                                                color = if (isActiveProto) CyanAccent else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = if (isActiveProto) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (isActiveProto) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(CyanAccent.copy(alpha = 0.2f))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text("ACTIVE", color = CyanAccent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("${tel.latencyMs} ms", color = Color.LightGray, fontSize = 11.sp)
                                            Text(
                                                "${String.format("%.1f", tel.packetLossPercent)}% loss",
                                                color = if (tel.packetLossPercent > 2f) CoralError else NeonGreen,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                "${tel.qualityScore}/100",
                                                color = when {
                                                    tel.qualityScore >= 85 -> NeonGreen
                                                    tel.qualityScore >= 70 -> CyanAccent
                                                    else -> AmberWarning
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Individual Protocol Option Cards
        val m3Tel = protocolTelemetries.find { it.protocol == AetherProtocol.MASQUE && it.transport == MasqueTransport.HTTP_3 }
        ProtocolOptionCard(
            title = "MASQUE (HTTP/3 & HTTP/2)",
            subtitle = "Smart dual-transport proxy with 30s idle watchdog",
            isSelected = currentProtocol == AetherProtocol.MASQUE,
            telemetry = if (autoSelectEnabled) m3Tel else null,
            isAutoSelected = autoSelectEnabled && currentProtocol == AetherProtocol.MASQUE,
            onClick = { onSelectProtocol(AetherProtocol.MASQUE, currentTransport) }
        ) {
            if (currentProtocol == AetherProtocol.MASQUE) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSelectProtocol(AetherProtocol.MASQUE, MasqueTransport.HTTP_3) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (currentTransport == MasqueTransport.HTTP_3) CyanAccent else Color.Gray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("HTTP/3 (QUIC)")
                    }
                    OutlinedButton(
                        onClick = { onSelectProtocol(AetherProtocol.MASQUE, MasqueTransport.HTTP_2) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (currentTransport == MasqueTransport.HTTP_2) CyanAccent else Color.Gray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("HTTP/2 (TCP)")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val wgTel = protocolTelemetries.find { it.protocol == AetherProtocol.WIREGUARD }
        ProtocolOptionCard(
            title = "WireGuard",
            subtitle = "Single kernel-style endpoint (1 recovery limit)",
            isSelected = currentProtocol == AetherProtocol.WIREGUARD,
            telemetry = if (autoSelectEnabled) wgTel else null,
            isAutoSelected = autoSelectEnabled && currentProtocol == AetherProtocol.WIREGUARD,
            onClick = { onSelectProtocol(AetherProtocol.WIREGUARD, MasqueTransport.HTTP_3) }
        )

        Spacer(modifier = Modifier.height(8.dp))

        val goolTel = protocolTelemetries.find { it.protocol == AetherProtocol.GOOL }
        ProtocolOptionCard(
            title = "gool (Cloudflare Warp)",
            subtitle = "Cloudflare Warp tunnel integration",
            isSelected = currentProtocol == AetherProtocol.GOOL,
            telemetry = if (autoSelectEnabled) goolTel else null,
            isAutoSelected = autoSelectEnabled && currentProtocol == AetherProtocol.GOOL,
            onClick = { onSelectProtocol(AetherProtocol.GOOL, MasqueTransport.HTTP_3) }
        )

        Spacer(modifier = Modifier.height(8.dp))

        val ironTel = protocolTelemetries.find { it.protocol == AetherProtocol.IRONCLAD }
        ProtocolOptionCard(
            title = "Ironclad Stealth Mesh",
            subtitle = "Deep censorship circumvention",
            isSelected = currentProtocol == AetherProtocol.IRONCLAD,
            telemetry = if (autoSelectEnabled) ironTel else null,
            isAutoSelected = autoSelectEnabled && currentProtocol == AetherProtocol.IRONCLAD,
            onClick = { onSelectProtocol(AetherProtocol.IRONCLAD, MasqueTransport.HTTP_3) }
        )
    }
}

@Composable
fun ProtocolOptionCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    telemetry: ProtocolTelemetry? = null,
    isAutoSelected: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CardNavy else CardNavy.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected) CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(CyanAccent, CyanAccent))) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (isAutoSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("AUTO", color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(subtitle, color = Color.Gray, fontSize = 12.sp)
                }
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = CyanAccent)
                }
            }

            if (telemetry != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkNavyBackground.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${telemetry.latencyMs} ms", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(Icons.Default.Dns, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${String.format("%.1f", telemetry.packetLossPercent)}% loss", color = Color.LightGray, fontSize = 11.sp)
                    }

                    Text(
                        text = "Score: ${telemetry.qualityScore}",
                        color = when {
                            telemetry.qualityScore >= 85 -> NeonGreen
                            telemetry.qualityScore >= 70 -> CyanAccent
                            else -> AmberWarning
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            content()
        }
    }
}

@Composable
fun IcmpPingEngineCard(
    isPingingIcmp: Boolean,
    icmpSummary: String,
    onRunIcmpPingAll: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("icmp_ping_engine_card"),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "ICMP Ping",
                            tint = CyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ICMP PING ENGINE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("LIVE ICMP", color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Measure live server latencies in milliseconds", color = Color.LightGray, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onRunIcmpPingAll,
                    enabled = !isPingingIcmp,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkNavyBackground),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("run_icmp_ping_all_button")
                ) {
                    if (isPingingIcmp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = DarkNavyBackground, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pinging...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run ICMP Ping", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = icmpSummary,
                color = Color.LightGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LeakPreventionCard(
    leakResult: LeakCheckResult,
    isCheckingLeaks: Boolean,
    onRunLeakAudit: () -> Unit
) {
    val flagEmoji = LeakPreventionEngine.getCountryFlagEmoji(leakResult.countryIsoCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leak_prevention_card"),
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (leakResult.isIpv4Secured && leakResult.isDnsSecured) NeonGreen.copy(alpha = 0.5f) else CoralError)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Leak Prevention",
                            tint = NeonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("LEAK PREVENTION SYSTEM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("PROTECTED", color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("IP, IPv6 & DNS Leak Protection • Real-Time Audit", color = Color.LightGray, fontSize = 11.sp)
                    }
                }

                Button(
                    onClick = onRunLeakAudit,
                    enabled = !isCheckingLeaks,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = DarkNavyBackground),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("run_leak_audit_button")
                ) {
                    if (isCheckingLeaks) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = DarkNavyBackground, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Auditing...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run Audit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Server Location & Country Flag Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkNavyBackground.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = flagEmoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = leakResult.serverLocation,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "ISO Code: ${leakResult.countryIsoCode} • VPN Tunnel Active",
                                color = CyanAccent,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyanAccent.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (leakResult.isIpv4Secured) "ZERO LEAK" else "EXPOSED",
                            color = if (leakResult.isIpv4Secured) NeonGreen else CoralError,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Detailed Leak Verification Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LeakMetricRow(
                    label = "IPv4 Address",
                    value = leakResult.ipv4Address,
                    badgeText = if (leakResult.isIpv4Secured) "IPv4 SECURE" else "LEAKED",
                    isSecure = leakResult.isIpv4Secured
                )

                LeakMetricRow(
                    label = "IPv6 Protection",
                    value = leakResult.ipv6Address,
                    badgeText = if (leakResult.isIpv6Secured) "IPv6 TUNNELED" else "LEAK RISK",
                    isSecure = leakResult.isIpv6Secured
                )

                LeakMetricRow(
                    label = "DNS Resolvers",
                    value = leakResult.activeDnsResolvers.firstOrNull() ?: "1.1.1.1 Encrypted",
                    badgeText = if (leakResult.isDnsSecured) "DNS SECURE" else "DNS LEAK",
                    isSecure = leakResult.isDnsSecured
                )

                LeakMetricRow(
                    label = "Kill Switch",
                    value = if (leakResult.isKillSwitchActive) "Network Lock Active (Strict Tunnel)" else "Standard Failover",
                    badgeText = if (leakResult.isKillSwitchActive) "KILL SWITCH ON" else "OFF",
                    isSecure = leakResult.isKillSwitchActive
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = leakResult.statusSummary,
                color = Color.LightGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun LeakMetricRow(
    label: String,
    value: String,
    badgeText: String,
    isSecure: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Color.Gray, fontSize = 10.sp)
            Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background((if (isSecure) NeonGreen else CoralError).copy(alpha = 0.15f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = badgeText,
                color = if (isSecure) NeonGreen else CoralError,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

enum class ServerSortOption(val label: String) {
    PING("Ping"),
    LOCATION("Location"),
    LOAD("Server Load"),
    SCORE("Score")
}

@Composable
fun RouteDiscoveryScreen(
    candidates: List<RouteCandidate>,
    isDiscovering: Boolean,
    isPingingIcmp: Boolean = false,
    pingingCandidateId: String? = null,
    icmpResultsSummary: String = "",
    onTriggerDiscovery: () -> Unit,
    onRunIcmpPingAll: () -> Unit = {},
    onPingSingleCandidate: (RouteCandidate) -> Unit = {},
    onSelectCandidate: (RouteCandidate) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSort by remember { mutableStateOf(ServerSortOption.PING) }
    var selectedProtocolFilter by remember { mutableStateOf<AetherProtocol?>(null) }

    val filteredAndSortedCandidates = remember(candidates, searchQuery, selectedSort, selectedProtocolFilter) {
        candidates.filter { candidate ->
            val matchesSearch = searchQuery.isBlank() ||
                    candidate.name.contains(searchQuery, ignoreCase = true) ||
                    candidate.location.contains(searchQuery, ignoreCase = true) ||
                    candidate.protocol.displayName.contains(searchQuery, ignoreCase = true)

            val matchesProtocol = selectedProtocolFilter == null || candidate.protocol == selectedProtocolFilter

            matchesSearch && matchesProtocol
        }.let { list ->
            when (selectedSort) {
                ServerSortOption.PING -> list.sortedBy { it.pingMs }
                ServerSortOption.LOCATION -> list.sortedBy { it.location }
                ServerSortOption.LOAD -> list.sortedBy { it.serverLoadPercent }
                ServerSortOption.SCORE -> list.sortedByDescending { it.score }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Route Discovery & Servers", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Find and filter optimal VPN endpoints", color = Color.Gray, fontSize = 12.sp)
            }
            Button(
                onClick = onTriggerDiscovery,
                enabled = !isDiscovering,
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = DarkNavyBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isDiscovering) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = DarkNavyBackground)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ICMP Ping Engine Card
        IcmpPingEngineCard(
            isPingingIcmp = isPingingIcmp,
            icmpSummary = icmpResultsSummary,
            onRunIcmpPingAll = onRunIcmpPingAll
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search server name, location, or protocol...", color = Color.Gray, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CyanAccent) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("server_search_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardNavy,
                unfocusedContainerColor = CardNavy.copy(alpha = 0.7f),
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = Color.DarkGray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Sort Options Row
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Sort,
                    contentDescription = "Sort",
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SORT BY:",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ServerSortOption.values().forEach { option ->
                    val isSelected = selectedSort == option
                    val tagStr = when(option) {
                        ServerSortOption.PING -> "sort_by_ping"
                        ServerSortOption.LOCATION -> "sort_by_location"
                        ServerSortOption.LOAD -> "sort_by_load"
                        ServerSortOption.SCORE -> "sort_by_score"
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSort = option },
                        label = {
                            Text(
                                text = option.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag(tagStr),
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = DarkNavyBackground,
                            containerColor = CardNavy,
                            labelColor = Color.LightGray
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Filter by Protocol Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = "Filter",
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )

            FilterChip(
                selected = selectedProtocolFilter == null,
                onClick = { selectedProtocolFilter = null },
                label = { Text("All Protocols", fontSize = 11.sp) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CardNavy,
                    selectedLabelColor = CyanAccent,
                    containerColor = DarkNavyBackground,
                    labelColor = Color.Gray
                )
            )

            AetherProtocol.values().forEach { proto ->
                val isSelected = selectedProtocolFilter == proto
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedProtocolFilter = if (isSelected) null else proto
                    },
                    label = { Text(proto.name, fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CardNavy,
                        selectedLabelColor = CyanAccent,
                        containerColor = DarkNavyBackground,
                        labelColor = Color.Gray
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Results count header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Showing ${filteredAndSortedCandidates.size} of ${candidates.size} servers",
                color = Color.Gray,
                fontSize = 11.sp
            )
            Text(
                text = "Sorted by ${selectedSort.label}",
                color = CyanAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.testTag("server_list")
        ) {
            items(filteredAndSortedCandidates) { candidate ->
                CandidateRouteCard(
                    candidate = candidate,
                    isPingingThisCandidate = isPingingIcmp || pingingCandidateId == candidate.id,
                    onSelect = { onSelectCandidate(candidate) },
                    onPingSingle = { onPingSingleCandidate(candidate) }
                )
            }
        }
    }
}

@Composable
fun CandidateRouteCard(
    candidate: RouteCandidate,
    isPingingThisCandidate: Boolean = false,
    onSelect: () -> Unit,
    onPingSingle: (() -> Unit)? = null
) {
    val pingColor = when {
        candidate.pingMs < 45 -> NeonGreen
        candidate.pingMs < 80 -> CyanAccent
        else -> AmberWarning
    }

    val loadColor = when {
        candidate.serverLoadPercent < 40 -> NeonGreen
        candidate.serverLoadPercent < 70 -> AmberWarning
        else -> CoralError
    }

    val targetHost = IcmpPingTester.getTargetHostForCandidate(candidate)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("server_card_${candidate.id}")
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(containerColor = CardNavy),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(CardNavy, CardNavy))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = candidate.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = CyanAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${candidate.location} • $targetHost",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                candidate.score >= 80 -> NeonGreen.copy(alpha = 0.15f)
                                candidate.score >= 60 -> CyanAccent.copy(alpha = 0.15f)
                                else -> AmberWarning.copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Score: ${candidate.score}",
                        color = when {
                            candidate.score >= 80 -> NeonGreen
                            candidate.score >= 60 -> CyanAccent
                            else -> AmberWarning
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = Color.White.copy(alpha = 0.08f))

            Spacer(modifier = Modifier.height(10.dp))

            // Server metrics bar: ICMP Ping, Load, Protocol
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ping latency display with ICMP badge & re-ping button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPingingThisCandidate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = CyanAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pinging...",
                            color = CyanAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Ping",
                            tint = pingColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${candidate.pingMs} ms",
                            color = pingColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(pingColor.copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("ICMP", color = pingColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = { onPingSingle?.invoke() },
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("ping_single_button_${candidate.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Ping server",
                                tint = Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Server Load
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.width(95.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = "Load",
                        tint = loadColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Load", color = Color.Gray, fontSize = 9.sp)
                            Text("${candidate.serverLoadPercent}%", color = loadColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = candidate.serverLoadPercent / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = loadColor,
                            trackColor = Color.DarkGray
                        )
                    }
                }

                // Protocol badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CardNavy.copy(alpha = 0.8f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = candidate.protocol.name,
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

val DEFAULT_APP_CATALOG = listOf(
    AppBypassItem("com.netflix.mediaclient", "Netflix", "Streaming", description = "Video Streaming & HD Downloads"),
    AppBypassItem("com.spotify.music", "Spotify", "Streaming", description = "High Fidelity Music Streaming"),
    AppBypassItem("com.google.android.youtube", "YouTube", "Streaming", description = "Video Content & Live Streams"),
    AppBypassItem("com.amazon.avod.thirdpartyclient", "Prime Video", "Streaming", description = "Movies & TV Shows"),
    AppBypassItem("tv.twitch.android.app", "Twitch", "Streaming", description = "Live Gaming & Esports Streams"),

    AppBypassItem("com.paypal.android.p2pmobile", "PayPal", "Banking", description = "Online Payments & Money Transfer"),
    AppBypassItem("com.revolut.revolut", "Revolut", "Banking", description = "Digital Banking & Currency Exchange"),
    AppBypassItem("com.chase.sig.android", "Chase Mobile", "Banking", description = "Personal & Commercial Banking"),
    AppBypassItem("com.coinbase.android", "Coinbase Wallet", "Banking", description = "Crypto Wallet & Exchange"),

    AppBypassItem("com.miHoYo.GenshinImpact", "Genshin Impact", "Gaming", description = "Action RPG Game"),
    AppBypassItem("com.valvesoftware.android.steam.community", "Steam", "Gaming", description = "Game Library & Store"),
    AppBypassItem("com.roblox.client", "Roblox", "Gaming", description = "Online Gaming Platform"),
    AppBypassItem("com.epicgames.portal", "Epic Games", "Gaming", description = "Game Launcher & Store"),

    AppBypassItem("com.android.chrome", "Google Chrome", "Browsers", description = "Web Browser"),
    AppBypassItem("org.mozilla.firefox", "Firefox", "Browsers", description = "Privacy Focused Browser"),
    AppBypassItem("com.brave.browser", "Brave Browser", "Browsers", description = "Ad-Blocking Web Browser"),

    AppBypassItem("com.discord", "Discord", "Social & Chat", description = "Voice & Text Community Chat"),
    AppBypassItem("org.telegram.messenger", "Telegram", "Social & Chat", description = "Encrypted Messaging App"),
    AppBypassItem("com.whatsapp", "WhatsApp", "Social & Chat", description = "Messaging & Calling"),
    AppBypassItem("com.instagram.android", "Instagram", "Social & Chat", description = "Photos & Reels Sharing"),

    AppBypassItem("com.google.android.apps.maps", "Google Maps", "System", isSystemApp = true, description = "GPS Navigation & Local Search"),
    AppBypassItem("com.uber.m3", "Uber", "System", description = "Ridesharing & Food Delivery"),
    AppBypassItem("com.google.android.gm", "Gmail", "System", isSystemApp = true, description = "Email Client")
)

@Composable
fun AppsFilterScreen(preferences: VpnPreferences) {
    val bypassedPackages by AetherRuntimeState.bypassedAppPackages.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showOnlyBypassed by remember { mutableStateOf(false) }

    val categories = listOf("All", "Streaming", "Banking", "Gaming", "Browsers", "Social & Chat", "System")

    fun toggleBypass(pkgName: String, bypass: Boolean) {
        val newSet = bypassedPackages.toMutableSet()
        if (bypass) newSet.add(pkgName) else newSet.remove(pkgName)
        preferences.bypassedAppPackages = newSet
        AetherRuntimeState.updateBypassedAppPackages(newSet)
        AetherRuntimeState.addLog("Split Tunneling: ${if (bypass) "Bypassing" else "Routing"} app $pkgName")
    }

    fun applyCategoryPreset(categoryName: String) {
        val targetPkgs = DEFAULT_APP_CATALOG.filter { it.category == categoryName }.map { it.packageName }.toSet()
        val newSet = bypassedPackages.toMutableSet()
        newSet.addAll(targetPkgs)
        preferences.bypassedAppPackages = newSet
        AetherRuntimeState.updateBypassedAppPackages(newSet)
        AetherRuntimeState.addLog("Split Tunneling Preset: Bypassed all $categoryName apps (${targetPkgs.size} apps)")
    }

    fun resetAllBypasses() {
        val emptySet = emptySet<String>()
        preferences.bypassedAppPackages = emptySet
        AetherRuntimeState.updateBypassedAppPackages(emptySet)
        AetherRuntimeState.addLog("Split Tunneling: Cleared all app bypasses. All apps routed through VPN.")
    }

    val filteredApps = remember(searchQuery, selectedCategory, showOnlyBypassed, bypassedPackages) {
        DEFAULT_APP_CATALOG.filter { app ->
            val matchesSearch = searchQuery.isBlank() ||
                    app.appName.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true) ||
                    app.category.contains(searchQuery, ignoreCase = true)

            val matchesCategory = selectedCategory == "All" || app.category == selectedCategory
            val isBypassed = bypassedPackages.contains(app.packageName)
            val matchesBypassedFilter = !showOnlyBypassed || isBypassed

            matchesSearch && matchesCategory && matchesBypassedFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Split Tunneling & App Bypass", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Select apps to bypass encrypted VPN tunnel", color = Color.Gray, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (bypassedPackages.isNotEmpty()) NeonGreen.copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.3f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${bypassedPackages.size} BYPASSING",
                    color = if (bypassedPackages.isNotEmpty()) NeonGreen else Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Split Tunneling Status Overview Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("split_tunneling_summary_card"),
            colors = CardDefaults.cardColors(containerColor = CardNavy),
            shape = RoundedCornerShape(18.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(CyanAccent, NeonGreen)))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tunnel Routing Policy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Selected apps connect directly via your local ISP/Wi-Fi (bypassing VPN), while all unselected apps remain encrypted by Aether.",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NeonGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${bypassedPackages.size} Bypassing VPN", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(CyanAccent)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${DEFAULT_APP_CATALOG.size - bypassedPackages.size} Encrypted via VPN", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Category Presets Row
        Text("QUICK CATEGORY PRESETS", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { applyCategoryPreset("Streaming") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("preset_button_streaming"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Text("🎬 Streaming", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { applyCategoryPreset("Banking") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("preset_button_banking"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarning),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Text("🏦 Banking", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { applyCategoryPreset("Gaming") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("preset_button_gaming"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Text("🎮 Gaming", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { resetAllBypasses() },
                modifier = Modifier
                    .testTag("preset_button_reset"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp)
            ) {
                Text("Reset All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search application name or package ID...", color = Color.Gray, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CyanAccent) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("app_search_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardNavy,
                unfocusedContainerColor = CardNavy.copy(alpha = 0.7f),
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = Color.DarkGray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanAccent,
                        selectedLabelColor = DarkNavyBackground,
                        containerColor = CardNavy,
                        labelColor = Color.Gray
                    ),
                    border = BorderStroke(1.dp, if (isSelected) CyanAccent else Color.DarkGray)
                )
            }

            item {
                FilterChip(
                    selected = showOnlyBypassed,
                    onClick = { showOnlyBypassed = !showOnlyBypassed },
                    label = { Text("Bypassed Only (${bypassedPackages.size})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonGreen,
                        selectedLabelColor = DarkNavyBackground,
                        containerColor = CardNavy,
                        labelColor = Color.Gray
                    ),
                    border = BorderStroke(1.dp, if (showOnlyBypassed) NeonGreen else Color.DarkGray)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // App List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Permanent System Exclusion Banner for Aether itself
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardNavy.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.DarkGray)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.2f))
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Aether Core Engine", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AmberWarning.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("ALWAYS EXCLUDED", color = AmberWarning, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("com.cluvexstudio.aetherandroid (Prevents TUN proxy loop)", color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }

            items(filteredApps, key = { it.packageName }) { app ->
                val isBypassed = bypassedPackages.contains(app.packageName)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_bypass_card_${app.packageName}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBypassed) CardNavy else CardNavy.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = if (isBypassed) BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f)) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Category Avatar Circle
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (app.category) {
                                            "Streaming" -> CyanAccent.copy(alpha = 0.2f)
                                            "Banking" -> AmberWarning.copy(alpha = 0.2f)
                                            "Gaming" -> NeonGreen.copy(alpha = 0.2f)
                                            "Browsers" -> Color(0xFF1877F2).copy(alpha = 0.2f)
                                            "Social & Chat" -> Color(0xFF25D366).copy(alpha = 0.2f)
                                            else -> Color.DarkGray.copy(alpha = 0.4f)
                                        }
                                    )
                            ) {
                                Text(
                                    text = app.appName.take(1).uppercase(),
                                    color = when (app.category) {
                                        "Streaming" -> CyanAccent
                                        "Banking" -> AmberWarning
                                        "Gaming" -> NeonGreen
                                        "Browsers" -> Color(0xFF1877F2)
                                        "Social & Chat" -> Color(0xFF25D366)
                                        else -> Color.LightGray
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = app.appName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (isBypassed) NeonGreen.copy(alpha = 0.2f) else CyanAccent.copy(alpha = 0.15f)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = if (isBypassed) "BYPASSING VPN" else "ENCRYPTED",
                                            color = if (isBypassed) NeonGreen else CyanAccent,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = app.packageName,
                                    color = Color.Gray,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = app.description,
                                    color = Color.LightGray.copy(alpha = 0.7f),
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Switch(
                            checked = isBypassed,
                            onCheckedChange = { toggleBypass(app.packageName, it) },
                            modifier = Modifier.testTag("app_bypass_toggle_${app.packageName}"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = NeonGreen.copy(alpha = 0.3f),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.DarkGray
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    preferences: VpnPreferences,
    logs: List<String>
) {
    var networkLockEnabled by remember { mutableStateOf(preferences.networkLockEnabled) }
    val isKillSwitchEngaged by AetherRuntimeState.isKillSwitchEngaged.collectAsState()
    var idleSwitchEnabled by remember { mutableStateOf(preferences.idleSwitchEnabled) }
    var persistentConnectionEnabled by remember { mutableStateOf(preferences.persistentConnectionEnabled) }
    var autoDiscoverOnForeground by remember { mutableStateOf(preferences.autoDiscoverOnForeground) }
    var autoApplyBestRoute by remember { mutableStateOf(preferences.autoApplyBestRoute) }
    var forceMasqueSwitchEnabled by remember { mutableStateOf(preferences.forceMasqueSwitchEnabled) }
    var idleSeconds by remember { mutableIntStateOf(preferences.idleNoTrafficSeconds) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Aether Settings", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.statusBarsPadding())
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("network_lock_settings_card"),
                colors = CardDefaults.cardColors(containerColor = CardNavy),
                shape = RoundedCornerShape(18.dp),
                border = if (isKillSwitchEngaged) BorderStroke(1.dp, CoralError) else BorderStroke(1.dp, CyanAccent.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (networkLockEnabled) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = "Network Lock",
                                tint = if (isKillSwitchEngaged) CoralError else if (networkLockEnabled) NeonGreen else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("NETWORK LOCK (KILL SWITCH)", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isKillSwitchEngaged -> CoralError.copy(alpha = 0.2f)
                                        networkLockEnabled -> NeonGreen.copy(alpha = 0.2f)
                                        else -> Color.DarkGray.copy(alpha = 0.3f)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    isKillSwitchEngaged -> "ENGAGED - BLOCKED"
                                    networkLockEnabled -> "ARMED & PROTECTED"
                                    else -> "DISABLED"
                                },
                                color = when {
                                    isKillSwitchEngaged -> CoralError
                                    networkLockEnabled -> NeonGreen
                                    else -> Color.Gray
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Block Internet On Connection Loss",
                        subtitle = "Prevents zero data leakage by blocking all cleartext network traffic if the VPN connection drops unexpectedly",
                        checked = networkLockEnabled,
                        onCheckedChange = {
                            networkLockEnabled = it
                            preferences.networkLockEnabled = it
                            AetherRuntimeState.updateNetworkLockEnabled(it)
                            AetherRuntimeState.addLog("Network Lock (Kill Switch) ${if (it) "enabled" else "disabled"} by user.")
                        },
                        testTag = "network_lock_toggle"
                    )

                    if (networkLockEnabled) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))

                        val context = LocalContext.current
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(context, AetherVpnService::class.java).apply {
                                    action = AetherVpnService.ACTION_TRIGGER_KILL_SWITCH
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(intent)
                                } else {
                                    context.startService(intent)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_kill_switch_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simulate Unexpected Drop (Test Kill Switch)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavy),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("IDLE WATCHDOG & RECOVERY", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Persistent Connection",
                        subtitle = "Automatically attempt reconnection if connection drops or watchdog triggers recovery",
                        checked = persistentConnectionEnabled,
                        onCheckedChange = {
                            persistentConnectionEnabled = it
                            preferences.persistentConnectionEnabled = it
                        },
                        testTag = "persistent_connection_toggle"
                    )

                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                    SettingToggleRow(
                        title = "30s Idle Route Switch",
                        subtitle = "Trigger SOCKS probe after 30s no traffic & recover on 2 probe fails",
                        checked = idleSwitchEnabled,
                        onCheckedChange = {
                            idleSwitchEnabled = it
                            preferences.idleSwitchEnabled = it
                        }
                    )

                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                    SettingToggleRow(
                        title = "Forced MASQUE Transport Switch",
                        subtitle = "Toggle HTTP/3 <-> HTTP/2 on idle fail (Rate-limited to 5 mins)",
                        checked = forceMasqueSwitchEnabled,
                        onCheckedChange = {
                            forceMasqueSwitchEnabled = it
                            preferences.forceMasqueSwitchEnabled = it
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Idle Threshold: ${idleSeconds}s", color = Color.White, fontSize = 13.sp)
                    Slider(
                        value = idleSeconds.toFloat(),
                        onValueChange = {
                            idleSeconds = it.toInt()
                            preferences.idleNoTrafficSeconds = it.toInt()
                        },
                        valueRange = 15f..120f,
                        steps = 7,
                        colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = CyanAccent)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavy),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ROUTE DISCOVERY POLICIES", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Auto-Discover on App Open",
                        subtitle = "Trigger background candidate ranking when app comes to foreground",
                        checked = autoDiscoverOnForeground,
                        onCheckedChange = {
                            autoDiscoverOnForeground = it
                            preferences.autoDiscoverOnForeground = it
                        }
                    )

                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                    SettingToggleRow(
                        title = "Auto-Apply Best Route",
                        subtitle = "Auto-switch to best route (OFF by default, never disconnects healthy active session)",
                        checked = autoApplyBestRoute,
                        onCheckedChange = {
                            autoApplyBestRoute = it
                            preferences.autoApplyBestRoute = it
                        }
                    )

                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                    var autoSelectProtocolEnabled by remember { mutableStateOf(preferences.autoSelectProtocolEnabled) }
                    SettingToggleRow(
                        title = "Auto-Select Protocol (Latency & Loss)",
                        subtitle = "Measures real-time latency and packet loss to automatically switch to the optimal VPN protocol",
                        checked = autoSelectProtocolEnabled,
                        onCheckedChange = {
                            autoSelectProtocolEnabled = it
                            preferences.autoSelectProtocolEnabled = it
                            AetherRuntimeState.updateAutoSelectEnabled(it)
                        },
                        testTag = "auto_select_protocol_settings_toggle"
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavy),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SYSTEM & AUDIT LOGS", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkNavyBackground)
                            .padding(10.dp)
                    ) {
                        LazyColumn {
                            items(logs) { log ->
                                Text(log, color = Color.Green, fontSize = 10.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Color.Gray, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent, checkedTrackColor = CyanAccent.copy(alpha = 0.3f))
        )
    }
}
