package Glaxium.POV.hud.editor;

import java.util.List;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UITransformKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.pose.Transform;

public final class UIHotbarTransformKeyframeFactory extends UITransformKeyframeFactory {
   public UIHotbarTransformKeyframeFactory(Keyframe<Transform> var1, UIKeyframes var2) {
      super(var1, var2);
      List var5 = List.copyOf(this.transform.getChildren());
      this.transform.tz.removeFromParent();
      this.transform.sz.removeFromParent();
      this.transform.rx.removeFromParent();
      this.transform.ry.removeFromParent();
      UIElement var3;
      IUIElement var4;
      if (var5.size() > 3 && (var4 = (IUIElement)var5.get(3)) instanceof UIElement && !(var3 = (UIElement)var4).getChildren().isEmpty()) {
         ((UIElement)var3.getChildren().get(0)).setEnabled(false);
      }

      if (!var5.isEmpty()) {
         this.transform.remove((UIElement)var5.get(0));
      }

      for (int var6 = 4; var6 < var5.size(); var6++) {
         this.transform.remove((UIElement)var5.get(var6));
      }

      this.transform.h(48);
      if (this.transform instanceof IUIPropTransform2DLayout var8) {
         var8.bbsPov$set2DLayout(true);
      }
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      super.render(var1);
   }
}
