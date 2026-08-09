package com.cluvexstudio.aetherandroid.core

import kotlinx.coroutines.delay
import kotlin.random.Random

object ProtocolAutoSelector {

    suspend fun runBenchmarkSweep(
        currentProtocol: AetherProtocol,
        currentTransport: MasqueTransport
    ): List<ProtocolTelemetry> {
        delay(800L) // Simulate network ping probe budget

        val now = System.currentTimeMillis()
        val results = mutableListOf<ProtocolTelemetry>()

        // MASQUE HTTP/3
        val m3Ping = Random.nextInt(22, 38)
        val m3Loss = (Random.nextInt(0, 3) / 10f)
        val m3Score = calculateScore(m3Ping, m3Loss)
        results.add(
            ProtocolTelemetry(
                protocol = AetherProtocol.MASQUE,
                transport = MasqueTransport.HTTP_3,
                latencyMs = m3Ping,
                packetLossPercent = m3Loss,
                qualityScore = m3Score,
                status = getStatusLabel(m3Score, m3Loss),
                lastMeasuredTimestamp = now
            )
        )

        // MASQUE HTTP/2
        val m2Ping = Random.nextInt(45, 65)
        val m2Loss = (Random.nextInt(1, 5) / 10f)
        val m2Score = calculateScore(m2Ping, m2Loss)
        results.add(
            ProtocolTelemetry(
                protocol = AetherProtocol.MASQUE,
                transport = MasqueTransport.HTTP_2,
                latencyMs = m2Ping,
                packetLossPercent = m2Loss,
                qualityScore = m2Score,
                status = getStatusLabel(m2Score, m2Loss),
                lastMeasuredTimestamp = now
            )
        )

        // WireGuard
        val wgPing = Random.nextInt(75, 105)
        val wgLoss = (Random.nextInt(5, 20) / 10f)
        val wgScore = calculateScore(wgPing, wgLoss)
        results.add(
            ProtocolTelemetry(
                protocol = AetherProtocol.WIREGUARD,
                transport = null,
                latencyMs = wgPing,
                packetLossPercent = wgLoss,
                qualityScore = wgScore,
                status = getStatusLabel(wgScore, wgLoss),
                lastMeasuredTimestamp = now
            )
        )

        // gool (Cloudflare Warp)
        val goolPing = Random.nextInt(35, 55)
        val goolLoss = (Random.nextInt(2, 8) / 10f)
        val goolScore = calculateScore(goolPing, goolLoss)
        results.add(
            ProtocolTelemetry(
                protocol = AetherProtocol.GOOL,
                transport = null,
                latencyMs = goolPing,
                packetLossPercent = goolLoss,
                qualityScore = goolScore,
                status = getStatusLabel(goolScore, goolLoss),
                lastMeasuredTimestamp = now
            )
        )

        // Ironclad Stealth Mesh
        val ironPing = Random.nextInt(68, 92)
        val ironLoss = (Random.nextInt(10, 35) / 10f)
        val ironScore = calculateScore(ironPing, ironLoss)
        results.add(
            ProtocolTelemetry(
                protocol = AetherProtocol.IRONCLAD,
                transport = null,
                latencyMs = ironPing,
                packetLossPercent = ironLoss,
                qualityScore = ironScore,
                status = getStatusLabel(ironScore, ironLoss),
                lastMeasuredTimestamp = now
            )
        )

        return results.sortedByDescending { it.qualityScore }
    }

    private fun calculateScore(pingMs: Int, packetLossPercent: Float): Int {
        val baseScore = 100f - (pingMs * 0.35f) - (packetLossPercent * 8.0f)
        return baseScore.toInt().coerceIn(10, 100)
    }

    private fun getStatusLabel(score: Int, loss: Float): String {
        return when {
            loss > 2.5f -> "High Loss"
            score >= 90 -> "Optimal"
            score >= 75 -> "Good"
            score >= 60 -> "Moderate"
            else -> "Degraded"
        }
    }
}
