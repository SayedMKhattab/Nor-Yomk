import React, { useEffect, useMemo, useState } from 'react';
import { Heart, Play, Search, Share2 } from 'lucide-react';
import { DUA_CATEGORIES } from '../data/islamicContent';
import { SECRET_POINTS_CODE } from '../data/skinsCatalog';
import {
  matchesPreparedArabic,
  prepareArabicQuery,
  prepareArabicTarget,
} from '../utils/arabicSearch';
import { isolatedAudioEngine } from '../utils/audioManager';
import { DuaItem, NoorAppSettings } from '../types/noor';

interface DuaViewProps {
  duas: DuaItem[];
  settings: NoorAppSettings;
  pendingCategory?: { category: string; key: number } | null;
  onToggleFavorite: (id: string) => void;
  onPlayAudio: (dua: DuaItem) => void;
  onShare: (text: string) => void;
  onSecretCodeEntered?: () => void;
}

export const DuaView: React.FC<DuaViewProps> = ({
  duas,
  settings,
  pendingCategory,
  onToggleFavorite,
  onPlayAudio,
  onShare,
  onSecretCodeEntered,
}) => {
  const [selectedCategory, setSelectedCategory] = useState<string>('الكل');
  const [query, setQuery] = useState('');

  useEffect(() => {
    if (pendingCategory?.category) {
      setSelectedCategory(pendingCategory.category);
      setQuery('');
    }
  }, [pendingCategory]);

  const indexedDuas = useMemo(
    () =>
      duas.map((d) => ({
        item: d,
        combinedTarget: prepareArabicTarget(`${d.text} ${d.title} ${d.category} ${d.reference}`),
      })),
    [duas]
  );

  const filtered = useMemo(() => {
    const pq = prepareArabicQuery(query);
    const hasQuery = Boolean(pq.stripped || pq.alefExpanded);
    return indexedDuas
      .filter(({ item: d, combinedTarget }) => {
        const catOk = selectedCategory === 'الكل' || d.category === selectedCategory;
        const qOk = !hasQuery || matchesPreparedArabic(combinedTarget, pq);
        return catOk && qOk;
      })
      .map((x) => x.item);
  }, [indexedDuas, selectedCategory, query]);

  const categoryCounts = useMemo(() => {
    const counts = new Map<string, number>();
    for (const d of duas) {
      counts.set(d.category, (counts.get(d.category) ?? 0) + 1);
    }
    return counts;
  }, [duas]);

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-2xl font-bold sm:text-3xl">مكتبة الأدعية المصنفة</h1>
        <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
          {duas.length} دعاءً مأثوراً في {DUA_CATEGORIES.length} تصنيفاً من القرآن الكريم والسنة النبوية مع ذكر المصدر والتخريج.
        </p>
      </header>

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
          placeholder="ابحث في نص الدعاء أو التصنيف أو المصدر..."
          className="min-h-[44px] w-full rounded-2xl border border-[#D8CEB8] bg-white py-2.5 pr-11 pl-4 text-sm outline-none focus:border-[#0B3D2E] dark:border-[#234136] dark:bg-[#10231C] dark:focus:border-[#34B288]"
        />
      </div>

      <div className="flex gap-2 overflow-x-auto pb-2">
        {['الكل', ...DUA_CATEGORIES].map((cat) => {
          const count = cat === 'الكل' ? duas.length : categoryCounts.get(cat) ?? 0;
          return (
            <button
              key={cat}
              type="button"
              onClick={() => setSelectedCategory(cat)}
              className={`min-h-[40px] shrink-0 whitespace-nowrap rounded-xl px-4 py-2 text-xs font-semibold transition-colors ${
                selectedCategory === cat
                  ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                  : 'border border-[#E2DAC7] bg-white text-[#14241E] hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:text-[#F3EFE6] dark:hover:bg-[#19332A]'
              }`}
            >
              {cat} ({count})
            </button>
          );
        })}
      </div>

      <div className="grid gap-5 md:grid-cols-2">
        {filtered.map((dua) => {
          const hasAudio = isolatedAudioEngine.hasFile('dua', dua.audioFileName);
          return (
            <article
              key={dua.id}
              className="noor-card flex flex-col justify-between p-6"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                    {dua.category} · {dua.title}
                  </p>
                  <div className="flex items-center gap-1">
                    <button
                      type="button"
                      onClick={() => onToggleFavorite(dua.id)}
                      aria-label="تفضيل الدعاء"
                      className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                    >
                      <Heart
                        className={`h-4 w-4 ${
                          dua.isFavorite ? 'fill-[#C9A23F] text-[#C9A23F]' : 'text-[#556960] dark:text-[#A9BEB4]'
                        }`}
                      />
                    </button>
                    <button
                      type="button"
                      onClick={() => onShare(`${dua.text}\n(${dua.source} - ${dua.reference})`)}
                      aria-label="مشاركة الدعاء"
                      className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                    >
                      <Share2 className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
                    </button>
                  </div>
                </div>

                <p
                  className="font-quran mt-3 leading-relaxed"
                  style={{ fontSize: `${1.35 * settings.arabicFontScale}rem` }}
                >
                  {dua.text}
                </p>

                <p className="mt-3 text-xs text-[#556960] dark:text-[#A9BEB4]">
                  {dua.source} · {dua.reference}
                </p>
                {dua.explanation && (
                  <p className="mt-2 text-sm text-[#4A5B53] dark:text-[#B5C4BD]">{dua.explanation}</p>
                )}
              </div>

              {hasAudio && (
                <div className="mt-4 pt-3 border-t border-[#EFE9DA] dark:border-[#1D382E] flex items-center justify-end">
                  <button
                    type="button"
                    onClick={() => onPlayAudio(dua)}
                    className="inline-flex min-h-[40px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-3.5 py-1.5 text-xs font-semibold transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                  >
                    <Play className="h-3.5 w-3.5" />
                    <span>استماع</span>
                  </button>
                </div>
              )}
            </article>
          );
        })}
      </div>
    </div>
  );
};
