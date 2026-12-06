package mchorse.bbs_mod.ui.film;

import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIMessageBarOverlayPanel;
import mchorse.bbs_mod.ui.utils.UI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class UIFilmPlayerSettingsOverlayPanel extends UIMessageBarOverlayPanel {
   private final Film film;
   private final int tick;
   public final UISliderTrackpad hp;
   public final UISliderTrackpad hunger;
   public final UITrackpad xpLevel;
   public final UISliderTrackpad xpProgress;
   public final UITrackpad mobRecordingRadius;
   public final UIButton recordHotbar;
   public final UIButton applyToPlayer;
   public final UIScrollView editor;

   public UIFilmPlayerSettingsOverlayPanel(Film film, int tick) {
      super(UIKeys.FILM_PLAYER_SETTINGS_TITLE, UIKeys.FILM_PLAYER_SETTINGS_DESCRIPTION);
      this.film = film;
      this.tick = tick;
      this.message.removeFromParent();
      this.hp = new UISliderTrackpad(v -> BaseValue.edit(this.film.hp, value -> value.set(Float.valueOf(v.floatValue()))));
      this.hp.limit(1.0, 20.0, true);
      this.hp.valueBinding(() -> this.hp.setValue((double)this.film.hp.get().floatValue()));
      this.hunger = new UISliderTrackpad(v -> BaseValue.edit(this.film.hunger, value -> value.set(Float.valueOf(v.floatValue()))));
      this.hunger.limit(1.0, 20.0, true);
      this.hunger.valueBinding(() -> this.hunger.setValue((double)this.film.hunger.get().floatValue()));
      this.xpLevel = new UITrackpad(v -> BaseValue.edit(this.film.xpLevel, value -> value.set(Integer.valueOf(v.intValue()))));
      this.xpLevel.limit(0.0).integer();
      this.xpLevel.valueBinding(() -> this.xpLevel.setValue((double)this.film.xpLevel.get().intValue()));
      this.xpProgress = new UISliderTrackpad(v -> BaseValue.edit(this.film.xpProgress, value -> value.set(Float.valueOf(v.floatValue()))));
      this.xpProgress.limit(0.0, 1.0).increment(0.01);
      this.xpProgress.valueBinding(() -> this.xpProgress.setValue((double)this.film.xpProgress.get().floatValue()));
      this.mobRecordingRadius = new UITrackpad(v -> BaseValue.edit(this.film.mobRecordingRadius, value -> value.set(Float.valueOf(v.floatValue()))));
      this.mobRecordingRadius.limit(0.0).integer();
      this.mobRecordingRadius.valueBinding(() -> this.mobRecordingRadius.setValue((double)this.film.mobRecordingRadius.get().floatValue()));
      this.mobRecordingRadius.tooltip(UIKeys.FILM_PLAYER_SETTINGS_MOB_RECORDING_RADIUS_TOOLTIP);
      this.recordHotbar = new UIButton(UIKeys.FILM_RECORD_HOTBAR, b -> this.recordHotbar());
      this.recordHotbar.tooltip(UIKeys.FILM_RECORD_HOTBAR_TOOLTIP);
      this.recordHotbar.setEnabled(class_310.method_1551().field_1724 != null && film.getFirstPersonReplay() != null);
      this.applyToPlayer = new UIButton(
         UIKeys.FILM_APPLY_PLAYER_SETTINGS_TO_PLAYER, b -> ClientNetwork.sendApplyFilmPlayerSettingsToPlayer(this.film, this.tick)
      );
      this.applyToPlayer.setEnabled(class_310.method_1551().field_1724 != null);
      this.editor = UI.scrollView(
         3,
         6,
         UI.labelRow(UIKeys.FILM_PLAYER_SETTINGS_HP, this.hp),
         UI.labelRow(UIKeys.FILM_PLAYER_SETTINGS_HUNGER, this.hunger),
         UI.labelRow(UIKeys.FILM_PLAYER_SETTINGS_XP_LEVEL, this.xpLevel),
         UI.labelRow(UIKeys.FILM_PLAYER_SETTINGS_XP_PROGRESS, this.xpProgress),
         UI.labelRow(UIKeys.FILM_PLAYER_SETTINGS_MOB_RECORDING_RADIUS, this.mobRecordingRadius),
         UI.row(this.recordHotbar, this.applyToPlayer).marginTop(3)
      );
      this.editor.relative(this.content).x(6).w(1.0F, -12).y(6).hTo(this.bar.area, -6);
      this.content.add(this.editor);
   }

   private void recordHotbar() {
      Replay replay = this.film.getFirstPersonReplay();
      class_1657 player = class_310.method_1551().field_1724;
      if (replay != null && player != null) {
         BaseValue.edit(replay.keyframes, keyframes -> {
            for (int i = 0; i < 9; i++) {
               keyframes.hotbar.get(i).insert((float)this.tick, player.method_31548().method_5438(i).method_7972());
            }

            keyframes.selectedSlot.insert((float)this.tick, player.method_31548().field_7545);
         });
      }
   }
}
