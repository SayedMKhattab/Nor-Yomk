import React from 'react';
import { PageCoverSkinDefinition } from '../types/noor';

const CornerOrnamentSvg: React.FC<{
  color: string;
  pattern: PageCoverSkinDefinition['pattern'];
  position: 'tr' | 'tl' | 'br' | 'bl';
}> = ({ color, pattern, position }) => {
  const rotate =
    position === 'tr'
      ? 'rotate(0)'
      : position === 'tl'
      ? 'scale(-1, 1)'
      : position === 'br'
      ? 'scale(1, -1)'
      : 'scale(-1, -1)';

  return (
    <svg
      width="36"
      height="36"
      viewBox="0 0 36 36"
      className="pointer-events-none shrink-0"
      style={{ transform: rotate }}
      aria-hidden="true"
    >
      <path d="M2 2 L34 2 L34 6 L6 6 L6 34 L2 34 Z" fill={color} fillOpacity="0.72" />
      {pattern === 'madinah' || pattern === 'kiswa' || pattern === 'saffron' ? (
        <>
          <polygon points="10,10 18,8 22,12 16,16 12,22 8,18" fill={color} fillOpacity="0.45" />
          <circle cx="14" cy="14" r="2.2" fill={color} />
        </>
      ) : pattern === 'andalus' || pattern === 'zellige' || pattern === 'samarkand' ? (
        <>
          <path d="M9 9 L20 9 L14.5 14.5 L9 20 Z" fill="none" stroke={color} strokeWidth="1.5" />
          <circle cx="13" cy="13" r="2" fill={color} />
        </>
      ) : (
        <>
          <path d="M8 8 Q18 8 18 18 Q8 18 8 8 Z" fill={color} fillOpacity="0.28" />
          <circle cx="12" cy="12" r="2" fill={color} />
        </>
      )}
    </svg>
  );
};

export const PageSkinPreview: React.FC<{
  skin: PageCoverSkinDefinition;
  isDarkTheme: boolean;
}> = ({ skin, isDarkTheme }) => {
  const bg = isDarkTheme ? skin.canvasDark : skin.canvasLight;
  const border = isDarkTheme ? skin.borderDark : skin.borderLight;
  const accent = isDarkTheme ? skin.accentDark : skin.accentLight;
  const headerBg = isDarkTheme ? skin.headerBgDark : skin.headerBgLight;
  const mushafBg = isDarkTheme ? skin.mushafPaperDark : skin.mushafPaperLight;

  return (
    <div
      className="relative overflow-hidden rounded-2xl border-2 p-3 transition-colors"
      style={{ backgroundColor: bg, borderColor: border }}
    >
      <div className="flex items-center justify-between">
        <CornerOrnamentSvg color={border} pattern={skin.pattern} position="tr" />
        <span
          className="rounded-lg px-2.5 py-0.5 text-[10px] font-bold"
          style={{ backgroundColor: headerBg, color: accent }}
        >
          {skin.editionAr}
        </span>
        <CornerOrnamentSvg color={border} pattern={skin.pattern} position="tl" />
      </div>

      <div
        className="my-2 rounded-xl border px-3 py-2.5 text-center"
        style={{ backgroundColor: mushafBg, borderColor: border }}
      >
        <p className="font-quran text-sm font-bold" style={{ color: accent }}>
          بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ
        </p>
        <div className="mt-1.5 flex justify-center gap-1.5">
          <span className="h-1 w-10 rounded-full opacity-45" style={{ backgroundColor: accent }} />
          <span className="h-1 w-4 rounded-full opacity-75" style={{ backgroundColor: border }} />
          <span className="h-1 w-10 rounded-full opacity-45" style={{ backgroundColor: accent }} />
        </div>
      </div>

      <div className="flex items-center justify-between">
        <CornerOrnamentSvg color={border} pattern={skin.pattern} position="br" />
        <CornerOrnamentSvg color={border} pattern={skin.pattern} position="bl" />
      </div>
    </div>
  );
};

interface PageCoverFrameProps {
  skin: PageCoverSkinDefinition;
  isDarkTheme: boolean;
  onOpenPageSkins?: () => void;
  children: React.ReactNode;
}

export const PageCoverFrame: React.FC<PageCoverFrameProps> = ({
  skin,
  isDarkTheme,
  onOpenPageSkins,
  children,
}) => {
  const border = isDarkTheme ? skin.borderDark : skin.borderLight;
  const accent = isDarkTheme ? skin.accentDark : skin.accentLight;
  const headerBg = isDarkTheme ? skin.headerBgDark : skin.headerBgLight;
  const isDefault = skin.id === 'ivory_noor';

  return (
    <div
      className="relative rounded-3xl border-2 p-3 sm:p-5 transition-colors"
      style={{
        borderColor: border,
        backgroundColor: isDarkTheme ? skin.canvasDark : skin.canvasLight,
      }}
    >
      {/* Subtle Ornamental Top Cover Strip */}
      <div
        className="mb-4 flex items-center justify-between gap-2 rounded-2xl border px-3 py-2 text-xs"
        style={{
          borderColor: `${border}66`,
          backgroundColor: headerBg,
        }}
      >
        <div className="flex items-center gap-2">
          <CornerOrnamentSvg color={border} pattern={skin.pattern} position="tr" />
          <div>
            <span className="font-bold" style={{ color: accent }}>
              غلاف الصفحة: {skin.nameAr}
            </span>
            {!isDefault && (
              <span className="mr-2 text-[11px] opacity-75">· {skin.editionAr}</span>
            )}
          </div>
        </div>
        {onOpenPageSkins && (
          <button
            type="button"
            onClick={onOpenPageSkins}
            className="min-h-[34px] shrink-0 rounded-xl border px-3 text-[11px] font-bold transition-opacity hover:opacity-85"
            style={{ borderColor: border, color: accent }}
          >
            تغيير الغلاف
          </button>
        )}
      </div>

      <div className="relative">{children}</div>

      {/* Bottom Ornamental Corner Flourish */}
      <div className="mt-3 flex items-center justify-between opacity-75">
        <CornerOrnamentSvg color={border} pattern={skin.pattern} position="br" />
        <span className="h-[1px] flex-1 mx-3" style={{ backgroundColor: `${border}55` }} />
        <CornerOrnamentSvg color={border} pattern={skin.pattern} position="bl" />
      </div>
    </div>
  );
};
