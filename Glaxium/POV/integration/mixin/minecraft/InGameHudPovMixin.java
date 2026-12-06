package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.InGameHudVignettePovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import Glaxium.POV.utils.PovEffectSuppression;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.ui.UIInviteToastOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1297;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_329.class})
public abstract class InGameHudPovMixin implements InGameHudVignettePovAccess {
   @Shadow
   public float field_2013;
   @Shadow
   public float field_27959;
   @Unique
   private boolean bbsPov$oldHudHidden;
   @Unique
   private boolean bbsPov$changedHudHidden;

   @Shadow
   public abstract void method_1735(class_332 var1, class_1297 var2);

   @Override
   public void bbsPov$renderVignetteOverlay(class_332 var1, class_1297 var2) {
      this.method_1735(var1, var2);
   }

   @Override
   public float bbsPov$getVignetteDarkness() {
      return this.field_2013;
   }

   @Override
   public float bbsPov$getSpyglassScale() {
      return this.field_27959;
   }

   @Unique
   private static boolean bbsPov$shouldSuppressScreenEffects() {
      return PovEffectSuppression.isBbsActive();
   }

   @Inject(
      method = {"method_1753"},
      at = {@At("HEAD")}
   )
   private void bbsPov$enterPlaybackF1(class_332 var1, class_9779 var2, CallbackInfo var3) {
      class_310 var5 = class_310.method_1551();
      boolean var6 = BBSModClient.getVideoRecorder() != null && BBSModClient.getVideoRecorder().isRecording();
      boolean var4 = var6 && (var5.field_1755 != null || var5.field_1724 != null && var5.field_1724.method_7297() > 0);
      if (PovPlaybackContext.getActive() != null || var4) {
         this.bbsPov$oldHudHidden = var5.field_1690.field_1842;
         this.bbsPov$changedHudHidden = true;
         var5.field_1690.field_1842 = true;
      }
   }

   @Inject(
      method = {"method_1735"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$skipHudVignetteAfterOverlay(class_332 var1, class_1297 var2, CallbackInfo var3) {
      if (bbsPov$shouldSuppressScreenEffects()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"method_1746"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$skipHudPortalOverlay(class_332 var1, float var2, CallbackInfo var3) {
      if (bbsPov$shouldSuppressScreenEffects()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"method_32598"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$skipHudSpyglassOverlay(class_332 var1, float var2, CallbackInfo var3) {
      if (bbsPov$shouldSuppressScreenEffects()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"method_31977"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$skipHudCustomOverlay(class_332 var1, class_2960 var2, float var3, CallbackInfo var4) {
      if (bbsPov$shouldSuppressScreenEffects()) {
         var4.cancel();
      }
   }

   @Inject(
      method = {"method_1765"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$skipHudStatusEffectOverlay(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (bbsPov$shouldSuppressScreenEffects() || PovPlaybackContext.getActive() != null || PovReplaySettings.getFilmPanel() != null) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"method_1753"},
      at = {@At("RETURN")}
   )
   private void bbsPov$leavePlaybackF1(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (this.bbsPov$changedHudHidden) {
         class_310.method_1551().field_1690.field_1842 = this.bbsPov$oldHudHidden;
         this.bbsPov$changedHudHidden = false;
      }

      if (!InviteManager.getInstance().getActiveInvites().isEmpty()) {
         UIInviteToastOverlay.renderHud(new Batcher2D(var1));
      }
   }

   @Inject(
      method = {"method_1736"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideCrosshair(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (class_310.method_1551().field_1755 != null || PovPlaybackContext.getActive() != null) {
         var3.cancel();
      }
   }
}
