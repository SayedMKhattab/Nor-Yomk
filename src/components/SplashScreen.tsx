import React, { useEffect } from 'react';
import { APP_IDENTITY } from '../data/islamicContent';
import { GeometricLattice } from './IslamicVisuals';

interface SplashScreenProps {
  onComplete: () => void;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ onComplete }) => {
  useEffect(() => {
    const timer = window.setTimeout(() => {
      onComplete();
    }, 1400);
    return () => window.clearTimeout(timer);
  }, [onComplete]);

  return (
    <div
      onClick={onComplete}
      className="fixed inset-0 z-50 flex cursor-pointer flex-col items-center justify-center overflow-hidden bg-gradient-to-b from-[#0B3D2E] via-[#0F4D3A] to-[#07261D] px-6 text-[#FBF8F1]"
    >
      <GeometricLattice className="pointer-events-none absolute h-[420px] w-[420px] text-[#C9A23F]" />

      <div className="relative z-10 flex w-full max-w-xl flex-col items-center text-center">
        <img
          src="/assets/noor_logo.png"
          alt={APP_IDENTITY.nameAr}
          className="h-28 w-28 object-contain sm:h-32 sm:w-32"
        />

        <h1 className="font-quran mt-5 text-4xl font-bold tracking-wide text-[#FBF8F1] sm:text-5xl">
          {APP_IDENTITY.nameAr}
        </h1>
        <p className="mt-2 text-lg font-medium text-[#E2BE62]">
          {APP_IDENTITY.sloganAr}
        </p>

        <div className="mt-6 w-full rounded-2xl border border-[#C9A23F]/25 bg-white/8 p-5 backdrop-blur-sm">
          <p className="font-quran text-xl leading-relaxed text-[#FBF8F1]/95">
            {APP_IDENTITY.creatorSupplicationAr}
          </p>
        </div>

        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            onComplete();
          }}
          className="mt-7 min-h-[44px] rounded-xl border border-[#C9A23F]/45 bg-white/10 px-6 py-2 text-sm font-semibold text-[#FBF8F1] transition-colors hover:bg-white/20"
        >
          دخول مباشر إلى التطبيق
        </button>
      </div>
    </div>
  );
};
