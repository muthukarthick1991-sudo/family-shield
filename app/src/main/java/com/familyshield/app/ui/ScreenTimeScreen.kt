package com.familyshield.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.familyshield.app.child.DayUsage
import com.familyshield.app.child.UsageCollector
import com.familyshield.app.child.WeeklyUsageCollector

/**
 * Weekly screen-time report with a simple bar chart drawn on a Canvas (no chart
 * library needed). Reads only total foreground minutes per day.
 */
@Composable
fun ScreenTimeScreen(nav: NavController) {
    val context = LocalContext.current
    val hasAccess = remember { UsageCollector.hasUsageAccess(context) }
    val week = remember { if (hasAccess) WeeklyUsageCollector.lastSevenDays(context) else emptyList() }
    val todayTop = remember { if (hasAccess) UsageCollector.todayUsage(context).take(6) else emptyList() }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Screen time", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        if (!hasAccess) {
            Text("Grant Usage Access to see screen-time reports.",
                style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            WeekBarChart(week)
            Spacer(Modifier.height(8.dp))
            val avg = if (week.isNotEmpty()) week.sumOf { it.minutes } / week.size else 0
            Text("Daily average: ${fmtMin(avg)}", style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(24.dp))
            Text("Top apps today", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (todayTop.isEmpty()) Text("No usage recorded yet today.",
                style = MaterialTheme.typography.bodySmall)
            todayTop.forEach { app ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(app.label, Modifier.weight(1f))
                    Text(fmtMin((app.foregroundMillis / 60000L).toInt()),
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = { nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Back") }
    }
}

@Composable
private fun WeekBarChart(week: List<DayUsage>) {
    if (week.isEmpty()) { Text("No data."); return }
    val maxMin = (week.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)
    val barColor = MaterialTheme.colorScheme.primary
    val labels = week.map { it.label }

    Column {
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            val n = week.size
            val gap = 12.dp.toPx()
            val barW = (size.width - gap * (n - 1)) / n
            week.forEachIndexed { i, d ->
                val h = size.height * (d.minutes.toFloat() / maxMin)
                val x = i * (barW + gap)
                drawRect(
                    color = barColor,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { Text(it, style = MaterialTheme.typography.labelSmall, color = Color.Gray) }
        }
    }
}

private fun fmtMin(min: Int): String =
    if (min >= 60) "${min / 60}h ${min % 60}m" else "${min}m"
