package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import mchorse.bbs_mod.cubic.physics.PhysicsControl;
import mchorse.bbs_mod.cubic.physics.PhysicsControls;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIPhysicsKeyframeFactory extends UIChainKeyframeFactory<PhysicsControl, PhysicsControls> {
   public UISliderTrackpad weight = this.input(new UISliderTrackpad(v -> this.edit(control -> control.weight = v.floatValue())));
   public UITrackpad gravity;
   public UISliderTrackpad damping;
   public UISliderTrackpad stiffness;
   public UIToggle enabled;

   public UIPhysicsKeyframeFactory(Keyframe<PhysicsControls> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.weight.limit(0.0, 1.0).increment(0.1).values(0.1, 0.05, 0.2);
      this.gravity = this.input(new UITrackpad(v -> this.edit(control -> control.gravity = v.floatValue())));
      this.gravity.increment(0.1).values(0.1, 0.05, 0.2);
      this.damping = this.input(new UISliderTrackpad(v -> this.edit(control -> control.damping = v.floatValue())));
      this.damping.limit(0.0, 1.0).increment(0.05).values(0.05, 0.01, 0.1);
      this.stiffness = this.input(new UISliderTrackpad(v -> this.edit(control -> control.stiffness = v.floatValue())));
      this.stiffness.limit(0.0, 1.0).increment(0.05).values(0.05, 0.01, 0.1);
      this.enabled = this.input(new UIToggle(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_ENABLED, b -> this.edit(control -> control.enabled = b.getValue())));
      this.setup(
         new UIElement[]{
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_WEIGHT, this.weight).marginTop(3),
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_GRAVITY, this.gravity).marginTop(3),
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_DAMPING, this.damping).marginTop(3),
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_PHYSICS_STIFFNESS, this.stiffness).marginTop(3),
            this.enabled
         }
      );
   }

   @Override
   protected boolean hasChain(FormBone bone) {
      return bone.hasPhysicsChain();
   }

   protected void sync(PhysicsControl control) {
      this.weight.setValue((double)control.weight);
      this.gravity.setValue((double)control.gravity);
      this.damping.setValue((double)control.damping);
      this.stiffness.setValue((double)control.stiffness);
      this.enabled.setValue(control.enabled);
   }

   protected PhysicsControl configControl(String bone) {
      FormBone formBone = this.form == null ? null : this.form.bones.getBone(bone);
      return formBone == null ? new PhysicsControl() : formBone.physics.getOriginalValue().copy();
   }
}
