import { CalculationMethodId, CityOption, DhikrItem, DuaItem, PrayerId, PrayerSetting } from '../types/noor';

export const APP_IDENTITY = {
  nameAr: 'نور يومك',
  sloganAr: 'اذكر الله.. تطمئن روحك',
  creatorSupplicationAr:
    'اللهم اغفر لصانع هذا التطبيق ولوالديه وأهله وإخوته، وبارك لهم في أعمارهم وأرزاقهم، واحفظهم من كل سوء، واجعل هذا العمل في ميزان حسناته.',
};

export const CREATOR_SUPPORT_DUA = {
  pageTitleAr: 'دعم صاحب التطبيق',
  titleAr: 'دُعَاءٌ لِصَانِعِ التَّطْبِيقِ وَوَالِدَيْهِ وَأَهْلِهِ وَإِخْوَتِهِ:',
  lines: [
    'اللَّهُمَّ اغْفِرْ لِصَانِعِ هَذَا التَّطْبِيقِ، وَلِوَالِدَيْهِ، وَأَهْلِهِ، وَإِخْوَتِهِ، وَارْحَمْهُمْ رَحْمَةً وَاسِعَةً.',
    'اللَّهُمَّ بَارِكْ لَهُمْ فِي أَعْمَارِهِمْ وَأَرْزَاقِهِمْ، وَأَصْلِحْ لَهُمْ شَأْنَهُمْ كُلَّهُ، وَاحْفَظْهُمْ مِنْ كُلِّ سُوءٍ وَمَكْرُوهٍ.',
    'اللَّهُمَّ أَسْعِدْ قُلُوبَهُمْ، وَاشْرَحْ صُدُورَهُمْ، وَيَسِّرْ أُمُورَهُمْ، وَاقْضِ حَوَائِجَهُمْ، وَارْزُقْهُمْ مِنْ حَيْثُ لَا يَحْتَسِبُونَ.',
    'اللَّهُمَّ اجْعَلْ هَذَا الْعَمَلَ خَالِصًا لِوَجْهِكَ الْكَرِيمِ، وَاجْعَلْهُ عِلْمًا نَافِعًا وَصَدَقَةً جَارِيَةً، وَاجْعَلْ كُلَّ مَنْ انْتَفَعَ بِهِ فِي مِيزَانِ حَسَنَاتِ صَانِعِهِ.',
    'اللَّهُمَّ لَا تَحْرِمْهُمْ أَجْرَ مَا قَدَّمُوا، وَاجْعَلْ لَهُمْ مِنْ كُلِّ هَمٍّ فَرَجًا، وَمِنْ كُلِّ ضِيقٍ مَخْرَجًا، وَارْزُقْهُمْ حُسْنَ الْخَاتِمَةِ، وَاجْمَعْهُمْ فِي جَنَّاتِ النَّعِيمِ.',
    'آمِينَ يَا رَبَّ الْعَالَمِينَ.',
  ],
  audioFileName: 'creator_support_dua.mp3',
};

export const DHIKR_NOTIFICATION_AUDIO_FILE = 'dhikr_notification.mp3';

export const CALCULATION_METHODS: Record<
  CalculationMethodId,
  { arabicName: string; fajrAngle: number; ishaAngle: number; ishaIntervalMinutes?: number }
> = {
  egyptian: { arabicName: 'الهيئة المصرية العامة للمساحة', fajrAngle: 19.5, ishaAngle: 17.5 },
  umm_al_qura: { arabicName: 'أم القرى (مكة المكرمة)', fajrAngle: 18.5, ishaAngle: 0, ishaIntervalMinutes: 90 },
  mwl: { arabicName: 'رابطة العالم الإسلامي', fajrAngle: 18.0, ishaAngle: 17.0 },
  isna: { arabicName: 'الجمعية الإسلامية لأمريكا الشمالية', fajrAngle: 15.0, ishaAngle: 15.0 },
  karachi: { arabicName: 'جامعة العلوم الإسلامية بكراتشي', fajrAngle: 18.0, ishaAngle: 18.0 },
};

export const DEFAULT_PRAYER_SETTINGS: Record<PrayerId, PrayerSetting> = {
  fajr: { prayerId: 'fajr', arabicName: 'الفجر', mode: 'full_adhan', audioFileName: 'adhan_main.mp3' },
  sunrise: { prayerId: 'sunrise', arabicName: 'الشروق', mode: 'disabled', audioFileName: '' },
  dhuhr: { prayerId: 'dhuhr', arabicName: 'الظهر', mode: 'full_adhan', audioFileName: 'adhan_main.mp3' },
  asr: { prayerId: 'asr', arabicName: 'العصر', mode: 'full_adhan', audioFileName: 'adhan_main.mp3' },
  maghrib: { prayerId: 'maghrib', arabicName: 'المغرب', mode: 'full_adhan', audioFileName: 'adhan_main.mp3' },
  isha: { prayerId: 'isha', arabicName: 'العشاء', mode: 'full_adhan', audioFileName: 'adhan_main.mp3' },
};

export const DUA_CATEGORIES: string[] = [
  'رزق وبركة',
  'الاستغفار والتوبة',
  'دعاء الوالدين',
  'دعاء الميت',
  'دعاء الشفاء',
  'دعاء الهم والكرب',
  'دعاء تفريج الهم',
  'دعاء قضاء الحاجة',
  'أذكار الصباح والمساء',
  'أدعية السفر',
  'أدعية النوم والاستيقاظ',
  'أدعية الطعام والشراب',
  'أدعية دخول وخروج المنزل',
  'أدعية الحفظ والتحصين',
  'أدعية الزواج والذرية',
  'أدعية النجاح والتوفيق',
  'أدعية يوم الجمعة',
  'أدعية رمضان',
  'أدعية الحج والعمرة',
  'أدعية القرآن الكريم',
  'أدعية السنة النبوية',
];

export const QURAN_DISCOVERY_TOPICS: Array<{ id: string; titleAr: string; refs: Array<[number, number]> }> = [
  { id: 'patience', titleAr: 'الصبر', refs: [[2, 153], [2, 155], [3, 200], [39, 10]] },
  { id: 'mercy', titleAr: 'الرحمة', refs: [[6, 54], [7, 156], [21, 107], [39, 53]] },
  { id: 'forgiveness', titleAr: 'المغفرة', refs: [[3, 135], [4, 110], [11, 3], [71, 10]] },
  { id: 'provision', titleAr: 'الرزق', refs: [[11, 6], [51, 58], [65, 2], [65, 3]] },
  { id: 'tranquility', titleAr: 'السكينة والطمأنينة', refs: [[2, 286], [13, 28], [48, 4], [94, 5]] },
  { id: 'repentance', titleAr: 'التوبة', refs: [[2, 222], [25, 70], [66, 8]] },
  { id: 'gratitude', titleAr: 'الشكر', refs: [[2, 152], [14, 7], [27, 19]] },
  { id: 'hope', titleAr: 'الرجاء وحسن الظن', refs: [[12, 87], [15, 56], [93, 5]] },
  { id: 'faith', titleAr: 'الإيمان', refs: [[2, 285], [3, 193], [49, 15]] },
  { id: 'paradise', titleAr: 'الجنة ونعيمها', refs: [[3, 133], [18, 107], [32, 17], [76, 12]] },
];

export const SUPPORTED_CITIES: CityOption[] = [
  { id: 'cairo', arabicName: 'القاهرة', countryAr: 'مصر', latitude: 30.0444, longitude: 31.2357, timeZoneOffsetHours: 2, defaultMethod: 'egyptian' },
  { id: 'alex', arabicName: 'الإسكندرية', countryAr: 'مصر', latitude: 31.2001, longitude: 29.9187, timeZoneOffsetHours: 2, defaultMethod: 'egyptian' },
  { id: 'giza', arabicName: 'الجيزة', countryAr: 'مصر', latitude: 30.0131, longitude: 31.2089, timeZoneOffsetHours: 2, defaultMethod: 'egyptian' },
  { id: 'mansoura', arabicName: 'المنصورة', countryAr: 'مصر', latitude: 31.0409, longitude: 31.3785, timeZoneOffsetHours: 2, defaultMethod: 'egyptian' },
  { id: 'aswan', arabicName: 'أسوان', countryAr: 'مصر', latitude: 24.0889, longitude: 32.8998, timeZoneOffsetHours: 2, defaultMethod: 'egyptian' },
  { id: 'makkah', arabicName: 'مكة المكرمة', countryAr: 'السعودية', latitude: 21.4225, longitude: 39.8262, timeZoneOffsetHours: 3, defaultMethod: 'umm_al_qura' },
  { id: 'madinah', arabicName: 'المدينة المنورة', countryAr: 'السعودية', latitude: 24.4672, longitude: 39.6111, timeZoneOffsetHours: 3, defaultMethod: 'umm_al_qura' },
  { id: 'riyadh', arabicName: 'الرياض', countryAr: 'السعودية', latitude: 24.7136, longitude: 46.6753, timeZoneOffsetHours: 3, defaultMethod: 'umm_al_qura' },
  { id: 'dubai', arabicName: 'دبي', countryAr: 'الإمارات', latitude: 25.2048, longitude: 55.2708, timeZoneOffsetHours: 4, defaultMethod: 'umm_al_qura' },
  { id: 'amman', arabicName: 'عمّان', countryAr: 'الأردن', latitude: 31.9454, longitude: 35.9284, timeZoneOffsetHours: 3, defaultMethod: 'mwl' },
  { id: 'jerusalem', arabicName: 'القدس', countryAr: 'فلسطين', latitude: 31.7683, longitude: 35.2137, timeZoneOffsetHours: 2, defaultMethod: 'mwl' },
  { id: 'istanbul', arabicName: 'إسطنبول', countryAr: 'تركيا', latitude: 41.0082, longitude: 28.9784, timeZoneOffsetHours: 3, defaultMethod: 'mwl' },
  { id: 'london', arabicName: 'لندن', countryAr: 'المملكة المتحدة', latitude: 51.5072, longitude: -0.1276, timeZoneOffsetHours: 0, defaultMethod: 'mwl' },
  { id: 'newyork', arabicName: 'نيويورك', countryAr: 'الولايات المتحدة', latitude: 40.7128, longitude: -74.006, timeZoneOffsetHours: -5, defaultMethod: 'isna' },
];

export const INITIAL_ADHKAR: DhikrItem[] = [
  {
    id: 'dhikr_subhanallah',
    text: 'سُبْحَانَ اللَّهِ',
    category: 'التسبيح',
    source: 'السنة النبوية (التسبيح المطلق ودبر الصلوات)',
    suggestedTarget: 33,
    customTarget: 33,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_subhanallah.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_alhamdulillah',
    text: 'الْحَمْدُ لِلَّهِ',
    category: 'التحميد',
    source: 'صحيح مسلم (والحمد لله تملأ الميزان)',
    suggestedTarget: 33,
    customTarget: 33,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_alhamdulillah.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_allahuakbar',
    text: 'اللَّهُ أَكْبَرُ',
    category: 'التكبير',
    source: 'السنة النبوية',
    suggestedTarget: 34,
    customTarget: 34,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_allahuakbar.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_tahlil',
    text: 'لَا إِلَٰهَ إِلَّا اللَّهُ',
    category: 'التهليل',
    source: 'سنن الترمذي وابن ماجه (أفضل الذكر لا إله إلا الله)',
    suggestedTarget: 100,
    customTarget: 100,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: true,
    audioFileName: 'dhikr_tahlil.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_hawqala',
    text: 'لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ',
    category: 'كنوز الجنة',
    source: 'صحيح البخاري وصحيح مسلم (كنز من كنوز الجنة)',
    suggestedTarget: 33,
    customTarget: 33,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_hawqala.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_tasbih_combined',
    text: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ',
    category: 'التسبيح',
    source: 'صحيح البخاري وصحيح مسلم (كلمتان خفيفتان على اللسان ثقيلتان في الميزان)',
    suggestedTarget: 33,
    customTarget: 33,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: true,
    audioFileName: 'dhikr_tasbih_combined.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_salat_nabi_short',
    text: 'صَلِّ عَلَى النَّبِيِّ ﷺ',
    category: 'الصلاة على النبي',
    source: 'تذكير بالصلاة على رسول الله ﷺ (العدد اختياري)',
    suggestedTarget: 10,
    customTarget: 10,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_salat_nabi_short.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_salat_nabi_full',
    text: 'اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ',
    category: 'الصلاة على النبي',
    source: 'صيغة مشروعة للصلاة والسلام على النبي ﷺ',
    suggestedTarget: 10,
    customTarget: 10,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: true,
    audioFileName: 'dhikr_salat_nabi_full.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_istighfar',
    text: 'أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ',
    category: 'الاستغفار',
    source: 'الاستغفار العام (العدد اختياري غير ملزم)',
    suggestedTarget: 100,
    customTarget: 100,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_istighfar.mp3',
    includeInRandomReminder: true,
  },
  {
    id: 'dhikr_maghfirah',
    text: 'اللَّهُمَّ اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ وَالْمُؤْمِنَاتِ الْأَحْيَاءِ مِنْهُمْ وَالْأَمْوَاتِ',
    category: 'الدعاء والمغفرة',
    source: 'دعاء جامع مأثور المعنى (العدد اختياري)',
    suggestedTarget: 3,
    customTarget: 3,
    currentCount: 0,
    totalCompleted: 0,
    isFavorite: false,
    audioFileName: 'dhikr_maghfirah.mp3',
    includeInRandomReminder: true,
  },
];

export const INITIAL_DUAS: DuaItem[] = [
  // رزق وبركة
  { id: 'dua_rizq_01', category: 'رزق وبركة', title: 'دعاء طلب الرزق الحلال', text: 'اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ', source: 'السنة النبوية', reference: 'سنن الترمذي (3563)', explanation: 'دعاء جامع لطلب الكفاية بالحلال والاستغناء بفضل الله.', isFavorite: false, audioFileName: 'dua_rizq_01.mp3' },
  { id: 'dua_rizq_02', category: 'رزق وبركة', title: 'دعاء الرزق الطيب والعمل المتقبل', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا', source: 'السنة النبوية', reference: 'سنن ابن ماجه (925) — صحيح', explanation: 'كان النبي ﷺ يقوله بعد السلام من صلاة الصبح.', isFavorite: false, audioFileName: '' },
  { id: 'dua_rizq_03', category: 'رزق وبركة', title: 'دعاء نبي الله موسى لطلب الخير', text: 'رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ', source: 'القرآن الكريم', reference: 'سورة القصص - الآية 24', explanation: 'دعاء مبارك لطلب الرزق والخير والفرج من الله وحده.', isFavorite: true, audioFileName: '' },
  { id: 'dua_rizq_04', category: 'رزق وبركة', title: 'دعاء البركة والهدى والتقى والعفاف', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى', source: 'السنة النبوية', reference: 'صحيح مسلم (2721)', explanation: 'طلب الغنى النفساني والبركة في الرزق مع الهداية والتقوى.', isFavorite: false, audioFileName: '' },

  // الاستغفار والتوبة
  { id: 'dua_istighfar_01', category: 'الاستغفار والتوبة', title: 'سيد الاستغفار', text: 'اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ', source: 'السنة النبوية', reference: 'صحيح البخاري (6306)', explanation: 'أفضل صيغ الاستغفار صباحاً ومساءً.', isFavorite: true, audioFileName: 'dua_istighfar_01.mp3' },
  { id: 'dua_istighfar_02', category: 'الاستغفار والتوبة', title: 'دعاء آدم وحواء عليهما السلام', text: 'رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ', source: 'القرآن الكريم', reference: 'سورة الأعراف - الآية 23', explanation: 'أول دعاء بالتوبة والإنابة ورد في القرآن الكريم.', isFavorite: false, audioFileName: '' },
  { id: 'dua_istighfar_03', category: 'الاستغفار والتوبة', title: 'دعاء المغفرة الشاملة', text: 'اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ', source: 'السنة النبوية', reference: 'صحيح مسلم (483)', explanation: 'كان النبي ﷺ يقوله في سجوده.', isFavorite: false, audioFileName: '' },
  { id: 'dua_istighfar_04', category: 'الاستغفار والتوبة', title: 'دعاء طلب العفو والغفران', text: 'اللَّهُمَّ اغْفِرْ لِي خَطِيئَتِي وَجَهْلِي، وَإِسْرَافِي فِي أَمْرِي، وَمَا أَنْتَ أَعْلَمُ بِهِ مِنِّي، اللَّهُمَّ اغْفِرْ لِي جِدِّي وَهَزْلِي، وَخَطَئِي وَعَمْدِي، وَكُلُّ ذَلِكَ عِنْدِي', source: 'السنة النبوية', reference: 'صحيح البخاري (6398) ومسلم (2719)', explanation: 'اعتراف تام بضعف العبد وطلب مغفرة شاملة من الله.', isFavorite: false, audioFileName: '' },

  // دعاء الوالدين
  { id: 'dua_parents_01', category: 'دعاء الوالدين', title: 'الدعاء للوالدين بالرحمة', text: 'رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا', source: 'القرآن الكريم', reference: 'سورة الإسراء - الآية 24', explanation: 'دعاء قرآني مبارك للوالدين أحياءً وأمواتاً.', isFavorite: true, audioFileName: 'dua_parents_01.mp3' },
  { id: 'dua_parents_02', category: 'دعاء الوالدين', title: 'الدعاء بالمغفرة والرحمة للوالدين', text: 'رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا', source: 'دعاء جامع للوالدين', reference: 'مستفاد من القرآن الكريم (نوح: 28 والإسراء: 24)', explanation: 'جمع بين طلب المغفرة للوالدين والدعاء لهما بالرحمة.', isFavorite: false, audioFileName: 'dua_parents_02.mp3' },
  { id: 'dua_parents_03', category: 'دعاء الوالدين', title: 'دعاء إبراهيم عليه السلام للوالدين والمؤمنين', text: 'رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ', source: 'القرآن الكريم', reference: 'سورة إبراهيم - الآية 41', explanation: 'دعاء كريم للمغفرة يوم القيامة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_parents_04', category: 'دعاء الوالدين', title: 'دعاء الشكر على نعمة الوالدين', text: 'رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَى وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَدْخِلْنِي بِرَحْمَتِكَ فِي عِبَادِكَ الصَّالِحِينَ', source: 'القرآن الكريم', reference: 'سورة النمل - الآية 19', explanation: 'دعاء نبي الله سليمان عليه السلام.', isFavorite: false, audioFileName: '' },

  // دعاء الميت
  { id: 'dua_mayyit_01', category: 'دعاء الميت', title: 'الدعاء للمتوفى بالمغفرة', text: 'اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ، وَعَافِهِ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهُ، وَوَسِّعْ مُدْخَلَهُ، وَاغْسِلْهُ بِالْمَاءِ وَالثَّلْجِ وَالْبَرَدِ', source: 'السنة النبوية', reference: 'صحيح مسلم (963)', explanation: 'من أثبت الأدعية النبوية للميت.', isFavorite: false, audioFileName: 'dua_mayyit_01.mp3' },
  { id: 'dua_mayyit_02', category: 'دعاء الميت', title: 'الدعاء لأحياء المسلمين وأمواتهم', text: 'اللَّهُمَّ اغْفِرْ لِحَيِّنَا وَمَيِّتِنَا، وَشَاهِدِنَا وَغَائِبِنَا، وَصَغِيرِنَا وَكَبِيرِنَا، وَذَكَرِنَا وَأُنْثَانَا', source: 'السنة النبوية', reference: 'سنن أبي داود (3201) والترمذي (1024)', explanation: 'دعاء جامع في صلاة الجنازة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_mayyit_03', category: 'دعاء الميت', title: 'دعاء الرحمة لمن سبقونا بالإيمان', text: 'رَبَّنَا اغْفِرْ لَنَا وَلِإِخْوَانِنَا الَّذِينَ سَبَقُونَا بِالْإِيمَانِ وَلَا تَجْعَلْ فِي قُلُوبِنَا غِلًّا لِّلَّذِينَ آمَنُوا رَبَّنَا إِنَّكَ رَءُوفٌ رَّحِيمٌ', source: 'القرآن الكريم', reference: 'سورة الحشر - الآية 10', explanation: 'وفاء ودعاء صالح لكل المؤمنين السابقين.', isFavorite: false, audioFileName: '' },

  // دعاء الشفاء
  { id: 'dua_shifa_01', category: 'دعاء الشفاء', title: 'دعاء شفاء المريض', text: 'اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا', source: 'السنة النبوية', reference: 'صحيح البخاري (5743)', explanation: 'دعاء مأثور لعيادة المريض وطلب الشفاء التام.', isFavorite: false, audioFileName: 'dua_shifa_01.mp3' },
  { id: 'dua_shifa_02', category: 'دعاء الشفاء', title: 'دعاء نبي الله أيوب عليه السلام', text: 'أَنِّي مَسَّنِيَ الضُّرُّ وَأَنتَ أَرْحَمُ الرَّاحِمِينَ', source: 'القرآن الكريم', reference: 'سورة الأنبياء - الآية 83', explanation: 'نداء صادق لرفع المرض والبلاء برحمة الله.', isFavorite: false, audioFileName: '' },
  { id: 'dua_shifa_03', category: 'دعاء الشفاء', title: 'دعاء العافية سبع مرات عند المريض', text: 'أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ', source: 'السنة النبوية', reference: 'سنن أبي داود (3106) والترمذي (2083)', explanation: 'تُقال سبع مرات عند عيادة المريض.', isFavorite: false, audioFileName: '' },
  { id: 'dua_shifa_04', category: 'دعاء الشفاء', title: 'الرقية على موضع الألم', text: 'بِسْمِ اللَّهِ (ثَلَاثًا)، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ (سَبْعًا)', source: 'السنة النبوية', reference: 'صحيح مسلم (2202)', explanation: 'يضع يده على موضع الألم ويدعو بهذا الدعاء.', isFavorite: false, audioFileName: '' },

  // دعاء الهم والكرب
  { id: 'dua_hamm_01', category: 'دعاء الهم والكرب', title: 'دعاء الكرب الشديد', text: 'لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ', source: 'السنة النبوية', reference: 'صحيح البخاري (6346) ومسلم (2730)', explanation: 'كان النبي ﷺ يدعو به عند الكرب.', isFavorite: false, audioFileName: 'dua_hamm_01.mp3' },
  { id: 'dua_yunus_01', category: 'دعاء الهم والكرب', title: 'دعاء ذي النون (نبي الله يونس عليه السلام)', text: 'لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ', source: 'القرآن الكريم والسنة النبوية', reference: 'سورة الأنبياء (87) · سنن الترمذي (3505)', explanation: 'قال النبي ﷺ: لم يدعُ بها رجل مسلم في شيء قط إلا استجاب الله له.', isFavorite: true, audioFileName: 'dua_yunus_01.mp3' },
  { id: 'dua_hamm_02', category: 'دعاء الهم والكرب', title: 'دعاء الكرب: اللهم رحمتك أرجو', text: 'اللَّهُمَّ رَحْمَتَكَ أَرْجُو، فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لَا إِلَهَ إِلَّا أَنْتَ', source: 'السنة النبوية', reference: 'سنن أبي داود (5090)', explanation: 'دعوات المكروب المأثورة عن النبي ﷺ.', isFavorite: false, audioFileName: '' },
  { id: 'dua_hamm_03', category: 'دعاء الهم والكرب', title: 'حسبنا الله ونعم الوكيل', text: 'اللَّهُ، اللَّهُ رَبِّي، لَا أُشْرِكُ بِهِ شَيْئًا', source: 'السنة النبوية', reference: 'سنن أبي داود (1525)', explanation: 'علمه النبي ﷺ عند الكرب والضيق.', isFavorite: false, audioFileName: '' },

  // دعاء تفريج الهم
  { id: 'dua_tafreej_01', category: 'دعاء تفريج الهم', title: 'دعاء تفريج الهم والحزن', text: 'اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ', source: 'السنة النبوية', reference: 'صحيح البخاري (6369)', explanation: 'استعاذة نبوية جامعة من أسباب ضيق الصدر.', isFavorite: false, audioFileName: 'dua_tafreej_01.mp3' },
  { id: 'dua_tamaninah_01', category: 'دعاء تفريج الهم', title: 'دعاء طمأنينة القلب وسعة الرزق', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ طُمَأْنِينَةَ الْقَلْبِ وَرَاحَةَ النَّفْسِ وَسَعَةَ الرِّزْقِ وَحُسْنَ الْخَاتِمَةِ', source: 'دعاء مأثور المعنى', reference: 'من الأدعية الجامعة المباركة', explanation: 'دعاء جامع لسكينة القلب وراحة النفس وسعة الرزق وحسن الختام.', isFavorite: true, audioFileName: 'dua_tamaninah_01.mp3' },
  { id: 'dua_tafreej_02', category: 'دعاء تفريج الهم', title: 'دعاء إذهاب الهم والحزن وجعل القرآن ربيع القلب', text: 'اللَّهُمَّ إِنِّي عَبْدُكَ، وَابْنُ عَبْدِكَ، وَابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ... أَنْ تَجْعَلَ الْقُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجَلَاءَ حُزْنِي، وَذَهَابَ هَمِّي', source: 'السنة النبوية', reference: 'مسند أحمد (3712) — صحيح', explanation: 'وعد النبي ﷺ بأن يبدل الله همّ قائله فرجاً.', isFavorite: true, audioFileName: '' },
  { id: 'dua_tafreej_03', category: 'دعاء تفريج الهم', title: 'دعاء أصحاب الكهف للرحمة والرشد', text: 'رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا', source: 'القرآن الكريم', reference: 'سورة الكهف - الآية 10', explanation: 'طلب الرحمة والتوفيق لخير الأمور.', isFavorite: false, audioFileName: '' },

  // دعاء قضاء الحاجة
  { id: 'dua_hajah_01', category: 'دعاء قضاء الحاجة', title: 'دعاء الاستغاثة وتفويض الأمر', text: 'يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ', source: 'السنة النبوية', reference: 'سنن النسائي الكبرى (10405)', explanation: 'دعاء التوكل والاستعانة بالله في قضاء الحوائج.', isFavorite: false, audioFileName: 'dua_hajah_01.mp3' },
  { id: 'dua_hajah_02', category: 'دعاء قضاء الحاجة', title: 'دعاء التيسير في الأمور الصعبة', text: 'اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا', source: 'السنة النبوية', reference: 'صحيح ابن حبان (974)', explanation: 'يُقال عند مواجهة أي أمر صعب أو مهمة مهمة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_hajah_03', category: 'دعاء قضاء الحاجة', title: 'دعاء قضاء الدين وتيسير الرزق', text: 'اللَّهُمَّ مَالِكَ الْمُلْكِ تُؤْتِي الْمُلْكَ مَن تَشَاءُ وَتَنزِعُ الْمُلْكَ مِمَّن تَشَاءُ، رَحْمَنَ الدُّنْيَا وَالْآخِرَةِ وَرَحِيمَهُمَا، ارْحَمْنِي رَحْمَةً تُغْنِينِي بِهَا عَنْ رَحْمَةِ مَنْ سِوَاكَ', source: 'السنة النبوية', reference: 'المعجم الصغير للطبراني (558) — حسن', explanation: 'مأثور لقضاء الدين والحوائج.', isFavorite: false, audioFileName: '' },

  // أذكار الصباح والمساء
  { id: 'dua_sabah_01', category: 'أذكار الصباح والمساء', title: 'ذكر الإصباح والإمساء', text: 'أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ', source: 'السنة النبوية', reference: 'صحيح مسلم (2723)', explanation: 'وفي المساء يُقال: أمسينا وأمسى الملك لله.', isFavorite: false, audioFileName: 'dua_sabah_01.mp3' },
  { id: 'dua_sabah_02', category: 'أذكار الصباح والمساء', title: 'دعاء العفو والعافية في الدنيا والآخرة', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي', source: 'السنة النبوية', reference: 'سنن أبي داود (5074)', explanation: 'لم يكن النبي ﷺ يدع هذه الدعوات حين يمسي وحين يصبح.', isFavorite: false, audioFileName: '' },
  { id: 'dua_sabah_03', category: 'أذكار الصباح والمساء', title: 'اللهم عالم الغيب والشهادة', text: 'اللَّهُمَّ عَالِمَ الْغَيْبِ وَالشَّهَادَةِ، فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ، أَعُوذُ بِكَ مِنْ شَرِّ نَفْسِي وَمِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ', source: 'السنة النبوية', reference: 'سنن الترمذي (3392)', explanation: 'يُقال صباحاً ومساءً وعند أخذ المضجع.', isFavorite: false, audioFileName: '' },
  { id: 'dua_sabah_04', category: 'أذكار الصباح والمساء', title: 'رضيت بالله رباً وبالإسلام ديناً', text: 'رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا', source: 'السنة النبوية', reference: 'سنن أبي داود (5072)', explanation: 'تُقال ثلاث مرات صباحاً ومساءً.', isFavorite: false, audioFileName: '' },

  // أدعية السفر
  { id: 'dua_safar_01', category: 'أدعية السفر', title: 'دعاء السفر والركوب', text: 'سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ', source: 'السنة النبوية', reference: 'صحيح مسلم (1342)', explanation: 'سنة ثابتة عند بدء السفر.', isFavorite: false, audioFileName: 'dua_safar_01.mp3' },
  { id: 'dua_safar_02', category: 'أدعية السفر', title: 'دعاء الرجوع من السفر', text: 'آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ', source: 'السنة النبوية', reference: 'صحيح مسلم (1342)', explanation: 'يُزاد هذا الذكر عند القفول والعودة من السفر.', isFavorite: false, audioFileName: '' },
  { id: 'dua_safar_03', category: 'أدعية السفر', title: 'دعاء نزول المنزل والمكان الجديد', text: 'رَبِّ أَنزِلْنِي مُنزَلًا مُّبَارَكًا وَأَنتَ خَيْرُ الْمُنزِلِينَ', source: 'القرآن الكريم', reference: 'سورة المؤمنون - الآية 29', explanation: 'دعاء قرآني مبارك عند الاستقرار في مكان جديد أو السفر.', isFavorite: false, audioFileName: '' },

  // أدعية النوم والاستيقاظ
  { id: 'dua_nawm_01', category: 'أدعية النوم والاستيقاظ', title: 'دعاء النوم', text: 'بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا', source: 'السنة النبوية', reference: 'صحيح البخاري (6324)', explanation: 'يُقال عند أخذ المضجع للنوم.', isFavorite: false, audioFileName: 'dua_nawm_01.mp3' },
  { id: 'dua_nawm_02', category: 'أدعية النوم والاستيقاظ', title: 'دعاء الاستيقاظ من النوم', text: 'الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ', source: 'السنة النبوية', reference: 'صحيح البخاري (6324)', explanation: 'أول ما يُقال عند الاستيقاظ صباحاً.', isFavorite: false, audioFileName: '' },
  { id: 'dua_nawm_03', category: 'أدعية النوم والاستيقاظ', title: 'دعاء قبل النوم للوقاية من العذاب', text: 'اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ', source: 'السنة النبوية', reference: 'سنن أبي داود (5045)', explanation: 'كان النبي ﷺ يضع يده تحت خده الأيمن ويقولها ثلاثاً.', isFavorite: false, audioFileName: '' },

  // أدعية الطعام والشراب
  { id: 'dua_taam_01', category: 'أدعية الطعام والشراب', title: 'دعاء الفراغ من الطعام', text: 'الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ', source: 'السنة النبوية', reference: 'سنن أبي داود (4023) والترمذي (3458)', explanation: 'يُقال بعد الفراغ من الطعام والشراب.', isFavorite: false, audioFileName: 'dua_taam_01.mp3' },
  { id: 'dua_taam_02', category: 'أدعية الطعام والشراب', title: 'الدعاء لصاحب الضيافة', text: 'اللَّهُمَّ بَارِكْ لَهُمْ فِيمَا رَزَقْتَهُمْ، وَاغْفِرْ لَهُمْ وَارْحَمْهُمْ', source: 'السنة النبوية', reference: 'صحيح مسلم (2042)', explanation: 'يُقال بعد تناول الطعام عند الضيافة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_taam_03', category: 'أدعية الطعام والشراب', title: 'دعاء نسيان التسمية في أول الطعام', text: 'بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ', source: 'السنة النبوية', reference: 'سنن أبي داود (3767) والترمذي (1858)', explanation: 'إذا نسي التسمية قبل الأكل ثم تذكر.', isFavorite: false, audioFileName: '' },

  // أدعية دخول وخروج المنزل
  { id: 'dua_manzil_01', category: 'أدعية دخول وخروج المنزل', title: 'دعاء الخروج من المنزل', text: 'بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ', source: 'السنة النبوية', reference: 'سنن أبي داود (5095) والترمذي (3426)', explanation: 'يُقال عند الخروج من البيت فيُهدى ويُكفى ويُوقى.', isFavorite: false, audioFileName: 'dua_manzil_01.mp3' },
  { id: 'dua_manzil_02', category: 'أدعية دخول وخروج المنزل', title: 'دعاء الاستعاذة عند الخروج', text: 'اللَّهُمَّ إِنِّي أَعُوذُ بِكَ أَنْ أَضِلَّ أَوْ أُضَلَّ، أَوْ أَزِلَّ أَوْ أُزَلَّ، أَوْ أَظْلِمَ أَوْ أُظْلَمَ، أَوْ أَجْهَلَ أَوْ يُجْهَلَ عَلَيَّ', source: 'السنة النبوية', reference: 'سنن أبي داود (5094) والترمذي (3427)', explanation: 'دعاء النبي ﷺ كلما خرج من بيته.', isFavorite: false, audioFileName: '' },
  { id: 'dua_manzil_03', category: 'أدعية دخول وخروج المنزل', title: 'دعاء دخول المنزل', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَوْلِجِ وَخَيْرَ الْمَخْرَجِ، بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا', source: 'السنة النبوية', reference: 'سنن أبي داود (5096)', explanation: 'ثم يسلم على أهله ببركة.', isFavorite: false, audioFileName: '' },

  // أدعية الحفظ والتحصين
  { id: 'dua_hifz_01', category: 'أدعية الحفظ والتحصين', title: 'دعاء التحصين اليومي', text: 'بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ', source: 'السنة النبوية', reference: 'سنن أبي داود (5088) والترمذي (3388)', explanation: 'يُستحب ثلاث مرات صباحاً ومساءً للحفظ.', isFavorite: false, audioFileName: 'dua_hifz_01.mp3' },
  { id: 'dua_hifz_02', category: 'أدعية الحفظ والتحصين', title: 'التحصين بكلمات الله التامات', text: 'أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ', source: 'السنة النبوية', reference: 'صحيح مسلم (2709)', explanation: 'وقاية بإذن الله من كل أذى.', isFavorite: false, audioFileName: '' },
  { id: 'dua_hifz_03', category: 'أدعية الحفظ والتحصين', title: 'الاستعاذة من همزات الشياطين', text: 'رَّبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ، وَأَعُوذُ بِكَ رَبِّ أَن يَحْضُرُونِ', source: 'القرآن الكريم', reference: 'سورة المؤمنون - الآيات 97-98', explanation: 'حفظ من وساوس الشيطان ومكايده.', isFavorite: false, audioFileName: '' },

  // أدعية الزواج والذرية
  { id: 'dua_zawaj_01', category: 'أدعية الزواج والذرية', title: 'دعاء صلاح الزوج والذرية', text: 'رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا', source: 'القرآن الكريم', reference: 'سورة الفرقان - الآية 74', explanation: 'دعاء قرآني للأسرة الصالحة.', isFavorite: false, audioFileName: 'dua_zawaj_01.mp3' },
  { id: 'dua_zawaj_02', category: 'أدعية الزواج والذرية', title: 'دعاء نبي الله زكريا عليه السلام للذرية', text: 'رَبِّ لَا تَذَرْنِي فَرْدًا وَأَنتَ خَيْرُ الْوَارِثِينَ', source: 'القرآن الكريم', reference: 'سورة الأنبياء - الآية 89', explanation: 'دعاء مبارك لطلب الذرية الصالحة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_zawaj_03', category: 'أدعية الزواج والذرية', title: 'دعاء إقامة الصلاة للذرية', text: 'رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ', source: 'القرآن الكريم', reference: 'سورة إبراهيم - الآية 40', explanation: 'دعاء إبراهيم عليه السلام بصلاح الأبناء على طاعة الله.', isFavorite: false, audioFileName: '' },
  { id: 'dua_zawaj_04', category: 'أدعية الزواج والذرية', title: 'دعاء طلب الولد الصالح', text: 'رَبِّ هَبْ لِي مِنَ الصَّالِحِينَ', source: 'القرآن الكريم', reference: 'سورة الصافات - الآية 100', explanation: 'دعاء قصير وجامع للصلاح والذرية الطيبة.', isFavorite: false, audioFileName: '' },

  // أدعية النجاح والتوفيق
  { id: 'dua_najah_01', category: 'أدعية النجاح والتوفيق', title: 'دعاء شرح الصدر والتيسير', text: 'رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي يَفْقَهُوا قَوْلِي', source: 'القرآن الكريم', reference: 'سورة طه - الآيات 25-28', explanation: 'دعاء نبي الله موسى عليه السلام للتوفيق والبيان.', isFavorite: false, audioFileName: 'dua_najah_01.mp3' },
  { id: 'dua_najah_02', category: 'أدعية النجاح والتوفيق', title: 'دعاء طلب الزيادة في العلم', text: 'رَّبِّ زِدْنِي عِلْمًا', source: 'القرآن الكريم', reference: 'سورة طه - الآية 114', explanation: 'خير ما يُسأل به التوفيق في طلب العلم والدراسة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_najah_03', category: 'أدعية النجاح والتوفيق', title: 'دعاء مدخل الصدق ومخرج الصدق', text: 'رَّبِّ أَدْخِلْنِي مُدْخَلَ صِدْقٍ وَأَخْرِجْنِي مُخْرَجَ صِدْقٍ وَاجْعَل لِّي مِن لَّدُنكَ سُلْطَانًا نَّصِيرًا', source: 'القرآن الكريم', reference: 'سورة الإسراء - الآية 80', explanation: 'دعاء التوفيق في كل عمل ومشروع واختبار.', isFavorite: false, audioFileName: '' },

  // أدعية يوم الجمعة
  { id: 'dua_jumuah_01', category: 'أدعية يوم الجمعة', title: 'الصلاة الإبراهيمية يوم الجمعة', text: 'اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ', source: 'السنة النبوية', reference: 'صحيح البخاري (3370) ومسلم (406)', explanation: 'يُستحب الإكثار من الصلاة على النبي ﷺ يوم الجمعة.', isFavorite: false, audioFileName: 'dua_jumuah_01.mp3' },
  { id: 'dua_jumuah_02', category: 'أدعية يوم الجمعة', title: 'دعاء ساعة الإجابة: يا حي يا قيوم', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ بِأَنَّ لَكَ الْحَمْدَ، لَا إِلَهَ إِلَّا أَنْتَ الْحَنَّانُ الْمَنَّانُ، بَدِيعُ السَّمَاوَاتِ وَالْأَرْضِ، يَا ذَا الْجَلَالِ وَالْإِكْرَامِ، يَا حَيُّ يَا قَيُّومُ', source: 'السنة النبوية', reference: 'سنن أبي داود (1495) والنسائي (1300)', explanation: 'قال النبي ﷺ: لقد دعا الله باسمه العظيم.', isFavorite: false, audioFileName: '' },
  { id: 'dua_jumuah_03', category: 'أدعية يوم الجمعة', title: 'دعاء الهداية والبركة في يوم الجمعة', text: 'اللَّهُمَّ اهْدِنِي وَسَدِّدْنِي، وَاغْفِرْ لِي وَلِوَالِدَيَّ وَلِجَمِيعِ الْمُسْلِمِينَ، وَاجْعَلْ لَنَا فِي هَذَا الْيَوْمِ فَرَجًا وَرِزْقًا وَقَبُولًا', source: 'دعاء مأثور المعنى', reference: 'صحيح مسلم (2725) للهدى والسداد', explanation: 'يُستحب تحري ساعة الإجابة بعد العصر من يوم الجمعة.', isFavorite: false, audioFileName: '' },

  // أدعية رمضان
  { id: 'dua_ramadan_01', category: 'أدعية رمضان', title: 'دعاء العفو في ليلة القدر', text: 'اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي', source: 'السنة النبوية', reference: 'سنن الترمذي (3513) وابن ماجه (3850)', explanation: 'أوصى به النبي ﷺ عائشة رضي الله عنها في ليلة القدر.', isFavorite: false, audioFileName: 'dua_ramadan_01.mp3' },
  { id: 'dua_ramadan_02', category: 'أدعية رمضان', title: 'دعاء عند الإفطار', text: 'ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ', source: 'السنة النبوية', reference: 'سنن أبي داود (2357) — حسن', explanation: 'يُقال بعد أن يفطر الصائم.', isFavorite: false, audioFileName: '' },
  { id: 'dua_ramadan_03', category: 'أدعية رمضان', title: 'دعاء الإعانة على الذكر والشكر وحسن العبادة', text: 'اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ', source: 'السنة النبوية', reference: 'سنن أبي داود (1522) — صحيح', explanation: 'أوصى به النبي ﷺ معاذ بن جبل دبر كل صلاة وفي سائر الأيام.', isFavorite: true, audioFileName: '' },

  // أدعية الحج والعمرة
  { id: 'dua_hajj_01', category: 'أدعية الحج والعمرة', title: 'التلبية', text: 'لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ', source: 'السنة النبوية', reference: 'صحيح البخاري (1549) ومسلم (1184)', explanation: 'شعار الحج والعمرة وإفراد التوحيد لله.', isFavorite: false, audioFileName: 'dua_hajj_01.mp3' },
  { id: 'dua_hajj_02', category: 'أدعية الحج والعمرة', title: 'خير دعاء يوم عرفة', text: 'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ', source: 'السنة النبوية', reference: 'سنن الترمذي (3585)', explanation: 'خير ما قاله النبي ﷺ والنبيون من قبله يوم عرفة.', isFavorite: false, audioFileName: '' },
  { id: 'dua_hajj_03', category: 'أدعية الحج والعمرة', title: 'دعاء الطواف بين الركن اليماني والحجر الأسود', text: 'رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ', source: 'القرآن الكريم والسنة', reference: 'سورة البقرة (201) · سنن أبي داود (1892)', explanation: 'ثبت عن النبي ﷺ في الطواف بين الركنين.', isFavorite: false, audioFileName: '' },

  // أدعية القرآن الكريم
  { id: 'dua_quran_01', category: 'أدعية القرآن الكريم', title: 'الدعاء الجامع لخيري الدنيا والآخرة', text: 'رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ', source: 'القرآن الكريم', reference: 'سورة البقرة - الآية 201', explanation: 'من أكثر الأدعية التي كان يدعو بها النبي ﷺ.', isFavorite: false, audioFileName: 'dua_quran_01.mp3' },
  { id: 'dua_quran_02', category: 'أدعية القرآن الكريم', title: 'دعاء ثبات القلب على الهداية', text: 'رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ', source: 'القرآن الكريم', reference: 'سورة آل عمران - الآية 8', explanation: 'دعاء الراسخين في العلم لطلب الثبات والرحمة.', isFavorite: true, audioFileName: '' },
  { id: 'dua_quran_03', category: 'أدعية القرآن الكريم', title: 'دعاء ختام سورة البقرة', text: 'رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ', source: 'القرآن الكريم', reference: 'سورة البقرة - الآية 286', explanation: 'أعطاه الله لنبيه ليلة المعراج وقال لكل دعوة: قد فعلتُ.', isFavorite: true, audioFileName: '' },
  { id: 'dua_quran_04', category: 'أدعية القرآن الكريم', title: 'دعاء التوكل والإنابة', text: 'رَّبَّنَا عَلَيْكَ تَوَكَّلْنَا وَإِلَيْكَ أَنَبْنَا وَإِلَيْكَ الْمَصِيرُ', source: 'القرآن الكريم', reference: 'سورة الممتحنة - الآية 4', explanation: 'من أدعية إبراهيم عليه السلام والذين معه.', isFavorite: false, audioFileName: '' },
  { id: 'dua_quran_05', category: 'أدعية القرآن الكريم', title: 'دعاء صرف عذاب جهنم', text: 'رَبَّنَا اصْرِفْ عَنَّا عَذَابَ جَهَنَّمَ ۖ إِنَّ عَذَابَهَا كَانَ غَرَامًا', source: 'القرآن الكريم', reference: 'سورة الفرقان - الآية 65', explanation: 'من دعاء عباد الرحمن في القرآن الكريم.', isFavorite: false, audioFileName: '' },

  // أدعية السنة النبوية
  { id: 'dua_sunnah_01', category: 'أدعية السنة النبوية', title: 'دعاء الثبات على الدين', text: 'يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ', source: 'السنة النبوية', reference: 'سنن الترمذي (2140)', explanation: 'كان النبي ﷺ يكثر من هذا الدعاء طلباً للثبات.', isFavorite: false, audioFileName: 'dua_sunnah_01.mp3' },
  { id: 'dua_sunnah_02', category: 'أدعية السنة النبوية', title: 'دعاء إصلاح الدين والدنيا والآخرة', text: 'اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ، وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ', source: 'السنة النبوية', reference: 'صحيح مسلم (2720)', explanation: 'من جوامع الدعاء النبوي المبارك.', isFavorite: true, audioFileName: '' },
  { id: 'dua_sunnah_03', category: 'أدعية السنة النبوية', title: 'الاستعاذة من زوال النعمة', text: 'اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ زَوَالِ نِعْمَتِكَ، وَتَحَوُّلِ عَافِيَتِكَ، وَفُجَاءَةِ نِقْمَتِكَ، وَجَمِيعِ سَخَطِكَ', source: 'السنة النبوية', reference: 'صحيح مسلم (2739)', explanation: 'دعاء نبوي عظيم لحفظ النعم والعافية.', isFavorite: false, audioFileName: '' },
  { id: 'dua_sunnah_04', category: 'أدعية السنة النبوية', title: 'دعاء طلب حب الله', text: 'اللَّهُمَّ إِنِّي أَسْأَلُكَ حُبَّكَ، وَحُبَّ مَنْ يُحِبُّكَ، وَالْعَمَلَ الَّذِي يُبَلِّغُنِي حُبَّكَ', source: 'السنة النبوية', reference: 'سنن الترمذي (3490)', explanation: 'من أعظم ما يسأله المؤمن ربه.', isFavorite: false, audioFileName: '' },
];
