package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFloatKeyframeFactory extends UINumericKeyframeFactory<Float> {
   public UIFloatKeyframeFactory(Keyframe<Float> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
   }

   protected double getNumericValue(Float value) {
      return (double)value.floatValue();
   }

   @Override
   protected void setKeyframeValue(Keyframe<Float> keyframe, double value) {
      keyframe.setValue((float)value);
   }
}
