package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.config.PovSettings;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Batcher2D.class},
   remap = false
)
public abstract class Batcher2DPovMixin {
   @Inject(
      method = {"icon(Lmchorse/bbs_mod/ui/utils/icons/Icon;IFFFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$onIcon(Icon var1, int var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 == Icons.CURSOR && PovSettings.cursorTexture != null && PovSettings.cursorTexture.get() != null) {
         Batcher2D var8 = (Batcher2D)this;
         var8.getContext().method_51448().method_22903();
         float var10;
         float var11;
         var8.getContext().method_51448().method_46416(var10 = var3 - (float)var1.w * var5, var11 = var4 - (float)var1.h * var6, 0.0F);
         float var9 = PovSettings.getCursorDefaultScale();
         var8.getContext().method_51448().method_22905(var9, var9, 1.0F);
         PovSettings.renderCursor(var8);
         var8.flush();
         var8.getContext().method_51448().method_22909();
         var7.cancel();
      }
   }
}
