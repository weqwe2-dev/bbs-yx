package mchorse.bbs_mod.mixin.client.audio;

import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {AudioClip.class},
   remap = false
)
public abstract class MixinAudioClip {
   @Shadow
   public ValueFloat volume;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbs$increaseVolumeLimit(CallbackInfo var1) {
      if (this.volume != null) {
         ((BaseValueNumberAccessor)this.volume).bbs$setMax(20.0F);
      }
   }
}
