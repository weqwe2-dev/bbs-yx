package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.camera.CameraShakeApplier;
import Glaxium.POV.actions.screeneffect.render.PovNauseaApplier;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {class_757.class},
   priority = 900
)
public abstract class GameRendererHurtPovMixin {
   @Shadow
   private int field_47130;

   @Inject(
      method = {"method_3198"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$applyPovCameraShake(class_4587 var1, float var2, CallbackInfo var3) {
      if (CameraShakeApplier.shouldCancelVanilla(var2)) {
         var3.cancel();
         CameraShakeApplier.apply(var1, var2);
      }

      PovNauseaApplier.apply(var1, var2, this.field_47130);
   }
}
