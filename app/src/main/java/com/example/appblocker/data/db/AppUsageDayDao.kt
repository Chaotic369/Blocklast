package com.example.appblocker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.appblocker.data.model.AppUsageDay

@Dao
interface AppUsageDayDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rows: List<AppUsageDay>)

    @Query("SELECT * FROM app_usage_days WHERE dayStart >= :since")
    suspend fun since(since: Long): List<AppUsageDay>

    @Query("DELETE FROM app_usage_days WHERE dayStart < :before")
    suspend fun deleteOlderThan(before: Long)
}
