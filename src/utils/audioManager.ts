import { AudioCategory } from '../types/noor';

export const AUDIO_CATEGORY_INFO: Record<
  AudioCategory,
  { titleAr: string; androidFolder: string; descriptionAr: string }
> = {
  adhan: {
    titleAr: 'صوتيات الأذان',
    androidFolder: 'app/src/main/assets/audio/adhan/',
    descriptionAr: 'مخصص حصرياً لملفات الأذان الخمسة وتنبيه قيام الليل.',
  },
  adhkar: {
    titleAr: 'صوتيات الأذكار',
    androidFolder: 'app/src/main/assets/audio/adhkar/',
    descriptionAr: 'مخصص حصرياً لتسجيلات الأذكار والتسبيح — منفصل تماماً عن الأذان.',
  },
  quran: {
    titleAr: 'تلاوات القرآن الكريم',
    androidFolder: 'app/src/main/assets/audio/quran/',
    descriptionAr: 'مخصص حصرياً لتلاوات السور (surah_001.mp3 .. surah_114.mp3).',
  },
  dua: {
    titleAr: 'صوتيات الأدعية',
    androidFolder: 'app/src/main/assets/audio/dua/',
    descriptionAr: 'مخصص حصرياً لتسجيلات الأدعية المأثورة.',
  },
};

export interface CategoryAudioState {
  category: AudioCategory | null;
  fileName: string;
  title: string;
  isPlaying: boolean;
  errorMessage: string | null;
}

class IsolatedAudioEngine {
  private audio: HTMLAudioElement | null = null;
  private audioCtx: AudioContext | null = null;
  private compressor: DynamicsCompressorNode | null = null;
  private sourceNode: MediaElementAudioSourceNode | null = null;
  private gainNode: GainNode | null = null;

  // Strictly isolated audio URLs per category (never mixed!)
  private userFiles: Record<AudioCategory, Map<string, string>> = {
    adhan: new Map([['adhan_main.mp3', '/audio/adhan/adhan_main.mp3']]),
    adhkar: new Map([
      ['dhikr_subhanallah.mp3', '/audio/adhkar/dhikr_subhanallah.mp3'],
      ['dhikr_alhamdulillah.mp3', '/audio/adhkar/dhikr_alhamdulillah.mp3'],
      ['dhikr_allahuakbar.mp3', '/audio/adhkar/dhikr_allahuakbar.mp3'],
      ['dhikr_tahlil.mp3', '/audio/adhkar/dhikr_tahlil.mp3'],
      ['dhikr_hawqala.mp3', '/audio/adhkar/dhikr_hawqala.mp3'],
      ['dhikr_tasbih_combined.mp3', '/audio/adhkar/dhikr_tasbih_combined.mp3'],
      ['dhikr_salat_nabi_full.mp3', '/audio/adhkar/dhikr_salat_nabi_full.mp3'],
      ['dhikr_istighfar.mp3', '/audio/adhkar/dhikr_istighfar.mp3'],
      ['dhikr_maghfirah.mp3', '/audio/adhkar/dhikr_maghfirah.mp3'],
    ]),
    quran: new Map(),
    dua: new Map([
      ['creator_support_dua.mp3', '/audio/dua/creator_support_dua.mp3'],
      ['dua_rizq_01.mp3', '/audio/dua/dua_rizq_01.mp3'],
      ['dua_istighfar_01.mp3', '/audio/dua/dua_istighfar_01.mp3'],
      ['dua_tamaninah_01.mp3', '/audio/dua/dua_tamaninah_01.mp3'],
      ['dua_parents_02.mp3', '/audio/dua/dua_parents_02.mp3'],
      ['dua_yunus_01.mp3', '/audio/dua/dua_yunus_01.mp3'],
    ]),
  };

  private gainForCategory(category: AudioCategory): number {
    switch (category) {
      case 'adhan':
        return 2.3;
      case 'adhkar':
      case 'dua':
        return 1.95;
      case 'quran':
      default:
        return 1.55;
    }
  }

  private ensureBoosterGraph(el: HTMLAudioElement, category: AudioCategory): void {
    try {
      if (typeof window === 'undefined') return;
      const Ctor =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
      if (!Ctor) return;
      if (!this.audioCtx) {
        this.audioCtx = new Ctor();
      }
      if (this.audioCtx.state === 'suspended') {
        this.audioCtx.resume().catch(() => {});
      }
      if (!this.compressor) {
        const comp = this.audioCtx.createDynamicsCompressor();
        comp.threshold.value = -4;
        comp.knee.value = 6;
        comp.ratio.value = 12;
        comp.attack.value = 0.003;
        comp.release.value = 0.15;
        comp.connect(this.audioCtx.destination);
        this.compressor = comp;
      }

      this.disconnectActiveNodes();
      const source = this.audioCtx.createMediaElementSource(el);
      const gain = this.audioCtx.createGain();
      gain.gain.value = this.gainForCategory(category);
      source.connect(gain);
      gain.connect(this.compressor);
      this.sourceNode = source;
      this.gainNode = gain;
    } catch {
      // Fallback safely to native <audio> playback if Web Audio routing is restricted
    }
  }

  private disconnectActiveNodes(): void {
    try {
      this.sourceNode?.disconnect();
    } catch {
      // ignore
    }
    try {
      this.gainNode?.disconnect();
    } catch {
      // ignore
    }
    this.sourceNode = null;
    this.gainNode = null;
  }

  attachUserFile(category: AudioCategory, fileName: string, file: File): void {
    const prev = this.userFiles[category].get(fileName);
    if (prev && prev.startsWith('blob:')) URL.revokeObjectURL(prev);
    this.userFiles[category].set(fileName, URL.createObjectURL(file));
  }

  hasFile(category: AudioCategory, fileName: string): boolean {
    if (!fileName) return false;
    return this.userFiles[category].has(fileName);
  }

  listAttachedFiles(category: AudioCategory): string[] {
    return Array.from(this.userFiles[category].keys());
  }

  play(
    category: AudioCategory,
    fileName: string,
    title: string,
    onStateChange: (state: CategoryAudioState) => void
  ): boolean {
    const url = this.userFiles[category].get(fileName);
    if (!url) {
      onStateChange({
        category,
        fileName,
        title,
        isPlaying: false,
        errorMessage: `ملف الصوت غير مرفق بعد في فئة ${AUDIO_CATEGORY_INFO[category].titleAr}: ${fileName} (مسار أندرويد: ${AUDIO_CATEGORY_INFO[category].androidFolder}${fileName})`,
      });
      return false;
    }

    if (this.audio) {
      this.audio.pause();
      this.audio = null;
    }
    this.disconnectActiveNodes();

    const el = new Audio(url);
    el.volume = 1;
    this.audio = el;
    this.ensureBoosterGraph(el, category);

    el.onended = () => {
      this.disconnectActiveNodes();
      onStateChange({
        category,
        fileName,
        title,
        isPlaying: false,
        errorMessage: null,
      });
    };
    el.play().catch(() => {
      onStateChange({
        category,
        fileName,
        title,
        isPlaying: false,
        errorMessage: 'تعذر تشغيل الملف الصوتي من المتصفح.',
      });
    });

    onStateChange({
      category,
      fileName,
      title,
      isPlaying: true,
      errorMessage: null,
    });
    return true;
  }

  pause(onStateChange: (state: CategoryAudioState) => void, current: CategoryAudioState): void {
    if (this.audio) {
      this.audio.pause();
      onStateChange({ ...current, isPlaying: false });
    }
  }

  stop(onStateChange: (state: CategoryAudioState) => void): void {
    if (this.audio) {
      this.audio.pause();
      this.audio.currentTime = 0;
      this.audio = null;
    }
    this.disconnectActiveNodes();
    onStateChange({
      category: null,
      fileName: '',
      title: '',
      isPlaying: false,
      errorMessage: null,
    });
  }
}

export const isolatedAudioEngine = new IsolatedAudioEngine();
