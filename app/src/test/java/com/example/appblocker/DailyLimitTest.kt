package com.example.appblocker

import com.example.appblocker.data.model.BlockedApp
import com.example.appblocker.data.model.BlockedDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyLimitTest {

    private val now = 1_700_000_000_000L
    private val midnight = BlockedDomain.startOfDay(now)

    @Test
    fun repeatingLimit_staysActiveAfterItsMidnightPasses() {
        val app = BlockedApp("a", "A", blockedUntil = 1_000L, allowanceMs = 60_000L, repeatDaily = true)
        assertTrue(app.isActive(now))
    }

    @Test
    fun oneDayLimit_andPlainLock_expire() {
        assertFalse(BlockedApp("a", "A", 1_000L, allowanceMs = 60_000L).isActive(now))
        assertFalse(BlockedApp("a", "A", 1_000L).isActive(now))
    }

    @Test
    fun repeatingLimit_countsFromMidnightOnLaterDays() {
        val app = BlockedApp("a", "A", 1_000L, allowanceMs = 60_000L, sinceMs = midnight - 3 * 86_400_000L, repeatDaily = true)
        assertEquals(midnight, app.countedFrom(now))
    }

    @Test
    fun repeatingLimit_countsFromSetTimeOnTheFirstDay() {
        val app = BlockedApp("a", "A", 1_000L, allowanceMs = 60_000L, sinceMs = now - 1_000L, repeatDaily = true)
        assertEquals(now - 1_000L, app.countedFrom(now))
    }

    @Test
    fun nextMidnight_isAfterNowAndStartsADay() {
        val next = BlockedDomain.nextMidnight(now)
        assertTrue(next > now)
        assertEquals(next, BlockedDomain.startOfDay(next))
    }

    @Test
    fun domainLimit_repeatingIsEnforcedOnlyOnceUsedUp() {
        val site = BlockedDomain("x.com", 1_000L, allowanceMs = 60_000L, usedMs = 60_000L, usedDay = midnight, repeatDaily = true)
        assertTrue(site.isEnforcing(now))
        val nextDay = site.copy(usedDay = midnight - 86_400_000L)
        assertFalse(nextDay.isEnforcing(now))
    }
}
