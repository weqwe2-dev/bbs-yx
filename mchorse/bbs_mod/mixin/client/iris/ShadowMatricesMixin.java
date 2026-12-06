package mchorse.bbs_mod.mixin.client.iris;

import mchorse.bbs_mod.client.BBSRendering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.irisshaders.iris.shadows.ShadowMatrices;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({ShadowMatrices.class})
public class ShadowMatricesMixin {
   @Inject(
      method = {"createBaselineModelViewMatrix"},
      at = {@At("RETURN")},
      remap = false
   )
   private static void rotateSunHorizontally(class_4587 matrices, float shadowAngle, float sunPathRotation, float nearPlane, float farPlane, CallbackInfo info) {
      float rotation = BBSRendering.getSunHorizontalRotation();
      if (rotation != 0.0F) {
         matrices.method_22907(class_7833.field_40716.rotationDegrees(-rotation));
      }
   }
}
