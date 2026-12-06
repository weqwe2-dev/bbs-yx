package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.bbs.UiScrollSupport;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.layout.UIDockLayout;
import mchorse.bbs_mod.ui.framework.elements.utils.UIDraggable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {UIElement.class},
   remap = false
)
public class UIElementScrollPovMixin {
   @Redirect(
      method = {"childrenMouseClicked"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/framework/elements/IUIElement;mouseClicked(Lmchorse/bbs_mod/ui/framework/UIContext;)Lmchorse/bbs_mod/ui/framework/elements/IUIElement;"
      )}
   )
   private IUIElement bbsPov$yieldDockSplitterToScrollbar(IUIElement var1, UIContext var2) {
      if (this instanceof UIDockLayout var3 && var1 instanceof UIDraggable && UiScrollSupport.hasActiveScrollbarAt(var3, var2.mouseX, var2.mouseY)) {
         return null;
      }

      return var1.mouseClicked(var2);
   }
}
