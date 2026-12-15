import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ArrowRight,
  Bookmark,
  BookOpen,
  ChevronLeft,
  ChevronRight,
  Play,
  Search,
  Share2,
  X,
} from 'lucide-react';
import { QURAN_DISCOVERY_TOPICS } from '../data/islamicContent';
import { SECRET_POINTS_CODE, getPageCoverSkin } from '../data/skinsCatalog';
import { isolatedAudioEngine } from '../utils/audioManager';
import { NoorAppSettings, QuranAyah, QuranBookmark, QuranSurah } from '../types/noor';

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
  onSecretCodeEntered?: () => void;
}

function stripTashkeel(input: string): string {
  return input
    .replace(/[\u064B-\u065F\u0670\u06D6-\u06ED]/g, '')
    .replace(/ٱ/g, 'ا')
    .replace(/[أإآ]/g, 'ا');
}

function toArabicDigits(num: number): string {
  return String(num).replace(/\d/g, (d) => '٠١٢٣٤٥٦٧٨٩'[Number(d)]);
}

interface MushafPageGroup {
  pageNumber: number;
  juzNumber: number;
  ayahs: QuranAyah[];
}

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
  onSecretCodeEntered,
}) => {
  const activePageSkin = useMemo(() => getPageCoverSkin(equippedPageSkinId), [equippedPageSkinId]);
  const [activeSurahNumber, setActiveSurahNumber] = useState<number | null>(null);
  const [activePageIndex, setActivePageIndex] = useState(0);
  const [viewAllPagesMode, setViewAllPagesMode] = useState(false);
  const [selectedAyah, setSelectedAyah] = useState<QuranAyah | null>(null);
  const [selectedTopicId, setSelectedTopicId] = useState<string>('all');
  const [query, setQuery] = useState('');
  const [mushafSepia, setMushafSepia] = useState(true);

  const activeSurah = useMemo(
    () => surahs.find((s) => s.number === activeSurahNumber) ?? null,
    [surahs, activeSurahNumber]
  );

  const mushafPages = useMemo<MushafPageGroup[]>(() => {
    if (!activeSurah) return [];
    const groups: MushafPageGroup[] = [];
    for (const ayah of activeSurah.ayahs) {
      const last = groups[groups.length - 1];
      if (last && last.pageNumber === ayah.p) {
        last.ayahs.push(ayah);
      } else {
        groups.push({
          pageNumber: ayah.p,
          juzNumber: ayah.j,
          ayahs: [ayah],
        });
      }
    }
    return groups;
  }, [activeSurah]);

  const openSurah = useCallback(
    (surahNumber: number, ayahNumber: number = 1) => {
      const targetSurah = surahs.find((s) => s.number === surahNumber);
      setActiveSurahNumber(surahNumber);
      setSelectedAyah(null);
      if (targetSurah) {
        const targetAyah = targetSurah.ayahs.find((a) => a.n === ayahNumber) ?? targetSurah.ayahs[0];
        if (targetAyah) {
          const pages: number[] = [];
          for (const a of targetSurah.ayahs) {
            if (pages[pages.length - 1] !== a.p) pages.push(a.p);
          }
          const idx = pages.indexOf(targetAyah.p);
          setActivePageIndex(idx >= 0 ? idx : 0);
        } else {
          setActivePageIndex(0);
        }
      } else {
        setActivePageIndex(0);
      }
      onSurahOpened(surahNumber, ayahNumber);
    },
    [surahs, onSurahOpened]
  );

  useEffect(() => {
    if (pendingSurahRequest && pendingSurahRequest.surahNumber > 0) {
      openSurah(pendingSurahRequest.surahNumber, 1);
    }
  }, [pendingSurahRequest, openSurah]);

  const handleSelectAyahForTafsir = (ayah: QuranAyah) => {
    if (!activeSurah) return;
    setSelectedAyah(ayah);
    onSurahOpened(activeSurah.number, ayah.n);
    const pIdx = mushafPages.findIndex((pg) => pg.pageNumber === ayah.p);
    if (pIdx >= 0) setActivePageIndex(pIdx);
  };

  const lastReadSurahObj = useMemo(
    () => surahs.find((s) => s.number === (settings.lastReadSurah || 1)) ?? surahs[0] ?? null,
    [surahs, settings.lastReadSurah]
  );

  const normalizedQuery = stripTashkeel(query.trim());

  const verseSearchMatches = useMemo(() => {
    if (!normalizedQuery || normalizedQuery.length < 2) return [];
    const hits: Array<{ surah: QuranSurah; n: number; t: string }> = [];
    for (const s of surahs) {
      for (const a of s.ayahs) {
        if (stripTashkeel(a.t).includes(normalizedQuery)) {
          hits.push({ surah: s, n: a.n, t: a.t });
          if (hits.length >= 40) return hits;
        }
      }
    }
    return hits;
  }, [surahs, normalizedQuery]);

  const filteredSurahs = useMemo(() => {
    if (!normalizedQuery) return surahs;
    return surahs.filter(
      (s) =>
        stripTashkeel(s.name).includes(normalizedQuery) ||
        s.englishName.toLowerCase().includes(query.trim().toLowerCase())
    );
  }, [surahs, normalizedQuery, query]);

  if (activeSurah) {
    const fileName = `surah_${String(activeSurah.number).padStart(3, '0')}.mp3`;
    const hasAudio = isolatedAudioEngine.hasFile('quran', fileName);
    const safePageIdx = Math.min(Math.max(0, activePageIndex), Math.max(0, mushafPages.length - 1));
    const visiblePages = viewAllPagesMode
      ? mushafPages
      : mushafPages[safePageIdx]
      ? [mushafPages[safePageIdx]]
      : [];

    const selectedAyahIndex = selectedAyah
      ? activeSurah.ayahs.findIndex((a) => a.g === selectedAyah.g)
      : -1;
    const prevAyah = selectedAyahIndex > 0 ? activeSurah.ayahs[selectedAyahIndex - 1] : null;
    const nextAyah =
      selectedAyahIndex >= 0 && selectedAyahIndex < activeSurah.ayahs.length - 1
        ? activeSurah.ayahs[selectedAyahIndex + 1]
        : null;
    const selectedTafsir =
      selectedAyah && tafsirs.length >= selectedAyah.g
        ? tafsirs[selectedAyah.g - 1]
        : '';

    return (
      <div className="space-y-4">
        {/* Top Surah Toolbar */}
        <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[#E2DAC7] bg-white p-4 dark:border-[#234136] dark:bg-[#10231C]">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => {
                setActiveSurahNumber(null);
                setSelectedAyah(null);
              }}
              className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[#D8CEB8] hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              aria-label="العودة لقائمة السور"
            >
              <ArrowRight className="h-5 w-5" />
            </button>
            <div>
              <h1 className="font-quran text-2xl font-bold">{activeSurah.name}</h1>
              <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                {activeSurah.revelationType} · {activeSurah.ayahCount} آية · {mushafPages.length}{' '}
                صفحة
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setViewAllPagesMode((v) => !v)}
              className="min-h-[40px] rounded-xl border border-[#D8CEB8] px-3 text-xs font-semibold hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              {viewAllPagesMode ? 'عرض صفحة واحدة' : 'عرض كل الصفحات'}
            </button>
            <button
              type="button"
              onClick={() => setMushafSepia((v) => !v)}
              className="min-h-[40px] rounded-xl border border-[#D8CEB8] px-3 text-xs font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              {mushafSepia ? 'خلفية بيضاء' : 'ورق المصحف'}
            </button>
            {onOpenPageSkins && (
              <button
                type="button"
                onClick={onOpenPageSkins}
                className="min-h-[40px] rounded-xl border border-[#C9A23F]/50 px-3 text-xs font-semibold text-[#8A6A18] hover:bg-[#FBF6E8] dark:border-[#C9A23F]/40 dark:text-[#E2BE62] dark:hover:bg-[#19281F]"
              >
                أغلفة الصفحات
              </button>
            )}
            {hasAudio && (
              <button
                type="button"
                onClick={() => onPlaySurahAudio(activeSurah)}
                className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-3.5 py-2 text-xs font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
              >
                <Play className="h-4 w-4" />
                <span>تلاوة</span>
              </button>
            )}
          </div>
        </div>

        {/* Interactive Hint Banner */}
        <div className="rounded-xl border border-[#C9A23F]/35 bg-[#FBF6E8] px-4 py-2.5 text-xs font-medium text-[#4A3B12] dark:border-[#3E300B] dark:bg-[#18281F] dark:text-[#E2BE62]">
          اضغط على أي آية داخل صفحة المصحف لعرض تفسيرها المعتمد (التفسير الميسر) وحفظها أو مشاركتها.
        </div>

        {/* Quick Page Selector Chips when Surah spans multiple pages */}
        {mushafPages.length > 1 && !viewAllPagesMode && (
          <div className="flex items-center gap-2 overflow-x-auto pb-1">
            {mushafPages.map((pg, idx) => (
              <button
                key={pg.pageNumber}
                type="button"
                onClick={() => setActivePageIndex(idx)}
                className={`min-h-[36px] shrink-0 rounded-xl px-3 text-xs font-bold transition-colors ${
                  idx === safePageIdx
                    ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                    : 'border border-[#E2DAC7] bg-white text-[#556960] hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:text-[#A9BEB4]'
                }`}
              >
                صفحة {pg.pageNumber}
              </button>
            ))}
          </div>
        )}

        {/* Mushaf Pages Container */}
        <div className="space-y-6">
          {visiblePages.map((pageGroup) => {
            const startsAtBeginning = pageGroup.ayahs[0]?.n === 1;
            return (
              <article
                key={pageGroup.pageNumber}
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
                className={`relative rounded-3xl border-2 p-5 shadow-sm sm:p-8 ${
                  mushafSepia
                    ? 'text-[#1F170B] dark:text-[#F2E6CC]'
                    : 'border-[#E2DAC7] bg-white text-[#14241E] dark:border-[#234136] dark:bg-[#10231C] dark:text-[#F3EFE6]'
                }`}
              >
                {/* Mushaf Page Top Metadata Frame */}
                <div className="mb-5 flex items-center justify-between border-b border-[#C9A23F]/30 pb-3 text-xs font-bold text-[#8A6A18] dark:text-[#E2BE62]">
                  <span>الجزء {toArabicDigits(pageGroup.juzNumber)}</span>
                  <span className="font-quran text-sm">{activeSurah.name}</span>
                  <span>صفحة {toArabicDigits(pageGroup.pageNumber)}</span>
                </div>

                {/* Ornamental Surah Banner + Basmala at start of Surah */}
                {startsAtBeginning && (
                  <div className="mb-6 space-y-3 text-center">
                    <div className="mx-auto max-w-md rounded-2xl border border-[#C9A23F]/50 bg-[#C9A23F]/10 px-4 py-2">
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

                {/* Continuous Inline Mushaf Verses Flowing as a Real Page */}
                <div
                  dir="rtl"
                  className="font-quran text-justify leading-[2.35]"
                  style={{ fontSize: `${1.5 * settings.arabicFontScale}rem` }}
                >
                  {pageGroup.ayahs.map((ayah) => {
                    const isSelected = selectedAyah?.g === ayah.g;
                    const isBookmarked = bookmarks.some(
                      (b) => b.id === `${activeSurah.number}:${ayah.n}`
                    );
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

                {/* Page Footer Marker */}
                <div className="mt-6 border-t border-[#C9A23F]/30 pt-3 text-center text-xs font-bold text-[#8A6A18] dark:text-[#E2BE62]">
                  — {toArabicDigits(pageGroup.pageNumber)} —
                </div>
              </article>
            );
          })}
        </div>

        {/* Bottom Prev / Next Page Controls */}
        {mushafPages.length > 1 && !viewAllPagesMode && (
          <div className="flex items-center justify-between gap-3 rounded-2xl border border-[#E2DAC7] bg-white p-3 dark:border-[#234136] dark:bg-[#10231C]">
            <button
              type="button"
              disabled={safePageIdx <= 0}
              onClick={() => {
                setActivePageIndex((i) => Math.max(0, i - 1));
                setSelectedAyah(null);
              }}
              className="inline-flex min-h-[44px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-4 text-xs font-bold disabled:opacity-40 dark:border-[#234136]"
            >
              <ChevronRight className="h-4 w-4" />
              <span>الصفحة السابقة</span>
            </button>

            <span className="text-xs font-bold text-[#556960] dark:text-[#A9BEB4]">
              صفحة {mushafPages[safePageIdx]?.pageNumber} ({safePageIdx + 1} من {mushafPages.length})
            </span>

            <button
              type="button"
              disabled={safePageIdx >= mushafPages.length - 1}
              onClick={() => {
                setActivePageIndex((i) => Math.min(mushafPages.length - 1, i + 1));
                setSelectedAyah(null);
              }}
              className="inline-flex min-h-[44px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-4 text-xs font-bold text-white disabled:opacity-40 dark:bg-[#34B288] dark:text-[#06231A]"
            >
              <span>الصفحة التالية</span>
              <ChevronLeft className="h-4 w-4" />
            </button>
          </div>
        )}

        {/* Authentic Tafsir Panel when any Ayah is tapped */}
        {selectedAyah && (
          <div className="fixed inset-x-0 bottom-16 z-50 mx-auto max-w-3xl px-3 sm:bottom-4">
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
            مصاحف مرتبة بالصفحات (604 صفحات) مع التفسير الميسر عند الضغط على أي آية.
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
          placeholder="ابحث باسم السورة أو بكلمات من الآية الكريمة..."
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
