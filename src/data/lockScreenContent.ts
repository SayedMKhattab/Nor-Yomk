import { DhikrItem } from '../types/noor';

export type LockScreenContentMode = 'both' | 'quran' | 'dhikr';

export interface LockScreenCardItem {
  id: string;
  type: 'quran' | 'dhikr';
  badgeAr: string;
  text: string;
  sourceAr: string;
  reflectionHintAr: string;
}

export const CURATED_LOCK_SCREEN_AYAHS: LockScreenCardItem[] = [
  {
    id: 'ayah_13_28',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'ٱلَّذِينَ ءَامَنُوا۟ وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ ٱللَّهِ ۗ أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ',
    sourceAr: 'سُورَةُ الرَّعۡدِ · الآية ٢٨',
    reflectionHintAr: 'طمأنينة القلب تبدأ بذكر الله',
  },
  {
    id: 'ayah_94_5_6',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ ٱلْعُسْرِ يُسْرًۭا',
    sourceAr: 'سُورَةُ الشَّرۡحِ · الآيتان ٥–٦',
    reflectionHintAr: 'وعد الله بالفرج مع كل ضيق',
  },
  {
    id: 'ayah_93_5',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰٓ',
    sourceAr: 'سُورَةُ الضُّحَىٰ · الآية ٥',
    reflectionHintAr: 'ثق بعطاء ربك وكرمه',
  },
  {
    id: 'ayah_2_152',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ',
    sourceAr: 'سُورَةُ البَقَرَةِ · الآية ١٥٢',
    reflectionHintAr: 'أعظم شرف أن يذكرك الله فيمن عنده',
  },
  {
    id: 'ayah_2_153',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ ٱسْتَعِينُوا۟ بِٱلصَّبْرِ وَٱلصَّلَوٰةِ ۚ إِنَّ ٱللَّهَ مَعَ ٱلصَّٰبِرِينَ',
    sourceAr: 'سُورَةُ البَقَرَةِ · الآية ١٥٣',
    reflectionHintAr: 'الصبر والصلاة معية من الله',
  },
  {
    id: 'ayah_3_139',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'وَلَا تَهِنُوا۟ وَلَا تَحْزَنُوا۟ وَأَنتُمُ ٱلْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ',
    sourceAr: 'سُورَةُ آلِ عِمۡرَانَ · الآية ١٣٩',
    reflectionHintAr: 'قوة المؤمن بإيمانه ويقينه',
  },
  {
    id: 'ayah_20_46',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'قَالَ لَا تَخَافَآ ۖ إِنَّنِى مَعَكُمَآ أَسْمَعُ وَأَرَىٰ',
    sourceAr: 'سُورَةُ طه · الآية ٤٦',
    reflectionHintAr: 'لا خوف لمن كان الله معه',
  },
  {
    id: 'ayah_16_128',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'إِنَّ ٱللَّهَ مَعَ ٱلَّذِينَ ٱتَّقَوا۟ وَّٱلَّذِينَ هُم مُّحْسِنُونَ',
    sourceAr: 'سُورَةُ النَّحۡلِ · الآية ١٢٨',
    reflectionHintAr: 'التقوى والإحسان مفتاح التوفيق',
  },
  {
    id: 'ayah_29_69',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'وَٱلَّذِينَ جَٰهَدُوا۟ فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا ۚ وَإِنَّ ٱللَّهَ لَمَعَ ٱلْمُحْسِنِينَ',
    sourceAr: 'سُورَةُ العَنكَبُوتِ · الآية ٦٩',
    reflectionHintAr: 'كل سعي صادق يهديك الله به',
  },
  {
    id: 'ayah_33_41',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ ٱذْكُرُوا۟ ٱللَّهَ ذِكْرًۭا كَثِيرًۭا',
    sourceAr: 'سُورَةُ الأَحۡزَابِ · الآية ٤١',
    reflectionHintAr: 'أكثر من ذكر الله في كل حين',
  },
  {
    id: 'ayah_50_16',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'وَلَقَدْ خَلَقْنَا ٱلْإِنسَٰنَ وَنَعْلَمُ مَا تُوَسْوِسُ بِهِۦ نَفْسُهُۥ ۖ وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ ٱلْوَرِيدِ',
    sourceAr: 'سُورَةُ قٓ · الآية ١٦',
    reflectionHintAr: 'ربك أقرب إليك مما تظن',
  },
  {
    id: 'ayah_51_58',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'إِنَّ ٱللَّهَ هُوَ ٱلرَّزَّاقُ ذُو ٱلْقُوَّةِ ٱلْمَتِينُ',
    sourceAr: 'سُورَةُ الذَّارِيَاتِ · الآية ٥٨',
    reflectionHintAr: 'اطمئن، رزقك عند الرزاق',
  },
  {
    id: 'ayah_15_9',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'إِنَّا نَحْنُ نَزَّلْنَا ٱلذِّكْرَ وَإِنَّا لَهُۥ لَحَٰفِظُونَ',
    sourceAr: 'سُورَةُ الحِجۡرِ · الآية ٩',
    reflectionHintAr: 'كلام الله محفوظ إلى يوم الدين',
  },
  {
    id: 'ayah_3_173',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'حَسْبُنَا ٱللَّهُ وَنِعْمَ ٱلْوَكِيلُ',
    sourceAr: 'سُورَةُ آلِ عِمۡرَانَ · الآية ١٧٣',
    reflectionHintAr: 'خير ما يُقال عند الشدائد',
  },
  {
    id: 'ayah_12_64',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'فَٱللَّهُ خَيْرٌ حَٰفِظًۭا ۖ وَهُوَ أَرْحَمُ ٱلرَّٰحِمِينَ',
    sourceAr: 'سُورَةُ يُوسُفَ · الآية ٦٤',
    reflectionHintAr: 'استودع الله من تحب',
  },
  {
    id: 'ayah_64_11',
    type: 'quran',
    badgeAr: 'آية قرآنية',
    text: 'مَآ أَصَابَ مِن مُّصِيبَةٍ إِلَّا بِإِذْنِ ٱللَّهِ ۗ وَمَن يُؤْمِنۢ بِٱللَّهِ يَهْدِ قَلْبَهُۥ ۚ وَٱللَّهُ بِكُلِّ شَىْءٍ عَلِيمٌۭ',
    sourceAr: 'سُورَةُ التَّغَابُنِ · الآية ١١',
    reflectionHintAr: 'الإيمان يملأ القلب هداية وسكينة',
  },
];

const FALLBACK_LOCK_ADHKAR: LockScreenCardItem[] = [
  {
    id: 'lock_dhikr_1',
    type: 'dhikr',
    badgeAr: 'ذكر اليوم',
    text: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ',
    sourceAr: 'صحيح البخاري ومسلم',
    reflectionHintAr: 'كلمتان خفيفتان على اللسان ثقيلتان في الميزان',
  },
  {
    id: 'lock_dhikr_2',
    type: 'dhikr',
    badgeAr: 'ذكر اليوم',
    text: 'أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ',
    sourceAr: 'السنة النبوية',
    reflectionHintAr: 'الاستغفار يفتح أبواب الرزق والفرج',
  },
  {
    id: 'lock_dhikr_3',
    type: 'dhikr',
    badgeAr: 'ذكر اليوم',
    text: 'لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ',
    sourceAr: 'صحيح البخاري ومسلم',
    reflectionHintAr: 'كنز من كنوز الجنة',
  },
  {
    id: 'lock_dhikr_4',
    type: 'dhikr',
    badgeAr: 'ذكر اليوم',
    text: 'اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ',
    sourceAr: 'صحيح مسلم',
    reflectionHintAr: 'من صلى عليّ واحدة صلى الله عليه عشراً',
  },
  {
    id: 'lock_dhikr_5',
    type: 'dhikr',
    badgeAr: 'ذكر اليوم',
    text: 'لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ',
    sourceAr: 'صحيح البخاري ومسلم',
    reflectionHintAr: 'حرز من الشيطان وأجر عظيم',
  },
  {
    id: 'lock_dhikr_6',
    type: 'dhikr',
    badgeAr: 'ذكر اليوم',
    text: 'الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ',
    sourceAr: 'صحيح مسلم',
    reflectionHintAr: 'بالشكر تدوم النعم وتزداد',
  },
];

export function buildLockScreenPool(
  mode: LockScreenContentMode,
  adhkar: DhikrItem[]
): LockScreenCardItem[] {
  const dhikrItems: LockScreenCardItem[] =
    adhkar.length > 0
      ? adhkar.map((d) => ({
          id: `dhikr_${d.id}`,
          type: 'dhikr' as const,
          badgeAr: 'ذكر اليوم',
          text: d.text,
          sourceAr: d.source || d.category,
          reflectionHintAr: d.category,
        }))
      : FALLBACK_LOCK_ADHKAR;

  if (mode === 'quran') return CURATED_LOCK_SCREEN_AYAHS;
  if (mode === 'dhikr') return dhikrItems;

  const combined: LockScreenCardItem[] = [];
  const maxLen = Math.max(CURATED_LOCK_SCREEN_AYAHS.length, dhikrItems.length);
  for (let i = 0; i < maxLen; i++) {
    if (i < CURATED_LOCK_SCREEN_AYAHS.length) combined.push(CURATED_LOCK_SCREEN_AYAHS[i]);
    if (i < dhikrItems.length) combined.push(dhikrItems[i]);
  }
  return combined;
}

export function formatTimeArabic12h(hour: number, minute: number): string {
  const h = Math.max(0, Math.min(23, hour));
  const m = Math.max(0, Math.min(59, minute));
  const period = h < 12 ? 'ص' : 'م';
  const displayH = h === 0 ? 12 : h > 12 ? h - 12 : h;
  return `${displayH}:${String(m).padStart(2, '0')} ${period}`;
}

export function isWithinActiveWindow(
  currentHour: number,
  currentMinute: number,
  startHour: number,
  startMinute: number,
  endHour: number,
  endMinute: number,
  is24Hours: boolean
): boolean {
  if (is24Hours) return true;
  const startTotal = Math.max(0, Math.min(23, startHour)) * 60 + Math.max(0, Math.min(59, startMinute));
  const endTotal = Math.max(0, Math.min(23, endHour)) * 60 + Math.max(0, Math.min(59, endMinute));
  if (startTotal === endTotal) return true;
  const nowTotal = Math.max(0, Math.min(23, currentHour)) * 60 + Math.max(0, Math.min(59, currentMinute));
  return startTotal < endTotal
    ? nowTotal >= startTotal && nowTotal < endTotal
    : nowTotal >= startTotal || nowTotal < endTotal;
}
