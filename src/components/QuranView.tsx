import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  Bookmark,
  BookOpen,
  ChevronLeft,
  ChevronRight,
  Clock,
  Heart,
  Home,
  Moon,
  Palette,
  Play,
  Search,
  Settings,
  Share2,
  ShoppingBag,
  Sparkles,
  Sun,
  X,
} from 'lucide-react';
import { QURAN_DISCOVERY_TOPICS } from '../data/islamicContent';
import { SECRET_POINTS_CODE, getPageCoverSkin } from '../data/skinsCatalog';
import {
  matchesPreparedArabic,
  prepareArabicQuery,
  prepareArabicTarget,
} from '../utils/arabicSearch';
import { isolatedAudioEngine } from '../utils/audioManager';
import { NoorAppSettings, NoorTab, QuranAyah, QuranBookmark, QuranSurah } from '../types/noor';
import { MushafOrnamentCorners } from './PageCoverFrame';

interface QuranViewProps {
  surahs: QuranSurah[];
  tafsirs?: string[];
  bookmarks: QuranBookmark[];
  settings: NoorAppSettings;
  equippedPageSkinId?: string;
  pendingSurahRequest?: { surahNumber: number; key: number } | null;
  onSurahOpened: (surahNumber: number, ayahNumber: number) => void;
  onToggleBookmark: (surah: QuranSurah, ayahNumber: number, ayahText: string) => void;
  onPlaySurahAudio: (surah: QuranSurah) => void;
  onShare: (text: string) => void;
  onUpdateSettings: (patch: Partial<NoorAppSettings>) => void;
  onOpenPageSkins?: () => void;
  onOpenStore?: () => void;
  onNavigateTab?: (tab: NoorTab) => void;
  onToggleTheme?: () => void;
  onSecretCodeEntered?: () => void;
}

function toArabicDigits(num: number): string {
  return String(num).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)]);
}

interface GlobalMushafSlide {
  surah: QuranSurah;
  pageNumber: number;
  juzNumber: number;
  ayahs: QuranAyah[];
  pageInSurah: number;
  totalPagesInSurah: number;
  startsSurah: boolean;
}

const READER_NAV_ITEMS: Array<{
  id: NoorTab;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
}> = [
  { id: 'home', label: 'الرئيسية', icon: Home },
  { id: 'adhkar', label: 'الأذكار', icon: Heart },
  { id: 'dua', label: 'الأدعية', icon: Sparkles },
  { id: 'quran', label: 'القرآن', icon: BookOpen },
  { id: 'prayer', label: 'الصلاة', icon: Clock },
  { id: 'store', label: 'المتجر', icon: ShoppingBag },
  { id: 'settings', label: 'الإعدادات', icon: Settings },
];

export const QuranView: React.FC<QuranViewProps> = ({
  surahs,
  tafsirs = [],
  bookmarks,
  settings,
  equippedPageSkinId,
  pendingSurahRequest,
  onSurahOpened,
  onToggleBookmark,
  onPlaySurahAudio,
  onShare,
  onUpdateSettings,
  onOpenPageSkins,
  onOpenStore,
  onNavigateTab,
  onToggleTheme,
  onSecretCodeEntered,
}) => {
  const activePageSkin = useMemo(() => getPageCoverSkin(equippedPageSkinId), [equippedPageSkinId]);

  const allSlides = useMemo<GlobalMushafSlide[]>(() => {
    const slides: GlobalMushafSlide[] = [];
    for (const surah of surahs) {
      const groups: Array<{ pageNumber: number; juzNumber: number; ayahs: QuranAyah[] }> = [];
      for (const ayah of surah.ayahs) {
        const last = groups[groups.length - 1];
        if (last && last.pageNumber === ayah.p) {
          last.ayahs.push(ayah);
        } else {
          groups.push({ pageNumber: ayah.p, juzNumber: ayah.j, ayahs: [ayah] });
        }
      }
      groups.forEach((g, idx) => {
        slides.push({
          surah,
          pageNumber: g.pageNumber,
          juzNumber: g.juzNumber,
          ayahs: g.ayahs,
          pageInSurah: idx + 1,
          totalPagesInSurah: groups.length,
          startsSurah: idx === 0,
        });
      });
    }
    return slides;
  }, [surahs]);

  const [activeSlideIndex, setActiveSlideIndex] = useState<number | null>(null);
  const [selectedAyah, setSelectedAyah] = useState<QuranAyah | null>(null);
  const [selectedTopicId, setSelectedTopicId] = useState<string>('all');
  const [query, setQuery] = useState('');
  const [mushafSepia, setMushafSepia] = useState(true);
  const [topBarVisible, setTopBarVisible] = useState(false);
  const [bottomBarVisible, setBottomBarVisible] = useState(false);

  const topTimerRef = useRef<number | null>(null);
  const bottomTimerRef = useRef<number | null>(null);
  const gestureStartRef = useRef<{ x: number; y: number; time: number } | null>(null);

  const revealTopBar = useCallback(() => {
    setTopBarVisible(true);
    if (topTimerRef.current !== null) {
      window.clearTimeout(topTimerRef.current);
    }
    topTimerRef.current = window.setTimeout(() => {
      setTopBarVisible(false);
      topTimerRef.current = null;
    }, 2000);
  }, []);

  const revealBottomBar = useCallback(() => {
    setBottomBarVisible(true);
    if (bottomTimerRef.current !== null) {
      window.clearTimeout(bottomTimerRef.current);
    }
    bottomTimerRef.current = window.setTimeout(() => {
      setBottomBarVisible(false);
      bottomTimerRef.current = null;
    }, 2000);
  }, []);

  useEffect(() => {
    return () => {
      if (topTimerRef.current !== null) window.clearTimeout(topTimerRef.current);
      if (bottomTimerRef.current !== null) window.clearTimeout(bottomTimerRef.current);
    };
  }, []);

  const openSurah = useCallback(
    (surahNumber: number, ayahNumber: number = 1) => {
      const idx = allSlides.findIndex(
        (s) => s.surah.number === surahNumber && s.ayahs.some((a) => a.n === ayahNumber)
      );
      const fallbackIdx =
        idx >= 0 ? idx : allSlides.findIndex((s) => s.surah.number === surahNumber);
      setActiveSlideIndex(Math.max(0, fallbackIdx));
      setSelectedAyah(null);
      setTopBarVisible(false);
      setBottomBarVisible(false);
      onSurahOpened(surahNumber, ayahNumber);
    },
    [allSlides, onSurahOpened]
  );

  const lastHandledRequestKeyRef = useRef<number | null>(null);

  useEffect(() => {
    if (
      pendingSurahRequest &&
      pendingSurahRequest.surahNumber > 0 &&
      pendingSurahRequest.key !== lastHandledRequestKeyRef.current &&
      allSlides.length > 0
    ) {
      lastHandledRequestKeyRef.current = pendingSurahRequest.key;
      openSurah(pendingSurahRequest.surahNumber, 1);
    }
  }, [pendingSurahRequest, allSlides.length, openSurah]);

  const goToSlide = useCallback(
    (nextIndex: number) => {
      if (allSlides.length === 0) return;
      const clamped = Math.min(Math.max(0, nextIndex), allSlides.length - 1);
      setActiveSlideIndex(clamped);
      setSelectedAyah(null);
      const slide = allSlides[clamped];
      if (slide) {
        onSurahOpened(slide.surah.number, slide.ayahs[0]?.n ?? 1);
      }
    },
    [allSlides, onSurahOpened]
  );

  const readerHistoryPushedRef = useRef(false);

  useEffect(() => {
    if (typeof window === 'undefined') return;
    if (activeSlideIndex !== null && !readerHistoryPushedRef.current) {
      const currentState = (window.history.state ?? {}) as Record<string, unknown>;
      window.history.pushState(
        {
          ...currentState,
          noorNav: true,
          snapshot: currentState.snapshot ?? {
            tab: 'quran',
            hadith: false,
            creatorSupport: false,
            lockPreview: false,
          },
          noorQuranReader: true,
        },
        ''
      );
      readerHistoryPushedRef.current = true;
    } else if (activeSlideIndex === null && readerHistoryPushedRef.current) {
      readerHistoryPushedRef.current = false;
      if ((window.history.state as { noorQuranReader?: boolean } | null)?.noorQuranReader) {
        window.history.back();
      }
    }
  }, [activeSlideIndex]);

  useEffect(() => {
    if (typeof window === 'undefined') return;
    const onPopState = (event: PopStateEvent) => {
      const state = event.state as { noorQuranReader?: boolean } | null;
      if (!state?.noorQuranReader && readerHistoryPushedRef.current) {
        readerHistoryPushedRef.current = false;
        setActiveSlideIndex(null);
        setSelectedAyah(null);
      }
    };
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  useEffect(() => {
    if (activeSlideIndex === null) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'ArrowLeft') {
        e.preventDefault();
        goToSlide(activeSlideIndex + 1);
      } else if (e.key === 'ArrowRight') {
        e.preventDefault();
        goToSlide(activeSlideIndex - 1);
      } else if (e.key === 'Escape') {
        setActiveSlideIndex(null);
        setSelectedAyah(null);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [activeSlideIndex, goToSlide]);

  const activeSlide =
    activeSlideIndex !== null && allSlides.length > 0
      ? allSlides[Math.min(Math.max(0, activeSlideIndex), allSlides.length - 1)]
      : null;

  const handleSelectAyahForTafsir = (ayah: QuranAyah) => {
    if (!activeSlide) return;
    setSelectedAyah(ayah);
    onSurahOpened(activeSlide.surah.number, ayah.n);
  };

  const lastReadSurahObj = useMemo(
    () => surahs.find((s) => s.number === (settings.lastReadSurah || 1)) ?? surahs[0] ?? null,
    [surahs, settings.lastReadSurah]
  );

  const indexedSurahs = useMemo(
    () =>
      surahs.map((s) => ({
        surah: s,
        nameTarget: prepareArabicTarget(s.name),
        ayahTargets: s.ayahs.map((a) => ({ ayah: a, target: prepareArabicTarget(a.t) })),
      })),
    [surahs]
  );

  const preparedQuery = useMemo(() => prepareArabicQuery(query), [query]);

  const verseSearchMatches = useMemo(() => {
    if (!preparedQuery.stripped || preparedQuery.stripped.length < 2) return [];
    const hits: Array<{ surah: QuranSurah; n: number; t: string }> = [];
    for (const item of indexedSurahs) {
      for (const a of item.ayahTargets) {
        if (matchesPreparedArabic(a.target, preparedQuery)) {
          hits.push({ surah: item.surah, n: a.ayah.n, t: a.ayah.t });
          if (hits.length >= 40) return hits;
        }
      }
    }
    return hits;
  }, [indexedSurahs, preparedQuery]);

  const filteredSurahs = useMemo(() => {
    const rawTrimmed = query.trim().toLowerCase();
    if (!rawTrimmed) return surahs;
    return indexedSurahs
      .filter(
        ({ surah: s, nameTarget }) =>
          matchesPreparedArabic(nameTarget, preparedQuery) ||
          s.englishName.toLowerCase().includes(rawTrimmed) ||
          String(s.number) === rawTrimmed
      )
      .map((item) => item.surah);
  }, [surahs, indexedSurahs, preparedQuery, query]);

  if (activeSlide && activeSlideIndex !== null) {
    const activeSurah = activeSlide.surah;
    const fileName = `surah_${String(activeSurah.number).padStart(3, '0')}.mp3`;
    const hasAudio = isolatedAudioEngine.hasFile('quran', fileName);

    const selectedAyahIndex = selectedAyah
      ? activeSurah.ayahs.findIndex((a) => a.g === selectedAyah.g)
      : -1;
    const prevAyah = selectedAyahIndex > 0 ? activeSurah.ayahs[selectedAyahIndex - 1] : null;
    const nextAyah =
      selectedAyahIndex >= 0 && selectedAyahIndex < activeSurah.ayahs.length - 1
        ? activeSurah.ayahs[selectedAyahIndex + 1]
        : null;
    const selectedTafsir =
      selectedAyah && tafsirs.length >= selectedAyah.g ? tafsirs[selectedAyah.g - 1] : '';

    const handleSwipeStart = (x: number, y: number) => {
      gestureStartRef.current = { x, y, time: Date.now() };
    };

    const handleSwipeEnd = (x: number, y: number) => {
      const start = gestureStartRef.current;
      gestureStartRef.current = null;
      if (!start) return;
      const dx = x - start.x;
      const dy = y - start.y;
      const absDx = Math.abs(dx);
      const absDy = Math.abs(dy);
      const viewportH = window.innerHeight || 800;

      // Top pull-down gesture reveals top toolbar (auto-hides after 2 seconds)
      if (start.y <= Math.max(110, viewportH * 0.22) && dy > 28 && absDy > absDx * 1.1) {
        revealTopBar();
        return;
      }
      // Bottom pull-up gesture reveals bottom navigation icons (auto-hides after 2 seconds)
      if (start.y >= viewportH - Math.max(110, viewportH * 0.22) && dy < -28 && absDy > absDx * 1.1) {
        revealBottomBar();
        return;
      }

      // Horizontal swipe flips pages across all 114 Surahs seamlessly
      if (absDx > 48 && absDx > absDy * 1.25) {
        if (dx > 0) {
          goToSlide(activeSlideIndex + 1);
        } else {
          goToSlide(activeSlideIndex - 1);
        }
      }
    };

    return (
      <div
        dir="rtl"
        style={
          mushafSepia
            ? {
                backgroundColor: settings.isDarkTheme
                  ? activePageSkin.mushafPaperDark
                  : activePageSkin.mushafPaperLight,
                borderColor: settings.isDarkTheme
                  ? activePageSkin.borderDark
                  : activePageSkin.borderLight,
              }
            : undefined
        }
        onTouchStart={(e) => {
          const touch = e.changedTouches[0];
          if (touch) handleSwipeStart(touch.clientX, touch.clientY);
        }}
        onTouchEnd={(e) => {
          const touch = e.changedTouches[0];
          if (touch) handleSwipeEnd(touch.clientX, touch.clientY);
        }}
        onPointerDown={(e) => {
          if (e.pointerType === 'mouse') handleSwipeStart(e.clientX, e.clientY);
        }}
        onPointerUp={(e) => {
          if (e.pointerType === 'mouse') handleSwipeEnd(e.clientX, e.clientY);
        }}
        className={`fixed inset-0 z-50 flex h-[100dvh] w-screen flex-col overflow-hidden ${
          mushafSepia
            ? 'text-[#1F170B] dark:text-[#F2E6CC]'
            : 'bg-white text-[#14241E] dark:bg-[#10231C] dark:text-[#F3EFE6]'
        }`}
      >
        <MushafOrnamentCorners skin={activePageSkin} isDarkTheme={settings.isDarkTheme} />

        {/* Subtle Top & Bottom Pull Handles */}
        <button
          type="button"
          onClick={revealTopBar}
          aria-label="اسحب من الأعلى لإظهار شريط الأدوات"
          className="absolute top-1.5 left-1/2 z-30 -translate-x-1/2 rounded-full bg-[#C9A23F]/45 px-6 py-1 opacity-75 transition-opacity hover:opacity-100"
        />
        <button
          type="button"
          onClick={revealBottomBar}
          aria-label="اسحب من الأسفل لإظهار أيقونات التنقل"
          className="absolute bottom-1.5 left-1/2 z-30 -translate-x-1/2 rounded-full bg-[#C9A23F]/45 px-6 py-1 opacity-75 transition-opacity hover:opacity-100"
        />

        {/* Auto-Hiding Top Toolbar (2s timeout) */}
        <div
          className={`fixed inset-x-0 top-0 z-40 border-b border-[#C9A23F]/35 bg-[#FBF8F1]/96 px-3 py-2.5 shadow-lg backdrop-blur-md transition-all duration-200 dark:border-[#244237] dark:bg-[#0B1C16]/96 ${
            topBarVisible ? 'translate-y-0 opacity-100' : '-translate-y-full opacity-0 pointer-events-none'
          }`}
        >
          <div className="mx-auto flex max-w-5xl items-center justify-between gap-2">
            <div className="flex items-center gap-2.5">
              <button
                type="button"
                onClick={() => {
                  setActiveSlideIndex(null);
                  setSelectedAyah(null);
                }}
                aria-label="العودة لقائمة السور"
                className="flex h-10 w-10 items-center justify-center rounded-xl border border-[#D8CEB8] hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              >
                <ArrowRight className="h-5 w-5" />
              </button>
              <div>
                <h1 className="font-quran text-lg font-bold leading-tight">{activeSurah.name}</h1>
                <p className="text-[11px] text-[#556960] dark:text-[#A9BEB4]">
                  صفحة {toArabicDigits(activeSlide.pageNumber)} · الجزء {toArabicDigits(activeSlide.juzNumber)}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-1.5">
              {hasAudio && (
                <button
                  type="button"
                  onClick={() => {
                    revealTopBar();
                    onPlaySurahAudio(activeSurah);
                  }}
                  aria-label="تشغيل التلاوة"
                  className="inline-flex h-10 items-center gap-1 rounded-xl bg-[#0B3D2E] px-3 text-xs font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
                >
                  <Play className="h-4 w-4" />
                  <span className="hidden sm:inline">تلاوة</span>
                </button>
              )}
              <button
                type="button"
                onClick={() => {
                  revealTopBar();
                  setMushafSepia((v) => !v);
                }}
                className="h-10 rounded-xl border border-[#D8CEB8] px-2.5 text-xs font-semibold dark:border-[#234136]"
              >
                {mushafSepia ? 'خلفية بيضاء' : 'ورق المصحف'}
              </button>
              {onOpenPageSkins && (
                <button
                  type="button"
                  onClick={() => {
                    setActiveSlideIndex(null);
                    onOpenPageSkins();
                  }}
                  aria-label="أغلفة الصفحات"
                  className="flex h-10 w-10 items-center justify-center rounded-xl border border-[#C9A23F]/50 text-[#8A6A18] dark:text-[#E2BE62]"
                >
                  <Palette className="h-4 w-4" />
                </button>
              )}
              {onOpenStore && (
                <button
                  type="button"
                  onClick={() => {
                    setActiveSlideIndex(null);
                    onOpenStore();
                  }}
                  aria-label="المتجر"
                  className="flex h-10 w-10 items-center justify-center rounded-xl border border-[#D8CEB8] text-[#0B3D2E] dark:border-[#234136] dark:text-[#34B288]"
                >
                  <ShoppingBag className="h-4 w-4" />
                </button>
              )}
              {onToggleTheme && (
                <button
                  type="button"
                  onClick={() => {
                    revealTopBar();
                    onToggleTheme();
                  }}
                  aria-label="تبديل السمة"
                  className="flex h-10 w-10 items-center justify-center rounded-xl border border-[#D8CEB8] dark:border-[#234136]"
                >
                  {settings.isDarkTheme ? (
                    <Moon className="h-4 w-4 text-[#E2BE62]" />
                  ) : (
                    <Sun className="h-4 w-4 text-[#C9A23F]" />
                  )}
                </button>
              )}
            </div>
          </div>
        </div>

        {/* Full-Screen Flowing Mushaf Page Body */}
        <div className="relative z-20 mx-auto flex h-full w-full max-w-4xl flex-1 flex-col justify-between overflow-y-auto px-6 py-6 sm:px-10 sm:py-8">
          <div className="space-y-4">
            <div className="flex items-center justify-between border-b border-[#C9A23F]/30 pb-2 text-xs font-bold text-[#8A6A18] dark:text-[#E2BE62]">
              <span>الجزء {toArabicDigits(activeSlide.juzNumber)}</span>
              <span className="font-quran text-sm">{activeSurah.name}</span>
              <span>صفحة {toArabicDigits(activeSlide.pageNumber)}</span>
            </div>

            {activeSlide.startsSurah && (
              <div className="space-y-2.5 text-center">
                <div className="mx-auto max-w-md rounded-2xl border border-[#C9A23F]/50 bg-[#C9A23F]/10 px-4 py-1.5">
                  <p className="font-quran text-xl font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
                    {activeSurah.name}
                  </p>
                </div>
                {activeSurah.number !== 1 && activeSurah.number !== 9 && (
                  <p className="font-quran text-2xl font-bold leading-relaxed sm:text-3xl">
                    بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ
                  </p>
                )}
              </div>
            )}

            <div
              dir="rtl"
              className="font-quran text-justify leading-[2.35]"
              style={{ fontSize: `${1.48 * settings.arabicFontScale}rem` }}
            >
              {activeSlide.ayahs.map((ayah) => {
                const isSelected = selectedAyah?.g === ayah.g;
                const isBookmarked = bookmarks.some((b) => b.id === `${activeSurah.number}:${ayah.n}`);
                return (
                  <React.Fragment key={ayah.g}>
                    <span
                      role="button"
                      tabIndex={0}
                      onClick={() => handleSelectAyahForTafsir(ayah)}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault();
                          handleSelectAyahForTafsir(ayah);
                        }
                      }}
                      title="اضغط لعرض التفسير الميسر للآية"
                      className={`cursor-pointer rounded-lg px-1 py-0.5 transition-colors ${
                        isSelected
                          ? 'bg-[#E2BE62]/45 text-[#07261D] ring-1 ring-[#C9A23F] dark:bg-[#C9A23F]/30 dark:text-[#FFF8E6]'
                          : isBookmarked
                          ? 'bg-[#E6F1EC]/70 dark:bg-[#134836]/45'
                          : 'hover:bg-[#C9A23F]/15'
                      }`}
                    >
                      {ayah.t}{' '}
                      <span className="inline-block select-none font-sans text-[0.82em] font-bold text-[#135E46] dark:text-[#E2BE62]">
                        ﴿{toArabicDigits(ayah.n)}﴾
                      </span>
                    </span>{' '}
                  </React.Fragment>
                );
              })}
            </div>
          </div>

          <div className="mt-5 border-t border-[#C9A23F]/30 pt-2 text-center text-[11px] font-bold text-[#8A6A18]/85 dark:text-[#E2BE62]/85">
            — {toArabicDigits(activeSlide.pageNumber)} · اسحب يميناً أو يساراً لتقليب الصفحات —
          </div>
        </div>

        {/* Auto-Hiding Bottom Navigation Bar (2s timeout) */}
        <div
          className={`fixed inset-x-0 bottom-0 z-40 border-t border-[#C9A23F]/35 bg-[#FBF8F1]/96 px-3 pt-2 pb-2 shadow-lg backdrop-blur-md transition-all duration-200 dark:border-[#244237] dark:bg-[#0B1C16]/96 ${
            bottomBarVisible ? 'translate-y-0 opacity-100' : 'translate-y-full opacity-0 pointer-events-none'
          }`}
        >
          <div className="mx-auto max-w-4xl space-y-2">
            <div className="flex items-center justify-between gap-2">
              <button
                type="button"
                disabled={activeSlideIndex <= 0}
                onClick={() => {
                  revealBottomBar();
                  goToSlide(activeSlideIndex - 1);
                }}
                className="inline-flex min-h-[38px] items-center gap-1 rounded-xl border border-[#D8CEB8] px-3 text-xs font-bold disabled:opacity-40 dark:border-[#234136]"
              >
                <ChevronRight className="h-4 w-4" />
                <span>السابقة</span>
              </button>

              <span className="text-xs font-bold text-[#556960] dark:text-[#A9BEB4]">
                صفحة {toArabicDigits(activeSlide.pageNumber)} ({activeSlideIndex + 1} / {allSlides.length})
              </span>

              <button
                type="button"
                disabled={activeSlideIndex >= allSlides.length - 1}
                onClick={() => {
                  revealBottomBar();
                  goToSlide(activeSlideIndex + 1);
                }}
                className="inline-flex min-h-[38px] items-center gap-1 rounded-xl bg-[#0B3D2E] px-3 text-xs font-bold text-white disabled:opacity-40 dark:bg-[#34B288] dark:text-[#06231A]"
              >
                <span>التالية</span>
                <ChevronLeft className="h-4 w-4" />
              </button>
            </div>

            {onNavigateTab && (
              <div className="grid grid-cols-7 border-t border-[#E2DAC7]/70 pt-1.5 dark:border-[#213D32]">
                {READER_NAV_ITEMS.map((item) => {
                  const Icon = item.icon;
                  const active = item.id === 'quran';
                  return (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => {
                        setActiveSlideIndex(null);
                        setSelectedAyah(null);
                        if (item.id !== 'quran') {
                          onNavigateTab(item.id);
                        }
                      }}
                      className={`flex flex-col items-center justify-center gap-0.5 rounded-lg py-1 text-[10px] ${
                        active
                          ? 'font-bold text-[#0B3D2E] dark:text-[#34B288]'
                          : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
                      }`}
                    >
                      <Icon className="h-4 w-4" />
                      <span className="truncate">{item.label}</span>
                    </button>
                  );
                })}
              </div>
            )}
          </div>
        </div>

        {/* Authentic Tafsir Panel when any Ayah is tapped */}
        {selectedAyah && (
          <div className="fixed inset-x-0 bottom-3 z-[60] mx-auto max-w-3xl px-3">
            <div className="max-h-[70vh] overflow-y-auto rounded-3xl border-2 border-[#C9A23F] bg-white p-5 shadow-2xl dark:border-[#E2BE62]/60 dark:bg-[#0D211A]">
              <div className="flex items-start justify-between gap-3 border-b border-[#EFE9DA] pb-3 dark:border-[#1D382E]">
                <div>
                  <span className="inline-block rounded-lg bg-[#E6F1EC] px-2.5 py-1 text-[11px] font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                    التفسير الميسر — مجمع الملك فهد لطباعة المصحف الشريف
                  </span>
                  <h2 className="font-quran mt-1.5 text-lg font-bold">
                    {activeSurah.name} · الآية {toArabicDigits(selectedAyah.n)} (صفحة{' '}
                    {toArabicDigits(selectedAyah.p)})
                  </h2>
                </div>
                <button
                  type="button"
                  onClick={() => setSelectedAyah(null)}
                  aria-label="إغلاق التفسير"
                  className="flex h-9 w-9 items-center justify-center rounded-xl border border-[#E2DAC7] hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>

              <div className="mt-3 space-y-3">
                <p className="font-quran rounded-2xl bg-[#FBF6E8] p-3.5 text-lg leading-loose text-[#1F170B] dark:bg-[#192C23] dark:text-[#F3EFE6]">
                  {selectedAyah.t} ﴿{toArabicDigits(selectedAyah.n)}﴾
                </p>

                <div className="space-y-1">
                  <p className="text-xs font-bold text-[#135E46] dark:text-[#E2BE62]">
                    التفسير المعتمد للآية:
                  </p>
                  <p className="text-sm leading-relaxed text-[#14241E] dark:text-[#E6EDE9]">
                    {selectedTafsir || 'جاري تحميل التفسير الميسر...'}
                  </p>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2 pt-2">
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      disabled={!prevAyah}
                      onClick={() => prevAyah && handleSelectAyahForTafsir(prevAyah)}
                      className="min-h-[38px] rounded-xl border border-[#D8CEB8] px-3 text-xs font-semibold disabled:opacity-40 dark:border-[#234136]"
                    >
                      الآية السابقة
                    </button>
                    <button
                      type="button"
                      disabled={!nextAyah}
                      onClick={() => nextAyah && handleSelectAyahForTafsir(nextAyah)}
                      className="min-h-[38px] rounded-xl border border-[#D8CEB8] px-3 text-xs font-semibold disabled:opacity-40 dark:border-[#234136]"
                    >
                      الآية التالية
                    </button>
                  </div>

                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        onToggleBookmark(activeSurah, selectedAyah.n, selectedAyah.t);
                        onSurahOpened(activeSurah.number, selectedAyah.n);
                      }}
                      className="inline-flex min-h-[38px] items-center gap-1.5 rounded-xl border border-[#C9A23F]/60 px-3 text-xs font-semibold text-[#8A6A18] dark:text-[#E2BE62]"
                    >
                      <Bookmark
                        className={`h-4 w-4 ${
                          bookmarks.some((b) => b.id === `${activeSurah.number}:${selectedAyah.n}`)
                            ? 'fill-[#C9A23F] text-[#C9A23F]'
                            : ''
                        }`}
                      />
                      <span>حفظ علامة</span>
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        onShare(
                          `${selectedAyah.t} ﴿${selectedAyah.n}﴾\n[${activeSurah.name} : الآية ${selectedAyah.n}]\n\nالتفسير الميسر:\n${selectedTafsir}`
                        )
                      }
                      className="inline-flex min-h-[38px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-3.5 text-xs font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
                    >
                      <Share2 className="h-4 w-4" />
                      <span>مشاركة بالتفسير</span>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    );
  }

  const activeTopic = QURAN_DISCOVERY_TOPICS.find((t) => t.id === selectedTopicId);

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold sm:text-3xl">القرآن الكريم</h1>
          <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
            قراءة بملء الشاشة مع تقليب الصفحات بالسحب يميناً ويساراً والتفسير الميسر عند الضغط على أي آية.
          </p>
        </div>

        <label className="inline-flex min-h-[44px] cursor-pointer items-center gap-2 rounded-xl border border-[#E2DAC7] bg-white px-4 py-2 text-xs font-medium dark:border-[#234136] dark:bg-[#10231C]">
          <input
            type="checkbox"
            checked={settings.quranDailyEnabled}
            onChange={(e) => onUpdateSettings({ quranDailyEnabled: e.target.checked })}
            className="h-4 w-4 accent-[#0B3D2E] dark:accent-[#34B288]"
          />
          <span>تفعيل إشعار الآية اليومية</span>
        </label>
      </header>

      {/* Continue Reading Banner */}
      {lastReadSurahObj && (
        <button
          type="button"
          onClick={() => openSurah(lastReadSurahObj.number, settings.lastReadAyah || 1)}
          className="noor-card flex w-full items-center justify-between gap-4 border-[#C9A23F]/45 p-4 text-right transition-colors hover:border-[#0B3D2E] dark:hover:border-[#34B288]"
        >
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#0B3D2E] text-[#E2BE62] dark:bg-[#34B288] dark:text-[#06231A]">
              <BookOpen className="h-5 w-5" />
            </div>
            <div>
              <p className="text-xs font-bold text-[#135E46] dark:text-[#34B288]">
                تابع القراءة من آخر موضع
              </p>
              <p className="font-quran text-lg font-bold">
                {lastReadSurahObj.name} · الآية {settings.lastReadAyah || 1}
              </p>
            </div>
          </div>
          <span className="rounded-xl bg-[#F3EDE0] px-3 py-1.5 text-xs font-semibold text-[#0B3D2E] dark:bg-[#19332A] dark:text-[#E2BE62]">
            متابعة
          </span>
        </button>
      )}

      <div className="relative">
        <Search className="pointer-events-none absolute right-3.5 top-3.5 h-5 w-5 text-[#556960]" />
        <input
          type="search"
          value={query}
          onChange={(e) => {
            const val = e.target.value;
            if (val.trim() === SECRET_POINTS_CODE && onSecretCodeEntered) {
              setQuery('');
              onSecretCodeEntered();
              return;
            }
            setQuery(val);
          }}
          placeholder="ابحث باسم السورة أو الآية (مع أو بدون تشكيل)..."
          className="min-h-[44px] w-full rounded-2xl border border-[#D8CEB8] bg-white py-2.5 pr-11 pl-4 text-sm outline-none focus:border-[#0B3D2E] dark:border-[#234136] dark:bg-[#10231C] dark:focus:border-[#34B288]"
        />
      </div>

      {/* Topic Discovery Filter Bar */}
      <div className="flex gap-2 overflow-x-auto pb-2">
        <button
          type="button"
          onClick={() => setSelectedTopicId('all')}
          className={`min-h-[40px] shrink-0 whitespace-nowrap rounded-xl px-4 py-2 text-xs font-semibold transition-colors ${
            selectedTopicId === 'all'
              ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
              : 'border border-[#E2DAC7] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:hover:bg-[#19332A]'
          }`}
        >
          جميع السور ({surahs.length})
        </button>
        <button
          type="button"
          onClick={() => setSelectedTopicId('bookmarks')}
          className={`min-h-[40px] shrink-0 whitespace-nowrap rounded-xl px-4 py-2 text-xs font-semibold transition-colors ${
            selectedTopicId === 'bookmarks'
              ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
              : 'border border-[#E2DAC7] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:hover:bg-[#19332A]'
          }`}
        >
          العلامات المحفوظة ({bookmarks.length})
        </button>
        {QURAN_DISCOVERY_TOPICS.map((topic) => (
          <button
            key={topic.id}
            type="button"
            onClick={() => setSelectedTopicId(topic.id)}
            className={`min-h-[40px] shrink-0 whitespace-nowrap rounded-xl px-4 py-2 text-xs font-semibold transition-colors ${
              selectedTopicId === topic.id
                ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                : 'border border-[#E2DAC7] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:hover:bg-[#19332A]'
            }`}
          >
            {topic.titleAr}
          </button>
        ))}
      </div>

      {selectedTopicId === 'bookmarks' ? (
        <div className="space-y-3">
          {bookmarks.length === 0 ? (
            <div className="rounded-2xl border border-[#E2DAC7] bg-white p-8 text-center text-sm text-[#556960] dark:border-[#234136] dark:bg-[#10231C] dark:text-[#A9BEB4]">
              لا توجد آيات محفوظة بعد. افتح أي سورة واضغط على أي آية لحفظها أو قراءة تفسيرها.
            </div>
          ) : (
            bookmarks.map((b) => (
              <button
                key={b.id}
                type="button"
                onClick={() => openSurah(b.surahNumber, b.ayahNumber)}
                className="w-full rounded-2xl border border-[#E2DAC7] bg-white p-5 text-right transition-colors hover:border-[#0B3D2E] dark:border-[#234136] dark:bg-[#10231C]"
              >
                <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                  {b.surahName} · الآية {b.ayahNumber}
                </p>
                <p className="font-quran mt-2 text-xl leading-loose">{b.ayahText}</p>
              </button>
            ))
          )}
        </div>
      ) : activeTopic ? (
        <div className="space-y-4">
          {activeTopic.refs.map(([sNum, aNum]) => {
            const surah = surahs.find((s) => s.number === sNum);
            const ayah = surah?.ayahs.find((a) => a.n === aNum);
            if (!surah || !ayah) return null;
            return (
              <button
                key={`${sNum}:${aNum}`}
                type="button"
                onClick={() => openSurah(surah.number, ayah.n)}
                className="w-full rounded-2xl border border-[#E2DAC7] bg-white p-5 text-right transition-colors hover:border-[#0B3D2E] dark:border-[#234136] dark:bg-[#10231C]"
              >
                <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                  {activeTopic.titleAr} · {surah.name} · الآية {ayah.n}
                </p>
                <p
                  className="font-quran mt-2 leading-loose"
                  style={{ fontSize: `${1.35 * settings.arabicFontScale}rem` }}
                >
                  {ayah.t} ﴿{ayah.n}﴾
                </p>
              </button>
            );
          })}
        </div>
      ) : (
        <div className="space-y-6">
          {verseSearchMatches.length > 0 && (
            <section className="space-y-3">
              <h2 className="text-sm font-bold text-[#135E46] dark:text-[#34B288]">
                نتائج البحث في الآيات ({verseSearchMatches.length})
              </h2>
              <div className="grid gap-3 md:grid-cols-2">
                {verseSearchMatches.map((m) => (
                  <button
                    key={`${m.surah.number}:${m.n}`}
                    type="button"
                    onClick={() => openSurah(m.surah.number, m.n)}
                    className="rounded-2xl border border-[#E2DAC7] bg-white p-4 text-right hover:border-[#0B3D2E] dark:border-[#234136] dark:bg-[#10231C]"
                  >
                    <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                      {m.surah.name} · الآية {m.n}
                    </p>
                    <p className="font-quran mt-2 text-lg leading-loose">{m.t}</p>
                  </button>
                ))}
              </div>
            </section>
          )}

          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {filteredSurahs.map((surah) => (
              <button
                key={surah.number}
                type="button"
                onClick={() => openSurah(surah.number, 1)}
                className="noor-card flex min-h-[64px] items-center justify-between p-4 text-right transition-colors hover:border-[#0B3D2E] dark:hover:border-[#34B288]"
              >
                <div className="flex items-center gap-3">
                  <span className="tabular-nums flex h-10 w-10 items-center justify-center rounded-xl bg-[#F3EDE0] text-sm font-bold text-[#0B3D2E] dark:bg-[#19332A] dark:text-[#34B288]">
                    {surah.number}
                  </span>
                  <div>
                    <p className="font-quran text-lg font-bold">{surah.name}</p>
                    <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                      {surah.revelationType} · {surah.ayahCount} آية
                    </p>
                  </div>
                </div>
                <span className="text-xs text-[#556960] dark:text-[#A9BEB4]">{surah.englishName}</span>
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};
