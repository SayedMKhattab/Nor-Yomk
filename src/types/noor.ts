export type NoorTab = 'home' | 'adhkar' | 'missions' | 'store' | 'dua' | 'quran' | 'prayer' | 'settings';

export type AudioCategory = 'adhan' | 'adhkar' | 'quran' | 'dua';

export type PrayerId = 'fajr' | 'sunrise' | 'dhuhr' | 'asr' | 'maghrib' | 'isha';

export type PrayerNotificationMode = 'full_adhan' | 'normal_sound' | 'silent' | 'disabled';

export type NotificationSoundMode = 'audio' | 'silent' | 'disabled';

export type CalculationMethodId = 'egyptian' | 'umm_al_qura' | 'mwl' | 'isna' | 'karachi';

export interface DhikrItem {
  id: string;
  text: string;
  category: string;
  source: string;
  suggestedTarget: number;
  customTarget: number;
  currentCount: number;
  totalCompleted: number;
  isFavorite: boolean;
  audioFileName: string;
  includeInRandomReminder: boolean;
}

export interface DuaItem {
  id: string;
  category: string;
  title: string;
  text: string;
  source: string;
  reference: string;
  explanation: string;
  isFavorite: boolean;
  audioFileName: string;
}

export interface QuranAyah {
  n: number;
  g: number;
  t: string;
  p: number;
  j: number;
}

export interface QuranSurah {
  number: number;
  name: string;
  englishName: string;
  revelationType: string;
  ayahCount: number;
  ayahs: QuranAyah[];
}

export interface QuranBookmark {
  id: string;
  surahNumber: number;
  surahName: string;
  ayahNumber: number;
  ayahText: string;
  createdAt: number;
}

export interface HadithScholarGrade {
  scholar: string;
  grade: string;
}

export interface HadithItem {
  id: string;
  collectionId: string;
  collectionName: string;
  compiler: string;
  bookName: string;
  chapterEn: string;
  hadithNumber: number;
  arabicNumber: number;
  referenceBook: number;
  referenceHadith: number;
  narrator: string;
  text: string;
  gradeSummary: string;
  gradeDisputed: boolean;
  scholarlyGrades: HadithScholarGrade[];
}

export interface CityOption {
  id: string;
  arabicName: string;
  countryAr: string;
  latitude: number;
  longitude: number;
  timeZoneOffsetHours: number;
  defaultMethod: CalculationMethodId;
}

export interface PrayerDaySchedule {
  dateIso: string;
  fajrMinutes: number;
  sunriseMinutes: number;
  dhuhrMinutes: number;
  asrMinutes: number;
  maghribMinutes: number;
  ishaMinutes: number;
  calculationMethodId: CalculationMethodId;
  cityName: string;
}

export interface PrayerSetting {
  prayerId: PrayerId;
  arabicName: string;
  mode: PrayerNotificationMode;
  audioFileName: string;
}

export interface QiyamSettings {
  enabled: boolean;
  hour: number;
  minute: number;
  mode: PrayerNotificationMode;
  audioFileName: string;
}

export interface DailyStat {
  dateIso: string;
  dhikrCount: number;
  quranAyahsRead: number;
}

export interface RecentlyPlayedAudio {
  key: string;
  category: AudioCategory;
  title: string;
  fileName: string;
  playedAt: number;
}

export interface DailyMissionDefinition {
  id: string;
  titleAr: string;
  descriptionAr: string;
  dhikrPhraseAr: string;
  targetCount: number;
  rewardPoints: number;
  linkedDhikrId?: string;
  kind: 'dhikr' | 'quran';
}

export interface MissionHistoryEntry {
  dateIso: string;
  missionId: string;
  titleAr: string;
  points: number;
}

export type PostPrayerKey = 'fajr' | 'dhuhr' | 'asr' | 'maghrib' | 'isha';

export interface PostPrayerDhikrItem {
  id: string;
  titleAr: string;
  text: string;
  source: string;
  targetCount: number;
  appliesTo: PostPrayerKey[];
  targetByPrayer?: Partial<Record<PostPrayerKey, number>>;
  audioFileName?: string;
  noteAr?: string;
}

export interface PostPrayerProgressState {
  dateIso: string;
  countsByPrayerAndId: Record<string, number>;
}

export interface SunnahChallengeState {
  targetDateIso: string;
  accepted: boolean;
  prayersDone: Record<PostPrayerKey, boolean>;
  morningEveningAdhkarDone: boolean;
  postPrayerAdhkarDone: boolean;
  fastingDone: boolean;
  rewardAwarded: boolean;
}

export interface TasbihState {
  mode: 33 | 99;
  currentCount: number;
  rounds33: number;
  rounds99: number;
  totalTaps: number;
  activePhraseId: string;
}

export interface TasbihSkinDefinition {
  id: string;
  nameAr: string;
  materialAr: string;
  descriptionAr: string;
  costPoints: number;
  beadBase: string;
  beadLight: string;
  beadDark: string;
  beadActive: string;
  imamColor: string;
  dividerColor: string;
  cordColor: string;
  tasselColor: string;
  ringAccent: string;
  medallionBg: string;
  medallionText: string;
}

export type PagePatternStyle =
  | 'classic'
  | 'madinah'
  | 'andalus'
  | 'damascus'
  | 'ottoman'
  | 'quds'
  | 'night'
  | 'pearl'
  | 'zellige'
  | 'saffron'
  | 'samarkand'
  | 'kiswa';

export interface PageCoverSkinDefinition {
  id: string;
  nameAr: string;
  editionAr: string;
  descriptionAr: string;
  costPoints: number;
  pattern: PagePatternStyle;
  canvasLight: string;
  canvasDark: string;
  borderLight: string;
  borderDark: string;
  accentLight: string;
  accentDark: string;
  headerBgLight: string;
  headerBgDark: string;
  mushafPaperLight: string;
  mushafPaperDark: string;
}

export interface TasbihTapSoundDefinition {
  id: string;
  nameAr: string;
  characterAr: string;
  descriptionAr: string;
  costPoints: number;
}

export interface MissionsState {
  lastResetDate: string;
  progressByMissionId: Record<string, number>;
  awardedMissionIdsToday: string[];
  pausedMissionIds: string[];
  pointsBalance: number;
  totalPointsEarned: number;
  totalMissionsCompleted: number;
  unlockedAudioIds: string[];
  unlockedTasbihSkinIds: string[];
  equippedTasbihSkinId: string;
  unlockedPageSkinIds: string[];
  equippedPageSkinId: string;
  unlockedTapSoundIds?: string[];
  equippedTapSoundId?: string;
  completedHistory: MissionHistoryEntry[];
  currentStreak: number;
  bestStreak: number;
  lastStreakDate: string;
  sunnahChallengesCompleted?: number;
}

export interface AudioStoreItem {
  id: string;
  titleAr: string;
  descriptionAr: string;
  categoryLabelAr: string;
  costPoints: number;
  audioCategory: AudioCategory;
  audioFileName: string;
  isBundled: boolean;
}

export interface AchievementBadge {
  id: string;
  titleAr: string;
  descriptionAr: string;
  unlocked: boolean;
}

export interface NoorAppSettings {
  language: 'ar' | 'en';
  isDarkTheme: boolean;
  arabicFontScale: number;
  hasCompletedLocationOnboarding: boolean;
  cityName: string;
  latitude: number;
  longitude: number;
  timeZoneOffsetHours: number;
  calculationMethodId: CalculationMethodId;
  dhikrRemindersEnabled: boolean;
  dhikrIntervalMinutes: number;
  dhikrActive24Hours?: boolean;
  dhikrActiveStartHour: number;
  dhikrActiveStartMinute?: number;
  dhikrActiveEndHour: number;
  dhikrActiveEndMinute?: number;
  dhikrRandomMode: boolean;
  lastDhikrIdShown: string;
  dhikrSoundMode: NotificationSoundMode;
  dailyDhikrGoal: number;
  qiyam: QiyamSettings;
  quranDailyEnabled: boolean;
  quranDailyHour: number;
  quranDailyMinute: number;
  quranSoundMode: NotificationSoundMode;
  includeQuranInRandomReminders: boolean;
  lastReadSurah: number;
  lastReadAyah: number;
  weeklyCreatorDuaEnabled: boolean;
  weeklyCreatorDuaDayOfWeek: number; // 0=Sun..5=Fri..6=Sat
  weeklyCreatorDuaHour: number;
  weeklyCreatorDuaMinute: number;
  weeklyCreatorDuaSoundMode: NotificationSoundMode;
  lastWeeklyCreatorDuaWeekKey: string;
  duaSoundMode: NotificationSoundMode;
  lockScreenCardEnabled?: boolean;
  lockScreenContentMode?: 'both' | 'quran' | 'dhikr';
  morningAdhkarEnabled?: boolean;
  morningAdhkarHour?: number;
  morningAdhkarMinute?: number;
  eveningAdhkarEnabled?: boolean;
  eveningAdhkarHour?: number;
  eveningAdhkarMinute?: number;
  lastMorningAdhkarPlayedDate?: string;
  lastEveningAdhkarPlayedDate?: string;
}

export interface MorningEveningProgressState {
  dateIso: string;
  countsByKey: Record<string, number>;
}
