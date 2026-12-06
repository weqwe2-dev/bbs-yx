package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.utils.VideoRecorder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_9779.class_9781;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_9781.class})
public class RenderTickCounterMixin {
   @Shadow
   public float field_51959;
   @Shadow
   public float field_51958;
   @Shadow
   private long field_51962;
   private int heldFrames;
   private long lastFrameTime;

   @Inject(
      method = {"method_60640"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onBeginRenderTick(long timeMillis, boolean tick, CallbackInfoReturnable<Integer> info) {
      VideoRecorder videoRecorder = BBSModClient.getVideoRecorder();
      if (videoRecorder.isRecording()) {
         if (videoRecorder.getCounter() == 0) {
            this.field_51959 = 0.0F;
         }

         if (this.heldFrames == 0) {
            if (BBSSettings.videoLimitFrameRate.get()) {
               long frameInterval = (long)(1000.0F / (float)BBSRendering.getVideoFrameRate());
               if (timeMillis - this.lastFrameTime < frameInterval) {
                  BBSRendering.canRender = false;
                  info.setReturnValue(0);
                  return;
               }

               this.lastFrameTime = timeMillis;
            }

            this.field_51958 = 20.0F / (float)BBSRendering.getVideoFrameRate();
            this.field_51962 = timeMillis;
            this.field_51959 = this.field_51959 + this.field_51958;
            int i = (int)this.field_51959;
            this.field_51959 -= (float)i;
            videoRecorder.serverTicks += i;
            BBSRendering.canRender = true;
            info.setReturnValue(i);
         } else {
            BBSRendering.canRender = false;
            info.setReturnValue(0);
         }

         this.heldFrames++;
         if (this.heldFrames >= BBSSettings.videoHeldFrames.get()) {
            this.heldFrames = 0;
         }
      } else {
         this.heldFrames = 0;
         this.lastFrameTime = 0L;
      }
   }
}
