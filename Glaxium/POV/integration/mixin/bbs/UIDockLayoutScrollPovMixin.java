package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.bbs.UiScrollSupport;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.layout.UIDockLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {UIDockLayout.class},
   remap = false
)
public class UIDockLayoutScrollPovMixin {
   @Redirect(
      method = {"renderSplitter"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/framework/UIContext;requestCursor(I)V"
      )}
   )
   private void bbsPov$skipSplitterCursorOverScrollbar(UIContext var1, int var2) {
      UIDockLayout var3 = (UIDockLayout)this;
      if (var3.isAnySplitterDragging() || !UiScrollSupport.hasActiveScrollbarAt(var3, var1.mouseX, var1.mouseY)) {
         var1.requestCursor(var2);
      }
   }
}
