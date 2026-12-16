package com.nooryawmak.data.local.prefs

import androidx.compose.ui.graphics.Color

const val SECRET_POINTS_CODE = "1622005"
const val SECRET_POINTS_AMOUNT = 1_000_000
const val DEFAULT_TASBIH_SKIN_ID = "emerald_classic"
const val DEFAULT_PAGE_SKIN_ID = "ivory_noor"
const val DEFAULT_TAP_SOUND_ID = "tap_wood_soft"

data class TasbihTapSoundDefinition(
    val id: String,
    val nameAr: String,
    val characterAr: String,
    val descriptionAr: String,
    val costPoints: Int
)

data class TasbihPhraseOption(
    val id: String,
    val textAr: String,
    val virtueAr: String,
    val linkedMissionId: String? = null
)

data class TasbihSkinDefinition(
    val id: String,
    val nameAr: String,
    val materialAr: String,
    val descriptionAr: String,
    val costPoints: Int,
    val beadBase: Color,
    val beadLight: Color,
    val beadDark: Color,
    val beadActive: Color,
    val imamColor: Color,
    val dividerColor: Color,
    val cordColor: Color,
    val tasselColor: Color,
    val medallionBg: Color,
    val medallionText: Color
)

enum class PagePatternStyle {
    CLASSIC, MADINAH, ANDALUS, DAMASCUS, OTTOMAN, QUDS,
    NIGHT, PEARL, ZELLIGE, SAFFRON, SAMARKAND, KISWA
}

data class PageCoverSkinDefinition(
    val id: String,
    val nameAr: String,
    val editionAr: String,
    val descriptionAr: String,
    val costPoints: Int,
    val pattern: PagePatternStyle,
    val canvasLight: Color,
    val canvasDark: Color,
    val borderLight: Color,
    val borderDark: Color,
    val accentLight: Color,
    val accentDark: Color,
    val headerBgLight: Color,
    val headerBgDark: Color,
    val mushafPaperLight: Color,
    val mushafPaperDark: Color
)

object NoorSkinsCatalog {
    val tasbihPhrases: List<TasbihPhraseOption> = listOf(
        TasbihPhraseOption(
            id = "subhanallah",
            textAr = "سُبْحَانَ اللَّهِ",
            virtueAr = "تُكتب لك بها مائة حسنة أو يُحط عنك مائة خطيئة",
            linkedMissionId = "mission_subhanallah_100"
        ),
        TasbihPhraseOption(
            id = "alhamdulillah",
            textAr = "الْحَمْدُ لِلَّهِ",
            virtueAr = "والحمد لله تملأ الميزان",
            linkedMissionId = "mission_alhamdulillah_100"
        ),
        TasbihPhraseOption(
            id = "allahuakbar",
            textAr = "اللَّهُ أَكْبَرُ",
            virtueAr = "تعظيم الله في كل حين",
            linkedMissionId = "mission_allahuakbar_100"
        ),
        TasbihPhraseOption(
            id = "istighfar",
            textAr = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
            virtueAr = "مفتاح الفرج والرزق والطمأنينة",
            linkedMissionId = "mission_istighfar_100"
        ),
        TasbihPhraseOption(
            id = "tahlil",
            textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            virtueAr = "أفضل الذكر لا إله إلا الله"
        ),
        TasbihPhraseOption(
            id = "salawat",
            textAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            virtueAr = "من صلى عليَّ صلاة صلى الله عليه بها عشراً",
            linkedMissionId = "mission_salawat_50"
        )
    )

    val tasbihSkins: List<TasbihSkinDefinition> = listOf(
        TasbihSkinDefinition(
            id = "emerald_classic",
            nameAr = "زمرد المسجد الكلاسيكي",
            materialAr = "افتراضي · حجر زمرد",
            descriptionAr = "خرز زمردي أخضر مصقول بلمعة هادئة وفواصل ذهبية دافئة.",
            costPoints = 0,
            beadBase = Color(0xFF135E46),
            beadLight = Color(0xFF34B288),
            beadDark = Color(0xFF07271D),
            beadActive = Color(0xFFE2BE62),
            imamColor = Color(0xFFC9A23F),
            dividerColor = Color(0xFFD4B055),
            cordColor = Color(0xFFA98A3A),
            tasselColor = Color(0xFFC9A23F),
            medallionBg = Color(0xFFFBF8F1),
            medallionText = Color(0xFF0B3D2E)
        ),
        TasbihSkinDefinition(
            id = "olive_wood",
            nameAr = "خشب الزيتون المبارك",
            materialAr = "خشب طبيعي",
            descriptionAr = "حبات خشب زيتون عتيق بلون العسل الدافئ وحلقات نحاسية.",
            costPoints = 40,
            beadBase = Color(0xFF8C5828),
            beadLight = Color(0xFFC58A50),
            beadDark = Color(0xFF4D2C10),
            beadActive = Color(0xFFE6A84C),
            imamColor = Color(0xFF693B14),
            dividerColor = Color(0xFFD69F4E),
            cordColor = Color(0xFF6F4A27),
            tasselColor = Color(0xFFB57B38),
            medallionBg = Color(0xFFFDF7EC),
            medallionText = Color(0xFF4D2C10)
        ),
        TasbihSkinDefinition(
            id = "ivory_pearl",
            nameAr = "لؤلؤ مكة المضيء",
            materialAr = "لؤلؤ طبيعي",
            descriptionAr = "حبات لؤلؤية ناصعة بلمعان حريري وتفاصيل ذهبية ناعمة.",
            costPoints = 75,
            beadBase = Color(0xFFE9DFC9),
            beadLight = Color(0xFFFFFFFF),
            beadDark = Color(0xFFB3A487),
            beadActive = Color(0xFFC9A23F),
            imamColor = Color(0xFFD5B254),
            dividerColor = Color(0xFFC9A23F),
            cordColor = Color(0xFFB89E68),
            tasselColor = Color(0xFFDFC378),
            medallionBg = Color(0xFFFFFDF8),
            medallionText = Color(0xFF5F4915)
        ),
        TasbihSkinDefinition(
            id = "amber_honey",
            nameAr = "كهرمان العسل الملكي",
            materialAr = "كهرمان شفاف",
            descriptionAr = "خرز كهرمان ذهبي دافئ يعكس الضوء كالعسل الصافي.",
            costPoints = 120,
            beadBase = Color(0xFFC87616),
            beadLight = Color(0xFFF8BE5C),
            beadDark = Color(0xFF733D04),
            beadActive = Color(0xFFFFE08A),
            imamColor = Color(0xFF9E5409),
            dividerColor = Color(0xFFF1BA48),
            cordColor = Color(0xFF8B5616),
            tasselColor = Color(0xFFD98E26),
            medallionBg = Color(0xFFFFF9EC),
            medallionText = Color(0xFF733D04)
        ),
        TasbihSkinDefinition(
            id = "lapis_lazuli",
            nameAr = "لازورد السماء",
            materialAr = "حجر كريم",
            descriptionAr = "حبات لازورد أزرق عميق مطعّمة ببريق الذهب السماوي.",
            costPoints = 180,
            beadBase = Color(0xFF1D448E),
            beadLight = Color(0xFF4E7AD1),
            beadDark = Color(0xFF0D224D),
            beadActive = Color(0xFFF0C85A),
            imamColor = Color(0xFF13316B),
            dividerColor = Color(0xFFE2BE62),
            cordColor = Color(0xFF2A4D8F),
            tasselColor = Color(0xFFD4AC48),
            medallionBg = Color(0xFFF4F7FD),
            medallionText = Color(0xFF0D224D)
        ),
        TasbihSkinDefinition(
            id = "obsidian_gold",
            nameAr = "العقيق الأسود المذهب",
            materialAr = "أونيكس ملكي",
            descriptionAr = "حبات أونيكس أسود فاخر مع شاهد وشرّابة من الذهب الخالص.",
            costPoints = 250,
            beadBase = Color(0xFF22282B),
            beadLight = Color(0xFF596369),
            beadDark = Color(0xFF0C0F10),
            beadActive = Color(0xFFE5BD54),
            imamColor = Color(0xFFC9A23F),
            dividerColor = Color(0xFFE2BE62),
            cordColor = Color(0xFF3C4347),
            tasselColor = Color(0xFFD9B14A),
            medallionBg = Color(0xFF161A1C),
            medallionText = Color(0xFFF5DF98)
        ),
        TasbihSkinDefinition(
            id = "aqeeq_yemeni",
            nameAr = "العقيق اليماني الأحمر",
            materialAr = "عقيق يماني",
            descriptionAr = "خرز عقيق يماني أحمر عميق بفواصل فضية عتيقة.",
            costPoints = 350,
            beadBase = Color(0xFF8C2323),
            beadLight = Color(0xFFCD5555),
            beadDark = Color(0xFF4B0C0C),
            beadActive = Color(0xFFF3B469),
            imamColor = Color(0xFF691313),
            dividerColor = Color(0xFFD4D9DF),
            cordColor = Color(0xFF6E2626),
            tasselColor = Color(0xFFA93232),
            medallionBg = Color(0xFFFDF4F4),
            medallionText = Color(0xFF4B0C0C)
        ),
        TasbihSkinDefinition(
            id = "turquoise_ottoman",
            nameAr = "فيروز إسطنبول",
            materialAr = "فيروز شرقي",
            descriptionAr = "خرز فيروزي مضيء مستوحى من القباب والزخارف الشرقية.",
            costPoints = 500,
            beadBase = Color(0xFF118B8E),
            beadLight = Color(0xFF49C7CA),
            beadDark = Color(0xFF064B4D),
            beadActive = Color(0xFFF4C95D),
            imamColor = Color(0xFF0A6163),
            dividerColor = Color(0xFFC9A23F),
            cordColor = Color(0xFF136D6F),
            tasselColor = Color(0xFF25A8AB),
            medallionBg = Color(0xFFF0FAFA),
            medallionText = Color(0xFF064B4D)
        ),
        TasbihSkinDefinition(
            id = "rose_quartz",
            nameAr = "مرو الورد الدمشقي",
            materialAr = "كوارتز وردي",
            descriptionAr = "حبات كوارتز وردية رقيقة بتشطيب ذهبي وردي هادئ.",
            costPoints = 750,
            beadBase = Color(0xFFB66B7A),
            beadLight = Color(0xFFE5A9B5),
            beadDark = Color(0xFF6E3541),
            beadActive = Color(0xFFF7D28B),
            imamColor = Color(0xFF8E4957),
            dividerColor = Color(0xFFE5B88B),
            cordColor = Color(0xFF9D5D6A),
            tasselColor = Color(0xFFD48A99),
            medallionBg = Color(0xFFFDF6F8),
            medallionText = Color(0xFF6E3541)
        ),
        TasbihSkinDefinition(
            id = "sandalwood_medina",
            nameAr = "صندل المدينة المعتق",
            materialAr = "خشب صندل فاخر",
            descriptionAr = "حبات صندل داكنة مصقولة مع شرّابة حرير عنابية.",
            costPoints = 1200,
            beadBase = Color(0xFF5A3122),
            beadLight = Color(0xFF8E5843),
            beadDark = Color(0xFF2E160D),
            beadActive = Color(0xFFE7B95D),
            imamColor = Color(0xFF422014),
            dividerColor = Color(0xFFD1A046),
            cordColor = Color(0xFF4D2B1D),
            tasselColor = Color(0xFF8C2F39),
            medallionBg = Color(0xFFFAF4F0),
            medallionText = Color(0xFF2E160D)
        ),
        TasbihSkinDefinition(
            id = "jade_imperial",
            nameAr = "اليشم الأخضر النادر",
            materialAr = "يشم طبيعي",
            descriptionAr = "خرز يشم صافي بلون الربيع الهادئ وتطعيم فضي مذهب.",
            costPoints = 2000,
            beadBase = Color(0xFF3A8B68),
            beadLight = Color(0xFF82D1AC),
            beadDark = Color(0xFF1A4E37),
            beadActive = Color(0xFFFCE08B),
            imamColor = Color(0xFF296A4E),
            dividerColor = Color(0xFFE4D4A7),
            cordColor = Color(0xFF367559),
            tasselColor = Color(0xFF69B893),
            medallionBg = Color(0xFFF2FAF6),
            medallionText = Color(0xFF1A4E37)
        ),
        TasbihSkinDefinition(
            id = "kaaba_kiswa_royal",
            nameAr = "كسوة المهابة الملكية",
            materialAr = "إصدار نادر",
            descriptionAr = "حبات حريرية داكنة مرصّعة بزخارف ذهبية مهيبة تليق بالذكر.",
            costPoints = 5000,
            beadBase = Color(0xFF121614),
            beadLight = Color(0xFF3B423D),
            beadDark = Color(0xFF050706),
            beadActive = Color(0xFFFFD66B),
            imamColor = Color(0xFFC9A23F),
            dividerColor = Color(0xFFF1CA62),
            cordColor = Color(0xFF8B7028),
            tasselColor = Color(0xFFE8BE54),
            medallionBg = Color(0xFF0E1512),
            medallionText = Color(0xFFF4D57A)
        )
    )

    val pageCoverSkins: List<PageCoverSkinDefinition> = listOf(
        PageCoverSkinDefinition(
            id = "ivory_noor",
            nameAr = "ورق النور الأصيل",
            editionAr = "افتراضي · كلاسيكي",
            descriptionAr = "الورق العاجي الدافئ مع إطار زمردي ذهبي هادئ ومريح للعين.",
            costPoints = 0,
            pattern = PagePatternStyle.CLASSIC,
            canvasLight = Color(0xFFFBF8F1),
            canvasDark = Color(0xFF081410),
            borderLight = Color(0xFFD8CEB8),
            borderDark = Color(0xFF213D32),
            accentLight = Color(0xFF0B3D2E),
            accentDark = Color(0xFF34B288),
            headerBgLight = Color(0xFFF4EFE2),
            headerBgDark = Color(0xFF0D211A),
            mushafPaperLight = Color(0xFFFBF4E1),
            mushafPaperDark = Color(0xFF1B1710)
        ),
        PageCoverSkinDefinition(
            id = "mushaf_madinah",
            nameAr = "غلاف مصحف المدينة",
            editionAr = "مجمع الملك فهد",
            descriptionAr = "إطار أخضر مدني عميق بزوايا هندسية مذهبة مستوحاة من غلاف المصحف.",
            costPoints = 50,
            pattern = PagePatternStyle.MADINAH,
            canvasLight = Color(0xFFF6FAF7),
            canvasDark = Color(0xFF061510),
            borderLight = Color(0xFF135E46),
            borderDark = Color(0xFF2B8E6A),
            accentLight = Color(0xFF0B3D2E),
            accentDark = Color(0xFFE2BE62),
            headerBgLight = Color(0xFFE5F2EB),
            headerBgDark = Color(0xFF0C281E),
            mushafPaperLight = Color(0xFFFAF5E4),
            mushafPaperDark = Color(0xFF161B15)
        ),
        PageCoverSkinDefinition(
            id = "andalus_alhambra",
            nameAr = "زخرفة قصر الحمراء",
            editionAr = "تراث أندلسي",
            descriptionAr = "حواف أندلسية دافئة بألوان الرمل الذهبي والأرابيسك المتشابك.",
            costPoints = 100,
            pattern = PagePatternStyle.ANDALUS,
            canvasLight = Color(0xFFFCF7EF),
            canvasDark = Color(0xFF14100C),
            borderLight = Color(0xFFB87B3B),
            borderDark = Color(0xFF94622F),
            accentLight = Color(0xFF8E5520),
            accentDark = Color(0xFFE8B67A),
            headerBgLight = Color(0xFFF7EBD9),
            headerBgDark = Color(0xFF231A12),
            mushafPaperLight = Color(0xFFFCF3E3),
            mushafPaperDark = Color(0xFF1F1812)
        ),
        PageCoverSkinDefinition(
            id = "damascus_parchment",
            nameAr = "رقّ الشام التراثي",
            editionAr = "مخطوطات دمشق",
            descriptionAr = "ورق مخطوطات عتيق بإطار برونزي منقوش يناسب القراءة الطويلة.",
            costPoints = 160,
            pattern = PagePatternStyle.DAMASCUS,
            canvasLight = Color(0xFFFAF3E4),
            canvasDark = Color(0xFF14120D),
            borderLight = Color(0xFF9A7844),
            borderDark = Color(0xFF735B35),
            accentLight = Color(0xFF6F4E20),
            accentDark = Color(0xFFDFBE7E),
            headerBgLight = Color(0xFFF1E5CC),
            headerBgDark = Color(0xFF211C13),
            mushafPaperLight = Color(0xFFF8ECD3),
            mushafPaperDark = Color(0xFF1C1810)
        ),
        PageCoverSkinDefinition(
            id = "ottoman_tulip",
            nameAr = "إزنيق العثماني",
            editionAr = "خزف أزرق",
            descriptionAr = "غلاف مستوحى من خزف إزنيق الأزرق الملكي والتذهيب الفيروزي.",
            costPoints = 240,
            pattern = PagePatternStyle.OTTOMAN,
            canvasLight = Color(0xFFF4F7FB),
            canvasDark = Color(0xFF09111E),
            borderLight = Color(0xFF285A94),
            borderDark = Color(0xFF3F79BD),
            accentLight = Color(0xFF1A406F),
            accentDark = Color(0xFF7EB2F0),
            headerBgLight = Color(0xFFE4ECF7),
            headerBgDark = Color(0xFF111E33),
            mushafPaperLight = Color(0xFFF7F9FC),
            mushafPaperDark = Color(0xFF101826)
        ),
        PageCoverSkinDefinition(
            id = "quds_dome",
            nameAr = "إشراقة قبة الصخرة",
            editionAr = "فسيفساء ذهبية",
            descriptionAr = "زخرفة ثمانية مذهبة بإطلالة سماوية عميقة تزين صفحات التطبيق.",
            costPoints = 350,
            pattern = PagePatternStyle.QUDS,
            canvasLight = Color(0xFFF7FAF9),
            canvasDark = Color(0xFF071417),
            borderLight = Color(0xFFC9A23F),
            borderDark = Color(0xFFB89135),
            accentLight = Color(0xFF0E5B66),
            accentDark = Color(0xFFE2BE62),
            headerBgLight = Color(0xFFE9F4F4),
            headerBgDark = Color(0xFF0D2328),
            mushafPaperLight = Color(0xFFFBF7E9),
            mushafPaperDark = Color(0xFF121D1F)
        ),
        PageCoverSkinDefinition(
            id = "night_mihrab",
            nameAr = "محراب الليل الهادي",
            editionAr = "سكينة التهجد",
            descriptionAr = "أقواس محراب ليلي هادئ بإطار كحلي مذهب لجوّ من الخشوع.",
            costPoints = 500,
            pattern = PagePatternStyle.NIGHT,
            canvasLight = Color(0xFFF5F6FA),
            canvasDark = Color(0xFF0A0D18),
            borderLight = Color(0xFF3B4A78),
            borderDark = Color(0xFF5A6DA8),
            accentLight = Color(0xFF283660),
            accentDark = Color(0xFFD8B765),
            headerBgLight = Color(0xFFE7EBF5),
            headerBgDark = Color(0xFF12182B),
            mushafPaperLight = Color(0xFFF7F7FB),
            mushafPaperDark = Color(0xFF111524)
        ),
        PageCoverSkinDefinition(
            id = "pearl_haramain",
            nameAr = "رخام الحرمين الأبيض",
            editionAr = "صفاء الرخام",
            descriptionAr = "سطح نقي مستوحى من رخام المسجد الحرام مع عروق ذهبية دقيقة.",
            costPoints = 800,
            pattern = PagePatternStyle.PEARL,
            canvasLight = Color(0xFFFAF9F6),
            canvasDark = Color(0xFF0E1211),
            borderLight = Color(0xFFC9B37E),
            borderDark = Color(0xFF7C6D4A),
            accentLight = Color(0xFF7D6328),
            accentDark = Color(0xFFEAD399),
            headerBgLight = Color(0xFFF2EFE8),
            headerBgDark = Color(0xFF191F1D),
            mushafPaperLight = Color(0xFFFCFBF7),
            mushafPaperDark = Color(0xFF171B1A)
        ),
        PageCoverSkinDefinition(
            id = "emerald_zellige",
            nameAr = "الزليج المغربي الأخضر",
            editionAr = "فسيفساء فاس",
            descriptionAr = "أشرطة زليج مغربي زمردي متقن يحيط بصفحات القراءة والأذكار.",
            costPoints = 1200,
            pattern = PagePatternStyle.ZELLIGE,
            canvasLight = Color(0xFFF4FAF6),
            canvasDark = Color(0xFF06150E),
            borderLight = Color(0xFF0F6B4E),
            borderDark = Color(0xFF2BA47C),
            accentLight = Color(0xFF0A4B36),
            accentDark = Color(0xFF5CE0B1),
            headerBgLight = Color(0xFFE2F3EA),
            headerBgDark = Color(0xFF0D261C),
            mushafPaperLight = Color(0xFFF7FBF6),
            mushafPaperDark = Color(0xFF0E1E17)
        ),
        PageCoverSkinDefinition(
            id = "saffron_royal",
            nameAr = "تذهيب المخطوطات",
            editionAr = "ذهب وزعفران",
            descriptionAr = "غلاف مذهب فاخر يحاكي الصفحات الأولى للمصاحف المخطوطة بالذهب.",
            costPoints = 1800,
            pattern = PagePatternStyle.SAFFRON,
            canvasLight = Color(0xFFFDF8EC),
            canvasDark = Color(0xFF161108),
            borderLight = Color(0xFFC89B2E),
            borderDark = Color(0xFFB38824),
            accentLight = Color(0xFF7D3B16),
            accentDark = Color(0xFFF0C75E),
            headerBgLight = Color(0xFFF8ECD0),
            headerBgDark = Color(0xFF261D0D),
            mushafPaperLight = Color(0xFFFDF5DF),
            mushafPaperDark = Color(0xFF1F180B)
        ),
        PageCoverSkinDefinition(
            id = "turquoise_samarkand",
            nameAr = "قاشاني سمرقند",
            editionAr = "أزرق سماوي",
            descriptionAr = "نقوش سمرقند الفيروزية اللامعة بحدود هندسية متوازنة.",
            costPoints = 2800,
            pattern = PagePatternStyle.SAMARKAND,
            canvasLight = Color(0xFFF2FAFA),
            canvasDark = Color(0xFF061517),
            borderLight = Color(0xFF148B92),
            borderDark = Color(0xFF2AB7BF),
            accentLight = Color(0xFF0B5E63),
            accentDark = Color(0xFF62E2E8),
            headerBgLight = Color(0xFFE0F4F5),
            headerBgDark = Color(0xFF0D262A),
            mushafPaperLight = Color(0xFFF5FBFB),
            mushafPaperDark = Color(0xFF0D1E21)
        ),
        PageCoverSkinDefinition(
            id = "kiswa_gold_edition",
            nameAr = "الإصدار الملكي المذهب",
            editionAr = "إصدار نادر جداً",
            descriptionAr = "إطار مهيب مستوحى من حزام الكسوة الشريفة بالذهب المتلألئ.",
            costPoints = 5000,
            pattern = PagePatternStyle.KISWA,
            canvasLight = Color(0xFFFBF7EE),
            canvasDark = Color(0xFF090B0A),
            borderLight = Color(0xFFC9A23F),
            borderDark = Color(0xFFE5BD54),
            accentLight = Color(0xFF1B1A16),
            accentDark = Color(0xFFF5D576),
            headerBgLight = Color(0xFFEFE7D2),
            headerBgDark = Color(0xFF161916),
            mushafPaperLight = Color(0xFFFCF7E8),
            mushafPaperDark = Color(0xFF141512)
        )
    )

    val tapSoundProfiles: List<TasbihTapSoundDefinition> = listOf(
        TasbihTapSoundDefinition(
            id = "tap_wood_soft",
            nameAr = "نقرة خشب عود ناعمة",
            characterAr = "افتراضي · دافئ وهادئ",
            descriptionAr = "صوت تلامس خرز خشب العود الطبيعي بدرجة خفيفة ومريحة للسمع عند التسبيح والاستغفار.",
            costPoints = 0
        ),
        TasbihTapSoundDefinition(
            id = "tap_sandalwood",
            nameAr = "نغمة صندل عميقة",
            characterAr = "خشبي عميق",
            descriptionAr = "رنين خشب الصندل الخافت مثالي لجلسات الاستغفار الطويلة والتهجد بدون إزعاج.",
            costPoints = 40
        ),
        TasbihTapSoundDefinition(
            id = "tap_crystal_whisper",
            nameAr = "همسة بلور لطيفة",
            characterAr = "بلوري ناعم",
            descriptionAr = "لمسة بلورية هادئة بنغمة صافية مخفّضة تمنح إحساساً روحانياً لطيفاً.",
            costPoints = 80
        ),
        TasbihTapSoundDefinition(
            id = "tap_water_drop",
            nameAr = "قطرة ماء صافية",
            characterAr = "طبيعي هادئ",
            descriptionAr = "صوت قطرة ندى رقيقة متصاعدة برفق، مريحة ومهدئة للأعصاب أثناء الذكر.",
            costPoints = 120
        ),
        TasbihTapSoundDefinition(
            id = "tap_silk_brush",
            nameAr = "حفيف حرير خافت",
            characterAr = "فائق الهدوء",
            descriptionAr = "أخف نقرة همسية ممكنة تحاكي انزلاق الخيط الحريري دون أي ضجيج.",
            costPoints = 160
        ),
        TasbihTapSoundDefinition(
            id = "tap_amber_clink",
            nameAr = "خرزة كهرمان دافئة",
            characterAr = "حجري متوازن",
            descriptionAr = "نقرة حجر كهرمان ناعمة ومتوازنة تعطي إيقاعاً واضحاً ومحبباً.",
            costPoints = 220
        ),
        TasbihTapSoundDefinition(
            id = "tap_olive_stone",
            nameAr = "نوى الزيتون الطبيعي",
            characterAr = "تقليدي أصيل",
            descriptionAr = "نغمة مستديرة طبيعية تحاكي سبحة نوى الزيتون التراثية.",
            costPoints = 280
        ),
        TasbihTapSoundDefinition(
            id = "tap_silent",
            nameAr = "صامت (بدون صوت نقرة)",
            characterAr = "اهتزاز فقط",
            descriptionAr = "كتم صوت ضغطة التسبيح والاستغفار تماماً عند الرغبة في الهدوء التام.",
            costPoints = 0
        )
    )

    fun getTasbihSkin(id: String?): TasbihSkinDefinition =
        tasbihSkins.firstOrNull { it.id == id } ?: tasbihSkins.first()

    fun getPageCoverSkin(id: String?): PageCoverSkinDefinition =
        pageCoverSkins.firstOrNull { it.id == id } ?: pageCoverSkins.first()

    fun getTapSoundProfile(id: String?): TasbihTapSoundDefinition =
        tapSoundProfiles.firstOrNull { it.id == id } ?: tapSoundProfiles.first()
}
