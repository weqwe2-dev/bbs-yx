package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandDepthManager;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.utils.iris.IrisUtils;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_4597;
import net.minecraft.class_4597.class_4598;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {BaseFilmController.class},
   remap = false
)
public class BaseFilmControllerDepthPovMixin {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureWorldBeforeReplays(WorldRenderContext var1, CallbackInfo var2) {
      if (!BBSRendering.isIrisShadersEnabled() || !IrisUtils.isShadowPass()) {
         float var3 = var1 != null && var1.tickCounter() != null ? var1.tickCounter().method_60637(false) : 0.0F;
         if (PovHandPlayback.isHandActive(var3)) {
            PovHandDepthManager.onBeforeReplayRender();
         }
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void bbsPov$captureReplayDepthAfterReplays(WorldRenderContext var1, CallbackInfo var2) {
      if (!BBSRendering.isIrisShadersEnabled() || !IrisUtils.isShadowPass()) {
         float var3 = var1 != null && var1.tickCounter() != null ? var1.tickCounter().method_60637(false) : 0.0F;
         if (PovHandPlayback.isHandActive(var3)) {
            class_4597 var5;
            if (var1 != null && (var5 = var1.consumers()) instanceof class_4598) {
               class_4598 var6 = (class_4598)var5;
               var6.method_22993();
            }

            PovHandDepthManager.captureReplayDepth();
         }
      }
   }
}
