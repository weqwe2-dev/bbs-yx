package mchorse.bbs_mod.mixin.client.audio;

import mchorse.bbs_mod.ui.film.clips.UIAudioClip;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIAudioClip.class},
   remap = false
)
public abstract class MixinUIAudioClip {
   @Shadow
   public UISliderTrackpad volume;

   @Inject(
      method = {"registerUI"},
      at = {@At("TAIL")}
   )
   private void bbs$ensureVolumeSliderLimit(CallbackInfo var1) {
      if (this.volume != null) {
         this.volume.limit(0.0, 20.0);
      }
   }
}
