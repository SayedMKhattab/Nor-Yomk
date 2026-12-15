import React, { useEffect, useMemo, useState } from 'react';
import {
  Award,
  BookOpen,
  CheckCircle2,
  Coins,
  Flame,
  Headphones,
  Lock,
  Palette,
  Pause,
  Play,
  Plus,
  ShoppingBag,
  Sparkles,
  Square,
  Volume2,
} from 'lucide-react';
import { PAGE_COVER_SKINS, TASBIH_SKINS } from '../data/skinsCatalog';
import { AUDIO_STORE_ITEMS, DAILY_MISSIONS, computeAchievementBadges } from '../utils/missions';
import { CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
import {
  AudioCategory,
  AudioStoreItem,
  MissionsState,
  NoorAppSettings,
  PageCoverSkinDefinition,
  PostPrayerKey,
  SunnahChallengeState,
  TasbihSkinDefinition,
} from '../types/noor';
import { SunnahChallengeWindow } from '../utils/sunnahChallenge';
import { PageSkinPreview } from './PageCoverFrame';
import { SunnahChallengeCard } from './SunnahChallengeCard';
import { TasbihSkinPreview } from './TasbihRosaryWidget';

export type MissionsStoreSection = 'missions' | 'tasbih_skins' | 'page_skins' | 'store';

interface MissionsViewProps {
  missionsState: MissionsState;
  settings: NoorAppSettings;
  audioState: CategoryAudioState;
  sunnahWindow: SunnahChallengeWindow;
  sunnahChallenge: SunnahChallengeState;
  requestedSection?: { section: MissionsStoreSection; key: number } | null;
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
  onUnlockStoreItem: (item: AudioStoreItem) => void;
  onUnlockTasbihSkin: (skin: TasbihSkinDefinition) => void;
  onEquipTasbihSkin: (skinId: string) => void;
  onUnlockPageSkin: (skin: PageCoverSkinDefinition) => void;
  onEquipPageSkin: (skinId: string) => void;
  onPlayAudio: (category: AudioCategory, fileName: string, title: string) => void;
  onStopAudio: () => void;
}

export const MissionsView: React.FC<MissionsViewProps> = ({
  missionsState,
  settings,
  audioState,
  sunnahWindow,
  sunnahChallenge,
  requestedSection,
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
  onUnlockStoreItem,
  onUnlockTasbihSkin,
  onEquipTasbihSkin,
  onUnlockPageSkin,
  onEquipPageSkin,
  onPlayAudio,
  onStopAudio,
}) => {
  const [section, setSection] = useState<MissionsStoreSection>('missions');

  useEffect(() => {
    if (requestedSection?.section) {
      setSection(requestedSection.section);
    }
  }, [requestedSection]);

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
            <h1 className="mt-1 text-2xl font-bold sm:text-3xl">مهماتي اليومية ومتجر الأسكنات والأصوات</h1>
            <p className="mt-1 text-sm text-[#FBF8F1]/80">
              أتمم وردك اليومي واجمع النقاط لفتح أسكنات السبحة وأغلفة الصفحات والتسجيلات الصوتية.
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

        {/* Clean 4-Tab Section Switcher */}
        <div className="mt-5 grid grid-cols-2 gap-2 rounded-2xl bg-black/20 p-1.5 sm:grid-cols-4">
          <button
            type="button"
            onClick={() => setSection('missions')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'missions'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <Sparkles className="h-4 w-4 shrink-0" />
            <span className="truncate">مهماتي اليومية</span>
          </button>
          <button
            type="button"
            onClick={() => setSection('tasbih_skins')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'tasbih_skins'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <Palette className="h-4 w-4 shrink-0" />
            <span className="truncate">أسكنات السبحة ({TASBIH_SKINS.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setSection('page_skins')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'page_skins'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <BookOpen className="h-4 w-4 shrink-0" />
            <span className="truncate">أغلفة الصفحات ({PAGE_COVER_SKINS.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setSection('store')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'store'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <ShoppingBag className="h-4 w-4 shrink-0" />
            <span className="truncate">متجر الأصوات</span>
          </button>
        </div>
      </section>

      {section === 'missions' ? (
        <div className="space-y-6">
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
      ) : section === 'tasbih_skins' ? (
        /* Tasbih Rosary Skins Store */
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <Palette className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">أسكنات السبحة التفاعلية</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  اختر خامة وشكل حبات السبحة المفضلة لديك (١٢ تصميماً متنوعاً من الأحجار الكريمة والأخشاب).
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              المملوكة: {missionsState.unlockedTasbihSkinIds.length} / {TASBIH_SKINS.length}
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {TASBIH_SKINS.map((skin) => {
              const isOwned = missionsState.unlockedTasbihSkinIds.includes(skin.id);
              const isEquipped = missionsState.equippedTasbihSkinId === skin.id;
              const canAfford = missionsState.pointsBalance >= skin.costPoints;

              return (
                <article
                  key={skin.id}
                  className={`noor-card flex flex-col justify-between p-5 ${
                    isEquipped ? 'border-[#C9A23F] ring-1 ring-[#C9A23F]/40' : ''
                  }`}
                >
                  <div className="flex items-start gap-3">
                    <TasbihSkinPreview skin={skin} size={78} />
                    <div className="min-w-0 flex-1">
                      <p className="text-[11px] font-semibold text-[#135E46] dark:text-[#34B288]">
                        {skin.materialAr}
                      </p>
                      <h3 className="mt-0.5 text-base font-bold">{skin.nameAr}</h3>
                      <p className="mt-1 text-xs leading-relaxed text-[#556960] dark:text-[#A9BEB4]">
                        {skin.descriptionAr}
                      </p>
                    </div>
                  </div>

                  <div className="mt-4 flex items-center justify-between gap-2 border-t border-[#EFE9DA] pt-3.5 dark:border-[#1D382E]">
                    <span className="tabular-nums text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                      {isEquipped
                        ? 'مُفعّل حالياً'
                        : isOwned
                        ? 'مملوك'
                        : `${skin.costPoints.toLocaleString('en-US')} نقطة`}
                    </span>

                    {isEquipped ? (
                      <span className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>قيد الاستخدام</span>
                      </span>
                    ) : isOwned ? (
                      <button
                        type="button"
                        onClick={() => onEquipTasbihSkin(skin.id)}
                        className="min-h-[40px] rounded-xl border border-[#0B3D2E] px-4 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#E6F1EC] dark:border-[#34B288] dark:text-[#34B288] dark:hover:bg-[#134836]"
                      >
                        تفعيل السبحة
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={!canAfford}
                        onClick={() => onUnlockTasbihSkin(skin)}
                        className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-4 text-xs font-bold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>شراء ({skin.costPoints.toLocaleString('en-US')})</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      ) : section === 'page_skins' ? (
        /* Page Cover & Frame Skins Store */
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <BookOpen className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">أغلفة وزخارف الصفحات والمصحف</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  زيّن صفحات التطبيق والمصحف الشريف بـ ١٢ غلافاً زخرفياً أصيلاً متوافقاً مع الوضعين النهاري والليلي.
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              المملوكة: {missionsState.unlockedPageSkinIds.length} / {PAGE_COVER_SKINS.length}
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {PAGE_COVER_SKINS.map((skin) => {
              const isOwned = missionsState.unlockedPageSkinIds.includes(skin.id);
              const isEquipped = missionsState.equippedPageSkinId === skin.id;
              const canAfford = missionsState.pointsBalance >= skin.costPoints;

              return (
                <article
                  key={skin.id}
                  className={`noor-card flex flex-col justify-between p-5 ${
                    isEquipped ? 'border-[#C9A23F] ring-1 ring-[#C9A23F]/40' : ''
                  }`}
                >
                  <div className="space-y-3">
                    <PageSkinPreview skin={skin} isDarkTheme={settings.isDarkTheme} />
                    <div>
                      <p className="text-[11px] font-semibold text-[#135E46] dark:text-[#34B288]">
                        {skin.editionAr}
                      </p>
                      <h3 className="mt-0.5 text-base font-bold">{skin.nameAr}</h3>
                      <p className="mt-1 text-xs leading-relaxed text-[#556960] dark:text-[#A9BEB4]">
                        {skin.descriptionAr}
                      </p>
                    </div>
                  </div>

                  <div className="mt-4 flex items-center justify-between gap-2 border-t border-[#EFE9DA] pt-3.5 dark:border-[#1D382E]">
                    <span className="tabular-nums text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                      {isEquipped
                        ? 'مُفعّل حالياً'
                        : isOwned
                        ? 'مملوك'
                        : `${skin.costPoints.toLocaleString('en-US')} نقطة`}
                    </span>

                    {isEquipped ? (
                      <span className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>غلافك الحالي</span>
                      </span>
                    ) : isOwned ? (
                      <button
                        type="button"
                        onClick={() => onEquipPageSkin(skin.id)}
                        className="min-h-[40px] rounded-xl border border-[#0B3D2E] px-4 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#E6F1EC] dark:border-[#34B288] dark:text-[#34B288] dark:hover:bg-[#134836]"
                      >
                        تفعيل الغلاف
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={!canAfford}
                        onClick={() => onUnlockPageSkin(skin)}
                        className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-4 text-xs font-bold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>شراء ({skin.costPoints.toLocaleString('en-US')})</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      ) : (
        /* Audio Store ("متجر الأصوات") */
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <Headphones className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">متجر الأصوات الإسلامية</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  استبدل نقاطك المكتسبة من المهام اليومية بفتح تسجيلات صوتية مختارة للاستماع المباشر.
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              الرصيد المتاح: {missionsState.pointsBalance.toLocaleString('en-US')} نقطة
            </p>
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            {AUDIO_STORE_ITEMS.map((item) => {
              const isUnlocked = missionsState.unlockedAudioIds.includes(item.id);
              const fileAvailable =
                item.isBundled && isolatedAudioEngine.hasFile(item.audioCategory, item.audioFileName);
              const isPlayingThis =
                audioState.isPlaying &&
                audioState.category === item.audioCategory &&
                audioState.fileName === item.audioFileName;

              return (
                <article key={item.id} className="noor-card flex flex-col justify-between p-5">
                  <div>
                    <div className="flex items-start justify-between gap-3">
                      <div>
                        <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                          {item.categoryLabelAr}
                        </p>
                        <h3 className="mt-1 text-base font-bold">{item.titleAr}</h3>
                      </div>
                      <span className="tabular-nums shrink-0 text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                        {isUnlocked
                          ? 'مفتوح'
                          : item.isBundled
                          ? `${item.costPoints} نقطة`
                          : 'قريباً'}
                      </span>
                    </div>
                    <p className="mt-2 text-sm text-[#556960] dark:text-[#A9BEB4]">
                      {item.descriptionAr}
                    </p>
                  </div>

                  <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-[#EFE9DA] pt-4 dark:border-[#1D382E]">
                    {fileAvailable &&
                      (isPlayingThis ? (
                        <button
                          type="button"
                          onClick={onStopAudio}
                          className="inline-flex min-h-[42px] items-center gap-2 rounded-xl bg-red-600 px-3.5 text-xs font-semibold text-white hover:bg-red-700"
                        >
                          <Square className="h-3.5 w-3.5" />
                          <span>إيقاف</span>
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() =>
                            onPlayAudio(item.audioCategory, item.audioFileName, item.titleAr)
                          }
                          className="inline-flex min-h-[42px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-semibold hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                        >
                          <Volume2 className="h-3.5 w-3.5" />
                          <span>{isUnlocked ? 'تشغيل' : 'معاينة'}</span>
                        </button>
                      ))}

                    {!item.isBundled ? (
                      <span className="inline-flex min-h-[42px] flex-1 items-center justify-center gap-2 rounded-xl border border-[#E2DAC7] bg-[#FBF8F1] px-4 text-xs font-medium text-[#556960] dark:border-[#234136] dark:bg-[#0A1914] dark:text-[#A9BEB4]">
                        قريباً — غير متوفر حالياً
                      </span>
                    ) : isUnlocked ? (
                      <span className="inline-flex min-h-[42px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>مضاف لمكتبتك</span>
                      </span>
                    ) : (
                      <button
                        type="button"
                        onClick={() => onUnlockStoreItem(item)}
                        disabled={missionsState.pointsBalance < item.costPoints}
                        className="inline-flex min-h-[42px] flex-1 items-center justify-center gap-2 rounded-xl bg-[#0B3D2E] px-4 text-xs font-semibold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>فتح التسجيل ({item.costPoints} نقطة)</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      )}
    </div>
  );
};
