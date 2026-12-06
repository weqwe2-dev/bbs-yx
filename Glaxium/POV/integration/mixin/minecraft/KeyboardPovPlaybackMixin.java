package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.playback.PovPlaybackInput;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {class_309.class},
   priority = 1100
)
public abstract class KeyboardPovPlaybackMixin {
   @Inject(
      method = {"method_1466"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$lockPlaybackKeys(long var1, int var3, int var4, int var5, int var6, CallbackInfo var7) {
      if (var5 != 0 && PovPlaybackInput.isLocked() && !PovPlaybackInput.isAllowed(var3, var4)) {
         var7.cancel();
      }
   }

   @Inject(
      method = {"method_1457"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$lockPlaybackText(long var1, int var3, int var4, CallbackInfo var5) {
      if (PovPlaybackInput.isLocked()) {
         var5.cancel();
      }
   }
}
