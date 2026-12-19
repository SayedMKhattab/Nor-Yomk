import React, { useEffect, useState } from 'react';
import {
  Bell,
  CheckCircle2,
  Heart,
  Moon,
  Pause,
  Play,
  RotateCcw,
  Share2,
  Sparkles,
  Square,
  Sun,
  Trophy,
} from 'lucide-react';
import { formatTimeArabic12h } from '../data/lockScreenContent';
import {
  EVENING_ADHKAR_AUDIO_FILE,
  MORNING_ADHKAR_AUDIO_FILE,
  MorningEveningDhikrItem,
  MorningEveningKey,
  getMorningEveningItems,
  morningEveningProgressKey,
} from '../data/morningEveningAdhkar';
import {
  POST_PRAYER_META,
  getPostPrayerAdhkarFor,
  postPrayerProgressKey,
} from '../data/postPrayerAdhkar';
import { CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
import {
  DhikrItem,
  MissionsState,
  MorningEveningProgressState,
  NoorAppSettings,
  NotificationSoundMode,
  PostPrayerDhikrItem,
  PostPrayerKey,
  PostPrayerProgressState,
  TasbihState,
} from '../types/noor';
import { TasbihRosaryWidget } from './TasbihRosaryWidget';

interface DhikrViewProps {
  adhkar: DhikrItem[];
  settings: NoorAppSettings;
  tasbih: TasbihState;
  missionsState: MissionsState;
  dhikrSectionMode: 'general' | 'morning' | 'evening' | 'post_prayer';
  selectedPostPrayer: PostPrayerKey;
  postPrayerProgress: PostPrayerProgressState;
  morningEveningProgress: MorningEveningProgressState;
  audioState?: CategoryAudioState;
  onChangeSectionMode: (mode: 'general' | 'morning' | 'evening' | 'post_prayer') => void;
  onSelectPostPrayer: (prayer: PostPrayerKey) => void;
  onIncrementPostPrayer: (
    prayer: PostPrayerKey,
    item: PostPrayerDhikrItem & { resolvedTarget: number }
  ) => void;
  onResetPostPrayer: (prayer: PostPrayerKey) => void;
  onIncrementMorningEvening: (key: MorningEveningKey, item: MorningEveningDhikrItem) => void;
  onResetMorningEvening: (key: MorningEveningKey) => void;
  onPlayMorningEveningAudio: (key: MorningEveningKey) => void;
  onStopAudio?: () => void;
  onPlayPostPrayerAudio: (fileName: string, title: string) => void;
  onIncrement: (id: string) => void;
  onReset: (id: string) => void;
  onUpdateTarget: (id: string, target: number) => void;
  onToggleFavorite: (id: string) => void;
  onToggleInReminder: (id: string) => void;
  onPlayAudio: (item: DhikrItem) => void;
  onShare: (text: string) => void;
  onUpdateReminderSettings: (patch: Partial<NoorAppSettings>) => void;
  onTestReminder: () => void;
  onOpenMissions: () => void;
  onTasbihTap: () => void;
  onChangeTasbihMode: (mode: 33 | 99) => void;
  onChangeTasbihPhrase: (phraseId: string) => void;
  onResetTasbih: () => void;
  onEquipTasbihSkin: (skinId: string) => void;
  onOpenTasbihSkinsStore: () => void;
  onToggleMuteTapSound?: () => void;
  onOpenTapSoundsStore?: () => void;
}

function triggerHapticTap() {
  if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
    navigator.vibrate(12);
  }
}

export const DhikrView: React.FC<DhikrViewProps> = ({
  adhkar,
  settings,
  tasbih,
  missionsState,
  dhikrSectionMode,
  selectedPostPrayer,
  postPrayerProgress,
  morningEveningProgress,
  audioState,
  onChangeSectionMode,
  onSelectPostPrayer,
  onIncrementPostPrayer,
  onResetPostPrayer,
  onIncrementMorningEvening,
  onResetMorningEvening,
  onPlayMorningEveningAudio,
  onStopAudio,
  onPlayPostPrayerAudio,
  onIncrement,
  onReset,
  onUpdateTarget,
  onToggleFavorite,
  onToggleInReminder,
  onPlayAudio,
  onShare,
  onUpdateReminderSettings,
  onTestReminder,
  onOpenMissions,
  onTasbihTap,
  onChangeTasbihMode,
  onChangeTasbihPhrase,
  onResetTasbih,
  onEquipTasbihSkin,
  onOpenTasbihSkinsStore,
  onToggleMuteTapSound,
  onOpenTapSoundsStore,
}) => {
  const [autoRepeatId, setAutoRepeatId] = useState<string | null>(null);

  useEffect(() => {
    if (!autoRepeatId) return;
    const item = adhkar.find((a) => a.id === autoRepeatId);
    if (!item || item.currentCount >= item.customTarget) {
      setAutoRepeatId(null);
      return;
    }
    const timer = window.setInterval(() => {
      onIncrement(autoRepeatId);
    }, 1800);
    return () => window.clearInterval(timer);
  }, [autoRepeatId, adhkar, onIncrement]);

  const activePostPrayerMeta =
    POST_PRAYER_META.find((m) => m.id === selectedPostPrayer) ?? POST_PRAYER_META[0];
  const activePostPrayerItems = getPostPrayerAdhkarFor(selectedPostPrayer);
  const completedInActivePrayer = activePostPrayerItems.filter((item) => {
    const key = postPrayerProgressKey(selectedPostPrayer, item.id);
    return (postPrayerProgress.countsByPrayerAndId[key] ?? 0) >= item.resolvedTarget;
  }).length;

  const morningEnabled = settings.morningAdhkarEnabled ?? true;
  const morningHour = settings.morningAdhkarHour ?? 6;
  const morningMinute = settings.morningAdhkarMinute ?? 0;
  const eveningEnabled = settings.eveningAdhkarEnabled ?? true;
  const eveningHour = settings.eveningAdhkarHour ?? 18;
  const eveningMinute = settings.eveningAdhkarMinute ?? 0;

  const isMorningPlaying =
    Boolean(audioState?.isPlaying) &&
    audioState?.category === 'adhkar' &&
    audioState?.fileName === MORNING_ADHKAR_AUDIO_FILE;
  const isEveningPlaying =
    Boolean(audioState?.isPlaying) &&
    audioState?.category === 'adhkar' &&
    audioState?.fileName === EVENING_ADHKAR_AUDIO_FILE;

  const renderMorningEveningScheduleCard = () => (
    <section className="noor-card space-y-4 border-[#C9A23F]/40 p-5">
      <div>
        <h2 className="text-base font-bold text-[#0B3D2E] dark:text-[#34B288]">
          التشغيل التلقائي لأذكار الصباح والمساء
        </h2>
        <p className="mt-0.5 text-xs text-[#556960] dark:text-[#A9BEB4]">
          يشتغل التسجيل الصوتي الكامل تلقائياً يومياً (6:00 ص و 6:00 م افتراضياً)، ويمكنك تعطيله أو تحديد الوقت المناسب لك.
        </p>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        {/* Morning */}
        <div className="space-y-3 rounded-2xl border border-[#E2DAC7] bg-[#FBF8F1]/60 p-4 dark:border-[#234136] dark:bg-[#0D1E18]">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Sun className="h-4 w-4 text-[#C9A23F]" />
              <div>
                <h3 className="text-sm font-bold">أذكار الصباح</h3>
                <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                  {morningEnabled
                    ? `تعمل تلقائياً الساعة ${formatTimeArabic12h(morningHour, morningMinute)}`
                    : 'التشغيل التلقائي متوقف'}
                </p>
              </div>
            </div>
            <label className="inline-flex cursor-pointer items-center gap-1.5 text-xs font-semibold">
              <input
                type="checkbox"
                checked={morningEnabled}
                onChange={(e) => onUpdateReminderSettings({ morningAdhkarEnabled: e.target.checked })}
                className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
              />
              <span>{morningEnabled ? 'مفعل' : 'متوقف'}</span>
            </label>
          </div>

          <div className="flex items-center gap-2">
            <select
              value={morningHour}
              onChange={(e) =>
                onUpdateReminderSettings({ morningAdhkarHour: Number(e.target.value) })
              }
              aria-label="ساعة أذكار الصباح"
              className="min-h-[38px] flex-1 rounded-xl border border-[#D8CEB8] bg-white px-2.5 text-xs font-semibold dark:border-[#234136] dark:bg-[#10231C]"
            >
              {Array.from({ length: 24 }, (_, h) => (
                <option key={h} value={h} className="dark:bg-[#10231C]">
                  {formatTimeArabic12h(h, morningMinute)}
                </option>
              ))}
            </select>
            <select
              value={morningMinute}
              onChange={(e) =>
                onUpdateReminderSettings({ morningAdhkarMinute: Number(e.target.value) })
              }
              aria-label="دقيقة أذكار الصباح"
              className="min-h-[38px] w-24 rounded-xl border border-[#D8CEB8] bg-white px-2 text-xs font-semibold dark:border-[#234136] dark:bg-[#10231C]"
            >
              {[0, 15, 30, 45].map((m) => (
                <option key={m} value={m} className="dark:bg-[#10231C]">
                  :{String(m).padStart(2, '0')}
                </option>
              ))}
            </select>
          </div>

          <div className="flex items-center gap-2">
            {isMorningPlaying ? (
              <button
                type="button"
                onClick={() => onStopAudio?.()}
                className="inline-flex min-h-[38px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-red-600 px-3 text-xs font-bold text-white"
              >
                <Square className="h-3.5 w-3.5" />
                <span>إيقاف أذكار الصباح</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => onPlayMorningEveningAudio('morning')}
                className="inline-flex min-h-[38px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#0B3D2E] px-3 text-xs font-bold text-white dark:bg-[#34B288] dark:text-[#06231A]"
              >
                <Play className="h-3.5 w-3.5" />
                <span>تشغيل الآن</span>
              </button>
            )}
          </div>
        </div>

        {/* Evening */}
        <div className="space-y-3 rounded-2xl border border-[#E2DAC7] bg-[#FBF8F1]/60 p-4 dark:border-[#234136] dark:bg-[#0D1E18]">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Moon className="h-4 w-4 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h3 className="text-sm font-bold">أذكار المساء</h3>
                <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                  {eveningEnabled
                    ? `تعمل تلقائياً الساعة ${formatTimeArabic12h(eveningHour, eveningMinute)}`
                    : 'التشغيل التلقائي متوقف'}
                </p>
              </div>
            </div>
            <label className="inline-flex cursor-pointer items-center gap-1.5 text-xs font-semibold">
              <input
                type="checkbox"
                checked={eveningEnabled}
                onChange={(e) => onUpdateReminderSettings({ eveningAdhkarEnabled: e.target.checked })}
                className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
              />
              <span>{eveningEnabled ? 'مفعل' : 'متوقف'}</span>
            </label>
          </div>

          <div className="flex items-center gap-2">
            <select
              value={eveningHour}
              onChange={(e) =>
                onUpdateReminderSettings({ eveningAdhkarHour: Number(e.target.value) })
              }
              aria-label="ساعة أذكار المساء"
              className="min-h-[38px] flex-1 rounded-xl border border-[#D8CEB8] bg-white px-2.5 text-xs font-semibold dark:border-[#234136] dark:bg-[#10231C]"
            >
              {Array.from({ length: 24 }, (_, h) => (
                <option key={h} value={h} className="dark:bg-[#10231C]">
                  {formatTimeArabic12h(h, eveningMinute)}
                </option>
              ))}
            </select>
            <select
              value={eveningMinute}
              onChange={(e) =>
                onUpdateReminderSettings({ eveningAdhkarMinute: Number(e.target.value) })
              }
              aria-label="دقيقة أذكار المساء"
              className="min-h-[38px] w-24 rounded-xl border border-[#D8CEB8] bg-white px-2 text-xs font-semibold dark:border-[#234136] dark:bg-[#10231C]"
            >
              {[0, 15, 30, 45].map((m) => (
                <option key={m} value={m} className="dark:bg-[#10231C]">
                  :{String(m).padStart(2, '0')}
                </option>
              ))}
            </select>
          </div>

          <div className="flex items-center gap-2">
            {isEveningPlaying ? (
              <button
                type="button"
                onClick={() => onStopAudio?.()}
                className="inline-flex min-h-[38px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-red-600 px-3 text-xs font-bold text-white"
              >
                <Square className="h-3.5 w-3.5" />
                <span>إيقاف أذكار المساء</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => onPlayMorningEveningAudio('evening')}
                className="inline-flex min-h-[38px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#0B3D2E] px-3 text-xs font-bold text-white dark:bg-[#34B288] dark:text-[#06231A]"
              >
                <Play className="h-3.5 w-3.5" />
                <span>تشغيل الآن</span>
              </button>
            )}
          </div>
        </div>
      </div>
    </section>
  );

  const activeMeKey: MorningEveningKey | null =
    dhikrSectionMode === 'morning' || dhikrSectionMode === 'evening' ? dhikrSectionMode : null;
  const activeMeItems = activeMeKey ? getMorningEveningItems(activeMeKey) : [];
  const activeMeCompleted = activeMeKey
    ? activeMeItems.filter(
        (item) =>
          (morningEveningProgress.countsByKey[morningEveningProgressKey(activeMeKey, item.id)] ?? 0) >=
          item.targetCount
      ).length
    : 0;

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div className="flex flex-col gap-1.5">
          <h1 className="text-2xl font-bold sm:text-3xl">مكتبة الأذكار والتسبيح</h1>
          <p className="text-sm text-[#556960] dark:text-[#A9BEB4]">
            أذكار الصباح والمساء الكاملة، والتسبيح اليومي، وأذكار دبر كل صلاة مفروضة من السنة الصحيحة.
          </p>
        </div>

        <button
          type="button"
          onClick={onOpenMissions}
          className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#C9A23F]/50 bg-white px-4 py-2 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#C9A23F]/35 dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
        >
          <Trophy className="h-4 w-4 text-[#C9A23F]" />
          <span>مهماتي اليومية</span>
        </button>
      </header>

      {/* Mode Switcher: General, Morning, Evening, Post-Prayer */}
      <div className="grid grid-cols-2 gap-2 rounded-2xl border border-[#E2DAC7] bg-[#F3EDE0] p-1.5 sm:grid-cols-4 dark:border-[#234136] dark:bg-[#10231C]">
        <button
          type="button"
          onClick={() => onChangeSectionMode('general')}
          className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-semibold transition-colors sm:text-sm ${
            dhikrSectionMode === 'general'
              ? 'bg-[#0B3D2E] text-[#FBF8F1] shadow-sm dark:bg-[#34B288] dark:text-[#06231A]'
              : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
          }`}
        >
          <Sparkles className="h-4 w-4 shrink-0" />
          <span className="truncate">الأذكار والتسبيح</span>
        </button>
        <button
          type="button"
          onClick={() => onChangeSectionMode('morning')}
          className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-semibold transition-colors sm:text-sm ${
            dhikrSectionMode === 'morning'
              ? 'bg-[#0B3D2E] text-[#FBF8F1] shadow-sm dark:bg-[#34B288] dark:text-[#06231A]'
              : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
          }`}
        >
          <Sun className="h-4 w-4 shrink-0" />
          <span className="truncate">أذكار الصباح</span>
        </button>
        <button
          type="button"
          onClick={() => onChangeSectionMode('evening')}
          className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-semibold transition-colors sm:text-sm ${
            dhikrSectionMode === 'evening'
              ? 'bg-[#0B3D2E] text-[#FBF8F1] shadow-sm dark:bg-[#34B288] dark:text-[#06231A]'
              : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
          }`}
        >
          <Moon className="h-4 w-4 shrink-0" />
          <span className="truncate">أذكار المساء</span>
        </button>
        <button
          type="button"
          onClick={() => onChangeSectionMode('post_prayer')}
          className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-semibold transition-colors sm:text-sm ${
            dhikrSectionMode === 'post_prayer'
              ? 'bg-[#0B3D2E] text-[#FBF8F1] shadow-sm dark:bg-[#34B288] dark:text-[#06231A]'
              : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
          }`}
        >
          <Heart className="h-4 w-4 shrink-0" />
          <span className="truncate">بعد الصلاة</span>
        </button>
      </div>

      {activeMeKey ? (
        <div className="space-y-5">
          {renderMorningEveningScheduleCard()}

          {/* Morning/Evening Header Progress & Full Audio */}
          <section className="noor-card flex flex-wrap items-center justify-between gap-4 border-[#C9A23F]/40 p-5">
            <div>
              <h2 className="text-lg font-bold text-[#0B3D2E] dark:text-[#34B288]">
                {activeMeKey === 'morning' ? 'أذكار الصباح الكاملة' : 'أذكار المساء الكاملة'}
              </h2>
              <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                منجز اليوم: {activeMeCompleted} من {activeMeItems.length} ذكر
              </p>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              {(activeMeKey === 'morning' ? isMorningPlaying : isEveningPlaying) ? (
                <button
                  type="button"
                  onClick={() => onStopAudio?.()}
                  className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-red-600 px-3.5 text-xs font-bold text-white"
                >
                  <Square className="h-3.5 w-3.5" />
                  <span>إيقاف التسجيل الكامل</span>
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => onPlayMorningEveningAudio(activeMeKey)}
                  className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-3.5 text-xs font-bold text-white dark:bg-[#34B288] dark:text-[#06231A]"
                >
                  <Play className="h-3.5 w-3.5" />
                  <span>استماع للتسجيل الكامل</span>
                </button>
              )}
              <button
                type="button"
                onClick={() => onResetMorningEvening(activeMeKey)}
                className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-semibold transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              >
                <RotateCcw className="h-3.5 w-3.5" />
                <span>تصفير</span>
              </button>
            </div>
          </section>

          <section className="grid gap-4 md:grid-cols-2">
            {activeMeItems.map((item) => {
              const progKey = morningEveningProgressKey(activeMeKey, item.id);
              const count = morningEveningProgress.countsByKey[progKey] ?? 0;
              const isDone = count >= item.targetCount;
              const pct = Math.min(100, Math.round((count / Math.max(1, item.targetCount)) * 100));
              const radius = 16;
              const circumference = 2 * Math.PI * radius;
              const strokeOffset = circumference - (pct / 100) * circumference;

              return (
                <article
                  key={`${activeMeKey}:${item.id}`}
                  className={`noor-card flex flex-col justify-between p-5 transition-colors ${
                    isDone ? 'border-[#135E46]/50 dark:border-[#34B288]/50' : ''
                  }`}
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <h3 className="text-sm font-bold text-[#135E46] dark:text-[#34B288]">
                          {item.titleAr}
                        </h3>
                        <p className="mt-0.5 text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                          {item.source}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() =>
                          onShare(`${item.text}\n— ${item.source}\nتطبيق نور يومك`)
                        }
                        aria-label="مشاركة الذكر"
                        className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                      >
                        <Share2 className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
                      </button>
                    </div>

                    <p
                      className="font-quran mt-3 leading-relaxed"
                      style={{ fontSize: `${1.35 * settings.arabicFontScale}rem` }}
                    >
                      {item.text}
                    </p>
                    {item.virtueAr && (
                      <p className="mt-2 text-xs font-medium text-[#C9A23F]">{item.virtueAr}</p>
                    )}
                  </div>

                  <div className="mt-4 space-y-3">
                    <div className="flex items-center justify-between gap-2 text-xs">
                      <div className="flex items-center gap-2">
                        <div className="relative flex h-9 w-9 shrink-0 items-center justify-center">
                          <svg className="h-9 w-9 -rotate-90" viewBox="0 0 40 40">
                            <circle
                              cx="20"
                              cy="20"
                              r={radius}
                              fill="none"
                              stroke="currentColor"
                              strokeWidth="3"
                              className="text-[#EFE9DA] dark:text-[#19332A]"
                            />
                            <circle
                              cx="20"
                              cy="20"
                              r={radius}
                              fill="none"
                              stroke="currentColor"
                              strokeWidth="3"
                              strokeLinecap="round"
                              strokeDasharray={circumference}
                              strokeDashoffset={strokeOffset}
                              className={
                                isDone ? 'text-[#C9A23F]' : 'text-[#0B3D2E] dark:text-[#34B288]'
                              }
                            />
                          </svg>
                          <span className="tabular-nums absolute text-[9px] font-bold">{pct}%</span>
                        </div>
                        <span className="tabular-nums font-bold">
                          {count} / {item.targetCount}
                        </span>
                      </div>
                      <span className="text-[#556960] dark:text-[#A9BEB4]">
                        {isDone ? 'أتممت الذكر بحمد الله' : `المتبقي ${item.targetCount - count}`}
                      </span>
                    </div>

                    <div className="h-2 w-full overflow-hidden rounded-full bg-[#EFE9DA] dark:bg-[#19332A]">
                      <div
                        className={`h-full transition-all duration-150 ${
                          isDone ? 'bg-[#C9A23F]' : 'bg-[#0B3D2E] dark:bg-[#34B288]'
                        }`}
                        style={{ width: `${pct}%` }}
                      />
                    </div>

                    {isDone ? (
                      <div className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>تم الذكر بحمد الله</span>
                      </div>
                    ) : (
                      <button
                        type="button"
                        onClick={() => {
                          triggerHapticTap();
                          onIncrementMorningEvening(activeMeKey, item);
                        }}
                        className="min-h-[44px] w-full rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-semibold text-white transition-transform active:scale-[0.98] dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        {item.targetCount === 1 ? 'تم القراءة (✓)' : 'تسبيح (+1)'}
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </section>
        </div>
      ) : dhikrSectionMode === 'post_prayer' ? (
        <div className="space-y-5">
          {/* 5 Obligatory Prayer Selector Pills */}
          <div className="flex gap-2 overflow-x-auto pb-1">
            {POST_PRAYER_META.map((meta) => {
              const items = getPostPrayerAdhkarFor(meta.id);
              const done = items.filter(
                (i) =>
                  (postPrayerProgress.countsByPrayerAndId[postPrayerProgressKey(meta.id, i.id)] ?? 0) >=
                  i.resolvedTarget
              ).length;
              const isSelected = selectedPostPrayer === meta.id;
              return (
                <button
                  key={meta.id}
                  type="button"
                  onClick={() => onSelectPostPrayer(meta.id)}
                  className={`inline-flex min-h-[44px] shrink-0 items-center gap-2 rounded-xl border px-4 py-2 text-xs font-semibold transition-colors ${
                    isSelected
                      ? 'border-[#C9A23F] bg-[#0B3D2E] text-[#FBF8F1] dark:bg-[#34B288] dark:text-[#06231A]'
                      : 'border-[#E2DAC7] bg-white text-[#14241E] hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:text-[#F3EFE6]'
                  }`}
                >
                  <span>{meta.labelAr}</span>
                  <span
                    className={`tabular-nums text-[11px] font-bold ${
                      isSelected ? 'text-[#E2BE62] dark:text-[#06231A]' : 'text-[#135E46] dark:text-[#34B288]'
                    }`}
                  >
                    ({done}/{items.length})
                  </span>
                </button>
              );
            })}
          </div>

          {/* Active Prayer Header & Reset */}
          <section className="noor-card flex flex-wrap items-center justify-between gap-4 border-[#C9A23F]/40 p-5">
            <div>
              <h2 className="text-lg font-bold text-[#0B3D2E] dark:text-[#34B288]">
                أذكار {activePostPrayerMeta.labelAr}
              </h2>
              <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                {activePostPrayerMeta.badgeNoteAr} · منجز: {completedInActivePrayer} من {activePostPrayerItems.length}
              </p>
            </div>
            <button
              type="button"
              onClick={() => onResetPostPrayer(selectedPostPrayer)}
              className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-semibold transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              <span>إعادة تصفير أذكار {activePostPrayerMeta.labelAr}</span>
            </button>
          </section>

          {/* Post-Prayer Cards */}
          <section className="grid gap-4 md:grid-cols-2">
            {activePostPrayerItems.map((item) => {
              const key = postPrayerProgressKey(selectedPostPrayer, item.id);
              const count = postPrayerProgress.countsByPrayerAndId[key] ?? 0;
              const isDone = count >= item.resolvedTarget;
              const pct = Math.min(100, Math.round((count / Math.max(1, item.resolvedTarget)) * 100));
              const hasAudio =
                Boolean(item.audioFileName) &&
                isolatedAudioEngine.hasFile('adhkar', item.audioFileName ?? '');

              return (
                <article
                  key={`${selectedPostPrayer}:${item.id}`}
                  className={`noor-card flex flex-col justify-between p-5 transition-colors ${
                    isDone ? 'border-[#135E46]/50 dark:border-[#34B288]/50' : ''
                  }`}
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <h3 className="text-sm font-bold text-[#135E46] dark:text-[#34B288]">
                          {item.titleAr}
                        </h3>
                        <p className="mt-0.5 text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                          {item.source}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() =>
                          onShare(`${item.text}\n— ${item.source}\nتطبيق نور يومك`)
                        }
                        aria-label="مشاركة الذكر"
                        className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                      >
                        <Share2 className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
                      </button>
                    </div>

                    <p
                      className="font-quran mt-3 leading-relaxed"
                      style={{ fontSize: `${1.35 * settings.arabicFontScale}rem` }}
                    >
                      {item.text}
                    </p>
                    {item.noteAr && (
                      <p className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">
                        {item.noteAr}
                      </p>
                    )}
                  </div>

                  <div className="mt-4 space-y-3">
                    <div className="flex items-center justify-between text-xs">
                      <span className="tabular-nums font-bold">
                        {count} / {item.resolvedTarget}
                      </span>
                      <span className="text-[#556960] dark:text-[#A9BEB4]">
                        {isDone ? 'أتممت العدد المطلوب' : `المتبقي ${item.resolvedTarget - count}`}
                      </span>
                    </div>

                    <div className="h-2 w-full overflow-hidden rounded-full bg-[#EFE9DA] dark:bg-[#19332A]">
                      <div
                        className={`h-full transition-all duration-150 ${
                          isDone ? 'bg-[#C9A23F]' : 'bg-[#0B3D2E] dark:bg-[#34B288]'
                        }`}
                        style={{ width: `${pct}%` }}
                      />
                    </div>

                    <div className="flex flex-wrap items-center gap-2">
                      {isDone ? (
                        <div className="inline-flex min-h-[44px] flex-1 items-center justify-center gap-2 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                          <CheckCircle2 className="h-4 w-4" />
                          <span>تم الذكر بحمد الله</span>
                        </div>
                      ) : (
                        <button
                          type="button"
                          onClick={() => {
                            triggerHapticTap();
                            onIncrementPostPrayer(selectedPostPrayer, item);
                          }}
                          className="min-h-[44px] flex-1 rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-semibold text-white transition-transform active:scale-[0.98] dark:bg-[#34B288] dark:text-[#06231A]"
                        >
                          {item.resolvedTarget === 1 ? 'تم القراءة (✓)' : 'تسبيح (+1)'}
                        </button>
                      )}

                      {hasAudio && item.audioFileName && (
                        <button
                          type="button"
                          onClick={() => onPlayPostPrayerAudio(item.audioFileName!, item.text)}
                          className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-3 py-2 text-xs font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                        >
                          <Play className="h-4 w-4" />
                          <span>استماع</span>
                        </button>
                      )}
                    </div>
                  </div>
                </article>
              );
            })}
          </section>
        </div>
      ) : (
        <>
          <TasbihRosaryWidget
            tasbih={tasbih}
            settings={settings}
            equippedSkinId={missionsState.equippedTasbihSkinId}
            unlockedSkinIds={missionsState.unlockedTasbihSkinIds}
            onTap={onTasbihTap}
            onChangeMode={onChangeTasbihMode}
            onChangePhrase={onChangeTasbihPhrase}
            onResetCurrent={onResetTasbih}
            onEquipSkin={onEquipTasbihSkin}
            onOpenSkinsStore={onOpenTasbihSkinsStore}
            equippedTapSoundId={missionsState.equippedTapSoundId}
            onToggleMuteTapSound={onToggleMuteTapSound}
            onOpenTapSoundsStore={onOpenTapSoundsStore}
          />

          {renderMorningEveningScheduleCard()}

          {/* Random Dhikr Reminder Engine */}
          <section className="noor-card p-6">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div>
                <h2 className="text-lg font-bold">محرك التذكير العشوائي بالأذكار</h2>
                <p className="text-sm text-[#556960] dark:text-[#A9BEB4]">
                  فاصل مخصص من دقيقة واحدة إلى 60 دقيقة مع ساعات النشاط ومنع التكرار المتتالي.
                </p>
                <p className="mt-1 text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                  يتوقف تذكير الأذكار التلقائي قبل كل صلاة مفروضة بدقيقة واحدة ولمدة 5 دقائق ثم يستأنف دون تراكم.
                </p>
              </div>
              <button
                type="button"
                onClick={() =>
                  onUpdateReminderSettings({ dhikrRemindersEnabled: !settings.dhikrRemindersEnabled })
                }
                className={`min-h-[44px] rounded-xl px-5 py-2 text-sm font-semibold transition-colors ${
                  settings.dhikrRemindersEnabled
                    ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                    : 'border border-[#D8CEB8] text-[#556960] dark:border-[#234136] dark:text-[#A9BEB4]'
                }`}
              >
                {settings.dhikrRemindersEnabled ? 'التذكير مفعل' : 'التذكير متوقف'}
              </button>
            </div>

            <div className="mt-6 grid gap-5 md:grid-cols-3">
              <div>
                <label className="block text-sm font-medium">
                  الفاصل الزمني: كل <span className="tabular-nums font-bold">{settings.dhikrIntervalMinutes}</span> دقيقة
                </label>
                <input
                  type="range"
                  min={1}
                  max={60}
                  value={settings.dhikrIntervalMinutes}
                  onChange={(e) =>
                    onUpdateReminderSettings({
                      dhikrIntervalMinutes: Math.max(1, Math.min(60, Number(e.target.value))),
                    })
                  }
                  className="mt-3 w-full accent-[#0B3D2E] dark:accent-[#34B288]"
                />
                <div className="mt-2 flex flex-wrap gap-1.5">
                  {[5, 10, 15, 30, 60].map((m) => (
                    <button
                      key={m}
                      type="button"
                      onClick={() => onUpdateReminderSettings({ dhikrIntervalMinutes: m })}
                      className={`min-h-[36px] rounded-lg px-2.5 text-xs font-medium ${
                        settings.dhikrIntervalMinutes === m
                          ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                          : 'bg-[#F3EDE0] text-[#14241E] dark:bg-[#19332A] dark:text-[#F3EFE6]'
                      }`}
                    >
                      {m} د
                    </button>
                  ))}
                </div>
              </div>

              <div className="space-y-2.5">
                <div className="flex items-center justify-between gap-2">
                  <label className="block text-sm font-medium">ساعات النشاط (وتجنب النوم)</label>
                  <label className="inline-flex cursor-pointer items-center gap-1.5 text-xs font-semibold text-[#135E46] dark:text-[#34B288]">
                    <input
                      type="checkbox"
                      checked={Boolean(settings.dhikrActive24Hours)}
                      onChange={(e) =>
                        onUpdateReminderSettings({ dhikrActive24Hours: e.target.checked })
                      }
                      className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
                    />
                    <span>24 ساعة</span>
                  </label>
                </div>

                {settings.dhikrActive24Hours ? (
                  <p className="rounded-xl border border-[#135E46]/25 bg-[#E6F1EC]/60 px-3 py-2.5 text-xs font-medium text-[#0B3D2E] dark:border-[#34B288]/30 dark:bg-[#134836]/40 dark:text-[#D5F2E6]">
                    تعمل تذكيرات الأذكار طوال اليوم ليلاً ونهاراً دون توقف (ما عدا دقيقة قبل الصلاة وحتى 5 دقائق بعدها).
                  </p>
                ) : (
                  <>
                    <div className="flex items-center gap-2.5">
                      <div className="flex-1 space-y-1">
                        <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">من الساعة</span>
                        <select
                          value={settings.dhikrActiveStartHour}
                          onChange={(e) =>
                            onUpdateReminderSettings({ dhikrActiveStartHour: Number(e.target.value) })
                          }
                          className="min-h-[42px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-2.5 text-xs font-semibold dark:border-[#234136]"
                        >
                          {Array.from({ length: 24 }, (_, h) => (
                            <option key={h} value={h} className="dark:bg-[#10231C]">
                              {formatTimeArabic12h(h, settings.dhikrActiveStartMinute ?? 0)}
                            </option>
                          ))}
                        </select>
                        <select
                          value={settings.dhikrActiveStartMinute ?? 0}
                          onChange={(e) =>
                            onUpdateReminderSettings({ dhikrActiveStartMinute: Number(e.target.value) })
                          }
                          aria-label="دقيقة البداية"
                          className="min-h-[34px] w-full rounded-lg border border-[#E2DAC7] bg-transparent px-2 text-xs dark:border-[#234136]"
                        >
                          {[0, 15, 30, 45].map((m) => (
                            <option key={m} value={m} className="dark:bg-[#10231C]">
                              دقيقة :{String(m).padStart(2, '0')}
                            </option>
                          ))}
                        </select>
                      </div>
                      <div className="flex-1 space-y-1">
                        <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">إلى الساعة</span>
                        <select
                          value={settings.dhikrActiveEndHour}
                          onChange={(e) =>
                            onUpdateReminderSettings({ dhikrActiveEndHour: Number(e.target.value) })
                          }
                          className="min-h-[42px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-2.5 text-xs font-semibold dark:border-[#234136]"
                        >
                          {Array.from({ length: 24 }, (_, h) => (
                            <option key={h} value={h} className="dark:bg-[#10231C]">
                              {formatTimeArabic12h(h, settings.dhikrActiveEndMinute ?? 0)}
                            </option>
                          ))}
                        </select>
                        <select
                          value={settings.dhikrActiveEndMinute ?? 0}
                          onChange={(e) =>
                            onUpdateReminderSettings({ dhikrActiveEndMinute: Number(e.target.value) })
                          }
                          aria-label="دقيقة النهاية"
                          className="min-h-[34px] w-full rounded-lg border border-[#E2DAC7] bg-transparent px-2 text-xs dark:border-[#234136]"
                        >
                          {[0, 15, 30, 45].map((m) => (
                            <option key={m} value={m} className="dark:bg-[#10231C]">
                              دقيقة :{String(m).padStart(2, '0')}
                            </option>
                          ))}
                        </select>
                      </div>
                    </div>
                    <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                      النافذة الحالية: من{' '}
                      <strong className="text-[#0B3D2E] dark:text-[#34B288]">
                        {formatTimeArabic12h(
                          settings.dhikrActiveStartHour,
                          settings.dhikrActiveStartMinute ?? 0
                        )}
                      </strong>{' '}
                      إلى{' '}
                      <strong className="text-[#0B3D2E] dark:text-[#34B288]">
                        {formatTimeArabic12h(
                          settings.dhikrActiveEndHour,
                          settings.dhikrActiveEndMinute ?? 0
                        )}
                      </strong>
                      {settings.dhikrActiveStartHour * 60 + (settings.dhikrActiveStartMinute ?? 0) >
                      settings.dhikrActiveEndHour * 60 + (settings.dhikrActiveEndMinute ?? 0)
                        ? ' (تعبر منتصف الليل).'
                        : '.'}
                    </p>
                  </>
                )}
              </div>

              <div className="flex flex-col justify-between gap-3">
                <div>
                  <label className="block text-sm font-medium">نمط الاختيار</label>
                  <div className="mt-2 flex rounded-xl bg-[#F3EDE0] p-1 dark:bg-[#19332A]">
                    <button
                      type="button"
                      onClick={() => onUpdateReminderSettings({ dhikrRandomMode: true })}
                      className={`min-h-[38px] flex-1 rounded-lg text-xs font-medium transition-colors ${
                        settings.dhikrRandomMode
                          ? 'bg-white text-[#0B3D2E] shadow-sm dark:bg-[#10231C] dark:text-[#F3EFE6]'
                          : 'text-[#556960] dark:text-[#A9BEB4]'
                      }`}
                    >
                      عشوائي دون تكرار
                    </button>
                    <button
                      type="button"
                      onClick={() => onUpdateReminderSettings({ dhikrRandomMode: false })}
                      className={`min-h-[38px] flex-1 rounded-lg text-xs font-medium transition-colors ${
                        !settings.dhikrRandomMode
                          ? 'bg-white text-[#0B3D2E] shadow-sm dark:bg-[#10231C] dark:text-[#F3EFE6]'
                          : 'text-[#556960] dark:text-[#A9BEB4]'
                      }`}
                    >
                      متسلسل
                    </button>
                  </div>
                </div>

                <div className="space-y-2">
                  <label className="block text-sm font-medium">حالة صوت التذكير</label>
                  <select
                    value={settings.dhikrSoundMode}
                    onChange={(e) =>
                      onUpdateReminderSettings({
                        dhikrSoundMode: e.target.value as NotificationSoundMode,
                      })
                    }
                    className="min-h-[42px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-xs dark:border-[#234136]"
                  >
                    <option value="audio" className="dark:bg-[#10231C]">صوت التنبيه التلقائي</option>
                    <option value="silent" className="dark:bg-[#10231C]">إشعار صامت</option>
                    <option value="disabled" className="dark:bg-[#10231C]">معطل</option>
                  </select>
                </div>

                <button
                  type="button"
                  onClick={onTestReminder}
                  className="inline-flex min-h-[44px] items-center justify-center gap-2 rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                >
                  <Bell className="h-4 w-4" />
                  <span>اختبار إشعار الذكر الآن</span>
                </button>
              </div>
            </div>

            <p className="mt-4 text-xs text-[#556960] dark:text-[#A9BEB4]">
              {(() => {
                const dhikrAudioCount = isolatedAudioEngine.listAttachedFiles('adhkar').length;
                const duaAudioCount = isolatedAudioEngine.listAttachedFiles('dua').length;
                const totalReady = dhikrAudioCount + duaAudioCount;
                if (totalReady > 0) {
                  return `الصوتيات الجاهزة للتشغيل التلقائي عند التذكير: ${dhikrAudioCount} أذكار و${duaAudioCount} أدعية (تعمل تلقائياً كل ${settings.dhikrIntervalMinutes} دقيقة خلال ساعات النشاط).`;
                }
                return 'سيعمل التذكير بالإشعارات الصوتية فور توفرها.';
              })()}
            </p>
          </section>

          {/* Dhikr Cards Grid with Circular Progress Ring & Haptic Tap */}
          <section className="grid gap-5 md:grid-cols-2">
            {adhkar.map((item) => {
              const pct = Math.min(100, Math.round((item.currentCount / Math.max(1, item.customTarget)) * 100));
              const hasAudio = isolatedAudioEngine.hasFile('adhkar', item.audioFileName);
              const isAutoRepeating = autoRepeatId === item.id;
              const radius = 16;
              const circumference = 2 * Math.PI * radius;
              const strokeOffset = circumference - (pct / 100) * circumference;

              return (
                <article
                  key={item.id}
                  className="noor-card flex flex-col justify-between p-6"
                >
                  <div>
                    <div className="flex items-center justify-between gap-3">
                      <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                        {item.category}
                      </p>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          onClick={() => onToggleFavorite(item.id)}
                          aria-label="تفضيل الذكر"
                          className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl transition-colors hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                        >
                          <Heart
                            className={`h-4 w-4 ${
                              item.isFavorite ? 'fill-[#C9A23F] text-[#C9A23F]' : 'text-[#556960] dark:text-[#A9BEB4]'
                            }`}
                          />
                        </button>
                        <button
                          type="button"
                          onClick={() => onShare(`${item.text}\n— ${item.source}\nتطبيق نور يومك`)}
                          aria-label="مشاركة الذكر"
                          className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl transition-colors hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                        >
                          <Share2 className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
                        </button>
                      </div>
                    </div>

                    <p
                      className="font-quran mt-3 leading-relaxed"
                      style={{ fontSize: `${1.45 * settings.arabicFontScale}rem` }}
                    >
                      {item.text}
                    </p>
                    <p className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">{item.source}</p>
                  </div>

                  <div className="mt-5 space-y-4">
                    <div className="h-2 w-full overflow-hidden rounded-full bg-[#EFE9DA] dark:bg-[#19332A]">
                      <div
                        className={`h-full transition-all duration-150 ${
                          pct >= 100 ? 'bg-[#C9A23F]' : 'bg-[#0B3D2E] dark:bg-[#34B288]'
                        }`}
                        style={{ width: `${pct}%` }}
                      />
                    </div>

                    <div className="flex flex-wrap items-center justify-between gap-3">
                      <div className="flex items-center gap-2.5 text-sm">
                        {/* Circular SVG Progress Ring */}
                        <div className="relative flex h-10 w-10 shrink-0 items-center justify-center">
                          <svg className="h-10 w-10 -rotate-90" viewBox="0 0 40 40">
                            <circle
                              cx="20"
                              cy="20"
                              r={radius}
                              fill="none"
                              stroke="currentColor"
                              strokeWidth="3"
                              className="text-[#EFE9DA] dark:text-[#19332A]"
                            />
                            <circle
                              cx="20"
                              cy="20"
                              r={radius}
                              fill="none"
                              stroke="currentColor"
                              strokeWidth="3"
                              strokeLinecap="round"
                              strokeDasharray={circumference}
                              strokeDashoffset={strokeOffset}
                              className={
                                pct >= 100
                                  ? 'text-[#C9A23F]'
                                  : 'text-[#0B3D2E] dark:text-[#34B288]'
                              }
                            />
                          </svg>
                          <span className="tabular-nums absolute text-[10px] font-bold">
                            {pct}%
                          </span>
                        </div>
                        <span className="tabular-nums font-bold">
                          {item.currentCount} / {item.customTarget}
                        </span>
                        <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">· الهدف:</span>
                        <input
                          type="number"
                          min={1}
                          max={10000}
                          value={item.customTarget}
                          onChange={(e) => onUpdateTarget(item.id, Math.max(1, Number(e.target.value)))}
                          className="tabular-nums w-16 rounded-lg border border-[#D8CEB8] bg-transparent px-2 py-1 text-center text-xs dark:border-[#234136]"
                        />
                      </div>

                      <label className="inline-flex cursor-pointer items-center gap-2 text-xs text-[#556960] dark:text-[#A9BEB4]">
                        <input
                          type="checkbox"
                          checked={item.includeInRandomReminder}
                          onChange={() => onToggleInReminder(item.id)}
                          className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
                        />
                        <span>في التذكير العشوائي</span>
                      </label>
                    </div>

                    <div className="flex flex-wrap items-center gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          triggerHapticTap();
                          onIncrement(item.id);
                        }}
                        className="min-h-[44px] flex-1 rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-semibold text-white transition-transform active:scale-[0.98] dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        تسبيح (+1)
                      </button>
                      <button
                        type="button"
                        onClick={() => setAutoRepeatId(isAutoRepeating ? null : item.id)}
                        className="inline-flex min-h-[44px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3 py-2 text-xs font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                      >
                        {isAutoRepeating ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
                        <span>{isAutoRepeating ? 'إيقاف التكرار' : 'تكرار تلقائي'}</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => onReset(item.id)}
                        aria-label="تصفير العداد"
                        className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[#D8CEB8] transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                      >
                        <RotateCcw className="h-4 w-4" />
                      </button>
                      {hasAudio && (
                        <button
                          type="button"
                          onClick={() => onPlayAudio(item)}
                          className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-3 py-2 text-xs font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                        >
                          <Play className="h-4 w-4" />
                          <span>استماع</span>
                        </button>
                      )}
                    </div>
                  </div>
                </article>
              );
            })}
          </section>
        </>
      )}
    </div>
  );
};
