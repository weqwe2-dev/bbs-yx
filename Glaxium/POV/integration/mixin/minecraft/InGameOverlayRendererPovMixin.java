package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.utils.PovEffectSuppression;
import net.minecraft.class_1058;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_4587;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_4603.class})
public abstract class InGameOverlayRendererPovMixin {
   @Inject(
      method = {"method_23069"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$hideUnderwaterOverlay(class_310 var0, class_4587 var1, CallbackInfo var2) {
      if (PovEffectSuppression.isBbsActive()) {
         var2.cancel();
      }
   }

   @Inject(
      method = {"method_23070"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$hideFireOverlay(class_310 var0, class_4587 var1, CallbackInfo var2) {
      if (PovEffectSuppression.isBbsActive()) {
         if (var0.field_1724 != null && (var0.field_1724.method_5777(class_3486.field_15518) || var0.field_1724.method_5771())) {
            return;
         }

         var2.cancel();
      }
   }

   @Inject(
      method = {"method_23068"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$hideInWallOverlay(class_1058 var0, class_4587 var1, CallbackInfo var2) {
      if (PovEffectSuppression.isBbsActive()) {
         var2.cancel();
      }
   }
}
