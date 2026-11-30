package com.example.appblocker.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_apps")
data class BlockedApp(
    @PrimaryKey val packageName: String,
    val label: String,
    val blockedUntil: Long,
    /** > 0: daily limit. The app may be used this long (counted from [sinceMs]); after that it is locked until [blockedUntil]. */
    @ColumnInfo(defaultValue = "0") val allowanceMs: Long = 0L,
    /** When the daily limit was set; usage is counted from here (from midnight on later days). */
    @ColumnInfo(defaultValue = "0") val sinceMs: Long = 0L,
    /** True: the daily limit starts again every midnight until it is stopped. */
    @ColumnInfo(defaultValue = "0") val repeatDaily: Boolean = false
) {
    /** True while this entry must be enforced: a running lock, or a daily limit that repeats. */
    fun isActive(now: Long): Boolean = blockedUntil > now || (repeatDaily && allowanceMs > 0L)

    /** Start of the window the daily allowance is counted over. */
    fun countedFrom(now: Long): Long =
        if (repeatDaily) maxOf(sinceMs, BlockedDomain.startOfDay(now)) else sinceMs
}
