package com.example.appblocker.data.model

import androidx.room.Entity

/** Foreground time of one app on one day, kept so per-app daily and weekly averages can span weeks. */
@Entity(tableName = "app_usage_days", primaryKeys = ["dayStart", "packageName"])
data class AppUsageDay(
    val dayStart: Long,
    val packageName: String,
    val label: String,
    val totalMs: Long
)
