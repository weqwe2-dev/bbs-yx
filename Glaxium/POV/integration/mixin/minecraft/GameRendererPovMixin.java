package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.screeneffect.recording.ScreenEffectRecorder;
import Glaxium.POV.actions.screeneffect.render.PovNightVisionHelper;
import Glaxium.POV.actions.screeneffect.render.PovSpyglassZoomHelper;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.utils.PovEffectSuppression;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.controller.CameraController;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_746;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {class_757.class},
   priority = 1500
)
public abstract class GameRendererPovMixin {
   @Shadow
   private int field_47130;

   @Inject(
      method = {"method_3174"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$suppressNightVision(class_1309 var0, float var1, CallbackInfoReturnable<Float> var2) {
      float var3 = PovNightVisionHelper.resolveNightVisionStrength(var1);
      if (var3 >= 0.0F) {
         var2.setReturnValue(var3);
      } else {
         if (PovEffectSuppression.isBbsActive()) {
            var2.setReturnValue(0.0F);
         }
      }
   }

   @Inject(
      method = {"method_3189"},
      at = {@At("HEAD")}
   )
   private void bbsPov$onShowFloatingItem(class_1799 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      boolean var4 = false;
      if (var3.field_1724 != null && var1 != null) {
         boolean var5 = var3.field_1724.method_6079().method_31574(var1.method_7909());
         var4 = var3.field_1724.method_6068() == class_1306.field_6182 && !var5 || var3.field_1724.method_6068() == class_1306.field_6183 && var5;
      }

      ScreenEffectRecorder.onFloatingItem(var1, var4);
   }

   @Inject(
      method = {"method_3171"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressFloatingItem(class_332 var1, float var2, CallbackInfo var3) {
      if (PovEffectSuppression.isBbsActive()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"method_31136"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressVanillaNausea(class_332 var1, float var2, CallbackInfo var3) {
      if (PovEffectSuppression.isBbsActive()) {
         var3.cancel();
      }
   }

   @Redirect(
      method = {"method_3188"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_746;field_44912:F"
      )}
   )
   private float bbsPov$suppressRenderWorldPrevNausea(class_746 var1) {
      return PovEffectSuppression.isBbsActive() ? 0.0F : var1.field_44912;
   }

   @Redirect(
      method = {"method_3188"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_746;field_44911:F"
      )}
   )
   private float bbsPov$suppressRenderWorldNausea(class_746 var1) {
      return PovEffectSuppression.isBbsActive() ? 0.0F : var1.field_44911;
   }

   @Redirect(
      method = {"method_3192"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_746;field_44912:F"
      )}
   )
   private float bbsPov$suppressRenderPrevNausea(class_746 var1) {
      return PovEffectSuppression.isBbsActive() ? 0.0F : var1.field_44912;
   }

   @Redirect(
      method = {"method_3192"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_746;field_44911:F"
      )}
   )
   private float bbsPov$suppressRenderNausea(class_746 var1) {
      return PovEffectSuppression.isBbsActive() ? 0.0F : var1.field_44911;
   }

   @Inject(
      method = {"method_3196"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$applySpyglassZoom(CallbackInfoReturnable<Double> var1) {
      if (PovPlaybackContext.getActive() != null || PovEffectSuppression.isBbsActive()) {
         CameraController var2 = BBSModClient.getCameraController();
         if (var2 == null || var2.getCurrent() == null) {
            class_310 var3 = class_310.method_1551();
            float var4 = var3.method_60646() != null ? var3.method_60646().method_60637(false) : 0.0F;
            float var5 = PovSpyglassZoomHelper.resolveZoomMultiplier(var4);
            if (var5 > 1.0E-4F && Math.abs(var5 - 1.0F) > 1.0E-4F) {
               var1.setReturnValue(var1.getReturnValueD() * (double)var5);
            }
         }
      }
   }
}
