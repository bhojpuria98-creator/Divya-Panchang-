package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SavedKundliEntity::class,
        MantraUserStateEntity::class,
        ReminderEntity::class,
        BbhagtiPlaylistEntity::class,
        BbhagtiVideoEntity::class,
        BbhagtiVideoUserStateEntity::class,
        CalendarDayCacheEntity::class,
        CalendarFestivalCacheEntity::class,
        CalendarYearManifestEntity::class,
        DailyPanchangCacheEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DivyaPanchangDatabase : RoomDatabase() {
    abstract fun kundliDao(): KundliDao
    abstract fun mantraStateDao(): MantraStateDao
    abstract fun reminderDao(): ReminderDao
    abstract fun bbhagtiDao(): BbhagtiDao
    abstract fun calendarCacheDao(): CalendarCacheDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_days` (
                        `id` TEXT NOT NULL,
                        `locationId` TEXT NOT NULL,
                        `traditionName` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `dayOfMonth` INTEGER NOT NULL,
                        `isoDate` TEXT NOT NULL,
                        `tithiNumber` INTEGER NOT NULL,
                        `tithiShortHi` TEXT NOT NULL,
                        `tithiShortEn` TEXT NOT NULL,
                        `pakshaHi` TEXT NOT NULL,
                        `pakshaEn` TEXT NOT NULL,
                        `isShukla` INTEGER NOT NULL,
                        `nakshatraNumber` INTEGER NOT NULL,
                        `nakshatraHi` TEXT NOT NULL,
                        `nakshatraEn` TEXT NOT NULL,
                        `yogaNumber` INTEGER NOT NULL,
                        `yogaHi` TEXT NOT NULL,
                        `yogaEn` TEXT NOT NULL,
                        `karanaNumber` INTEGER NOT NULL,
                        `karanaHi` TEXT NOT NULL,
                        `karanaEn` TEXT NOT NULL,
                        `varaHi` TEXT NOT NULL,
                        `varaEn` TEXT NOT NULL,
                        `masaIndex` INTEGER NOT NULL,
                        `masaHi` TEXT NOT NULL,
                        `masaEn` TEXT NOT NULL,
                        `isAdhikaMasa` INTEGER NOT NULL,
                        `vikramSamvat` INTEGER NOT NULL,
                        `shakaSamvat` INTEGER NOT NULL,
                        `sunriseFormatted` TEXT NOT NULL,
                        `sunsetFormatted` TEXT NOT NULL,
                        `moonriseFormatted` TEXT NOT NULL,
                        `moonsetFormatted` TEXT NOT NULL,
                        `hasMoonRiseSetComputed` INTEGER NOT NULL,
                        `isEkadashi` INTEGER NOT NULL,
                        `isPradosh` INTEGER NOT NULL,
                        `isPurnima` INTEGER NOT NULL,
                        `isAmavasya` INTEGER NOT NULL,
                        `eraRuleModeName` TEXT NOT NULL,
                        `confidenceName` TEXT NOT NULL,
                        `deltaTSeconds` REAL NOT NULL,
                        `validationPassed` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_calendar_days_locationId_traditionName_year_month_dayOfMonth` ON `calendar_days` (`locationId`, `traditionName`, `year`, `month`, `dayOfMonth`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_days_locationId_traditionName_year` ON `calendar_days` (`locationId`, `traditionName`, `year`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_days_isoDate` ON `calendar_days` (`isoDate`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_festivals` (
                        `cacheId` TEXT NOT NULL,
                        `festivalId` TEXT NOT NULL,
                        `locationId` TEXT NOT NULL,
                        `traditionName` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `dayOfMonth` INTEGER NOT NULL,
                        `isoDate` TEXT NOT NULL,
                        `categoryName` TEXT NOT NULL,
                        `jsonPayload` TEXT NOT NULL,
                        PRIMARY KEY(`cacheId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_festivals_locationId_traditionName_year_month` ON `calendar_festivals` (`locationId`, `traditionName`, `year`, `month`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_festivals_isoDate` ON `calendar_festivals` (`isoDate`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_year_manifests` (
                        `manifestId` TEXT NOT NULL,
                        `locationId` TEXT NOT NULL,
                        `traditionName` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `datasetPhase` TEXT NOT NULL,
                        `dayCount` INTEGER NOT NULL,
                        `festivalCount` INTEGER NOT NULL,
                        `ekadashiCount` INTEGER NOT NULL,
                        `pradoshCount` INTEGER NOT NULL,
                        `validationPassed` INTEGER NOT NULL,
                        `eraRuleModeName` TEXT NOT NULL,
                        `confidenceName` TEXT NOT NULL,
                        `generatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`manifestId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_calendar_year_manifests_locationId_traditionName_year` ON `calendar_year_manifests` (`locationId`, `traditionName`, `year`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_year_manifests_datasetPhase_validationPassed` ON `calendar_year_manifests` (`datasetPhase`, `validationPassed`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_panchang_cache` (
                        `cacheId` TEXT NOT NULL,
                        `locationId` TEXT NOT NULL,
                        `traditionName` TEXT NOT NULL,
                        `isoDate` TEXT NOT NULL,
                        `jsonPayload` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`cacheId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_daily_panchang_cache_locationId_traditionName_isoDate` ON `daily_panchang_cache` (`locationId`, `traditionName`, `isoDate`)")
            }
        }

        @Volatile
        private var INSTANCE: DivyaPanchangDatabase? = null

        fun getInstance(context: Context): DivyaPanchangDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DivyaPanchangDatabase::class.java,
                    "divya_panchang.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
