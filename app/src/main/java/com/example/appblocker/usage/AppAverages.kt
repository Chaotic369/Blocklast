package com.example.appblocker.usage

import com.example.appblocker.data.model.AppUsageDay

/** Per-app averages over the stored days. */
data class AppAverage(
    val packageName: String,
    val label: String,
    /** Foreground time over the last 7 days. */
    val weekMs: Long,
    /** [weekMs] spread over 7 days. */
    val dailyAvgMs: Long,
    /** Mean of the 7-day windows (this one and earlier ones) in which the app was used. */
    val weeklyAvgMs: Long,
    /** How many 7-day windows the weekly average is based on. */
    val weeks: Int
)

object AppAverages {

    /**
     * Window 0 is the 7 days ending today; window k is the 7 days that ended k weeks before.
     * [windowStarts] holds the start of each window, newest first; rows older than the last
     * start are ignored. A window with no use of an app is left out of that app's weekly average.
     */
    fun compute(rows: List<AppUsageDay>, windowStarts: List<Long>, limit: Int): List<AppAverage> {
        if (windowStarts.isEmpty()) return emptyList()
        fun windowOf(day: Long): Int? {
            for (k in windowStarts.indices) if (day >= windowStarts[k]) return k
            return null
        }
        val perApp = rows.groupBy { it.packageName }
        return perApp.mapNotNull { (pkg, list) ->
            val totals = LongArray(windowStarts.size)
            list.forEach { r -> windowOf(r.dayStart)?.let { totals[it] += r.totalMs } }
            if (totals[0] <= 0L) return@mapNotNull null
            val used = totals.filter { it > 0L }
            AppAverage(
                packageName = pkg,
                label = list.maxByOrNull { it.dayStart }?.label ?: pkg,
                weekMs = totals[0],
                dailyAvgMs = totals[0] / 7,
                weeklyAvgMs = used.sum() / used.size,
                weeks = used.size
            )
        }.sortedByDescending { it.weekMs }.take(limit)
    }
}
