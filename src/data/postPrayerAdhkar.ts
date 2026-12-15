import { PostPrayerDhikrItem, PostPrayerKey } from '../types/noor';

export const POST_PRAYER_META: Array<{
  id: PostPrayerKey;
  labelAr: string;
  badgeNoteAr: string;
}> = [
  { id: 'fajr', labelAr: 'بعد الفجر', badgeNoteAr: 'يتضمن أذكار الفجر الخاصة والمعوذات ٣ مرات' },
  { id: 'dhuhr', labelAr: 'بعد الظهر', badgeNoteAr: 'الأذكار المشتركة دبر الصلوات المكتوبة' },
  { id: 'asr', labelAr: 'بعد العصر', badgeNoteAr: 'الأذكار المشتركة دبر الصلوات المكتوبة' },
  { id: 'maghrib', labelAr: 'بعد المغرب', badgeNoteAr: 'يتضمن التهليل ١٠ مرات والمعوذات ٣ مرات' },
  { id: 'isha', labelAr: 'بعد العشاء', badgeNoteAr: 'الأذكار المشتركة دبر الصلوات المكتوبة' },
];

const ALL_OBLIGATORY: PostPrayerKey[] = ['fajr', 'dhuhr', 'asr', 'maghrib', 'isha'];
const FAJR_AND_MAGHRIB: PostPrayerKey[] = ['fajr', 'maghrib'];

export const POST_PRAYER_ADHKAR_CATALOG: PostPrayerDhikrItem[] = [
  {
    id: 'pp_istighfar_salam',
    titleAr: 'الاستغفار ودعاء السلام',
    text: 'أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.',
    source: 'صحيح مسلم (٥٩١)',
    targetCount: 1,
    appliesTo: ALL_OBLIGATORY,
    noteAr: 'يُقال مباشرة بعد السلام من كل صلاة مفروضة.',
  },
  {
    id: 'pp_la_manea',
    titleAr: 'التهليل والاعتراف بفضل الله',
    text: 'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ.',
    source: 'متفق عليه (البخاري ٨٤٤، مسلم ٥٩٣)',
    targetCount: 1,
    appliesTo: ALL_OBLIGATORY,
  },
  {
    id: 'pp_tahlil_ten_fajr_maghrib',
    titleAr: 'عشر تهليلات بعد الفجر والمغرب',
    text: 'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.',
    source: 'مسند أحمد وسنن الترمذي (٣٤٧٤) — حسن صحيح',
    targetCount: 10,
    appliesTo: FAJR_AND_MAGHRIB,
    noteAr: 'خاص بعد صلاتي الفجر والمغرب قبل أن يثني رجليه.',
  },
  {
    id: 'pp_fajr_ilm_rizq',
    titleAr: 'دعاء العلم النافع والرزق الطيب',
    text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْماً نَافِعاً، وَرِزْقاً طَيِّباً، وَعَمَلاً مُتَقَبَّلاً.',
    source: 'سنن ابن ماجه (٩٢٥) — صحيح',
    targetCount: 1,
    appliesTo: ['fajr'],
    noteAr: 'يُقال بعد السلام من صلاة الفجر خاصة.',
  },
  {
    id: 'pp_ajirni_min_annar',
    titleAr: 'الاستجارة من النار بعد الفجر والمغرب',
    text: 'اللَّهُمَّ أَجِرْنِي مِنَ النَّارِ.',
    source: 'سنن أبي داود (٥٠٧٩) وأحمد',
    targetCount: 7,
    appliesTo: FAJR_AND_MAGHRIB,
    noteAr: 'يُقال سبع مرات دبر صلاتي الفجر والمغرب.',
  },
  {
    id: 'pp_subhanallah_33',
    titleAr: 'التسبيح',
    text: 'سُبْحَانَ اللَّهِ',
    source: 'صحيح مسلم (٥٩٧)',
    targetCount: 33,
    appliesTo: ALL_OBLIGATORY,
    audioFileName: 'dhikr_subhanallah.mp3',
  },
  {
    id: 'pp_alhamdulillah_33',
    titleAr: 'التحميد',
    text: 'الْحَمْدُ لِلَّهِ',
    source: 'صحيح مسلم (٥٩٧)',
    targetCount: 33,
    appliesTo: ALL_OBLIGATORY,
    audioFileName: 'dhikr_alhamdulillah.mp3',
  },
  {
    id: 'pp_allahuakbar_33',
    titleAr: 'التكبير',
    text: 'اللَّهُ أَكْبَرُ',
    source: 'صحيح مسلم (٥٩٧)',
    targetCount: 33,
    appliesTo: ALL_OBLIGATORY,
    audioFileName: 'dhikr_allahuakbar.mp3',
  },
  {
    id: 'pp_tamam_100',
    titleAr: 'تمام المائة',
    text: 'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.',
    source: 'صحيح مسلم (٥٩٧) — غفرت خطاياه وإن كانت مثل زبد البحر',
    targetCount: 1,
    appliesTo: ALL_OBLIGATORY,
  },
  {
    id: 'pp_ayat_kursi',
    titleAr: 'آية الكرسي',
    text: 'اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.',
    source: 'سنن النسائي الكبرى (٩٩٢٨) — صحيح',
    targetCount: 1,
    appliesTo: ALL_OBLIGATORY,
    noteAr: 'من قرأها دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت.',
  },
  {
    id: 'pp_muawwidhat',
    titleAr: 'المعوذات (الإخلاص والفلق والناس)',
    text: 'قراءة سورة الإخلاص ﴿قُلْ هُوَ اللَّهُ أَحَدٌ﴾، وسورة الفلق ﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ﴾، وسورة الناس ﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ﴾.',
    source: 'سنن أبي داود (١٥٢٣) والترمذي — صحيح',
    targetCount: 1,
    appliesTo: ALL_OBLIGATORY,
    targetByPrayer: {
      fajr: 3,
      maghrib: 3,
    },
    noteAr: 'مرة واحدة بعد الظهر والعصر والعشاء، وثلاث مرات بعد الفجر والمغرب.',
  },
  {
    id: 'pp_aini_ala_dhikrik',
    titleAr: 'دعاء الإعانة على العبادة',
    text: 'اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.',
    source: 'سنن أبي داود (١٥٢٢) والنسائي — صحيح',
    targetCount: 1,
    appliesTo: ALL_OBLIGATORY,
  },
];

export function getPostPrayerAdhkarFor(prayer: PostPrayerKey): Array<PostPrayerDhikrItem & { resolvedTarget: number }> {
  return POST_PRAYER_ADHKAR_CATALOG.filter((item) => item.appliesTo.includes(prayer)).map((item) => ({
    ...item,
    resolvedTarget: item.targetByPrayer?.[prayer] ?? item.targetCount,
  }));
}

export function postPrayerProgressKey(prayer: PostPrayerKey, itemId: string): string {
  return `${prayer}:${itemId}`;
}
