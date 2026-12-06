package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.bbs.UiScrollSupport;
import mchorse.bbs_mod.ui.film.UIClips;
import mchorse.bbs_mod.ui.framework.UIContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIClips.class},
   remap = false
)
public class UIClipsScrollPovMixin {
   @Inject(
      method = {"subMouseScrolled"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$scrollOverScrollbar(UIContext var1, CallbackInfoReturnable<Boolean> var2) {
      if (UiScrollSupport.handleClipsWheel((UIClips)this, var1)) {
         var2.setReturnValue(true);
      }
   }
}
