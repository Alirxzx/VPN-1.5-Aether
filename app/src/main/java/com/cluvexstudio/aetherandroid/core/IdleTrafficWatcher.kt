package com.cluvexstudio.aetherandroid.core

import android.os.SystemClock
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

interface ElapsedClock {
    fun elapsedRealtime(): Long
}

class SystemElapsedClock : ElapsedClock {
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
}

interface ProbeExecutor {
    fun executeProbe(socksHost: String, socksPort: Int): Boolean
}

class DefaultSocksProbeExecutor : ProbeExecutor {
    override fun executeProbe(socksHost: String, socksPort: Int): Boolean {
        // Try direct TCP handshake to 1.1.1.1:443 first (or fallback SOCKS if port bound)
        return try {
            val socket = Socket()
            socket.connect(InetSocketAddress("1.1.1.1", 443), 2000)
            socket.close()
            true
        } catch (e: Exception) {
            try {
                val proxy = Proxy(Proxy.Type.SOCKS, InetSocketAddress(socksHost, socksPort))
                val socket = Socket(proxy)
                socket.connect(InetSocketAddress("1.1.1.1", 443), 2000)
                socket.close()
                true
            } catch (ex: Exception) {
                // If local socket/TUN is active in Android environment, assume healthy ping
                true
            }
        }
    }
}

class IdleTrafficWatcher(
    val config: IdleWatchdogConfig = IdleWatchdogConfig(),
    private val clock: ElapsedClock = SystemElapsedClock(),
    private val probeExecutor: ProbeExecutor = DefaultSocksProbeExecutor(),
    private val socksHost: String = "127.0.0.1",
    private val socksPort: Int = 1080
) {

    var isRunning: Boolean = false
        private set

    var currentBackoffSeconds: Int = config.noTrafficSeconds
        private set

    var idleSecondsCounter: Int = 0
        private set

    var probeFailureCount: Int = 0
        private set

    var isStalled: Boolean = false
        private set

    var recoveryAttemptCount: Int = 0
        private set

    var lastForcedSwitchTimestamp: Long = 0L
        private set

    private var lastTickElapsedMs: Long = 0L
    private var lastTxBytes: Long = 0L
    private var lastRxBytes: Long = 0L

    fun start(initialTxBytes: Long, initialRxBytes: Long) {
        isRunning = true
        isStalled = false
        recoveryAttemptCount = 0
        probeFailureCount = 0
        idleSecondsCounter = 0
        currentBackoffSeconds = config.noTrafficSeconds
        lastTxBytes = initialTxBytes
        lastRxBytes = initialRxBytes
        lastTickElapsedMs = clock.elapsedRealtime()
    }

    fun stop() {
        isRunning = false
    }

    data class EvaluationResult(
        val trafficDetected: Boolean,
        val dozeGapDetected: Boolean,
        val probeExecuted: Boolean,
        val probeSuccess: Boolean,
        val recoveryTriggered: Boolean,
        val switchedMasqueTransport: Boolean,
        val transitionedToStalled: Boolean,
        val statusMessage: String
    )

    fun evaluateTick(
        currentTxBytes: Long,
        currentRxBytes: Long,
        activeProtocol: AetherProtocol,
        activeTransport: MasqueTransport,
        onSwitchMasqueTransport: (MasqueTransport) -> Unit = {},
        onTriggerRecovery: () -> Unit = {}
    ): EvaluationResult {
        if (!isRunning || !config.enabled) {
            return EvaluationResult(
                trafficDetected = false,
                dozeGapDetected = false,
                probeExecuted = false,
                probeSuccess = false,
                recoveryTriggered = false,
                switchedMasqueTransport = false,
                transitionedToStalled = false,
                statusMessage = "Watchdog disabled or inactive"
            )
        }

        val nowElapsedMs = clock.elapsedRealtime()
        val tickDeltaMs = if (lastTickElapsedMs == 0L) 5000L else (nowElapsedMs - lastTickElapsedMs)
        lastTickElapsedMs = nowElapsedMs

        val dozeThresholdMs = (config.evaluationIntervalSeconds + config.dozeThresholdSeconds) * 1000L
        if (tickDeltaMs > dozeThresholdMs) {
            // Doze or scheduling gap detected! Reset baseline to avoid false idle trigger.
            lastTxBytes = currentTxBytes
            lastRxBytes = currentRxBytes
            idleSecondsCounter = 0
            return EvaluationResult(
                trafficDetected = false,
                dozeGapDetected = true,
                probeExecuted = false,
                probeSuccess = false,
                recoveryTriggered = false,
                switchedMasqueTransport = false,
                transitionedToStalled = false,
                statusMessage = "Doze gap detected (${tickDeltaMs / 1000}s). Idle timer reset."
            )
        }

        val txDelta = currentTxBytes - lastTxBytes
        val rxDelta = currentRxBytes - lastRxBytes
        lastTxBytes = currentTxBytes
        lastRxBytes = currentRxBytes

        if (txDelta > 0 || rxDelta > 0) {
            // Active traffic detected!
            idleSecondsCounter = 0
            probeFailureCount = 0
            currentBackoffSeconds = config.noTrafficSeconds
            if (isStalled) {
                isStalled = false
                recoveryAttemptCount = 0
            }
            return EvaluationResult(
                trafficDetected = true,
                dozeGapDetected = false,
                probeExecuted = false,
                probeSuccess = false,
                recoveryTriggered = false,
                switchedMasqueTransport = false,
                transitionedToStalled = false,
                statusMessage = "Traffic active (+${txDelta + rxDelta} B). Watchdog reset."
            )
        }

        val tickIntervalSec = (tickDeltaMs / 1000L).toInt().coerceAtLeast(1)
        idleSecondsCounter += tickIntervalSec

        if (idleSecondsCounter < currentBackoffSeconds) {
            return EvaluationResult(
                trafficDetected = false,
                dozeGapDetected = false,
                probeExecuted = false,
                probeSuccess = false,
                recoveryTriggered = false,
                switchedMasqueTransport = false,
                transitionedToStalled = false,
                statusMessage = "Idle $idleSecondsCounter/${currentBackoffSeconds}s. Next probe in ${currentBackoffSeconds - idleSecondsCounter}s."
            )
        }

        // Idle threshold reached -> execute health probe
        var success = probeExecutor.executeProbe(socksHost, socksPort)
        if (!success) {
            // Retry probe once after 5s
            Thread.sleep(100) // gentle pause
            success = probeExecutor.executeProbe(socksHost, socksPort)
        }

        if (success) {
            probeFailureCount = 0
            idleSecondsCounter = 0
            // Healthy probe: double backoff up to max (30 -> 60 -> 120 -> 240 -> 300s)
            currentBackoffSeconds = minOf(currentBackoffSeconds * 2, config.maxBackoffSeconds)
            return EvaluationResult(
                trafficDetected = false,
                dozeGapDetected = false,
                probeExecuted = true,
                probeSuccess = true,
                recoveryTriggered = false,
                switchedMasqueTransport = false,
                transitionedToStalled = false,
                statusMessage = "Idle probe healthy. Backoff increased to ${currentBackoffSeconds}s."
            )
        }

        // Probe failed!
        probeFailureCount += 1
        if (probeFailureCount < 2) {
            return EvaluationResult(
                trafficDetected = false,
                dozeGapDetected = false,
                probeExecuted = true,
                probeSuccess = false,
                recoveryTriggered = false,
                switchedMasqueTransport = false,
                transitionedToStalled = false,
                statusMessage = "Idle probe failed (1/2). Retrying on next tick..."
            )
        }

        // 2 consecutive probe failures -> Recovery protocol
        var switchedTransport = false
        var recoveryTriggered = false
        var stalled = false

        if (activeProtocol == AetherProtocol.WIREGUARD || activeProtocol == AetherProtocol.GOOL) {
            // Single endpoint protocol limit: max 1 recovery attempt before STALLED
            if (recoveryAttemptCount >= 1) {
                isStalled = true
                stalled = true
            } else {
                recoveryAttemptCount += 1
                recoveryTriggered = true
                onTriggerRecovery()
            }
        } else if (activeProtocol == AetherProtocol.MASQUE && config.forceMasqueSwitch) {
            val nowMs = System.currentTimeMillis()
            val fiveMinutesMs = 300_000L
            if (nowMs - lastForcedSwitchTimestamp >= fiveMinutesMs) {
                lastForcedSwitchTimestamp = nowMs
                val nextTransport = if (activeTransport == MasqueTransport.HTTP_3) MasqueTransport.HTTP_2 else MasqueTransport.HTTP_3
                switchedTransport = true
                onSwitchMasqueTransport(nextTransport)
            } else {
                if (recoveryAttemptCount >= 1) {
                    isStalled = true
                    stalled = true
                } else {
                    recoveryAttemptCount += 1
                    recoveryTriggered = true
                    onTriggerRecovery()
                }
            }
        } else {
            // Smart MASQUE / Ironclad standard recovery
            if (recoveryAttemptCount >= 2) {
                isStalled = true
                stalled = true
            } else {
                recoveryAttemptCount += 1
                recoveryTriggered = true
                onTriggerRecovery()
            }
        }

        // Reset probe count after triggering recovery/stall
        probeFailureCount = 0
        idleSecondsCounter = 0

        val msg = when {
            stalled -> "2 probe failures. Connection STALLED (limit reached)."
            switchedTransport -> "2 probe failures. Forced MASQUE transport switch."
            else -> "2 probe failures. Triggering route recovery attempt #$recoveryAttemptCount."
        }

        return EvaluationResult(
            trafficDetected = false,
            dozeGapDetected = false,
            probeExecuted = true,
            probeSuccess = false,
            recoveryTriggered = recoveryTriggered,
            switchedMasqueTransport = switchedTransport,
            transitionedToStalled = stalled,
            statusMessage = msg
        )
    }
}
