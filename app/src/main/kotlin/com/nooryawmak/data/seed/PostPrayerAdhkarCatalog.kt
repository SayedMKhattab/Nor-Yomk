package com.nooryawmak.data.seed

enum class PostPrayerKey(val id: String, val labelAr: String, val badgeNoteAr: String) {
    FAJR("fajr", "بعد الفجر", "يتضمن أذكار الفجر الخاصة والمعوذات ٣ مرات"),
    DHUHR("dhuhr", "بعد الظهر", "الأذكار المشتركة دبر الصلوات المكتوبة"),
    ASR("asr", "بعد العصر", "الأذكار المشتركة دبر الصلوات المكتوبة"),
    MAGHRIB("maghrib", "بعد المغرب", "يتضمن التهليل ١٠ مرات والمعوذات ٣ مرات"),
    ISHA("isha", "بعد العشاء", "الأذكار المشتركة دبر الصلوات المكتوبة")
}

data class PostPrayerDhikrItem(
    val id: String,
    val titleAr: String,
    val text: String,
    val source: String,
    val defaultTarget: Int,
    val appliesTo: List<PostPrayerKey>,
    val targetByPrayer: Map<PostPrayerKey, Int> = emptyMap(),
    val audioFileName: String? = null,
    val noteAr: String? = null
) {
    fun targetFor(prayer: PostPrayerKey): Int = targetByPrayer[prayer] ?: defaultTarget
}

object PostPrayerAdhkarCatalog {
    private val allPrayers = PostPrayerKey.entries
    private val fajrAndMaghrib = listOf(PostPrayerKey.FAJR, PostPrayerKey.MAGHRIB)

    val items: List<PostPrayerDhikrItem> = listOf(
        PostPrayerDhikrItem(
            id = "pp_istighfar_salam",
            titleAr = "الاستغفار ودعاء السلام",
            text = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            source = "صحيح مسلم (٥٩١)",
            defaultTarget = 1,
            appliesTo = allPrayers,
            noteAr = "يُقال مباشرة بعد السلام من كل صلاة مفروضة."
        ),
        PostPrayerDhikrItem(
            id = "pp_la_manea",
            titleAr = "التهليل والاعتراف بفضل الله",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ.",
            source = "متفق عليه (البخاري ٨٤٤، مسلم ٥٩٣)",
            defaultTarget = 1,
            appliesTo = allPrayers
        ),
        PostPrayerDhikrItem(
            id = "pp_tahlil_ten_fajr_maghrib",
            titleAr = "عشر تهليلات بعد الفجر والمغرب",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            source = "مسند أحمد وسنن الترمذي (٣٤٧٤) — حسن صحيح",
            defaultTarget = 10,
            appliesTo = fajrAndMaghrib,
            noteAr = "خاص بعد صلاتي الفجر والمغرب قبل أن يثني رجليه."
        ),
        PostPrayerDhikrItem(
            id = "pp_fajr_ilm_rizq",
            titleAr = "دعاء العلم النافع والرزق الطيب",
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْماً نَافِعاً، وَرِزْقاً طَيِّباً، وَعَمَلاً مُتَقَبَّلاً.",
            source = "سنن ابن ماجه (٩٢٥) — صحيح",
            defaultTarget = 1,
            appliesTo = listOf(PostPrayerKey.FAJR),
            noteAr = "يُقال بعد السلام من صلاة الفجر خاصة."
        ),
        PostPrayerDhikrItem(
            id = "pp_ajirni_min_annar",
            titleAr = "الاستجارة من النار بعد الفجر والمغرب",
            text = "اللَّهُمَّ أَجِرْنِي مِنَ النَّارِ.",
            source = "سنن أبي داود (٥٠٧٩) وأحمد",
            defaultTarget = 7,
            appliesTo = fajrAndMaghrib,
            noteAr = "يُقال سبع مرات دبر صلاتي الفجر والمغرب."
        ),
        PostPrayerDhikrItem(
            id = "pp_subhanallah_33",
            titleAr = "التسبيح",
            text = "سُبْحَانَ اللَّهِ",
            source = "صحيح مسلم (٥٩٧)",
            defaultTarget = 33,
            appliesTo = allPrayers,
            audioFileName = "dhikr_subhanallah.mp3"
        ),
        PostPrayerDhikrItem(
            id = "pp_alhamdulillah_33",
            titleAr = "التحميد",
            text = "الْحَمْدُ لِلَّهِ",
            source = "صحيح مسلم (٥٩٧)",
            defaultTarget = 33,
            appliesTo = allPrayers,
            audioFileName = "dhikr_alhamdulillah.mp3"
        ),
        PostPrayerDhikrItem(
            id = "pp_allahuakbar_33",
            titleAr = "التكبير",
            text = "اللَّهُ أَكْبَرُ",
            source = "صحيح مسلم (٥٩٧)",
            defaultTarget = 33,
            appliesTo = allPrayers,
            audioFileName = "dhikr_allahuakbar.mp3"
        ),
        PostPrayerDhikrItem(
            id = "pp_tamam_100",
            titleAr = "تمام المائة",
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            source = "صحيح مسلم (٥٩٧) — غفرت خطاياه وإن كانت مثل زبد البحر",
            defaultTarget = 1,
            appliesTo = allPrayers
        ),
        PostPrayerDhikrItem(
            id = "pp_ayat_kursi",
            titleAr = "آية الكرسي",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            source = "سنن النسائي الكبرى (٩٩٢٨) — صحيح",
            defaultTarget = 1,
            appliesTo = allPrayers,
            noteAr = "من قرأها دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت."
        ),
        PostPrayerDhikrItem(
            id = "pp_muawwidhat",
            titleAr = "المعوذات (الإخلاص والفلق والناس)",
            text = "قراءة سورة الإخلاص ﴿قُلْ هُوَ اللَّهُ أَحَدٌ﴾، وسورة الفلق ﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ﴾، وسورة الناس ﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ﴾.",
            source = "سنن أبي داود (١٥٢٣) والترمذي — صحيح",
            defaultTarget = 1,
            appliesTo = allPrayers,
            targetByPrayer = mapOf(
                PostPrayerKey.FAJR to 3,
                PostPrayerKey.MAGHRIB to 3
            ),
            noteAr = "مرة واحدة بعد الظهر والعصر والعشاء، وثلاث مرات بعد الفجر والمغرب."
        ),
        PostPrayerDhikrItem(
            id = "pp_aini_ala_dhikrik",
            titleAr = "دعاء الإعانة على العبادة",
            text = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            source = "سنن أبي داود (١٥٢٢) والنسائي — صحيح",
            defaultTarget = 1,
            appliesTo = allPrayers
        )
    )

    fun itemsFor(prayer: PostPrayerKey): List<PostPrayerDhikrItem> =
        items.filter { it.appliesTo.contains(prayer) }

    fun progressKey(prayer: PostPrayerKey, itemId: String): String = "${prayer.id}:$itemId"
}
