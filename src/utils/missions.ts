import {
  DEFAULT_PAGE_SKIN_ID,
  DEFAULT_TASBIH_SKIN_ID,
  DEFAULT_TAP_SOUND_ID,
  SECRET_POINTS_AMOUNT,
  TASBIH_PHRASES,
} from '../data/skinsCatalog';
import {
  AchievementBadge,
  AudioStoreItem,
  DailyMissionDefinition,
  MissionsState,
  PageCoverSkinDefinition,
  TasbihSkinDefinition,
  TasbihState,
  TasbihTapSoundDefinition,
} from '../types/noor';
import { getLocalDateIso } from './prayerTimes';

export const DAILY_MISSIONS: DailyMissionDefinition[] = [
  {
    id: 'mission_subhanallah_100',
    titleAr: 'تسبيح الله ١٠٠ مرة',
    descriptionAr: 'سبّح الله مائة مرة لينشرح صدرك وتُكتب لك مائة حسنة.',
    dhikrPhraseAr: 'سُبْحَانَ اللَّهِ',
    targetCount: 100,
    rewardPoints: 25,
    linkedDhikrId: 'dhikr_subhanallah',
    kind: 'dhikr',
  },
  {
    id: 'mission_alhamdulillah_100',
    titleAr: 'حمد الله ١٠٠ مرة',
    descriptionAr: 'الحمد لله تملأ الميزان، جدّد شكر النعم اليوم.',
    dhikrPhraseAr: 'الْحَمْدُ لِلَّهِ',
    targetCount: 100,
    rewardPoints: 25,
    linkedDhikrId: 'dhikr_alhamdulillah',
    kind: 'dhikr',
  },
  {
    id: 'mission_allahuakbar_100',
    titleAr: 'تكبير الله ١٠٠ مرة',
    descriptionAr: 'عظّم الله في قلبك ولسانك بمائة تكبيرة.',
    dhikrPhraseAr: 'اللَّهُ أَكْبَرُ',
    targetCount: 100,
    rewardPoints: 25,
    linkedDhikrId: 'dhikr_allahuakbar',
    kind: 'dhikr',
  },
  {
    id: 'mission_istighfar_100',
    titleAr: 'الاستغفار ١٠٠ مرة',
    descriptionAr: 'مفتاح الفرج والرزق والطمأنينة في يومك.',
    dhikrPhraseAr: 'أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ',
    targetCount: 100,
    rewardPoints: 30,
    linkedDhikrId: 'dhikr_istighfar',
    kind: 'dhikr',
  },
  {
    id: 'mission_salawat_50',
    titleAr: 'الصلاة على النبي ﷺ ٥٠ مرة',
    descriptionAr: 'من صلى على النبي ﷺ صلاة صلى الله عليه بها عشراً.',
    dhikrPhraseAr: 'اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ',
    targetCount: 50,
    rewardPoints: 20,
    linkedDhikrId: 'dhikr_salat_nabi_full',
    kind: 'dhikr',
  },
  {
    id: 'mission_tasbih_combined_33',
    titleAr: 'الكلمتان الخفيفتان ٣٣ مرة',
    descriptionAr: 'كلمتان خفيفتان على اللسان ثقيلتان في الميزان حبيبتان إلى الرحمن.',
    dhikrPhraseAr: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ',
    targetCount: 33,
    rewardPoints: 15,
    linkedDhikrId: 'dhikr_tasbih_combined',
    kind: 'dhikr',
  },
  {
    id: 'mission_quran_daily',
    titleAr: 'ورد القراءة اليومي من القرآن',
    descriptionAr: 'اقرأ آية اليوم أو صفحة من المصحف الشريف بتدبر وخشوع.',
    dhikrPhraseAr: 'تلاوة وتدبر ورد القرآن الكريم اليومي',
    targetCount: 1,
    rewardPoints: 20,
    kind: 'quran',
  },
];

export const AUDIO_STORE_ITEMS: AudioStoreItem[] = [
  {
    id: 'store_istighfar_sayyid',
    titleAr: 'سيد الاستغفار — تلاوة خاشعة',
    descriptionAr: 'تسجيل صوتي مخصص لسيد الاستغفار للاستماع والتكرار اليومي.',
    categoryLabelAr: 'الاستغفار',
    costPoints: 25,
    audioCategory: 'dua',
    audioFileName: 'dua_istighfar_01.mp3',
    isBundled: true,
  },
  {
    id: 'store_tamaninah_dua',
    titleAr: 'دعاء طمأنينة القلب وسعة الرزق',
    descriptionAr: 'تلاوة هادئة لسكينة النفس وانشراح الصدر.',
    categoryLabelAr: 'الأدعية المأثورة',
    costPoints: 30,
    audioCategory: 'dua',
    audioFileName: 'dua_tamaninah_01.mp3',
    isBundled: true,
  },
  {
    id: 'store_yunus_kurb',
    titleAr: 'دعاء ذي النون عند الكرب',
    descriptionAr: 'لا إله إلا أنت سبحانك إني كنت من الظالمين بصوت ندي.',
    categoryLabelAr: 'تفريج الكرب',
    costPoints: 20,
    audioCategory: 'dua',
    audioFileName: 'dua_yunus_01.mp3',
    isBundled: true,
  },
  {
    id: 'store_salawat_full',
    titleAr: 'الصلاة على النبي ﷺ الكاملة',
    descriptionAr: 'تسجيل مخصص للصلاة والسلام على نبينا محمد ﷺ.',
    categoryLabelAr: 'الأذكار',
    costPoints: 20,
    audioCategory: 'adhkar',
    audioFileName: 'dhikr_salat_nabi_full.mp3',
    isBundled: true,
  },
  {
    id: 'store_morning_evening_full',
    titleAr: 'باقة أذكار الصباح والمساء الكاملة',
    descriptionAr: 'تسجيل كامل ومطول لأذكار الصباح والمساء (سيُضاف ملف الصوت قريباً).',
    categoryLabelAr: 'قريباً',
    costPoints: 60,
    audioCategory: 'adhkar',
    audioFileName: 'dhikr_morning_evening_pack.mp3',
    isBundled: false,
  },
  {
    id: 'store_ruqyah_tranquility',
    titleAr: 'تلاوة آيات السكينة والطمأنينة',
    descriptionAr: 'تلاوة مختارة لآيات السكينة من المصحف الشريف (سيُضاف ملف الصوت قريباً).',
    categoryLabelAr: 'قريباً',
    costPoints: 75,
    audioCategory: 'quran',
    audioFileName: 'quran_tranquility_pack.mp3',
    isBundled: false,
  },
];

export const ENCOURAGING_MESSAGES_AR = [
  'بارك الله لك في وقتك وذكرك، أتممت المهمة اليومية بنجاح.',
  'تقبل الله طاعتك، خطوة مباركة نحو قلب عامر بذكر الله.',
  'جعل الله هذا الذكر في ميزان حسناتك وزادك سكينة وطمأنينة.',
  'ألا بذكر الله تطمئن القلوب — أحسنت وبارك الله في ثباتك.',
];

export function createInitialMissionsState(todayIso: string = getLocalDateIso()): MissionsState {
  return {
    lastResetDate: todayIso,
    progressByMissionId: {},
    awardedMissionIdsToday: [],
    pausedMissionIds: [],
    pointsBalance: 0,
    totalPointsEarned: 0,
    totalMissionsCompleted: 0,
    unlockedAudioIds: [],
    unlockedTasbihSkinIds: [DEFAULT_TASBIH_SKIN_ID],
    equippedTasbihSkinId: DEFAULT_TASBIH_SKIN_ID,
    unlockedPageSkinIds: [DEFAULT_PAGE_SKIN_ID],
    equippedPageSkinId: DEFAULT_PAGE_SKIN_ID,
    unlockedTapSoundIds: [DEFAULT_TAP_SOUND_ID, 'tap_silent'],
    equippedTapSoundId: DEFAULT_TAP_SOUND_ID,
    completedHistory: [],
    currentStreak: 1,
    bestStreak: 1,
    lastStreakDate: todayIso,
    sunnahChallengesCompleted: 0,
  };
}

export function createInitialTasbihState(): TasbihState {
  return {
    mode: 33,
    currentCount: 0,
    rounds33: 0,
    rounds99: 0,
    totalTaps: 0,
    activePhraseId: TASBIH_PHRASES[0].id,
  };
}

export function advanceTasbihTap(state: TasbihState): {
  nextState: TasbihState;
  completedRoundMode: 33 | 99 | null;
} {
  const target = state.mode === 99 ? 99 : 33;
  const nextRaw = state.currentCount + 1;
  if (nextRaw >= target) {
    return {
      nextState: {
        ...state,
        currentCount: 0,
        rounds33: target === 33 ? state.rounds33 + 1 : state.rounds33,
        rounds99: target === 99 ? state.rounds99 + 1 : state.rounds99,
        totalTaps: state.totalTaps + 1,
      },
      completedRoundMode: target,
    };
  }
  return {
    nextState: {
      ...state,
      currentCount: nextRaw,
      totalTaps: state.totalTaps + 1,
    },
    completedRoundMode: null,
  };
}

function addDaysIso(isoDate: string, deltaDays: number): string {
  const [y, m, d] = isoDate.split('-').map(Number);
  if (!y || !m || !d) return isoDate;
  const dt = new Date(y, m - 1, d + deltaDays, 12, 0, 0, 0);
  return getLocalDateIso(dt);
}

export function normalizeMissionsForDate(
  state: MissionsState,
  todayIso: string = getLocalDateIso()
): MissionsState {
  let nextStreak = Math.max(1, state.currentStreak || 1);
  let nextBest = Math.max(nextStreak, state.bestStreak || 1);
  let nextLastStreakDate = state.lastStreakDate || todayIso;

  if (nextLastStreakDate !== todayIso) {
    const yesterdayIso = addDaysIso(todayIso, -1);
    nextStreak = nextLastStreakDate === yesterdayIso ? nextStreak + 1 : 1;
    nextBest = Math.max(nextBest, nextStreak);
    nextLastStreakDate = todayIso;
  }

  const safeUnlockedTapSounds = Array.from(
    new Set([
      DEFAULT_TAP_SOUND_ID,
      'tap_silent',
      ...(state.unlockedTapSoundIds ?? []),
    ])
  );
  const safeEquippedTapSound = state.equippedTapSoundId || DEFAULT_TAP_SOUND_ID;

  if (state.lastResetDate === todayIso && state.lastStreakDate === todayIso) {
    return {
      ...state,
      unlockedTapSoundIds: safeUnlockedTapSounds,
      equippedTapSoundId: safeEquippedTapSound,
    };
  }

  if (state.lastResetDate === todayIso) {
    return {
      ...state,
      unlockedTapSoundIds: safeUnlockedTapSounds,
      equippedTapSoundId: safeEquippedTapSound,
      currentStreak: nextStreak,
      bestStreak: nextBest,
      lastStreakDate: nextLastStreakDate,
    };
  }

  return {
    ...state,
    unlockedTapSoundIds: safeUnlockedTapSounds,
    equippedTapSoundId: safeEquippedTapSound,
    lastResetDate: todayIso,
    progressByMissionId: {},
    awardedMissionIdsToday: [],
    pausedMissionIds: [],
    currentStreak: nextStreak,
    bestStreak: nextBest,
    lastStreakDate: nextLastStreakDate,
  };
}

export function advanceMissionProgress(
  state: MissionsState,
  missionId: string,
  delta: number = 1,
  todayIso: string = getLocalDateIso()
): { nextState: MissionsState; newlyCompletedMission: DailyMissionDefinition | null } {
  const normalized = normalizeMissionsForDate(state, todayIso);
  const mission = DAILY_MISSIONS.find((m) => m.id === missionId);
  if (!mission || delta <= 0) {
    return { nextState: normalized, newlyCompletedMission: null };
  }

  // Do not increment if paused
  if (normalized.pausedMissionIds.includes(missionId)) {
    return { nextState: normalized, newlyCompletedMission: null };
  }

  const prevCount = normalized.progressByMissionId[missionId] ?? 0;
  const nextCount = Math.min(mission.targetCount, prevCount + delta);

  const alreadyAwardedToday = normalized.awardedMissionIdsToday.includes(missionId);
  const reachedTargetNow = nextCount >= mission.targetCount;
  const shouldAwardPoints = reachedTargetNow && !alreadyAwardedToday;

  const nextState: MissionsState = {
    ...normalized,
    progressByMissionId: {
      ...normalized.progressByMissionId,
      [missionId]: nextCount,
    },
    awardedMissionIdsToday: shouldAwardPoints
      ? [...normalized.awardedMissionIdsToday, missionId]
      : normalized.awardedMissionIdsToday,
    pointsBalance: shouldAwardPoints
      ? normalized.pointsBalance + mission.rewardPoints
      : normalized.pointsBalance,
    totalPointsEarned: shouldAwardPoints
      ? normalized.totalPointsEarned + mission.rewardPoints
      : normalized.totalPointsEarned,
    totalMissionsCompleted: shouldAwardPoints
      ? normalized.totalMissionsCompleted + 1
      : normalized.totalMissionsCompleted,
    completedHistory: shouldAwardPoints
      ? [
          {
            dateIso: todayIso,
            missionId: mission.id,
            titleAr: mission.titleAr,
            points: mission.rewardPoints,
          },
          ...normalized.completedHistory,
        ].slice(0, 60)
      : normalized.completedHistory,
  };

  return {
    nextState,
    newlyCompletedMission: shouldAwardPoints ? mission : null,
  };
}

export function toggleMissionPaused(state: MissionsState, missionId: string): MissionsState {
  const normalized = normalizeMissionsForDate(state);
  const isPaused = normalized.pausedMissionIds.includes(missionId);
  return {
    ...normalized,
    pausedMissionIds: isPaused
      ? normalized.pausedMissionIds.filter((id) => id !== missionId)
      : [...normalized.pausedMissionIds, missionId],
  };
}

export function unlockStoreAudioItem(
  state: MissionsState,
  item: AudioStoreItem
): { nextState: MissionsState; ok: boolean; messageAr: string } {
  const normalized = normalizeMissionsForDate(state);

  if (!item.isBundled) {
    return {
      nextState: normalized,
      ok: false,
      messageAr: 'هذا التسجيل غير متوفر حالياً وسيُضاف في تحديث قادم.',
    };
  }

  if (normalized.unlockedAudioIds.includes(item.id)) {
    return {
      nextState: normalized,
      ok: true,
      messageAr: 'هذا التسجيل مفتوح بالفعل في مكتبتك.',
    };
  }

  if (normalized.pointsBalance < item.costPoints) {
    const missing = item.costPoints - normalized.pointsBalance;
    return {
      nextState: normalized,
      ok: false,
      messageAr: `رصيد النقاط غير كافٍ، تحتاج ${missing} نقطة إضافية لفتح هذا التسجيل.`,
    };
  }

  const nextState: MissionsState = {
    ...normalized,
    pointsBalance: normalized.pointsBalance - item.costPoints,
    unlockedAudioIds: [...normalized.unlockedAudioIds, item.id],
  };

  return {
    nextState,
    ok: true,
    messageAr: `تم فتح "${item.titleAr}" بنجاح! تقبل الله ذكرك.`,
  };
}

export function unlockTasbihSkin(
  state: MissionsState,
  skin: TasbihSkinDefinition
): { nextState: MissionsState; ok: boolean; messageAr: string } {
  const normalized = normalizeMissionsForDate(state);
  const owned = normalized.unlockedTasbihSkinIds ?? [DEFAULT_TASBIH_SKIN_ID];
  if (owned.includes(skin.id)) {
    return {
      nextState: { ...normalized, unlockedTasbihSkinIds: owned, equippedTasbihSkinId: skin.id },
      ok: true,
      messageAr: `تم تفعيل مظهر السبحة "${skin.nameAr}".`,
    };
  }
  if (normalized.pointsBalance < skin.costPoints) {
    const missing = skin.costPoints - normalized.pointsBalance;
    return {
      nextState: normalized,
      ok: false,
      messageAr: `رصيد النقاط غير كافٍ، ينقصك ${missing} نقطة لفتح "${skin.nameAr}".`,
    };
  }
  return {
    nextState: {
      ...normalized,
      pointsBalance: normalized.pointsBalance - skin.costPoints,
      unlockedTasbihSkinIds: [...owned, skin.id],
      equippedTasbihSkinId: skin.id,
    },
    ok: true,
    messageAr: `تم شراء وتفعيل سبحة "${skin.nameAr}" بنجاح!`,
  };
}

export function equipTasbihSkin(state: MissionsState, skinId: string): MissionsState {
  const normalized = normalizeMissionsForDate(state);
  const owned = normalized.unlockedTasbihSkinIds ?? [DEFAULT_TASBIH_SKIN_ID];
  if (!owned.includes(skinId)) return normalized;
  return {
    ...normalized,
    equippedTasbihSkinId: skinId,
  };
}

export function unlockPageCoverSkin(
  state: MissionsState,
  skin: PageCoverSkinDefinition
): { nextState: MissionsState; ok: boolean; messageAr: string } {
  const normalized = normalizeMissionsForDate(state);
  const owned = normalized.unlockedPageSkinIds ?? [DEFAULT_PAGE_SKIN_ID];
  if (owned.includes(skin.id)) {
    return {
      nextState: { ...normalized, unlockedPageSkinIds: owned, equippedPageSkinId: skin.id },
      ok: true,
      messageAr: `تم تفعيل غلاف الصفحات "${skin.nameAr}".`,
    };
  }
  if (normalized.pointsBalance < skin.costPoints) {
    const missing = skin.costPoints - normalized.pointsBalance;
    return {
      nextState: normalized,
      ok: false,
      messageAr: `رصيد النقاط غير كافٍ، ينقصك ${missing} نقطة لفتح "${skin.nameAr}".`,
    };
  }
  return {
    nextState: {
      ...normalized,
      pointsBalance: normalized.pointsBalance - skin.costPoints,
      unlockedPageSkinIds: [...owned, skin.id],
      equippedPageSkinId: skin.id,
    },
    ok: true,
    messageAr: `تم شراء وتفعيل غلاف "${skin.nameAr}" بنجاح!`,
  };
}

export function equipPageCoverSkin(state: MissionsState, skinId: string): MissionsState {
  const normalized = normalizeMissionsForDate(state);
  const owned = normalized.unlockedPageSkinIds ?? [DEFAULT_PAGE_SKIN_ID];
  if (!owned.includes(skinId)) return normalized;
  return {
    ...normalized,
    equippedPageSkinId: skinId,
  };
}

export function unlockTapSound(
  state: MissionsState,
  sound: TasbihTapSoundDefinition
): { nextState: MissionsState; ok: boolean; messageAr: string } {
  const normalized = normalizeMissionsForDate(state);
  const owned = Array.from(
    new Set([DEFAULT_TAP_SOUND_ID, 'tap_silent', ...(normalized.unlockedTapSoundIds ?? [])])
  );
  if (owned.includes(sound.id) || sound.costPoints === 0) {
    return {
      nextState: {
        ...normalized,
        unlockedTapSoundIds: owned.includes(sound.id) ? owned : [...owned, sound.id],
        equippedTapSoundId: sound.id,
      },
      ok: true,
      messageAr: `تم تفعيل صوت التسبيح "${sound.nameAr}".`,
    };
  }
  if (normalized.pointsBalance < sound.costPoints) {
    const missing = sound.costPoints - normalized.pointsBalance;
    return {
      nextState: normalized,
      ok: false,
      messageAr: `رصيد النقاط غير كافٍ، ينقصك ${missing} نقطة لفتح "${sound.nameAr}".`,
    };
  }
  return {
    nextState: {
      ...normalized,
      pointsBalance: normalized.pointsBalance - sound.costPoints,
      unlockedTapSoundIds: [...owned, sound.id],
      equippedTapSoundId: sound.id,
    },
    ok: true,
    messageAr: `تم شراء وتفعيل صوت "${sound.nameAr}" بنجاح!`,
  };
}

export function equipTapSound(state: MissionsState, soundId: string): MissionsState {
  const normalized = normalizeMissionsForDate(state);
  const owned = Array.from(
    new Set([DEFAULT_TAP_SOUND_ID, 'tap_silent', ...(normalized.unlockedTapSoundIds ?? [])])
  );
  if (!owned.includes(soundId)) return normalized;
  return {
    ...normalized,
    unlockedTapSoundIds: owned,
    equippedTapSoundId: soundId,
  };
}

export function grantSecretPoints(
  state: MissionsState,
  amount: number = SECRET_POINTS_AMOUNT
): MissionsState {
  const normalized = normalizeMissionsForDate(state);
  return {
    ...normalized,
    pointsBalance: normalized.pointsBalance + amount,
    totalPointsEarned: normalized.totalPointsEarned + amount,
  };
}

export function awardSunnahChallengeBonus(
  state: MissionsState,
  targetDayNameAr: string,
  targetDateIso: string,
  bonusPoints: number = 50
): MissionsState {
  const normalized = normalizeMissionsForDate(state);
  const historyId = `sunnah_fast_${targetDateIso}`;
  if (normalized.completedHistory.some((h) => h.missionId === historyId)) {
    return normalized;
  }
  return {
    ...normalized,
    pointsBalance: normalized.pointsBalance + bonusPoints,
    totalPointsEarned: normalized.totalPointsEarned + bonusPoints,
    sunnahChallengesCompleted: (normalized.sunnahChallengesCompleted ?? 0) + 1,
    completedHistory: [
      {
        dateIso: targetDateIso,
        missionId: historyId,
        titleAr: `تحدي صيام ${targetDayNameAr}`,
        points: bonusPoints,
      },
      ...normalized.completedHistory,
    ].slice(0, 60),
  };
}

export function computeAchievementBadges(state: MissionsState): AchievementBadge[] {
  return [
    {
      id: 'badge_first_step',
      titleAr: 'بداية مباركة',
      descriptionAr: 'إتمام أول مهمة يومية في نور يومك',
      unlocked: state.totalMissionsCompleted >= 1,
    },
    {
      id: 'badge_istighfar_habit',
      titleAr: 'مواظب الذكر',
      descriptionAr: 'إتمام ٥ مهام يومية بحمد الله',
      unlocked: state.totalMissionsCompleted >= 5,
    },
    {
      id: 'badge_hundred_points',
      titleAr: 'قلبٌ عامر بالذكر',
      descriptionAr: 'جمع ١٠٠ نقطة من مهام الأذكار',
      unlocked: state.totalPointsEarned >= 100,
    },
    {
      id: 'badge_store_collector',
      titleAr: 'مُقتني الأصوات',
      descriptionAr: 'فتح تسجيل صوتي من متجر الأصوات بنقاطك',
      unlocked: state.unlockedAudioIds.length >= 1,
    },
    {
      id: 'badge_streak_7',
      titleAr: 'نورٌ مستمر (٧ أيام)',
      descriptionAr: 'المواظبة اليومية على فتح التطبيق والذكر ٧ أيام متتالية',
      unlocked: Math.max(state.currentStreak || 1, state.bestStreak || 1) >= 7,
    },
    {
      id: 'badge_sunnah_hero',
      titleAr: 'بطل الإثنين والخميس',
      descriptionAr: 'إتمام تحدي صيام الإثنين أو الخميس بالصلوات والأذكار',
      unlocked: (state.sunnahChallengesCompleted ?? 0) >= 1,
    },
  ];
}
