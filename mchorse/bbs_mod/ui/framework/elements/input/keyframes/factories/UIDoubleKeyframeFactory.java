package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIDoubleKeyframeFactory extends UINumericKeyframeFactory<Double> {
   public UIDoubleKeyframeFactory(Keyframe<Double> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
   }

   protected double getNumericValue(Double value) {
      return value;
   }

   @Override
   protected void setKeyframeValue(Keyframe<Double> keyframe, double value) {
      keyframe.setValue(value);
   }
}
