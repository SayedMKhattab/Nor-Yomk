import React, { useEffect, useMemo, useState } from 'react';
import { BookOpen, Clock, Compass, Heart, Play, Sparkles, Square, Volume2 } from 'lucide-react';
import { AUDIO_CATEGORY_INFO, CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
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
  NoorAppSettings,
  NoorTab,
  PrayerDaySchedule,
  PrayerId,
  QuranSurah,
} from '../types/noor';
import { GeometricLattice } from './IslamicVisuals';

interface HomeViewProps {
  settings: NoorAppSettings;
  schedule: PrayerDaySchedule;
  adhkar: DhikrItem[];
  duas: DuaItem[];
  surahs: QuranSurah[];
  hadiths: HadithItem[];
  audioState: CategoryAudioState;
  onStopAudio: () => void;
  onPlayDhikrAudio: (d: DhikrItem) => void;
  onNavigate: (tab: NoorTab) => void;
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

export const HomeView: React.FC<HomeViewProps> = ({
  settings,
  schedule,
  adhkar,
  duas,
  surahs,
  hadiths,
  audioState,
  onStopAudio,
  onPlayDhikrAudio,
  onNavigate,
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
    for (const p of ORDERED_PRAYERS) {
      const mins = getMinutesForPrayer(schedule, p.id);
      if (mins * 60 > nowSeconds) {
        return { ...p, minutes: mins, remainingSeconds: mins * 60 - nowSeconds };
      }
    }
    const fajrMins = schedule.fajrMinutes;
    return {
      id: 'fajr' as PrayerId,
      label: 'الفجر',
      minutes: fajrMins,
      remainingSeconds: 86400 - nowSeconds + fajrMins * 60,
    };
  }, [schedule, nowSeconds]);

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

  return (
    <div className="space-y-8">
      {/* Primary Hero Anchor: Dates, Next Prayer, Live Countdown & Today's Schedule */}
      <section className="relative overflow-hidden rounded-3xl bg-gradient-to-bl from-[#0B3D2E] via-[#11503D] to-[#082B20] p-6 text-[#FBF8F1] sm:p-8">
        <GeometricLattice className="pointer-events-none absolute -left-16 -top-16 h-64 w-64 text-[#C9A23F]" />

        <div className="relative z-10 flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <p className="text-sm font-medium text-[#E2BE62]">
              {formatHijriDateArabic(now)} · {formatGregorianDateArabic(now)}
            </p>
            <h1 className="mt-2 text-balance text-2xl font-bold sm:text-3xl">
              الصلاة القادمة: {nextPrayer.label}
            </h1>
            <p className="mt-1 text-sm text-[#FBF8F1]/80">
              {schedule.cityName} · موعد الأذان {formatMinutesArabic(nextPrayer.minutes)}
            </p>
          </div>

          <div className="text-right lg:text-left">
            <p className="text-xs text-[#FBF8F1]/75">الوقت المتبقي</p>
            <p className="tabular-nums mt-1 text-4xl font-bold tracking-wider text-[#E2BE62]">
              {countdown}
            </p>
          </div>
        </div>

        <div className="relative z-10 mt-6 grid grid-cols-3 gap-3 border-t border-white/15 pt-5 sm:grid-cols-6">
          {ORDERED_PRAYERS.map((p) => {
            const isNext = p.id === nextPrayer.id;
            return (
              <button
                key={p.id}
                type="button"
                onClick={() => onNavigate('prayer')}
                className={`min-h-[44px] rounded-2xl p-3 text-center transition-colors ${
                  isNext
                    ? 'bg-white/18 text-[#E2BE62]'
                    : 'bg-white/6 text-[#FBF8F1]/90 hover:bg-white/12'
                }`}
              >
                <div className="text-xs opacity-80">{p.label}</div>
                <div className="tabular-nums mt-1 text-sm font-semibold">
                  {formatMinutesArabic(getMinutesForPrayer(schedule, p.id))}
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {/* Active Audio Bar */}
      {(audioState.isPlaying || audioState.errorMessage) && (
        <section className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#D8CEB8] bg-white p-4 dark:border-[#234136] dark:bg-[#10231C]">
          <div className="flex items-center gap-3">
            <Volume2 className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
            <div>
              {audioState.category && (
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  {AUDIO_CATEGORY_INFO[audioState.category].titleAr}
                </p>
              )}
              <p className="text-sm font-semibold">
                {audioState.errorMessage ?? audioState.title}
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onStopAudio}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-red-700"
          >
            <Square className="h-4 w-4" />
            <span>{audioState.category === 'adhan' ? 'إيقاف الأذان' : 'إيقاف الصوت'}</span>
          </button>
        </section>
      )}

      {/* Reminder Status & Quick Section Access */}
      <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <button
          type="button"
          onClick={() => onNavigate('adhkar')}
          className="flex min-h-[44px] items-center justify-between rounded-2xl border border-[#E2DAC7] bg-white p-4 text-right transition-colors hover:border-[#135E46] dark:border-[#234136] dark:bg-[#10231C] dark:hover:border-[#34B288]"
        >
          <div>
            <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">تذكير الأذكار التلقائي</p>
            <p className="mt-1 font-semibold">
              {settings.dhikrRemindersEnabled
                ? `مفعل · كل ${settings.dhikrIntervalMinutes} دقيقة`
                : 'متوقف مؤقتاً'}
            </p>
          </div>
          <Heart className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
        </button>

        <button
          type="button"
          onClick={() => onNavigate('quran')}
          className="flex min-h-[44px] items-center justify-between rounded-2xl border border-[#E2DAC7] bg-white p-4 text-right transition-colors hover:border-[#135E46] dark:border-[#234136] dark:bg-[#10231C] dark:hover:border-[#34B288]"
        >
          <div>
            <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">المصحف الشريف</p>
            <p className="mt-1 font-semibold">114 سورة كاملة دون إنترنت</p>
          </div>
          <BookOpen className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
        </button>

        <button
          type="button"
          onClick={() => onNavigate('dua')}
          className="flex min-h-[44px] items-center justify-between rounded-2xl border border-[#E2DAC7] bg-white p-4 text-right transition-colors hover:border-[#135E46] dark:border-[#234136] dark:bg-[#10231C] dark:hover:border-[#34B288]"
        >
          <div>
            <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">مكتبة الأدعية</p>
            <p className="mt-1 font-semibold">21 تصنيفاً موثقاً</p>
          </div>
          <Sparkles className="h-5 w-5 text-[#C9A23F]" />
        </button>

        <button
          type="button"
          onClick={onOpenHadith}
          className="flex min-h-[44px] items-center justify-between rounded-2xl border border-[#E2DAC7] bg-white p-4 text-right transition-colors hover:border-[#135E46] dark:border-[#234136] dark:bg-[#10231C] dark:hover:border-[#34B288]"
        >
          <div>
            <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">الأحاديث النبوية</p>
            <p className="mt-1 font-semibold">الكتب السبعة المعتمدة</p>
          </div>
          <Compass className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
        </button>
      </section>

      {/* Daily Spiritual Content Grid */}
      <section className="grid gap-6 lg:grid-cols-2">
        {dailyDhikr && (
          <article className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
            <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
              ذكر اليوم · {dailyDhikr.category}
            </p>
            <p
              className="font-quran mt-3 leading-relaxed"
              style={{ fontSize: `${1.45 * settings.arabicFontScale}rem` }}
            >
              {dailyDhikr.text}
            </p>
            <p className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">
              {dailyDhikr.source}
            </p>
            <div className="mt-5 flex flex-wrap gap-3">
              <button
                type="button"
                onClick={() => onNavigate('adhkar')}
                className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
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

        <article className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
          <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
            آية اليوم {dailyVerse ? `· ${dailyVerse.surahName} · الآية ${dailyVerse.n}` : ''}
          </p>
          {dailyVerse ? (
            <p
              className="font-quran mt-3 leading-loose"
              style={{ fontSize: `${1.4 * settings.arabicFontScale}rem` }}
            >
              {dailyVerse.t} ﴿{dailyVerse.n}﴾
            </p>
          ) : (
            <p className="mt-3 text-sm text-[#556960]">جارٍ تحميل المصحف الشريف...</p>
          )}
          <div className="mt-5">
            <button
              type="button"
              onClick={() => onNavigate('quran')}
              className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              تصفح القرآن الكريم
            </button>
          </div>
        </article>

        {dailyDua && (
          <article className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
            <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
              دعاء اليوم · {dailyDua.category}
            </p>
            <p
              className="font-quran mt-3 leading-relaxed"
              style={{ fontSize: `${1.3 * settings.arabicFontScale}rem` }}
            >
              {dailyDua.text}
            </p>
            <p className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">
              {dailyDua.source} · {dailyDua.reference}
            </p>
            <div className="mt-5">
              <button
                type="button"
                onClick={() => onNavigate('dua')}
                className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              >
                المزيد من الأدعية
              </button>
            </div>
          </article>
        )}

        {dailyHadith && (
          <article className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
            <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
              حديث اليوم · {dailyHadith.collectionName}
            </p>
            <p className="mt-3 line-clamp-4 leading-relaxed text-sm sm:text-base">
              {dailyHadith.text}
            </p>
            <p className="mt-3 text-xs text-[#556960] dark:text-[#A9BEB4]">
              الراوي: {dailyHadith.narrator} · المصنف: {dailyHadith.compiler}
            </p>
            <div className="mt-5 flex items-center gap-3">
              <button
                type="button"
                onClick={onOpenHadith}
                className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              >
                فتح مكتبة الحديث
              </button>
              <span className="inline-flex items-center gap-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                <Clock className="h-3.5 w-3.5" />
                <span>{dailyHadith.gradeSummary}</span>
              </span>
            </div>
          </article>
        )}
      </section>

      <section className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#C9A23F]/50 bg-white p-6 dark:border-[#C9A23F]/30 dark:bg-[#10231C]">
        <div className="flex items-start gap-3">
          <Heart className="mt-0.5 h-6 w-6 shrink-0 fill-[#C9A23F] text-[#C9A23F]" />
          <div>
            <h2 className="text-lg font-bold">دعم صاحب التطبيق</h2>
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
