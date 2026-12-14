package com.nooryawmak.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM adhkar")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar")
    suspend fun getAllOnce(): List<DhikrEntity>

    @Query("SELECT * FROM adhkar WHERE includeInRandomReminder = 1")
    suspend fun getEnabledForReminderOnce(): List<DhikrEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<DhikrEntity>)

    @Query("UPDATE adhkar SET currentCount = :count, totalCompleted = totalCompleted + :delta WHERE id = :id")
    suspend fun updateProgress(id: String, count: Int, delta: Long)

    @Query("UPDATE adhkar SET currentCount = 0 WHERE id = :id")
    suspend fun resetCounter(id: String)

    @Query("UPDATE adhkar SET customTarget = :target WHERE id = :id")
    suspend fun updateTarget(id: String, target: Int)

    @Query("UPDATE adhkar SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: String, fav: Boolean)

    @Query("UPDATE adhkar SET includeInRandomReminder = :enabled WHERE id = :id")
    suspend fun setReminderIncluded(id: String, enabled: Boolean)

    @Query("UPDATE adhkar SET text = :text WHERE id = :id")
    suspend fun updateText(id: String, text: String)

    @Query("DELETE FROM adhkar WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}

@Dao
interface DuaDao {
    @Query("SELECT * FROM duas")
    fun observeAll(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas")
    suspend fun getAllOnce(): List<DuaEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<DuaEntity>)

    @Query("UPDATE duas SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: String, fav: Boolean)
}

@Dao
interface QuranBookmarkDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: QuranBookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface HadithFavoriteDao {
    @Query("SELECT * FROM hadith_favorites")
    fun observeAll(): Flow<List<HadithFavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HadithFavoriteEntity)

    @Query("DELETE FROM hadith_favorites WHERE hadithId = :id")
    suspend fun delete(id: String)
}

@Dao
interface PrayerScheduleDao {
    @Query("SELECT * FROM prayer_schedule_cache WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): PrayerDayCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(days: List<PrayerDayCacheEntity>)

    @Query("DELETE FROM prayer_schedule_cache")
    suspend fun clearAll()
}

@Dao
interface PrayerPreferenceDao {
    @Query("SELECT * FROM prayer_preferences")
    fun observeAll(): Flow<List<PrayerPreferenceEntity>>

    @Query("SELECT * FROM prayer_preferences")
    suspend fun getAllOnce(): List<PrayerPreferenceEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaults(items: List<PrayerPreferenceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PrayerPreferenceEntity)
}

@Dao
interface DailyStatDao {
    @Query("SELECT * FROM daily_stats ORDER BY dateIso DESC LIMIT 31")
    fun observeRecentMonth(): Flow<List<DailyStatEntity>>

    @Query("SELECT * FROM daily_stats WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): DailyStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stat: DailyStatEntity)
}

@Dao
interface RecentlyPlayedDao {
    @Query("SELECT * FROM recently_played_audio ORDER BY playedAtEpochMs DESC LIMIT 15")
    fun observeRecent(): Flow<List<RecentlyPlayedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RecentlyPlayedEntity)
}
