package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.screeneffect.render.PovDarknessHelper;
import Glaxium.POV.actions.screeneffect.render.PovNightVisionHelper;
import Glaxium.POV.utils.PovEffectSuppression;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import net.minecraft.class_757;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_765.class})
public abstract class LightmapTextureManagerPovMixin {
   @Inject(
      method = {"method_42597"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressDarkness(float var1, CallbackInfoReturnable<Float> var2) {
      float var3 = PovDarknessHelper.resolveDarknessLightFactor(var1);
      if (var3 >= 0.0F) {
         var2.setReturnValue(var3);
      } else {
         if (PovEffectSuppression.isBbsActive()) {
            var2.setReturnValue(0.0F);
         }
      }
   }

   @Redirect(
      method = {"method_3313"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_746;method_6059(Lnet/minecraft/class_6880;)Z"
      )}
   )
   private boolean bbsPov$hasStatusEffect(class_746 var1, class_6880<class_1291> var2) {
      float var3;
      return var2.method_55838(class_1294.field_5925) && (var3 = PovNightVisionHelper.resolveNightVisionStrength(0.0F)) >= 0.0F
         ? var3 > 0.001F
         : var1.method_6059(var2);
   }

   @Redirect(
      method = {"method_3313"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_757;method_3174(Lnet/minecraft/class_1309;F)F"
      )}
   )
   private float bbsPov$getNightVisionStrength(class_1309 var1, float var2) {
      float var3 = PovNightVisionHelper.resolveNightVisionStrength(var2);
      return var3 >= 0.0F ? var3 : class_757.method_3174(var1, var2);
   }
}
