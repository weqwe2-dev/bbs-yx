package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.editor.PovHandGizmo;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandDepthManager;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.utils.Area;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4599;
import net.minecraft.class_746;
import net.minecraft.class_757;
import net.minecraft.class_759;
import net.minecraft.class_761;
import net.minecraft.class_765;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {class_757.class},
   priority = 200
)
public abstract class GameRendererHandPovMixin {
   @Shadow
   @Final
   private class_310 field_4015;
   @Shadow
   @Final
   private class_4599 field_20948;
   @Shadow
   @Final
   private class_765 field_4028;
   @Shadow
   @Final
   public class_759 field_4012;

   @Inject(
      method = {"method_3172"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$renderHandBeforeBbsCancellation(class_4184 var1, float var2, Matrix4f var3, CallbackInfo var4) {
      if (UIPovHandEditor.isActive()) {
         var4.cancel();
      } else if (BBSRendering.isIrisShadersEnabled() && PovHandPlayback.isHandActive(var2)) {
         var4.cancel();
      } else if (!PovHandPlayback.begin(var2)) {
         if (PovPlaybackContext.getActive() != null
            || PovReplaySettings.getFilmPanel() != null
            || BBSModClient.getCameraController() != null && BBSModClient.getCameraController().getCurrent() != null
            || this.field_4015.field_1755 instanceof UIScreen) {
            var4.cancel();
         }
      } else {
         HandState var6 = PovHandPlayback.getActiveState();
         boolean var7 = var6 != null && var6.worldInteraction;
         boolean var8 = var6 != null && var6.replayInteraction;
         class_746 var9 = this.field_4015.field_1724;
         if (var9 == null) {
            PovHandPlayback.end();
         } else {
            class_757 var10 = (class_757)this;
            double var11 = 70.0;
            Matrix4f var13 = var10.method_22973(var11);
            int var14 = BBSRendering.getVideoWidth();
            int var15 = BBSRendering.getVideoHeight();
            boolean var16 = UIPovHandEditor.isActive();
            Area var5 = var16 && UIPovHandEditor.getActive() != null ? UIPovHandEditor.getActive().getFrameArea() : null;
            if (var16 && var5 != null) {
               RenderSystem.clearColor(0.094F, 0.094F, 0.094F, 1.0F);
               RenderSystem.clear(16640, class_310.field_1703);
               double var27 = this.field_4015.method_22683().method_4495();
               int var20 = (int)Math.round((double)var5.x * var27);
               int var21 = (int)Math.round((double)(this.field_4015.method_22683().method_4502() - (var5.y + var5.h)) * var27);
               int var22 = (int)Math.round((double)var5.w * var27);
               int var23 = (int)Math.round((double)var5.h * var27);
               RenderSystem.viewport(var20, var21, var22, var23);
               var13.setPerspective((float)Math.toRadians(var11), 1.7777778F, 0.05F, 100.0F);
               var10.method_22709(var13);
            } else {
               if (var14 > 0 && var15 > 0) {
                  float var18 = (float)var14 / (float)var15;
                  var13.m00(var13.m11() / var18);
                  var10.method_22709(var13);
               } else {
                  var10.method_22709(var13);
               }

               PovHandDepthManager.prepareDepthForHand(var7, var8);
            }

            PovHandPicking.captureProjection(RenderSystem.getProjectionMatrix());
            class_4587 var28 = new class_4587();
            this.field_4028.method_3316();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(515);

            try {
               class_4598 var19 = this.field_20948.method_23000();
               int var29 = this.field_4015.field_1687 == null ? 15728880 : class_761.method_23794(this.field_4015.field_1687, var1.method_19328());
               PovHandPlayback.render(this.field_4012, var2, var28, var19, var9, var29);
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(true);
               RenderSystem.depthFunc(515);
               var19.method_22993();
               PovHandGizmo.captureVisual();
            } finally {
               if (var16) {
                  RenderSystem.viewport(0, 0, this.field_4015.method_22683().method_4489(), this.field_4015.method_22683().method_4506());
                  RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
               }

               PovHandDepthManager.endHandDepth(var7, var8);
               this.field_4028.method_3315();
               PovHandPlayback.end();
            }

            var4.cancel();
         }
      }
   }
}
