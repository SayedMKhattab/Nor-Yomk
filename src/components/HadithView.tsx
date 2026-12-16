import React, { useMemo, useState } from 'react';
import { ArrowRight, Heart, Search, Share2 } from 'lucide-react';
import { SECRET_POINTS_CODE } from '../data/skinsCatalog';
import {
  matchesPreparedArabic,
  prepareArabicQuery,
  prepareArabicTarget,
} from '../utils/arabicSearch';
import { HadithItem, NoorAppSettings } from '../types/noor';

interface HadithViewProps {
  hadiths: HadithItem[];
  favoriteIds: string[];
  settings: NoorAppSettings;
  onToggleFavorite: (id: string) => void;
  onShare: (text: string) => void;
  onBack: () => void;
  onSecretCodeEntered?: () => void;
}

export const HadithView: React.FC<HadithViewProps> = ({
  hadiths,
  favoriteIds,
  settings,
  onToggleFavorite,
  onShare,
  onBack,
  onSecretCodeEntered,
}) => {
  const [selectedCollection, setSelectedCollection] = useState<string>('الكل');
  const [query, setQuery] = useState('');

  const collections = useMemo(() => {
    const names = Array.from(new Set(hadiths.map((h) => h.collectionName)));
    return ['الكل', ...names];
  }, [hadiths]);

  const indexedHadiths = useMemo(
    () =>
      hadiths.map((h) => ({
        item: h,
        combinedTarget: prepareArabicTarget(
          `${h.text} ${h.narrator} ${h.compiler} ${h.bookName}`
        ),
      })),
    [hadiths]
  );

  const filtered = useMemo(() => {
    const pq = prepareArabicQuery(query);
    const hasQuery = Boolean(pq.stripped || pq.alefExpanded);
    return indexedHadiths
      .filter(({ item: h, combinedTarget }) => {
        const colOk = selectedCollection === 'الكل' || h.collectionName === selectedCollection;
        const qOk = !hasQuery || matchesPreparedArabic(combinedTarget, pq);
        return colOk && qOk;
      })
      .map((x) => x.item);
  }, [indexedHadiths, selectedCollection, query]);

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-center gap-3">
        <button
          type="button"
          onClick={onBack}
          aria-label="العودة"
          className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[#D8CEB8] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:hover:bg-[#19332A]"
        >
          <ArrowRight className="h-5 w-5" />
        </button>
        <div>
          <h1 className="text-2xl font-bold sm:text-3xl">مكتبة الحديث الشريف</h1>
          <p className="text-sm text-[#556960] dark:text-[#A9BEB4]">
            فصل واضح بين الراوي (الصحابي) والمصنف (صاحب الكتاب) والمصدر ودرجة الحديث.
          </p>
        </div>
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
          placeholder="ابحث في متن الحديث أو الراوي أو اسم الكتاب..."
          className="min-h-[44px] w-full rounded-2xl border border-[#D8CEB8] bg-white py-2.5 pr-11 pl-4 text-sm outline-none focus:border-[#0B3D2E] dark:border-[#234136] dark:bg-[#10231C] dark:focus:border-[#34B288]"
        />
      </div>

      <div className="flex gap-2 overflow-x-auto pb-2">
        {collections.map((col) => (
          <button
            key={col}
            type="button"
            onClick={() => setSelectedCollection(col)}
            className={`min-h-[40px] shrink-0 whitespace-nowrap rounded-xl px-4 py-2 text-xs font-semibold transition-colors ${
              selectedCollection === col
                ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                : 'border border-[#E2DAC7] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:hover:bg-[#19332A]'
            }`}
          >
            {col}
          </button>
        ))}
      </div>

      <div className="space-y-4">
        {filtered.map((h) => {
          const isFav = favoriteIds.includes(h.id);
          return (
            <article
              key={h.id}
              className="noor-card p-6"
            >
              <div className="flex items-center justify-between gap-2">
                <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                  {h.collectionName} · {h.bookName}
                </p>
                <div className="flex items-center gap-1">
                  <button
                    type="button"
                    onClick={() => onToggleFavorite(h.id)}
                    aria-label="تفضيل الحديث"
                    className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                  >
                    <Heart
                      className={`h-4 w-4 ${
                        isFav ? 'fill-[#C9A23F] text-[#C9A23F]' : 'text-[#556960] dark:text-[#A9BEB4]'
                      }`}
                    />
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      onShare(`${h.text}\n[${h.collectionName} - حديث رقم ${Math.trunc(h.arabicNumber)}]`)
                    }
                    aria-label="مشاركة الحديث"
                    className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl hover:bg-[#F3EDE0] dark:hover:bg-[#19332A]"
                  >
                    <Share2 className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
                  </button>
                </div>
              </div>

              <p
                className="font-quran mt-3 leading-loose"
                style={{ fontSize: `${1.25 * settings.arabicFontScale}rem` }}
              >
                {h.text}
              </p>

              <dl className="mt-4 grid gap-2 border-t border-[#EFE9DA] pt-4 text-xs sm:grid-cols-2 dark:border-[#1D382E]">
                <div>
                  <dt className="inline text-[#556960] dark:text-[#A9BEB4]">الراوي: </dt>
                  <dd className="inline font-semibold">{h.narrator}</dd>
                </div>
                <div>
                  <dt className="inline text-[#556960] dark:text-[#A9BEB4]">المصنف: </dt>
                  <dd className="inline font-semibold">{h.compiler}</dd>
                </div>
                <div>
                  <dt className="inline text-[#556960] dark:text-[#A9BEB4]">المصدر والرقم: </dt>
                  <dd className="tabular-nums inline font-medium">
                    {h.collectionName} · كتاب {h.referenceBook} · حديث رقم {Math.trunc(h.arabicNumber)}
                  </dd>
                </div>
                <div>
                  <dt className="inline text-[#556960] dark:text-[#A9BEB4]">درجة الحديث: </dt>
                  <dd
                    className={`inline font-semibold ${
                      h.gradeDisputed
                        ? 'text-amber-700 dark:text-amber-300'
                        : 'text-[#135E46] dark:text-[#34B288]'
                    }`}
                  >
                    {h.gradeSummary}
                  </dd>
                </div>
              </dl>

              {h.scholarlyGrades.length > 0 && (
                <div className="mt-2 text-xs text-[#556960] dark:text-[#A9BEB4]">
                  تخريج المحققين:{' '}
                  {h.scholarlyGrades.map((g) => `${g.scholar}: ${g.grade}`).join(' · ')}
                </div>
              )}
            </article>
          );
        })}
      </div>
    </div>
  );
};
