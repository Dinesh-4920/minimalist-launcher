package com.example.minimalistfocus

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.Calendar

data class AppUsageRow(
    val packageName: String,
    val appLabel: String,
    val totalTimeMs: Long
)

/**
 * Initial read-only usage implementation.
 *
 * UsageStatsManager aggregates are the first validation baseline. A later
 * event-session processor will be added after device tests establish OEM behaviour.
 */
class UsageReader(private val context: Context) {
    fun todayByApp(): List<AppUsageRow> {
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = System.currentTimeMillis()

        val stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            ?: return emptyList()

        val totals = stats
            .filter { it.totalTimeInForeground > 0L }
            .groupBy { it.packageName }
            .mapValues { (_, entries) -> entries.sumOf { it.totalTimeInForeground } }

        val pm = context.packageManager
        return totals.map { (pkg, duration) ->
            val label = runCatching {
                pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
            }.getOrDefault(pkg)
            AppUsageRow(pkg, label, duration)
        }.sortedByDescending { it.totalTimeMs }
    }
}
