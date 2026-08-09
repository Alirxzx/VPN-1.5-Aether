package com.cluvexstudio.aetherandroid.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_data_usage")
data class DailyDataUsage(
    @PrimaryKey
    val dateIso: String, // Format: YYYY-MM-DD
    val bytesSent: Long = 0L,
    val bytesReceived: Long = 0L,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
) {
    val totalBytes: Long
        get() = bytesSent + bytesReceived
}
