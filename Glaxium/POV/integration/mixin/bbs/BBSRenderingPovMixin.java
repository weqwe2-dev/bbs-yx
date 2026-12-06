package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.gui.render.LiveGuiPreviewRenderer;
import Glaxium.POV.hand.render.PovHandDepthManager;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.recording.PovRecordingSession;
import Glaxium.POV.render.PovOverlayRenderer;
import Glaxium.POV.render.PovViewportMetrics;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {BBSRendering.class},
   remap = false
)
public abstract class BBSRenderingPovMixin {
   @Inject(
      method = {"onWorldRenderBegin"},
      at = {@At("HEAD")}
   )
   private static void bbsPov$beginOverlayFrame(CallbackInfo var0) {
      PovOverlayRenderer.beginFrame();
      PovHandDepthManager.onRenderWorldStart();
   }

   @Inject(
      method = {"onWorldRenderEnd"},
      at = {@At("HEAD")}
   )
   private static void bbsPov$renderPlaybackOverlay(CallbackInfo var0) {
      class_310 var1 = class_310.method_1551();
      float var2 = var1.method_60646().method_60637(false);
      if (PovPlaybackContext.getActive(var2) != null) {
         class_332 var5 = new class_332(var1, var1.method_22940().method_23000());
         PovOverlayRenderer.renderPlayback(new Batcher2D(var5), var2);
         var5.method_51452();
      } else {
         UIFilmPanel var3 = PovViewportMetrics.resolveFilmPanel();
         if (var3 != null) {
            class_332 var6 = new class_332(var1, var1.method_22940().method_23000());
            PovOverlayRenderer.render(var6.method_51448(), new Batcher2D(var6));
            var6.method_51452();
         } else {
            PovRecordingSession.sampleCursor(var2);
            if (BBSModClient.getVideoRecorder() != null
               && BBSModClient.getVideoRecorder().isRecording()
               && var1.field_1724 != null
               && (var1.field_1755 != null || var1.field_1724.method_7297() > 0)) {
               class_332 var4 = new class_332(var1, var1.method_22940().method_23000());
               LiveGuiPreviewRenderer.render(new Batcher2D(var4), var2);
               var4.method_51452();
            }
         }
      }
   }
}
