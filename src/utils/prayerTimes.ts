import { CALCULATION_METHODS } from '../data/islamicContent';
import { CalculationMethodId, PrayerDaySchedule, PrayerId } from '../types/noor';

const D2R = Math.PI / 180;
const R2D = 180 / Math.PI;

function fixAngle(a: number): number {
  const v = a - 360 * Math.floor(a / 360);
  return v < 0 ? v + 360 : v;
}

function fixHour(a: number): number {
  const v = a - 24 * Math.floor(a / 24);
  return v < 0 ? v + 24 : v;
}

function julianDate(year: number, month: number, day: number): number {
  let y = year;
  let m = month;
  if (m <= 2) {
    y -= 1;
    m += 12;
  }
  const a = Math.floor(y / 100);
  const b = 2 - a + Math.floor(a / 4);
  return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;
}

function sunPosition(jd: number): { decl: number; eqt: number } {
  const d = jd - 2451545.0;
  const g = fixAngle(357.529 + 0.98560028 * d);
  const q = fixAngle(280.459 + 0.98564736 * d);
  const l = fixAngle(q + 1.915 * Math.sin(D2R * g) + 0.02 * Math.sin(D2R * 2 * g));
  const e = 23.439 - 0.00000036 * d;
  const ra = (R2D * Math.atan2(Math.cos(D2R * e) * Math.sin(D2R * l), Math.cos(D2R * l))) / 15;
  const eqt = q / 15 - fixHour(ra);
  const decl = R2D * Math.asin(Math.sin(D2R * e) * Math.sin(D2R * l));
  return { decl, eqt };
}

function hourAngle(lat: number, decl: number, angleBelowHorizon: number): number {
  const term =
    (-Math.sin(D2R * angleBelowHorizon) - Math.sin(D2R * lat) * Math.sin(D2R * decl)) /
    (Math.cos(D2R * lat) * Math.cos(D2R * decl));
  const clamped = Math.max(-1, Math.min(1, term));
  return R2D * Math.acos(clamped);
}

function toMinutes(hours: number): number {
  const total = Math.round(fixHour(hours) * 60);
  return ((total % 1440) + 1440) % 1440;
}

export function getLocalDateIso(date: Date = new Date()): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function calculatePrayerDay(
  date: Date,
  latitude: number,
  longitude: number,
  timeZoneOffsetHours: number,
  methodId: CalculationMethodId,
  cityName: string
): PrayerDaySchedule {
  const method = CALCULATION_METHODS[methodId] ?? CALCULATION_METHODS.egyptian;
  const year = date.getFullYear();
  const month = date.getMonth() + 1;
  const day = date.getDate();

  const jd = julianDate(year, month, day) - longitude / (15 * 24);
  const { decl, eqt } = sunPosition(jd);

  const dhuhrHours = fixHour(12 + timeZoneOffsetHours - longitude / 15 - eqt);
  const sunriseHours = dhuhrHours - hourAngle(latitude, decl, 0.833) / 15;
  const sunsetHours = dhuhrHours + hourAngle(latitude, decl, 0.833) / 15;
  const fajrHours = dhuhrHours - hourAngle(latitude, decl, method.fajrAngle) / 15;

  const asrAngle = -R2D * Math.atan(1 / (1 + Math.tan(D2R * Math.abs(latitude - decl))));
  const asrHours = dhuhrHours + hourAngle(latitude, decl, asrAngle) / 15;

  const maghribHours = sunsetHours;
  const ishaHours =
    method.ishaIntervalMinutes !== undefined
      ? maghribHours + method.ishaIntervalMinutes / 60
      : dhuhrHours + hourAngle(latitude, decl, method.ishaAngle) / 15;

  return {
    dateIso: getLocalDateIso(date),
    fajrMinutes: toMinutes(fajrHours),
    sunriseMinutes: toMinutes(sunriseHours),
    dhuhrMinutes: toMinutes(dhuhrHours),
    asrMinutes: toMinutes(asrHours),
    maghribMinutes: toMinutes(maghribHours),
    ishaMinutes: toMinutes(ishaHours),
    calculationMethodId: methodId,
    cityName,
  };
}

export function getMinutesForPrayer(schedule: PrayerDaySchedule, id: PrayerId): number {
  switch (id) {
    case 'fajr':
      return schedule.fajrMinutes;
    case 'sunrise':
      return schedule.sunriseMinutes;
    case 'dhuhr':
      return schedule.dhuhrMinutes;
    case 'asr':
      return schedule.asrMinutes;
    case 'maghrib':
      return schedule.maghribMinutes;
    case 'isha':
      return schedule.ishaMinutes;
  }
}

export function formatMinutesArabic(totalMinutes: number): string {
  const norm = ((totalMinutes % 1440) + 1440) % 1440;
  const h24 = Math.floor(norm / 60);
  const min = norm % 60;
  const period = h24 < 12 ? 'ص' : 'م';
  const h12 = h24 === 0 ? 12 : h24 > 12 ? h24 - 12 : h24;
  return `${String(h12).padStart(2, '0')}:${String(min).padStart(2, '0')} ${period}`;
}

export function formatHijriDateArabic(date: Date): string {
  try {
    return new Intl.DateTimeFormat('ar-SA-u-ca-islamic-umalqura', {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    }).format(date);
  } catch {
    return '';
  }
}

export function formatGregorianDateArabic(date: Date): string {
  return new Intl.DateTimeFormat('ar-EG', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(date);
}

export function validateQiyamTime(
  hour: number,
  minute: number,
  ishaMinutes: number,
  fajrMinutes: number
): { isValid: boolean; reasonAr: string | null } {
  if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
    return { isValid: false, reasonAr: 'الوقت المحدد غير صالح.' };
  }
  const selected = hour * 60 + minute;
  const isValid =
    ishaMinutes > fajrMinutes
      ? selected > ishaMinutes || selected < fajrMinutes
      : selected > ishaMinutes && selected < fajrMinutes;

  if (isValid) {
    return { isValid: true, reasonAr: null };
  }
  return {
    isValid: false,
    reasonAr: `وقت قيام الليل يجب أن يكون بعد صلاة العشاء (${formatMinutesArabic(ishaMinutes)}) وقبل صلاة الفجر (${formatMinutesArabic(fajrMinutes)}).`,
  };
}

export interface PrayerPauseWindow {
  startEpochMs: number;
  endEpochMs: number;
  prayerIds: PrayerId[];
}

export const MONITORED_DHIKR_PAUSE_PRAYERS: PrayerId[] = [
  'fajr',
  'dhuhr',
  'asr',
  'maghrib',
  'isha',
];

export function mergeOverlappingPauseWindows(
  windows: PrayerPauseWindow[]
): PrayerPauseWindow[] {
  if (windows.length === 0) return [];
  const sorted = [...windows].sort((a, b) => a.startEpochMs - b.startEpochMs);
  const merged: PrayerPauseWindow[] = [{ ...sorted[0], prayerIds: [...sorted[0].prayerIds] }];

  for (let i = 1; i < sorted.length; i++) {
    const next = sorted[i];
    const current = merged[merged.length - 1];
    if (next.startEpochMs <= current.endEpochMs) {
      current.endEpochMs = Math.max(current.endEpochMs, next.endEpochMs);
      for (const id of next.prayerIds) {
        if (!current.prayerIds.includes(id)) current.prayerIds.push(id);
      }
    } else {
      merged.push({ ...next, prayerIds: [...next.prayerIds] });
    }
  }
  return merged;
}

export function buildPrayerPauseWindowsFromSchedules(
  entries: Array<{ date: Date; schedule: PrayerDaySchedule }>
): PrayerPauseWindow[] {
  const raw: PrayerPauseWindow[] = [];
  for (const { date, schedule } of entries) {
    const dayStart = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 0, 0, 0, 0).getTime();
    for (const prayerId of MONITORED_DHIKR_PAUSE_PRAYERS) {
      const mins = ((getMinutesForPrayer(schedule, prayerId) % 1440) + 1440) % 1440;
      const prayerMs = dayStart + mins * 60_000;
      // Start 1 min BEFORE prayer, keep paused for 5 minutes total -> [P - 1m, P + 4m)
      raw.push({
        startEpochMs: prayerMs - 60_000,
        endEpochMs: prayerMs + 4 * 60_000,
        prayerIds: [prayerId],
      });
    }
  }
  return mergeOverlappingPauseWindows(raw);
}

export function getActivePrayerPauseWindow(
  epochMs: number,
  scheduleResolver: (date: Date) => PrayerDaySchedule
): PrayerPauseWindow | null {
  const base = new Date(epochMs);
  const days = [-1, 0, 1].map((offset) => {
    const d = new Date(base.getFullYear(), base.getMonth(), base.getDate() + offset, 12, 0, 0, 0);
    return { date: d, schedule: scheduleResolver(d) };
  });
  const windows = buildPrayerPauseWindowsFromSchedules(days);
  return windows.find((w) => epochMs >= w.startEpochMs && epochMs < w.endEpochMs) ?? null;
}

export function isDhikrPausedAtEpoch(
  epochMs: number,
  scheduleResolver: (date: Date) => PrayerDaySchedule
): boolean {
  return getActivePrayerPauseWindow(epochMs, scheduleResolver) !== null;
}

export function computeNextEligibleDhikrTriggerMs(
  nowEpochMs: number,
  intervalMinutes: number,
  scheduleResolver: (date: Date) => PrayerDaySchedule
): { triggerAtEpochMs: number; skippedOccurrences: number; isNowPaused: boolean } {
  const safeIntervalMs = Math.max(1, Math.min(60, Math.round(intervalMinutes))) * 60_000;
  const isNowPaused = isDhikrPausedAtEpoch(nowEpochMs, scheduleResolver);

  let candidateMs = nowEpochMs + safeIntervalMs;
  let skippedOccurrences = 0;
  let guard = 0;

  while (guard < 1440) {
    if (!isDhikrPausedAtEpoch(candidateMs, scheduleResolver)) {
      break;
    }
    skippedOccurrences += 1;
    candidateMs += safeIntervalMs;
    guard += 1;
  }

  return {
    triggerAtEpochMs: candidateMs,
    skippedOccurrences,
    isNowPaused,
  };
}

