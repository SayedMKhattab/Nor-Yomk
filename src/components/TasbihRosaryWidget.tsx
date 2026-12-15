import React, { useMemo, useState } from 'react';
import { Palette, RotateCcw, Sparkles } from 'lucide-react';
import { TASBIH_PHRASES, TASBIH_SKINS, getTasbihSkin } from '../data/skinsCatalog';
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
}

function triggerBeadHaptic() {
  if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
    navigator.vibrate(14);
  }
}

export const TasbihSkinPreview: React.FC<{ skin: TasbihSkinDefinition; size?: number }> = ({
  skin,
  size = 86,
}) => {
  const gradId = `preview_${skin.id}`;
  const activeGradId = `preview_act_${skin.id}`;
  const beads = Array.from({ length: 11 }, (_, idx) => {
    const angle = ((idx - 5) / 10) * Math.PI * 1.15 - Math.PI / 2;
    const cx = 50 + 34 * Math.cos(angle);
    const cy = 54 + 34 * Math.sin(angle);
    return { cx, cy, active: idx < 5 };
  });

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 100 100"
      className="shrink-0"
      aria-hidden="true"
    >
      <defs>
        <radialGradient id={gradId} cx="35%" cy="30%" r="70%">
          <stop offset="0%" stopColor={skin.beadLight} />
          <stop offset="55%" stopColor={skin.beadBase} />
          <stop offset="100%" stopColor={skin.beadDark} />
        </radialGradient>
        <radialGradient id={activeGradId} cx="35%" cy="30%" r="70%">
          <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.85" />
          <stop offset="40%" stopColor={skin.beadActive} />
          <stop offset="100%" stopColor={skin.beadDark} />
        </radialGradient>
      </defs>

      <circle
        cx="50"
        cy="54"
        r="34"
        fill="none"
        stroke={skin.cordColor}
        strokeWidth="2"
        strokeOpacity="0.55"
      />

      {/* Tassel */}
      <line x1="50" y1="6" x2="50" y2="17" stroke={skin.tasselColor} strokeWidth="2.5" strokeLinecap="round" />
      <path d="M44 10 L50 18 L56 10 Z" fill={skin.tasselColor} opacity="0.85" />
      <circle cx="50" cy="20" r="5.5" fill={skin.imamColor} stroke={skin.dividerColor} strokeWidth="1.2" />

      {beads.map((b, idx) => (
        <circle
          key={idx}
          cx={b.cx}
          cy={b.cy}
          r={b.active ? 5.6 : 4.8}
          fill={b.active ? `url(#${activeGradId})` : `url(#${gradId})`}
          stroke={b.active ? skin.dividerColor : 'rgba(0,0,0,0.18)'}
          strokeWidth="0.7"
        />
      ))}
    </svg>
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
}) => {
  const [pulseBead, setPulseBead] = useState(false);
  const skin = useMemo(() => getTasbihSkin(equippedSkinId), [equippedSkinId]);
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

  const beads = useMemo(() => {
    const totalBeads = 33;
    const cxCenter = 150;
    const cyCenter = 160;
    const radius = 112;
    return Array.from({ length: totalBeads }, (_, i) => {
      // Leave slight gap at very top (-90 deg) for the Imam bead & tassel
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
          {/* 33 / 99 Mode Switcher */}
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
        {/* Interactive Bead Rosary Canvas */}
        <div className="flex flex-col items-center">
          <button
            type="button"
            onClick={handleBeadTap}
            aria-label="اضغط للتسبيح"
            className={`group relative flex items-center justify-center rounded-full p-1 transition-transform duration-150 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#C9A23F] ${
              pulseBead ? 'scale-[0.985]' : 'active:scale-[0.97]'
            }`}
          >
            <svg width="290" height="300" viewBox="0 0 300 300" className="max-w-full">
              <defs>
                <radialGradient id={beadGradId} cx="32%" cy="28%" r="72%">
                  <stop offset="0%" stopColor={skin.beadLight} />
                  <stop offset="55%" stopColor={skin.beadBase} />
                  <stop offset="100%" stopColor={skin.beadDark} />
                </radialGradient>
                <radialGradient id={activeGradId} cx="32%" cy="28%" r="72%">
                  <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.9" />
                  <stop offset="42%" stopColor={skin.beadActive} />
                  <stop offset="100%" stopColor={skin.beadDark} />
                </radialGradient>
                <radialGradient id={imamGradId} cx="35%" cy="25%" r="75%">
                  <stop offset="0%" stopColor="#FFF4CC" stopOpacity="0.85" />
                  <stop offset="45%" stopColor={skin.imamColor} />
                  <stop offset="100%" stopColor={skin.beadDark} />
                </radialGradient>
              </defs>

              {/* Outer 99/33 Progress Arc */}
              <circle
                cx="150"
                cy="160"
                r={outerRadius}
                fill="none"
                stroke={skin.cordColor}
                strokeOpacity="0.18"
                strokeWidth="4"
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
                strokeWidth="2.5"
                strokeOpacity="0.7"
              />

              {/* Braided Tassel & Imam Bead at Top */}
              <g>
                <path
                  d="M142 6 L150 26 L158 6 Z"
                  fill={skin.tasselColor}
                  opacity="0.9"
                />
                <line
                  x1="150"
                  y1="4"
                  x2="150"
                  y2="34"
                  stroke={skin.tasselColor}
                  strokeWidth="3.5"
                  strokeLinecap="round"
                />
                <ellipse
                  cx="150"
                  cy="43"
                  rx="8"
                  ry="11"
                  fill={`url(#${imamGradId})`}
                  stroke={skin.dividerColor}
                  strokeWidth="1.5"
                />
                <circle cx="150" cy="32" r="3" fill={skin.dividerColor} />
              </g>

              {/* 33 Sculpted Beads */}
              {beads.map((b) => {
                const baseR = b.isDivider ? 9.5 : 7.8;
                const r = b.isLatest ? baseR + 1.8 : b.isActive ? baseR + 0.5 : baseR;
                return (
                  <g key={b.idx}>
                    {b.isLatest && (
                      <circle
                        cx={b.x}
                        cy={b.y}
                        r={r + 4}
                        fill={skin.beadActive}
                        fillOpacity="0.25"
                      />
                    )}
                    <circle
                      cx={b.x}
                      cy={b.y}
                      r={r}
                      fill={b.isActive ? `url(#${activeGradId})` : `url(#${beadGradId})`}
                      stroke={b.isDivider || b.isActive ? skin.dividerColor : 'rgba(0,0,0,0.22)'}
                      strokeWidth={b.isDivider ? 1.5 : 0.9}
                    />
                  </g>
                );
              })}

              {/* Center Interactive Medallion */}
              <circle
                cx="150"
                cy="160"
                r="66"
                fill={skin.medallionBg}
                stroke={skin.dividerColor}
                strokeWidth="2.5"
              />
              <circle
                cx="150"
                cy="160"
                r="60"
                fill="none"
                stroke={skin.ringAccent}
                strokeOpacity="0.25"
                strokeWidth="1"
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

          {/* Completed Rounds Counters (Clear 99 & 33 completion counts) */}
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

          {/* Quick Owned Skins Bar */}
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
                  عرض كل الأسكنات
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
