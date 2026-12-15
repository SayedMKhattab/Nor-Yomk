import React, { useMemo } from 'react';
import {
  Award,
  CheckCircle2,
  Coins,
  Flame,
  Pause,
  Play,
  Plus,
  ShoppingBag,
} from 'lucide-react';
import { DAILY_MISSIONS, computeAchievementBadges } from '../utils/missions';
import {
  MissionsState,
  NoorAppSettings,
  PostPrayerKey,
  SunnahChallengeState,
} from '../types/noor';
import { SunnahChallengeWindow } from '../utils/sunnahChallenge';
import { SunnahChallengeCard } from './SunnahChallengeCard';

interface MissionsViewProps {
  missionsState: MissionsState;
  settings: NoorAppSettings;
  sunnahWindow: SunnahChallengeWindow;
  sunnahChallenge: SunnahChallengeState;
  onAcceptSunnahChallenge: () => void;
  onToggleSunnahPrayer: (prayer: PostPrayerKey) => void;
  onToggleSunnahMorningEvening: () => void;
  onToggleSunnahPostPrayer: () => void;
  onToggleSunnahFasting: () => void;
  onOpenMorningEveningAdhkar: () => void;
  onOpenPostPrayerAdhkar: (prayer: PostPrayerKey) => void;
  onIncrementMission: (missionId: string) => void;
  onCompleteQuranMission: () => void;
  onTogglePauseMission: (missionId: string) => void;
  onOpenQuran: () => void;
  onOpenStore: () => void;
}

export const MissionsView: React.FC<MissionsViewProps> = ({
  missionsState,
  settings,
  sunnahWindow,
  sunnahChallenge,
  onAcceptSunnahChallenge,
  onToggleSunnahPrayer,
  onToggleSunnahMorningEvening,
  onToggleSunnahPostPrayer,
  onToggleSunnahFasting,
  onOpenMorningEveningAdhkar,
  onOpenPostPrayerAdhkar,
  onIncrementMission,
  onCompleteQuranMission,
  onTogglePauseMission,
  onOpenQuran,
  onOpenStore,
}) => {
  const badges = useMemo(() => computeAchievementBadges(missionsState), [missionsState]);
  const completedTodayCount = missionsState.awardedMissionIdsToday.length;

  return (
    <div className="space-y-6">
      {/* Header & Points Summary */}
      <section className="rounded-3xl border border-[#C9A23F]/35 bg-gradient-to-bl from-[#0B3D2E] via-[#12533F] to-[#082B20] p-6 text-[#FBF8F1] shadow-sm sm:p-7">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-xs font-medium text-[#E2BE62]">
              التجدد اليومي التلقائي · {missionsState.lastResetDate}
            </p>
            <h1 className="mt-1 text-2xl font-bold sm:text-3xl">مهماتي اليومية</h1>
            <p className="mt-1 text-sm text-[#FBF8F1]/80">
              أتمم وردك اليومي واجمع النقاط لشراء أسكنات السبحة وأغلفة الصفحات من المتجر.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="rounded-2xl border border-[#C9A23F]/40 bg-white/10 px-4 py-2.5 text-center backdrop-blur-sm">
              <div className="flex items-center justify-center gap-1.5 text-xs text-[#E2BE62]">
                <Flame className="h-4 w-4" />
                <span>المواظبة</span>
              </div>
              <p className="tabular-nums mt-0.5 text-xl font-bold">
                {missionsState.currentStreak || 1} يوم
              </p>
              <p className="tabular-nums text-[10px] text-[#FBF8F1]/75">
                الأطول: {missionsState.bestStreak || 1}
              </p>
            </div>
            <div className="rounded-2xl border border-[#C9A23F]/40 bg-white/10 px-4 py-2.5 text-center backdrop-blur-sm">
              <div className="flex items-center justify-center gap-1.5 text-xs text-[#E2BE62]">
                <Coins className="h-4 w-4" />
                <span>رصيد النقاط</span>
              </div>
              <p className="tabular-nums mt-0.5 text-2xl font-bold">
                {missionsState.pointsBalance.toLocaleString('en-US')}
              </p>
            </div>
            <div className="rounded-2xl border border-white/15 bg-white/8 px-4 py-2.5 text-center">
              <p className="text-xs text-[#FBF8F1]/75">مهام اليوم</p>
              <p className="tabular-nums mt-0.5 text-2xl font-bold text-[#E2BE62]">
                {completedTodayCount} / {DAILY_MISSIONS.length}
              </p>
            </div>
          </div>
        </div>

        <div className="mt-4 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-white/15 bg-black/20 px-4 py-3">
          <p className="text-xs text-[#FBF8F1]/85">
            هل جمعت نقاطاً جديدة؟ استكشف الأسكنات والأغلفة في المتجر المستقل.
          </p>
          <button
            type="button"
            onClick={onOpenStore}
            className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#E2BE62] px-4 text-xs font-bold text-[#07261D] transition-colors hover:bg-[#edd07c]"
          >
            <ShoppingBag className="h-4 w-4" />
            <span>فتح المتجر</span>
          </button>
        </div>
      </section>

      <SunnahChallengeCard
        windowInfo={sunnahWindow}
        challengeState={sunnahChallenge}
        onAcceptChallenge={onAcceptSunnahChallenge}
        onTogglePrayer={onToggleSunnahPrayer}
        onToggleMorningEvening={onToggleSunnahMorningEvening}
        onTogglePostPrayer={onToggleSunnahPostPrayer}
        onToggleFasting={onToggleSunnahFasting}
        onOpenMorningEveningAdhkar={onOpenMorningEveningAdhkar}
        onOpenPostPrayerAdhkar={onOpenPostPrayerAdhkar}
      />

      {/* Daily Missions List */}
      <section className="grid gap-4 md:grid-cols-2">
        {DAILY_MISSIONS.map((mission) => {
          const progress = missionsState.progressByMissionId[mission.id] ?? 0;
          const isCompleted =
            missionsState.awardedMissionIdsToday.includes(mission.id) ||
            progress >= mission.targetCount;
          const isPaused = missionsState.pausedMissionIds.includes(mission.id) && !isCompleted;
          const remaining = Math.max(0, mission.targetCount - progress);
          const pct = Math.min(100, Math.round((progress / mission.targetCount) * 100));

          return (
            <article
              key={mission.id}
              className={`noor-card flex flex-col justify-between p-5 transition-colors ${
                isCompleted ? 'border-[#135E46]/45 dark:border-[#34B288]/45' : ''
              }`}
            >
              <div>
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h2 className="text-base font-bold">{mission.titleAr}</h2>
                    <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                      {mission.descriptionAr}
                    </p>
                  </div>
                  <span
                    className={`shrink-0 text-xs font-bold ${
                      isCompleted
                        ? 'text-[#135E46] dark:text-[#34B288]'
                        : 'text-[#9E781C] dark:text-[#E2BE62]'
                    }`}
                  >
                    +{mission.rewardPoints} نقطة
                  </span>
                </div>

                <p
                  className="font-quran mt-3 rounded-xl bg-[#FBF8F1] px-4 py-3 leading-relaxed dark:bg-[#0A1914]"
                  style={{ fontSize: `${1.25 * settings.arabicFontScale}rem` }}
                >
                  {mission.dhikrPhraseAr}
                </p>
              </div>

              <div className="mt-4 space-y-3">
                <div className="flex items-center justify-between text-xs">
                  <span className="tabular-nums font-semibold">
                    التقدم: {progress} / {mission.targetCount}
                  </span>
                  <span className="tabular-nums text-[#556960] dark:text-[#A9BEB4]">
                    {isCompleted
                      ? 'مكتملة بحمد الله'
                      : isPaused
                      ? 'متوقفة مؤقتاً'
                      : `المتبقي: ${remaining}`}
                  </span>
                </div>

                <div className="h-2 w-full overflow-hidden rounded-full bg-[#EFE9DA] dark:bg-[#19332A]">
                  <div
                    className={`h-full transition-all duration-200 ${
                      isCompleted
                        ? 'bg-[#C9A23F]'
                        : 'bg-[#0B3D2E] dark:bg-[#34B288]'
                    }`}
                    style={{ width: `${pct}%` }}
                  />
                </div>

                <div className="flex flex-wrap items-center gap-2 pt-1">
                  {isCompleted ? (
                    <div className="inline-flex min-h-[44px] flex-1 items-center justify-center gap-2 rounded-xl bg-[#E6F1EC] px-4 text-sm font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                      <CheckCircle2 className="h-4 w-4" />
                      <span>أُتمت المهمة ونِلت الأجر بإذن الله</span>
                    </div>
                  ) : mission.kind === 'quran' ? (
                    <>
                      <button
                        type="button"
                        onClick={onCompleteQuranMission}
                        className="inline-flex min-h-[44px] flex-1 items-center justify-center gap-2 rounded-xl bg-[#0B3D2E] px-4 text-sm font-semibold text-white hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <CheckCircle2 className="h-4 w-4" />
                        <span>أتممت ورد القراءة اليوم</span>
                      </button>
                      <button
                        type="button"
                        onClick={onOpenQuran}
                        className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-semibold hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                      >
                        فتح المصحف
                      </button>
                    </>
                  ) : (
                    <>
                      <button
                        type="button"
                        disabled={isPaused}
                        onClick={() => onIncrementMission(mission.id)}
                        className="inline-flex min-h-[44px] flex-1 items-center justify-center gap-2 rounded-xl bg-[#0B3D2E] px-4 text-sm font-semibold text-white transition-transform active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-45 hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Plus className="h-4 w-4" />
                        <span>تسبيح (+1)</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => onTogglePauseMission(mission.id)}
                        className="inline-flex min-h-[44px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                      >
                        {isPaused ? (
                          <>
                            <Play className="h-3.5 w-3.5" />
                            <span>استئناف</span>
                          </>
                        ) : (
                          <>
                            <Pause className="h-3.5 w-3.5" />
                            <span>إيقاف مؤقت</span>
                          </>
                        )}
                      </button>
                    </>
                  )}
                </div>
              </div>
            </article>
          );
        })}
      </section>

      {/* Achievement Badges & Stats */}
      <section className="noor-card p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <Award className="h-5 w-5 text-[#C9A23F]" />
            <h2 className="text-lg font-bold">إنجازات الذكر والمواظبة</h2>
          </div>
          <p className="tabular-nums text-xs text-[#556960] dark:text-[#A9BEB4]">
            إجمالي النقاط المكتسبة: {missionsState.totalPointsEarned} · المهام المنجزة:{' '}
            {missionsState.totalMissionsCompleted}
          </p>
        </div>

        <div className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {badges.map((badge) => (
            <div
              key={badge.id}
              className={`rounded-xl border p-4 ${
                badge.unlocked
                  ? 'border-[#C9A23F]/60 bg-[#FBF8F1] dark:border-[#C9A23F]/40 dark:bg-[#162C24]'
                  : 'border-[#EFE9DA] opacity-65 dark:border-[#1D382E]'
              }`}
            >
              <p className="text-sm font-bold">{badge.titleAr}</p>
              <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                {badge.descriptionAr}
              </p>
              <p className="mt-2 text-xs font-semibold text-[#135E46] dark:text-[#34B288]">
                {badge.unlocked ? 'تم تحقيق الإنجاز' : 'متواصلون نحو الهدف'}
              </p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};
