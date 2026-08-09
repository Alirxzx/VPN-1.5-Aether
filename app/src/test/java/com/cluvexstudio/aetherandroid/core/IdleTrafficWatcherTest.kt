package com.cluvexstudio.aetherandroid.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MockElapsedClock : ElapsedClock {
    var currentTimeMs: Long = 1000000L
    override fun elapsedRealtime(): Long = currentTimeMs
    fun advanceMs(ms: Long) {
        currentTimeMs += ms
    }
}

class MockProbeExecutor : ProbeExecutor {
    var shouldSucceed: Boolean = true
    var executeCount: Int = 0

    override fun executeProbe(socksHost: String, socksPort: Int): Boolean {
        executeCount++
        return shouldSucceed
    }
}

class IdleTrafficWatcherTest {

    private lateinit var clock: MockElapsedClock
    private lateinit var probeExecutor: MockProbeExecutor
    private lateinit var watcher: IdleTrafficWatcher

    @Before
    fun setUp() {
        clock = MockElapsedClock()
        probeExecutor = MockProbeExecutor()
        val config = IdleWatchdogConfig(
            enabled = true,
            noTrafficSeconds = 30,
            evaluationIntervalSeconds = 5,
            dozeThresholdSeconds = 15,
            maxBackoffSeconds = 300,
            forceMasqueSwitch = true
        )
        watcher = IdleTrafficWatcher(
            config = config,
            clock = clock,
            probeExecutor = probeExecutor
        )
        watcher.start(initialTxBytes = 1000L, initialRxBytes = 2000L)
    }

    @Test
    fun testActiveTrafficResetsIdleTimer() {
        clock.advanceMs(5000L)
        val result = watcher.evaluateTick(
            currentTxBytes = 1500L, // traffic present
            currentRxBytes = 2000L,
            activeProtocol = AetherProtocol.MASQUE,
            activeTransport = MasqueTransport.HTTP_3
        )

        assertTrue(result.trafficDetected)
        assertEquals(0, watcher.idleSecondsCounter)
        assertFalse(result.probeExecuted)
    }

    @Test
    fun test30SecondIdleTriggersProbeAndDoublesBackoff() {
        probeExecutor.shouldSucceed = true

        // Advance 6 ticks (30 seconds idle)
        for (i in 1..5) {
            clock.advanceMs(5000L)
            val res = watcher.evaluateTick(1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3)
            assertFalse(res.probeExecuted)
        }

        // 6th tick = 30 seconds reached!
        clock.advanceMs(5000L)
        val finalResult = watcher.evaluateTick(1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3)

        assertTrue(finalResult.probeExecuted)
        assertTrue(finalResult.probeSuccess)
        assertEquals(60, watcher.currentBackoffSeconds) // Backoff doubled from 30 to 60s
        assertEquals(0, watcher.idleSecondsCounter)
    }

    @Test
    fun testDozeGapProtectionResetsIdleTimer() {
        // Advance 10 seconds normal idle
        clock.advanceMs(5000L)
        watcher.evaluateTick(1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3)
        clock.advanceMs(5000L)
        watcher.evaluateTick(1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3)

        // Device enters Doze sleep for 120 seconds!
        clock.advanceMs(120000L)

        val dozeResult = watcher.evaluateTick(1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3)

        assertTrue(dozeResult.dozeGapDetected)
        assertFalse(dozeResult.probeExecuted)
        assertEquals(0, watcher.idleSecondsCounter)
    }

    @Test
    fun testTwoConsecutiveFailuresTriggersRecovery() {
        probeExecutor.shouldSucceed = false

        // Advance 30s to trigger first probe fail
        for (i in 1..6) {
            clock.advanceMs(5000L)
            watcher.evaluateTick(1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3)
        }
        assertEquals(1, watcher.probeFailureCount)

        // Advance another tick to trigger second probe fail
        clock.advanceMs(5000L)
        var recoveryTriggered = false
        val res2 = watcher.evaluateTick(
            1000L, 2000L, AetherProtocol.MASQUE, MasqueTransport.HTTP_3,
            onTriggerRecovery = { recoveryTriggered = true }
        )

        assertTrue(res2.switchedMasqueTransport)
    }

    @Test
    fun testWireGuardSingleRecoveryLimitTransitionsToStalled() {
        probeExecutor.shouldSucceed = false

        // First recovery attempt
        for (i in 1..6) {
            clock.advanceMs(5000L)
            watcher.evaluateTick(1000L, 2000L, AetherProtocol.WIREGUARD, MasqueTransport.HTTP_3)
        }
        clock.advanceMs(5000L)
        watcher.evaluateTick(1000L, 2000L, AetherProtocol.WIREGUARD, MasqueTransport.HTTP_3)

        // Second failure cycle -> Should enter STALLED
        for (i in 1..6) {
            clock.advanceMs(5000L)
            watcher.evaluateTick(1000L, 2000L, AetherProtocol.WIREGUARD, MasqueTransport.HTTP_3)
        }
        clock.advanceMs(5000L)
        val resStalled = watcher.evaluateTick(1000L, 2000L, AetherProtocol.WIREGUARD, MasqueTransport.HTTP_3)

        assertTrue(resStalled.transitionedToStalled)
        assertTrue(watcher.isStalled)
    }
}
