package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.bbs.UiScrollSupport;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIKeyframeDopeSheet.class},
   remap = false
)
public class UIKeyframeDopeSheetScrollPovMixin {
   @Shadow
   private UIKeyframes keyframes;

   @Inject(
      method = {"mouseScrolled"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$scrollOverLabelsOrScrollbar(UIContext var1, CallbackInfo var2) {
      if (UiScrollSupport.handleDopeSheetWheel((UIKeyframeDopeSheet)this, this.keyframes, var1)) {
         var2.cancel();
      }
   }
}
