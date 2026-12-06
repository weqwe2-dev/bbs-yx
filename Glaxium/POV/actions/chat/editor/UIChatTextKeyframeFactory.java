package Glaxium.POV.actions.chat.editor;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIChatTextKeyframeFactory extends UIKeyframeFactory<String> {
   public UIFormattedTextarea textarea;
   private String lastValue;

   public UIChatTextKeyframeFactory(Keyframe<String> var1, UIKeyframes var2) {
      super(var1, var2);
      this.lastValue = (String)var1.getValue();
      this.textarea = new UIFormattedTextarea(var1x -> {
         this.setValue(var1x);
         this.lastValue = var1x;
      });
      this.textarea.h(80);
      this.textarea.setFormattedText(this.lastValue != null ? this.lastValue : "");
      this.scroll.add(new IUIElement[]{UI.label(IKey.constant("Chat Text:")), this.textarea});
   }

   @Override
   public void update() {
      super.update();
      String var1 = this.keyframe.getValue();
      if (var1 == null ? this.lastValue != null : !var1.equals(this.lastValue)) {
         this.lastValue = var1;
         this.textarea.setFormattedText(var1 != null ? var1 : "");
      }
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      super.render(var1);
   }
}
