import React, { useEffect, useState } from 'react';
import { Bell, Heart, Pause, Play, RotateCcw, Share2, Trophy } from 'lucide-react';
import { DHIKR_NOTIFICATION_AUDIO_FILE } from '../data/islamicContent';
import { isolatedAudioEngine } from '../utils/audioManager';
import { DhikrItem, NoorAppSettings, NotificationSoundMode } from '../types/noor';

interface DhikrViewProps {
  adhkar: DhikrItem[];
  settings: NoorAppSettings;
  onIncrement: (id: string) => void;
  onReset: (id: string) => void;
  onUpdateTarget: (id: string, target: number) => void;
  onToggleFavorite: (id: string) => void;
  onToggleInReminder: (id: string) => void;
  onPlayAudio: (item: DhikrItem) => void;
  onShare: (text: string) => void;
  onUpdateReminderSettings: (patch: Partial<NoorAppSettings>) => void;
  onTestReminder: () => void;
  onOpenMissions: () => void;
}

export const DhikrView: React.FC<DhikrViewProps> = ({
  adhkar,
  settings,
  onIncrement,
  onReset,
  onUpdateTarget,
  onToggleFavorite,
  onToggleInReminder,
  onPlayAudio,
  onShare,
  onUpdateReminderSettings,
  onTestReminder,
  onOpenMissions,
}) => {
  const [autoRepeatId, setAutoRepeatId] = useState<string | null>(null);

  useEffect(() => {
    if (!autoRepeatId) return;
    const item = adhkar.find((a) => a.id === autoRepeatId);
    if (!item || item.currentCount >= item.customTarget) {
      setAutoRepeatId(null);
      return;
    }
    const timer = window.setInterval(() => {
      onIncrement(autoRepeatId);
    }, 1800);
    return () => window.clearInterval(timer);
  }, [autoRepeatId, adhkar, onIncrement]);

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div className="flex flex-col gap-1.5">
          <h1 className="text-2xl font-bold sm:text-3xl">مكتبة الأذكار والتسبيح</h1>
          <p className="text-sm text-[#556960] dark:text-[#A9BEB4]">
            الأعداد المقترحة للتنظيم الشخصي ويمكن تعديلها بحرية، وليست أعداداً واجبة شرعاً إلا بما ثبت في السنة.
          </p>
        </div>

        <button
          type="button"
          onClick={onOpenMissions}
          className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#C9A23F]/50 bg-white px-4 py-2 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#C9A23F]/35 dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
        >
          <Trophy className="h-4 w-4 text-[#C9A23F]" />
          <span>مهماتي اليومية ومتجر الأصوات</span>
        </button>
      </header>

      {/* Random Dhikr Reminder Engine */}
      <section className="noor-card p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-bold">محرك التذكير العشوائي بالأذكار</h2>
            <p className="text-sm text-[#556960] dark:text-[#A9BEB4]">
              فاصل مخصص من دقيقة واحدة إلى 60 دقيقة مع ساعات النشاط ومنع التكرار المتتالي.
            </p>
            <p className="mt-1 text-xs font-medium text-[#135E46] dark:text-[#34B288]">
              يتوقف تذكير الأذكار التلقائي قبل كل صلاة مفروضة بدقيقة واحدة ولمدة 5 دقائق ثم يستأنف دون تراكم.
            </p>
          </div>
          <button
            type="button"
            onClick={() =>
              onUpdateReminderSettings({ dhikrRemindersEnabled: !settings.dhikrRemindersEnabled })
            }
            className={`min-h-[44px] rounded-xl px-5 py-2 text-sm font-semibold transition-colors ${
              settings.dhikrRemindersEnabled
                ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                : 'border border-[#D8CEB8] text-[#556960] dark:border-[#234136] dark:text-[#A9BEB4]'
            }`}
          >
            {settings.dhikrRemindersEnabled ? 'التذكير مفعل' : 'التذكير متوقف'}
          </button>
        </div>

        <div className="mt-6 grid gap-5 md:grid-cols-3">
          <div>
            <label className="block text-sm font-medium">
              الفاصل الزمني: كل <span className="tabular-nums font-bold">{settings.dhikrIntervalMinutes}</span> دقيقة
            </label>
            <input
              type="range"
              min={1}
              max={60}
              value={settings.dhikrIntervalMinutes}
              onChange={(e) =>
                onUpdateReminderSettings({
                  dhikrIntervalMinutes: Math.max(1, Math.min(60, Number(e.target.value))),
                })
              }
              className="mt-3 w-full accent-[#0B3D2E] dark:accent-[#34B288]"
            />
            <div className="mt-2 flex flex-wrap gap-1.5">
              {[5, 10, 15, 30, 60].map((m) => (
                <button
                  key={m}
                  type="button"
                  onClick={() => onUpdateReminderSettings({ dhikrIntervalMinutes: m })}
                  className={`min-h-[36px] rounded-lg px-2.5 text-xs font-medium ${
                    settings.dhikrIntervalMinutes === m
                      ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                      : 'bg-[#F3EDE0] text-[#14241E] dark:bg-[#19332A] dark:text-[#F3EFE6]'
                  }`}
                >
                  {m} د
                </button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <label className="block text-sm font-medium">ساعات النشاط (وتجنب ساعات النوم)</label>
            <div className="flex items-center gap-3">
              <div className="flex-1">
                <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">من الساعة</span>
                <select
                  value={settings.dhikrActiveStartHour}
                  onChange={(e) =>
                    onUpdateReminderSettings({ dhikrActiveStartHour: Number(e.target.value) })
                  }
                  className="mt-1 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
                >
                  {Array.from({ length: 24 }, (_, h) => (
                    <option key={h} value={h} className="dark:bg-[#10231C]">
                      {String(h).padStart(2, '0')}:00
                    </option>
                  ))}
                </select>
              </div>
              <div className="flex-1">
                <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">إلى الساعة</span>
                <select
                  value={settings.dhikrActiveEndHour}
                  onChange={(e) =>
                    onUpdateReminderSettings({ dhikrActiveEndHour: Number(e.target.value) })
                  }
                  className="mt-1 min-h-[44px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-sm dark:border-[#234136]"
                >
                  {Array.from({ length: 24 }, (_, h) => (
                    <option key={h} value={h} className="dark:bg-[#10231C]">
                      {String(h).padStart(2, '0')}:00
                    </option>
                  ))}
                </select>
              </div>
            </div>
          </div>

          <div className="flex flex-col justify-between gap-3">
            <div>
              <label className="block text-sm font-medium">نمط الاختيار</label>
              <div className="mt-2 flex rounded-xl bg-[#F3EDE0] p-1 dark:bg-[#19332A]">
                <button
                  type="button"
                  onClick={() => onUpdateReminderSettings({ dhikrRandomMode: true })}
                  className={`min-h-[38px] flex-1 rounded-lg text-xs font-medium transition-colors ${
                    settings.dhikrRandomMode
                      ? 'bg-white text-[#0B3D2E] shadow-sm dark:bg-[#10231C] dark:text-[#F3EFE6]'
                      : 'text-[#556960] dark:text-[#A9BEB4]'
                  }`}
                >
                  عشوائي دون تكرار
                </button>
                <button
                  type="button"
                  onClick={() => onUpdateReminderSettings({ dhikrRandomMode: false })}
                  className={`min-h-[38px] flex-1 rounded-lg text-xs font-medium transition-colors ${
                    !settings.dhikrRandomMode
                      ? 'bg-white text-[#0B3D2E] shadow-sm dark:bg-[#10231C] dark:text-[#F3EFE6]'
                      : 'text-[#556960] dark:text-[#A9BEB4]'
                  }`}
                >
                  متسلسل
                </button>
              </div>
            </div>

            <div className="space-y-2">
              <label className="block text-sm font-medium">حالة صوت التذكير</label>
              <select
                value={settings.dhikrSoundMode}
                onChange={(e) =>
                  onUpdateReminderSettings({
                    dhikrSoundMode: e.target.value as NotificationSoundMode,
                  })
                }
                className="min-h-[42px] w-full rounded-xl border border-[#D8CEB8] bg-transparent px-3 text-xs dark:border-[#234136]"
              >
                <option value="audio" className="dark:bg-[#10231C]">صوت التنبيه التلقائي</option>
                <option value="silent" className="dark:bg-[#10231C]">إشعار صامت</option>
                <option value="disabled" className="dark:bg-[#10231C]">معطل</option>
              </select>
            </div>

            <button
              type="button"
              onClick={onTestReminder}
              className="inline-flex min-h-[44px] items-center justify-center gap-2 rounded-xl border border-[#D8CEB8] px-4 py-2 text-sm font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              <Bell className="h-4 w-4" />
              <span>اختبار إشعار الذكر الآن</span>
            </button>
          </div>
        </div>

        <p className="mt-4 text-xs text-[#556960] dark:text-[#A9BEB4]">
          {(() => {
            const dhikrAudioCount = isolatedAudioEngine.listAttachedFiles('adhkar').length;
            const duaAudioCount = isolatedAudioEngine.listAttachedFiles('dua').length;
            const totalReady = dhikrAudioCount + duaAudioCount;
            if (totalReady > 0) {
              return `الصوتيات الجاهزة للتشغيل التلقائي عند التذكير: ${dhikrAudioCount} أذكار و${duaAudioCount} أدعية (تعمل تلقائياً كل ${settings.dhikrIntervalMinutes} دقيقة خلال ساعات النشاط).`;
            }
            return `صوت تنبيه الأذكار التلقائي (${DHIKR_NOTIFICATION_AUDIO_FILE}) غير مرفق بعد في مجلد الأذكار.`;
          })()}
        </p>
      </section>

      {/* Dhikr Cards Grid */}
      <section className="grid gap-5 md:grid-cols-2">
        {adhkar.map((item) => {
          const pct = Math.min(100, Math.round((item.currentCount / Math.max(1, item.customTarget)) * 100));
          const hasAudio = isolatedAudioEngine.hasFile('adhkar', item.audioFileName);
          const isAutoRepeating = autoRepeatId === item.id;

          return (
            <article
              key={item.id}
              className="noor-card flex flex-col justify-between p-6"
            >
              <div>
                <div className="flex items-center justify-between gap-3">
                  <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                    {item.category}
                  </p>
                  <div className="flex items-center gap-1">
                    <button
                      type="button"
                      onClick={() => onToggleFavorite(item.id)}
                      aria-label="تفضيل الذكر"
                      className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl transition-colors hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                    >
                      <Heart
                        className={`h-4 w-4 ${
                          item.isFavorite ? 'fill-[#C9A23F] text-[#C9A23F]' : 'text-[#556960] dark:text-[#A9BEB4]'
                        }`}
                      />
                    </button>
                    <button
                      type="button"
                      onClick={() => onShare(`${item.text}\n— ${item.source}\nتطبيق نور يومك`)}
                      aria-label="مشاركة الذكر"
                      className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl transition-colors hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                    >
                      <Share2 className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
                    </button>
                  </div>
                </div>

                <p
                  className="font-quran mt-3 leading-relaxed"
                  style={{ fontSize: `${1.45 * settings.arabicFontScale}rem` }}
                >
                  {item.text}
                </p>
                <p className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">{item.source}</p>
              </div>

              <div className="mt-5 space-y-4">
                <div className="h-2 w-full overflow-hidden rounded-full bg-[#EFE9DA] dark:bg-[#19332A]">
                  <div
                    className="h-full bg-[#0B3D2E] transition-all duration-150 dark:bg-[#34B288]"
                    style={{ width: `${pct}%` }}
                  />
                </div>

                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div className="flex items-center gap-2 text-sm">
                    <span className="tabular-nums font-bold">
                      {item.currentCount} / {item.customTarget}
                    </span>
                    <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">· الهدف:</span>
                    <input
                      type="number"
                      min={1}
                      max={10000}
                      value={item.customTarget}
                      onChange={(e) => onUpdateTarget(item.id, Math.max(1, Number(e.target.value)))}
                      className="tabular-nums w-16 rounded-lg border border-[#D8CEB8] bg-transparent px-2 py-1 text-center text-xs dark:border-[#234136]"
                    />
                  </div>

                  <label className="inline-flex cursor-pointer items-center gap-2 text-xs text-[#556960] dark:text-[#A9BEB4]">
                    <input
                      type="checkbox"
                      checked={item.includeInRandomReminder}
                      onChange={() => onToggleInReminder(item.id)}
                      className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
                    />
                    <span>في التذكير العشوائي</span>
                  </label>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    onClick={() => onIncrement(item.id)}
                    className="min-h-[44px] flex-1 rounded-xl bg-[#0B3D2E] px-4 py-2 text-sm font-semibold text-white transition-transform active:scale-[0.98] dark:bg-[#34B288] dark:text-[#06231A]"
                  >
                    تسبيح (+1)
                  </button>
                  <button
                    type="button"
                    onClick={() => setAutoRepeatId(isAutoRepeating ? null : item.id)}
                    className="inline-flex min-h-[44px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3 py-2 text-xs font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                  >
                    {isAutoRepeating ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
                    <span>{isAutoRepeating ? 'إيقاف التكرار' : 'تكرار تلقائي'}</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => onReset(item.id)}
                    aria-label="تصفير العداد"
                    className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[#D8CEB8] transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                  >
                    <RotateCcw className="h-4 w-4" />
                  </button>
                  {hasAudio && (
                    <button
                      type="button"
                      onClick={() => onPlayAudio(item)}
                      className="inline-flex min-h-[44px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-3 py-2 text-xs font-medium transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                    >
                      <Play className="h-4 w-4" />
                      <span>استماع</span>
                    </button>
                  )}
                </div>
              </div>
            </article>
          );
        })}
      </section>
    </div>
  );
};
