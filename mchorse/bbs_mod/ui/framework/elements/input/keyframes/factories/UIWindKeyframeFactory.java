package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import java.util.function.Consumer;
import mchorse.bbs_mod.cubic.physics.WindControl;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIWindKeyframeFactory extends UIKeyframeFactory<WindControl> {
   public UISliderTrackpad strength = new UISliderTrackpad(v -> this.edit(control -> control.strength = v.floatValue()));
   public UITrackpad x;
   public UITrackpad y;
   public UITrackpad z;
   public UISliderTrackpad turbulence;
   public UISliderTrackpad turbulenceSpeed;
   public UISliderTrackpad turbulenceScale;
   public UIToggle local;
   private boolean syncing;

   public UIWindKeyframeFactory(Keyframe<WindControl> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.strength.limit(0.0, 10.0).increment(0.25).values(0.1, 0.01, 0.5);
      this.x = this.axis(v -> this.edit(control -> control.x = v.floatValue()), 16728153);
      this.y = this.axis(v -> this.edit(control -> control.y = v.floatValue()), 5888320);
      this.z = this.axis(v -> this.edit(control -> control.z = v.floatValue()), 4223999);
      this.turbulence = new UISliderTrackpad(v -> this.edit(control -> control.turbulence = v.floatValue()));
      this.turbulence.limit(0.0, 1.0).increment(0.05).values(0.05, 0.01, 0.2);
      this.turbulenceSpeed = new UISliderTrackpad(v -> this.edit(control -> control.turbulenceSpeed = v.floatValue()));
      this.turbulenceSpeed.limit(0.0, 10.0).increment(0.1).values(0.1, 0.05, 0.5);
      this.turbulenceScale = new UISliderTrackpad(v -> this.edit(control -> control.turbulenceScale = v.floatValue()));
      this.turbulenceScale.limit(0.0, 10.0).increment(0.1).values(0.1, 0.05, 0.5);
      this.local = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_LOCAL, b -> this.edit(control -> control.local = b.getValue()));
      this.local.tooltip(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_LOCAL_TOOLTIP);
      this.scroll
         .add(
            UI.column(
               UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_STRENGTH, this.strength).marginTop(3),
               UI.label(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_DIRECTION).marginTop(3),
               UI.row(this.x, this.y, this.z),
               this.local.marginTop(3),
               UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_TURBULENCE, this.turbulence).marginTop(3),
               UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_TURBULENCE_SPEED, this.turbulenceSpeed).marginTop(3),
               UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_WIND_TURBULENCE_SCALE, this.turbulenceScale).marginTop(3)
            )
         );
      this.display();
   }

   private void display() {
      WindControl control = this.keyframe.getValue();
      if (control == null) {
         control = WindControl.DEFAULT;
      }

      this.syncing = true;

      try {
         this.strength.setValue((double)control.strength);
         this.x.setValue((double)control.x);
         this.y.setValue((double)control.y);
         this.z.setValue((double)control.z);
         this.turbulence.setValue((double)control.turbulence);
         this.turbulenceSpeed.setValue((double)control.turbulenceSpeed);
         this.turbulenceScale.setValue((double)control.turbulenceScale);
         this.local.setValue(control.local);
      } finally {
         this.syncing = false;
      }
   }

   private void edit(Consumer<WindControl> consumer) {
      if (!this.syncing) {
         UIReplaysEditorUtils.forEachSelectedKeyframe(this.editor, this.keyframe, selected -> {
            WindControl control = (WindControl)selected.getValue();
            if (control != null) {
               selected.preNotify();
               consumer.accept(control);
               selected.postNotify();
            }
         });
      }
   }

   private UITrackpad axis(Consumer<Double> callback, int color) {
      UITrackpad trackpad = new UITrackpad(callback).increment(0.1).values(0.1, 0.05, 0.5);
      trackpad.textbox.setColor(color);
      return trackpad;
   }
}
