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
    }, 3000);
    return () => window.clearTimeout(timer);
  }, [onComplete]);

  return (
    <div className="fixed inset-0 z-50 flex flex-col items-center justify-center overflow-hidden bg-gradient-to-b from-[#0B3D2E] via-[#0F4D3A] to-[#07261D] px-6 text-[#FBF8F1]">
      <GeometricLattice className="pointer-events-none absolute h-[420px] w-[420px] text-[#C9A23F]" />

      <div className="relative z-10 flex w-full max-w-xl flex-col items-center text-center">
        <img
          src="/assets/noor_logo.png"
          alt={APP_IDENTITY.nameAr}
          className="h-32 w-32 object-contain"
        />

        <h1 className="font-quran mt-6 text-4xl font-bold tracking-wide text-[#FBF8F1] sm:text-5xl">
          {APP_IDENTITY.nameAr}
        </h1>
        <p className="mt-2 text-lg font-medium text-[#E2BE62]">
          {APP_IDENTITY.sloganAr}
        </p>

        <div className="mt-8 w-full rounded-2xl border border-[#C9A23F]/25 bg-white/8 p-6 backdrop-blur-sm">
          <p className="font-quran text-xl leading-relaxed text-[#FBF8F1]/95">
            {APP_IDENTITY.creatorSupplicationAr}
          </p>
        </div>

        <button
          type="button"
          onClick={onComplete}
          className="mt-8 min-h-[44px] px-5 py-2 text-sm text-[#FBF8F1]/75 underline-offset-4 transition-colors hover:text-[#E2BE62] hover:underline"
        >
          متابعة إلى الرئيسية
        </button>
      </div>
    </div>
  );
};
