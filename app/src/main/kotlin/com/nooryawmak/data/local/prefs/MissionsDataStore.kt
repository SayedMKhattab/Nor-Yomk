package com.nooryawmak.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.seed.PostPrayerAdhkarCatalog
import com.nooryawmak.data.seed.PostPrayerDhikrItem
import com.nooryawmak.data.seed.PostPrayerKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.missionsStore: DataStore<Preferences> by preferencesDataStore(name = "noor_missions")

enum class MissionKind { DHIKR, QURAN }

data class DailyMissionDefinition(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val dhikrPhraseAr: String,
    val targetCount: Int,
    val rewardPoints: Int,
    val linkedDhikrId: String? = null,
    val kind: MissionKind = MissionKind.DHIKR
)

data class AudioStoreItem(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val categoryLabelAr: String,
    val costPoints: Int,
    val audioCategory: AudioCategory,
    val audioFileName: String,
    val isBundled: Boolean
)

data class AchievementBadge(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val unlocked: Boolean
)

@Serializable
data class MissionHistoryEntry(
    val dateIso: String,
    val missionId: String,
    val titleAr: String,
    val points: Int
)

@Serializable
data class SunnahChallengeState(
    val targetDateIso: String,
    val accepted: Boolean = false,
    val prayersDone: Map<String, Boolean> = mapOf(
        "fajr" to false,
        "dhuhr" to false,
        "asr" to false,
        "maghrib" to false,
        "isha" to false
    ),
    val morningEveningAdhkarDone: Boolean = false,
    val postPrayerAdhkarDone: Boolean = false,
    val fastingDone: Boolean = false,
    val rewardAwarded: Boolean = false
) {
    fun completedPillarsCount(): Int {
        val prayerKeys = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        val prayersCount = prayerKeys.count { prayersDone[it] == true }
        val adhkarCount = (if (morningEveningAdhkarDone) 1 else 0) + (if (postPrayerAdhkarDone) 1 else 0)
        val fastingCount = if (fastingDone) 1 else 0
        return prayersCount + adhkarCount + fastingCount
    }

    fun isFullyCompleted(): Boolean = accepted && completedPillarsCount() >= 8
}

@Serializable
data class MissionsState(
    val lastResetDate: String = LocalDate.now().toString(),
    val progressByMissionId: Map<String, Int> = emptyMap(),
    val awardedMissionIdsToday: List<String> = emptyList(),
    val pausedMissionIds: List<String> = emptyList(),
    val pointsBalance: Int = 0,
    val totalPointsEarned: Int = 0,
    val totalMissionsCompleted: Int = 0,
    val unlockedAudioIds: List<String> = emptyList(),
    val unlockedTasbihSkinIds: List<String> = listOf(DEFAULT_TASBIH_SKIN_ID),
    val equippedTasbihSkinId: String = DEFAULT_TASBIH_SKIN_ID,
    val unlockedPageSkinIds: List<String> = listOf(DEFAULT_PAGE_SKIN_ID),
    val equippedPageSkinId: String = DEFAULT_PAGE_SKIN_ID,
    val unlockedTapSoundIds: List<String> = listOf(DEFAULT_TAP_SOUND_ID, "tap_silent"),
    val equippedTapSoundId: String = DEFAULT_TAP_SOUND_ID,
    val tasbihMode: Int = 33,
    val tasbihCount: Int = 0,
    val tasbihRounds33: Int = 0,
    val tasbihRounds99: Int = 0,
    val tasbihTotalTaps: Long = 0L,
    val tasbihPhraseId: String = "subhanallah",
    val completedHistory: List<MissionHistoryEntry> = emptyList(),
    val currentStreak: Int = 1,
    val bestStreak: Int = 1,
    val lastStreakDate: String = LocalDate.now().toString(),
    val postPrayerCounts: Map<String, Int> = emptyMap(),
    val sunnahChallenge: SunnahChallengeState? = null,
    val sunnahChallengesCompleted: Int = 0
)

object NoorMissionsCatalog {
    val dailyMissions: List<DailyMissionDefinition> = listOf(
        DailyMissionDefinition(
            id = "mission_subhanallah_100",
            titleAr = "تسبيح الله ١٠٠ مرة",
            descriptionAr = "سبّح الله مائة مرة لينشرح صدرك وتُكتب لك مائة حسنة.",
            dhikrPhraseAr = "سُبْحَانَ اللَّهِ",
            targetCount = 100,
            rewardPoints = 25,
            linkedDhikrId = "dhikr_subhanallah",
            kind = MissionKind.DHIKR
        ),
        DailyMissionDefinition(
            id = "mission_alhamdulillah_100",
            titleAr = "حمد الله ١٠٠ مرة",
            descriptionAr = "الحمد لله تملأ الميزان، جدّد شكر النعم اليوم.",
            dhikrPhraseAr = "الْحَمْدُ لِلَّهِ",
            targetCount = 100,
            rewardPoints = 25,
            linkedDhikrId = "dhikr_alhamdulillah",
            kind = MissionKind.DHIKR
        ),
        DailyMissionDefinition(
            id = "mission_allahuakbar_100",
            titleAr = "تكبير الله ١٠٠ مرة",
            descriptionAr = "عظّم الله في قلبك ولسانك بمائة تكبيرة.",
            dhikrPhraseAr = "اللَّهُ أَكْبَرُ",
            targetCount = 100,
            rewardPoints = 25,
            linkedDhikrId = "dhikr_allahuakbar",
            kind = MissionKind.DHIKR
        ),
        DailyMissionDefinition(
            id = "mission_istighfar_100",
            titleAr = "الاستغفار ١٠٠ مرة",
            descriptionAr = "مفتاح الفرج والرزق والطمأنينة في يومك.",
            dhikrPhraseAr = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            targetCount = 100,
            rewardPoints = 30,
            linkedDhikrId = "dhikr_istighfar",
            kind = MissionKind.DHIKR
        ),
        DailyMissionDefinition(
            id = "mission_salawat_50",
            titleAr = "الصلاة على النبي ﷺ ٥٠ مرة",
            descriptionAr = "من صلى على النبي ﷺ صلاة صلى الله عليه بها عشراً.",
            dhikrPhraseAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
            targetCount = 50,
            rewardPoints = 20,
            linkedDhikrId = "dhikr_salat_nabi_full",
            kind = MissionKind.DHIKR
        ),
        DailyMissionDefinition(
            id = "mission_tasbih_combined_33",
            titleAr = "الكلمتان الخفيفتان ٣٣ مرة",
            descriptionAr = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان حبيبتان إلى الرحمن.",
            dhikrPhraseAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            targetCount = 33,
            rewardPoints = 15,
            linkedDhikrId = "dhikr_tasbih_combined",
            kind = MissionKind.DHIKR
        ),
        DailyMissionDefinition(
            id = "mission_quran_daily",
            titleAr = "ورد القراءة اليومي من القرآن",
            descriptionAr = "اقرأ آية اليوم أو صفحة من المصحف الشريف بتدبر وخشوع.",
            dhikrPhraseAr = "تلاوة وتدبر ورد القرآن الكريم اليومي",
            targetCount = 1,
            rewardPoints = 20,
            linkedDhikrId = null,
            kind = MissionKind.QURAN
        )
    )

    val audioStoreItems: List<AudioStoreItem> = listOf(
        AudioStoreItem(
            id = "store_istighfar_sayyid",
            titleAr = "سيد الاستغفار — تلاوة خاشعة",
            descriptionAr = "تسجيل صوتي مخصص لسيد الاستغفار للاستماع والتكرار اليومي.",
            categoryLabelAr = "الاستغفار",
            costPoints = 25,
            audioCategory = AudioCategory.DUA,
            audioFileName = "dua_istighfar_01.mp3",
            isBundled = true
        ),
        AudioStoreItem(
            id = "store_tamaninah_dua",
            titleAr = "دعاء طمأنينة القلب وسعة الرزق",
            descriptionAr = "تلاوة هادئة لسكينة النفس وانشراح الصدر.",
            categoryLabelAr = "الأدعية المأثورة",
            costPoints = 30,
            audioCategory = AudioCategory.DUA,
            audioFileName = "dua_tamaninah_01.mp3",
            isBundled = true
        ),
        AudioStoreItem(
            id = "store_yunus_kurb",
            titleAr = "دعاء ذي النون عند الكرب",
            descriptionAr = "لا إله إلا أنت سبحانك إني كنت من الظالمين بصوت ندي.",
            categoryLabelAr = "تفريج الكرب",
            costPoints = 20,
            audioCategory = AudioCategory.DUA,
            audioFileName = "dua_yunus_01.mp3",
            isBundled = true
        ),
        AudioStoreItem(
            id = "store_salawat_full",
            titleAr = "الصلاة على النبي ﷺ الكاملة",
            descriptionAr = "تسجيل مخصص للصلاة والسلام على نبينا محمد ﷺ.",
            categoryLabelAr = "الأذكار",
            costPoints = 20,
            audioCategory = AudioCategory.DHIKR,
            audioFileName = "dhikr_salat_nabi_full.mp3",
            isBundled = true
        ),
        AudioStoreItem(
            id = "store_morning_evening_full",
            titleAr = "باقة أذكار الصباح والمساء الكاملة",
            descriptionAr = "تسجيل كامل ومطول لأذكار الصباح والمساء (سيُضاف ملف الصوت قريباً).",
            categoryLabelAr = "قريباً",
            costPoints = 60,
            audioCategory = AudioCategory.DHIKR,
            audioFileName = "dhikr_morning_evening_pack.mp3",
            isBundled = false
        ),
        AudioStoreItem(
            id = "store_ruqyah_tranquility",
            titleAr = "تلاوة آيات السكينة والطمأنينة",
            descriptionAr = "تلاوة مختارة لآيات السكينة من المصحف الشريف (سيُضاف ملف الصوت قريباً).",
            categoryLabelAr = "قريباً",
            costPoints = 75,
            audioCategory = AudioCategory.QURAN,
            audioFileName = "quran_tranquility_pack.mp3",
            isBundled = false
        )
    )

    fun badgesFor(state: MissionsState): List<AchievementBadge> = listOf(
        AchievementBadge(
            id = "badge_first_step",
            titleAr = "بداية مباركة",
            descriptionAr = "إتمام أول مهمة يومية في نور يومك",
            unlocked = state.totalMissionsCompleted >= 1
        ),
        AchievementBadge(
            id = "badge_istighfar_habit",
            titleAr = "مواظب الذكر",
            descriptionAr = "إتمام ٥ مهام يومية بحمد الله",
            unlocked = state.totalMissionsCompleted >= 5
        ),
        AchievementBadge(
            id = "badge_hundred_points",
            titleAr = "قلبٌ عامر بالذكر",
            descriptionAr = "جمع ١٠٠ نقطة من مهام الأذكار",
            unlocked = state.totalPointsEarned >= 100
        ),
        AchievementBadge(
            id = "badge_store_collector",
            titleAr = "مُقتني الأصوات",
            descriptionAr = "فتح تسجيل صوتي من متجر الأصوات بنقاطك",
            unlocked = state.unlockedAudioIds.isNotEmpty()
        ),
        AchievementBadge(
            id = "badge_streak_7",
            titleAr = "نورٌ مستمر (٧ أيام)",
            descriptionAr = "الدخول والمواظبة على الذكر ٧ أيام متتالية",
            unlocked = state.bestStreak >= 7
        ),
        AchievementBadge(
            id = "badge_sunnah_hero",
            titleAr = "بطل تحدي السنة",
            descriptionAr = "إتمام تحدي صيام الإثنين أو الخميس بالصلاة والأذكار والصيام",
            unlocked = state.sunnahChallengesCompleted >= 1
        )
    )
}

class MissionsDataStore(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val mutex = Mutex()
    private val stateKey = stringPreferencesKey("missions_state_json")

    val stateFlow: Flow<MissionsState> = context.missionsStore.data.map { prefs ->
        val raw = prefs[stateKey]
        val decoded = if (raw.isNullOrBlank()) {
            MissionsState()
        } else {
            runCatching { json.decodeFromString<MissionsState>(raw) }.getOrDefault(MissionsState())
        }
        normalizeForToday(decoded)
    }

    private fun normalizeForToday(state: MissionsState, today: LocalDate = LocalDate.now()): MissionsState {
        val todayStr = today.toString()
        val yesterdayStr = today.minusDays(1).toString()

        val streakChanged = state.lastStreakDate != todayStr
        val nextStreak = if (streakChanged) {
            if (state.lastStreakDate == yesterdayStr) (state.currentStreak + 1).coerceAtLeast(1) else 1
        } else {
            state.currentStreak.coerceAtLeast(1)
        }
        val nextBest = maxOf(state.bestStreak.coerceAtLeast(1), nextStreak)
        val safeTapSounds = (listOf(DEFAULT_TAP_SOUND_ID, "tap_silent") + state.unlockedTapSoundIds).distinct()
        val safeEquippedTap = state.equippedTapSoundId.ifBlank { DEFAULT_TAP_SOUND_ID }

        return if (state.lastResetDate == todayStr && !streakChanged) {
            state.copy(
                unlockedTapSoundIds = safeTapSounds,
                equippedTapSoundId = safeEquippedTap
            )
        } else if (state.lastResetDate == todayStr) {
            state.copy(
                unlockedTapSoundIds = safeTapSounds,
                equippedTapSoundId = safeEquippedTap,
                currentStreak = nextStreak,
                bestStreak = nextBest,
                lastStreakDate = todayStr
            )
        } else {
            state.copy(
                unlockedTapSoundIds = safeTapSounds,
                equippedTapSoundId = safeEquippedTap,
                lastResetDate = todayStr,
                progressByMissionId = emptyMap(),
                awardedMissionIdsToday = emptyList(),
                pausedMissionIds = emptyList(),
                postPrayerCounts = emptyMap(),
                currentStreak = nextStreak,
                bestStreak = nextBest,
                lastStreakDate = todayStr
            )
        }
    }

    suspend fun ensureDailyReset() {
        mutex.withLock {
            val current = stateFlow.first()
            saveLocked(normalizeForToday(current))
        }
    }

    suspend fun incrementPostPrayerDhikr(prayer: PostPrayerKey, item: PostPrayerDhikrItem) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val key = PostPrayerAdhkarCatalog.progressKey(prayer, item.id)
            val target = item.targetFor(prayer)
            val current = state.postPrayerCounts[key] ?: 0
            if (current >= target) return@withLock
            val updated = state.postPrayerCounts.toMutableMap().apply {
                put(key, current + 1)
            }
            saveLocked(state.copy(postPrayerCounts = updated))
        }
    }

    suspend fun resetPostPrayer(prayer: PostPrayerKey) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val prefix = "${prayer.id}:"
            val filtered = state.postPrayerCounts.filterKeys { !it.startsWith(prefix) }
            saveLocked(state.copy(postPrayerCounts = filtered))
        }
    }

    suspend fun updateSunnahChallenge(
        targetDateIso: String,
        targetDayNameAr: String,
        transform: (SunnahChallengeState) -> SunnahChallengeState
    ): Boolean {
        return mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val current = state.sunnahChallenge?.takeIf { it.targetDateIso == targetDateIso }
                ?: SunnahChallengeState(targetDateIso = targetDateIso)
            val updated = transform(current)
            val shouldAward = updated.isFullyCompleted() && !updated.rewardAwarded
            val finalChallenge = if (shouldAward) updated.copy(rewardAwarded = true) else updated
            val rewardPts = com.nooryawmak.domain.prayer.SunnahChallengeEvaluator.REWARD_POINTS

            val nextState = state.copy(
                sunnahChallenge = finalChallenge,
                pointsBalance = if (shouldAward) state.pointsBalance + rewardPts else state.pointsBalance,
                totalPointsEarned = if (shouldAward) state.totalPointsEarned + rewardPts else state.totalPointsEarned,
                sunnahChallengesCompleted = if (shouldAward) state.sunnahChallengesCompleted + 1 else state.sunnahChallengesCompleted,
                completedHistory = if (shouldAward) {
                    (listOf(
                        MissionHistoryEntry(
                            dateIso = LocalDate.now().toString(),
                            missionId = "sunnah_fasting_$targetDateIso",
                            titleAr = "تحدي صيام $targetDayNameAr",
                            points = rewardPts
                        )
                    ) + state.completedHistory).take(60)
                } else {
                    state.completedHistory
                }
            )
            saveLocked(nextState)
            shouldAward
        }
    }

    suspend fun advanceMission(missionId: String, delta: Int = 1): DailyMissionDefinition? {
        if (delta <= 0) return null
        return mutex.withLock {
            val today = LocalDate.now()
            val todayStr = today.toString()
            val state = normalizeForToday(stateFlow.first(), today)
            val def = NoorMissionsCatalog.dailyMissions.firstOrNull { it.id == missionId } ?: return@withLock null
            if (state.pausedMissionIds.contains(missionId)) return@withLock null

            val prevCount = state.progressByMissionId[missionId] ?: 0
            val nextCount = (prevCount + delta).coerceAtMost(def.targetCount)
            val alreadyAwarded = state.awardedMissionIdsToday.contains(missionId)
            val newlyAwarded = nextCount >= def.targetCount && !alreadyAwarded

            val updatedProgress = state.progressByMissionId.toMutableMap().apply {
                put(missionId, nextCount)
            }
            val nextState = state.copy(
                lastResetDate = todayStr,
                progressByMissionId = updatedProgress,
                awardedMissionIdsToday = if (newlyAwarded) state.awardedMissionIdsToday + missionId else state.awardedMissionIdsToday,
                pointsBalance = if (newlyAwarded) state.pointsBalance + def.rewardPoints else state.pointsBalance,
                totalPointsEarned = if (newlyAwarded) state.totalPointsEarned + def.rewardPoints else state.totalPointsEarned,
                totalMissionsCompleted = if (newlyAwarded) state.totalMissionsCompleted + 1 else state.totalMissionsCompleted,
                completedHistory = if (newlyAwarded) {
                    (listOf(MissionHistoryEntry(todayStr, def.id, def.titleAr, def.rewardPoints)) + state.completedHistory).take(60)
                } else {
                    state.completedHistory
                }
            )
            saveLocked(nextState)
            if (newlyAwarded) def else null
        }
    }

    suspend fun togglePause(missionId: String) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val nextPaused = if (state.pausedMissionIds.contains(missionId)) {
                state.pausedMissionIds - missionId
            } else {
                state.pausedMissionIds + missionId
            }
            saveLocked(state.copy(pausedMissionIds = nextPaused))
        }
    }

    suspend fun unlockStoreItem(item: AudioStoreItem): Pair<Boolean, String> {
        return mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            if (!item.isBundled) {
                return@withLock false to "هذا التسجيل غير متوفر حالياً وسيُضاف في تحديث قادم."
            }
            if (state.unlockedAudioIds.contains(item.id)) {
                return@withLock true to "هذا التسجيل مفتوح بالفعل في مكتبتك."
            }
            if (state.pointsBalance < item.costPoints) {
                val missing = item.costPoints - state.pointsBalance
                return@withLock false to "رصيد النقاط غير كافٍ، تحتاج $missing نقطة إضافية لفتح هذا التسجيل."
            }
            val next = state.copy(
                pointsBalance = state.pointsBalance - item.costPoints,
                unlockedAudioIds = state.unlockedAudioIds + item.id
            )
            saveLocked(next)
            true to "تم فتح \"${item.titleAr}\" بنجاح! تقبل الله ذكرك."
        }
    }

    suspend fun tapTasbih(): Int? {
        return mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val target = if (state.tasbihMode == 99) 99 else 33
            val nextRaw = state.tasbihCount + 1
            val completedMode = if (nextRaw >= target) target else null
            val next = state.copy(
                tasbihCount = if (completedMode != null) 0 else nextRaw,
                tasbihRounds33 = if (completedMode == 33) state.tasbihRounds33 + 1 else state.tasbihRounds33,
                tasbihRounds99 = if (completedMode == 99) state.tasbihRounds99 + 1 else state.tasbihRounds99,
                tasbihTotalTaps = state.tasbihTotalTaps + 1L
            )
            saveLocked(next)
            completedMode
        }
    }

    suspend fun setTasbihMode(mode: Int) {
        val resolved = if (mode == 99) 99 else 33
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val nextCount = if (state.tasbihCount >= resolved) state.tasbihCount % resolved else state.tasbihCount
            saveLocked(state.copy(tasbihMode = resolved, tasbihCount = nextCount))
        }
    }

    suspend fun setTasbihPhrase(phraseId: String) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            saveLocked(state.copy(tasbihPhraseId = phraseId))
        }
    }

    suspend fun resetTasbihCurrent() {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            saveLocked(state.copy(tasbihCount = 0))
        }
    }

    suspend fun unlockTasbihSkin(skin: TasbihSkinDefinition): Pair<Boolean, String> {
        return mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val owned = (state.unlockedTasbihSkinIds + DEFAULT_TASBIH_SKIN_ID).distinct()
            if (owned.contains(skin.id)) {
                saveLocked(state.copy(unlockedTasbihSkinIds = owned, equippedTasbihSkinId = skin.id))
                return@withLock true to "تم تفعيل مظهر السبحة \"${skin.nameAr}\"."
            }
            if (state.pointsBalance < skin.costPoints) {
                val missing = skin.costPoints - state.pointsBalance
                return@withLock false to "رصيد النقاط غير كافٍ، ينقصك $missing نقطة."
            }
            saveLocked(
                state.copy(
                    pointsBalance = state.pointsBalance - skin.costPoints,
                    unlockedTasbihSkinIds = (owned + skin.id).distinct(),
                    equippedTasbihSkinId = skin.id
                )
            )
            true to "تم شراء وتفعيل سبحة \"${skin.nameAr}\" بنجاح!"
        }
    }

    suspend fun equipTasbihSkin(skinId: String) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val owned = (state.unlockedTasbihSkinIds + DEFAULT_TASBIH_SKIN_ID).distinct()
            if (owned.contains(skinId)) {
                saveLocked(state.copy(unlockedTasbihSkinIds = owned, equippedTasbihSkinId = skinId))
            }
        }
    }

    suspend fun unlockPageSkin(skin: PageCoverSkinDefinition): Pair<Boolean, String> {
        return mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val owned = (state.unlockedPageSkinIds + DEFAULT_PAGE_SKIN_ID).distinct()
            if (owned.contains(skin.id)) {
                saveLocked(state.copy(unlockedPageSkinIds = owned, equippedPageSkinId = skin.id))
                return@withLock true to "تم تفعيل غلاف الصفحات \"${skin.nameAr}\"."
            }
            if (state.pointsBalance < skin.costPoints) {
                val missing = skin.costPoints - state.pointsBalance
                return@withLock false to "رصيد النقاط غير كافٍ، ينقصك $missing نقطة."
            }
            saveLocked(
                state.copy(
                    pointsBalance = state.pointsBalance - skin.costPoints,
                    unlockedPageSkinIds = (owned + skin.id).distinct(),
                    equippedPageSkinId = skin.id
                )
            )
            true to "تم شراء وتفعيل غلاف \"${skin.nameAr}\" بنجاح!"
        }
    }

    suspend fun equipPageSkin(skinId: String) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val owned = (state.unlockedPageSkinIds + DEFAULT_PAGE_SKIN_ID).distinct()
            if (owned.contains(skinId)) {
                saveLocked(state.copy(unlockedPageSkinIds = owned, equippedPageSkinId = skinId))
            }
        }
    }

    suspend fun unlockTapSound(sound: TasbihTapSoundDefinition): Pair<Boolean, String> {
        return mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val owned = (listOf(DEFAULT_TAP_SOUND_ID, "tap_silent") + state.unlockedTapSoundIds).distinct()
            if (owned.contains(sound.id) || sound.costPoints == 0) {
                val updatedOwned = (owned + sound.id).distinct()
                saveLocked(state.copy(unlockedTapSoundIds = updatedOwned, equippedTapSoundId = sound.id))
                return@withLock true to "تم تفعيل صوت التسبيح \"${sound.nameAr}\"."
            }
            if (state.pointsBalance < sound.costPoints) {
                val missing = sound.costPoints - state.pointsBalance
                return@withLock false to "رصيد النقاط غير كافٍ، ينقصك $missing نقطة."
            }
            saveLocked(
                state.copy(
                    pointsBalance = state.pointsBalance - sound.costPoints,
                    unlockedTapSoundIds = (owned + sound.id).distinct(),
                    equippedTapSoundId = sound.id
                )
            )
            true to "تم شراء وتفعيل صوت \"${sound.nameAr}\" بنجاح!"
        }
    }

    suspend fun equipTapSound(soundId: String) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            val owned = (listOf(DEFAULT_TAP_SOUND_ID, "tap_silent") + state.unlockedTapSoundIds).distinct()
            if (owned.contains(soundId)) {
                saveLocked(state.copy(unlockedTapSoundIds = owned, equippedTapSoundId = soundId))
            }
        }
    }

    suspend fun grantSecretPoints(amount: Int = SECRET_POINTS_AMOUNT) {
        mutex.withLock {
            val state = normalizeForToday(stateFlow.first())
            saveLocked(
                state.copy(
                    pointsBalance = state.pointsBalance + amount,
                    totalPointsEarned = state.totalPointsEarned + amount
                )
            )
        }
    }

    private suspend fun saveLocked(state: MissionsState) {
        context.missionsStore.edit { prefs ->
            prefs[stateKey] = json.encodeToString(state)
        }
    }
}
