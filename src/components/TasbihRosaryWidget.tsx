import React, { useMemo, useState } from 'react';
import { Palette, RotateCcw, Sparkles, Volume2, VolumeX } from 'lucide-react';
import {
  DEFAULT_TAP_SOUND_ID,
  TASBIH_PHRASES,
  TASBIH_SKINS,
  getTapSoundProfile,
  getTasbihSkin,
} from '../data/skinsCatalog';
import { NoorAppSettings, TasbihSkinDefinition, TasbihState } from '../types/noor';

interface TasbihRosaryWidgetProps {
  tasbih: TasbihState;
  settings: NoorAppSettings;
  equippedSkinId: string;
  unlockedSkinIds: string[];
  onTap: () => void;
  onChangeMode: (mode: 33 | 99) => void;
  onChangePhrase: (phraseId: string) => void;
  onResetCurrent: () => void;
  onEquipSkin: (skinId: string) => void;
  onOpenSkinsStore: () => void;
  equippedTapSoundId?: string;
  onToggleMuteTapSound?: () => void;
  onOpenTapSoundsStore?: () => void;
}

function triggerBeadHaptic() {
  if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
    navigator.vibrate(14);
  }
}

export const TasbihSkinPreview: React.FC<{ skin: TasbihSkinDefinition; size?: number }> = ({
  skin,
  size = 88,
}) => {
  const gradId = `preview_${skin.id}`;
  const activeGradId = `preview_act_${skin.id}`;
  const imamGradId = `preview_imam_${skin.id}`;
  const shadowId = `preview_shadow_${skin.id}`;
  const beads = Array.from({ length: 11 }, (_, idx) => {
    const angle = ((idx - 5) / 10) * Math.PI * 1.38 + Math.PI / 2;
    const cx = 50 + 32 * Math.cos(angle);
    const cy = 56 + 32 * Math.sin(angle);
    const isDiv = idx === 3 || idx === 7;
    return { cx, cy, active: idx <= 4, isDiv };
  });

  return (
    <div
      className="flex shrink-0 items-center justify-center rounded-2xl border p-1 shadow-inner"
      style={{
        width: size,
        height: size,
        backgroundColor: skin.medallionBg,
        borderColor: `${skin.dividerColor}88`,
      }}
    >
      <svg width={size - 10} height={size - 10} viewBox="0 0 100 100" aria-hidden="true">
        <defs>
          <radialGradient id={gradId} cx="30%" cy="26%" r="72%">
            <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.88" />
            <stop offset="22%" stopColor={skin.beadLight} />
            <stop offset="62%" stopColor={skin.beadBase} />
            <stop offset="100%" stopColor={skin.beadDark} />
          </radialGradient>
          <radialGradient id={activeGradId} cx="30%" cy="26%" r="72%">
            <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.95" />
            <stop offset="35%" stopColor={skin.beadActive} />
            <stop offset="100%" stopColor={skin.beadDark} />
          </radialGradient>
          <radialGradient id={imamGradId} cx="32%" cy="24%" r="76%">
            <stop offset="0%" stopColor="#FFF8DE" stopOpacity="0.9" />
            <stop offset="45%" stopColor={skin.imamColor} />
            <stop offset="100%" stopColor={skin.beadDark} />
          </radialGradient>
          <filter id={shadowId} x="-25%" y="-25%" width="150%" height="150%">
            <feDropShadow dx="0.8" dy="1.4" stdDeviation="1.1" floodOpacity="0.32" />
          </filter>
        </defs>

        <circle
          cx="50"
          cy="56"
          r="32"
          fill="none"
          stroke={skin.cordColor}
          strokeWidth="2.2"
          strokeOpacity="0.6"
        />

        {/* Multi-strand Silk Tassel */}
        <g>
          <line x1="46" y1="6" x2="49" y2="18" stroke={skin.tasselColor} strokeWidth="1.5" strokeLinecap="round" opacity="0.78" />
          <line x1="50" y1="4" x2="50" y2="18" stroke={skin.tasselColor} strokeWidth="2.6" strokeLinecap="round" />
          <line x1="54" y1="6" x2="51" y2="18" stroke={skin.tasselColor} strokeWidth="1.5" strokeLinecap="round" opacity="0.78" />
          <circle cx="50" cy="18" r="2.6" fill={skin.dividerColor} />
          <ellipse
            cx="50"
            cy="24.5"
            rx="5.2"
            ry="6.8"
            fill={`url(#${imamGradId})`}
            stroke={skin.dividerColor}
            strokeWidth="1.2"
            filter={`url(#${shadowId})`}
          />
        </g>

        {beads.map((b, idx) => {
          const r = b.isDiv ? 6.1 : b.active ? 5.6 : 5.0;
          return (
            <g key={idx} filter={`url(#${shadowId})`}>
              <circle
                cx={b.cx}
                cy={b.cy}
                r={r}
                fill={b.active ? `url(#${activeGradId})` : `url(#${gradId})`}
                stroke={b.isDiv || b.active ? skin.dividerColor : 'rgba(0,0,0,0.2)'}
                strokeWidth={b.isDiv ? 1.2 : 0.7}
              />
              <circle
                cx={b.cx - r * 0.32}
                cy={b.cy - r * 0.32}
                r={r * 0.22}
                fill="#FFFFFF"
                fillOpacity="0.75"
              />
            </g>
          );
        })}
      </svg>
    </div>
  );
};

export const TasbihRosaryWidget: React.FC<TasbihRosaryWidgetProps> = ({
  tasbih,
  settings,
  equippedSkinId,
  unlockedSkinIds,
  onTap,
  onChangeMode,
  onChangePhrase,
  onResetCurrent,
  onEquipSkin,
  onOpenSkinsStore,
  equippedTapSoundId = DEFAULT_TAP_SOUND_ID,
  onToggleMuteTapSound,
  onOpenTapSoundsStore,
}) => {
  const [pulseBead, setPulseBead] = useState(false);
  const skin = useMemo(() => getTasbihSkin(equippedSkinId), [equippedSkinId]);
  const tapSoundProfile = useMemo(
    () => getTapSoundProfile(equippedTapSoundId),
    [equippedTapSoundId]
  );
  const isTapMuted = tapSoundProfile.id === 'tap_silent';
  const activePhrase =
    TASBIH_PHRASES.find((p) => p.id === tasbih.activePhraseId) ?? TASBIH_PHRASES[0];

  const ownedSkins = useMemo(
    () => TASBIH_SKINS.filter((s) => unlockedSkinIds.includes(s.id)),
    [unlockedSkinIds]
  );

  const target = tasbih.mode === 99 ? 99 : 33;
  const activeRingBeads = tasbih.mode === 33 ? tasbih.currentCount : tasbih.currentCount % 33;
  const phaseIndex = tasbih.mode === 99 ? Math.floor(tasbih.currentCount / 33) + 1 : 1;
  const progressPct = Math.min(100, (tasbih.currentCount / target) * 100);

  const beadGradId = `tasbih_bead_${skin.id}`;
  const activeGradId = `tasbih_active_${skin.id}`;
  const imamGradId = `tasbih_imam_${skin.id}`;
  const beadShadowId = `tasbih_shadow_${skin.id}`;

  const beads = useMemo(() => {
    const totalBeads = 33;
    const cxCenter = 150;
    const cyCenter = 160;
    const radius = 112;
    return Array.from({ length: totalBeads }, (_, i) => {
      const span = Math.PI * 1.84;
      const startAngle = -Math.PI / 2 + Math.PI * 0.08;
      const angle = startAngle + (i / (totalBeads - 1)) * span;
      const x = cxCenter + radius * Math.cos(angle);
      const y = cyCenter + radius * Math.sin(angle);
      const isDivider = i === 10 || i === 21;
      const isActive = i < activeRingBeads;
      const isLatest = activeRingBeads > 0 && i === activeRingBeads - 1;
      return { x, y, isDivider, isActive, isLatest, idx: i };
    });
  }, [activeRingBeads]);

  const bezelDots = useMemo(
    () =>
      Array.from({ length: 12 }, (_, p) => {
        const a = (p * Math.PI) / 6;
        return { x: 150 + 70 * Math.cos(a), y: 160 + 70 * Math.sin(a) };
      }),
    []
  );

  const outerRadius = 128;
  const outerCircumference = 2 * Math.PI * outerRadius;
  const outerOffset = outerCircumference - (progressPct / 100) * outerCircumference;

  const handleBeadTap = () => {
    triggerBeadHaptic();
    setPulseBead(true);
    window.setTimeout(() => setPulseBead(false), 160);
    onTap();
  };

  return (
    <section className="noor-card overflow-hidden border-[#C9A23F]/45 p-5 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <p className="text-xs font-bold text-[#135E46] dark:text-[#34B288]">
            السبحة الإلكترونية التفاعلية · {skin.nameAr}
          </p>
          <h2 className="mt-0.5 text-lg font-bold sm:text-xl">المسبحة اليومية</h2>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="inline-flex rounded-xl border border-[#D8CEB8] bg-[#F3EDE0] p-1 dark:border-[#234136] dark:bg-[#0D211A]">
            <button
              type="button"
              onClick={() => onChangeMode(33)}
              className={`min-h-[38px] rounded-lg px-3.5 text-xs font-bold transition-colors ${
                tasbih.mode === 33
                  ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                  : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
              }`}
            >
              سبحة 33
            </button>
            <button
              type="button"
              onClick={() => onChangeMode(99)}
              className={`min-h-[38px] rounded-lg px-3.5 text-xs font-bold transition-colors ${
                tasbih.mode === 99
                  ? 'bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                  : 'text-[#556960] hover:text-[#14241E] dark:text-[#A9BEB4]'
              }`}
            >
              سبحة 99
            </button>
          </div>

          <button
            type="button"
            onClick={onOpenSkinsStore}
            className="inline-flex min-h-[44px] items-center gap-1.5 rounded-xl border border-[#C9A23F]/55 bg-[#FBF6E8] px-3.5 text-xs font-bold text-[#7D5E12] transition-colors hover:bg-[#F3E7C4] dark:border-[#C9A23F]/40 dark:bg-[#19281F] dark:text-[#E2BE62]"
          >
            <Palette className="h-4 w-4" />
            <span>متجر الأسكنات</span>
          </button>
        </div>
      </div>

      {/* Tap Sound Status & Store Shortcut */}
      <div className="mt-3 flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[#E2DAC7] bg-[#FBF8F1] px-3 py-2 dark:border-[#234136] dark:bg-[#0D211A]">
        <button
          type="button"
          onClick={() => onToggleMuteTapSound?.()}
          className="inline-flex min-h-[36px] items-center gap-2 rounded-lg px-1.5 text-xs font-semibold text-[#14241E] transition-colors hover:text-[#0B3D2E] dark:text-[#F3EFE6] dark:hover:text-[#34B288]"
        >
          {isTapMuted ? (
            <VolumeX className="h-4 w-4 text-[#556960] dark:text-[#A9BEB4]" />
          ) : (
            <Volume2 className="h-4 w-4 text-[#135E46] dark:text-[#34B288]" />
          )}
          <span>
            {isTapMuted
              ? 'صوت التسبيح مكتوم (اضغط للتشغيل)'
              : `صوت النقرة: ${tapSoundProfile.nameAr}`}
          </span>
        </button>

        {onOpenTapSoundsStore && (
          <button
            type="button"
            onClick={onOpenTapSoundsStore}
            className="min-h-[36px] rounded-lg border border-[#D8CEB8] px-3 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:text-[#E2BE62] dark:hover:bg-[#19332A]"
          >
            أصوات التسبيح
          </button>
        )}
      </div>

      {/* Phrase Selector */}
      <div className="mt-4 flex gap-2 overflow-x-auto pb-1">
        {TASBIH_PHRASES.map((phrase) => {
          const selected = phrase.id === activePhrase.id;
          return (
            <button
              key={phrase.id}
              type="button"
              onClick={() => onChangePhrase(phrase.id)}
              className={`min-h-[38px] shrink-0 whitespace-nowrap rounded-xl border px-3 py-1.5 text-xs font-semibold transition-colors ${
                selected
                  ? 'border-[#C9A23F] bg-[#0B3D2E] text-[#FBF8F1] dark:bg-[#34B288] dark:text-[#06231A]'
                  : 'border-[#E2DAC7] bg-white text-[#14241E] hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C] dark:text-[#F3EFE6]'
              }`}
            >
              {phrase.textAr}
            </button>
          );
        })}
      </div>

      <div className="mt-5 grid items-center gap-6 lg:grid-cols-[minmax(280px,330px)_1fr]">
        {/* Interactive 3D Bead Rosary Canvas */}
        <div className="flex flex-col items-center">
          <button
            type="button"
            onClick={handleBeadTap}
            aria-label="اضغط للتسبيح"
            className={`group relative flex items-center justify-center rounded-full p-1 transition-transform duration-150 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#C9A23F] ${
              pulseBead ? 'scale-[0.985]' : 'active:scale-[0.97]'
            }`}
          >
            <svg width="294" height="304" viewBox="0 0 300 300" className="max-w-full">
              <defs>
                <radialGradient id={beadGradId} cx="30%" cy="26%" r="74%">
                  <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.86" />
                  <stop offset="22%" stopColor={skin.beadLight} />
                  <stop offset="62%" stopColor={skin.beadBase} />
                  <stop offset="100%" stopColor={skin.beadDark} />
                </radialGradient>
                <radialGradient id={activeGradId} cx="30%" cy="26%" r="74%">
                  <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.95" />
                  <stop offset="38%" stopColor={skin.beadActive} />
                  <stop offset="100%" stopColor={skin.beadDark} />
                </radialGradient>
                <radialGradient id={imamGradId} cx="35%" cy="25%" r="75%">
                  <stop offset="0%" stopColor="#FFF8DE" stopOpacity="0.92" />
                  <stop offset="45%" stopColor={skin.imamColor} />
                  <stop offset="100%" stopColor={skin.beadDark} />
                </radialGradient>
                <filter id={beadShadowId} x="-30%" y="-30%" width="160%" height="160%">
                  <feDropShadow dx="1" dy="2" stdDeviation="1.4" floodOpacity="0.32" />
                </filter>
              </defs>

              {/* Outer Progress Arc */}
              <circle
                cx="150"
                cy="160"
                r={outerRadius}
                fill="none"
                stroke={skin.cordColor}
                strokeOpacity="0.18"
                strokeWidth="4.5"
              />
              <circle
                cx="150"
                cy="160"
                r={outerRadius}
                fill="none"
                stroke={skin.beadActive}
                strokeWidth="4.5"
                strokeLinecap="round"
                strokeDasharray={outerCircumference}
                strokeDashoffset={outerOffset}
                transform="rotate(-90 150 160)"
                className="transition-all duration-150"
              />

              {/* Rosary String */}
              <circle
                cx="150"
                cy="160"
                r="112"
                fill="none"
                stroke={skin.cordColor}
                strokeWidth="2.6"
                strokeOpacity="0.72"
              />

              {/* Multi-strand Silk Tassel & Sculpted Imam Bead */}
              <g>
                <line x1="143" y1="6" x2="148" y2="27" stroke={skin.tasselColor} strokeWidth="2" strokeLinecap="round" opacity="0.75" />
                <line x1="146" y1="4" x2="149" y2="27" stroke={skin.tasselColor} strokeWidth="2.2" strokeLinecap="round" opacity="0.88" />
                <line x1="150" y1="3" x2="150" y2="33" stroke={skin.tasselColor} strokeWidth="3.5" strokeLinecap="round" />
                <line x1="154" y1="4" x2="151" y2="27" stroke={skin.tasselColor} strokeWidth="2.2" strokeLinecap="round" opacity="0.88" />
                <line x1="157" y1="6" x2="152" y2="27" stroke={skin.tasselColor} strokeWidth="2" strokeLinecap="round" opacity="0.75" />
                <circle cx="150" cy="30" r="3.6" fill={skin.dividerColor} />
                <ellipse
                  cx="150"
                  cy="42"
                  rx="8.5"
                  ry="11.5"
                  fill={`url(#${imamGradId})`}
                  stroke={skin.dividerColor}
                  strokeWidth="1.8"
                  filter={`url(#${beadShadowId})`}
                />
                <circle cx="147" cy="37" r="2.2" fill="#FFFFFF" fillOpacity="0.72" />
              </g>

              {/* 33 3D Gemstone Beads */}
              {beads.map((b) => {
                const baseR = b.isDivider ? 9.6 : 7.9;
                const r = b.isLatest ? baseR + 1.8 : b.isActive ? baseR + 0.5 : baseR;
                return (
                  <g key={b.idx}>
                    {b.isLatest && (
                      <circle
                        cx={b.x}
                        cy={b.y}
                        r={r + 4.5}
                        fill={skin.beadActive}
                        fillOpacity="0.28"
                      />
                    )}
                    <circle
                      cx={b.x}
                      cy={b.y}
                      r={r}
                      fill={b.isActive ? `url(#${activeGradId})` : `url(#${beadGradId})`}
                      stroke={b.isDivider || b.isActive ? skin.dividerColor : 'rgba(0,0,0,0.22)'}
                      strokeWidth={b.isDivider ? 1.8 : 0.9}
                      filter={`url(#${beadShadowId})`}
                    />
                    <circle
                      cx={b.x - r * 0.32}
                      cy={b.y - r * 0.32}
                      r={r * 0.22}
                      fill="#FFFFFF"
                      fillOpacity="0.78"
                    />
                  </g>
                );
              })}

              {/* 12-Point Scalloped Medallion Bezel */}
              {bezelDots.map((d, i) => (
                <circle
                  key={i}
                  cx={d.x}
                  cy={d.y}
                  r="3.2"
                  fill={skin.dividerColor}
                  fillOpacity="0.75"
                />
              ))}

              {/* Center Interactive Medallion */}
              <circle
                cx="150"
                cy="160"
                r="65"
                fill={skin.medallionBg}
                stroke={skin.dividerColor}
                strokeWidth="2.8"
                filter={`url(#${beadShadowId})`}
              />
              <circle
                cx="150"
                cy="160"
                r="59"
                fill="none"
                stroke={skin.ringAccent}
                strokeOpacity="0.28"
                strokeWidth="1.2"
                strokeDasharray="3 3"
              />

              <text
                x="150"
                y="138"
                textAnchor="middle"
                fill={skin.medallionText}
                fontSize="12"
                fontWeight="700"
                opacity="0.75"
              >
                {tasbih.mode === 99 ? `الثلث ${phaseIndex} من 3` : 'سبحة 33 خرزة'}
              </text>
              <text
                x="150"
                y="175"
                textAnchor="middle"
                fill={skin.medallionText}
                fontSize="38"
                fontWeight="800"
                className="tabular-nums"
              >
                {tasbih.currentCount}
              </text>
              <text
                x="150"
                y="198"
                textAnchor="middle"
                fill={skin.medallionText}
                fontSize="13"
                fontWeight="700"
                opacity="0.8"
                className="tabular-nums"
              >
                من {target}
              </text>
            </svg>
          </button>
        </div>

        {/* Phrase, Counters & Controls */}
        <div className="space-y-4">
          <div className="rounded-2xl border border-[#E2DAC7] bg-[#FBF8F1] p-4 dark:border-[#234136] dark:bg-[#0D211A]">
            <p
              className="font-quran text-center font-bold leading-relaxed text-[#0B3D2E] dark:text-[#E2BE62]"
              style={{ fontSize: `${1.55 * settings.arabicFontScale}rem` }}
            >
              {activePhrase.textAr}
            </p>
            <p className="mt-1 text-center text-xs text-[#556960] dark:text-[#A9BEB4]">
              {activePhrase.virtueAr}
            </p>
          </div>

          <div className="grid grid-cols-3 gap-2.5 text-center">
            <div className="rounded-xl border border-[#C9A23F]/45 bg-[#FBF6E8] p-3 dark:border-[#3E300B] dark:bg-[#18261D]">
              <p className="text-[11px] font-semibold text-[#7D5E12] dark:text-[#E2BE62]">
                مرات إتمام 99
              </p>
              <p className="tabular-nums mt-1 text-2xl font-extrabold text-[#0B3D2E] dark:text-[#FBF8F1]">
                {tasbih.rounds99}
              </p>
            </div>
            <div className="rounded-xl border border-[#E2DAC7] bg-white p-3 dark:border-[#234136] dark:bg-[#10231C]">
              <p className="text-[11px] font-semibold text-[#556960] dark:text-[#A9BEB4]">
                مرات إتمام 33
              </p>
              <p className="tabular-nums mt-1 text-2xl font-extrabold text-[#0B3D2E] dark:text-[#34B288]">
                {tasbih.rounds33}
              </p>
            </div>
            <div className="rounded-xl border border-[#E2DAC7] bg-white p-3 dark:border-[#234136] dark:bg-[#10231C]">
              <p className="text-[11px] font-semibold text-[#556960] dark:text-[#A9BEB4]">
                إجمالي التسبيحات
              </p>
              <p className="tabular-nums mt-1 text-2xl font-extrabold">{tasbih.totalTaps}</p>
            </div>
          </div>

          <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
            عند الوصول إلى {target} يرجع العداد تلقائياً إلى 0 وتُحتسب دورة كاملة مكتملة (+1).
          </p>

          <div className="flex flex-wrap items-center gap-2.5">
            <button
              type="button"
              onClick={handleBeadTap}
              className="inline-flex min-h-[48px] flex-1 items-center justify-center gap-2 rounded-2xl bg-[#0B3D2E] px-5 py-3 text-base font-bold text-white shadow-sm transition-transform active:scale-[0.98] hover:bg-[#135E46] dark:bg-[#34B288] dark:text-[#06231A]"
            >
              <Sparkles className="h-5 w-5" />
              <span>سبّح الآن ({tasbih.currentCount}/{target})</span>
            </button>
            <button
              type="button"
              onClick={onResetCurrent}
              aria-label="تصفير عداد السبحة الحالي"
              className="inline-flex min-h-[48px] items-center gap-1.5 rounded-2xl border border-[#D8CEB8] px-4 text-xs font-semibold transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
            >
              <RotateCcw className="h-4 w-4" />
              <span>تصفير</span>
            </button>
          </div>

          {ownedSkins.length > 0 && (
            <div className="space-y-1.5 pt-1">
              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-[#556960] dark:text-[#A9BEB4]">
                  أسكنات السبحة المملوكة ({ownedSkins.length}/{TASBIH_SKINS.length})
                </span>
                <button
                  type="button"
                  onClick={onOpenSkinsStore}
                  className="font-bold text-[#135E46] hover:underline dark:text-[#34B288]"
                >
                  عرض كل الأسكنات في المتجر
                </button>
              </div>
              <div className="flex gap-2 overflow-x-auto pb-1">
                {ownedSkins.map((owned) => {
                  const isEquipped = owned.id === skin.id;
                  return (
                    <button
                      key={owned.id}
                      type="button"
                      onClick={() => onEquipSkin(owned.id)}
                      className={`inline-flex min-h-[38px] shrink-0 items-center gap-2 rounded-xl border px-3 text-xs font-semibold transition-colors ${
                        isEquipped
                          ? 'border-[#C9A23F] bg-[#0B3D2E] text-white dark:bg-[#34B288] dark:text-[#06231A]'
                          : 'border-[#E2DAC7] bg-white hover:bg-[#F3EDE0] dark:border-[#234136] dark:bg-[#10231C]'
                      }`}
                    >
                      <span
                        className="h-3.5 w-3.5 rounded-full border border-white/60"
                        style={{
                          background: `radial-gradient(circle at 30% 30%, ${owned.beadLight}, ${owned.beadBase}, ${owned.beadDark})`,
                        }}
                      />
                      <span>{owned.nameAr}</span>
                    </button>
                  );
                })}
              </div>
            </div>
          )}
        </div>
      </div>
    </section>
  );
};
