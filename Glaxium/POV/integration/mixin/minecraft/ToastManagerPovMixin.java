package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.toast.recording.ToastRecorder;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import net.minecraft.class_368;
import net.minecraft.class_374;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_374.class})
public class ToastManagerPovMixin {
   @Inject(
      method = {"method_1999"},
      at = {@At("HEAD")}
   )
   private void bbsPov$onToastAdded(class_368 var1, CallbackInfo var2) {
      if (PovSettings.isBakeAnyActions()) {
         try {
            Recorder var6 = BBSModClient.getFilms().getRecorder();
            if (var6 != null && !var6.hasNotStarted() && var6.tick >= 0) {
               ReplayKeyframes var5 = var6.keyframes;
               ReplayKeyframesPovAccess var3;
               RecordedPovActions var4;
               if (var6.keyframes instanceof ReplayKeyframesPovAccess && (var4 = (var3 = (ReplayKeyframesPovAccess)var5).bbsPov$getActions()) != null) {
                  ToastRecorder.onToastAdded(var1, var4, var6.tick);
               }
            }
         } catch (Throwable var7) {
         }
      }
   }
}
