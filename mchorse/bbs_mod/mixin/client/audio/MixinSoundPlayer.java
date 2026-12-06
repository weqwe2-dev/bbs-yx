package mchorse.bbs_mod.mixin.client.audio;

import mchorse.bbs_mod.audio.SoundPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {SoundPlayer.class},
   remap = false
)
public abstract class MixinSoundPlayer {
   @Inject(
      method = {"getGainLimit"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void bbs$increaseGainLimit(CallbackInfoReturnable<Float> var0) {
      var0.setReturnValue(Math.max(20.0F, var0.getReturnValueF()));
   }
}
