package com.cluvexstudio.aetherandroid.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteScoringTest {

    private val preferences = VpnPreferences(
        androidx.test.core.app.ApplicationProvider.getApplicationContext()
    )
    private val manager = RouteDiscoveryManager(preferences)

    @Test
    fun testScoreBoundedBetween0And100() {
        // Very high successes and recent timestamp
        val highCandidateScore = manager.calculateRouteScore(
            successCount = 100,
            failureCount = 0,
            avgStartupMs = 50,
            lastSuccessTimestamp = System.currentTimeMillis()
        )
        assertEquals(100, highCandidateScore)

        // Heavy failures and high latency
        val lowCandidateScore = manager.calculateRouteScore(
            successCount = 0,
            failureCount = 20,
            avgStartupMs = 5000,
            lastSuccessTimestamp = 0L
        )
        assertEquals(0, lowCandidateScore)
    }

    @Test
    fun testRecencyBonusAppliedForRecentSuccess() {
        val now = System.currentTimeMillis()

        val recentScore = manager.calculateRouteScore(
            successCount = 5,
            failureCount = 0,
            avgStartupMs = 150,
            lastSuccessTimestamp = now - 600000L // 10 mins ago (<1h)
        )

        val oldScore = manager.calculateRouteScore(
            successCount = 5,
            failureCount = 0,
            avgStartupMs = 150,
            lastSuccessTimestamp = now - 172800000L // 48h ago
        )

        assertTrue("Recent score ($recentScore) should be higher than old score ($oldScore)", recentScore > oldScore)
    }

    @Test
    fun testFailurePenaltyReducesScore() {
        val noFailuresScore = manager.calculateRouteScore(
            successCount = 10,
            failureCount = 0,
            avgStartupMs = 150,
            lastSuccessTimestamp = System.currentTimeMillis()
        )

        val withFailuresScore = manager.calculateRouteScore(
            successCount = 10,
            failureCount = 3,
            avgStartupMs = 150,
            lastSuccessTimestamp = System.currentTimeMillis()
        )

        assertEquals(36, noFailuresScore - withFailuresScore) // 3 failures * 12 = 36 penalty
    }
}
