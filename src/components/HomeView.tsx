import React, { useEffect, useMemo, useState } from 'react';
import {
  Bell,
  BookOpen,
  Coins,
  Compass,
  Flame,
  Heart,
  MapPin,
  Play,
  Sparkles,
  Square,
  Sun,
  Trophy,
  Volume2,
} from 'lucide-react';
import { APP_IDENTITY } from '../data/islamicContent';
import { AUDIO_CATEGORY_INFO, CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
import { DAILY_MISSIONS } from '../utils/missions';
import {
  formatGregorianDateArabic,
  formatHijriDateArabic,
  formatMinutesArabic,
  getMinutesForPrayer,
} from '../utils/prayerTimes';
import {
  DhikrItem,
  DuaItem,
  HadithItem,
  MissionsState,
  NoorAppSettings,
  NoorTab,
  PostPrayerKey,
  PrayerDaySchedule,
  PrayerId,
  QuranSurah,
  SunnahChallengeState,
} from '../types/noor';
import { SunnahChallengeWindow } from '../utils/sunnahChallenge';
import { GeometricLattice } from './IslamicVisuals';
import { SunnahChallengeCard } from './SunnahChallengeCard';

interface HomeViewProps {
  settings: NoorAppSettings;
  schedule: PrayerDaySchedule;
  adhkar: DhikrItem[];
  duas: DuaItem[];
  surahs: QuranSurah[];
  hadiths: HadithItem[];
  missionsState: MissionsState;
  audioState: CategoryAudioState;
  sunnahWindow: SunnahChallengeWindow;
  sunnahChallenge: SunnahChallengeState;
  onAcceptSunnahChallenge: () => void;
  onToggleSunnahPrayer: (prayer: PostPrayerKey) => void;
  onToggleSunnahMorningEvening: () => void;
  onToggleSunnahPostPrayer: () => void;
  onToggleSunnahFasting: () => void;
  onStopAudio: () => void;
  onPlayDhikrAudio: (d: DhikrItem) => void;
  onPlayDuaAudio: (d: DuaItem) => void;
  onNavigate: (tab: NoorTab) => void;
  onOpenPostPrayer: (prayer: PostPrayerKey) => void;
  onOpenSurah: (surahNumber: number) => void;
  onOpenMorningEveningAdhkar: () => void;
  onOpenHadith: () => void;
  onOpenCreatorSupport: () => void;
}

const ORDERED_PRAYERS: Array<{ id: PrayerId; label: string }> = [
  { id: 'fajr', label: 'الفجر' },
  { id: 'sunrise', label: 'الشروق' },
  { id: 'dhuhr', label: 'الظهر' },
  { id: 'asr', label: 'العصر' },
  { id: 'maghrib', label: 'المغرب' },
  { id: 'isha', label: 'العشاء' },
];

const OBLIGATORY_PRAYER_META: Array<{ id: PostPrayerKey; label: string }> = [
  { id: 'fajr', label: 'الفجر' },
  { id: 'dhuhr', label: 'الظهر' },
  { id: 'asr', label: 'العصر' },
  { id: 'maghrib', label: 'المغرب' },
  { id: 'isha', label: 'العشاء' },
];

export const HomeView: React.FC<HomeViewProps> = ({
  settings,
  schedule,
  adhkar,
  duas,
  surahs,
  hadiths,
  missionsState,
  audioState,
  sunnahWindow,
  sunnahChallenge,
  onAcceptSunnahChallenge,
  onToggleSunnahPrayer,
  onToggleSunnahMorningEvening,
  onToggleSunnahPostPrayer,
  onToggleSunnahFasting,
  onStopAudio,
  onPlayDhikrAudio,
  onPlayDuaAudio,
  onNavigate,
  onOpenPostPrayer,
  onOpenSurah,
  onOpenMorningEveningAdhkar,
  onOpenHadith,
  onOpenCreatorSupport,
}) => {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 1000);
    return () => window.clearInterval(id);
  }, []);

  const dayOfYear = useMemo(() => {
    const start = new Date(now.getFullYear(), 0, 0);
    return Math.floor((now.getTime() - start.getTime()) / 86_400_000);
  }, [now]);

  const nowSeconds = now.getHours() * 3600 + now.getMinutes() * 60 + now.getSeconds();
  const nextPrayer = useMemo(() => {
    for (let i = 0; i < ORDERED_PRAYERS.length; i++) {
      const p = ORDERED_PRAYERS[i];
      const mins = getMinutesForPrayer(schedule, p.id);
      if (mins * 60 > nowSeconds) {
        const prevIdx = (i - 1 + ORDERED_PRAYERS.length) % ORDERED_PRAYERS.length;
        const prevMins = getMinutesForPrayer(schedule, ORDERED_PRAYERS[prevIdx].id);
        const spanSecs = (i === 0 ? 1440 - prevMins + mins : mins - prevMins) * 60;
        const remainingSecs = mins * 60 - nowSeconds;
        const elapsedPct =
          spanSecs > 0
            ? Math.max(0, Math.min(100, Math.round(((spanSecs - remainingSecs) / spanSecs) * 100)))
            : 0;
        return { ...p, minutes: mins, remainingSeconds: remainingSecs, elapsedPct };
      }
    }
    const fajrMins = schedule.fajrMinutes;
    const ishaMins = schedule.ishaMinutes;
    const spanSecs = (1440 - ishaMins + fajrMins) * 60;
    const remainingSecs = 86400 - nowSeconds + fajrMins * 60;
    const elapsedPct =
      spanSecs > 0
        ? Math.max(0, Math.min(100, Math.round(((spanSecs - remainingSecs) / spanSecs) * 100)))
        : 0;
    return {
      id: 'fajr' as PrayerId,
      label: 'الفجر',
      minutes: fajrMins,
      remainingSeconds: remainingSecs,
      elapsedPct,
    };
  }, [schedule, nowSeconds]);

  const recentObligatoryPrayer = useMemo(() => {
    const nowMins = Math.floor(nowSeconds / 60);
    for (let i = OBLIGATORY_PRAYER_META.length - 1; i >= 0; i--) {
      const p = OBLIGATORY_PRAYER_META[i];
      if (nowMins >= getMinutesForPrayer(schedule, p.id)) {
        return p;
      }
    }
    return OBLIGATORY_PRAYER_META[OBLIGATORY_PRAYER_META.length - 1];
  }, [schedule, nowSeconds]);

  const isMorningWindow = now.getHours() < 15;
  const isFriday = now.getDay() === 5;
  const lastReadSurahObj = useMemo(
    () => surahs.find((s) => s.number === (settings.lastReadSurah || 1)) ?? null,
    [surahs, settings.lastReadSurah]
  );

  const countdown = `${String(Math.floor(nextPrayer.remainingSeconds / 3600)).padStart(2, '0')}:${String(
    Math.floor((nextPrayer.remainingSeconds % 3600) / 60)
  ).padStart(2, '0')}:${String(nextPrayer.remainingSeconds % 60).padStart(2, '0')}`;

  const dailyDhikr = adhkar[dayOfYear % Math.max(1, adhkar.length)];
  const dailyDua = duas[dayOfYear % Math.max(1, duas.length)];
  const dailyHadith = hadiths[dayOfYear % Math.max(1, hadiths.length)];

  const dailyVerse = useMemo(() => {
    if (surahs.length === 0) return null;
    const flat = surahs.flatMap((s) => s.ayahs.map((a) => ({ surahName: s.name, n: a.n, t: a.t })));
    return flat[(dayOfYear * 17) % flat.length] ?? null;
  }, [surahs, dayOfYear]);

  const hasDailyDhikrAudio =
    dailyDhikr !== undefined && isolatedAudioEngine.hasFile('adhkar', dailyDhikr.audioFileName);
  const hasDailyDuaAudio =
    dailyDua !== undefined && isolatedAudioEngine.hasFile('dua', dailyDua.audioFileName);

  const completedMissionsCount = missionsState.awardedMissionIdsToday.length;

  return (
    <div className="space-y-5">
      {/* Active Audio Control Strip */}
      {(audioState.isPlaying || audioState.errorMessage) && (
        <section className="noor-card flex flex-wrap items-center justify-between gap-4 border-[#C9A23F]/60 p-4">
          <div className="flex items-center gap-3">
            <Volume2 className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
            <div>
              {audioState.category && (
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  {AUDIO_CATEGORY_INFO[audioState.category].titleAr}
                </p>
              )}
              <p className="text-sm font-semibold">{audioState.errorMessage ?? audioState.title}</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onStopAudio}
            className="inline-flex min-h-[42px] items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-red-700"
          >
            <Square className="h-3.5 w-3.5" />
            <span>{audioState.category === 'adhan' ? 'إيقاف الأذان' : 'إيقاف الصوت'}</span>
          </button>
        </section>
      )}

      {/* 1. Compact Top Header: App Identity, Hijri/Gregorian Dates & Quick Controls */}
      <section className="noor-card flex flex-wrap items-center justify-between gap-4 px-5 py-4">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <h1 className="font-quran text-xl font-bold text-[#0B3D2E] dark:text-[#34B288]">
              {APP_IDENTITY.nameAr}
            </h1>
            <span className="text-xs text-[#9E781C] dark:text-[#E2BE62]">
              · {APP_IDENTITY.sloganAr}
            </span>
          </div>
          <p className="text-xs font-medium text-[#4A5B53] dark:text-[#B5C4BD]">
            {formatHijriDateArabic(now)} · {formatGregorianDateArabic(now)}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => onNavigate('missions')}
            className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#C9A23F]/45 bg-[#FBF8F1] px-3 text-xs font-semibold text-[#0B3D2E] hover:bg-[#F3EDE0] dark:border-[#C9A23F]/35 dark:bg-[#162C24] dark:text-[#E2BE62]"
          >
            <Flame className="h-3.5 w-3.5 text-[#C9A23F]" />
            <span className="tabular-nums">مواظبة: {missionsState.currentStreak || 1} يوم</span>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('prayer')}
            className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#E2DAC7] bg-[#FBF8F1] px-3 text-xs font-medium text-[#14241E] hover:bg-[#F2ECE0] dark:border-[#234136] dark:bg-[#0A1914] dark:text-[#F3EFE6] dark:hover:bg-[#19332A]"
          >
            <MapPin className="h-3.5 w-3.5 text-[#135E46] dark:text-[#34B288]" />
            <span>{schedule.cityName}</span>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('missions')}
            className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#C9A23F]/45 bg-[#FBF8F1] px-3 text-xs font-semibold text-[#0B3D2E] hover:bg-[#F3EDE0] dark:border-[#C9A23F]/35 dark:bg-[#162C24] dark:text-[#E2BE62]"
          >
            <Trophy className="h-3.5 w-3.5 text-[#C9A23F]" />
            <span className="tabular-nums">{missionsState.pointsBalance} نقطة</span>
          </button>
        </div>
      </section>

      {/* 2. Premium Next Prayer Card with Exact Time, Countdown & Elapsed Progress */}
      <section className="relative overflow-hidden rounded-3xl border border-[#C9A23F]/35 bg-gradient-to-bl from-[#0B3D2E] via-[#12533F] to-[#082B20] p-6 text-[#FBF8F1] shadow-md sm:p-7">
        <GeometricLattice className="pointer-events-none absolute -left-16 -top-16 h-64 w-64 text-[#C9A23F]" />

        <div className="relative z-10 flex flex-col gap-5 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-xs font-semibold text-[#E2BE62]">الصلاة القادمة</p>
            <div className="mt-1 flex items-baseline gap-3">
              <h2 className="text-3xl font-bold sm:text-4xl">{nextPrayer.label}</h2>
              <span className="tabular-nums text-lg font-semibold text-[#E2BE62]">
                {formatMinutesArabic(nextPrayer.minutes)}
              </span>
            </div>
            <p className="mt-1.5 text-xs text-[#FBF8F1]/80">
              حسب التوقيت المحلي لمدينة {schedule.cityName}
            </p>
          </div>

          <div className="rounded-2xl border border-white/15 bg-black/20 px-5 py-3 text-right backdrop-blur-sm sm:text-left">
            <p className="text-[11px] text-[#FBF8F1]/75">المتبقي على الأذان</p>
            <p className="tabular-nums mt-0.5 text-3xl font-bold tracking-wider text-[#E2BE62] sm:text-4xl">
              {countdown}
            </p>
          </div>
        </div>

        {/* Prayer Interval Elapsed Progress Bar */}
        <div className="relative z-10 mt-5 space-y-1.5">
          <div className="flex items-center justify-between text-[11px] text-[#FBF8F1]/80">
            <span>انقضى من الوقت نحو {nextPrayer.label}</span>
            <span className="tabular-nums font-semibold text-[#E2BE62]">{nextPrayer.elapsedPct}%</span>
          </div>
          <div className="h-1.5 w-full overflow-hidden rounded-full bg-white/15">
            <div
              className="h-full rounded-full bg-[#E2BE62] transition-all duration-500"
              style={{ width: `${nextPrayer.elapsedPct}%` }}
            />
          </div>
        </div>
      </section>

      {/* Smart Time-Aware & Daily Shortcuts Bar */}
      <section className={`grid gap-2.5 sm:grid-cols-2 ${isFriday ? 'lg:grid-cols-4' : 'lg:grid-cols-3'}`}>
        <button
          type="button"
          onClick={onOpenMorningEveningAdhkar}
          className="noor-card flex min-h-[60px] items-center gap-3 p-3.5 text-right transition-colors hover:border-[#0B3D2E] dark:hover:border-[#34B288]"
        >
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#F3EDE0] text-[#0B3D2E] dark:bg-[#19332A] dark:text-[#E2BE62]">
            <Sun className="h-5 w-5" />
          </div>
          <div>
            <p className="text-xs font-bold text-[#0B3D2E] dark:text-[#34B288]">
              {isMorningWindow ? 'أذكار الصباح' : 'أذكار المساء'}
            </p>
            <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
              افتح حصن المسلم الآن
            </p>
          </div>
        </button>

        <button
          type="button"
          onClick={() => onOpenPostPrayer(recentObligatoryPrayer.id)}
          className="noor-card flex min-h-[60px] items-center gap-3 p-3.5 text-right transition-colors hover:border-[#0B3D2E] dark:hover:border-[#34B288]"
        >
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#F3EDE0] text-[#0B3D2E] dark:bg-[#19332A] dark:text-[#E2BE62]">
            <Heart className="h-5 w-5" />
          </div>
          <div>
            <p className="text-xs font-bold text-[#0B3D2E] dark:text-[#34B288]">
              أذكار بعد صلاة {recentObligatoryPrayer.label}
            </p>
            <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
              الورد المأثور دبر الصلاة
            </p>
          </div>
        </button>

        <button
          type="button"
          onClick={() => onOpenSurah(settings.lastReadSurah || 1)}
          className="noor-card flex min-h-[60px] items-center gap-3 p-3.5 text-right transition-colors hover:border-[#0B3D2E] dark:hover:border-[#34B288]"
        >
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#F3EDE0] text-[#0B3D2E] dark:bg-[#19332A] dark:text-[#E2BE62]">
            <BookOpen className="h-5 w-5" />
          </div>
          <div className="min-w-0">
            <p className="truncate text-xs font-bold text-[#0B3D2E] dark:text-[#34B288]">
              تابع القراءة: {lastReadSurahObj ? lastReadSurahObj.name : 'سورة الفاتحة'}
            </p>
            <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
              الآية {settings.lastReadAyah || 1} من المصحف
            </p>
          </div>
        </button>

        {isFriday && (
          <button
            type="button"
            onClick={() => onOpenSurah(18)}
            className="noor-card flex min-h-[60px] items-center gap-3 border-[#C9A23F]/55 p-3.5 text-right transition-colors hover:border-[#0B3D2E] dark:hover:border-[#34B288]"
          >
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#0B3D2E] text-[#E2BE62] dark:bg-[#34B288] dark:text-[#06231A]">
              <Sparkles className="h-5 w-5" />
            </div>
            <div>
              <p className="text-xs font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
                ورد الجمعة: سورة الكهف
              </p>
              <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                نورٌ ما بين الجمعتين
              </p>
            </div>
          </button>
        )}
      </section>

      {/* Monday / Thursday Sunnah Fasting Hero Challenge (Sunday & Wednesday 1h after Isha + Mon/Thu) */}
      {sunnahWindow.isVisibleOnHome && (
        <SunnahChallengeCard
          windowInfo={sunnahWindow}
          challengeState={sunnahChallenge}
          onAcceptChallenge={onAcceptSunnahChallenge}
          onTogglePrayer={onToggleSunnahPrayer}
          onToggleMorningEvening={onToggleSunnahMorningEvening}
          onTogglePostPrayer={onToggleSunnahPostPrayer}
          onToggleFasting={onToggleSunnahFasting}
          onOpenMorningEveningAdhkar={onOpenMorningEveningAdhkar}
          onOpenPostPrayerAdhkar={onOpenPostPrayer}
        />
      )}

      {/* 3. Compact Daily Dua / Audio Reminder Card */}
      {dailyDua && (
        <section className="noor-card p-5">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#EFE9DA] pb-3 dark:border-[#1D382E]">
            <div className="flex items-center gap-2">
              <Sparkles className="h-4 w-4 text-[#C9A23F]" />
              <h2 className="text-sm font-bold text-[#0B3D2E] dark:text-[#34B288]">
                دعاء اليوم · {dailyDua.category}
              </h2>
            </div>
            <button
              type="button"
              onClick={() => onNavigate('adhkar')}
              className="inline-flex items-center gap-1.5 text-xs font-medium text-[#556960] hover:text-[#0B3D2E] dark:text-[#A9BEB4] dark:hover:text-[#34B288]"
            >
              <Bell className="h-3.5 w-3.5 text-[#C9A23F]" />
              <span>
                {settings.dhikrRemindersEnabled
                  ? `التنبيه التلقائي: كل ${settings.dhikrIntervalMinutes} د`
                  : 'التنبيه التلقائي متوقف'}
              </span>
            </button>
          </div>

          <p
            className="font-quran mt-3 leading-relaxed"
            style={{ fontSize: `${1.25 * settings.arabicFontScale}rem` }}
          >
            {dailyDua.text}
          </p>

          <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
            <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
              {dailyDua.source} · {dailyDua.reference}
            </p>
            <div className="flex flex-wrap items-center gap-2">
              {hasDailyDuaAudio && (
                <button
                  type="button"
                  onClick={() => onPlayDuaAudio(dailyDua)}
                  className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-3.5 text-xs font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
                >
                  <Play className="h-3.5 w-3.5" />
                  <span>استماع</span>
                </button>
              )}
              <button
                type="button"
                onClick={() => onNavigate('dua')}
                className="min-h-[40px] rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              >
                مكتبة الأدعية
              </button>
            </div>
          </div>
        </section>
      )}

      {/* 4. Equal-Spaced 6-Prayer Timetable */}
      <section className="noor-card p-5">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-base font-bold">مواقيت الصلاة اليوم</h2>
          <button
            type="button"
            onClick={() => onNavigate('prayer')}
            className="text-xs font-semibold text-[#135E46] hover:underline dark:text-[#34B288]"
          >
            إعدادات الأذان
          </button>
        </div>

        <div className="grid grid-cols-3 gap-2.5 sm:grid-cols-6">
          {ORDERED_PRAYERS.map((p) => {
            const isNext = p.id === nextPrayer.id;
            return (
              <button
                key={p.id}
                type="button"
                onClick={() => onNavigate('prayer')}
                className={`flex min-h-[68px] flex-col items-center justify-center rounded-2xl border p-2.5 text-center transition-colors ${
                  isNext
                    ? 'border-[#C9A23F] bg-[#0B3D2E] text-[#FBF8F1] dark:border-[#E2BE62] dark:bg-[#134836]'
                    : 'border-[#EFE9DA] bg-[#FBF8F1] text-[#14241E] hover:border-[#135E46]/40 dark:border-[#1D382E] dark:bg-[#0A1914] dark:text-[#F3EFE6]'
                }`}
              >
                <span className={`text-xs font-medium ${isNext ? 'text-[#E2BE62]' : 'opacity-75'}`}>
                  {p.label}
                </span>
                <span className="tabular-nums mt-1 text-sm font-bold">
                  {formatMinutesArabic(getMinutesForPrayer(schedule, p.id))}
                </span>
              </button>
            );
          })}
        </div>
      </section>

      {/* 5. Full-Width Daily Dhikr Card */}
      {dailyDhikr && (
        <article className="noor-card p-6">
          <div className="flex items-center justify-between gap-2">
            <p className="text-xs font-bold text-[#135E46] dark:text-[#34B288]">
              ذكر اليوم · {dailyDhikr.category}
            </p>
            <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">
              الهدف المقترح: {dailyDhikr.customTarget}
            </span>
          </div>

          <p
            className="font-quran mt-4 leading-relaxed"
            style={{ fontSize: `${1.5 * settings.arabicFontScale}rem` }}
          >
            {dailyDhikr.text}
          </p>
          <p className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">{dailyDhikr.source}</p>

          <div className="mt-5 flex flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={() => onNavigate('adhkar')}
              className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-5 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
            >
              فتح عداد الأذكار
            </button>
            {hasDailyDhikrAudio && (
              <button
                type="button"
                onClick={() => onPlayDhikrAudio(dailyDhikr)}
                className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              >
                <Play className="h-4 w-4" />
                <span>استماع</span>
              </button>
            )}
          </div>
        </article>
      )}

      {/* 6. Full-Width Verse of the Day Card */}
      <article className="noor-card p-6">
        <div className="flex items-center justify-between gap-2">
          <p className="text-xs font-bold text-[#135E46] dark:text-[#34B288]">
            آية اليوم {dailyVerse ? `· ${dailyVerse.surahName} · الآية ${dailyVerse.n}` : ''}
          </p>
          <BookOpen className="h-4 w-4 text-[#C9A23F]" />
        </div>

        {dailyVerse ? (
          <p
            className="font-quran mt-4 leading-loose"
            style={{ fontSize: `${1.45 * settings.arabicFontScale}rem` }}
          >
            {dailyVerse.t}{' '}
            <span className="tabular-nums text-base font-bold text-[#C9A23F]">
              ﴿{dailyVerse.n}﴾
            </span>
          </p>
        ) : (
          <p className="mt-3 text-sm text-[#556960]">جارٍ تحميل المصحف الشريف...</p>
        )}

        <div className="mt-5">
          <button
            type="button"
            onClick={() => onNavigate('quran')}
            className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-5 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
          >
            فتح المصحف الشريف
          </button>
        </div>
      </article>

      {/* 7. Remaining Home Widgets Arranged Consistently */}
      {/* Daily Missions & Standalone Store Banner */}
      <section className="noor-card flex flex-wrap items-center justify-between gap-4 border-[#C9A23F]/40 p-6">
        <div className="flex items-start gap-3">
          <Trophy className="mt-0.5 h-6 w-6 shrink-0 text-[#C9A23F]" />
          <div>
            <h2 className="text-base font-bold">مهماتي اليومية والمتجر</h2>
            <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
              أنجزت اليوم <span className="tabular-nums font-bold">{completedMissionsCount}</span> من{' '}
              <span className="tabular-nums">{DAILY_MISSIONS.length}</span> مهام · رصيدك:{' '}
              <span className="tabular-nums inline-flex items-center gap-1 font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
                <Coins className="h-3.5 w-3.5" />
                {missionsState.pointsBalance} نقطة
              </span>
            </p>
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => onNavigate('missions')}
            className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-5 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
          >
            فتح المهام
          </button>
          <button
            type="button"
            onClick={() => onNavigate('store')}
            className="min-h-[44px] rounded-xl border border-[#C9A23F] px-5 py-2 text-sm font-semibold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
          >
            فتح المتجر
          </button>
        </div>
      </section>

      {/* Daily Hadith Card */}
      {dailyHadith && (
        <article className="noor-card p-6">
          <div className="flex items-center justify-between gap-2">
            <p className="text-xs font-bold text-[#135E46] dark:text-[#34B288]">
              حديث اليوم · {dailyHadith.collectionName}
            </p>
            <Compass className="h-4 w-4 text-[#135E46] dark:text-[#34B288]" />
          </div>
          <p className="mt-3 line-clamp-4 leading-relaxed text-sm sm:text-base">{dailyHadith.text}</p>
          <p className="mt-3 text-xs text-[#556960] dark:text-[#A9BEB4]">
            الراوي: {dailyHadith.narrator} · المصنف: {dailyHadith.compiler} · {dailyHadith.gradeSummary}
          </p>
          <div className="mt-4">
            <button
              type="button"
              onClick={onOpenHadith}
              className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              فتح مكتبة الحديث الشريف
            </button>
          </div>
        </article>
      )}

      {/* Creator Support Card */}
      <section className="noor-card flex flex-wrap items-center justify-between gap-4 border-[#C9A23F]/45 p-6">
        <div className="flex items-start gap-3">
          <Heart className="mt-0.5 h-6 w-6 shrink-0 fill-[#C9A23F] text-[#C9A23F]" />
          <div>
            <h2 className="text-base font-bold">دعم صاحب التطبيق</h2>
            <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
              ادعُ لصانع التطبيق ولوالديه وأهله وإخوته واستمع للدعاء الكامل من الصفحة المخصصة.
            </p>
          </div>
        </div>
        <button
          type="button"
          onClick={onOpenCreatorSupport}
          className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-5 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
        >
          فتح صفحة دعم صاحب التطبيق
        </button>
      </section>
    </div>
  );
};
