package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.screeneffect.render.PovBlindnessHelper;
import Glaxium.POV.actions.screeneffect.render.PovDarknessHelper;
import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandDepthManager;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.utils.iris.IrisUtils;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_761.class})
public abstract class WorldRendererPovMixin {
   @Inject(
      method = {"method_3257"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressSkyAndStarsOnDarkness(Matrix4f var1, Matrix4f var2, float var3, class_4184 var4, boolean var5, Runnable var6, CallbackInfo var7) {
      float var8 = PovDarknessHelper.resolveDarknessFactor(var3);
      float var9 = PovBlindnessHelper.resolveBlindnessFactor(var3);
      if (var8 > 0.05F || var9 > 0.05F) {
         var7.cancel();
      }
   }

   @Inject(
      method = {"method_22710"},
      at = {@At("HEAD")}
   )
   private void bbsPov$onRenderWorldStart(
      class_9779 var1, boolean var2, class_4184 var3, class_757 var4, class_765 var5, Matrix4f var6, Matrix4f var7, CallbackInfo var8
   ) {
      if (!BBSRendering.isIrisShadersEnabled() || !IrisUtils.isShadowPass()) {
         float var9 = var1 != null ? var1.method_60637(false) : 0.0F;
         if (PovHandPlayback.isHandActive(var9)) {
            PovHandDepthManager.onRenderWorldStart();
         }
      }
   }

   @Inject(
      method = {"method_22710"},
      at = {@At("TAIL")}
   )
   private void bbsPov$onRenderWorldEnd(
      class_9779 var1, boolean var2, class_4184 var3, class_757 var4, class_765 var5, Matrix4f var6, Matrix4f var7, CallbackInfo var8
   ) {
      if (!BBSRendering.isIrisShadersEnabled() || !IrisUtils.isShadowPass()) {
         float var9 = var1 != null ? var1.method_60637(false) : 0.0F;
         if (PovHandPlayback.isHandActive(var9)) {
            PovHandDepthManager.onRenderWorldEnd();
         }
      }
   }
}
