package mchorse.bbs_mod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.utils.VideoRecorder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4668;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin({class_4668.class})
public abstract class RenderPhaseMixin {
   @Unique
   private static boolean recordingGlint;
   @Unique
   private static long recordingGlintAnchor;

   @ModifyExpressionValue(
      method = {"method_23517"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_156;method_658()J"
      )}
   )
   private static long onSetupGlintTexturing(long timeMs) {
      VideoRecorder videoRecorder = BBSModClient.getVideoRecorder();
      if (!videoRecorder.isRecording()) {
         recordingGlint = false;
         return timeMs;
      } else {
         if (!recordingGlint) {
            recordingGlint = true;
            recordingGlintAnchor = timeMs;
         }

         double ticks = (double)((float)videoRecorder.serverTicks + class_310.method_1551().method_60646().method_60637(false));
         return recordingGlintAnchor + (long)(ticks * 50.0);
      }
   }
}
