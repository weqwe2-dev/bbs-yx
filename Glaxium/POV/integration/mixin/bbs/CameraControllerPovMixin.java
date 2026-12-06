package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.screeneffect.render.PovSpyglassZoomHelper;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.utils.PovEffectSuppression;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.controller.CameraController;
import mchorse.bbs_mod.camera.controller.ICameraController;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {CameraController.class},
   remap = false
)
public class CameraControllerPovMixin {
   @Inject(
      method = {"getCurrent"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$noControllerInHandEditor(CallbackInfoReturnable<ICameraController> var1) {
      if (UIPovHandEditor.isActive()) {
         var1.setReturnValue(null);
      }
   }

   @Inject(
      method = {"setup"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$noSetupInHandEditor(Camera var1, float var2, CallbackInfo var3) {
      if (UIPovHandEditor.isActive()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"getFOV"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$applySpyglassZoom(CallbackInfoReturnable<Double> var1) {
      if (PovPlaybackContext.getActive() != null || PovEffectSuppression.isBbsActive()) {
         class_310 var2 = class_310.method_1551();
         float var3 = var2.method_60646() != null ? var2.method_60646().method_60637(false) : 0.0F;
         float var4 = PovSpyglassZoomHelper.resolveZoomMultiplier(var3);
         if (var4 > 1.0E-4F && Math.abs(var4 - 1.0F) > 1.0E-4F) {
            var1.setReturnValue(var1.getReturnValueD() * (double)var4);
         }
      }
   }
}
