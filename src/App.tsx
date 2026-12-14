import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { BookOpen, Clock, Compass, Heart, Home, Settings, Sparkles, Square } from 'lucide-react';
import { APP_IDENTITY, CREATOR_SUPPORT_DUA, DHIKR_NOTIFICATION_AUDIO_FILE, SUPPORTED_CITIES } from './data/islamicContent';
import { CreatorSupportView } from './components/CreatorSupportView';
import { DhikrView } from './components/DhikrView';
import { DuaView } from './components/DuaView';
import { HadithView } from './components/HadithView';
import { HomeView } from './components/HomeView';
import { PrayerView } from './components/PrayerView';
import { QuranView } from './components/QuranView';
import { SettingsView } from './components/SettingsView';
import { SplashScreen } from './components/SplashScreen';
import { CategoryAudioState, isolatedAudioEngine } from './utils/audioManager';
import { calculatePrayerDay, validateQiyamTime } from './utils/prayerTimes';
import { DEFAULT_SETTINGS, noorStorage } from './utils/storage';
import {
  AudioCategory,
  CityOption,
  DailyStat,
  DhikrItem,
  DuaItem,
  HadithItem,
  NoorAppSettings,
  NoorTab,
  PrayerDaySchedule,
  PrayerId,
  PrayerNotificationMode,
  PrayerSetting,
  QuranBookmark,
  QuranSurah,
} from './types/noor';

const NAV_ITEMS: Array<{ id: NoorTab; label: string; icon: React.ComponentType<{ className?: string }> }> = [
  { id: 'home', label: 'الرئيسية', icon: Home },
  { id: 'adhkar', label: 'الأذكار', icon: Heart },
  { id: 'dua', label: 'الأدعية', icon: Sparkles },
  { id: 'quran', label: 'القرآن الكريم', icon: BookOpen },
  { id: 'prayer', label: 'مواقيت الصلاة', icon: Clock },
  { id: 'settings', label: 'الإعدادات', icon: Settings },
];

export default function App() {
  const [showSplash, setShowSplash] = useState(true);
  const [activeTab, setActiveTab] = useState<NoorTab>('home');
  const [showHadith, setShowHadith] = useState(false);
  const [showCreatorSupport, setShowCreatorSupport] = useState(false);

  const [settings, setSettings] = useState<NoorAppSettings>(() => noorStorage.loadSettings());
  const [adhkar, setAdhkar] = useState<DhikrItem[]>(() => noorStorage.loadAdhkar());
  const [duas, setDuas] = useState<DuaItem[]>(() => noorStorage.loadDuas());
  const [prayerSettings, setPrayerSettings] = useState<Record<PrayerId, PrayerSetting>>(() =>
    noorStorage.loadPrayerSettings()
  );
  const [bookmarks, setBookmarks] = useState<QuranBookmark[]>(() =>
    noorStorage.loadQuranBookmarks()
  );
  const [hadithFavs, setHadithFavs] = useState<string[]>(() => noorStorage.loadHadithFavs());
  const [stats, setStats] = useState<DailyStat[]>(() => noorStorage.loadStats());
  const [recentAudio, setRecentAudio] = useState(() => noorStorage.loadRecentAudio());

  const [surahs, setSurahs] = useState<QuranSurah[]>([]);
  const [hadiths, setHadiths] = useState<HadithItem[]>([]);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const [audioVersion, setAudioVersion] = useState(0);
  const [audioState, setAudioState] = useState<CategoryAudioState>({
    category: null,
    fileName: '',
    title: '',
    isPlaying: false,
    errorMessage: null,
  });

  // Apply Dark Mode class on <html>
  useEffect(() => {
    const root = document.documentElement;
    if (settings.isDarkTheme) root.classList.add('dark');
    else root.classList.remove('dark');
  }, [settings.isDarkTheme]);

  // Load verified offline Quran & Hadith JSON datasets bundled in /data/
  useEffect(() => {
    fetch('/data/quran_uthmani.json')
      .then((r) => r.json())
      .then((d) => {
        if (Array.isArray(d?.surahs)) setSurahs(d.surahs);
      })
      .catch(() => {});

    fetch('/data/hadiths_verified.json')
      .then((r) => r.json())
      .then((d) => {
        if (Array.isArray(d?.hadiths)) setHadiths(d.hadiths);
      })
      .catch(() => {});
  }, []);

  // Cache 30-day prayer timetable offline whenever location/method updates
  const todaySchedule = useMemo<PrayerDaySchedule>(() => {
    const today = new Date();
    const todayIso = today.toISOString().slice(0, 10);
    const cache = noorStorage.loadPrayerMonthCache();
    const existing = cache[todayIso];
    if (
      existing &&
      existing.calculationMethodId === settings.calculationMethodId &&
      existing.cityName === settings.cityName
    ) {
      return existing;
    }

    const nextCache: Record<string, PrayerDaySchedule> = {};
    for (let i = 0; i < 30; i++) {
      const d = new Date(today.getTime() + i * 86_400_000);
      const day = calculatePrayerDay(
        d,
        settings.latitude,
        settings.longitude,
        settings.timeZoneOffsetHours,
        settings.calculationMethodId,
        settings.cityName
      );
      nextCache[day.dateIso] = day;
    }
    noorStorage.savePrayerMonthCache(nextCache);
    return nextCache[todayIso];
  }, [
    settings.latitude,
    settings.longitude,
    settings.timeZoneOffsetHours,
    settings.calculationMethodId,
    settings.cityName,
  ]);

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
    window.setTimeout(() => {
      setToastMessage((curr) => (curr === msg ? null : curr));
    }, 4500);
  }, []);

  const updateSettings = useCallback((patch: Partial<NoorAppSettings>) => {
    setSettings((prev) => {
      const next = { ...prev, ...patch };
      noorStorage.saveSettings(next);
      return next;
    });
  }, []);

  const handleShare = useCallback(
    (text: string) => {
      if (navigator.share) {
        navigator.share({ text }).catch(() => {});
      } else if (navigator.clipboard) {
        navigator.clipboard.writeText(text).then(() => showToast('تم نسخ النص للمشاركة.'));
      }
    },
    [showToast]
  );

  // Foreground browser Dhikr & Random Dua Reminder Engine (supports 1..60 min intervals)
  const triggerDhikrReminder = useCallback(() => {
    if (settings.dhikrSoundMode === 'disabled') return;

    type ReminderCandidate = {
      id: string;
      text: string;
      category: 'adhkar' | 'dua';
      audioFileName: string;
    };

    const dhikrPool: ReminderCandidate[] = adhkar
      .filter((a) => a.includeInRandomReminder)
      .map((a) => ({
        id: a.id,
        text: a.text,
        category: 'adhkar',
        audioFileName: a.audioFileName,
      }));

    const recordedDuaPool: ReminderCandidate[] = duas
      .filter((d) => isolatedAudioEngine.hasFile('dua', d.audioFileName))
      .map((d) => ({
        id: d.id,
        text: d.text,
        category: 'dua',
        audioFileName: d.audioFileName,
      }));

    const activePool: ReminderCandidate[] =
      dhikrPool.length > 0 || recordedDuaPool.length > 0
        ? [...dhikrPool, ...recordedDuaPool]
        : adhkar.map((a) => ({
            id: a.id,
            text: a.text,
            category: 'adhkar',
            audioFileName: a.audioFileName,
          }));

    if (activePool.length === 0) return;

    let chosen: ReminderCandidate;
    if (activePool.length === 1) {
      chosen = activePool[0];
    } else if (settings.dhikrRandomMode) {
      const candidates = activePool.filter((a) => a.id !== settings.lastDhikrIdShown);
      const list = candidates.length > 0 ? candidates : activePool;
      chosen = list[Math.floor(Math.random() * list.length)];
    } else {
      const idx = activePool.findIndex((a) => a.id === settings.lastDhikrIdShown);
      chosen = activePool[(idx + 1) % activePool.length];
    }

    updateSettings({ lastDhikrIdShown: chosen.id });
    showToast(`تذكير: ${chosen.text}`);

    if (settings.dhikrSoundMode === 'audio') {
      const candidateFile = isolatedAudioEngine.hasFile(chosen.category, chosen.audioFileName)
        ? chosen.audioFileName
        : chosen.category === 'adhkar' &&
          isolatedAudioEngine.hasFile('adhkar', DHIKR_NOTIFICATION_AUDIO_FILE)
        ? DHIKR_NOTIFICATION_AUDIO_FILE
        : '';

      if (candidateFile) {
        isolatedAudioEngine.play(
          chosen.category,
          candidateFile,
          `تذكير: ${chosen.text}`,
          (state) => {
            setAudioState(state);
          }
        );
      }
    }

    if ('Notification' in window && Notification.permission === 'granted') {
      new Notification('نور يومك — اذكر الله', { body: chosen.text });
    }
  }, [
    adhkar,
    duas,
    settings.dhikrRandomMode,
    settings.dhikrSoundMode,
    settings.lastDhikrIdShown,
    updateSettings,
    showToast,
  ]);

  useEffect(() => {
    if (!settings.dhikrRemindersEnabled) return;
    const intervalMs = Math.max(1, Math.min(60, settings.dhikrIntervalMinutes)) * 60_000;
    const timer = window.setInterval(() => {
      const h = new Date().getHours();
      const start = settings.dhikrActiveStartHour;
      const end = settings.dhikrActiveEndHour;
      const within = start === end ? true : start < end ? h >= start && h < end : h >= start || h < end;
      if (within) {
        triggerDhikrReminder();
      }
    }, intervalMs);
    return () => window.clearInterval(timer);
  }, [
    settings.dhikrRemindersEnabled,
    settings.dhikrIntervalMinutes,
    settings.dhikrActiveStartHour,
    settings.dhikrActiveEndHour,
    triggerDhikrReminder,
  ]);

  const handleIncrementDhikr = (id: string) => {
    setAdhkar((prev) => {
      const next = prev.map((d) =>
        d.id === id
          ? { ...d, currentCount: d.currentCount + 1, totalCompleted: d.totalCompleted + 1 }
          : d
      );
      noorStorage.saveAdhkar(next);
      return next;
    });
    const todayIso = new Date().toISOString().slice(0, 10);
    setStats((prev) => {
      const existing = prev.find((s) => s.dateIso === todayIso);
      const next = existing
        ? prev.map((s) => (s.dateIso === todayIso ? { ...s, dhikrCount: s.dhikrCount + 1 } : s))
        : [...prev, { dateIso: todayIso, dhikrCount: 1, quranAyahsRead: 0 }];
      noorStorage.saveStats(next);
      return next;
    });
  };

  const handleSelectCity = (city: CityOption) => {
    const nextSchedule = calculatePrayerDay(
      new Date(),
      city.latitude,
      city.longitude,
      city.timeZoneOffsetHours,
      city.defaultMethod,
      `${city.arabicName}، ${city.countryAr}`
    );
    const qiyamCheck = validateQiyamTime(
      settings.qiyam.hour,
      settings.qiyam.minute,
      nextSchedule.ishaMinutes,
      nextSchedule.fajrMinutes
    );
    updateSettings({
      hasCompletedLocationOnboarding: true,
      cityName: `${city.arabicName}، ${city.countryAr}`,
      latitude: city.latitude,
      longitude: city.longitude,
      timeZoneOffsetHours: city.timeZoneOffsetHours,
      calculationMethodId: city.defaultMethod,
      qiyam: !qiyamCheck.isValid ? { ...settings.qiyam, enabled: false } : settings.qiyam,
    });
    if (settings.qiyam.enabled && !qiyamCheck.isValid) {
      showToast('تم إيقاف منبه قيام الليل لأن الوقت المختار أصبح خارج نطاق العشاء والفجر.');
    } else {
      showToast(`تم تحديث المواقيت لمدينة ${city.arabicName}.`);
    }
  };

  const handleRefreshGps = () => {
    if (!navigator.geolocation) {
      showToast('المتصفح لا يدعم تحديد الموقع، يمكنك اختيار المدينة يدوياً.');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const lat = pos.coords.latitude;
        const lon = pos.coords.longitude;
        const tzOffset = -new Date().getTimezoneOffset() / 60;
        const isEgypt = lat >= 22 && lat <= 31.7 && lon >= 24.7 && lon <= 36.9;
        updateSettings({
          hasCompletedLocationOnboarding: true,
          cityName: isEgypt ? 'موقعي الحالي (مصر)' : 'موقعي الحالي',
          latitude: lat,
          longitude: lon,
          timeZoneOffsetHours: tzOffset,
          calculationMethodId: isEgypt ? 'egyptian' : settings.calculationMethodId,
        });
        showToast('تم تحديث الموقع ومواقيت الصلاة بنجاح.');
      },
      () => {
        showToast('تعذر الوصول للموقع. يمكنك اختيار المدينة يدوياً من القائمة.');
      },
      { enableHighAccuracy: false, timeout: 8000 }
    );
  };

  const handlePlayIsolatedAudio = (category: AudioCategory, fileName: string, title: string) => {
    const ok = isolatedAudioEngine.play(category, fileName, title, (state) => {
      setAudioState(state);
      if (state.errorMessage) showToast(state.errorMessage);
    });
    if (ok) {
      setRecentAudio((prev) => {
        const key = `${category}:${fileName}`;
        const next = [
          { key, category, title, fileName, playedAt: Date.now() },
          ...prev.filter((r) => r.key !== key),
        ].slice(0, 10);
        noorStorage.saveRecentAudio(next);
        return next;
      });
    }
  };

  return (
    <div
      dir="rtl"
      className="min-h-screen bg-[#FBF8F1] text-[#14241E] transition-colors dark:bg-[#081410] dark:text-[#F3EFE6]"
      data-audio-version={audioVersion}
    >
      {showSplash && <SplashScreen onComplete={() => setShowSplash(false)} />}

      {/* Desktop 3-Zone Top Bar */}
      <header className="sticky top-0 z-30 border-b border-[#E2DAC7] bg-[#FBF8F1]/90 backdrop-blur-md dark:border-[#234136] dark:bg-[#081410]/90">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between gap-8 px-4 sm:px-6">
          <button
            type="button"
            onClick={() => {
              setShowHadith(false);
              setShowCreatorSupport(false);
              setActiveTab('home');
            }}
            className="inline-flex items-center gap-2.5 font-quran whitespace-nowrap shrink-0 text-xl font-bold text-[#0B3D2E] dark:text-[#34B288]"
          >
            <img src="/assets/noor_logo.png" alt={APP_IDENTITY.nameAr} className="h-8 w-8 object-contain" />
            <span>{APP_IDENTITY.nameAr}</span>
          </button>

          <nav className="hidden items-center gap-5 md:flex">
            {NAV_ITEMS.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  setShowHadith(false);
                  setShowCreatorSupport(false);
                  setActiveTab(item.id);
                }}
                className={`whitespace-nowrap shrink-0 text-sm font-medium transition-colors ${
                  !showHadith && !showCreatorSupport && activeTab === item.id
                    ? 'text-[#0B3D2E] underline underline-offset-8 decoration-2 dark:text-[#34B288]'
                    : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4] dark:hover:text-[#F3EFE6]'
                }`}
              >
                {item.label}
              </button>
            ))}
          </nav>

          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={() => {
                setShowHadith(false);
                setShowCreatorSupport(true);
              }}
              className="inline-flex min-h-[40px] items-center gap-1.5 whitespace-nowrap shrink-0 rounded-xl border border-[#C9A23F]/60 bg-[#FBF8F1] px-3 py-1.5 text-xs font-semibold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#C9A23F]/40 dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
            >
              <Heart className="h-3.5 w-3.5 text-[#C9A23F]" />
              <span>دعم صاحب التطبيق</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setShowCreatorSupport(false);
                setShowHadith(true);
              }}
              className="inline-flex min-h-[40px] items-center gap-2 whitespace-nowrap shrink-0 rounded-xl bg-[#0B3D2E] px-3.5 py-1.5 text-xs font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
            >
              <Compass className="h-4 w-4" />
              <span>الحديث الشريف</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Workspace */}
      <main className="mx-auto max-w-6xl px-4 pt-6 pb-24 sm:px-6 md:pb-12">
        {!settings.hasCompletedLocationOnboarding && (
          <section className="mb-6 flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#C9A23F]/40 bg-white p-5 dark:border-[#C9A23F]/30 dark:bg-[#10231C]">
            <div>
              <h2 className="text-base font-bold">إعداد الموقع لمواقيت الصلاة الدقيقة</h2>
              <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
                يُستخدم الموقع لمرة واحدة فقط لحساب مواقيت الصلاة وحفظ جدول الشهر محلياً دون تتبع مستمر.
              </p>
            </div>
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={handleRefreshGps}
                className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-4 py-2 text-xs font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
              >
                تحديث الموقع ومواقيت الصلاة
              </button>
              <button
                type="button"
                onClick={() => handleSelectCity(SUPPORTED_CITIES[0])}
                className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-xs font-medium dark:border-[#234136]"
              >
                المتابعة بالقاهرة افتراضياً
              </button>
            </div>
          </section>
        )}

        {showCreatorSupport ? (
          <CreatorSupportView
            settings={settings}
            audioState={audioState}
            onPlayAudio={() =>
              handlePlayIsolatedAudio('dua', CREATOR_SUPPORT_DUA.audioFileName, 'دعاء لصانع التطبيق')
            }
            onStopAudio={() => isolatedAudioEngine.stop(setAudioState)}
            onShare={handleShare}
            onCopy={(text) => {
              if (navigator.clipboard) {
                navigator.clipboard.writeText(text).then(() => showToast('تم نسخ الدعاء بنجاح.'));
              }
            }}
            onUpdateSettings={updateSettings}
            onBack={() => setShowCreatorSupport(false)}
          />
        ) : showHadith ? (
          <HadithView
            hadiths={hadiths}
            favoriteIds={hadithFavs}
            settings={settings}
            onToggleFavorite={(id) => {
              setHadithFavs((prev) => {
                const next = prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id];
                noorStorage.saveHadithFavs(next);
                return next;
              });
            }}
            onShare={handleShare}
            onBack={() => setShowHadith(false)}
          />
        ) : (
          <>
            {activeTab === 'home' && (
              <HomeView
                settings={settings}
                schedule={todaySchedule}
                adhkar={adhkar}
                duas={duas}
                surahs={surahs}
                hadiths={hadiths}
                audioState={audioState}
                onStopAudio={() => isolatedAudioEngine.stop(setAudioState)}
                onPlayDhikrAudio={(d) => handlePlayIsolatedAudio('adhkar', d.audioFileName, d.text)}
                onNavigate={(tab) => setActiveTab(tab)}
                onOpenHadith={() => setShowHadith(true)}
                onOpenCreatorSupport={() => setShowCreatorSupport(true)}
              />
            )}

            {activeTab === 'adhkar' && (
              <DhikrView
                adhkar={adhkar}
                settings={settings}
                onIncrement={handleIncrementDhikr}
                onReset={(id) => {
                  setAdhkar((prev) => {
                    const next = prev.map((d) => (d.id === id ? { ...d, currentCount: 0 } : d));
                    noorStorage.saveAdhkar(next);
                    return next;
                  });
                }}
                onUpdateTarget={(id, target) => {
                  setAdhkar((prev) => {
                    const next = prev.map((d) => (d.id === id ? { ...d, customTarget: target } : d));
                    noorStorage.saveAdhkar(next);
                    return next;
                  });
                }}
                onToggleFavorite={(id) => {
                  setAdhkar((prev) => {
                    const next = prev.map((d) =>
                      d.id === id ? { ...d, isFavorite: !d.isFavorite } : d
                    );
                    noorStorage.saveAdhkar(next);
                    return next;
                  });
                }}
                onToggleInReminder={(id) => {
                  setAdhkar((prev) => {
                    const next = prev.map((d) =>
                      d.id === id
                        ? { ...d, includeInRandomReminder: !d.includeInRandomReminder }
                        : d
                    );
                    noorStorage.saveAdhkar(next);
                    return next;
                  });
                }}
                onPlayAudio={(d) => handlePlayIsolatedAudio('adhkar', d.audioFileName, d.text)}
                onShare={handleShare}
                onUpdateReminderSettings={updateSettings}
                onTestReminder={() => {
                  if ('Notification' in window && Notification.permission === 'default') {
                    Notification.requestPermission().finally(triggerDhikrReminder);
                  } else {
                    triggerDhikrReminder();
                  }
                }}
              />
            )}

            {activeTab === 'dua' && (
              <DuaView
                duas={duas}
                settings={settings}
                onToggleFavorite={(id) => {
                  setDuas((prev) => {
                    const next = prev.map((d) =>
                      d.id === id ? { ...d, isFavorite: !d.isFavorite } : d
                    );
                    noorStorage.saveDuas(next);
                    return next;
                  });
                }}
                onPlayAudio={(d) => handlePlayIsolatedAudio('dua', d.audioFileName, d.title)}
                onShare={handleShare}
              />
            )}

            {activeTab === 'quran' && (
              <QuranView
                surahs={surahs}
                bookmarks={bookmarks}
                settings={settings}
                onToggleBookmark={(surah, ayahNumber, ayahText) => {
                  const id = `${surah.number}:${ayahNumber}`;
                  setBookmarks((prev) => {
                    const exists = prev.some((b) => b.id === id);
                    const next = exists
                      ? prev.filter((b) => b.id !== id)
                      : [
                          {
                            id,
                            surahNumber: surah.number,
                            surahName: surah.name,
                            ayahNumber,
                            ayahText,
                            createdAt: Date.now(),
                          },
                          ...prev,
                        ];
                    noorStorage.saveQuranBookmarks(next);
                    return next;
                  });
                }}
                onPlaySurahAudio={(s) =>
                  handlePlayIsolatedAudio(
                    'quran',
                    `surah_${String(s.number).padStart(3, '0')}.mp3`,
                    s.name
                  )
                }
                onShare={handleShare}
                onUpdateSettings={updateSettings}
              />
            )}

            {activeTab === 'prayer' && (
              <PrayerView
                schedule={todaySchedule}
                settings={settings}
                prayerSettings={prayerSettings}
                audioState={audioState}
                onUpdatePrayerSetting={(prayerId, mode) => {
                  setPrayerSettings((prev) => {
                    const next = {
                      ...prev,
                      [prayerId]: { ...prev[prayerId], mode },
                    };
                    noorStorage.savePrayerSettings(next);
                    return next;
                  });
                }}
                onSelectCity={handleSelectCity}
                onRefreshGpsLocation={handleRefreshGps}
                onUpdateQiyam={(enabled, hour, minute, mode: PrayerNotificationMode) => {
                  updateSettings({
                    qiyam: { ...settings.qiyam, enabled, hour, minute, mode },
                  });
                  showToast(enabled ? 'تم حفظ تذكير قيام الليل.' : 'تم تعطيل تذكير قيام الليل.');
                }}
                onPlayAdhan={(p) =>
                  handlePlayIsolatedAudio('adhan', p.audioFileName, `أذان ${p.arabicName}`)
                }
                onStopAudio={() => isolatedAudioEngine.stop(setAudioState)}
              />
            )}

            {activeTab === 'settings' && (
              <SettingsView
                settings={settings}
                stats={stats}
                recentAudio={recentAudio}
                onUpdateSettings={updateSettings}
                onAttachAudioFile={(cat, fileName, file) => {
                  isolatedAudioEngine.attachUserFile(cat, fileName, file);
                  setAudioVersion((v) => v + 1);
                  showToast(`تم إرفاق الملف ${fileName} في فئة ${cat} للتجربة.`);
                }}
                onExportBackup={noorStorage.exportAllBackup}
                onImportBackup={(raw) => {
                  const ok = noorStorage.importAllBackup(raw);
                  if (ok) {
                    setSettings(noorStorage.loadSettings());
                    setPrayerSettings(noorStorage.loadPrayerSettings());
                    setAdhkar(noorStorage.loadAdhkar());
                    setBookmarks(noorStorage.loadQuranBookmarks());
                    setHadithFavs(noorStorage.loadHadithFavs());
                    setStats(noorStorage.loadStats());
                  }
                  return ok;
                }}
                onResetAll={() => {
                  noorStorage.resetAll();
                  setSettings(DEFAULT_SETTINGS);
                  setAdhkar(noorStorage.loadAdhkar());
                  setDuas(noorStorage.loadDuas());
                  setPrayerSettings(noorStorage.loadPrayerSettings());
                  setBookmarks([]);
                  setHadithFavs([]);
                  setStats([]);
                  showToast('تمت استعادة الإعدادات الافتراضية.');
                }}
                onOpenHadith={() => {
                  setShowCreatorSupport(false);
                  setShowHadith(true);
                }}
                onOpenCreatorSupport={() => {
                  setShowHadith(false);
                  setShowCreatorSupport(true);
                }}
              />
            )}
          </>
        )}
      </main>

      {/* Mobile Fixed Bottom Navigation Bar (<= 15% mobile height budget) */}
      <nav
        aria-label="التنقل الرئيسي"
        className="fixed bottom-0 left-0 right-0 z-40 grid h-16 grid-cols-6 border-t border-[#E2DAC7] bg-[#FBF8F1]/95 backdrop-blur-md md:hidden dark:border-[#234136] dark:bg-[#081410]/95"
      >
        {NAV_ITEMS.map((item) => {
          const Icon = item.icon;
          const active = !showHadith && !showCreatorSupport && activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => {
                setShowHadith(false);
                setShowCreatorSupport(false);
                setActiveTab(item.id);
              }}
              className={`flex min-h-[44px] flex-col items-center justify-center gap-0.5 px-1 ${
                active
                  ? 'text-[#0B3D2E] font-bold dark:text-[#34B288]'
                  : 'text-[#556960] dark:text-[#A9BEB4]'
              }`}
            >
              <Icon className="h-5 w-5" />
              <span className="truncate max-w-full text-[10px]">{item.label}</span>
            </button>
          );
        })}
      </nav>

      {/* Global Stop Audio / Stop Adhan floating pill when playing */}
      {audioState.isPlaying && (
        <div className="fixed bottom-20 left-4 z-50 md:bottom-6 md:left-6">
          <button
            type="button"
            onClick={() => isolatedAudioEngine.stop(setAudioState)}
            className="inline-flex min-h-[48px] items-center gap-2 rounded-2xl bg-red-600 px-5 py-2.5 text-sm font-bold text-white shadow-xl transition-colors hover:bg-red-700"
          >
            <Square className="h-4 w-4" />
            <span>{audioState.category === 'adhan' ? 'إيقاف الأذان' : 'إيقاف الصوت'}</span>
          </button>
        </div>
      )}

      {/* Non-blocking Toast Banner */}
      {toastMessage && (
        <div className="fixed bottom-20 left-4 right-4 z-50 mx-auto max-w-lg rounded-2xl bg-[#0B3D2E] px-5 py-3.5 text-center text-sm font-medium text-[#FBF8F1] shadow-xl md:bottom-6 dark:bg-[#34B288] dark:text-[#06231A]">
          {toastMessage}
        </div>
      )}
    </div>
  );
}
