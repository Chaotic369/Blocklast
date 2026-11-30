package com.example.appblocker

import com.example.appblocker.data.model.AppUsageDay
import com.example.appblocker.usage.AppAverages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppAveragesTest {

    private val day = 86_400_000L
    private val hour = 3_600_000L
    // Window 0 starts at 6 * day, window 1 at -1 * day.
    private val starts = listOf(6 * day, -1 * day)

    private fun row(d: Int, pkg: String, hours: Long) = AppUsageDay(d * day, pkg, pkg.uppercase(), hours * hour)

    @Test
    fun dailyAverage_isWeekTotalOverSeven() {
        val rows = (6..12).map { row(it, "yt", 4 + (it - 6).toLong()) } // 4..10h
        val a = AppAverages.compute(rows, starts, 10).single()
        assertEquals(49 * hour, a.weekMs)
        assertEquals(7 * hour, a.dailyAvgMs)
        assertEquals(49 * hour, a.weeklyAvgMs)
        assertEquals(1, a.weeks)
    }

    @Test
    fun weeklyAverage_spansEarlierWeeks() {
        val thisWeek = (6..12).map { row(it, "yt", 6) }      // 42h
        val lastWeek = (0..6).map { row(it - 1, "yt", 4) }   // 28h
        val a = AppAverages.compute(thisWeek + lastWeek, starts, 10).single()
        assertEquals(35 * hour, a.weeklyAvgMs)
        assertEquals(2, a.weeks)
        assertEquals(6 * hour, a.dailyAvgMs)
    }

    @Test
    fun appsNotUsedThisWeek_areLeftOut_andSortedByUse() {
        val rows = listOf(row(7, "old", 0 + 0), row(0, "gone", 5), row(7, "a", 1), row(8, "b", 3))
        val out = AppAverages.compute(rows, starts, 10)
        assertEquals(listOf("b", "a"), out.map { it.packageName })
        assertTrue(out.none { it.packageName == "gone" })
    }
}
