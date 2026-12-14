import React, { useState } from 'react';
import { BookOpen, Download, FileAudio, Moon, RotateCcw, Sun, Upload } from 'lucide-react';
import { APP_IDENTITY, CALCULATION_METHODS, DHIKR_NOTIFICATION_AUDIO_FILE } from '../data/islamicContent';
import { AUDIO_CATEGORY_INFO, isolatedAudioEngine } from '../utils/audioManager';
import {
  AudioCategory,
  CalculationMethodId,
  DailyStat,
  NoorAppSettings,
  NotificationSoundMode,
} from '../types/noor';

interface SettingsViewProps {
  settings: NoorAppSettings;
  stats: DailyStat[];
  recentAudio?: Array<{ key: string; category: AudioCategory; title: string; fileName: string; playedAt: number }>;
  onUpdateSettings: (patch: Partial<NoorAppSettings>) => void;
  onAttachAudioFile: (category: AudioCategory, fileName: string, file: File) => void;
  onExportBackup: () => string;
  onImportBackup: (raw: string) => boolean;
  onResetAll: () => void;
  onOpenHadith: () => void;
  onOpenCreatorSupport: () => void;
}

const WEEK_DAYS_AR = [
  { val: 0, label: 'الأحد' },
  { val: 1, label: 'الإثنين' },
  { val: 2, label: 'الثلاثاء' },
  { val: 3, label: 'الأربعاء' },
  { val: 4, label: 'الخميس' },
  { val: 5, label: 'الجمعة' },
  { val: 6, label: 'السبت' },
];

const SOUND_LABELS: Record<NotificationSoundMode, string> = {
  audio: 'صوت التنبيه المخصص',
  silent: 'إشعار صامت',
  disabled: 'معطل',
};

export const SettingsView: React.FC<SettingsViewProps> = ({
  settings,
  stats,
  recentAudio = [],
  onUpdateSettings,
  onAttachAudioFile,
  onExportBackup,
  onImportBackup,
  onResetAll,
  onOpenHadith,
  onOpenCreatorSupport,
}) => {
  const [confirmReset, setConfirmReset] = useState(false);
  const [backupFeedback, setBackupFeedback] = useState<string | null>(null);

  const todayIso = new Date().toISOString().slice(0, 10);
  const todayDhikr = stats.find((s) => s.dateIso === todayIso)?.dhikrCount ?? 0;
  const weekDhikr = stats.slice(-7).reduce((sum, s) => sum + s.dhikrCount, 0);
  const monthDhikr = stats.slice(-30).reduce((sum, s) => sum + s.dhikrCount, 0);

  const handleDownloadBackup = () => {
    const json = onExportBackup();
    const blob = new Blob([json], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `noor-yawmak-backup-${todayIso}.json`;
    a.click();
    URL.revokeObjectURL(url);
    setBackupFeedback('تم تصدير النسخة الاحتياطية بنجاح.');
  };

  const handleRestoreFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const text = await file.text();
    const ok = onImportBackup(text);
    setBackupFeedback(ok ? 'تم استعادة النسخة الاحتياطية بنجاح.' : 'ملف النسخة الاحتياطية غير صالح.');
  };

  return (
    <div className="space-y-8">
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold sm:text-3xl">الإعدادات والتخصيص</h1>
          <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
            تحكم كامل بالمظهر، الصوتيات المعزولة، التذكير الأسبوعي، والإحصائيات المحفوظة محلياً.
          </p>
        </div>

        <button
          type="button"
          onClick={onOpenHadith}
          className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
        >
          <BookOpen className="h-4 w-4" />
          <span>مكتبة الحديث الشريف</span>
        </button>
      </header>

      {/* Personal Dhikr Statistics */}
      <section className="grid gap-4 sm:grid-cols-4">
        <div className="rounded-2xl border border-[#E2DAC7] bg-white p-5 dark:border-[#234136] dark:bg-[#10231C]">
          <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">ذكر اليوم</p>
          <p className="tabular-nums mt-1 text-2xl font-bold">{todayDhikr}</p>
        </div>
        <div className="rounded-2xl border border-[#E2DAC7] bg-white p-5 dark:border-[#234136] dark:bg-[#10231C]">
          <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">إحصائية الأسبوع</p>
          <p className="tabular-nums mt-1 text-2xl font-bold">{weekDhikr}</p>
        </div>
        <div className="rounded-2xl border border-[#E2DAC7] bg-white p-5 dark:border-[#234136] dark:bg-[#10231C]">
          <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">إحصائية الشهر</p>
          <p className="tabular-nums mt-1 text-2xl font-bold">{monthDhikr}</p>
        </div>
        <div className="rounded-2xl border border-[#E2DAC7] bg-white p-5 dark:border-[#234136] dark:bg-[#10231C]">
          <label className="block text-xs text-[#556960] dark:text-[#A9BEB4]">الهدف اليومي</label>
          <input
            type="number"
            min={10}
            max={10000}
            value={settings.dailyDhikrGoal}
            onChange={(e) =>
              onUpdateSettings({ dailyDhikrGoal: Math.max(10, Number(e.target.value)) })
            }
            className="tabular-nums mt-1 w-full rounded-lg border border-[#D8CEB8] bg-transparent px-2.5 py-1 text-lg font-bold dark:border-[#234136]"
          />
        </div>
      </section>

      {/* Dedicated Weekly Creator Supplication Section */}
      <section className="rounded-2xl border border-[#C9A23F]/40 bg-white p-6 dark:border-[#C9A23F]/30 dark:bg-[#10231C]">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-bold">دعوة لصانع التطبيق (تذكير أسبوعي مستقل)</h2>
            <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
              منفصل تماماً عن إشعارات الأذكار مع منع تكرار الإشعار في نفس الأسبوع.
            </p>
          </div>
          <button
            type="button"
            onClick={() =>
              onUpdateSettings({ weeklyCreatorDuaEnabled: !settings.weeklyCreatorDuaEnabled })
            }
            className={`min-h-[44px] rounded-xl px-4 py-2 text-xs font-semibold ${
              settings.weeklyCreatorDuaEnabled
                ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                : 'border border-[#D8CEB8] text-[#556960] dark:border-[#234136]'
            }`}
          >
            {settings.weeklyCreatorDuaEnabled ? 'التذكير الأسبوعي مفعل' : 'معطل'}
          </button>
        </div>

        <p className="font-quran mt-4 rounded-xl bg-[#FBF8F1] p-4 text-lg leading-relaxed dark:bg-[#081410]">
          {APP_IDENTITY.creatorSupplicationAr}
        </p>

        <div className="mt-4">
          <button
            type="button"
            onClick={onOpenCreatorSupport}
            className="min-h-[42px] rounded-xl bg-[#0B3D2E] px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
          >
            فتح صفحة دعم صاحب التطبيق (النص الكامل والصوت)
          </button>
        </div>

        <div className="mt-4 grid gap-4 sm:grid-cols-3">
          <div>
            <label className="block text-xs text-[#556960] dark:text-[#A9BEB4]">اليوم المفضل</label>
            <select
              value={settings.weeklyCreatorDuaDayOfWeek}
              onChange={(e) =>
                onUpdateSettings({ weeklyCreatorDuaDayOfWeek: Number(e.target.value) })
              }
              className="mt-1 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {WEEK_DAYS_AR.map((d) => (
                <option key={d.val} value={d.val} className="dark:bg-[#10231C]">
                  {d.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-xs text-[#556960] dark:text-[#A9BEB4]">الساعة</label>
            <select
              value={settings.weeklyCreatorDuaHour}
              onChange={(e) => onUpdateSettings({ weeklyCreatorDuaHour: Number(e.target.value) })}
              className="mt-1 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {Array.from({ length: 24 }, (_, h) => (
                <option key={h} value={h} className="dark:bg-[#10231C]">
                  {String(h).padStart(2, '0')}:00
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-xs text-[#556960] dark:text-[#A9BEB4]">حالة الصوت</label>
            <select
              value={settings.weeklyCreatorDuaSoundMode}
              onChange={(e) =>
                onUpdateSettings({
                  weeklyCreatorDuaSoundMode: e.target.value as NotificationSoundMode,
                })
              }
              className="mt-1 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {(Object.keys(SOUND_LABELS) as NotificationSoundMode[]).map((m) => (
                <option key={m} value={m} className="dark:bg-[#10231C]">
                  {SOUND_LABELS[m]}
                </option>
              ))}
            </select>
          </div>
        </div>
      </section>

      {/* Theme, Font Size & Calculation Method */}
      <section className="grid gap-6 md:grid-cols-2">
        <div className="space-y-4 rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
          <h2 className="text-lg font-bold">المظهر وحجم الخط</h2>
          <div className="flex items-center justify-between">
            <span className="text-sm">الوضع الليلي (Dark Mode)</span>
            <button
              type="button"
              onClick={() => onUpdateSettings({ isDarkTheme: !settings.isDarkTheme })}
              className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium dark:border-[#234136]"
            >
              {settings.isDarkTheme ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
              <span>{settings.isDarkTheme ? 'الوضع النهاري' : 'الوضع الليلي'}</span>
            </button>
          </div>

          <div>
            <label className="block text-sm font-medium">
              حجم الخط العربي: <span className="tabular-nums">{Math.round(settings.arabicFontScale * 100)}%</span>
            </label>
            <input
              type="range"
              min={0.85}
              max={1.5}
              step={0.05}
              value={settings.arabicFontScale}
              onChange={(e) => onUpdateSettings({ arabicFontScale: Number(e.target.value) })}
              className="mt-2 w-full accent-[#0B3D2E] dark:accent-[#34B288]"
            />
          </div>

          <div>
            <label className="block text-sm font-medium">طريقة حساب مواقيت الصلاة</label>
            <select
              value={settings.calculationMethodId}
              onChange={(e) =>
                onUpdateSettings({ calculationMethodId: e.target.value as CalculationMethodId })
              }
              className="mt-1.5 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
            >
              {(Object.keys(CALCULATION_METHODS) as CalculationMethodId[]).map((id) => (
                <option key={id} value={id} className="dark:bg-[#10231C]">
                  {CALCULATION_METHODS[id].arabicName}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Independent Notification Sound Settings */}
        <div className="space-y-4 rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
          <h2 className="text-lg font-bold">أولوية وصوت الإشعارات المستقلة</h2>
          <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
            يحترم التطبيق إعدادات النظام في أندرويد (الوضع الصامت وعدم الإزعاج)، ويوفر إرشاداً لمنح
            إذن الوصول الاختياري دون إجبار.
          </p>

          {(
            [
              { key: 'dhikrSoundMode', label: 'إشعارات الأذكار العشوائية' },
              { key: 'quranSoundMode', label: 'إشعار الآية القرآنية اليومية' },
              { key: 'duaSoundMode', label: 'تذكيرات الأدعية الأخرى' },
            ] as const
          ).map(({ key, label }) => (
            <div key={key} className="flex items-center justify-between gap-3">
              <span className="text-sm">{label}</span>
              <select
                value={settings[key]}
                onChange={(e) =>
                  onUpdateSettings({ [key]: e.target.value as NotificationSoundMode })
                }
                className="min-h-[40px] rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-xs dark:border-[#234136]"
              >
                {(Object.keys(SOUND_LABELS) as NotificationSoundMode[]).map((m) => (
                  <option key={m} value={m} className="dark:bg-[#10231C]">
                    {SOUND_LABELS[m]}
                  </option>
                ))}
              </select>
            </div>
          ))}
        </div>
      </section>

      {/* Isolated 4-Category Audio Engine Inspector & Local MP3 Tester */}
      <section className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
        <div className="flex items-center gap-2">
          <FileAudio className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
          <h2 className="text-lg font-bold">مكتبات الصوتيات الأربع المعزولة (MP3)</h2>
        </div>
        <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
          كل فئة منفصلة تماماً ولا يتم استبدال صوت بأخرى. يمكنك إرفاق ملفات MP3 من جهازك لتجربة
          التشغيل الفوري هنا، أو نسخها لاحقاً إلى مجلدات مشروع أندرويد الموضحة أدناه.
        </p>

        <div className="mt-5 grid gap-4 md:grid-cols-2">
          {(Object.keys(AUDIO_CATEGORY_INFO) as AudioCategory[]).map((cat) => {
            const info = AUDIO_CATEGORY_INFO[cat];
            const attached = isolatedAudioEngine.listAttachedFiles(cat);
            return (
              <div
                key={cat}
                className="rounded-xl border border-[#EFE9DA] p-4 dark:border-[#1D382E]"
              >
                <p className="font-bold">{info.titleAr}</p>
                <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
                  {info.descriptionAr}
                </p>
                <p className="mt-2 font-mono text-[11px] text-[#135E46] dark:text-[#34B288]" dir="ltr">
                  {info.androidFolder}
                </p>
                <div className="mt-3 flex flex-wrap items-center justify-between gap-2">
                  <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                    {attached.length > 0
                      ? `مرفق حالياً: ${attached.join('، ')}`
                      : 'لا توجد ملفات مرفقة بعد'}
                  </span>
                  <div className="flex flex-wrap gap-2">
                    {cat === 'adhkar' && (
                      <label className="inline-flex min-h-[38px] cursor-pointer items-center gap-1.5 rounded-lg bg-[#0B3D2E] px-3 py-1.5 text-xs font-medium text-white hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]">
                        <Upload className="h-3.5 w-3.5" />
                        <span>صوت تنبيه الأذكار التلقائي</span>
                        <input
                          type="file"
                          accept="audio/mpeg,audio/mp3,audio/*"
                          className="hidden"
                          onChange={(e) => {
                            const file = e.target.files?.[0];
                            if (file) onAttachAudioFile('adhkar', DHIKR_NOTIFICATION_AUDIO_FILE, file);
                          }}
                        />
                      </label>
                    )}
                    <label className="inline-flex min-h-[38px] cursor-pointer items-center gap-1.5 rounded-lg border border-[#D8CEB8] px-3 py-1.5 text-xs font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]">
                      <Upload className="h-3.5 w-3.5" />
                      <span>تجربة ملف MP3</span>
                      <input
                        type="file"
                        accept="audio/mpeg,audio/mp3,audio/*"
                        className="hidden"
                        onChange={(e) => {
                          const file = e.target.files?.[0];
                          if (file) onAttachAudioFile(cat, file.name, file);
                        }}
                      />
                    </label>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </section>

      {/* Recently Played Audio & Language */}
      <section className="grid gap-6 md:grid-cols-2">
        <div className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
          <h2 className="text-lg font-bold">آخر ما تم تشغيله من الصوتيات</h2>
          {recentAudio.length === 0 ? (
            <p className="mt-2 text-sm text-[#556960] dark:text-[#A9BEB4]">
              لم يتم تشغيل أي ملف صوتي بعد. يمكنك تجربة صوت الأذان من قسم مواقيت الصلاة.
            </p>
          ) : (
            <ul className="mt-3 divide-y divide-[#EFE9DA] text-sm dark:divide-[#1D382E]">
              {recentAudio.slice(0, 5).map((item) => (
                <li key={item.key} className="flex items-center justify-between py-2">
                  <span className="font-medium">{item.title}</span>
                  <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                    {AUDIO_CATEGORY_INFO[item.category].titleAr}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="space-y-3 rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
          <h2 className="text-lg font-bold">خيارات اللغة وتذكير الآيات</h2>
          <div className="flex items-center justify-between">
            <span className="text-sm">لغة الواجهة الأساسية</span>
            <select
              value={settings.language}
              onChange={(e) => onUpdateSettings({ language: e.target.value as 'ar' | 'en' })}
              className="min-h-[40px] rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-xs dark:border-[#234136]"
            >
              <option value="ar" className="dark:bg-[#10231C]">العربية (الافتراضية)</option>
              <option value="en" className="dark:bg-[#10231C]">English (Secondary)</option>
            </select>
          </div>
          <label className="flex min-h-[40px] cursor-pointer items-center justify-between text-sm">
            <span>تضمين آيات قرآنية ضمن التذكير العشوائي</span>
            <input
              type="checkbox"
              checked={settings.includeQuranInRandomReminders}
              onChange={(e) =>
                onUpdateSettings({ includeQuranInRandomReminders: e.target.checked })
              }
              className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
            />
          </label>
        </div>
      </section>

      {/* Backup, Restore & Reset */}
      <section className="rounded-2xl border border-[#E2DAC7] bg-white p-6 dark:border-[#234136] dark:bg-[#10231C]">
        <h2 className="text-lg font-bold">النسخ الاحتياطي واستعادة الضبط</h2>
        {backupFeedback && (
          <p className="mt-2 text-sm font-medium text-[#135E46] dark:text-[#34B288]">
            {backupFeedback}
          </p>
        )}
        <div className="mt-4 flex flex-wrap gap-3">
          <button
            type="button"
            onClick={handleDownloadBackup}
            className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
          >
            <Download className="h-4 w-4" />
            <span>تصدير نسخة احتياطية (JSON)</span>
          </button>

          <label className="inline-flex min-h-[44px] cursor-pointer items-center gap-2 rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]">
            <Upload className="h-4 w-4" />
            <span>استعادة نسخة احتياطية</span>
            <input type="file" accept="application/json" className="hidden" onChange={handleRestoreFile} />
          </label>

          {!confirmReset ? (
            <button
              type="button"
              onClick={() => setConfirmReset(true)}
              className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-red-300 px-4 py-2 text-sm font-medium text-red-700 hover:bg-red-50 dark:border-red-900 dark:text-red-300 dark:hover:bg-red-950/30"
            >
              <RotateCcw className="h-4 w-4" />
              <span>إعادة ضبط الإعدادات</span>
            </button>
          ) : (
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => {
                  setConfirmReset(false);
                  onResetAll();
                }}
                className="min-h-[44px] rounded-xl bg-red-600 px-4 py-2 text-sm font-semibold text-white"
              >
                تأكيد إعادة الضبط
              </button>
              <button
                type="button"
                onClick={() => setConfirmReset(false)}
                className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm dark:border-[#234136]"
              >
                إلغاء
              </button>
            </div>
          )}
        </div>
      </section>
    </div>
  );
};
