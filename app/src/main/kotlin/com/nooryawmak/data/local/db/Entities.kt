package com.nooryawmak.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "adhkar")
data class DhikrEntity(
    @PrimaryKey val id: String,
    val text: String,
    val category: String,
    val source: String,
    val suggestedTarget: Int,
    val customTarget: Int,
    val currentCount: Int,
    val totalCompleted: Long,
    val isFavorite: Boolean,
    val audioFileName: String,
    val includeInRandomReminder: Boolean
)

@Entity(tableName = "duas")
data class DuaEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val text: String,
    val source: String,
    val reference: String,
    val explanation: String,
    val isFavorite: Boolean,
    val audioFileName: String
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey val id: String, // "surah:ayah"
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahText: String,
    val isFavorite: Boolean,
    val createdAtEpochMs: Long
)

@Entity(tableName = "hadith_favorites")
data class HadithFavoriteEntity(
    @PrimaryKey val hadithId: String,
    val savedAtEpochMs: Long
)

@Entity(tableName = "prayer_schedule_cache")
data class PrayerDayCacheEntity(
    @PrimaryKey val dateIso: String,
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val calculationMethodId: String,
    val cityName: String,
    val cachedAtEpochMs: Long
)

@Entity(tableName = "prayer_preferences")
data class PrayerPreferenceEntity(
    @PrimaryKey val prayerId: String,
    val mode: String,
    val audioFileName: String
)

@Entity(tableName = "daily_stats")
data class DailyStatEntity(
    @PrimaryKey val dateIso: String,
    val dhikrCount: Int,
    val quranAyahsRead: Int,
    val duaReadCount: Int
)

@Entity(tableName = "recently_played_audio")
data class RecentlyPlayedEntity(
    @PrimaryKey val key: String,
    val category: String,
    val title: String,
    val fileName: String,
    val playedAtEpochMs: Long
)
