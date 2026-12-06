package Glaxium.POV.integration.mixin.compat.iris;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandDepthManager;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.utils.iris.IrisUtils;
import net.irisshaders.iris.pathways.HandRenderer;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"net/irisshaders/iris/pathways/HandRenderer"},
   remap = false
)
public class IrisHandRendererPovMixin {
   @Inject(
      method = {"setupGlState"},
      at = {@At("TAIL")}
   )
   private void bbsPov$fixedHandProjection(CallbackInfoReturnable<class_4587> var1) {
      class_310 var4 = class_310.method_1551();
      float var3 = var4.method_60646() != null ? var4.method_60646().method_60637(false) : 0.0F;
      if (PovHandPlayback.isHandActive(var3)) {
         PovHandPlayback.begin(var3);
         class_757 var6 = var4.field_1773;
         Matrix4f var7 = var6.method_22973(70.0);
         int var8 = BBSRendering.getVideoWidth();
         int var9 = BBSRendering.getVideoHeight();
         if (var8 > 0 && var9 > 0) {
            var7.m00(var7.m11() / ((float)var8 / (float)var9));
         }

         HandState var2;
         boolean var10 = (var2 = PovHandPlayback.getActiveState()) != null && var2.worldInteraction;
         boolean var11 = var2 != null && var2.replayInteraction;
         Matrix4f var12 = new Matrix4f().scaling(1.0F, 1.0F, 0.125F).mul(var7);
         var6.method_22709(var12);
         PovHandPicking.captureProjection(var7);
         if (!PovHandDepthManager.hasSavedSceneDepth()) {
            PovHandDepthManager.prepareIrisHandDepth(var10, var11);
         }
      }
   }

   @Inject(
      method = {"canRender"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$forceCanRenderInFilm(CallbackInfoReturnable<Boolean> var1) {
      class_310 var3 = class_310.method_1551();
      float var2 = var3.method_60646() != null ? var3.method_60646().method_60637(false) : 0.0F;
      if (UIPovHandEditor.isActive()) {
         var1.setReturnValue(false);
      } else if (PovHandPlayback.isHandActive(var2)) {
         var1.setReturnValue(true);
      } else {
         if (PovReplaySettings.getFilmPanel() != null
            || BBSModClient.getCameraController() != null && BBSModClient.getCameraController().getCurrent() != null
            || var3.field_1755 instanceof UIScreen) {
            var1.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"isRenderingSolid"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$overrideIsRenderingSolid(CallbackInfoReturnable<Boolean> var1) {
      if (PovHandPicking.isStencilPass() || IrisUtils.isRenderingOffscreen()) {
         var1.setReturnValue(true);
      }
   }

   @Inject(
      method = {"isHandTranslucent"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$overrideIsHandTranslucent(CallbackInfoReturnable<Boolean> var1) {
      if (PovHandPicking.isStencilPass() || IrisUtils.isRenderingOffscreen()) {
         var1.setReturnValue(false);
      }
   }

   @Inject(
      method = {"renderSolid"},
      at = {@At("HEAD")}
   )
   private void bbsPov$beginSolidHandDepth(CallbackInfo var1) {
      class_310 var3 = class_310.method_1551();
      float var2 = var3.method_60646() != null ? var3.method_60646().method_60637(false) : 0.0F;
      if (PovHandPlayback.isHandActive(var2)) {
         if (!PovHandPlayback.isActive()) {
            PovHandPlayback.begin(var2);
         }

         HandState var5;
         boolean var6 = (var5 = PovHandPlayback.getActiveState()) != null && var5.worldInteraction;
         boolean var7 = var5 != null && var5.replayInteraction;
         PovHandDepthManager.beginHandDepth(var6, var7);
      }
   }

   @Inject(
      method = {"renderSolid"},
      at = {@At("RETURN")}
   )
   private void bbsPov$endSolidHandDepth(CallbackInfo var1) {
      class_310 var2 = class_310.method_1551();
      if (PovHandPlayback.isActive()) {
         HandState var3 = PovHandPlayback.getActiveState();
         boolean var4 = var3 != null && var3.worldInteraction;
         boolean var5 = var3 != null && var3.replayInteraction;
         PovHandDepthManager.endHandDepth(var4, var5);
      }
   }

   @Inject(
      method = {"renderSolid"},
      at = {@At("RETURN")}
   )
   private void bbsPov$endSolidHand(CallbackInfo var1) {
      HandState var3 = PovHandPlayback.getActiveState();
      boolean var4 = var3 != null && var3.worldInteraction;
      boolean var2 = var3 != null && var3.replayInteraction;
      if (PovHandDepthManager.hasSavedSceneDepth() && !HandRenderer.INSTANCE.isAnyHandTranslucent()) {
         PovHandDepthManager.endIrisHandDepth(var4, var2);
      }
   }

   @Inject(
      method = {"renderTranslucent"},
      at = {@At("HEAD")}
   )
   private void bbsPov$beginTranslucentHandDepth(CallbackInfo var1) {
      class_310 var3 = class_310.method_1551();
      float var2 = var3.method_60646() != null ? var3.method_60646().method_60637(false) : 0.0F;
      if (PovHandPlayback.isHandActive(var2)) {
         if (!PovHandPlayback.isActive()) {
            PovHandPlayback.begin(var2);
         }

         HandState var5;
         boolean var6 = (var5 = PovHandPlayback.getActiveState()) != null && var5.worldInteraction;
         boolean var7 = var5 != null && var5.replayInteraction;
         PovHandDepthManager.beginHandDepth(var6, var7);
      }
   }

   @Inject(
      method = {"renderTranslucent"},
      at = {@At("RETURN")}
   )
   private void bbsPov$endTranslucentHandDepth(CallbackInfo var1) {
      HandState var3 = PovHandPlayback.getActiveState();
      boolean var4 = var3 != null && var3.worldInteraction;
      boolean var2 = var3 != null && var3.replayInteraction;
      if (PovHandDepthManager.hasSavedSceneDepth()) {
         PovHandDepthManager.endIrisHandDepth(var4, var2);
      }

      if (PovHandPlayback.isActive()) {
         PovHandDepthManager.endHandDepth(var4, var2);
         PovHandPlayback.end();
      }
   }
}
