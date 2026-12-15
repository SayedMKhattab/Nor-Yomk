import React from 'react';
import {
  CheckCircle2,
  Clock,
  Flame,
  Heart,
  Sparkles,
  Sun,
  Trophy,
} from 'lucide-react';
import { PostPrayerKey, SunnahChallengeState } from '../types/noor';
import { formatMinutesArabic } from '../utils/prayerTimes';
import {
  SUNNAH_CHALLENGE_REWARD_POINTS,
  SunnahChallengeWindow,
  countCompletedChallengePillars,
  formatDurationHoursMinutesAr,
  isSunnahChallengeCompleted,
} from '../utils/sunnahChallenge';

interface SunnahChallengeCardProps {
  windowInfo: SunnahChallengeWindow;
  challengeState: SunnahChallengeState;
  onAcceptChallenge: () => void;
  onTogglePrayer: (prayer: PostPrayerKey) => void;
  onToggleMorningEvening: () => void;
  onTogglePostPrayer: () => void;
  onToggleFasting: () => void;
  onOpenMorningEveningAdhkar: () => void;
  onOpenPostPrayerAdhkar: (prayer: PostPrayerKey) => void;
}

const CHALLENGE_PRAYERS: Array<{ id: PostPrayerKey; label: string }> = [
  { id: 'fajr', label: 'الفجر' },
  { id: 'dhuhr', label: 'الظهر' },
  { id: 'asr', label: 'العصر' },
  { id: 'maghrib', label: 'المغرب' },
  { id: 'isha', label: 'العشاء' },
];

export const SunnahChallengeCard: React.FC<SunnahChallengeCardProps> = ({
  windowInfo,
  challengeState,
  onAcceptChallenge,
  onTogglePrayer,
  onToggleMorningEvening,
  onTogglePostPrayer,
  onToggleFasting,
  onOpenMorningEveningAdhkar,
  onOpenPostPrayerAdhkar,
}) => {
  const { done, total } = countCompletedChallengePillars(challengeState);
  const allCompleted = isSunnahChallengeCompleted(challengeState);
  const progressPct = Math.round((done / total) * 100);

  const headline =
    windowInfo.phase === 'prep_eve'
      ? `غداً ${windowInfo.targetDayNameAr} بإذن الله تعالى — هل هتقدر تعمل التحدي يا بطل؟`
      : windowInfo.phase === 'active_day'
      ? `تحدي البطل اليوم (${windowInfo.targetDayNameAr}) — صيام وذكر وصلاة`
      : `التحدي القادم: صيام ${windowInfo.targetDayNameAr} بإذن الله`;

  return (
    <section className="relative overflow-hidden rounded-3xl border border-[#C9A23F]/55 bg-gradient-to-bl from-[#0B3D2E] via-[#135541] to-[#08261D] p-5 text-[#FBF8F1] shadow-md sm:p-6">
      <div className="space-y-4">
        {/* Top Tag & Points */}
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="inline-flex items-center gap-2 rounded-full border border-[#E2BE62]/40 bg-white/10 px-3 py-1 text-xs font-bold text-[#E2BE62]">
            <Flame className="h-3.5 w-3.5" />
            <span>
              {windowInfo.phase === 'prep_eve'
                ? `استعد لليلة ${windowInfo.targetDayNameAr}`
                : windowInfo.phase === 'active_day'
                ? `تحدي اليوم · ${windowInfo.targetDayNameAr}`
                : `تحدي الإثنين والخميس`}
            </span>
          </div>

          <span className="inline-flex items-center gap-1 rounded-xl bg-[#E2BE62]/15 px-3 py-1 text-xs font-bold text-[#E2BE62]">
            <Trophy className="h-3.5 w-3.5" />
            <span>+{SUNNAH_CHALLENGE_REWARD_POINTS} نقطة عند الإتمام</span>
          </span>
        </div>

        {/* Hero Title */}
        <h2 className="font-quran text-xl font-bold leading-snug text-[#FBF8F1] sm:text-2xl">
          {headline}
        </h2>

        {/* Exact Fasting Window & Motivational Hours Pitch */}
        <div className="rounded-2xl border border-[#C9A23F]/35 bg-black/20 p-4 backdrop-blur-sm">
          <div className="flex flex-wrap items-center justify-between gap-2 text-xs sm:text-sm">
            <div className="inline-flex items-center gap-2 font-semibold text-[#E2BE62]">
              <Clock className="h-4 w-4" />
              <span>
                وقت الصوم: من أذان الفجر ({formatMinutesArabic(windowInfo.fajrMinutes)}) حتى أذان
                المغرب ({formatMinutesArabic(windowInfo.maghribMinutes)})
              </span>
            </div>
            <span className="tabular-nums rounded-lg bg-[#E2BE62] px-2.5 py-1 text-xs font-bold text-[#07261D]">
              {windowInfo.fastingDurationAr} فقط
            </span>
          </div>

          <p className="mt-2.5 text-xs leading-relaxed text-[#FBF8F1]/90 sm:text-sm">
            شوية ساعات بسيطة تعدّي سريعاً بإذن الله، وأجرها عظيم لا يُقدر بثمن: «مَن صامَ يوماً في
            سبيلِ اللَّهِ باعَدَ اللَّهُ وجْهَهُ عنِ النَّارِ سَبعينَ خريفاً». قدها يا بطل!
          </p>

          {windowInfo.phase === 'active_day' && windowInfo.remainingToIftarMinutes !== null && (
            <div className="mt-3 space-y-1.5">
              <div className="flex items-center justify-between text-[11px] text-[#E2BE62]">
                <span>
                  {windowInfo.remainingToIftarMinutes === 0
                    ? 'حان أذان المغرب — تقبل الله صيامك!'
                    : `المتبقي على أذان المغرب: ${formatDurationHoursMinutesAr(
                        windowInfo.remainingToIftarMinutes
                      )}`}
                </span>
                <span className="tabular-nums font-bold">{windowInfo.fastingProgressPct}%</span>
              </div>
              <div className="h-1.5 w-full overflow-hidden rounded-full bg-white/15">
                <div
                  className="h-full rounded-full bg-[#E2BE62] transition-all duration-500"
                  style={{ width: `${windowInfo.fastingProgressPct}%` }}
                />
              </div>
            </div>
          )}
        </div>

        {/* Prep Eve or Not-Yet-Accepted Call to Action */}
        {!challengeState.accepted ? (
          <div className="space-y-3">
            <div className="grid gap-2 text-xs text-[#FBF8F1]/90 sm:grid-cols-2">
              <div className="flex items-center gap-2 rounded-xl bg-white/8 px-3 py-2">
                <CheckCircle2 className="h-4 w-4 shrink-0 text-[#E2BE62]" />
                <span>١. صلاة الفروض الخمسة في وقتها</span>
              </div>
              <div className="flex items-center gap-2 rounded-xl bg-white/8 px-3 py-2">
                <Sun className="h-4 w-4 shrink-0 text-[#E2BE62]" />
                <span>٢. تنفيذ أذكار الصباح والمساء</span>
              </div>
              <div className="flex items-center gap-2 rounded-xl bg-white/8 px-3 py-2">
                <Heart className="h-4 w-4 shrink-0 text-[#E2BE62]" />
                <span>٣. أذكار بعد كل صلاة مفروضة</span>
              </div>
              <div className="flex items-center gap-2 rounded-xl bg-white/8 px-3 py-2">
                <Sparkles className="h-4 w-4 shrink-0 text-[#E2BE62]" />
                <span>٤. صيام {windowInfo.fastingDurationAr} من الفجر للمغرب</span>
              </div>
            </div>

            <button
              type="button"
              onClick={onAcceptChallenge}
              className="flex min-h-[46px] w-full items-center justify-center gap-2 rounded-2xl bg-[#E2BE62] px-5 py-2.5 text-sm font-bold text-[#07261D] shadow-sm transition-transform active:scale-[0.98] hover:bg-[#edd07c]"
            >
              <Sparkles className="h-4 w-4" />
              <span>نعم، أقبل التحدي بإذن الله يا بطل!</span>
            </button>
          </div>
        ) : (
          /* Accepted State: Interactive Pillars Checklist */
          <div className="space-y-3">
            <div className="flex items-center justify-between text-xs">
              <span className="font-bold text-[#E2BE62]">
                {allCompleted
                  ? `ما شاء الله يا بطل! أتممت تحدي ${windowInfo.targetDayNameAr} كاملاً 🏆`
                  : `قبلت التحدي! أنجزت ${done} من ${total} خطوات:`}
              </span>
              <span className="tabular-nums font-bold text-[#FBF8F1]">{progressPct}%</span>
            </div>

            <div className="h-2 w-full overflow-hidden rounded-full bg-white/15">
              <div
                className="h-full rounded-full bg-[#E2BE62] transition-all duration-300"
                style={{ width: `${progressPct}%` }}
              />
            </div>

            {/* 1. Five Obligatory Prayers */}
            <div className="rounded-2xl bg-white/8 p-3">
              <p className="mb-2 text-xs font-bold text-[#E2BE62]">١. الفروض الخمسة</p>
              <div className="grid grid-cols-5 gap-1.5">
                {CHALLENGE_PRAYERS.map((p) => {
                  const checked = challengeState.prayersDone[p.id];
                  return (
                    <button
                      key={p.id}
                      type="button"
                      onClick={() => onTogglePrayer(p.id)}
                      className={`min-h-[38px] rounded-xl border px-1 py-1.5 text-[11px] font-bold transition-colors ${
                        checked
                          ? 'border-[#E2BE62] bg-[#E2BE62] text-[#07261D]'
                          : 'border-white/20 bg-white/5 text-[#FBF8F1] hover:bg-white/15'
                      }`}
                    >
                      {checked ? `✓ ${p.label}` : p.label}
                    </button>
                  );
                })}
              </div>
            </div>

            {/* 2. Morning & Evening Adhkar + 3. Post-Prayer Adhkar */}
            <div className="grid gap-2 sm:grid-cols-2">
              <div className="flex items-center justify-between gap-2 rounded-2xl bg-white/8 p-3">
                <button
                  type="button"
                  onClick={onToggleMorningEvening}
                  className="flex flex-1 items-center gap-2 text-right text-xs font-semibold"
                >
                  <CheckCircle2
                    className={`h-4 w-4 shrink-0 ${
                      challengeState.morningEveningAdhkarDone ? 'text-[#E2BE62]' : 'text-white/40'
                    }`}
                  />
                  <span>٢. أذكار الصباح والمساء</span>
                </button>
                <button
                  type="button"
                  onClick={onOpenMorningEveningAdhkar}
                  className="rounded-lg bg-white/15 px-2.5 py-1 text-[11px] font-semibold text-[#E2BE62] hover:bg-white/25"
                >
                  افتح
                </button>
              </div>

              <div className="flex items-center justify-between gap-2 rounded-2xl bg-white/8 p-3">
                <button
                  type="button"
                  onClick={onTogglePostPrayer}
                  className="flex flex-1 items-center gap-2 text-right text-xs font-semibold"
                >
                  <CheckCircle2
                    className={`h-4 w-4 shrink-0 ${
                      challengeState.postPrayerAdhkarDone ? 'text-[#E2BE62]' : 'text-white/40'
                    }`}
                  />
                  <span>٣. أذكار بعد الصلاة</span>
                </button>
                <button
                  type="button"
                  onClick={() => onOpenPostPrayerAdhkar('fajr')}
                  className="rounded-lg bg-white/15 px-2.5 py-1 text-[11px] font-semibold text-[#E2BE62] hover:bg-white/25"
                >
                  افتح
                </button>
              </div>
            </div>

            {/* 4. Fasting Toggle */}
            <button
              type="button"
              onClick={onToggleFasting}
              className={`flex min-h-[46px] w-full items-center justify-between rounded-2xl border px-4 py-2.5 text-xs font-bold transition-colors ${
                challengeState.fastingDone
                  ? 'border-[#E2BE62] bg-[#E2BE62] text-[#07261D]'
                  : 'border-white/25 bg-white/10 text-[#FBF8F1] hover:bg-white/15'
              }`}
            >
              <span className="inline-flex items-center gap-2">
                <CheckCircle2 className="h-4 w-4" />
                <span>٤. إتمام صيام اليوم ({windowInfo.fastingDurationAr}) حتى أذان المغرب</span>
              </span>
              <span>{challengeState.fastingDone ? 'تم بحمد الله ✓' : 'تأكيد الصيام'}</span>
            </button>
          </div>
        )}

        {windowInfo.phase === 'upcoming_preview' && (
          <p className="text-[11px] text-[#FBF8F1]/75">
            يظهر هذا التحدي تلقائياً في الصفحة الرئيسية ليلة {windowInfo.prepNightNameAr} بعد صلاة
            العشاء بساعة للاستعداد لصيام {windowInfo.targetDayNameAr}.
          </p>
        )}
      </div>
    </section>
  );
};
