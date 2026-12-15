import {
  PostPrayerKey,
  PrayerDaySchedule,
  SunnahChallengeState,
} from '../types/noor';
import { getLocalDateIso } from './prayerTimes';

export type SunnahChallengePhase = 'prep_eve' | 'active_day' | 'upcoming_preview';

export interface SunnahChallengeWindow {
  isVisibleOnHome: boolean;
  phase: SunnahChallengePhase;
  targetDateIso: string;
  targetDayNameAr: 'الإثنين' | 'الخميس';
  prepNightNameAr: 'الأحد' | 'الأربعاء';
  fajrMinutes: number;
  maghribMinutes: number;
  fastingTotalMinutes: number;
  fastingDurationAr: string;
  fastingProgressPct: number;
  remainingToIftarMinutes: number | null;
}

export const SUNNAH_CHALLENGE_REWARD_POINTS = 50;

export function formatDurationHoursMinutesAr(totalMinutes: number): string {
  const safe = Math.max(0, Math.round(totalMinutes));
  const hours = Math.floor(safe / 60);
  const mins = safe % 60;
  if (mins === 0) return `${hours} ساعة`;
  if (hours === 0) return `${mins} دقيقة`;
  return `${hours} ساعة و ${mins} دقيقة`;
}

export function evaluateSunnahChallengeWindow(
  now: Date,
  todaySchedule: PrayerDaySchedule,
  resolveScheduleForDate: (date: Date) => PrayerDaySchedule
): SunnahChallengeWindow {
  const dow = now.getDay(); // 0=Sun, 1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat
  const nowMinutes = now.getHours() * 60 + now.getMinutes();
  const oneHourAfterIsha = todaySchedule.ishaMinutes + 60;

  let phase: SunnahChallengePhase = 'upcoming_preview';
  let isVisibleOnHome = false;
  let daysUntilTarget = 0;

  if (dow === 1 || dow === 4) {
    // Active Challenge Day (Monday or Thursday)
    phase = 'active_day';
    isVisibleOnHome = true;
    daysUntilTarget = 0;
  } else if ((dow === 0 || dow === 3) && nowMinutes >= oneHourAfterIsha) {
    // Sunday night or Wednesday night: 1 hour after Isha -> encourage for tomorrow (Mon/Thu)
    phase = 'prep_eve';
    isVisibleOnHome = true;
    daysUntilTarget = 1;
  } else {
    // Compute days until the next Monday (1) or Thursday (4)
    const daysToMon = (1 - dow + 7) % 7 || 7;
    const daysToThu = (4 - dow + 7) % 7 || 7;
    daysUntilTarget = Math.min(daysToMon, daysToThu);
    phase = 'upcoming_preview';
    isVisibleOnHome = false;
  }

  const targetDate = new Date(
    now.getFullYear(),
    now.getMonth(),
    now.getDate() + daysUntilTarget,
    12,
    0,
    0,
    0
  );
  const targetDow = targetDate.getDay();
  const targetDayNameAr: 'الإثنين' | 'الخميس' = targetDow === 4 ? 'الخميس' : 'الإثنين';
  const prepNightNameAr: 'الأحد' | 'الأربعاء' = targetDow === 4 ? 'الأربعاء' : 'الأحد';

  const targetSchedule =
    daysUntilTarget === 0 ? todaySchedule : resolveScheduleForDate(targetDate);

  const fajrMinutes = targetSchedule.fajrMinutes;
  const maghribMinutes = targetSchedule.maghribMinutes;
  const fastingTotalMinutes = Math.max(60, maghribMinutes - fajrMinutes);

  let fastingProgressPct = 0;
  let remainingToIftarMinutes: number | null = null;
  if (phase === 'active_day') {
    if (nowMinutes >= maghribMinutes) {
      fastingProgressPct = 100;
      remainingToIftarMinutes = 0;
    } else if (nowMinutes > fajrMinutes) {
      fastingProgressPct = Math.min(
        100,
        Math.max(0, Math.round(((nowMinutes - fajrMinutes) / fastingTotalMinutes) * 100))
      );
      remainingToIftarMinutes = maghribMinutes - nowMinutes;
    }
  }

  return {
    isVisibleOnHome,
    phase,
    targetDateIso: getLocalDateIso(targetDate),
    targetDayNameAr,
    prepNightNameAr,
    fajrMinutes,
    maghribMinutes,
    fastingTotalMinutes,
    fastingDurationAr: formatDurationHoursMinutesAr(fastingTotalMinutes),
    fastingProgressPct,
    remainingToIftarMinutes,
  };
}

export function createDefaultSunnahChallengeState(targetDateIso: string): SunnahChallengeState {
  return {
    targetDateIso,
    accepted: false,
    prayersDone: {
      fajr: false,
      dhuhr: false,
      asr: false,
      maghrib: false,
      isha: false,
    },
    morningEveningAdhkarDone: false,
    postPrayerAdhkarDone: false,
    fastingDone: false,
    rewardAwarded: false,
  };
}

export function countCompletedChallengePillars(state: SunnahChallengeState): {
  done: number;
  total: number;
} {
  const prayerKeys: PostPrayerKey[] = ['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'];
  const prayersCount = prayerKeys.filter((k) => state.prayersDone[k]).length;
  const adhkarCount =
    (state.morningEveningAdhkarDone ? 1 : 0) + (state.postPrayerAdhkarDone ? 1 : 0);
  const fastingCount = state.fastingDone ? 1 : 0;
  return {
    done: prayersCount + adhkarCount + fastingCount,
    total: 8,
  };
}

export function isSunnahChallengeCompleted(state: SunnahChallengeState): boolean {
  const { done, total } = countCompletedChallengePillars(state);
  return state.accepted && done >= total;
}
