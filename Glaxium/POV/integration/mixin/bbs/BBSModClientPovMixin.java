package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.playback.PovPlaybackInput;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.utils.VideoRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {BBSModClient.class},
   remap = false
)
public abstract class BBSModClientPovMixin {
   @Shadow
   private static VideoRecorder videoRecorder;
   @Unique
   private static VideoRecorder bbsPov$fallbackVideoRecorder;

   @Inject(
      method = {"getVideoRecorder"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$safeGetVideoRecorder(CallbackInfoReturnable<VideoRecorder> var0) {
      if (videoRecorder == null) {
         if (bbsPov$fallbackVideoRecorder == null) {
            bbsPov$fallbackVideoRecorder = new VideoRecorder();
         }

         var0.setReturnValue(bbsPov$fallbackVideoRecorder);
      }
   }

   @Inject(
      method = {"keyRecordReplay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$blockRecordReplayDuringPlayback(CallbackInfo var1) {
      if (PovPlaybackInput.isWorldPlaybackRunning() || PovPlaybackInput.isLocked()) {
         var1.cancel();
      }
   }

   @Inject(
      method = {"keyPlayFilm", "keyPlayFilmAndRecord"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$blockPlayFilmDuringRecording(CallbackInfo var1) {
      if (BBSModClient.getFilms() != null && BBSModClient.getFilms().getRecorder() != null) {
         var1.cancel();
      }
   }
}
