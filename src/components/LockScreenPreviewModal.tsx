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
  const [sampleWallpaper, setSampleWallpaper] = useState<'dark' | 'light'>('dark');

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
    hour12: false,
  });

  const formattedDate = now.toLocaleDateString('ar-EG', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  });

  const isDarkWall = sampleWallpaper === 'dark';

  return (
    <div
      dir="rtl"
      className={`fixed inset-0 z-50 flex flex-col items-center justify-between overflow-hidden px-6 py-8 transition-colors duration-300 ${
        isDarkWall
          ? 'bg-gradient-to-b from-[#1E293B] via-[#334155] to-[#0F172A] text-white'
          : 'bg-gradient-to-b from-[#CBD5E1] via-[#E2E8F0] to-[#94A3B8] text-[#0F172A]'
      }`}
    >
      {/* Subtle scrim so white text remains crisp over bright sample wallpaper */}
      {!isDarkWall && (
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0 bg-gradient-to-b from-black/20 via-transparent to-black/15"
        />
      )}

      {/* Top Controls */}
      <div className="relative z-10 flex w-full max-w-md items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <span
            className={`text-xs font-medium ${
              isDarkWall ? 'text-white/80' : 'text-[#0F172A]/80'
            }`}
          >
            معاينة فوق خلفيتك الأساسية (دون تغييرها)
          </span>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setSampleWallpaper((w) => (w === 'dark' ? 'light' : 'dark'))}
            className={`rounded-full px-3 py-1 text-[11px] font-semibold backdrop-blur-sm transition-colors ${
              isDarkWall
                ? 'bg-white/15 text-white hover:bg-white/25'
                : 'bg-black/10 text-[#0F172A] hover:bg-black/20'
            }`}
          >
            {isDarkWall ? 'خلفية فاتحة' : 'خلفية داكنة'}
          </button>
          <button
            type="button"
            onClick={onClose}
            aria-label="إغلاق المعاينة"
            className={`flex h-9 w-9 items-center justify-center rounded-full backdrop-blur-sm transition-colors ${
              isDarkWall
                ? 'bg-white/15 text-white hover:bg-white/25'
                : 'bg-black/10 text-[#0F172A] hover:bg-black/20'
            }`}
          >
            <X className="h-4 w-4" />
          </button>
        </div>
      </div>

      {/* Clock + Text-Only Ayah/Dhikr directly underneath (no card, no border) */}
      <div className="relative z-10 mb-20 flex w-full max-w-md flex-col items-center text-center">
        <p
          className={`text-7xl font-thin tracking-wide tabular-nums drop-shadow-md ${
            isDarkWall ? 'text-white' : 'text-white'
          }`}
        >
          {formattedClock}
        </p>
        <p
          className={`mt-1 text-sm font-medium drop-shadow ${
            isDarkWall ? 'text-white/90' : 'text-white/95'
          }`}
        >
          {formattedDate}
        </p>

        {currentItem && (
          <div
            className={`mt-5 max-w-sm px-2 transition-opacity duration-200 ${
              fading ? 'opacity-0' : 'opacity-100'
            }`}
          >
            <p className="font-quran text-xl leading-[1.9] font-bold text-white drop-shadow-[0_2px_8px_rgba(0,0,0,0.55)]">
              {currentItem.text}
            </p>
            <p className="mt-1.5 text-xs font-medium text-white/85 drop-shadow-[0_1px_4px_rgba(0,0,0,0.6)]">
              {currentItem.sourceAr}
            </p>
          </div>
        )}
      </div>

      {/* Subtle Bottom Actions */}
      <div className="relative z-10 flex w-full max-w-md items-center justify-center gap-6">
        <button
          type="button"
          onClick={handleNext}
          className="inline-flex min-h-[42px] items-center gap-1.5 text-sm font-semibold text-white/95 drop-shadow transition-opacity hover:opacity-80"
        >
          <RefreshCw className="h-4 w-4" />
          <span>تغيير</span>
        </button>

        {currentItem && (
          <button
            type="button"
            onClick={() =>
              onShare(`${currentItem.text}\n— ${currentItem.sourceAr}\nتطبيق نور يومك`)
            }
            aria-label="مشاركة"
            className="inline-flex min-h-[42px] items-center gap-1.5 text-sm font-semibold text-white/95 drop-shadow transition-opacity hover:opacity-80"
          >
            <Share2 className="h-4 w-4" />
            <span>مشاركة</span>
          </button>
        )}

        <button
          type="button"
          onClick={onClose}
          className="inline-flex min-h-[42px] items-center text-sm font-semibold text-white/85 drop-shadow transition-opacity hover:opacity-80"
        >
          إغلاق
        </button>
      </div>
    </div>
  );
};
