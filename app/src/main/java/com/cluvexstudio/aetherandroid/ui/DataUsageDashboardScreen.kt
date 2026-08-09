package com.cluvexstudio.aetherandroid.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cluvexstudio.aetherandroid.core.ConnectionStats
import com.cluvexstudio.aetherandroid.data.DailyDataUsage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DataUsageDashboardScreen(
    dailyUsageList: List<DailyDataUsage>,
    currentStats: ConnectionStats,
    onClearData: () -> Unit,
    onSeedSampleData: () -> Unit
) {
    val totalSentAllTime = dailyUsageList.sumOf { it.bytesSent }
    val totalReceivedAllTime = dailyUsageList.sumOf { it.bytesReceived }
    val grandTotalAllTime = totalSentAllTime + totalReceivedAllTime

    val peakDayBytes = dailyUsageList.maxOfOrNull { it.totalBytes } ?: 1L
    val avgDailyBytes = if (dailyUsageList.isNotEmpty()) grandTotalAllTime / dailyUsageList.size else 0L

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dashboard Title Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("data_usage_header_card"),
                colors = CardDefaults.cardColors(containerColor = CardNavy),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Storage, contentDescription = "Data Storage", tint = CyanAccent, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("DATA USAGE DASHBOARD", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Local Room Database Persistence", color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("ROOM ACTIVE", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Grand Total Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            title = "TOTAL TRAFFIC",
                            value = formatBytes(grandTotalAllTime),
                            subtitle = "${dailyUsageList.size} Days Tracked",
                            icon = Icons.Default.SwapVert,
                            accentColor = CyanAccent,
                            modifier = Modifier.weight(1f)
                        )

                        StatTile(
                            title = "DAILY AVERAGE",
                            value = formatBytes(avgDailyBytes),
                            subtitle = "Peak: ${formatBytes(peakDayBytes)}",
                            icon = Icons.Default.BarChart,
                            accentColor = NeonGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Sent vs Received Summary Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("data_usage_sent_recv_card"),
                colors = CardDefaults.cardColors(containerColor = CardNavy),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ALL-TIME BANDWIDTH BREAKDOWN", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Sent", tint = NeonGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("Total Sent (Upload)", color = Color.LightGray, fontSize = 11.sp)
                                Text(formatBytes(totalSentAllTime), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Received", tint = CyanAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total Received (Download)", color = Color.LightGray, fontSize = 11.sp)
                                Text(formatBytes(totalReceivedAllTime), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Ratio Bar
                    val sentRatio = if (grandTotalAllTime > 0) totalSentAllTime.toFloat() / grandTotalAllTime else 0.5f
                    val animatedSentRatio by animateFloatAsState(
                        targetValue = sentRatio,
                        animationSpec = tween(durationMillis = 800),
                        label = "sentRatio"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(CyanAccent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedSentRatio)
                                .background(NeonGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${(sentRatio * 100).toInt()}% Sent", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${((1f - sentRatio) * 100).toInt()}% Received", color = CyanAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Daily Visual Bar Chart Breakdown Card
        if (dailyUsageList.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("data_usage_chart_card"),
                    colors = CardDefaults.cardColors(containerColor = CardNavy),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("7-DAY USAGE TREND CHART", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Daily transfer volume stored in Room SQLite", color = Color.Gray, fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(16.dp))

                        val chartDays = dailyUsageList.take(7).reversed()
                        val maxInChart = chartDays.maxOfOrNull { it.totalBytes } ?: 1L

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            chartDays.forEach { usage ->
                                val heightRatio = if (maxInChart > 0) usage.totalBytes.toFloat() / maxInChart else 0.05f
                                val animatedHeight by animateFloatAsState(
                                    targetValue = heightRatio.coerceAtLeast(0.08f),
                                    animationSpec = tween(durationMillis = 600),
                                    label = "barHeight"
                                )

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = formatBytesCompact(usage.totalBytes),
                                        color = Color.LightGray,
                                        fontSize = 8.sp,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(18.dp)
                                            .fillMaxHeight(animatedHeight)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(
                                                if (usage.dateIso == SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) {
                                                    CyanAccent
                                                } else {
                                                    CyanAccent.copy(alpha = 0.5f)
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = formatDayLabel(usage.dateIso),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily List Breakdown Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAILY BREAKDOWN RECORDS (${dailyUsageList.size})",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                Row {
                    OutlinedButton(
                        onClick = onSeedSampleData,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("seed_sample_data_button"),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Seed Past Days", color = CyanAccent, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onClearData,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("clear_usage_data_button"),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = CoralError, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear", color = CoralError, fontSize = 10.sp)
                    }
                }
            }
        }

        // Daily Items List
        if (dailyUsageList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardNavy),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No data usage recorded yet", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Connect to VPN to record real-time traffic to Room DB", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onSeedSampleData,
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Generate Sample Data", color = DarkNavyBackground, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            items(dailyUsageList, key = { it.dateIso }) { usage ->
                DailyUsageRowItem(usage = usage, peakBytes = peakDayBytes)
            }
        }
    }
}

@Composable
fun DailyUsageRowItem(usage: DailyDataUsage, peakBytes: Long) {
    val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val isToday = usage.dateIso == todayIso

    val ratio = if (peakBytes > 0) usage.totalBytes.toFloat() / peakBytes else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_usage_item_${usage.dateIso}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) CardNavy else CardNavy.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(14.dp),
        border = if (isToday) BorderStroke(1.dp, CyanAccent) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isToday) CyanAccent.copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = formatDayLabel(usage.dateIso),
                            color = if (isToday) CyanAccent else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatFullDateLabel(usage.dateIso),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (isToday) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NeonGreen.copy(alpha = 0.2f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text("TODAY", color = NeonGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = "Last sync: ${SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(usage.lastUpdatedTimestamp))}",
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }

                Text(
                    text = formatBytes(usage.totalBytes),
                    color = if (isToday) CyanAccent else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Relative Usage Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(DarkNavyBackground)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(ratio.coerceIn(0.02f, 1f))
                        .background(if (isToday) CyanAccent else NeonGreen.copy(alpha = 0.7f))
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Sent", tint = NeonGreen, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Sent: ${formatBytes(usage.bytesSent)}", color = Color.LightGray, fontSize = 11.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = "Received", tint = CyanAccent, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Recv: ${formatBytes(usage.bytesReceived)}", color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun StatTile(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DarkNavyBackground)
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, color = Color.Gray, fontSize = 10.sp)
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.2f GB", gb)
}

fun formatBytesCompact(bytes: Long): String {
    if (bytes < 1024 * 1024) return "${bytes / 1024}K"
    val mb = bytes / (1024.0 * 1024.0)
    if (mb < 1000) return String.format(Locale.US, "%.0fM", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.1fG", gb)
}

fun formatDayLabel(dateIso: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(dateIso)
        if (date != null) {
            SimpleDateFormat("EEE", Locale.US).format(date)
        } else {
            dateIso.takeLast(2)
        }
    } catch (e: Exception) {
        dateIso.takeLast(2)
    }
}

fun formatFullDateLabel(dateIso: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(dateIso)
        if (date != null) {
            SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
        } else {
            dateIso
        }
    } catch (e: Exception) {
        dateIso
    }
}
