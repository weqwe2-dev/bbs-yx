package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import mchorse.bbs_mod.cubic.ik.IKControl;
import mchorse.bbs_mod.cubic.ik.IKControls;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIIKKeyframeFactory extends UIChainKeyframeFactory<IKControl, IKControls> {
   public UISliderTrackpad weight = this.input(new UISliderTrackpad(v -> this.edit(control -> control.weight = v.floatValue())));
   public UISliderTrackpad softness;
   public UISliderTrackpad poleAngle;
   public UIToggle enabled;
   public UIToggle pole;

   public UIIKKeyframeFactory(Keyframe<IKControls> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.weight.limit(0.0, 1.0).increment(0.1).values(0.1, 0.05, 0.2);
      this.softness = this.input(new UISliderTrackpad(v -> this.edit(control -> control.softness = v.floatValue())));
      this.softness.limit(0.0, 1.0).increment(0.05).values(0.05, 0.01, 0.1);
      this.poleAngle = this.input(new UISliderTrackpad(v -> this.edit(control -> control.poleAngle = v.floatValue())));
      this.poleAngle.limit(-180.0, 180.0).increment(5.0).values(1.0, 0.5, 5.0);
      this.enabled = this.input(new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_ENABLED, b -> this.edit(control -> control.enabled = b.getValue())));
      this.pole = this.input(new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_POLE, b -> this.edit(control -> control.pole = b.getValue())));
      this.setup(
         new UIElement[]{
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_WEIGHT, this.weight).marginTop(3),
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_SOFTNESS, this.softness).marginTop(3),
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_POLE_ANGLE, this.poleAngle).marginTop(3),
            this.enabled,
            this.pole
         }
      );
   }

   @Override
   protected boolean hasChain(FormBone bone) {
      return bone.hasChain() && bone.ik.getOriginalValue().enabled;
   }

   protected void sync(IKControl control) {
      this.weight.setValue((double)control.weight);
      this.softness.setValue((double)control.softness);
      this.poleAngle.setValue((double)control.poleAngle);
      this.enabled.setValue(control.enabled);
      this.pole.setValue(control.pole);
   }

   protected IKControl configControl(String bone) {
      FormBone formBone = this.form == null ? null : this.form.bones.getBone(bone);
      return formBone == null ? new IKControl() : formBone.ik.getOriginalValue().copy();
   }
}
