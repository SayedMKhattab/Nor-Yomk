# دليل إضافة الملفات الصوتية (MP3) لاحقاً — Audio Import Guide

صُمم تطبيق **نور يومك** بحيث يفصل فصلاً تاماً بين الصوتيات الأربع، ولا يقوم أبداً بتشغيل الأذان بدلاً من الذكر أو العكس، كما يعمل التطبيق بسلاسة دون أعطال في حال عدم توفر ملفات MP3 بعد.

## مسارات المجلدات في مشروع أندرويد

1. **صوتيات الأذان (`app/src/main/assets/audio/adhan/`):**
   - `adhan_main.mp3` — مرفق ويعمل حالياً للأذان في الصلوات الخمس
   - كما يمكنك مستقبلاً تخصيص ملف مختلف لكل صلاة: `adhan_fajr.mp3`, `adhan_dhuhr.mp3`, `adhan_asr.mp3`, `adhan_maghrib.mp3`, `adhan_isha.mp3`, `qiyam_reminder.mp3`

2. **صوتيات الأذكار (`app/src/main/assets/audio/adhkar/`):**
   - مرفق ويعمل حالياً: `dhikr_subhanallah.mp3`, `dhikr_alhamdulillah.mp3`, `dhikr_allahuakbar.mp3`, `dhikr_tahlil.mp3`, `dhikr_hawqala.mp3`, `dhikr_tasbih_combined.mp3`, `dhikr_salat_nabi_full.mp3`, `dhikr_istighfar.mp3`, `dhikr_maghfirah.mp3`
   - متاح لإضافتك لاحقاً: `dhikr_notification.mp3`, `dhikr_salat_nabi_short.mp3`

3. **تلاوات القرآن الكريم (`app/src/main/assets/audio/quran/`):**
   - تلاوة السورة كاملة: `surah_001.mp3` إلى `surah_114.mp3` (ثلاثة أرقام لرقم السورة).

4. **صوتيات الأدعية (`app/src/main/assets/audio/dua/`):**
   - مرفق ويعمل حالياً: `creator_support_dua.mp3`, `dua_rizq_01.mp3`, `dua_istighfar_01.mp3`, `dua_tamaninah_01.mp3`, `dua_parents_02.mp3`, `dua_yunus_01.mp3`
   - بقية الأدعية وفق معرف كل دعاء في قاعدة البيانات (`dua_*.mp3`).

## خطوات التفعيل
1. انسخ ملفات MP3 الحقيقية إلى المجلد المخصص لكل فئة مع الالتزام بالأسماء أعلاه.
2. أعد بناء التطبيق (عبر Android Studio أو GitHub Actions).
3. سيتعرف `NoorAudioEngine` تلقائياً على توفر الملفات ويفعّل التشغيل مباشرة.
