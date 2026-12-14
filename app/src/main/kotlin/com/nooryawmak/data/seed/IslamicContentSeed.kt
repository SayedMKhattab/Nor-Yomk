package com.nooryawmak.data.seed

import com.nooryawmak.data.local.db.DhikrEntity
import com.nooryawmak.data.local.db.DuaEntity
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.CityOption

data class QuranThemeTopic(
    val id: String,
    val titleAr: String,
    val refs: List<Pair<Int, Int>> // Pair(surahNumber, ayahNumber)
)

object IslamicContentSeed {

    val duaCategories: List<String> = listOf(
        "رزق وبركة",
        "الاستغفار والتوبة",
        "دعاء الوالدين",
        "دعاء الميت",
        "دعاء الشفاء",
        "دعاء الهم والكرب",
        "دعاء تفريج الهم",
        "دعاء قضاء الحاجة",
        "أذكار الصباح والمساء",
        "أدعية السفر",
        "أدعية النوم والاستيقاظ",
        "أدعية الطعام والشراب",
        "أدعية دخول وخروج المنزل",
        "أدعية الحفظ والتحصين",
        "أدعية الزواج والذرية",
        "أدعية النجاح والتوفيق",
        "أدعية يوم الجمعة",
        "أدعية رمضان",
        "أدعية الحج والعمرة",
        "أدعية القرآن الكريم",
        "أدعية السنة النبوية"
    )

    val quranTopics: List<QuranThemeTopic> = listOf(
        QuranThemeTopic("patience", "الصبر", listOf(2 to 153, 2 to 155, 3 to 200, 39 to 10)),
        QuranThemeTopic("mercy", "الرحمة", listOf(6 to 54, 7 to 156, 21 to 107, 39 to 53)),
        QuranThemeTopic("forgiveness", "المغفرة", listOf(3 to 135, 4 to 110, 11 to 3, 71 to 10)),
        QuranThemeTopic("provision", "الرزق", listOf(11 to 6, 51 to 58, 65 to 2, 65 to 3)),
        QuranThemeTopic("tranquility", "السكينة والطمأنينة", listOf(2 to 286, 13 to 28, 48 to 4, 94 to 5)),
        QuranThemeTopic("repentance", "التوبة", listOf(2 to 222, 25 to 70, 66 to 8)),
        QuranThemeTopic("gratitude", "الشكر", listOf(2 to 152, 14 to 7, 27 to 19)),
        QuranThemeTopic("hope", "الرجاء وحسن الظن", listOf(12 to 87, 15 to 56, 93 to 5)),
        QuranThemeTopic("faith", "الإيمان", listOf(2 to 285, 3 to 193, 49 to 15)),
        QuranThemeTopic("paradise", "الجنة ونعيمها", listOf(3 to 133, 18 to 107, 32 to 17, 76 to 12))
    )

    val supportedCities: List<CityOption> = listOf(
        CityOption("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityOption("alex", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityOption("giza", "الجيزة", "مصر", 30.0131, 31.2089, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityOption("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityOption("aswan", "أسوان", "مصر", 24.0889, 32.8998, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityOption("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityOption("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL),
        CityOption("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL),
        CityOption("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL),
        CityOption("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, "Europe/London", CalculationMethod.MWL),
        CityOption("newyork", "نيويورك", "الولايات المتحدة", 40.7128, -74.0060, "America/New_York", CalculationMethod.ISNA)
    )

    fun initialAdhkar(): List<DhikrEntity> = listOf(
        DhikrEntity(
            id = "dhikr_subhanallah",
            text = "سُبْحَانَ اللَّهِ",
            category = "التسبيح",
            source = "السنة النبوية (تسبيح مطلق / دبر الصلوات)",
            suggestedTarget = 33,
            customTarget = 33,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_subhanallah.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_alhamdulillah",
            text = "الْحَمْدُ لِلَّهِ",
            category = "التحميد",
            source = "السنة النبوية (تملأ الميزان — صحيح مسلم)",
            suggestedTarget = 33,
            customTarget = 33,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_alhamdulillah.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_allahuakbar",
            text = "اللَّهُ أَكْبَرُ",
            category = "التكبير",
            source = "السنة النبوية",
            suggestedTarget = 34,
            customTarget = 34,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_allahuakbar.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_tahlil",
            text = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            category = "التهليل",
            source = "أفضل الذكر لا إله إلا الله (سنن الترمذي وابن ماجه)",
            suggestedTarget = 100,
            customTarget = 100,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = true,
            audioFileName = "dhikr_tahlil.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_hawqala",
            text = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            category = "كنوز الجنة",
            source = "صحيح البخاري وصحيح مسلم (كنز من كنوز الجنة)",
            suggestedTarget = 33,
            customTarget = 33,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_hawqala.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_tasbih_combined",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            category = "التسبيح",
            source = "صحيح البخاري وصحيح مسلم (كلمتان خفيفتان على اللسان ثقيلتان في الميزان)",
            suggestedTarget = 33,
            customTarget = 33,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = true,
            audioFileName = "dhikr_tasbih_combined.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_salat_nabi_short",
            text = "صَلِّ عَلَى النَّبِيِّ ﷺ",
            category = "الصلاة على النبي",
            source = "تذكير بالصلاة على رسول الله ﷺ",
            suggestedTarget = 10,
            customTarget = 10,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_salat_nabi_short.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_salat_nabi_full",
            text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
            category = "الصلاة على النبي",
            source = "صيغة مشروعة للصلاة والسلام على النبي ﷺ",
            suggestedTarget = 10,
            customTarget = 10,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = true,
            audioFileName = "dhikr_salat_nabi_full.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_istighfar",
            text = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            category = "الاستغفار",
            source = "أذكار الاستغفار العامة (العدد اختياري غير ملزم)",
            suggestedTarget = 100,
            customTarget = 100,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_istighfar.mp3",
            includeInRandomReminder = true
        ),
        DhikrEntity(
            id = "dhikr_maghfirah",
            text = "اللَّهُمَّ اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ وَالْمُؤْمِنَاتِ الْأَحْيَاءِ مِنْهُمْ وَالْأَمْوَاتِ",
            category = "الدعاء والمغفرة",
            source = "دعاء جامع مأثور المعنى (العدد اختياري)",
            suggestedTarget = 3,
            customTarget = 3,
            currentCount = 0,
            totalCompleted = 0,
            isFavorite = false,
            audioFileName = "dhikr_maghfirah.mp3",
            includeInRandomReminder = true
        )
    )

    fun initialDuas(): List<DuaEntity> = listOf(
        DuaEntity("dua_rizq_01", "رزق وبركة", "دعاء طلب الرزق الحلال", "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ", "السنة النبوية", "سنن الترمذي (3563)", "دعاء جامع لطلب الكفاية بالحلال والاستغناء بفضل الله.", false, "dua_rizq_01.mp3"),
        DuaEntity("dua_istighfar_01", "الاستغفار والتوبة", "سيد الاستغفار", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ", "السنة النبوية", "صحيح البخاري (6306)", "أفضل صيغ الاستغفار، يُستحب قراءته صباحاً ومساءً.", true, "dua_istighfar_01.mp3"),
        DuaEntity("dua_tamaninah_01", "دعاء تفريج الهم", "دعاء طمأنينة القلب وسعة الرزق", "اللَّهُمَّ إِنِّي أَسْأَلُكَ طُمَأْنِينَةَ الْقَلْبِ وَرَاحَةَ النَّفْسِ وَسَعَةَ الرِّزْقِ وَحُسْنَ الْخَاتِمَةِ", "دعاء مأثور المعنى", "من الأدعية الجامعة المباركة", "دعاء جامع لسكينة القلب وراحة النفس وسعة الرزق وحسن الختام.", true, "dua_tamaninah_01.mp3"),
        DuaEntity("dua_parents_01", "دعاء الوالدين", "الدعاء للوالدين بالرحمة", "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", "القرآن الكريم", "سورة الإسراء - الآية 24", "دعاء قرآني مأمور به لبر الوالدين أحياءً وأمواتاً.", true, "dua_parents_01.mp3"),
        DuaEntity("dua_parents_02", "دعاء الوالدين", "الدعاء بالمغفرة والرحمة للوالدين", "رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", "دعاء جامع للوالدين", "مستفاد من القرآن الكريم (نوح: 28 والإسراء: 24)", "جمع بين طلب المغفرة للوالدين والدعاء لهما بالرحمة.", false, "dua_parents_02.mp3"),
        DuaEntity("dua_mayyit_01", "دعاء الميت", "الدعاء للمتوفى بالمغفرة", "اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ، وَعَافِهِ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهُ، وَوَسِّعْ مُدْخَلَهُ، وَاغْسِلْهُ بِالْمَاءِ وَالثَّلْجِ وَالْبَرَدِ", "السنة النبوية", "صحيح مسلم (963)", "من أثبت أدعية النبي ﷺ في الصلاة على الجنازة والدعاء للميت.", false, "dua_mayyit_01.mp3"),
        DuaEntity("dua_shifa_01", "دعاء الشفاء", "دعاء شفاء المريض", "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا", "السنة النبوية", "صحيح البخاري (5743)", "دعاء مأثور لعيادة المريض وطلب الشفاء التام من الله.", false, "dua_shifa_01.mp3"),
        DuaEntity("dua_hamm_01", "دعاء الهم والكرب", "دعاء الكرب الشديد", "لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ", "السنة النبوية", "صحيح البخاري (6346) ومسلم (2730)", "كان النبي ﷺ يقوله عند الكرب.", false, "dua_hamm_01.mp3"),
        DuaEntity("dua_yunus_01", "دعاء الهم والكرب", "دعاء ذي النون (نبي الله يونس عليه السلام)", "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "القرآن الكريم والسنة النبوية", "سورة الأنبياء (87) · سنن الترمذي (3505)", "قال النبي ﷺ: لم يدعُ بها رجل مسلم في شيء قط إلا استجاب الله له.", true, "dua_yunus_01.mp3"),
        DuaEntity("dua_tafreej_01", "دعاء تفريج الهم", "دعاء تفريج الهم والحزن", "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ", "السنة النبوية", "صحيح البخاري (6369)", "استعاذة نبوية جامعة من أسباب ضيق الصدر وتراكم الديون.", false, "dua_tafreej_01.mp3"),
        DuaEntity("dua_hajah_01", "دعاء قضاء الحاجة", "دعاء التوكل وطلب اليسر", "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ", "السنة النبوية", "سنن النسائي الكبرى (10405)", "دعاء جامع لتفويض الأمر لله في قضاء الحوائج.", false, "dua_hajah_01.mp3"),
        DuaEntity("dua_sabah_01", "أذكار الصباح والمساء", "ذكر الإصباح والإمساء", "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "السنة النبوية", "صحيح مسلم (2723)", "وفي المساء يُقال: أمسينا وأمسى الملك لله.", false, "dua_sabah_01.mp3"),
        DuaEntity("dua_safar_01", "أدعية السفر", "دعاء ركوب الدابة والسفر", "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ", "السنة النبوية", "صحيح مسلم (1342)", "سنة ثابتة عند بدء السفر والركوب.", false, "dua_safar_01.mp3"),
        DuaEntity("dua_nawm_01", "أدعية النوم والاستيقاظ", "دعاء قبل النوم", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", "السنة النبوية", "صحيح البخاري (6324)", "وعند الاستيقاظ: الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.", false, "dua_nawm_01.mp3"),
        DuaEntity("dua_taam_01", "أدعية الطعام والشراب", "دعاء الفراغ من الطعام", "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ", "السنة النبوية", "سنن أبي داود (4023) والترمذي (3458)", "ويُبدأ الطعام بقول: بسم الله.", false, "dua_taam_01.mp3"),
        DuaEntity("dua_manzil_01", "أدعية دخول وخروج المنزل", "دعاء الخروج من المنزل", "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "السنة النبوية", "سنن أبي داود (5095) والترمذي (3426)", "يُقال له عندها: هُديتَ وكُفيتَ ووُقيتَ.", false, "dua_manzil_01.mp3"),
        DuaEntity("dua_hifz_01", "أدعية الحفظ والتحصين", "دعاء التحصين في الصباح والمساء", "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ", "السنة النبوية", "سنن أبي داود (5088) والترمذي (3388)", "يُستحب قراءته ثلاث مرات صباحاً ومساءً.", false, "dua_hifz_01.mp3"),
        DuaEntity("dua_zawaj_01", "أدعية الزواج والذرية", "دعاء صلاح الزوج والذرية", "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا", "القرآن الكريم", "سورة الفرقان - الآية 74", "دعاء قرآني مبارك للأسرة والذرية الصالحة.", false, "dua_zawaj_01.mp3"),
        DuaEntity("dua_najah_01", "أدعية النجاح والتوفيق", "دعاء التيسير والتوفيق", "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي يَفْقَهُوا قَوْلِي", "القرآن الكريم", "سورة طه - الآيات 25-28", "دعاء نبي الله موسى عليه السلام عند الإقدام على الأمور.", false, "dua_najah_01.mp3"),
        DuaEntity("dua_jumuah_01", "أدعية يوم الجمعة", "ساعة الإجابة والصلاة على النبي ﷺ", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ", "السنة النبوية", "صحيح البخاري (3370) ومسلم (406)", "يُستحب الإكثار من الصلاة على النبي ﷺ والدعاء يوم الجمعة.", false, "dua_jumuah_01.mp3"),
        DuaEntity("dua_ramadan_01", "أدعية رمضان", "دعاء ليلة القدر والعفو", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", "السنة النبوية", "سنن الترمذي (3513) وابن ماجه (3850)", "أوصى به النبي ﷺ عائشة رضي الله عنها في ليلة القدر.", false, "dua_ramadan_01.mp3"),
        DuaEntity("dua_hajj_01", "أدعية الحج والعمرة", "التلبية", "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ", "السنة النبوية", "صحيح البخاري (1549) ومسلم (1184)", "شعار الحاج والمعتمر وتوحيد الله الخالص.", false, "dua_hajj_01.mp3"),
        DuaEntity("dua_quran_01", "أدعية القرآن الكريم", "الدعاء الجامع لخيري الدنيا والآخرة", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "القرآن الكريم", "سورة البقرة - الآية 201", "من أكثر الأدعية التي كان يدعو بها النبي ﷺ.", false, "dua_quran_01.mp3"),
        DuaEntity("dua_sunnah_01", "أدعية السنة النبوية", "دعاء الثبات والهدى", "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ", "السنة النبوية", "سنن الترمذي (2140)", "كان النبي ﷺ يكثر من هذا الدعاء طلباً للثبات على الحق.", false, "dua_sunnah_01.mp3")
    )
}
