package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.bbs.UiScrollSupport;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.layout.UIDockLayout;
import mchorse.bbs_mod.ui.framework.elements.utils.UIDraggable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {UIDraggable.class},
   remap = false
)
public class UIDraggablePovMixin {
   @Shadow
   private boolean dragging;

   @Redirect(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/framework/UIContext;requestCursor(I)V"
      )}
   )
   private void bbsPov$skipSplitterHoverCursorOnScrollbar(UIContext var1, int var2) {
      if (this.dragging
         || !(((UIDraggable)this).getParent() instanceof UIDockLayout var3)
         || !UiScrollSupport.hasActiveScrollbarAt(var3, var1.mouseX, var1.mouseY)) {
         var1.requestCursor(var2);
      }
   }
}
