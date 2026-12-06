package mchorse.bbs_mod.ui.forms.editors.panels;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.replays.overlays.UIKeyframeSheetFilterOverlayPanel;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UIKeybind;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.keys.KeyCombo;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIGeneralFormPanel extends UIFormPanel {
   public UIKeybind hotkey = new UIKeybind(combo -> this.form.hotkey.set(Integer.valueOf(combo.keys.isEmpty() ? 0 : combo.keys.get(0))));
   public UIToggle visible;
   public UIToggle pickable;
   public UIButton filterTracks;
   public UIToggle boneTracks;
   public UITextbox trackName;
   public UITrackpad uiScale;
   public UITextbox name;
   public UIPropTransform transform;
   public UIToggle hitbox;
   public UITrackpad hitboxWidth;
   public UITrackpad hitboxHeight;
   public UISliderTrackpad hitboxSneakMultiplier;
   public UISliderTrackpad hitboxEyeHeight;
   public UITrackpad hp;
   public UITrackpad speed;
   public UITrackpad stepHeight;

   public UIGeneralFormPanel(UIForm editor) {
      super(editor);
      this.hotkey.single().tooltip(UIKeys.FORMS_EDITORS_GENERAL_HOTKEY);
      this.visible = UIValues.toggle(UIKeys.FORMS_EDITORS_GENERAL_VISIBLE, () -> this.form.visible);
      this.pickable = UIValues.toggle(UIKeys.FORMS_EDITORS_GENERAL_PICKABLE, () -> this.form.pickable);
      this.pickable.tooltip(UIKeys.FORMS_EDITORS_GENERAL_PICKABLE_TOOLTIP);
      this.filterTracks = new UIButton(UIKeys.FORMS_EDITORS_GENERAL_FILTER_TRACKS, b -> this.openTrackFilter());
      this.filterTracks.tooltip(UIKeys.FORMS_EDITORS_GENERAL_FILTER_TRACKS_TOOLTIP);
      this.boneTracks = new UIToggle(UIKeys.FORMS_EDITORS_GENERAL_BONE_TRACKS, b -> {
         if (this.form instanceof ModelForm m) {
            m.boneTracks.set(Boolean.valueOf(b.getValue()));
         }
      });
      this.boneTracks.tooltip(UIKeys.FORMS_EDITORS_GENERAL_BONE_TRACKS_TOOLTIP);
      UIValues.resettable(this.boneTracks, () -> this.form instanceof ModelForm m ? m.boneTracks : null, () -> {
         if (this.form instanceof ModelForm m) {
            this.boneTracks.setValue(m.boneTracks.get());
         }
      });
      this.trackName = UIValues.textbox(120, () -> this.form.trackName);
      this.trackName.tooltip(UIKeys.FORMS_EDITORS_GENERAL_TRACK_NAME_TOOLTIP);
      this.uiScale = UIValues.trackpad(() -> this.form.uiScale);
      this.uiScale.limit(0.01, 100.0);
      this.name = UIValues.textbox(120, () -> this.form.name);
      this.transform = new UIPropTransform().callbacks(() -> this.form.transform).barBackground();
      this.transform.enableHotkeys();
      this.transform.valueBinding(() -> this.transform.setTransform(this.form == null ? null : this.form.transform.get()));
      this.hitbox = UIValues.toggle(UIKeys.CAMERA_PANELS_ENABLED, () -> this.form.hitbox);
      this.hitboxWidth = UIValues.trackpad(() -> this.form.hitboxWidth);
      this.hitboxWidth.limit(0.0).tooltip(UIKeys.FORMS_EDITORS_GENERAL_HITBOX_WIDTH);
      this.hitboxHeight = UIValues.trackpad(() -> this.form.hitboxHeight);
      this.hitboxHeight.limit(0.0).tooltip(UIKeys.FORMS_EDITORS_GENERAL_HITBOX_HEIGHT);
      this.hitboxSneakMultiplier = new UISliderTrackpad(v -> this.form.hitboxSneakMultiplier.set(Float.valueOf(v.floatValue())));
      this.hitboxSneakMultiplier.limit(0.0, 1.0);
      this.hitboxEyeHeight = new UISliderTrackpad(v -> this.form.hitboxEyeHeight.set(Float.valueOf(v.floatValue())));
      this.hitboxEyeHeight.limit(0.0, 1.0);
      this.hp = UIValues.trackpad(() -> this.form.hp);
      this.hp.limit(1.0);
      this.speed = UIValues.trackpad(() -> this.form.speed);
      this.speed.limit(0.0);
      this.stepHeight = UIValues.trackpad(() -> this.form.stepHeight);
      this.stepHeight.limit(0.0);
      UISection display = new UISection(UIKeys.FORMS_EDITORS_GENERAL_SECTION_DISPLAY);
      display.fields
         .add(
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_DISPLAY, this.name),
            this.hotkey,
            this.visible,
            this.pickable,
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_UI_SCALE, this.uiScale)
         );
      UISection tracks = new UISection(UIKeys.FORMS_EDITORS_GENERAL_SECTION_TRACKS);
      tracks.fields.add(this.filterTracks, this.boneTracks, this.trackName);
      UISection transform = new UISection(UIKeys.FORMS_EDITORS_GENERAL_SECTION_TRANSFORM);
      transform.fields.add(this.transform);
      UISection hitbox = new UISection(UIKeys.FORMS_EDITORS_GENERAL_HITBOX);
      hitbox.fields
         .add(
            this.hitbox,
            UI.row(this.hitboxWidth, this.hitboxHeight),
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_HITBOX_SNEAK_MULTIPLIER, this.hitboxSneakMultiplier),
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_HITBOX_EYE_HEIGHT, this.hitboxEyeHeight)
         );
      UISection movement = new UISection(UIKeys.FORMS_EDITORS_GENERAL_SECTION_MOVEMENT);
      movement.fields
         .add(
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_HP, this.hp),
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_MOVEMENT_SPEED, this.speed.tooltip(UIKeys.FORMS_EDITORS_GENERAL_MOVEMENT_SPEED_TOOLTIP)),
            UI.labelRow(UIKeys.FORMS_EDITORS_GENERAL_STEP_HEIGHT, this.stepHeight)
         );
      this.options.add(new IUIElement[]{display, tracks, transform, hitbox, movement});
   }

   @Override
   public void startEdit(Form form) {
      super.startEdit(form);
      this.hotkey.setKeyCombo(new KeyCombo(IKey.EMPTY, form.hotkey.get()));
      if (form instanceof ModelForm m) {
         this.boneTracks.setValue(m.boneTracks.get());
         this.boneTracks.setVisible(true);
      } else {
         this.boneTracks.setVisible(false);
      }

      this.hitboxSneakMultiplier.setValue((double)form.hitboxSneakMultiplier.get().floatValue());
      this.hitboxEyeHeight.setValue((double)form.hitboxEyeHeight.get().floatValue());
      this.options.resize();
   }

   private void openTrackFilter() {
      if (this.form != null) {
         Set<String> disabled = this.form.disabledTracks.get();
         Set<String> keys = new LinkedHashSet<>();
         Map<String, Integer> keyToColor = new HashMap<>();

         for (TrackDescriptor track : TrackCatalog.of(this.form)) {
            keys.add(track.filterKey());
            keyToColor.put(track.filterKey(), track.color());
         }

         UIKeyframeSheetFilterOverlayPanel panel = new UIKeyframeSheetFilterOverlayPanel(disabled, keys, keyToColor);
         UIOverlay.addOverlay(this.getContext(), panel, 240, 0.9F);
         panel.onClose(e -> this.form.disabledTracks.set(disabled));
      }
   }
}
