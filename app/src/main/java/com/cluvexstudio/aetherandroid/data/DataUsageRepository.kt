package com.cluvexstudio.aetherandroid.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DataUsageRepository(private val dao: DataUsageDao) {

    val allDailyUsage: Flow<List<DailyDataUsage>> = dao.getAllDailyUsage()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun getTodayIsoString(): String {
        return dateFormat.format(Date())
    }

    suspend fun recordUsageDelta(sentDelta: Long, receivedDelta: Long) {
        if (sentDelta <= 0 && receivedDelta <= 0) return
        val todayIso = getTodayIsoString()
        val currentRecord = dao.getDailyUsageForDateSync(todayIso)

        val updatedRecord = if (currentRecord != null) {
            currentRecord.copy(
                bytesSent = currentRecord.bytesSent + sentDelta,
                bytesReceived = currentRecord.bytesReceived + receivedDelta,
                lastUpdatedTimestamp = System.currentTimeMillis()
            )
        } else {
            DailyDataUsage(
                dateIso = todayIso,
                bytesSent = sentDelta,
                bytesReceived = receivedDelta,
                lastUpdatedTimestamp = System.currentTimeMillis()
            )
        }

        dao.insertOrUpdate(updatedRecord)
    }

    suspend fun recordAbsoluteTotal(totalSent: Long, totalReceived: Long) {
        val todayIso = getTodayIsoString()
        val currentRecord = dao.getDailyUsageForDateSync(todayIso)

        val updatedRecord = if (currentRecord != null) {
            val newSent = maxOf(currentRecord.bytesSent, totalSent)
            val newReceived = maxOf(currentRecord.bytesReceived, totalReceived)
            currentRecord.copy(
                bytesSent = newSent,
                bytesReceived = newReceived,
                lastUpdatedTimestamp = System.currentTimeMillis()
            )
        } else {
            DailyDataUsage(
                dateIso = todayIso,
                bytesSent = totalSent,
                bytesReceived = totalReceived,
                lastUpdatedTimestamp = System.currentTimeMillis()
            )
        }

        dao.insertOrUpdate(updatedRecord)
    }

    suspend fun seedSampleDataIfEmpty() {
        val list = allDailyUsage.firstOrNull()
        if (list.isNullOrEmpty()) {
            val calendar = Calendar.getInstance()
            // Generate sample data for past 7 days
            for (i in 6 downTo 1) {
                val pastCal = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -i)
                }
                val dateStr = dateFormat.format(pastCal.time)
                // Generate realistic VPN usage values
                val sent = (120 * 1024 * 1024L) + (i * 45 * 1024 * 1024L)
                val received = (850 * 1024 * 1024L) + (i * 120 * 1024 * 1024L)
                dao.insertOrUpdate(
                    DailyDataUsage(
                        dateIso = dateStr,
                        bytesSent = sent,
                        bytesReceived = received,
                        lastUpdatedTimestamp = pastCal.timeInMillis
                    )
                )
            }
            // Seed today initial
            val todayIso = getTodayIsoString()
            dao.insertOrUpdate(
                DailyDataUsage(
                    dateIso = todayIso,
                    bytesSent = 145 * 1024 * 1024L,
                    bytesReceived = 1120 * 1024 * 1024L,
                    lastUpdatedTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
