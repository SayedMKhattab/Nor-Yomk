package com.nooryawmak.data.model

import kotlinx.serialization.Serializable

enum class AudioCategory(val assetFolder: String, val displayNameAr: String) {
    ADHAN("audio/adhan", "صوتيات الأذان"),
    DHIKR("audio/adhkar", "صوتيات الأذكار"),
    QURAN("audio/quran", "تلاوات القرآن الكريم"),
    DUA("audio/dua", "صوتيات الأدعية")
}

enum class AudioAvailability {
    AVAILABLE_ASSET,
    AVAILABLE_USER_FILE,
    MISSING
}

enum class PrayerName(
    val id: String,
    val arabicName: String,
    val defaultAdhanFile: String,
    val defaultMode: PrayerNotificationMode
) {
    FAJR("fajr", "الفجر", "adhan_main.mp3", PrayerNotificationMode.FULL_ADHAN),
    SUNRISE("sunrise", "الشروق", "", PrayerNotificationMode.DISABLED),
    DHUHR("dhuhr", "الظهر", "adhan_main.mp3", PrayerNotificationMode.FULL_ADHAN),
    ASR("asr", "العصر", "adhan_main.mp3", PrayerNotificationMode.FULL_ADHAN),
    MAGHRIB("maghrib", "المغرب", "adhan_main.mp3", PrayerNotificationMode.FULL_ADHAN),
    ISHA("isha", "العشاء", "adhan_main.mp3", PrayerNotificationMode.FULL_ADHAN)
}

enum class PrayerNotificationMode(val arabicLabel: String) {
    FULL_ADHAN("أذان كامل (MP3)"),
    NORMAL_SOUND("صوت تنبيه عادي"),
    SILENT("إشعار صامت"),
    DISABLED("معطل")
}

enum class CalculationMethod(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null
) {
    EGYPTIAN("egyptian", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    UMM_AL_QURA("umm_al_qura", "أم القرى (مكة المكرمة)", 18.5, 0.0, 90),
    MWL("mwl", "رابطة العالم الإسلامي", 18.0, 17.0),
    ISNA("isna", "الجمعية الإسلامية لأمريكا الشمالية", 15.0, 15.0),
    KARACHI("karachi", "جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0)
}

enum class NotificationSoundMode(val arabicLabel: String) {
    AUDIO("صوت التنبيه المخصص"),
    SILENT("إشعار صامت"),
    DISABLED("معطل")
}

@Serializable
data class PrayerDaySchedule(
    val dateIso: String,
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val calculationMethodId: String,
    val cityName: String
) {
    fun minutesFor(prayer: PrayerName): Int = when (prayer) {
        PrayerName.FAJR -> fajrMinutes
        PrayerName.SUNRISE -> sunriseMinutes
        PrayerName.DHUHR -> dhuhrMinutes
        PrayerName.ASR -> asrMinutes
        PrayerName.MAGHRIB -> maghribMinutes
        PrayerName.ISHA -> ishaMinutes
    }
}

@Serializable
data class PrayerPreference(
    val prayerId: String,
    val mode: PrayerNotificationMode,
    val audioFileName: String
)

@Serializable
data class QiyamConfig(
    val enabled: Boolean = false,
    val hour: Int = 3,
    val minute: Int = 30,
    val mode: PrayerNotificationMode = PrayerNotificationMode.NORMAL_SOUND,
    val audioFileName: String = "qiyam_reminder.mp3"
)

@Serializable
data class QuranJsonRoot(
    val source: String,
    val totalSurahs: Int,
    val surahs: List<QuranSurahDto>
)

@Serializable
data class QuranSurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val ayahCount: Int,
    val ayahs: List<QuranAyahDto>
)

@Serializable
data class QuranAyahDto(
    val n: Int,
    val g: Int,
    val t: String,
    val p: Int,
    val j: Int
)

@Serializable
data class TafsirJsonRoot(
    val source: String,
    val edition: String,
    val totalAyahs: Int,
    val ayahTafsirs: List<String>
)

@Serializable
data class HadithJsonRoot(
    val source: String,
    val hadiths: List<HadithDto>
)

@Serializable
data class HadithScholarGradeDto(
    val scholar: String,
    val grade: String
)

@Serializable
data class HadithDto(
    val id: String,
    val collectionId: String,
    val collectionName: String,
    val compiler: String,
    val bookName: String,
    val chapterEn: String = "",
    val hadithNumber: Double,
    val arabicNumber: Double,
    val referenceBook: Int,
    val referenceHadith: Int,
    val narrator: String,
    val text: String,
    val gradeSummary: String,
    val gradeDisputed: Boolean = false,
    val scholarlyGrades: List<HadithScholarGradeDto> = emptyList()
)

data class CityOption(
    val id: String,
    val arabicName: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: CalculationMethod
)

object IslamicConstants {
    const val APP_NAME_AR = "نور يومك"
    const val APP_SLOGAN_AR = "اذكر الله.. تطمئن روحك"
    const val CREATOR_SUPPLICATION_AR =
        "اللهم اغفر لصانع هذا التطبيق ولوالديه وأهله وإخوته، وبارك لهم في أعمارهم وأرزاقهم، واحفظهم من كل سوء، واجعل هذا العمل في ميزان حسناته."
    const val CREATOR_SUPPORT_DUA_TITLE_AR =
        "دُعَاءٌ لِصَانِعِ التَّطْبِيقِ وَوَالِدَيْهِ وَأَهْلِهِ وَإِخْوَتِهِ:"
    val CREATOR_SUPPORT_DUA_LINES = listOf(
        "اللَّهُمَّ اغْفِرْ لِصَانِعِ هَذَا التَّطْبِيقِ، وَلِوَالِدَيْهِ، وَأَهْلِهِ، وَإِخْوَتِهِ، وَارْحَمْهُمْ رَحْمَةً وَاسِعَةً.",
        "اللَّهُمَّ بَارِكْ لَهُمْ فِي أَعْمَارِهِمْ وَأَرْزَاقِهِمْ، وَأَصْلِحْ لَهُمْ شَأْنَهُمْ كُلَّهُ، وَاحْفَظْهُمْ مِنْ كُلِّ سُوءٍ وَمَكْرُوهٍ.",
        "اللَّهُمَّ أَسْعِدْ قُلُوبَهُمْ، وَاشْرَحْ صُدُورَهُمْ، وَيَسِّرْ أُمُورَهُمْ، وَاقْضِ حَوَائِجَهُمْ، وَارْزُقْهُمْ مِنْ حَيْثُ لَا يَحْتَسِبُونَ.",
        "اللَّهُمَّ اجْعَلْ هَذَا الْعَمَلَ خَالِصًا لِوَجْهِكَ الْكَرِيمِ، وَاجْعَلْهُ عِلْمًا نَافِعًا وَصَدَقَةً جَارِيَةً، وَاجْعَلْ كُلَّ مَنْ انْتَفَعَ بِهِ فِي مِيزَانِ حَسَنَاتِ صَانِعِهِ.",
        "اللَّهُمَّ لَا تَحْرِمْهُمْ أَجْرَ مَا قَدَّمُوا، وَاجْعَلْ لَهُمْ مِنْ كُلِّ هَمٍّ فَرَجًا، وَمِنْ كُلِّ ضِيقٍ مَخْرَجًا، وَارْزُقْهُمْ حُسْنَ الْخَاتِمَةِ، وَاجْمَعْهُمْ فِي جَنَّاتِ النَّعِيمِ.",
        "آمِينَ يَا رَبَّ الْعَالَمِينَ."
    )
    const val CREATOR_SUPPORT_DUA_AUDIO_FILE = "creator_support_dua.mp3"
    const val DHIKR_NOTIFICATION_AUDIO_FILE = "dhikr_notification.mp3"
}
