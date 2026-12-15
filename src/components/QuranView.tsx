import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { ArrowRight, Bookmark, BookOpen, Play, Search, Share2 } from 'lucide-react';
import { QURAN_DISCOVERY_TOPICS } from '../data/islamicContent';
import { isolatedAudioEngine } from '../utils/audioManager';
import { NoorAppSettings, QuranBookmark, QuranSurah } from '../types/noor';

interface QuranViewProps {
  surahs: QuranSurah[];
  bookmarks: QuranBookmark[];
  settings: NoorAppSettings;
  pendingSurahRequest?: { surahNumber: number; key: number } | null;
  onSurahOpened: (surahNumber: number, ayahNumber: number) => void;
  onToggleBookmark: (surah: QuranSurah, ayahNumber: number, ayahText: string) => void;
  onPlaySurahAudio: (surah: QuranSurah) => void;
  onShare: (text: string) => void;
  onUpdateSettings: (patch: Partial<NoorAppSettings>) => void;
}

function stripTashkeel(input: string): string {
  return input
    .replace(/[\u064B-\u065F\u0670\u06D6-\u06ED]/g, '')
    .replace(/ٱ/g, 'ا')
    .replace(/[أإآ]/g, 'ا');
}

export const QuranView: React.FC<QuranViewProps> = ({
  surahs,
  bookmarks,
  settings,
  pendingSurahRequest,
  onSurahOpened,
  onToggleBookmark,
  onPlaySurahAudio,
  onShare,
  onUpdateSettings,
}) => {
  const [activeSurahNumber, setActiveSurahNumber] = useState<number | null>(null);
  const [selectedTopicId, setSelectedTopicId] = useState<string>('all');
  const [query, setQuery] = useState('');
  const [mushafSepia, setMushafSepia] = useState(false);

  const openSurah = useCallback(
    (surahNumber: number, ayahNumber: number = 1) => {
      setActiveSurahNumber(surahNumber);
      onSurahOpened(surahNumber, ayahNumber);
    },
    [onSurahOpened]
  );

  useEffect(() => {
    if (pendingSurahRequest && pendingSurahRequest.surahNumber > 0) {
      openSurah(pendingSurahRequest.surahNumber, 1);
    }
  }, [pendingSurahRequest, openSurah]);

  const activeSurah = useMemo(
    () => surahs.find((s) => s.number === activeSurahNumber) ?? null,
    [surahs, activeSurahNumber]
  );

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

    return (
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#E2DAC7] bg-white p-4 dark:border-[#234136] dark:bg-[#10231C]">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setActiveSurahNumber(null)}
              className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[#D8CEB8] hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
              aria-label="العودة لقائمة السور"
            >
              <ArrowRight className="h-5 w-5" />
            </button>
            <div>
              <h1 className="font-quran text-2xl font-bold">{activeSurah.name}</h1>
              <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                {activeSurah.revelationType} · {activeSurah.ayahCount} آية · {activeSurah.englishName}
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setMushafSepia((v) => !v)}
              className="min-h-[44px] rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-medium hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              {mushafSepia ? 'نمط الصفحة القياسي' : 'ورق المصحف الهادئ'}
            </button>
            {hasAudio && (
              <button
                type="button"
                onClick={() => onPlaySurahAudio(activeSurah)}
                className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-[#0B3D2E] px-4 py-2 text-xs font-semibold text-white dark:bg-[#34B288] dark:text-[#06231A]"
              >
                <Play className="h-4 w-4" />
                <span>تشغيل التلاوة</span>
              </button>
            )}
          </div>
        </div>

        <div
          className={`rounded-3xl border p-6 sm:p-8 ${
            mushafSepia
              ? 'border-[#D9CAA8] bg-[#F6EEDB] text-[#2A2011] dark:border-[#3E3524] dark:bg-[#1E1A12] dark:text-[#EFE4CA]'
              : 'border-[#E2DAC7] bg-white dark:border-[#234136] dark:bg-[#10231C]'
          }`}
        >
          {activeSurah.number !== 1 && activeSurah.number !== 9 && (
            <p className="font-quran mb-8 text-center text-2xl font-bold sm:text-3xl">
              بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ
            </p>
          )}

          <div className="divide-y divide-[#EFE9DA] dark:divide-[#1D382E]">
            {activeSurah.ayahs.map((ayah) => {
              const isBookmarked = bookmarks.some(
                (b) => b.id === `${activeSurah.number}:${ayah.n}`
              );
              return (
                <div key={ayah.g} className="py-5 first:pt-0 last:pb-0">
                  <p
                    className="font-quran leading-[2.2]"
                    style={{ fontSize: `${1.55 * settings.arabicFontScale}rem` }}
                  >
                    {ayah.t}{' '}
                    <span className="tabular-nums text-base font-bold text-[#135E46] dark:text-[#E2BE62]">
                      ﴿{ayah.n}﴾
                    </span>
                  </p>
                  <div className="mt-3 flex items-center justify-between text-xs opacity-75">
                    <span>
                      الجزء {ayah.j} · الصفحة {ayah.p}
                    </span>
                    <div className="flex items-center gap-1">
                      <button
                        type="button"
                        onClick={() => {
                          onToggleBookmark(activeSurah, ayah.n, ayah.t);
                          onSurahOpened(activeSurah.number, ayah.n);
                        }}
                        aria-label="حفظ علامة مرجعية"
                        className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-lg hover:bg-black/5 dark:hover:bg-white/10"
                      >
                        <Bookmark
                          className={`h-4 w-4 ${
                            isBookmarked ? 'fill-[#C9A23F] text-[#C9A23F]' : ''
                          }`}
                        />
                      </button>
                      <button
                        type="button"
                        onClick={() =>
                          onShare(`${ayah.t}\n[${activeSurah.name} : الآية ${ayah.n}]`)
                        }
                        aria-label="مشاركة الآية"
                        className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-lg hover:bg-black/5 dark:hover:bg-white/10"
                      >
                        <Share2 className="h-4 w-4" />
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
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
            النص العثماني الموثق كاملاً (114 سورة · 6,236 آية) متاح دون إنترنت.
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
          onChange={(e) => setQuery(e.target.value)}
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
              لا توجد آيات محفوظة بعد. افتح أي سورة واضغط على أيقونة الحفظ بجانب الآية.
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
