import React from 'react';
import { PageCoverSkinDefinition } from '../types/noor';

const CornerOrnamentSvg: React.FC<{
  color: string;
  accent: string;
  pattern: PageCoverSkinDefinition['pattern'];
  position: 'tr' | 'tl' | 'br' | 'bl';
  size?: number;
}> = ({ color, accent, pattern, position, size = 44 }) => {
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
      width={size}
      height={size}
      viewBox="0 0 44 44"
      className="pointer-events-none shrink-0"
      style={{ transform: rotate }}
      aria-hidden="true"
    >
      <path d="M2 2 L42 2 L42 5.5 L5.5 5.5 L5.5 42 L2 42 Z" fill={color} fillOpacity="0.82" />
      <path d="M7 7 L34 7 M7 7 L7 34" stroke={accent} strokeWidth="1" strokeOpacity="0.55" />

      {pattern === 'madinah' || pattern === 'kiswa' || pattern === 'saffron' ? (
        <g transform="translate(17,17)">
          <rect x="-6.5" y="-6.5" width="13" height="13" fill={accent} fillOpacity="0.2" stroke={accent} strokeWidth="1.1" />
          <rect
            x="-6.5"
            y="-6.5"
            width="13"
            height="13"
            transform="rotate(45)"
            fill="none"
            stroke={color}
            strokeWidth="1.1"
          />
          <circle cx="0" cy="0" r="2.3" fill={accent} />
        </g>
      ) : pattern === 'andalus' || pattern === 'zellige' || pattern === 'samarkand' ? (
        <g>
          <polygon
            points="17,8 26,17 17,26 8,17"
            fill={accent}
            fillOpacity="0.2"
            stroke={accent}
            strokeWidth="1.2"
          />
          <circle cx="17" cy="17" r="2.6" fill={color} />
          <circle cx="36" cy="5.5" r="1.7" fill={accent} />
          <circle cx="5.5" cy="36" r="1.7" fill={accent} />
        </g>
      ) : pattern === 'ottoman' || pattern === 'damascus' ? (
        <g>
          <path
            d="M8 8 Q24 9 23 23 Q9 24 8 8 Z"
            fill={accent}
            fillOpacity="0.2"
            stroke={accent}
            strokeWidth="1.1"
          />
          <circle cx="15" cy="15" r="2.4" fill={color} />
          <circle cx="29" cy="10" r="1.5" fill={accent} fillOpacity="0.7" />
          <circle cx="10" cy="29" r="1.5" fill={accent} fillOpacity="0.7" />
        </g>
      ) : (
        <g>
          <polygon
            points="17,9 22,11 25,17 22,23 17,25 11,23 9,17 11,11"
            fill={accent}
            fillOpacity="0.16"
            stroke={color}
            strokeWidth="1.1"
          />
          <circle cx="17" cy="17" r="2.4" fill={accent} />
        </g>
      )}
    </svg>
  );
};

export const MushafOrnamentCorners: React.FC<{
  skin: PageCoverSkinDefinition;
  isDarkTheme: boolean;
}> = ({ skin, isDarkTheme }) => {
  const border = isDarkTheme ? skin.borderDark : skin.borderLight;
  const accent = isDarkTheme ? skin.accentDark : skin.accentLight;
  return (
    <div className="pointer-events-none absolute inset-2 z-10 flex flex-col justify-between">
      <div className="flex items-start justify-between">
        <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="tr" size={40} />
        <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="tl" size={40} />
      </div>
      <div className="flex items-end justify-between">
        <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="br" size={40} />
        <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="bl" size={40} />
      </div>
    </div>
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
      className="relative overflow-hidden rounded-2xl border-2 p-2.5 shadow-sm transition-colors"
      style={{
        background: `linear-gradient(135deg, ${bg}, ${headerBg}, ${bg})`,
        borderColor: border,
      }}
    >
      <div
        className="relative overflow-hidden rounded-xl border-2 px-3 py-3 text-center"
        style={{ backgroundColor: mushafBg, borderColor: border }}
      >
        {/* Inner hairline */}
        <div
          className="pointer-events-none absolute inset-1.5 rounded-lg border opacity-45"
          style={{ borderColor: accent }}
        />

        <div className="relative z-10 flex items-center justify-between">
          <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="tr" size={28} />
          <span
            className="rounded-full border px-2.5 py-0.5 text-[10px] font-bold"
            style={{ backgroundColor: headerBg, borderColor: `${border}88`, color: accent }}
          >
            {skin.editionAr}
          </span>
          <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="tl" size={28} />
        </div>

        <p className="font-quran relative z-10 my-2 text-base font-bold" style={{ color: accent }}>
          بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ
        </p>

        <div className="relative z-10 flex items-center justify-between">
          <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="br" size={28} />
          <div className="flex flex-1 items-center justify-center gap-1.5 px-2">
            <span className="h-1 flex-1 rounded-full opacity-40" style={{ backgroundColor: accent }} />
            <span className="h-1.5 w-3 rounded-full opacity-80" style={{ backgroundColor: border }} />
            <span className="h-1 flex-1 rounded-full opacity-40" style={{ backgroundColor: accent }} />
          </div>
          <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="bl" size={28} />
        </div>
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
      {/* Inner Hairline Frame */}
      <div
        className="pointer-events-none absolute inset-2 rounded-2xl border opacity-35"
        style={{ borderColor: accent }}
      />

      {/* Ornamental Top Cover Strip */}
      <div
        className="relative z-10 mb-4 flex items-center justify-between gap-2 rounded-2xl border px-3 py-2 text-xs"
        style={{
          borderColor: `${border}77`,
          backgroundColor: headerBg,
        }}
      >
        <div className="flex items-center gap-2">
          <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="tr" size={32} />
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

      <div className="relative z-10">{children}</div>

      {/* Bottom Ornamental Corner Flourish */}
      <div className="relative z-10 mt-3 flex items-center justify-between opacity-85">
        <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="br" size={34} />
        <span className="mx-3 h-[1px] flex-1" style={{ backgroundColor: `${border}66` }} />
        <CornerOrnamentSvg color={border} accent={accent} pattern={skin.pattern} position="bl" size={34} />
      </div>
    </div>
  );
};
