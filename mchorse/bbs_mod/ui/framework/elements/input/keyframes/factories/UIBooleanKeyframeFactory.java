package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBooleanKeyframeFactory extends UIKeyframeFactory<Boolean> {
   private UIToggle toggle = new UIToggle(UIKeys.GENERIC_KEYFRAMES_BOOLEAN_TRUE, b -> this.setValue(Boolean.valueOf(b.getValue())));

   public UIBooleanKeyframeFactory(Keyframe<Boolean> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.toggle.setValue(keyframe.getValue());
      this.scroll.add(this.toggle);
   }
}
