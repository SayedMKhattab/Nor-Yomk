import React, { useState } from 'react';
import { Heart, MapPin, Moon, Play, RefreshCw, Square } from 'lucide-react';
import { SUPPORTED_CITIES } from '../data/islamicContent';
import { CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
import { formatMinutesArabic, getMinutesForPrayer, validateQiyamTime } from '../utils/prayerTimes';
import {
  CityOption,
  NoorAppSettings,
  PostPrayerKey,
  PrayerDaySchedule,
  PrayerId,
  PrayerNotificationMode,
  PrayerSetting,
} from '../types/noor';

interface PrayerViewProps {
  schedule: PrayerDaySchedule;
  settings: NoorAppSettings;
  prayerSettings: Record<PrayerId, PrayerSetting>;
  audioState: CategoryAudioState;
  onUpdatePrayerSetting: (prayerId: PrayerId, mode: PrayerNotificationMode) => void;
  onSelectCity: (city: CityOption) => void;
  onRefreshGpsLocation: () => void;
  onUpdateQiyam: (enabled: boolean, hour: number, minute: number, mode: PrayerNotificationMode) => void;
  onPlayAdhan: (prayer: PrayerSetting) => void;
  onStopAudio: () => void;
  onOpenPostPrayerAdhkar: (prayer: PostPrayerKey) => void;
}

const MODE_LABELS: Record<PrayerNotificationMode, string> = {
  full_adhan: 'أذان كامل (MP3)',
  normal_sound: 'صوت تنبيه عادي',
  silent: 'إشعار صامت',
  disabled: 'معطل',
};

const PRAYER_ORDER: PrayerId[] = ['fajr', 'sunrise', 'dhuhr', 'asr', 'maghrib', 'isha'];

export const PrayerView: React.FC<PrayerViewProps> = ({
  schedule,
  settings,
  prayerSettings,
  audioState,
  onUpdatePrayerSetting,
  onSelectCity,
  onRefreshGpsLocation,
  onUpdateQiyam,
  onPlayAdhan,
  onStopAudio,
  onOpenPostPrayerAdhkar,
}) => {
  const [qiyamHour, setQiyamHour] = useState(settings.qiyam.hour);
  const [qiyamMinute, setQiyamMinute] = useState(settings.qiyam.minute);
  const [qiyamMode, setQiyamMode] = useState<PrayerNotificationMode>(settings.qiyam.mode);

  const qiyamCheck = validateQiyamTime(
    qiyamHour,
    qiyamMinute,
    schedule.ishaMinutes,
    schedule.fajrMinutes
  );

  const isAdhanPlaying = audioState.isPlaying && audioState.category === 'adhan';

  return (
    <div className="space-y-8">
      {isAdhanPlaying && (
        <section className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#C9A23F] bg-[#0B3D2E] p-4 text-[#FBF8F1]">
          <div>
            <p className="text-xs text-[#E2BE62]">الأذان قيد التشغيل الآن</p>
            <p className="text-base font-bold">{audioState.title}</p>
          </div>
          <button
            type="button"
            onClick={onStopAudio}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-red-600 px-5 py-2 text-sm font-bold text-white transition-colors hover:bg-red-700"
          >
            <Square className="h-4 w-4" />
            <span>إيقاف الأذان</span>
          </button>
        </section>
      )}

      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold sm:text-3xl">مواقيت الصلاة والأذان</h1>
          <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
            الموقع الحالي: {schedule.cityName} · جدول شهري مخبأ محلياً للعمل دون إنترنت.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            type="button"
            onClick={onRefreshGpsLocation}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
          >
            <RefreshCw className="h-4 w-4" />
            <span>تحديث الموقع ومواقيت الصلاة</span>
          </button>

          <div className="relative flex items-center">
            <MapPin className="pointer-events-none absolute right-3 h-4 w-4 text-[#556960]" />
            <select
              aria-label="اختيار المدينة يدوياً"
              value=""
              onChange={(e) => {
                const found = SUPPORTED_CITIES.find((c) => c.id === e.target.value);
                if (found) onSelectCity(found);
              }}
              className="min-h-[44px] rounded-xl border border-[#D8CEB8] bg-white pr-9 pl-4 text-sm dark:border-[#234136] dark:bg-[#10231C]"
            >
              <option value="" disabled>
                اختيار مدينة يدوياً...
              </option>
              {SUPPORTED_CITIES.map((city) => (
                <option key={city.id} value={city.id}>
                  {city.arabicName}، {city.countryAr}
                </option>
              ))}
            </select>
          </div>
        </div>
      </header>

      {/* Independent Per-Prayer Notification & Audio Settings */}
      <section className="grid gap-4 md:grid-cols-2">
        {PRAYER_ORDER.map((id) => {
          const item = prayerSettings[id];
          const mins = getMinutesForPrayer(schedule, id);
          const hasAudio =
            item.audioFileName.length > 0 &&
            isolatedAudioEngine.hasFile('adhan', item.audioFileName);
          const isThisPrayerPlaying =
            isAdhanPlaying && audioState.title === `أذان ${item.arabicName}`;

          return (
            <article
              key={id}
              className="noor-card flex flex-col justify-between gap-4 p-5"
            >
              <div className="flex items-start justify-between gap-4">
                <div>
                  <h2 className="text-lg font-bold">{item.arabicName}</h2>
                  <p className="tabular-nums mt-1 text-2xl font-bold text-[#0B3D2E] dark:text-[#34B288]">
                    {formatMinutesArabic(mins)}
                  </p>
                  {!item.audioFileName && (
                    <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                      تنبيه الشروق معطل افتراضياً
                    </p>
                  )}
                </div>

                {hasAudio && (
                  isThisPrayerPlaying ? (
                    <button
                      type="button"
                      onClick={onStopAudio}
                      className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-red-600 px-3.5 text-xs font-semibold text-white hover:bg-red-700"
                    >
                      <Square className="h-3.5 w-3.5" />
                      <span>إيقاف الأذان</span>
                    </button>
                  ) : (
                    <button
                      type="button"
                      onClick={() => onPlayAdhan(item)}
                      className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                    >
                      <Play className="h-3.5 w-3.5" />
                      <span>استماع للأذان</span>
                    </button>
                  )
                )}
              </div>

              <div>
                <label className="block text-xs text-[#556960] dark:text-[#A9BEB4]">
                  إعداد تنبيه {item.arabicName} المستقل
                </label>
                <select
                  value={item.mode}
                  onChange={(e) =>
                    onUpdatePrayerSetting(id, e.target.value as PrayerNotificationMode)
                  }
                  className="mt-1.5 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm font-medium dark:border-[#234136]"
                >
                  {(Object.keys(MODE_LABELS) as PrayerNotificationMode[]).map((m) => (
                    <option key={m} value={m} className="dark:bg-[#10231C]">
                      {MODE_LABELS[m]}
                    </option>
                  ))}
                </select>
              </div>

              {id !== 'sunrise' && (
                <button
                  type="button"
                  onClick={() => onOpenPostPrayerAdhkar(id as PostPrayerKey)}
                  className="inline-flex min-h-[40px] items-center justify-center gap-2 rounded-xl border border-[#C9A23F]/45 bg-[#FBF8F1] px-3 text-xs font-semibold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#C9A23F]/35 dark:bg-[#162C24] dark:text-[#E2BE62] dark:hover:bg-[#1E3B30]"
                >
                  <Heart className="h-3.5 w-3.5 text-[#C9A23F]" />
                  <span>أذكار بعد صلاة {item.arabicName}</span>
                </button>
              )}
            </article>
          );
        })}
      </section>

      {/* Independent Qiyam Al-Layl Section with Strict Isha-to-Fajr Boundaries */}
      <section className="noor-card p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <Moon className="h-6 w-6 text-[#C9A23F]" />
            <div>
              <h2 className="text-xl font-bold">تذكير قيام الليل (قسم مستقل)</h2>
              <p className="text-sm text-[#556960] dark:text-[#A9BEB4]">
                النطاق المسموح تلقائياً: بعد العشاء ({formatMinutesArabic(schedule.ishaMinutes)}) وقبل
                الفجر ({formatMinutesArabic(schedule.fajrMinutes)}).
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => {
              if (!settings.qiyam.enabled && !qiyamCheck.isValid) return;
              onUpdateQiyam(!settings.qiyam.enabled, qiyamHour, qiyamMinute, qiyamMode);
            }}
            className={`min-h-[44px] rounded-xl px-5 py-2 text-sm font-semibold transition-colors ${
              settings.qiyam.enabled
                ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                : 'border border-[#D8CEB8] text-[#556960] dark:border-[#234136] dark:text-[#A9BEB4]'
            }`}
          >
            {settings.qiyam.enabled ? 'مفعل' : 'معطل'}
          </button>
        </div>

        <div className="mt-5 grid gap-4 md:grid-cols-3">
          <div>
            <label className="block text-sm font-medium">الساعة (نظام 24 ساعة)</label>
            <select
              value={qiyamHour}
              onChange={(e) => setQiyamHour(Number(e.target.value))}
              className="mt-1.5 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {Array.from({ length: 24 }, (_, h) => (
                <option key={h} value={h} className="dark:bg-[#10231C]">
                  {String(h).padStart(2, '0')}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium">الدقيقة</label>
            <select
              value={qiyamMinute}
              onChange={(e) => setQiyamMinute(Number(e.target.value))}
              className="mt-1.5 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {[0, 10, 15, 20, 30, 40, 45, 50].map((m) => (
                <option key={m} value={m} className="dark:bg-[#10231C]">
                  {String(m).padStart(2, '0')}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium">نوع التنبيه</label>
            <select
              value={qiyamMode}
              onChange={(e) => setQiyamMode(e.target.value as PrayerNotificationMode)}
              className="mt-1.5 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {(Object.keys(MODE_LABELS) as PrayerNotificationMode[]).map((m) => (
                <option key={m} value={m} className="dark:bg-[#10231C]">
                  {MODE_LABELS[m]}
                </option>
              ))}
            </select>
          </div>
        </div>

        {!qiyamCheck.isValid && (
          <p className="mt-4 rounded-xl bg-red-50 p-3 text-sm font-medium text-red-700 dark:bg-red-950/40 dark:text-red-300">
            {qiyamCheck.reasonAr}
          </p>
        )}

        <div className="mt-5">
          <button
            type="button"
            disabled={!qiyamCheck.isValid}
            onClick={() => onUpdateQiyam(true, qiyamHour, qiyamMinute, qiyamMode)}
            className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-5 py-2 text-sm font-semibold text-white disabled:cursor-not-allowed disabled:opacity-40 dark:bg-[#34B288] dark:text-[#06231A]"
          >
            حفظ وتفعيل موعد قيام الليل
          </button>
        </div>
      </section>
    </div>
  );
};
