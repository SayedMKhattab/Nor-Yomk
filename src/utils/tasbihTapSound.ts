import { DEFAULT_TAP_SOUND_ID } from '../data/skinsCatalog';

let sharedCtx: AudioContext | null = null;

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  const Ctor =
    window.AudioContext ||
    (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
  if (!Ctor) return null;
  if (!sharedCtx) {
    sharedCtx = new Ctor();
  }
  if (sharedCtx.state === 'suspended') {
    sharedCtx.resume().catch(() => {});
  }
  return sharedCtx;
}

function scheduleTone(
  ctx: AudioContext,
  startAt: number,
  durationSec: number,
  startFreq: number,
  endFreq: number,
  peakGain: number,
  wave: OscillatorType = 'sine',
  lowpassHz: number = 1800
) {
  const osc = ctx.createOscillator();
  const filter = ctx.createBiquadFilter();
  const gain = ctx.createGain();

  osc.type = wave;
  osc.frequency.setValueAtTime(startFreq, startAt);
  if (endFreq !== startFreq) {
    osc.frequency.exponentialRampToValueAtTime(Math.max(40, endFreq), startAt + durationSec);
  }

  filter.type = 'lowpass';
  filter.frequency.setValueAtTime(lowpassHz, startAt);

  // Soft 3ms attack -> gentle exponential release (never clicking harshly or startling)
  gain.gain.setValueAtTime(0.0001, startAt);
  gain.gain.linearRampToValueAtTime(peakGain, startAt + 0.003);
  gain.gain.exponentialRampToValueAtTime(0.0001, startAt + durationSec);

  osc.connect(filter);
  filter.connect(gain);
  gain.connect(ctx.destination);

  osc.start(startAt);
  osc.stop(startAt + durationSec + 0.015);
}

/**
 * Plays a very gentle, calm acoustic tap sound for Tasbih, Istighfar, and Dhikr taps.
 * Carefully low-volume and short so repeated tapping stays soothing and pleasant.
 */
export function playTasbihTapSound(
  soundId?: string | null,
  isCycleComplete: boolean = false
): void {
  const resolved = soundId || DEFAULT_TAP_SOUND_ID;
  if (resolved === 'tap_silent') return;

  try {
    const ctx = getAudioContext();
    if (!ctx) return;
    const t = ctx.currentTime;

    switch (resolved) {
      case 'tap_sandalwood':
        scheduleTone(ctx, t, 0.042, 235, 118, 0.13, 'triangle', 1050);
        break;
      case 'tap_crystal_whisper':
        scheduleTone(ctx, t, 0.055, 860, 820, 0.065, 'sine', 2200);
        scheduleTone(ctx, t, 0.04, 1290, 1240, 0.025, 'sine', 2400);
        break;
      case 'tap_water_drop':
        scheduleTone(ctx, t, 0.048, 410, 720, 0.095, 'sine', 1600);
        break;
      case 'tap_silk_brush':
        scheduleTone(ctx, t, 0.028, 320, 190, 0.075, 'sine', 900);
        break;
      case 'tap_amber_clink':
        scheduleTone(ctx, t, 0.036, 520, 340, 0.095, 'triangle', 1500);
        scheduleTone(ctx, t, 0.022, 1040, 880, 0.03, 'sine', 1900);
        break;
      case 'tap_olive_stone':
        scheduleTone(ctx, t, 0.033, 355, 190, 0.12, 'triangle', 1250);
        break;
      case 'tap_wood_soft':
      default:
        scheduleTone(ctx, t, 0.032, 285, 145, 0.125, 'triangle', 1150);
        break;
    }

    if (isCycleComplete) {
      // Soft calm warm chime 65ms later upon completing 33 / 99 / target
      scheduleTone(ctx, t + 0.065, 0.11, 528, 528, 0.055, 'sine', 1600);
    }
  } catch {
    // Never interrupt Dhikr/Tasbih UI if browser blocks audio
  }
}
