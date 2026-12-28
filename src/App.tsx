import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  BookOpen,
  Clock,
  Compass,
  Heart,
  Home,
  Moon,
  Settings,
  ShoppingBag,
  Sparkles,
  Square,
  Sun,
  Trophy,
} from 'lucide-react';
import {
  APP_IDENTITY,
  CREATOR_SUPPORT_DUA,
  DHIKR_NOTIFICATION_AUDIO_FILE,
  SUPPORTED_CITIES,
} from './data/islamicContent';
import {
  DEFAULT_TAP_SOUND_ID,
  SECRET_POINTS_AMOUNT,
  TASBIH_PHRASES,
  getPageCoverSkin,
} from './data/skinsCatalog';
import { CreatorSupportView } from './components/CreatorSupportView';
import { DhikrView } from './components/DhikrView';
import { DuaView } from './components/DuaView';
import { HadithView } from './components/HadithView';
import { HomeView } from './components/HomeView';
import { LockScreenPreviewModal } from './components/LockScreenPreviewModal';
import { MissionsView } from './components/MissionsView';
import { PageCoverFrame } from './components/PageCoverFrame';
import { PrayerView } from './components/PrayerView';
import { QuranView } from './components/QuranView';
import { SettingsView } from './components/SettingsView';
import { SplashScreen } from './components/SplashScreen';
import { StoreSection, StoreView } from './components/StoreView';
import { isWithinActiveWindow } from './data/lockScreenContent';
import { CategoryAudioState, isolatedAudioEngine } from './utils/audioManager';
import { playTasbihTapSound } from './utils/tasbihTapSound';
import {
  DAILY_MISSIONS,
  ENCOURAGING_MESSAGES_AR,
  advanceMissionProgress,
  advanceTasbihTap,
  awardSunnahChallengeBonus,
  equipPageCoverSkin,
  equipTapSound,
  equipTasbihSkin,
  grantSecretPoints,
  normalizeMissionsForDate,
  toggleMissionPaused,
  unlockPageCoverSkin,
  unlockStoreAudioItem,
  unlockTapSound,
  unlockTasbihSkin,
} from './utils/missions';
import {
  calculatePrayerDay,
  computeNextEligibleDhikrTriggerMs,
  getLocalDateIso,
  isDhikrPausedAtEpoch,
  validateQiyamTime,
} from './utils/prayerTimes';
import {
  SUNNAH_CHALLENGE_REWARD_POINTS,
  evaluateSunnahChallengeWindow,
  isSunnahChallengeCompleted,
} from './utils/sunnahChallenge';
import { DEFAULT_SETTINGS, noorStorage } from './utils/storage';
import { postPrayerProgressKey } from './data/postPrayerAdhkar';
import {
  EVENING_ADHKAR_AUDIO_FILE,
  MORNING_ADHKAR_AUDIO_FILE,
  MorningEveningDhikrItem,
  MorningEveningKey,
  morningEveningProgressKey,
} from './data/morningEveningAdhkar';
import {
  AudioCategory,
  AudioStoreItem,
  CityOption,
  DailyStat,
  DhikrItem,
  DuaItem,
  HadithItem,
  MissionsState,
  MorningEveningProgressState,
  NoorAppSettings,
  NoorTab,
  PageCoverSkinDefinition,
  PostPrayerDhikrItem,
  PostPrayerKey,
  PostPrayerProgressState,
  PrayerDaySchedule,
  PrayerId,
  PrayerNotificationMode,
  PrayerSetting,
  QuranBookmark,
  QuranSurah,
  SunnahChallengeState,
  TasbihSkinDefinition,
  TasbihState,
  TasbihTapSoundDefinition,
} from './types/noor';

const BOTTOM_NAV_ITEMS: Array<{
  id: NoorTab;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
}> = [
  { id: 'home', label: 'الرئيسية', icon: Home },
  { id: 'adhkar', label: 'الأذكار', icon: Heart },
  { id: 'dua', label: 'الأدعية', icon: Sparkles },
  { id: 'quran', label: 'القرآن', icon: BookOpen },
  { id: 'prayer', label: 'الصلاة', icon: Clock },
  { id: 'settings', label: 'الإعدادات', icon: Settings },
];

const DESKTOP_NAV_ITEMS: Array<{
  id: NoorTab;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
}> = [
  { id: 'home', label: 'الرئيسية', icon: Home },
  { id: 'adhkar', label: 'الأذكار', icon: Heart },
  { id: 'missions', label: 'مهماتي', icon: Trophy },
  { id: 'store', label: 'المتجر', icon: ShoppingBag },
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
  const [showLockScreenPreview, setShowLockScreenPreview] = useState(false);
  const navDepthRef = useRef(0);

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
  const [missionsState, setMissionsState] = useState<MissionsState>(() =>
    noorStorage.loadMissions()
  );
  const [tasbihState, setTasbihState] = useState<TasbihState>(() => noorStorage.loadTasbih());
  const [postPrayerProgress, setPostPrayerProgress] = useState<PostPrayerProgressState>(() =>
    noorStorage.loadPostPrayerProgress()
  );
  const [morningEveningProgress, setMorningEveningProgress] =
    useState<MorningEveningProgressState>(() => noorStorage.loadMorningEveningProgress());
  const [dhikrSectionMode, setDhikrSectionMode] = useState<
    'general' | 'morning' | 'evening' | 'post_prayer'
  >('general');
  const [selectedPostPrayer, setSelectedPostPrayer] = useState<PostPrayerKey>('fajr');
  const [pendingStoreSection, setPendingStoreSection] = useState<{
    section: StoreSection;
    key: number;
  } | null>(null);
  const [pendingSurahRequest, setPendingSurahRequest] = useState<{
    surahNumber: number;
    key: number;
  } | null>(null);
  const [pendingDuaCategory, setPendingDuaCategory] = useState<{
    category: string;
    key: number;
  } | null>(null);

  const [surahs, setSurahs] = useState<QuranSurah[]>([]);
  const [tafsirs, setTafsirs] = useState<string[]>([]);
  const [hadiths, setHadiths] = useState<HadithItem[]>([]);
  const [didTriggerStartupPerms, setDidTriggerStartupPerms] = useState(false);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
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

  const [challengeClock, setChallengeClock] = useState(() => new Date());

  // Automatic local-day midnight reset check & minute clock for Sunnah fasting window
  useEffect(() => {
    const checkDayRollover = () => {
      const now = new Date();
      setChallengeClock(now);
      const todayIso = getLocalDateIso(now);
      setMissionsState((prev) => {
        if (prev.lastResetDate === todayIso) return prev;
        const normalized = normalizeMissionsForDate(prev, todayIso);
        noorStorage.saveMissions(normalized);
        return normalized;
      });
      setPostPrayerProgress((prev) => {
        if (prev.dateIso === todayIso) return prev;
        const fresh: PostPrayerProgressState = { dateIso: todayIso, countsByPrayerAndId: {} };
        noorStorage.savePostPrayerProgress(fresh);
        return fresh;
      });
      setMorningEveningProgress((prev) => {
        if (prev.dateIso === todayIso) return prev;
        const fresh: MorningEveningProgressState = { dateIso: todayIso, countsByKey: {} };
        noorStorage.saveMorningEveningProgress(fresh);
        return fresh;
      });
    };
    const timer = window.setInterval(checkDayRollover, 60_000);
    return () => window.clearInterval(timer);
  }, []);

  // Load verified offline Quran, Tafsir Muyassar & Hadith JSON datasets bundled in /data/
  useEffect(() => {
    fetch('/data/quran_uthmani.json')
      .then((r) => r.json())
      .then((d) => {
        if (Array.isArray(d?.surahs)) setSurahs(d.surahs);
      })
      .catch(() => {});

    fetch('/data/tafsir_muyassar.json')
      .then((r) => r.json())
      .then((d) => {
        if (Array.isArray(d?.ayahTafsirs)) setTafsirs(d.ayahTafsirs);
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
    const todayIso = getLocalDateIso(today);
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

  const resolveScheduleForDate = useCallback(
    (date: Date): PrayerDaySchedule => {
      return calculatePrayerDay(
        date,
        settings.latitude,
        settings.longitude,
        settings.timeZoneOffsetHours,
        settings.calculationMethodId,
        settings.cityName
      );
    },
    [
      settings.latitude,
      settings.longitude,
      settings.timeZoneOffsetHours,
      settings.calculationMethodId,
      settings.cityName,
    ]
  );

  const sunnahWindow = useMemo(
    () => evaluateSunnahChallengeWindow(challengeClock, todaySchedule, resolveScheduleForDate),
    [challengeClock, todaySchedule, resolveScheduleForDate]
  );

  const [sunnahChallenge, setSunnahChallenge] = useState<SunnahChallengeState>(() =>
    noorStorage.loadSunnahChallenge(sunnahWindow.targetDateIso)
  );

  useEffect(() => {
    setSunnahChallenge((prev) =>
      prev.targetDateIso === sunnahWindow.targetDateIso
        ? prev
        : noorStorage.loadSunnahChallenge(sunnahWindow.targetDateIso)
    );
  }, [sunnahWindow.targetDateIso]);

  // Foreground browser Dhikr & Random Dua Reminder Engine (supports 1..60 min intervals)
  const triggerDhikrReminder = useCallback(
    (ignorePrayerPause = false) => {
      if (settings.dhikrSoundMode === 'disabled') return;
      if (!ignorePrayerPause) {
        const priorityAudioPlaying =
          audioState.isPlaying &&
          (audioState.category === 'adhan' ||
            audioState.fileName === MORNING_ADHKAR_AUDIO_FILE ||
            audioState.fileName === EVENING_ADHKAR_AUDIO_FILE);
        if (priorityAudioPlaying) {
          return;
        }
        if (isDhikrPausedAtEpoch(Date.now(), resolveScheduleForDate)) {
          return;
        }
      }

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
    },
    [
      adhkar,
      duas,
      audioState.isPlaying,
      audioState.category,
      audioState.fileName,
      resolveScheduleForDate,
      settings.dhikrRemindersEnabled,
      settings.dhikrRandomMode,
      settings.dhikrSoundMode,
      settings.lastDhikrIdShown,
      updateSettings,
      showToast,
    ]
  );

  useEffect(() => {
    if (!settings.dhikrRemindersEnabled) return;
    let activeTimeout: number | undefined;
    let cancelled = false;

    const scheduleNextSlot = () => {
      if (cancelled) return;
      const plan = computeNextEligibleDhikrTriggerMs(
        Date.now(),
        settings.dhikrIntervalMinutes,
        resolveScheduleForDate
      );
      const delayMs = Math.max(1000, plan.triggerAtEpochMs - Date.now());
      activeTimeout = window.setTimeout(() => {
        if (cancelled) return;
        const now = new Date();
        const within = isWithinActiveWindow(
          now.getHours(),
          now.getMinutes(),
          settings.dhikrActiveStartHour,
          settings.dhikrActiveStartMinute ?? 0,
          settings.dhikrActiveEndHour,
          settings.dhikrActiveEndMinute ?? 0,
          Boolean(settings.dhikrActive24Hours)
        );
        if (within && !isDhikrPausedAtEpoch(now.getTime(), resolveScheduleForDate)) {
          triggerDhikrReminder(false);
        }
        scheduleNextSlot();
      }, delayMs);
    };

    scheduleNextSlot();
    return () => {
      cancelled = true;
      if (activeTimeout !== undefined) {
        window.clearTimeout(activeTimeout);
      }
    };
  }, [
    settings.dhikrRemindersEnabled,
    settings.dhikrIntervalMinutes,
    settings.dhikrActive24Hours,
    settings.dhikrActiveStartHour,
    settings.dhikrActiveStartMinute,
    settings.dhikrActiveEndHour,
    settings.dhikrActiveEndMinute,
    resolveScheduleForDate,
    triggerDhikrReminder,
  ]);

  // Automatic daily Morning (6:00 AM default) & Evening (6:00 PM default) Adhkar audio playback
  useEffect(() => {
    const checkMorningEveningSchedule = () => {
      const now = new Date();
      const todayIso = getLocalDateIso(now);
      const h = now.getHours();
      const m = now.getMinutes();

      const morningEnabled = settings.morningAdhkarEnabled ?? true;
      const morningH = settings.morningAdhkarHour ?? 6;
      const morningM = settings.morningAdhkarMinute ?? 0;
      if (
        morningEnabled &&
        h === morningH &&
        m === morningM &&
        settings.lastMorningAdhkarPlayedDate !== todayIso
      ) {
        updateSettings({ lastMorningAdhkarPlayedDate: todayIso });
        showToast('حان موعد أذكار الصباح — يُشغَّل التسجيل الصوتي الكامل.');
        if ('Notification' in window && Notification.permission === 'granted') {
          new Notification('أذكار الصباح — نور يومك', {
            body: 'ابدأ يومك بذكر الله وطمأنينة القلب.',
          });
        }
        isolatedAudioEngine.play(
          'adhkar',
          MORNING_ADHKAR_AUDIO_FILE,
          'أذكار الصباح',
          (state) => setAudioState(state)
        );
        return;
      }

      const eveningEnabled = settings.eveningAdhkarEnabled ?? true;
      const eveningH = settings.eveningAdhkarHour ?? 18;
      const eveningM = settings.eveningAdhkarMinute ?? 0;
      if (
        eveningEnabled &&
        h === eveningH &&
        m === eveningM &&
        settings.lastEveningAdhkarPlayedDate !== todayIso
      ) {
        updateSettings({ lastEveningAdhkarPlayedDate: todayIso });
        showToast('حان موعد أذكار المساء — يُشغَّل التسجيل الصوتي الكامل.');
        if ('Notification' in window && Notification.permission === 'granted') {
          new Notification('أذكار المساء — نور يومك', {
            body: 'اختم يومك بحصن المساء وطمأنينة القلب.',
          });
        }
        isolatedAudioEngine.play(
          'adhkar',
          EVENING_ADHKAR_AUDIO_FILE,
          'أذكار المساء',
          (state) => setAudioState(state)
        );
      }
    };

    const timer = window.setInterval(checkMorningEveningSchedule, 30_000);
    return () => window.clearInterval(timer);
  }, [
    settings.morningAdhkarEnabled,
    settings.morningAdhkarHour,
    settings.morningAdhkarMinute,
    settings.eveningAdhkarEnabled,
    settings.eveningAdhkarHour,
    settings.eveningAdhkarMinute,
    settings.lastMorningAdhkarPlayedDate,
    settings.lastEveningAdhkarPlayedDate,
    updateSettings,
    showToast,
  ]);

  const recordDhikrStat = useCallback(() => {
    const todayIso = getLocalDateIso();
    setStats((prev) => {
      const existing = prev.find((s) => s.dateIso === todayIso);
      const next = existing
        ? prev.map((s) => (s.dateIso === todayIso ? { ...s, dhikrCount: s.dhikrCount + 1 } : s))
        : [...prev, { dateIso: todayIso, dhikrCount: 1, quranAyahsRead: 0 }];
      noorStorage.saveStats(next);
      return next;
    });
  }, []);

  const advanceLinkedMission = useCallback(
    (missionId: string) => {
      setMissionsState((prev) => {
        const { nextState, newlyCompletedMission } = advanceMissionProgress(prev, missionId, 1);
        noorStorage.saveMissions(nextState);
        if (newlyCompletedMission) {
          const msg =
            ENCOURAGING_MESSAGES_AR[
              nextState.totalMissionsCompleted % ENCOURAGING_MESSAGES_AR.length
            ];
          showToast(
            `${msg} (+${newlyCompletedMission.rewardPoints} نقطة من "${newlyCompletedMission.titleAr}")`
          );
        }
        return nextState;
      });
    },
    [showToast]
  );

  const handleIncrementDhikr = (id: string) => {
    const existing = adhkar.find((d) => d.id === id);
    const willComplete = existing ? existing.currentCount + 1 === existing.customTarget : false;
    playTasbihTapSound(missionsState.equippedTapSoundId, willComplete);
    setAdhkar((prev) => {
      const next = prev.map((d) =>
        d.id === id
          ? { ...d, currentCount: d.currentCount + 1, totalCompleted: d.totalCompleted + 1 }
          : d
      );
      noorStorage.saveAdhkar(next);
      return next;
    });
    recordDhikrStat();
    const matchingMission = DAILY_MISSIONS.find((m) => m.linkedDhikrId === id);
    if (matchingMission) {
      advanceLinkedMission(matchingMission.id);
    }
  };

  const handleIncrementMission = (missionId: string) => {
    if (missionsState.pausedMissionIds.includes(missionId)) {
      showToast('هذه المهمة متوقفة مؤقتاً، اضغط استئناف للمتابعة.');
      return;
    }
    const def = DAILY_MISSIONS.find((m) => m.id === missionId);
    if (!def) return;
    if (def.kind === 'dhikr') {
      const currentProgress = missionsState.progressByMissionId[missionId] ?? 0;
      playTasbihTapSound(missionsState.equippedTapSoundId, currentProgress + 1 === def.targetCount);
    }
    if (def.linkedDhikrId) {
      setAdhkar((prev) => {
        const next = prev.map((d) =>
          d.id === def.linkedDhikrId
            ? { ...d, currentCount: d.currentCount + 1, totalCompleted: d.totalCompleted + 1 }
            : d
        );
        noorStorage.saveAdhkar(next);
        return next;
      });
      recordDhikrStat();
    }
    advanceLinkedMission(missionId);
  };

  const handleUnlockStoreItem = (item: AudioStoreItem) => {
    setMissionsState((prev) => {
      const result = unlockStoreAudioItem(prev, item);
      noorStorage.saveMissions(result.nextState);
      showToast(result.messageAr);
      return result.nextState;
    });
  };

  const handleUnlockTasbihSkin = (skin: TasbihSkinDefinition) => {
    setMissionsState((prev) => {
      const result = unlockTasbihSkin(prev, skin);
      noorStorage.saveMissions(result.nextState);
      showToast(result.messageAr);
      return result.nextState;
    });
  };

  const handleEquipTasbihSkin = (skinId: string) => {
    setMissionsState((prev) => {
      const next = equipTasbihSkin(prev, skinId);
      noorStorage.saveMissions(next);
      return next;
    });
    showToast('تم تفعيل شكل السبحة.');
  };

  const handleUnlockPageSkin = (skin: PageCoverSkinDefinition) => {
    setMissionsState((prev) => {
      const result = unlockPageCoverSkin(prev, skin);
      noorStorage.saveMissions(result.nextState);
      showToast(result.messageAr);
      return result.nextState;
    });
  };

  const handleEquipPageSkin = (skinId: string) => {
    setMissionsState((prev) => {
      const next = equipPageCoverSkin(prev, skinId);
      noorStorage.saveMissions(next);
      return next;
    });
    showToast('تم تفعيل غلاف الصفحات.');
  };

  const handleUnlockTapSound = (sound: TasbihTapSoundDefinition) => {
    setMissionsState((prev) => {
      const result = unlockTapSound(prev, sound);
      noorStorage.saveMissions(result.nextState);
      showToast(result.messageAr);
      if (result.ok && sound.id !== 'tap_silent') {
        playTasbihTapSound(sound.id, false);
      }
      return result.nextState;
    });
  };

  const handleEquipTapSound = (soundId: string) => {
    setMissionsState((prev) => {
      const next = equipTapSound(prev, soundId);
      noorStorage.saveMissions(next);
      return next;
    });
    if (soundId === 'tap_silent') {
      showToast('تم كتم صوت نقرة التسبيح.');
    } else {
      playTasbihTapSound(soundId, false);
      showToast('تم تفعيل صوت التسبيح.');
    }
  };

  const handleToggleMuteTapSound = () => {
    const current = missionsState.equippedTapSoundId;
    const next = current === 'tap_silent' ? DEFAULT_TAP_SOUND_ID : 'tap_silent';
    handleEquipTapSound(next);
  };

  const handleSecretCodeEntered = useCallback(() => {
    setMissionsState((prev) => {
      const next = grantSecretPoints(prev, SECRET_POINTS_AMOUNT);
      noorStorage.saveMissions(next);
      return next;
    });
    showToast('تمت إضافة ١,٠٠٠,٠٠٠ نقطة إلى رصيدك بنجاح!');
  }, [showToast]);

  const handleTasbihTap = () => {
    const { nextState, completedRoundMode } = advanceTasbihTap(tasbihState);
    playTasbihTapSound(missionsState.equippedTapSoundId, completedRoundMode !== null);
    setTasbihState(nextState);
    noorStorage.saveTasbih(nextState);
    recordDhikrStat();
    const activePhrase = TASBIH_PHRASES.find((p) => p.id === tasbihState.activePhraseId);
    if (activePhrase?.linkedMissionId) {
      advanceLinkedMission(activePhrase.linkedMissionId);
    }
    if (completedRoundMode === 99) {
      showToast('ما شاء الله! أتممت دورة ٩٩ تسبيحة وعاد العداد للصفر.');
    } else if (completedRoundMode === 33) {
      showToast('تقبل الله ذكرك! أتممت ٣٣ تسبيحة وعاد العداد للصفر.');
    }
  };

  const handleChangeTasbihMode = (mode: 33 | 99) => {
    setTasbihState((prev) => {
      const next: TasbihState = {
        ...prev,
        mode,
        currentCount: prev.currentCount >= mode ? prev.currentCount % mode : prev.currentCount,
      };
      noorStorage.saveTasbih(next);
      return next;
    });
  };

  const handleChangeTasbihPhrase = (phraseId: string) => {
    setTasbihState((prev) => {
      const next: TasbihState = { ...prev, activePhraseId: phraseId };
      noorStorage.saveTasbih(next);
      return next;
    });
  };

  const handleResetTasbih = () => {
    setTasbihState((prev) => {
      const next: TasbihState = { ...prev, currentCount: 0 };
      noorStorage.saveTasbih(next);
      return next;
    });
    showToast('تم تصفير عداد السبحة الحالي.');
  };

  const openStoreSection = (section: StoreSection) => {
    setPendingStoreSection({ section, key: Date.now() });
    navigateTab('store');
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

  const requestAllAppPermissions = useCallback(async () => {
    if (typeof Notification !== 'undefined' && Notification.permission === 'default') {
      try {
        await Notification.requestPermission();
      } catch {
        // Ignore browser restriction if blocked
      }
    }
    if (navigator.geolocation && !settings.hasCompletedLocationOnboarding) {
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
          showToast('تم تفعيل أذونات الإشعارات والموقع بنجاح.');
        },
        () => {},
        { enableHighAccuracy: false, timeout: 8000 }
      );
    }
  }, [settings.hasCompletedLocationOnboarding, settings.calculationMethodId, updateSettings, showToast]);

  useEffect(() => {
    if (!showSplash && !didTriggerStartupPerms) {
      setDidTriggerStartupPerms(true);
      void requestAllAppPermissions();
    }
  }, [showSplash, didTriggerStartupPerms, requestAllAppPermissions]);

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

  const pushNavState = useCallback(
    (next: { tab: NoorTab; hadith: boolean; creatorSupport: boolean; lockPreview: boolean }) => {
      if (
        next.tab === activeTab &&
        next.hadith === showHadith &&
        next.creatorSupport === showCreatorSupport &&
        next.lockPreview === showLockScreenPreview
      ) {
        return;
      }
      setActiveTab(next.tab);
      setShowHadith(next.hadith);
      setShowCreatorSupport(next.creatorSupport);
      setShowLockScreenPreview(next.lockPreview);
      if (typeof window !== 'undefined') {
        const nextDepth = navDepthRef.current + 1;
        navDepthRef.current = nextDepth;
        window.history.pushState(
          { noorNav: true, depth: nextDepth, snapshot: next },
          ''
        );
      }
    },
    [activeTab, showHadith, showCreatorSupport, showLockScreenPreview]
  );

  const handleBackNavigation = useCallback(
    (fallback: { tab: NoorTab; hadith: boolean; creatorSupport: boolean; lockPreview: boolean }) => {
      if (typeof window !== 'undefined' && navDepthRef.current > 0) {
        window.history.back();
        return;
      }
      setActiveTab(fallback.tab);
      setShowHadith(fallback.hadith);
      setShowCreatorSupport(fallback.creatorSupport);
      setShowLockScreenPreview(fallback.lockPreview);
    },
    []
  );

  useEffect(() => {
    if (typeof window === 'undefined') return;
    const initialSnapshot = {
      tab: 'home' as NoorTab,
      hadith: false,
      creatorSupport: false,
      lockPreview: false,
    };
    window.history.replaceState(
      { noorNav: true, depth: 0, snapshot: initialSnapshot },
      ''
    );
    navDepthRef.current = 0;

    const onPopState = (event: PopStateEvent) => {
      const state = event.state as {
        noorNav?: boolean;
        depth?: number;
        snapshot?: { tab: NoorTab; hadith: boolean; creatorSupport: boolean; lockPreview: boolean };
      } | null;

      if (state?.noorNav && state.snapshot) {
        navDepthRef.current = state.depth ?? 0;
        setActiveTab(state.snapshot.tab);
        setShowHadith(Boolean(state.snapshot.hadith));
        setShowCreatorSupport(Boolean(state.snapshot.creatorSupport));
        setShowLockScreenPreview(Boolean(state.snapshot.lockPreview));
      } else {
        navDepthRef.current = 0;
        setActiveTab('home');
        setShowHadith(false);
        setShowCreatorSupport(false);
        setShowLockScreenPreview(false);
      }
    };

    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  const navigateTab = (tab: NoorTab) => {
    pushNavState({
      tab,
      hadith: false,
      creatorSupport: false,
      lockPreview: false,
    });
  };

  const handleOpenPostPrayer = (prayer: PostPrayerKey) => {
    setSelectedPostPrayer(prayer);
    setDhikrSectionMode('post_prayer');
    navigateTab('adhkar');
  };

  const handleOpenMorningEveningAdhkar = () => {
    const hour = new Date().getHours();
    setDhikrSectionMode(hour >= 4 && hour <= 15 ? 'morning' : 'evening');
    navigateTab('adhkar');
  };

  const handleOpenSurahFromShortcut = (surahNumber: number) => {
    setPendingSurahRequest({ surahNumber, key: Date.now() });
    navigateTab('quran');
  };

  const handleSurahOpened = useCallback(
    (surahNumber: number, ayahNumber: number) => {
      updateSettings({ lastReadSurah: surahNumber, lastReadAyah: ayahNumber });
      if (!missionsState.awardedMissionIdsToday.includes('mission_quran_daily')) {
        advanceLinkedMission('mission_quran_daily');
      }
    },
    [updateSettings, missionsState.awardedMissionIdsToday, advanceLinkedMission]
  );

  const handleIncrementPostPrayer = (
    prayer: PostPrayerKey,
    item: PostPrayerDhikrItem & { resolvedTarget: number }
  ) => {
    const todayIso = getLocalDateIso();
    const key = postPrayerProgressKey(prayer, item.id);
    const existingBase =
      postPrayerProgress.dateIso === todayIso ? postPrayerProgress.countsByPrayerAndId : {};
    const currentCount = existingBase[key] ?? 0;
    if (currentCount < item.resolvedTarget) {
      playTasbihTapSound(
        missionsState.equippedTapSoundId,
        currentCount + 1 >= item.resolvedTarget
      );
    }
    setPostPrayerProgress((prev) => {
      const base = prev.dateIso === todayIso ? prev.countsByPrayerAndId : {};
      const curr = base[key] ?? 0;
      if (curr >= item.resolvedTarget) return prev;
      const next: PostPrayerProgressState = {
        dateIso: todayIso,
        countsByPrayerAndId: {
          ...base,
          [key]: curr + 1,
        },
      };
      noorStorage.savePostPrayerProgress(next);
      return next;
    });
    recordDhikrStat();
  };

  const handleResetPostPrayer = (prayer: PostPrayerKey) => {
    const todayIso = getLocalDateIso();
    setPostPrayerProgress((prev) => {
      const base = prev.dateIso === todayIso ? prev.countsByPrayerAndId : {};
      const prefix = `${prayer}:`;
      const filtered = Object.fromEntries(
        Object.entries(base).filter(([k]) => !k.startsWith(prefix))
      );
      const next: PostPrayerProgressState = { dateIso: todayIso, countsByPrayerAndId: filtered };
      noorStorage.savePostPrayerProgress(next);
      return next;
    });
    showToast('تم تصفير أذكار هذه الصلاة.');
  };

  const handleIncrementMorningEvening = (
    key: MorningEveningKey,
    item: MorningEveningDhikrItem
  ) => {
    const todayIso = getLocalDateIso();
    const progKey = morningEveningProgressKey(key, item.id);
    const existingBase =
      morningEveningProgress.dateIso === todayIso ? morningEveningProgress.countsByKey : {};
    const currentCount = existingBase[progKey] ?? 0;
    if (currentCount < item.targetCount) {
      playTasbihTapSound(
        missionsState.equippedTapSoundId,
        currentCount + 1 >= item.targetCount
      );
    }
    setMorningEveningProgress((prev) => {
      const base = prev.dateIso === todayIso ? prev.countsByKey : {};
      const curr = base[progKey] ?? 0;
      if (curr >= item.targetCount) return prev;
      const next: MorningEveningProgressState = {
        dateIso: todayIso,
        countsByKey: {
          ...base,
          [progKey]: curr + 1,
        },
      };
      noorStorage.saveMorningEveningProgress(next);
      return next;
    });
    recordDhikrStat();
  };

  const handleResetMorningEvening = (key: MorningEveningKey) => {
    const todayIso = getLocalDateIso();
    setMorningEveningProgress((prev) => {
      const base = prev.dateIso === todayIso ? prev.countsByKey : {};
      const prefix = `${key}:`;
      const filtered = Object.fromEntries(
        Object.entries(base).filter(([k]) => !k.startsWith(prefix))
      );
      const next: MorningEveningProgressState = { dateIso: todayIso, countsByKey: filtered };
      noorStorage.saveMorningEveningProgress(next);
      return next;
    });
    showToast(key === 'morning' ? 'تم تصفير أذكار الصباح.' : 'تم تصفير أذكار المساء.');
  };

  const updateSunnahChallenge = useCallback(
    (updater: (curr: SunnahChallengeState) => SunnahChallengeState) => {
      setSunnahChallenge((prev) => {
        const base =
          prev.targetDateIso === sunnahWindow.targetDateIso
            ? prev
            : noorStorage.loadSunnahChallenge(sunnahWindow.targetDateIso);
        let next = updater(base);
        if (isSunnahChallengeCompleted(next) && !next.rewardAwarded) {
          next = { ...next, rewardAwarded: true };
          setMissionsState((mPrev) => {
            const mNext = awardSunnahChallengeBonus(
              mPrev,
              sunnahWindow.targetDayNameAr,
              sunnahWindow.targetDateIso,
              SUNNAH_CHALLENGE_REWARD_POINTS
            );
            noorStorage.saveMissions(mNext);
            return mNext;
          });
          showToast(
            `ما شاء الله! أتممت تحدي ${sunnahWindow.targetDayNameAr} كاملاً وحصلت على +${SUNNAH_CHALLENGE_REWARD_POINTS} نقطة!`
          );
        }
        noorStorage.saveSunnahChallenge(next);
        return next;
      });
    },
    [sunnahWindow.targetDateIso, sunnahWindow.targetDayNameAr, showToast]
  );

  const handleAcceptSunnahChallenge = () => {
    updateSunnahChallenge((curr) => ({ ...curr, accepted: true }));
    showToast(`بارك الله في همتك! أعانك الله على صيام ${sunnahWindow.targetDayNameAr}.`);
  };

  const handleToggleSunnahPrayer = (prayer: PostPrayerKey) => {
    updateSunnahChallenge((curr) => ({
      ...curr,
      prayersDone: { ...curr.prayersDone, [prayer]: !curr.prayersDone[prayer] },
    }));
  };

  const handleToggleSunnahMorningEvening = () => {
    updateSunnahChallenge((curr) => ({
      ...curr,
      morningEveningAdhkarDone: !curr.morningEveningAdhkarDone,
    }));
  };

  const handleToggleSunnahPostPrayer = () => {
    updateSunnahChallenge((curr) => ({
      ...curr,
      postPrayerAdhkarDone: !curr.postPrayerAdhkarDone,
    }));
  };

  const handleToggleSunnahFasting = () => {
    updateSunnahChallenge((curr) => ({
      ...curr,
      fastingDone: !curr.fastingDone,
    }));
  };

  return (
    <div
      dir="rtl"
      className="min-h-screen bg-[#FBF8F1] text-[#14241E] transition-colors dark:bg-[#081410] dark:text-[#F3EFE6]"
    >
      {showSplash && <SplashScreen onComplete={() => setShowSplash(false)} />}

      {/* Compact Top App Bar with Sun/Moon Theme Toggle */}
      <header className="sticky top-0 z-30 border-b border-[#E2DAC7] bg-[#FBF8F1]/92 backdrop-blur-md dark:border-[#213D32] dark:bg-[#081410]/92">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between gap-3 px-4 sm:px-6">
          <button
            type="button"
            onClick={() => navigateTab('home')}
            className="inline-flex shrink-0 items-center gap-2 font-quran whitespace-nowrap text-xl font-bold text-[#0B3D2E] dark:text-[#34B288]"
          >
            <img
              src="/assets/noor_logo.png"
              alt={APP_IDENTITY.nameAr}
              className="h-8 w-8 object-contain"
            />
            <span>{APP_IDENTITY.nameAr}</span>
          </button>

          <nav className="hidden items-center gap-4 lg:flex">
            {DESKTOP_NAV_ITEMS.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => navigateTab(item.id)}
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

          <div className="flex shrink-0 items-center gap-1.5 sm:gap-2">
            {/* Compact Missions & Points shortcut */}
            <button
              type="button"
              onClick={() => navigateTab('missions')}
              aria-label="مهماتي اليومية"
              className={`inline-flex min-h-[40px] items-center gap-1.5 whitespace-nowrap rounded-xl border px-2.5 py-1.5 text-xs font-semibold transition-colors ${
                !showHadith && !showCreatorSupport && activeTab === 'missions'
                  ? 'border-[#C9A23F] bg-[#0B3D2E] text-[#FBF8F1] dark:bg-[#34B288] dark:text-[#06231A]'
                  : 'border-[#E2DAC7] bg-white text-[#0B3D2E] hover:bg-[#F3EDE0] dark:border-[#213D32] dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]'
              }`}
            >
              <Trophy className="h-3.5 w-3.5 text-[#C9A23F]" />
              <span className="hidden sm:inline">مهماتي</span>
              <span className="tabular-nums">{missionsState.pointsBalance}</span>
            </button>

            <button
              type="button"
              onClick={() => openStoreSection('tasbih_skins')}
              aria-label="المتجر"
              className={`inline-flex min-h-[40px] items-center gap-1.5 whitespace-nowrap rounded-xl border px-2.5 py-1.5 text-xs font-semibold transition-colors ${
                !showHadith && !showCreatorSupport && activeTab === 'store'
                  ? 'border-[#C9A23F] bg-[#0B3D2E] text-[#FBF8F1] dark:bg-[#34B288] dark:text-[#06231A]'
                  : 'border-[#E2DAC7] bg-white text-[#0B3D2E] hover:bg-[#F3EDE0] dark:border-[#213D32] dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]'
              }`}
            >
              <ShoppingBag className="h-3.5 w-3.5 text-[#C9A23F]" />
              <span className="hidden sm:inline">المتجر</span>
            </button>

            <button
              type="button"
              onClick={() =>
                pushNavState({
                  tab: activeTab,
                  hadith: false,
                  creatorSupport: true,
                  lockPreview: false,
                })
              }
              aria-label="دعم صاحب التطبيق"
              className="inline-flex min-h-[40px] items-center gap-1.5 whitespace-nowrap rounded-xl border border-[#C9A23F]/50 bg-white px-2.5 py-1.5 text-xs font-semibold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#C9A23F]/35 dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
            >
              <Heart className="h-3.5 w-3.5 text-[#C9A23F]" />
              <span className="hidden md:inline">دعم الصانع</span>
            </button>

            <button
              type="button"
              onClick={() =>
                pushNavState({
                  tab: activeTab,
                  hadith: true,
                  creatorSupport: false,
                  lockPreview: false,
                })
              }
              aria-label="الحديث الشريف"
              className="inline-flex min-h-[40px] items-center gap-1.5 whitespace-nowrap rounded-xl bg-[#0B3D2E] px-2.5 py-1.5 text-xs font-semibold text-white transition-colors hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
            >
              <Compass className="h-4 w-4" />
              <span className="hidden sm:inline">الحديث</span>
            </button>

            {/* Simple Top Light / Dark Mode Toggle (Sun in light mode, Moon in dark mode) */}
            <button
              type="button"
              onClick={() => updateSettings({ isDarkTheme: !settings.isDarkTheme })}
              aria-label={
                settings.isDarkTheme ? 'التبديل إلى الوضع النهاري' : 'التبديل إلى الوضع الليلي'
              }
              title={settings.isDarkTheme ? 'الوضع الليلي' : 'الوضع النهاري'}
              className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl border border-[#E2DAC7] bg-white text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#213D32] dark:bg-[#10231C] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
            >
              {settings.isDarkTheme ? (
                <Moon className="h-4 w-4 text-[#E2BE62]" />
              ) : (
                <Sun className="h-4 w-4 text-[#C9A23F]" />
              )}
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Workspace wrapped with active Page Cover Skin */}
      <main className="mx-auto max-w-6xl px-3 pt-4 pb-24 sm:px-6 md:pb-12">
        <PageCoverFrame
          skin={getPageCoverSkin(missionsState.equippedPageSkinId)}
          isDarkTheme={settings.isDarkTheme}
          onOpenPageSkins={() => openStoreSection('page_skins')}
        >
        {(!settings.hasCompletedLocationOnboarding ||
          (typeof Notification !== 'undefined' && Notification.permission === 'default')) && (
          <section className="noor-card mb-5 flex flex-wrap items-center justify-between gap-4 border-[#C9A23F]/40 p-5">
            <div>
              <h2 className="text-base font-bold">منح أذونات التطبيق (الإشعارات والموقع)</h2>
              <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
                اسمح بالإشعارات والموقع لحساب مواقيت الصلاة بدقة وتنبيهك للأذان والأذكار دون تتبع مستمر.
              </p>
            </div>
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={() => void requestAllAppPermissions()}
                className="min-h-[44px] rounded-xl bg-[#0B3D2E] px-4 py-2 text-xs font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
              >
                تفعيل كل الأذونات المطلوبة
              </button>
              {!settings.hasCompletedLocationOnboarding && (
                <button
                  type="button"
                  onClick={() => handleSelectCity(SUPPORTED_CITIES[0])}
                  className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-4 py-2 text-xs font-medium dark:border-[#234136]"
                >
                  المتابعة بالقاهرة افتراضياً
                </button>
              )}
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
            onBack={() =>
              handleBackNavigation({
                tab: activeTab,
                hadith: false,
                creatorSupport: false,
                lockPreview: false,
              })
            }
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
            onBack={() =>
              handleBackNavigation({
                tab: activeTab,
                hadith: false,
                creatorSupport: false,
                lockPreview: false,
              })
            }
            onSecretCodeEntered={handleSecretCodeEntered}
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
                missionsState={missionsState}
                audioState={audioState}
                sunnahWindow={sunnahWindow}
                sunnahChallenge={sunnahChallenge}
                onAcceptSunnahChallenge={handleAcceptSunnahChallenge}
                onToggleSunnahPrayer={handleToggleSunnahPrayer}
                onToggleSunnahMorningEvening={handleToggleSunnahMorningEvening}
                onToggleSunnahPostPrayer={handleToggleSunnahPostPrayer}
                onToggleSunnahFasting={handleToggleSunnahFasting}
                onStopAudio={() => isolatedAudioEngine.stop(setAudioState)}
                onPlayDhikrAudio={(d) => handlePlayIsolatedAudio('adhkar', d.audioFileName, d.text)}
                onPlayDuaAudio={(d) => handlePlayIsolatedAudio('dua', d.audioFileName, d.title)}
                onNavigate={navigateTab}
                onOpenPostPrayer={handleOpenPostPrayer}
                onOpenSurah={handleOpenSurahFromShortcut}
                onOpenMorningEveningAdhkar={handleOpenMorningEveningAdhkar}
                onOpenHadith={() =>
                  pushNavState({
                    tab: activeTab,
                    hadith: true,
                    creatorSupport: false,
                    lockPreview: false,
                  })
                }
                onOpenCreatorSupport={() =>
                  pushNavState({
                    tab: activeTab,
                    hadith: false,
                    creatorSupport: true,
                    lockPreview: false,
                  })
                }
              />
            )}

            {activeTab === 'adhkar' && (
              <DhikrView
                adhkar={adhkar}
                settings={settings}
                tasbih={tasbihState}
                missionsState={missionsState}
                dhikrSectionMode={dhikrSectionMode}
                selectedPostPrayer={selectedPostPrayer}
                postPrayerProgress={postPrayerProgress}
                morningEveningProgress={morningEveningProgress}
                audioState={audioState}
                onChangeSectionMode={setDhikrSectionMode}
                onSelectPostPrayer={setSelectedPostPrayer}
                onIncrementPostPrayer={handleIncrementPostPrayer}
                onResetPostPrayer={handleResetPostPrayer}
                onIncrementMorningEvening={handleIncrementMorningEvening}
                onResetMorningEvening={handleResetMorningEvening}
                onPlayMorningEveningAudio={(key) =>
                  handlePlayIsolatedAudio(
                    'adhkar',
                    key === 'morning' ? MORNING_ADHKAR_AUDIO_FILE : EVENING_ADHKAR_AUDIO_FILE,
                    key === 'morning' ? 'أذكار الصباح' : 'أذكار المساء'
                  )
                }
                onStopAudio={() => isolatedAudioEngine.stop(setAudioState)}
                onPlayPostPrayerAudio={(fileName, title) =>
                  handlePlayIsolatedAudio('adhkar', fileName, title)
                }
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
                    const next = prev.map((d) =>
                      d.id === id ? { ...d, customTarget: target } : d
                    );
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
                onOpenMissions={() => navigateTab('missions')}
                onTasbihTap={handleTasbihTap}
                onChangeTasbihMode={handleChangeTasbihMode}
                onChangeTasbihPhrase={handleChangeTasbihPhrase}
                onResetTasbih={handleResetTasbih}
                onEquipTasbihSkin={handleEquipTasbihSkin}
                onOpenTasbihSkinsStore={() => openStoreSection('tasbih_skins')}
                onToggleMuteTapSound={handleToggleMuteTapSound}
                onOpenTapSoundsStore={() => openStoreSection('tap_sounds')}
                onTestReminder={() => {
                  if ('Notification' in window && Notification.permission === 'default') {
                    Notification.requestPermission().finally(() => triggerDhikrReminder(true));
                  } else {
                    triggerDhikrReminder(true);
                  }
                }}
              />
            )}

            {activeTab === 'missions' && (
              <MissionsView
                missionsState={missionsState}
                settings={settings}
                sunnahWindow={sunnahWindow}
                sunnahChallenge={sunnahChallenge}
                onAcceptSunnahChallenge={handleAcceptSunnahChallenge}
                onToggleSunnahPrayer={handleToggleSunnahPrayer}
                onToggleSunnahMorningEvening={handleToggleSunnahMorningEvening}
                onToggleSunnahPostPrayer={handleToggleSunnahPostPrayer}
                onToggleSunnahFasting={handleToggleSunnahFasting}
                onOpenMorningEveningAdhkar={handleOpenMorningEveningAdhkar}
                onOpenPostPrayerAdhkar={handleOpenPostPrayer}
                onIncrementMission={handleIncrementMission}
                onCompleteQuranMission={() => advanceLinkedMission('mission_quran_daily')}
                onTogglePauseMission={(missionId) => {
                  setMissionsState((prev) => {
                    const next = toggleMissionPaused(prev, missionId);
                    noorStorage.saveMissions(next);
                    return next;
                  });
                }}
                onOpenQuran={() => navigateTab('quran')}
                onOpenStore={() => openStoreSection('tasbih_skins')}
              />
            )}

            {activeTab === 'store' && (
              <StoreView
                missionsState={missionsState}
                settings={settings}
                audioState={audioState}
                requestedSection={pendingStoreSection}
                onUnlockStoreItem={handleUnlockStoreItem}
                onUnlockTasbihSkin={handleUnlockTasbihSkin}
                onEquipTasbihSkin={handleEquipTasbihSkin}
                onUnlockPageSkin={handleUnlockPageSkin}
                onEquipPageSkin={handleEquipPageSkin}
                onUnlockTapSound={handleUnlockTapSound}
                onEquipTapSound={handleEquipTapSound}
                onPlayAudio={handlePlayIsolatedAudio}
                onStopAudio={() => isolatedAudioEngine.stop(setAudioState)}
              />
            )}

            {activeTab === 'dua' && (
              <DuaView
                duas={duas}
                settings={settings}
                pendingCategory={pendingDuaCategory}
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
                onSecretCodeEntered={handleSecretCodeEntered}
              />
            )}

            {activeTab === 'quran' && (
              <QuranView
                surahs={surahs}
                tafsirs={tafsirs}
                bookmarks={bookmarks}
                settings={settings}
                equippedPageSkinId={missionsState.equippedPageSkinId}
                pendingSurahRequest={pendingSurahRequest}
                onSurahOpened={handleSurahOpened}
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
                onOpenPageSkins={() => openStoreSection('page_skins')}
                onOpenStore={() => openStoreSection('tasbih_skins')}
                onNavigateTab={navigateTab}
                onToggleTheme={() => updateSettings({ isDarkTheme: !settings.isDarkTheme })}
                onSecretCodeEntered={handleSecretCodeEntered}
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
                onOpenPostPrayerAdhkar={handleOpenPostPrayer}
              />
            )}

            {activeTab === 'settings' && (
              <SettingsView
                settings={settings}
                stats={stats}
                recentAudio={recentAudio}
                onUpdateSettings={updateSettings}
                onResetAll={() => {
                  noorStorage.resetAll();
                  setSettings(DEFAULT_SETTINGS);
                  setAdhkar(noorStorage.loadAdhkar());
                  setDuas(noorStorage.loadDuas());
                  setPrayerSettings(noorStorage.loadPrayerSettings());
                  setBookmarks([]);
                  setHadithFavs([]);
                  setStats([]);
                  setMissionsState(noorStorage.loadMissions());
                  setPostPrayerProgress(noorStorage.loadPostPrayerProgress());
                  setMorningEveningProgress(noorStorage.loadMorningEveningProgress());
                  showToast('تمت استعادة الإعدادات الافتراضية.');
                }}
                onOpenHadith={() =>
                  pushNavState({
                    tab: activeTab,
                    hadith: true,
                    creatorSupport: false,
                    lockPreview: false,
                  })
                }
                onOpenCreatorSupport={() =>
                  pushNavState({
                    tab: activeTab,
                    hadith: false,
                    creatorSupport: true,
                    lockPreview: false,
                  })
                }
                onOpenLockScreenPreview={() =>
                  pushNavState({
                    tab: activeTab,
                    hadith: false,
                    creatorSupport: false,
                    lockPreview: true,
                  })
                }
              />
            )}
          </>
        )}
        </PageCoverFrame>
      </main>

      {/* Redesigned Fixed Bottom Navigation Bar (equal-width, subtle top line indicator, concise Arabic labels) */}
      <nav
        aria-label="التنقل الرئيسي"
        className="fixed bottom-0 left-0 right-0 z-40 grid h-[64px] grid-cols-6 border-t border-[#E2DAC7] bg-[#FBF8F1]/96 backdrop-blur-md lg:hidden dark:border-[#213D32] dark:bg-[#081410]/96"
      >
        {BOTTOM_NAV_ITEMS.map((item) => {
          const Icon = item.icon;
          const active = !showHadith && !showCreatorSupport && activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => navigateTab(item.id)}
              className={`relative flex min-h-[44px] flex-col items-center justify-center gap-1 px-1 transition-colors ${
                active
                  ? 'font-bold text-[#0B3D2E] dark:text-[#34B288]'
                  : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
              }`}
            >
              {active && (
                <span className="absolute top-0 h-0.5 w-7 rounded-full bg-[#C9A23F]" />
              )}
              <Icon className="h-5 w-5" />
              <span className="max-w-full truncate text-[11px] leading-none">{item.label}</span>
            </button>
          );
        })}
      </nav>

      {/* Global Stop Audio / Stop Adhan floating button when playing */}
      {audioState.isPlaying && (
        <div className="fixed bottom-20 left-4 z-50 lg:bottom-6 lg:left-6">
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
        <div className="fixed bottom-20 left-4 right-4 z-50 mx-auto max-w-lg rounded-2xl bg-[#0B3D2E] px-5 py-3.5 text-center text-sm font-medium text-[#FBF8F1] shadow-xl lg:bottom-6 dark:bg-[#34B288] dark:text-[#06231A]">
          {toastMessage}
        </div>
      )}

      <LockScreenPreviewModal
        isOpen={showLockScreenPreview}
        mode={settings.lockScreenContentMode ?? 'both'}
        adhkar={adhkar}
        onClose={() =>
          handleBackNavigation({
            tab: activeTab,
            hadith: showHadith,
            creatorSupport: showCreatorSupport,
            lockPreview: false,
          })
        }
        onShare={handleShare}
      />
    </div>
  );
}
