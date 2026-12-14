package com.nooryawmak.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nooryawmak.data.model.PrayerName
import com.nooryawmak.data.seed.IslamicContentSeed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DhikrEntity::class,
        DuaEntity::class,
        QuranBookmarkEntity::class,
        HadithFavoriteEntity::class,
        PrayerDayCacheEntity::class,
        PrayerPreferenceEntity::class,
        DailyStatEntity::class,
        RecentlyPlayedEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun dhikrDao(): DhikrDao
    abstract fun duaDao(): DuaDao
    abstract fun quranBookmarkDao(): QuranBookmarkDao
    abstract fun hadithFavoriteDao(): HadithFavoriteDao
    abstract fun prayerScheduleDao(): PrayerScheduleDao
    abstract fun prayerPreferenceDao(): PrayerPreferenceDao
    abstract fun dailyStatDao(): DailyStatDao
    abstract fun recentlyPlayedDao(): RecentlyPlayedDao

    suspend fun ensureSeeded() {
        dhikrDao().insertAllIgnore(IslamicContentSeed.initialAdhkar())
        dhikrDao().deleteByIds(listOf("dhikr_subhanallah_wabihamdihi", "dhikr_subhanallah_alazim"))
        dhikrDao().updateText("dhikr_istighfar", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ")
        duaDao().insertAllIgnore(IslamicContentSeed.initialDuas())
        prayerPreferenceDao().insertDefaults(
            PrayerName.entries.map { prayer ->
                PrayerPreferenceEntity(
                    prayerId = prayer.id,
                    mode = prayer.defaultMode.name,
                    audioFileName = prayer.defaultAdhanFile
                )
            }
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_yawmak.db"
                ).build().also { db ->
                    INSTANCE = db
                    CoroutineScope(Dispatchers.IO).launch {
                        db.ensureSeeded()
                    }
                }
            }
        }
    }
}
