import { DEFAULT_PRAYER_SETTINGS, INITIAL_ADHKAR, INITIAL_DUAS } from '../data/islamicContent';
import {
  DailyStat,
  DhikrItem,
  DuaItem,
  MissionsState,
  NoorAppSettings,
  PrayerDaySchedule,
  PrayerId,
  PrayerSetting,
  PostPrayerProgressState,
  QuranBookmark,
  RecentlyPlayedAudio,
  SunnahChallengeState,
} from '../types/noor';
import { createInitialMissionsState, normalizeMissionsForDate } from './missions';
import { getLocalDateIso } from './prayerTimes';
import { createDefaultSunnahChallengeState } from './sunnahChallenge';

const KEYS = {
  SETTINGS: 'noor_settings_v1',
  ADHKAR: 'noor_adhkar_v1',
  DUAS: 'noor_duas_v1',
  PRAYERS: 'noor_prayer_settings_v1',
  PRAYER_CACHE: 'noor_prayer_month_cache_v1',
  QURAN_BOOKMARKS: 'noor_quran_bookmarks_v1',
  HADITH_FAVS: 'noor_hadith_favs_v1',
  STATS: 'noor_daily_stats_v1',
  RECENT_AUDIO: 'noor_recent_audio_v1',
  MISSIONS: 'noor_missions_v1',
  POST_PRAYER: 'noor_post_prayer_v1',
  SUNNAH_CHALLENGE: 'noor_sunnah_challenge_v1',
};

export const DEFAULT_SETTINGS: NoorAppSettings = {
  language: 'ar',
  isDarkTheme: false,
  arabicFontScale: 1.0,
  hasCompletedLocationOnboarding: false,
  cityName: 'القاهرة، مصر',
  latitude: 30.0444,
  longitude: 31.2357,
  timeZoneOffsetHours: 2,
  calculationMethodId: 'egyptian',
  dhikrRemindersEnabled: true,
  dhikrIntervalMinutes: 15,
  dhikrActiveStartHour: 6,
  dhikrActiveEndHour: 22,
  dhikrRandomMode: true,
  lastDhikrIdShown: '',
  dhikrSoundMode: 'audio',
  dailyDhikrGoal: 100,
  qiyam: {
    enabled: false,
    hour: 3,
    minute: 30,
    mode: 'normal_sound',
    audioFileName: 'qiyam_reminder.mp3',
  },
  quranDailyEnabled: true,
  quranDailyHour: 9,
  quranDailyMinute: 0,
  quranSoundMode: 'audio',
  includeQuranInRandomReminders: false,
  lastReadSurah: 1,
  lastReadAyah: 1,
  weeklyCreatorDuaEnabled: true,
  weeklyCreatorDuaDayOfWeek: 5, // Friday
  weeklyCreatorDuaHour: 14,
  weeklyCreatorDuaMinute: 0,
  weeklyCreatorDuaSoundMode: 'audio',
  lastWeeklyCreatorDuaWeekKey: '',
  duaSoundMode: 'audio',
};

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function writeJson<T>(key: string, value: T): void {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Ignore storage quota errors cleanly
  }
}

export const noorStorage = {
  loadSettings: (): NoorAppSettings => ({ ...DEFAULT_SETTINGS, ...readJson<Partial<NoorAppSettings>>(KEYS.SETTINGS, {}) }),
  saveSettings: (s: NoorAppSettings) => writeJson(KEYS.SETTINGS, s),

  loadAdhkar: (): DhikrItem[] => {
    const removedIds = new Set(['dhikr_subhanallah_wabihamdihi', 'dhikr_subhanallah_alazim']);
    const saved = readJson<DhikrItem[]>(KEYS.ADHKAR, INITIAL_ADHKAR).filter((item) => !removedIds.has(item.id));
    const byId = new Map(saved.map((item) => [item.id, item]));
    const merged = INITIAL_ADHKAR.map((seed) => {
      const existing = byId.get(seed.id);
      if (!existing) return seed;
      return seed.id === 'dhikr_istighfar' ? { ...existing, text: seed.text } : existing;
    });
    for (const item of saved) {
      if (!INITIAL_ADHKAR.some((s) => s.id === item.id) && !removedIds.has(item.id)) merged.push(item);
    }
    return merged;
  },
  saveAdhkar: (items: DhikrItem[]) => writeJson(KEYS.ADHKAR, items),

  loadDuas: (): DuaItem[] => {
    const saved = readJson<DuaItem[]>(KEYS.DUAS, INITIAL_DUAS);
    const byId = new Map(saved.map((item) => [item.id, item]));
    const merged = INITIAL_DUAS.map((seed) => byId.get(seed.id) ?? seed);
    for (const item of saved) {
      if (!INITIAL_DUAS.some((s) => s.id === item.id)) merged.push(item);
    }
    return merged;
  },
  saveDuas: (items: DuaItem[]) => writeJson(KEYS.DUAS, items),

  loadPrayerSettings: (): Record<PrayerId, PrayerSetting> => {
    const merged = {
      ...DEFAULT_PRAYER_SETTINGS,
      ...readJson<Partial<Record<PrayerId, PrayerSetting>>>(KEYS.PRAYERS, {}),
    };
    for (const id of ['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'] as PrayerId[]) {
      if (merged[id].audioFileName === `adhan_${id}.mp3`) {
        merged[id] = { ...merged[id], audioFileName: 'adhan_main.mp3' };
      }
    }
    return merged;
  },
  savePrayerSettings: (p: Record<PrayerId, PrayerSetting>) => writeJson(KEYS.PRAYERS, p),

  loadPrayerMonthCache: (): Record<string, PrayerDaySchedule> =>
    readJson<Record<string, PrayerDaySchedule>>(KEYS.PRAYER_CACHE, {}),
  savePrayerMonthCache: (cache: Record<string, PrayerDaySchedule>) => writeJson(KEYS.PRAYER_CACHE, cache),

  loadQuranBookmarks: (): QuranBookmark[] => readJson<QuranBookmark[]>(KEYS.QURAN_BOOKMARKS, []),
  saveQuranBookmarks: (items: QuranBookmark[]) => writeJson(KEYS.QURAN_BOOKMARKS, items),

  loadHadithFavs: (): string[] => readJson<string[]>(KEYS.HADITH_FAVS, []),
  saveHadithFavs: (ids: string[]) => writeJson(KEYS.HADITH_FAVS, ids),

  loadStats: (): DailyStat[] => readJson<DailyStat[]>(KEYS.STATS, []),
  saveStats: (stats: DailyStat[]) => writeJson(KEYS.STATS, stats),

  loadRecentAudio: (): RecentlyPlayedAudio[] => readJson<RecentlyPlayedAudio[]>(KEYS.RECENT_AUDIO, []),
  saveRecentAudio: (items: RecentlyPlayedAudio[]) => writeJson(KEYS.RECENT_AUDIO, items),

  loadMissions: (): MissionsState => {
    const initial = createInitialMissionsState();
    const raw = readJson<Partial<MissionsState>>(KEYS.MISSIONS, {});
    const merged: MissionsState = {
      ...initial,
      ...raw,
      progressByMissionId: raw.progressByMissionId ?? {},
      awardedMissionIdsToday: Array.isArray(raw.awardedMissionIdsToday) ? raw.awardedMissionIdsToday : [],
      pausedMissionIds: Array.isArray(raw.pausedMissionIds) ? raw.pausedMissionIds : [],
      unlockedAudioIds: Array.isArray(raw.unlockedAudioIds) ? raw.unlockedAudioIds : [],
      completedHistory: Array.isArray(raw.completedHistory) ? raw.completedHistory : [],
      currentStreak: typeof raw.currentStreak === 'number' ? raw.currentStreak : 1,
      bestStreak: typeof raw.bestStreak === 'number' ? raw.bestStreak : 1,
      lastStreakDate: typeof raw.lastStreakDate === 'string' ? raw.lastStreakDate : initial.lastResetDate,
    };
    return normalizeMissionsForDate(merged);
  },
  saveMissions: (state: MissionsState) => writeJson(KEYS.MISSIONS, state),

  loadPostPrayerProgress: (): PostPrayerProgressState => {
    const todayIso = getLocalDateIso();
    const raw = readJson<Partial<PostPrayerProgressState>>(KEYS.POST_PRAYER, {});
    if (raw.dateIso === todayIso && raw.countsByPrayerAndId) {
      return { dateIso: todayIso, countsByPrayerAndId: raw.countsByPrayerAndId };
    }
    return { dateIso: todayIso, countsByPrayerAndId: {} };
  },
  savePostPrayerProgress: (state: PostPrayerProgressState) => writeJson(KEYS.POST_PRAYER, state),

  loadSunnahChallenge: (targetDateIso: string): SunnahChallengeState => {
    const raw = readJson<Partial<SunnahChallengeState>>(KEYS.SUNNAH_CHALLENGE, {});
    if (raw.targetDateIso === targetDateIso) {
      const def = createDefaultSunnahChallengeState(targetDateIso);
      return {
        ...def,
        ...raw,
        prayersDone: { ...def.prayersDone, ...(raw.prayersDone ?? {}) },
      };
    }
    return createDefaultSunnahChallengeState(targetDateIso);
  },
  saveSunnahChallenge: (state: SunnahChallengeState) => writeJson(KEYS.SUNNAH_CHALLENGE, state),

  resetAll: (): void => {
    Object.values(KEYS).forEach((k) => localStorage.removeItem(k));
  },
};
