package com.example.appblocker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.appblocker.data.model.AppUsageDay
import com.example.appblocker.data.model.BlockedApp
import com.example.appblocker.data.model.BlockedDomain
import com.example.appblocker.data.model.UsageSnapshot

@Database(
    entities = [BlockedApp::class, BlockedDomain::class, UsageSnapshot::class, AppUsageDay::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun blockedDomainDao(): BlockedDomainDao
    abstract fun usageSnapshotDao(): UsageSnapshotDao
    abstract fun appUsageDayDao(): AppUsageDayDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocked_apps ADD COLUMN allowanceMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE blocked_apps ADD COLUMN sinceMs INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocked_domains ADD COLUMN allowanceMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE blocked_domains ADD COLUMN usedMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE blocked_domains ADD COLUMN usedDay INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocked_apps ADD COLUMN repeatDaily INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE blocked_domains ADD COLUMN repeatDaily INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `app_usage_days` (`dayStart` INTEGER NOT NULL, " +
                        "`packageName` TEXT NOT NULL, `label` TEXT NOT NULL, `totalMs` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`dayStart`, `packageName`))"
                )
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "appblocker.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .fallbackToDestructiveMigration()
                .build()
    }

}
