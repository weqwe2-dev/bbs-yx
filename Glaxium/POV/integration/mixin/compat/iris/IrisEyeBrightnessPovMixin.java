package Glaxium.POV.integration.mixin.compat.iris;

import Glaxium.POV.actions.screeneffect.render.PovBlindnessHelper;
import Glaxium.POV.actions.screeneffect.render.PovDarknessHelper;
import Glaxium.POV.hand.playback.PovHandPlayback;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"net/irisshaders/iris/uniforms/CommonUniforms"},
   remap = false
)
public class IrisEyeBrightnessPovMixin {
   @Inject(
      method = {"getEyeBrightness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$cameraEyeBrightness(CallbackInfoReturnable<Vector2i> var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1687 != null && PovHandPlayback.isHandActive(var1.method_60646().method_60637(false))) {
         class_243 var2 = var1.field_1773.method_19418().method_19326();
         class_2338 var3 = class_2338.method_49638(var2);
         if (!var1.field_1687.method_22347(var3) && var1.field_1687.method_22347(var3.method_10084())) {
            var3 = var3.method_10084();
         }

         int var4 = var1.field_1687.method_8314(class_1944.field_9282, var3);
         int var5 = var1.field_1687.method_8314(class_1944.field_9284, var3);
         var0.setReturnValue(new Vector2i(var4 * 16, var5 * 16));
      }
   }

   @Inject(
      method = {"getDarknessFactor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$darknessFactor(CallbackInfoReturnable<Float> var0) {
      class_310 var1 = class_310.method_1551();
      float var2 = var1.method_60646() != null ? var1.method_60646().method_60637(false) : 0.0F;
      float var3 = PovDarknessHelper.resolveDarknessFactor(var2);
      if (var3 >= 0.0F) {
         var0.setReturnValue(var3);
      }
   }

   @Inject(
      method = {"getBlindness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$blindnessUniform(CallbackInfoReturnable<Float> var0) {
      class_310 var1 = class_310.method_1551();
      float var2 = var1.method_60646() != null ? var1.method_60646().method_60637(false) : 0.0F;
      float var3 = PovBlindnessHelper.resolveBlindnessFactor(var2);
      if (var3 >= 0.0F) {
         var0.setReturnValue(var3);
      }
   }
}
