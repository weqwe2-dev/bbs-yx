package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIItemStack;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1799;

@Environment(EnvType.CLIENT)
public class UIItemStackKeyframeFactory extends UIKeyframeFactory<class_1799> {
   private UIItemStack editor = new UIItemStack(this::setValue);

   public UIItemStackKeyframeFactory(Keyframe<class_1799> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.editor.setStack(keyframe.getValue());
      this.scroll.add(this.editor);
   }
}
