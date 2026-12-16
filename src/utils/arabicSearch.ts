// Arabic search normalization supporting both diacritized (with tashkeel / Uthmani script)
// and plain un-diacritized queries across Quran, Hadith, and Dua libraries.

const ARABIC_DIACRITICS_REGEX = /[\u0610-\u061A\u064B-\u065F\u06D6-\u06ED\u0640]/g;
const WHITESPACE_REGEX = /\s+/g;

export interface NormalizedArabicTarget {
  stripped: string;
  alefExpanded: string;
}

function normalizeCommon(input: string): string {
  return input
    .replace(ARABIC_DIACRITICS_REGEX, '')
    .replace(/[ٱأإآ]/g, 'ا')
    .replace(/ى/g, 'ي')
    .replace(/ة/g, 'ه')
    .replace(WHITESPACE_REGEX, ' ')
    .trim()
    .toLowerCase();
}

export function normalizeArabicStrip(input: string): string {
  return normalizeCommon(input.replace(/\u0670/g, ''));
}

export function normalizeArabicAlefExpanded(input: string): string {
  const withAlef = input.replace(/و\u0670/g, 'ا').replace(/\u0670/g, 'ا');
  return normalizeCommon(withAlef).replace(/ءا/g, 'ا');
}

export function prepareArabicTarget(input: string): NormalizedArabicTarget {
  return {
    stripped: normalizeArabicStrip(input),
    alefExpanded: normalizeArabicAlefExpanded(input),
  };
}

export function prepareArabicQuery(query: string): NormalizedArabicTarget {
  return prepareArabicTarget(query);
}

export function matchesPreparedArabic(
  target: NormalizedArabicTarget,
  query: NormalizedArabicTarget
): boolean {
  const q1 = query.stripped;
  const q2 = query.alefExpanded;
  if (!q1 && !q2) return true;

  if (q1 && (target.stripped.includes(q1) || target.alefExpanded.includes(q1))) {
    return true;
  }
  if (q2 && q2 !== q1 && (target.stripped.includes(q2) || target.alefExpanded.includes(q2))) {
    return true;
  }

  const qWords1 = q1.split(' ').filter(Boolean);
  if (qWords1.length <= 1) return false;
  const qWords2 = q2 ? q2.split(' ').filter(Boolean) : qWords1;

  // Fast pre-check before splitting target words
  for (let j = 0; j < qWords1.length; j++) {
    const w1 = qWords1[j];
    const w2 = qWords2[j] ?? w1;
    const hit =
      target.stripped.includes(w1) ||
      target.alefExpanded.includes(w1) ||
      (w2 !== w1 && (target.stripped.includes(w2) || target.alefExpanded.includes(w2)));
    if (!hit) return false;
  }

  const tWords1 = target.stripped.split(' ');
  const tWords2 = target.alefExpanded.split(' ');
  if (tWords1.length !== tWords2.length || tWords1.length < qWords1.length) {
    return false;
  }

  for (let start = 0; start <= tWords1.length - qWords1.length; start++) {
    let ok = true;
    for (let j = 0; j < qWords1.length; j++) {
      const qw1 = qWords1[j];
      const qw2 = qWords2[j] ?? qw1;
      if (
        !tWords1[start + j].includes(qw1) &&
        !tWords2[start + j].includes(qw1) &&
        !tWords1[start + j].includes(qw2) &&
        !tWords2[start + j].includes(qw2)
      ) {
        ok = false;
        break;
      }
    }
    if (ok) return true;
  }

  return false;
}

export function matchesArabicText(target: string, rawQuery: string): boolean {
  const q = prepareArabicQuery(rawQuery);
  if (!q.stripped && !q.alefExpanded) return true;
  return matchesPreparedArabic(prepareArabicTarget(target), q);
}
