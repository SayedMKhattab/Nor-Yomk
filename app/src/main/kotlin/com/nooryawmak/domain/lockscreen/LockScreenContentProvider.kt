package com.nooryawmak.domain.lockscreen

import android.content.Context
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.data.local.prefs.SettingsDataStore
import kotlinx.coroutines.runBlocking

enum class LockScreenItemType(val badgeAr: String) {
    QURAN("آية قرآنية"),
    DHIKR("ذكر اليوم")
}

data class LockScreenCardItem(
    val id: String,
    val type: LockScreenItemType,
    val text: String,
    val sourceAr: String,
    val reflectionHintAr: String = ""
)

/**
 * Provides verified Quranic Ayahs (verbatim Uthmani text from bundled quran_uthmani.json)
 * and Adhkar from Room, alternating smoothly without repeating the previous item every
 * time the screen locks or unlocks.
 */
object LockScreenContentProvider {

    val curatedAyahs: List<LockScreenCardItem> = listOf(
        LockScreenCardItem(
            id = "ayah_13_28",
            type = LockScreenItemType.QURAN,
            text = "ٱلَّذِينَ ءَامَنُوا۟ وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ ٱللَّهِ ۗ أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            sourceAr = "سُورَةُ الرَّعۡدِ · الآية ٢٨",
            reflectionHintAr = "طمأنينة القلب تبدأ بذكر الله"
        ),
        LockScreenCardItem(
            id = "ayah_94_5_6",
            type = LockScreenItemType.QURAN,
            text = "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ ٱلْعُسْرِ يُسْرًۭا",
            sourceAr = "سُورَةُ الشَّرۡحِ · الآيتان ٥–٦",
            reflectionHintAr = "وعد الله بالفرج مع كل ضيق"
        ),
        LockScreenCardItem(
            id = "ayah_93_5",
            type = LockScreenItemType.QURAN,
            text = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰٓ",
            sourceAr = "سُورَةُ الضُّحَىٰ · الآية ٥",
            reflectionHintAr = "ثق بعطاء ربك وكرمه"
        ),
        LockScreenCardItem(
            id = "ayah_2_152",
            type = LockScreenItemType.QURAN,
            text = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
            sourceAr = "سُورَةُ البَقَرَةِ · الآية ١٥٢",
            reflectionHintAr = "أعظم شرف أن يذكرك الله فيمن عنده"
        ),
        LockScreenCardItem(
            id = "ayah_2_153",
            type = LockScreenItemType.QURAN,
            text = "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ ٱسْتَعِينُوا۟ بِٱلصَّبْرِ وَٱلصَّلَوٰةِ ۚ إِنَّ ٱللَّهَ مَعَ ٱلصَّٰبِرِينَ",
            sourceAr = "سُورَةُ البَقَرَةِ · الآية ١٥٣",
            reflectionHintAr = "الصبر والصلاة معية من الله"
        ),
        LockScreenCardItem(
            id = "ayah_3_139",
            type = LockScreenItemType.QURAN,
            text = "وَلَا تَهِنُوا۟ وَلَا تَحْزَنُوا۟ وَأَنتُمُ ٱلْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ",
            sourceAr = "سُورَةُ آلِ عِمۡرَانَ · الآية ١٣٩",
            reflectionHintAr = "قوة المؤمن بإيمانه ويقينه"
        ),
        LockScreenCardItem(
            id = "ayah_20_46",
            type = LockScreenItemType.QURAN,
            text = "قَالَ لَا تَخَافَآ ۖ إِنَّنِى مَعَكُمَآ أَسْمَعُ وَأَرَىٰ",
            sourceAr = "سُورَةُ طه · الآية ٤٦",
            reflectionHintAr = "لا خوف لمن كان الله معه"
        ),
        LockScreenCardItem(
            id = "ayah_16_128",
            type = LockScreenItemType.QURAN,
            text = "إِنَّ ٱللَّهَ مَعَ ٱلَّذِينَ ٱتَّقَوا۟ وَّٱلَّذِينَ هُم مُّحْسِنُونَ",
            sourceAr = "سُورَةُ النَّحۡلِ · الآية ١٢٨",
            reflectionHintAr = "التقوى والإحسان مفتاح التوفيق"
        ),
        LockScreenCardItem(
            id = "ayah_29_69",
            type = LockScreenItemType.QURAN,
            text = "وَٱلَّذِينَ جَٰهَدُوا۟ فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا ۚ وَإِنَّ ٱللَّهَ لَمَعَ ٱلْمُحْسِنِينَ",
            sourceAr = "سُورَةُ العَنكَبُوتِ · الآية ٦٩",
            reflectionHintAr = "كل سعي صادق يهديك الله به"
        ),
        LockScreenCardItem(
            id = "ayah_33_41",
            type = LockScreenItemType.QURAN,
            text = "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ ٱذْكُرُوا۟ ٱللَّهَ ذِكْرًۭا كَثِيرًۭا",
            sourceAr = "سُورَةُ الأَحۡزَابِ · الآية ٤١",
            reflectionHintAr = "أكثر من ذكر الله في كل حين"
        ),
        LockScreenCardItem(
            id = "ayah_50_16",
            type = LockScreenItemType.QURAN,
            text = "وَلَقَدْ خَلَقْنَا ٱلْإِنسَٰنَ وَنَعْلَمُ مَا تُوَسْوِسُ بِهِۦ نَفْسُهُۥ ۖ وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ ٱلْوَرِيدِ",
            sourceAr = "سُورَةُ قٓ · الآية ١٦",
            reflectionHintAr = "ربك أقرب إليك مما تظن"
        ),
        LockScreenCardItem(
            id = "ayah_51_58",
            type = LockScreenItemType.QURAN,
            text = "إِنَّ ٱللَّهَ هُوَ ٱلرَّزَّاقُ ذُو ٱلْقُوَّةِ ٱلْمَتِينُ",
            sourceAr = "سُورَةُ الذَّارِيَاتِ · الآية ٥٨",
            reflectionHintAr = "اطمئن، رزقك عند الرزاق"
        ),
        LockScreenCardItem(
            id = "ayah_15_9",
            type = LockScreenItemType.QURAN,
            text = "إِنَّا نَحْنُ نَزَّلْنَا ٱلذِّكْرَ وَإِنَّا لَهُۥ لَحَٰفِظُونَ",
            sourceAr = "سُورَةُ الحِجۡرِ · الآية ٩",
            reflectionHintAr = "كلام الله محفوظ إلى يوم الدين"
        ),
        LockScreenCardItem(
            id = "ayah_3_173",
            type = LockScreenItemType.QURAN,
            text = "حَسْبُنَا ٱللَّهُ وَنِعْمَ ٱلْوَكِيلُ",
            sourceAr = "سُورَةُ آلِ عِمۡرَانَ · الآية ١٧٣",
            reflectionHintAr = "خير ما يُقال عند الشدائد"
        ),
        LockScreenCardItem(
            id = "ayah_12_64",
            type = LockScreenItemType.QURAN,
            text = "فَٱللَّهُ خَيْرٌ حَٰفِظًۭا ۖ وَهُوَ أَرْحَمُ ٱلرَّٰحِمِينَ",
            sourceAr = "سُورَةُ يُوسُفَ · الآية ٦٤",
            reflectionHintAr = "استودع الله من تحب"
        ),
        LockScreenCardItem(
            id = "ayah_64_11",
            type = LockScreenItemType.QURAN,
            text = "مَآ أَصَابَ مِن مُّصِيبَةٍ إِلَّا بِإِذْنِ ٱللَّهِ ۗ وَمَن يُؤْمِنۢ بِٱللَّهِ يَهْدِ قَلْبَهُۥ ۚ وَٱللَّهُ بِكُلِّ شَىْءٍ عَلِيمٌۭ",
            sourceAr = "سُورَةُ التَّغَابُنِ · الآية ١١",
            reflectionHintAr = "الإيمان يملأ القلب هداية وسكينة"
        )
    )

    private val fallbackAdhkar: List<LockScreenCardItem> = listOf(
        LockScreenCardItem("lock_dhikr_1", LockScreenItemType.DHIKR, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "صحيح البخاري ومسلم", "كلمتان خفيفتان على اللسان ثقيلتان في الميزان"),
        LockScreenCardItem("lock_dhikr_2", LockScreenItemType.DHIKR, "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ", "السنة النبوية", "الاستغفار يفتح أبواب الرزق والفرج"),
        LockScreenCardItem("lock_dhikr_3", LockScreenItemType.DHIKR, "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "صحيح البخاري ومسلم", "كنز من كنوز الجنة"),
        LockScreenCardItem("lock_dhikr_4", LockScreenItemType.DHIKR, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", "صحيح مسلم", "من صلى عليّ واحدة صلى الله عليه عشراً"),
        LockScreenCardItem("lock_dhikr_5", LockScreenItemType.DHIKR, "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "صحيح البخاري ومسلم", "حرز من الشيطان وأجر عظيم"),
        LockScreenCardItem("lock_dhikr_6", LockScreenItemType.DHIKR, "الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ", "صحيح مسلم", "بالشكر تدوم النعم وتزداد")
    )

    fun loadPool(context: Context, mode: String): List<LockScreenCardItem> {
        val dhikrItems = runCatching {
            val db = NoorDatabase.getInstance(context)
            runBlocking { db.dhikrDao().getEnabledForReminderOnce() }
                .map { d ->
                    LockScreenCardItem(
                        id = "dhikr_${d.id}",
                        type = LockScreenItemType.DHIKR,
                        text = d.text,
                        sourceAr = d.source.ifBlank { d.category },
                        reflectionHintAr = d.category
                    )
                }
        }.getOrDefault(emptyList()).ifEmpty { fallbackAdhkar }

        return when (mode) {
            "quran" -> curatedAyahs
            "dhikr" -> dhikrItems
            else -> buildList {
                val maxLen = maxOf(curatedAyahs.size, dhikrItems.size)
                for (i in 0 until maxLen) {
                    if (i < curatedAyahs.size) add(curatedAyahs[i])
                    if (i < dhikrItems.size) add(dhikrItems[i])
                }
            }
        }
    }

    fun getCurrentOrNextItem(
        context: Context,
        advance: Boolean
    ): LockScreenCardItem {
        val prefs = SettingsDataStore(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val pool = loadPool(context, settings.lockScreenContentMode)
        if (pool.isEmpty()) return curatedAyahs.first()

        val lastId = settings.lastLockScreenItemId
        val lastIdx = pool.indexOfFirst { it.id == lastId }

        val chosen = if (!advance && lastIdx >= 0) {
            pool[lastIdx]
        } else {
            val nextIdx = if (lastIdx < 0 || lastIdx + 1 >= pool.size) 0 else lastIdx + 1
            pool[nextIdx]
        }

        if (chosen.id != lastId) {
            runBlocking { prefs.update { it.copy(lastLockScreenItemId = chosen.id) } }
        }
        return chosen
    }

    fun getItemByIdOrCurrent(
        context: Context,
        itemId: String?
    ): LockScreenCardItem {
        val prefs = SettingsDataStore(context)
        val settings = runBlocking { prefs.getSnapshot() }
        val pool = loadPool(context, settings.lockScreenContentMode)
        if (pool.isEmpty()) return curatedAyahs.first()
        if (!itemId.isNullOrBlank()) {
            pool.firstOrNull { it.id == itemId }?.let { return it }
        }
        val lastIdx = pool.indexOfFirst { it.id == settings.lastLockScreenItemId }
        return if (lastIdx >= 0) pool[lastIdx] else pool.first()
    }
}
