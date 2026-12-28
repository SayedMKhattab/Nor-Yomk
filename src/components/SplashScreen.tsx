import React, { useEffect } from 'react';
import { APP_IDENTITY } from '../data/islamicContent';

interface SplashScreenProps {
  onComplete: () => void;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ onComplete }) => {
  useEffect(() => {
    const timer = window.setTimeout(() => {
      onComplete();
    }, 1600);
    return () => window.clearTimeout(timer);
  }, [onComplete]);

  return (
    <div
      onClick={onComplete}
      className="fixed inset-0 z-50 flex cursor-pointer flex-col items-center justify-end overflow-hidden bg-[#040B18] text-[#FBF8F1]"
    >
      <img
        src="/assets/aistudio/file_00000000f6089210903d5291e64325d6_9d529030.png"
        alt={APP_IDENTITY.nameAr}
        className="pointer-events-none absolute inset-0 h-full w-full object-cover object-center"
      />

      {/* Subtle bottom scrim only so the center calligraphy and mosque remain unobstructed */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-0 bg-gradient-to-b from-transparent via-transparent to-[#040B18]/85"
      />

      <div className="relative z-10 flex w-full max-w-md flex-col items-center px-5 pb-8 text-center">
        <div className="w-full rounded-2xl border border-[#E2BE62]/35 bg-[#081426]/65 px-4 py-3 backdrop-blur-sm">
          <p className="font-quran text-base leading-relaxed text-[#FBF8F1]/95 sm:text-lg">
            {APP_IDENTITY.creatorSupplicationAr}
          </p>
        </div>

        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            onComplete();
          }}
          className="mt-3 min-h-[44px] rounded-xl border border-[#E2BE62]/50 bg-[#081426]/70 px-6 py-2 text-sm font-bold text-[#F8E7B4] backdrop-blur-sm transition-colors hover:bg-[#081426]/90"
        >
          دخول مباشر إلى التطبيق
        </button>
      </div>
    </div>
  );
};
