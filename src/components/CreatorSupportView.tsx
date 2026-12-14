import React from 'react';
import { ArrowRight, Copy, Heart, Play, Share2, Square } from 'lucide-react';
import { CREATOR_SUPPORT_DUA } from '../data/islamicContent';
import { CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
import { NoorAppSettings } from '../types/noor';
import { GeometricLattice } from './IslamicVisuals';

interface CreatorSupportViewProps {
  settings: NoorAppSettings;
  audioState: CategoryAudioState;
  onPlayAudio: () => void;
  onStopAudio: () => void;
  onShare: (text: string) => void;
  onCopy: (text: string) => void;
  onUpdateSettings: (patch: Partial<NoorAppSettings>) => void;
  onBack: () => void;
}

export const CreatorSupportView: React.FC<CreatorSupportViewProps> = ({
  settings,
  audioState,
  onPlayAudio,
  onStopAudio,
  onShare,
  onCopy,
  onUpdateSettings,
  onBack,
}) => {
  const hasAudio = isolatedAudioEngine.hasFile('dua', CREATOR_SUPPORT_DUA.audioFileName);
  const isThisAudioPlaying =
    audioState.isPlaying &&
    audioState.category === 'dua' &&
    audioState.fileName === CREATOR_SUPPORT_DUA.audioFileName;

  const fullText = `${CREATOR_SUPPORT_DUA.titleAr}\n\n${CREATOR_SUPPORT_DUA.lines.join('\n')}`;

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[#D8CEB8] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:hover:bg-[#19332A]"
            aria-label="الرجوع"
          >
            <ArrowRight className="h-5 w-5" />
          </button>
          <div>
            <h1 className="text-2xl font-bold sm:text-3xl">{CREATOR_SUPPORT_DUA.pageTitleAr}</h1>
            <p className="mt-1 text-sm text-[#556960] dark:text-[#A9BEB4]">
              خير ما تدعم به هذا العمل الصالح دعوة صادقة بظهر الغيب لصانع التطبيق ووالديه وأهله.
            </p>
          </div>
        </div>
      </header>

      <section className="relative overflow-hidden rounded-3xl border border-[#C9A23F]/45 bg-gradient-to-bl from-[#0B3D2E] via-[#11503D] to-[#082B20] p-6 text-[#FBF8F1] sm:p-10">
        <GeometricLattice className="pointer-events-none absolute -left-16 -top-16 h-64 w-64 text-[#C9A23F]" />

        <div className="relative z-10 space-y-6">
          <div className="flex items-center gap-2 text-[#E2BE62]">
            <Heart className="h-5 w-5 fill-[#E2BE62]" />
            <h2 className="font-quran text-xl font-bold sm:text-2xl">
              {CREATOR_SUPPORT_DUA.titleAr}
            </h2>
          </div>

          <div
            className="font-quran space-y-4 rounded-2xl border border-white/15 bg-black/15 p-5 leading-[2.1] sm:p-7"
            style={{ fontSize: `${1.35 * settings.arabicFontScale}rem` }}
          >
            {CREATOR_SUPPORT_DUA.lines.map((line, index) => (
              <p
                key={index}
                className={
                  index === CREATOR_SUPPORT_DUA.lines.length - 1
                    ? 'pt-2 text-center font-bold text-[#E2BE62]'
                    : ''
                }
              >
                {line}
              </p>
            ))}
          </div>

          <div className="flex flex-wrap items-center gap-3 pt-2">
            {hasAudio &&
              (isThisAudioPlaying ? (
                <button
                  type="button"
                  onClick={onStopAudio}
                  className="inline-flex min-h-[46px] items-center gap-2 rounded-xl bg-red-600 px-5 py-2.5 text-sm font-bold text-white transition-colors hover:bg-red-700"
                >
                  <Square className="h-4 w-4" />
                  <span>إيقاف الصوت</span>
                </button>
              ) : (
                <button
                  type="button"
                  onClick={onPlayAudio}
                  className="inline-flex min-h-[46px] items-center gap-2 rounded-xl bg-[#C9A23F] px-5 py-2.5 text-sm font-bold text-[#06231A] transition-colors hover:bg-[#E2BE62]"
                >
                  <Play className="h-4 w-4" />
                  <span>استماع للدعاء</span>
                </button>
              ))}

            <button
              type="button"
              onClick={() => onCopy(fullText)}
              className="inline-flex min-h-[46px] items-center gap-2 rounded-xl border border-white/25 bg-white/10 px-4 py-2.5 text-sm font-medium text-[#FBF8F1] transition-colors hover:bg-white/20"
            >
              <Copy className="h-4 w-4" />
              <span>نسخ الدعاء</span>
            </button>

            <button
              type="button"
              onClick={() => onShare(`${fullText}\n\n— تطبيق نور يومك`)}
              className="inline-flex min-h-[46px] items-center gap-2 rounded-xl border border-white/25 bg-white/10 px-4 py-2.5 text-sm font-medium text-[#FBF8F1] transition-colors hover:bg-white/20"
            >
              <Share2 className="h-4 w-4" />
              <span>مشاركة الدعاء</span>
            </button>
          </div>
        </div>
      </section>

      <section className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[#E2DAC7] bg-white p-5 dark:border-[#234136] dark:bg-[#10231C]">
        <div>
          <h3 className="text-base font-bold">التذكير الأسبوعي بالدعاء لصانع التطبيق</h3>
          <p className="mt-1 text-xs text-[#556960] dark:text-[#A9BEB4]">
            يذكّرك أسبوعياً بالدعاء لصانع التطبيق وأهله دون إزعاج أو تكرار في نفس الأسبوع.
          </p>
        </div>
        <button
          type="button"
          onClick={() =>
            onUpdateSettings({ weeklyCreatorDuaEnabled: !settings.weeklyCreatorDuaEnabled })
          }
          className={`min-h-[44px] rounded-xl px-4 py-2 text-xs font-semibold transition-colors ${
            settings.weeklyCreatorDuaEnabled
              ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
              : 'border border-[#D8CEB8] text-[#556960] dark:border-[#234136] dark:text-[#A9BEB4]'
          }`}
        >
          {settings.weeklyCreatorDuaEnabled ? 'التذكير الأسبوعي مفعل' : 'التذكير الأسبوعي متوقف'}
        </button>
      </section>
    </div>
  );
};
