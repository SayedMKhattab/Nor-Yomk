import React, { useEffect, useState } from 'react';
import {
  BookOpen,
  CheckCircle2,
  Coins,
  Headphones,
  Lock,
  Palette,
  ShoppingBag,
  Square,
  Volume2,
  VolumeX,
} from 'lucide-react';
import {
  DEFAULT_TAP_SOUND_ID,
  PAGE_COVER_SKINS,
  TAP_SOUND_PROFILES,
  TASBIH_SKINS,
} from '../data/skinsCatalog';
import { AUDIO_STORE_ITEMS } from '../utils/missions';
import { CategoryAudioState, isolatedAudioEngine } from '../utils/audioManager';
import { playTasbihTapSound } from '../utils/tasbihTapSound';
import {
  AudioCategory,
  AudioStoreItem,
  MissionsState,
  NoorAppSettings,
  PageCoverSkinDefinition,
  TasbihSkinDefinition,
  TasbihTapSoundDefinition,
} from '../types/noor';
import { PageSkinPreview } from './PageCoverFrame';
import { TasbihSkinPreview } from './TasbihRosaryWidget';

export type StoreSection = 'tasbih_skins' | 'page_skins' | 'tap_sounds' | 'audio_store';

interface StoreViewProps {
  missionsState: MissionsState;
  settings: NoorAppSettings;
  audioState: CategoryAudioState;
  requestedSection?: { section: StoreSection; key: number } | null;
  onUnlockStoreItem: (item: AudioStoreItem) => void;
  onUnlockTasbihSkin: (skin: TasbihSkinDefinition) => void;
  onEquipTasbihSkin: (skinId: string) => void;
  onUnlockPageSkin: (skin: PageCoverSkinDefinition) => void;
  onEquipPageSkin: (skinId: string) => void;
  onUnlockTapSound: (sound: TasbihTapSoundDefinition) => void;
  onEquipTapSound: (soundId: string) => void;
  onPlayAudio: (category: AudioCategory, fileName: string, title: string) => void;
  onStopAudio: () => void;
}

export const StoreView: React.FC<StoreViewProps> = ({
  missionsState,
  settings,
  audioState,
  requestedSection,
  onUnlockStoreItem,
  onUnlockTasbihSkin,
  onEquipTasbihSkin,
  onUnlockPageSkin,
  onEquipPageSkin,
  onUnlockTapSound,
  onEquipTapSound,
  onPlayAudio,
  onStopAudio,
}) => {
  const [section, setSection] = useState<StoreSection>('tasbih_skins');

  useEffect(() => {
    if (requestedSection?.section) {
      setSection(requestedSection.section);
    }
  }, [requestedSection]);

  const unlockedTapSounds = missionsState.unlockedTapSoundIds ?? [DEFAULT_TAP_SOUND_ID, 'tap_silent'];
  const ownedTapCount = TAP_SOUND_PROFILES.filter(
    (t) => t.costPoints === 0 || unlockedTapSounds.includes(t.id)
  ).length;
  const totalOwnedSkins =
    missionsState.unlockedTasbihSkinIds.length +
    missionsState.unlockedPageSkinIds.length +
    ownedTapCount;
  const totalAvailableSkins =
    TASBIH_SKINS.length + PAGE_COVER_SKINS.length + TAP_SOUND_PROFILES.length;

  return (
    <div className="space-y-6">
      {/* Standalone Store Header */}
      <section className="rounded-3xl border border-[#C9A23F]/40 bg-gradient-to-bl from-[#0B3D2E] via-[#12533F] to-[#082B20] p-6 text-[#FBF8F1] shadow-sm sm:p-7">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <div className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#E2BE62]">
              <ShoppingBag className="h-4 w-4" />
              <span>المتجر المستقل</span>
            </div>
            <h1 className="mt-1 text-2xl font-bold sm:text-3xl">متجر نور يومك</h1>
            <p className="mt-1 text-sm text-[#FBF8F1]/80">
              استبدل نقاطك بأسكنات السبحة الكريمة، وأغلفة المصحف المزخرفة، وأصوات التسبيح الهادئة.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="rounded-2xl border border-[#C9A23F]/40 bg-white/10 px-4 py-2.5 text-center backdrop-blur-sm">
              <div className="flex items-center justify-center gap-1.5 text-xs text-[#E2BE62]">
                <Coins className="h-4 w-4" />
                <span>رصيدك المتاح</span>
              </div>
              <p className="tabular-nums mt-0.5 text-2xl font-bold">
                {missionsState.pointsBalance.toLocaleString('en-US')}
              </p>
            </div>
            <div className="rounded-2xl border border-white/15 bg-white/8 px-4 py-2.5 text-center">
              <p className="text-xs text-[#FBF8F1]/75">المقتنيات</p>
              <p className="tabular-nums mt-0.5 text-2xl font-bold text-[#E2BE62]">
                {totalOwnedSkins} / {totalAvailableSkins}
              </p>
            </div>
          </div>
        </div>

        {/* Clean 4-Category Store Switcher */}
        <div className="mt-5 grid grid-cols-2 gap-2 rounded-2xl bg-black/20 p-1.5 sm:grid-cols-4">
          <button
            type="button"
            onClick={() => setSection('tasbih_skins')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'tasbih_skins'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <Palette className="h-4 w-4 shrink-0" />
            <span className="truncate">أسكنات السبحة ({TASBIH_SKINS.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setSection('page_skins')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'page_skins'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <BookOpen className="h-4 w-4 shrink-0" />
            <span className="truncate">أغلفة الصفحات ({PAGE_COVER_SKINS.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setSection('tap_sounds')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'tap_sounds'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <Volume2 className="h-4 w-4 shrink-0" />
            <span className="truncate">أصوات التسبيح ({TAP_SOUND_PROFILES.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setSection('audio_store')}
            className={`inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-bold transition-colors sm:text-sm ${
              section === 'audio_store'
                ? 'bg-[#FBF8F1] text-[#0B3D2E]'
                : 'text-[#FBF8F1]/85 hover:bg-white/10'
            }`}
          >
            <Headphones className="h-4 w-4 shrink-0" />
            <span className="truncate">التلاوات والأدعية</span>
          </button>
        </div>
      </section>

      {section === 'tasbih_skins' ? (
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <Palette className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">أسكنات السبحة التفاعلية</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  ١٢ تصميماً مصقولاً من الأحجار الكريمة والأخشاب الطبيعية بفواصل معدنية وشرّابة حريرية.
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              المملوكة: {missionsState.unlockedTasbihSkinIds.length} / {TASBIH_SKINS.length}
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {TASBIH_SKINS.map((skin) => {
              const isOwned = missionsState.unlockedTasbihSkinIds.includes(skin.id);
              const isEquipped = missionsState.equippedTasbihSkinId === skin.id;
              const canAfford = missionsState.pointsBalance >= skin.costPoints;

              return (
                <article
                  key={skin.id}
                  className={`noor-card flex flex-col justify-between p-5 ${
                    isEquipped ? 'border-[#C9A23F] ring-1 ring-[#C9A23F]/40' : ''
                  }`}
                >
                  <div className="flex items-start gap-3">
                    <TasbihSkinPreview skin={skin} size={88} />
                    <div className="min-w-0 flex-1">
                      <p className="text-[11px] font-semibold text-[#135E46] dark:text-[#34B288]">
                        {skin.materialAr}
                      </p>
                      <h3 className="mt-0.5 text-base font-bold">{skin.nameAr}</h3>
                      <p className="mt-1 text-xs leading-relaxed text-[#556960] dark:text-[#A9BEB4]">
                        {skin.descriptionAr}
                      </p>
                    </div>
                  </div>

                  <div className="mt-4 flex items-center justify-between gap-2 border-t border-[#EFE9DA] pt-3.5 dark:border-[#1D382E]">
                    <span className="tabular-nums text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                      {isEquipped
                        ? 'مُفعّل حالياً'
                        : isOwned
                        ? 'مملوك'
                        : `${skin.costPoints.toLocaleString('en-US')} نقطة`}
                    </span>

                    {isEquipped ? (
                      <span className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>قيد الاستخدام</span>
                      </span>
                    ) : isOwned ? (
                      <button
                        type="button"
                        onClick={() => onEquipTasbihSkin(skin.id)}
                        className="min-h-[40px] rounded-xl border border-[#0B3D2E] px-4 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#E6F1EC] dark:border-[#34B288] dark:text-[#34B288] dark:hover:bg-[#134836]"
                      >
                        تفعيل السبحة
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={!canAfford}
                        onClick={() => onUnlockTasbihSkin(skin)}
                        className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-4 text-xs font-bold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>شراء ({skin.costPoints.toLocaleString('en-US')})</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      ) : section === 'page_skins' ? (
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <BookOpen className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">أغلفة وزخارف الصفحات والمصحف</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  زيّن صفحات التطبيق والمصحف الشريف بـ ١٢ غلافاً زخرفياً أصيلاً متوافقاً مع الوضعين النهاري والليلي.
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              المملوكة: {missionsState.unlockedPageSkinIds.length} / {PAGE_COVER_SKINS.length}
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {PAGE_COVER_SKINS.map((skin) => {
              const isOwned = missionsState.unlockedPageSkinIds.includes(skin.id);
              const isEquipped = missionsState.equippedPageSkinId === skin.id;
              const canAfford = missionsState.pointsBalance >= skin.costPoints;

              return (
                <article
                  key={skin.id}
                  className={`noor-card flex flex-col justify-between p-5 ${
                    isEquipped ? 'border-[#C9A23F] ring-1 ring-[#C9A23F]/40' : ''
                  }`}
                >
                  <div className="space-y-3">
                    <PageSkinPreview skin={skin} isDarkTheme={settings.isDarkTheme} />
                    <div>
                      <p className="text-[11px] font-semibold text-[#135E46] dark:text-[#34B288]">
                        {skin.editionAr}
                      </p>
                      <h3 className="mt-0.5 text-base font-bold">{skin.nameAr}</h3>
                      <p className="mt-1 text-xs leading-relaxed text-[#556960] dark:text-[#A9BEB4]">
                        {skin.descriptionAr}
                      </p>
                    </div>
                  </div>

                  <div className="mt-4 flex items-center justify-between gap-2 border-t border-[#EFE9DA] pt-3.5 dark:border-[#1D382E]">
                    <span className="tabular-nums text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                      {isEquipped
                        ? 'مُفعّل حالياً'
                        : isOwned
                        ? 'مملوك'
                        : `${skin.costPoints.toLocaleString('en-US')} نقطة`}
                    </span>

                    {isEquipped ? (
                      <span className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>غلافك الحالي</span>
                      </span>
                    ) : isOwned ? (
                      <button
                        type="button"
                        onClick={() => onEquipPageSkin(skin.id)}
                        className="min-h-[40px] rounded-xl border border-[#0B3D2E] px-4 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#E6F1EC] dark:border-[#34B288] dark:text-[#34B288] dark:hover:bg-[#134836]"
                      >
                        تفعيل الغلاف
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={!canAfford}
                        onClick={() => onUnlockPageSkin(skin)}
                        className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#0B3D2E] px-4 text-xs font-bold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>شراء ({skin.costPoints.toLocaleString('en-US')})</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      ) : section === 'tap_sounds' ? (
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <Volume2 className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">أصوات نقرة التسبيح والاستغفار</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  أصوات خفيفة وهادئة غير مزعجة ترافق كل ضغطة تسبيح أو استغفار، مع خيار كتم الصوت تماماً.
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              المملوكة: {ownedTapCount} / {TAP_SOUND_PROFILES.length}
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            {TAP_SOUND_PROFILES.map((sound) => {
              const isOwned = sound.costPoints === 0 || unlockedTapSounds.includes(sound.id);
              const isEquipped =
                (missionsState.equippedTapSoundId ?? DEFAULT_TAP_SOUND_ID) === sound.id;
              const canAfford = missionsState.pointsBalance >= sound.costPoints;

              return (
                <article
                  key={sound.id}
                  className={`noor-card flex flex-col justify-between p-5 ${
                    isEquipped ? 'border-[#C9A23F] ring-1 ring-[#C9A23F]/40' : ''
                  }`}
                >
                  <div>
                    <div className="flex items-start justify-between gap-3">
                      <div className="flex items-center gap-2.5">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#F3EDE0] text-[#0B3D2E] dark:bg-[#19332A] dark:text-[#E2BE62]">
                          {sound.id === 'tap_silent' ? (
                            <VolumeX className="h-5 w-5" />
                          ) : (
                            <Volume2 className="h-5 w-5" />
                          )}
                        </div>
                        <div>
                          <p className="text-[11px] font-semibold text-[#135E46] dark:text-[#34B288]">
                            {sound.characterAr}
                          </p>
                          <h3 className="text-base font-bold">{sound.nameAr}</h3>
                        </div>
                      </div>
                      <span className="tabular-nums shrink-0 text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                        {isEquipped
                          ? 'مُفعّل ✓'
                          : sound.costPoints === 0
                          ? 'مجاني'
                          : isOwned
                          ? 'مملوك'
                          : `${sound.costPoints.toLocaleString('en-US')} نقطة`}
                      </span>
                    </div>

                    <p className="mt-2.5 text-xs leading-relaxed text-[#556960] dark:text-[#A9BEB4]">
                      {sound.descriptionAr}
                    </p>
                  </div>

                  <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-[#EFE9DA] pt-3.5 dark:border-[#1D382E]">
                    {sound.id !== 'tap_silent' && (
                      <button
                        type="button"
                        onClick={() => playTasbihTapSound(sound.id, false)}
                        className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-semibold transition-colors hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                      >
                        <Volume2 className="h-3.5 w-3.5" />
                        <span>معاينة الصوت</span>
                      </button>
                    )}

                    {isEquipped ? (
                      <span className="inline-flex min-h-[40px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>قيد الاستخدام</span>
                      </span>
                    ) : isOwned ? (
                      <button
                        type="button"
                        onClick={() => onEquipTapSound(sound.id)}
                        className="min-h-[40px] flex-1 rounded-xl border border-[#0B3D2E] px-4 text-xs font-bold text-[#0B3D2E] transition-colors hover:bg-[#E6F1EC] dark:border-[#34B288] dark:text-[#34B288] dark:hover:bg-[#134836]"
                      >
                        تفعيل الصوت
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={!canAfford}
                        onClick={() => onUnlockTapSound(sound)}
                        className="inline-flex min-h-[40px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#0B3D2E] px-4 text-xs font-bold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>شراء ({sound.costPoints.toLocaleString('en-US')})</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      ) : (
        <section className="space-y-4">
          <div className="noor-card flex flex-wrap items-center justify-between gap-3 p-5">
            <div className="flex items-center gap-3">
              <Headphones className="h-5 w-5 text-[#135E46] dark:text-[#34B288]" />
              <div>
                <h2 className="text-base font-bold">متجر الأصوات الإسلامية</h2>
                <p className="text-xs text-[#556960] dark:text-[#A9BEB4]">
                  استبدل نقاطك المكتسبة من المهام اليومية بفتح تسجيلات صوتية مختارة للاستماع المباشر.
                </p>
              </div>
            </div>
            <p className="tabular-nums text-sm font-bold text-[#0B3D2E] dark:text-[#E2BE62]">
              الرصيد المتاح: {missionsState.pointsBalance.toLocaleString('en-US')} نقطة
            </p>
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            {AUDIO_STORE_ITEMS.map((item) => {
              const isUnlocked = missionsState.unlockedAudioIds.includes(item.id);
              const fileAvailable =
                item.isBundled && isolatedAudioEngine.hasFile(item.audioCategory, item.audioFileName);
              const isPlayingThis =
                audioState.isPlaying &&
                audioState.category === item.audioCategory &&
                audioState.fileName === item.audioFileName;

              return (
                <article key={item.id} className="noor-card flex flex-col justify-between p-5">
                  <div>
                    <div className="flex items-start justify-between gap-3">
                      <div>
                        <p className="text-xs font-medium text-[#135E46] dark:text-[#34B288]">
                          {item.categoryLabelAr}
                        </p>
                        <h3 className="mt-1 text-base font-bold">{item.titleAr}</h3>
                      </div>
                      <span className="tabular-nums shrink-0 text-xs font-bold text-[#9E781C] dark:text-[#E2BE62]">
                        {isUnlocked
                          ? 'مفتوح'
                          : item.isBundled
                          ? `${item.costPoints} نقطة`
                          : 'قريباً'}
                      </span>
                    </div>
                    <p className="mt-2 text-sm text-[#556960] dark:text-[#A9BEB4]">
                      {item.descriptionAr}
                    </p>
                  </div>

                  <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-[#EFE9DA] pt-4 dark:border-[#1D382E]">
                    {fileAvailable &&
                      (isPlayingThis ? (
                        <button
                          type="button"
                          onClick={onStopAudio}
                          className="inline-flex min-h-[42px] items-center gap-2 rounded-xl bg-red-600 px-3.5 text-xs font-semibold text-white hover:bg-red-700"
                        >
                          <Square className="h-3.5 w-3.5" />
                          <span>إيقاف</span>
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() =>
                            onPlayAudio(item.audioCategory, item.audioFileName, item.titleAr)
                          }
                          className="inline-flex min-h-[42px] items-center gap-2 rounded-xl border border-[#D8CEB8] px-3.5 text-xs font-semibold hover:bg-[#F3EDE0] dark:border-[#234136] dark:hover:bg-[#19332A]"
                        >
                          <Volume2 className="h-3.5 w-3.5" />
                          <span>{isUnlocked ? 'تشغيل' : 'معاينة'}</span>
                        </button>
                      ))}

                    {!item.isBundled ? (
                      <span className="inline-flex min-h-[42px] flex-1 items-center justify-center gap-2 rounded-xl border border-[#E2DAC7] bg-[#FBF8F1] px-4 text-xs font-medium text-[#556960] dark:border-[#234136] dark:bg-[#0A1914] dark:text-[#A9BEB4]">
                        قريباً — غير متوفر حالياً
                      </span>
                    ) : isUnlocked ? (
                      <span className="inline-flex min-h-[42px] flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#E6F1EC] px-4 text-xs font-bold text-[#0B3D2E] dark:bg-[#134836] dark:text-[#D5F2E6]">
                        <CheckCircle2 className="h-4 w-4" />
                        <span>مضاف لمكتبتك</span>
                      </span>
                    ) : (
                      <button
                        type="button"
                        onClick={() => onUnlockStoreItem(item)}
                        disabled={missionsState.pointsBalance < item.costPoints}
                        className="inline-flex min-h-[42px] flex-1 items-center justify-center gap-2 rounded-xl bg-[#0B3D2E] px-4 text-xs font-semibold text-white transition-colors hover:bg-[#135E46] disabled:cursor-not-allowed disabled:opacity-45 dark:bg-[#34B288] dark:text-[#06231A]"
                      >
                        <Lock className="h-3.5 w-3.5" />
                        <span>فتح التسجيل ({item.costPoints} نقطة)</span>
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </section>
      )}
    </div>
  );
};
