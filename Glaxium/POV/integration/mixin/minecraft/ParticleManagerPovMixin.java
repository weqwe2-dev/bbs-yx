package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.particle.ParticleActionRenderer;
import Glaxium.POV.actions.particle.recording.ParticleRecorder;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_310;
import net.minecraft.class_702;
import net.minecraft.class_703;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_702.class})
public abstract class ParticleManagerPovMixin {
   private static final double LIVE_PLAYER_RANGE = 4.5;

   @Inject(
      method = {"method_3057"},
      at = {@At("HEAD")}
   )
   private void bbsPov$tickFilmParticles(CallbackInfo var1) {
      ParticleActionRenderer.tick();
   }

   @Inject(
      method = {"method_3056"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$captureParticle(
      class_2394 var1, double var2, double var4, double var6, double var8, double var10, double var12, CallbackInfoReturnable<class_703> var14
   ) {
      if (hideLivePlayerParticle(var2, var4, var6)) {
         var14.setReturnValue(null);
      } else {
         ParticleRecorder.capture(var1, var2, var4, var6);
      }
   }

   @Inject(
      method = {"method_3061"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$captureEmitter(class_1297 var1, class_2394 var2, CallbackInfo var3) {
      if (hideLivePlayerEmitter(var1)) {
         var3.cancel();
      } else {
         if (var1 != null && var1 == class_310.method_1551().field_1724) {
            ParticleRecorder.capture(var2, var1.method_23317(), var1.method_23318(), var1.method_23321());
         }
      }
   }

   private static boolean hideLivePlayerParticle(double var0, double var2, double var4) {
      if (!ParticleActionRenderer.hidesLivePlayerParticles()) {
         return false;
      } else {
         class_746 var6 = class_310.method_1551().field_1724;
         return var6 != null && var6.method_5649(var0, var2, var4) < 20.25;
      }
   }

   private static boolean hideLivePlayerEmitter(class_1297 var0) {
      return ParticleActionRenderer.hidesLivePlayerParticles() && var0 != null && var0 == class_310.method_1551().field_1724;
   }
}
