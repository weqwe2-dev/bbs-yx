package Glaxium.POV.integration.mixin.compat.iris;

import Glaxium.POV.actions.screeneffect.render.PovDarknessHelper;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"net/irisshaders/iris/uniforms/CapturedRenderingState"},
   remap = false
)
public class IrisCapturedRenderingStatePovMixin {
   @Inject(
      method = {"getDarknessLightFactor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getDarknessLightFactor(CallbackInfoReturnable<Float> var1) {
      class_310 var2 = class_310.method_1551();
      float var3 = var2.method_60646() != null ? var2.method_60646().method_60637(false) : 0.0F;
      float var4 = PovDarknessHelper.resolveDarknessLightFactor(var3);
      if (var4 >= 0.0F) {
         var1.setReturnValue(var4);
      }
   }
}
