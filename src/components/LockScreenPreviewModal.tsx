import React, { useEffect, useMemo, useState } from 'react';
import { RefreshCw, Share2, X } from 'lucide-react';
import {
  LockScreenContentMode,
  buildLockScreenPool,
} from '../data/lockScreenContent';
import { DhikrItem } from '../types/noor';

interface LockScreenPreviewModalProps {
  isOpen: boolean;
  mode: LockScreenContentMode;
  adhkar: DhikrItem[];
  onClose: () => void;
  onShare: (text: string) => void;
}

export const LockScreenPreviewModal: React.FC<LockScreenPreviewModalProps> = ({
  isOpen,
  mode,
  adhkar,
  onClose,
  onShare,
}) => {
  const pool = useMemo(() => buildLockScreenPool(mode, adhkar), [mode, adhkar]);
  const [index, setIndex] = useState(0);
  const [now, setNow] = useState(() => new Date());
  const [fading, setFading] = useState(false);

  useEffect(() => {
    if (!isOpen) return;
    setNow(new Date());
    const id = window.setInterval(() => setNow(new Date()), 15_000);
    return () => window.clearInterval(id);
  }, [isOpen]);

  useEffect(() => {
    setIndex(0);
  }, [mode]);

  if (!isOpen) return null;

  const currentItem = pool[index % Math.max(1, pool.length)] ?? pool[0];

  const handleNext = () => {
    setFading(true);
    window.setTimeout(() => {
      setIndex((prev) => (prev + 1) % Math.max(1, pool.length));
      setFading(false);
    }, 180);
  };

  const formattedClock = now.toLocaleTimeString('ar-EG', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: true,
  });

  const formattedDate = now.toLocaleDateString('ar-EG', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  });

  return (
    <div
      dir="rtl"
      className="fixed inset-0 z-50 flex flex-col items-center justify-between overflow-hidden bg-gradient-to-b from-[#041712] via-[#092F24] to-[#051B14] px-6 py-8 text-[#FBF8F1]"
    >
      {/* Decorative Islamic Geometric SVG Backdrop */}
      <svg
        aria-hidden="true"
        viewBox="0 0 400 400"
        className="pointer-events-none absolute -top-20 left-1/2 h-[420px] w-[420px] -translate-x-1/2 opacity-15"
      >
        <defs>
          <linearGradient id="noorGold" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stopColor="#E9C972" />
            <stop offset="100%" stopColor="#9A7624" />
          </linearGradient>
        </defs>
        <circle cx="200" cy="200" r="175" fill="none" stroke="url(#noorGold)" strokeWidth="1.2" />
        <circle cx="200" cy="200" r="140" fill="none" stroke="url(#noorGold)" strokeWidth="0.9" strokeDasharray="6 6" />
        <rect
          x="100"
          y="100"
          width="200"
          height="200"
          fill="none"
          stroke="url(#noorGold)"
          strokeWidth="1"
          transform="rotate(0 200 200)"
        />
        <rect
          x="100"
          y="100"
          width="200"
          height="200"
          fill="none"
          stroke="url(#noorGold)"
          strokeWidth="1"
          transform="rotate(45 200 200)"
        />
      </svg>

      {/* Top Close & Live Lock Screen Clock */}
      <div className="relative z-10 flex w-full max-w-md flex-col items-center">
        <div className="flex w-full items-center justify-between">
          <span className="text-xs font-semibold tracking-wide text-[#E2BE62]">
            معاينة شاشة القفل
          </span>
          <button
            type="button"
            onClick={onClose}
            aria-label="إغلاق المعاينة"
            className="flex h-10 w-10 items-center justify-center rounded-full border border-[#E2BE62]/30 bg-white/5 text-[#FBF8F1] transition-colors hover:bg-white/15"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <p className="mt-6 text-5xl font-bold tracking-tight tabular-nums text-[#FBF8F1] sm:text-6xl">
          {formattedClock}
        </p>
        <p className="mt-1.5 text-sm text-[#CBE2D6]">{formattedDate}</p>
      </div>

      {/* Central Emerald & Gold Ornate Ayah / Dhikr Card */}
      {currentItem && (
        <div
          className={`relative z-10 my-6 w-full max-w-md rounded-3xl border border-[#C9A23F]/55 bg-[#0C3B2D]/80 p-7 text-center shadow-2xl backdrop-blur-md transition-all duration-200 ${
            fading ? 'scale-[0.98] opacity-0' : 'scale-100 opacity-100'
          }`}
        >
          <div className="mx-auto inline-flex items-center gap-2 rounded-full border border-[#E2BE62]/40 bg-[#C9A23F]/15 px-4 py-1 text-xs font-bold text-[#E9C972]">
            <span>✦</span>
            <span>{currentItem.badgeAr}</span>
            <span>✦</span>
          </div>

          <p className="font-quran mt-6 text-2xl leading-[2] text-[#FBF8F1] sm:text-[1.7rem]">
            {currentItem.text}
          </p>

          <div className="mx-auto my-5 h-px w-24 bg-gradient-to-r from-transparent via-[#C9A23F] to-transparent" />

          <p className="text-sm font-semibold text-[#E2BE62]">{currentItem.sourceAr}</p>
          {currentItem.reflectionHintAr && (
            <p className="mt-1.5 text-xs text-[#CBE2D6]/90">{currentItem.reflectionHintAr}</p>
          )}
        </div>
      )}

      {/* Bottom Interactive Controls */}
      <div className="relative z-10 flex w-full max-w-md flex-col gap-3">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={handleNext}
            className="inline-flex min-h-[48px] flex-1 items-center justify-center gap-2 rounded-2xl bg-[#C9A23F] px-5 text-sm font-bold text-[#07261D] transition-transform hover:bg-[#D9B451] active:scale-[0.98]"
          >
            <RefreshCw className="h-4 w-4" />
            <span>آية / ذكر آخر</span>
          </button>

          {currentItem && (
            <button
              type="button"
              onClick={() =>
                onShare(`${currentItem.text}\n— ${currentItem.sourceAr}\nتطبيق نور يومك`)
              }
              aria-label="مشاركة"
              className="inline-flex min-h-[48px] items-center justify-center gap-2 rounded-2xl border border-[#E2BE62]/45 bg-white/10 px-4 text-sm font-semibold text-[#FBF8F1] transition-colors hover:bg-white/20"
            >
              <Share2 className="h-4 w-4 text-[#E2BE62]" />
              <span>مشاركة</span>
            </button>
          )}
        </div>

        <button
          type="button"
          onClick={onClose}
          className="min-h-[46px] w-full rounded-2xl border border-white/20 bg-white/5 text-sm font-semibold text-[#E9F3EE] transition-colors hover:bg-white/10"
        >
          العودة إلى نور يومك
        </button>
      </div>
    </div>
  );
};
