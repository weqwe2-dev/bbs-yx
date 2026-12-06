package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.hand.playback.PovHandPlayback;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {FormRenderer.class},
   remap = false
)
public abstract class FormRendererPovMixin {
   @Shadow
   public Form form;

   @Inject(
      method = {"applyTransforms(Lnet/minecraft/class_4587;ZF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = true,
      require = 0
   )
   private void bbsPov$suppressFormTransforms(class_4587 var1, boolean var2, float var3, CallbackInfo var4) {
      if (PovHandPlayback.isSuppressFormTransform(this.form)) {
         var4.cancel();
      }
   }

   @Inject(
      method = {"applyTransforms(Lorg/joml/Matrix4f;F)V"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false,
      require = 0
   )
   private void bbsPov$suppressMatrixTransforms(Matrix4f var1, float var2, CallbackInfo var3) {
      if (PovHandPlayback.isSuppressFormTransform(this.form)) {
         var3.cancel();
      }
   }
}
