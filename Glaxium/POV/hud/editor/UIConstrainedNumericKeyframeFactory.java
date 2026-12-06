package Glaxium.POV.hud.editor;

import java.util.function.DoubleFunction;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIConstrainedNumericKeyframeFactory<T extends Number> extends UIKeyframeFactory<T> {
   private final UITrackpad value;
   private final double minimum;
   private final double maximum;
   private final DoubleFunction<T> converter;

   public UIConstrainedNumericKeyframeFactory(Keyframe<T> var1, UIKeyframes var2, double var3, double var5, boolean var7, DoubleFunction<T> var8) {
      super(var1, var2);
      this.minimum = var3;
      this.maximum = var5;
      this.converter = var8;
      this.value = new UITrackpad(this::setConstrainedValue);
      this.value.limit(var3, var5, var7);
      this.value.setValue(((Number)var1.getValue()).doubleValue());
      this.scroll.add(this.value);
   }

   private void setConstrainedValue(double var1) {
      this.setValue(this.converter.apply(Math.max(this.minimum, Math.min(this.maximum, var1))));
   }

   @Override
   public void update() {
      super.update();
      this.value.setValue(this.keyframe.getValue().doubleValue());
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      super.render(var1);
   }
}
