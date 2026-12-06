package Glaxium.POV.hud.editor;

import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.utils.UIBezierHandles;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIHotbarIntegerKeyframeFactory extends UIKeyframeFactory<Integer> {
   private UITrackpad value = new UITrackpad(this::setValue);
   private UIBezierHandles handles;

   public UIHotbarIntegerKeyframeFactory(Keyframe<Integer> var1, UIKeyframes var2) {
      super(var1, var2);
      this.value.integer();
      this.value.setValue((double)((Integer)var1.getValue()).intValue());
      this.handles = new UIBezierHandles(var1);
      this.scroll.add(new IUIElement[]{this.value, this.handles.createColumn()});
   }

   @Override
   public void update() {
      super.update();
      this.value.setValue((double)this.keyframe.getValue().intValue());
      this.handles.update();
   }
}
