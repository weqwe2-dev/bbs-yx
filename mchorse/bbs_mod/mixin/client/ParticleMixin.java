package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.particles.vanilla.VanillaParticleScene;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_703.class})
public class ParticleMixin {
   @Inject(
      method = {"method_3068"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbs$fullBrightInPreview(float tint, CallbackInfoReturnable<Integer> cir) {
      if (VanillaParticleScene.isRendering()) {
         cir.setReturnValue(15728880);
      }
   }
}
