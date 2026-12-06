package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.PovItemPose;
import Glaxium.POV.hand.editor.PovHandGizmo;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import net.minecraft.class_1087;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1839;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_759;
import net.minecraft.class_761;
import net.minecraft.class_811;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_759.class})
public class HeldItemRendererPovPickingMixin {
   @Unique
   private boolean bbsPov$startedPlayback;
   @Unique
   private boolean bbsPov$itemPosePushed;

   @ModifyVariable(
      method = {"method_22976"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private int bbsPov$cameraLight(int var1) {
      class_310 var2 = class_310.method_1551();
      return var2.field_1687 != null && PovHandPlayback.isHandActive(var2.method_60646() != null ? var2.method_60646().method_60637(false) : 0.0F)
         ? class_761.method_23794(var2.field_1687, var2.field_1773.method_19418().method_19328())
         : var1;
   }

   @ModifyVariable(
      method = {"method_22976"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private float bbsPov$lockRenderItemTickDelta(float var1) {
      return PovHandPlayback.isActive() ? PovHandPlayback.getCurrentItemRenderTickDelta(var1) : var1;
   }

   @ModifyVariable(
      method = {"method_3228"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private float bbsPov$lockRenderFirstPersonItemTickDelta(float var1) {
      return PovHandPlayback.isActive() ? PovHandPlayback.getCurrentItemRenderTickDelta(var1) : var1;
   }

   @Inject(
      method = {"method_22976"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$beginItemPlayback(float var1, class_4587 var2, class_4598 var3, class_746 var4, int var5, CallbackInfo var6) {
      if (!PovHandPlayback.isActive()) {
         this.bbsPov$startedPlayback = PovHandPlayback.begin(var1);
         if (this.bbsPov$startedPlayback) {
            var2.method_22903();
            var2.method_34426();
            PovHandPlayback.applyTransforms(var2);
         } else if (PovPlaybackContext.getActive() != null
            || PovReplaySettings.getFilmPanel() != null
            || BBSModClient.getCameraController() != null && BBSModClient.getCameraController().getCurrent() != null
            || class_310.method_1551().field_1755 instanceof UIScreen) {
            var6.cancel();
         }
      }
   }

   @Inject(
      method = {"method_22976"},
      at = {@At("RETURN")}
   )
   private void bbsPov$endItemPlayback(float var1, class_4587 var2, class_4598 var3, class_746 var4, int var5, CallbackInfo var6) {
      if (PovHandPlayback.isActive()) {
         try {
            var3.method_22993();
            if (PovHandPicking.isStencilPass()) {
               PovHandPlayback.renderBodyPartsForPicking(var5, PovHandPicking.getStencilMap());
            } else {
               PovHandPlayback.renderBodyParts(var5);
            }
         } catch (Exception var12) {
         }
      }

      if (this.bbsPov$startedPlayback) {
         try {
            PovHandPlayback.popTransforms(var2);
            var2.method_22909();
            PovHandGizmo.captureVisual();
            PovHandPlayback.end();
         } finally {
            this.bbsPov$startedPlayback = false;
         }
      }
   }

   @ModifyVariable(
      method = {"method_3228"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 2
   )
   private float bbsPov$overrideSwingProgress(float var1, class_742 var2, float var3, float var4, class_1268 var5) {
      HandState var6;
      if (PovHandPlayback.isActive() && (var6 = PovHandPlayback.getActiveState()) != null) {
         class_1306 var7 = var5 == class_1268.field_5808 ? var6.mainArm : var6.mainArm.method_5928();
         return var7 == class_1306.field_6183 ? var6.rightSwingProgress : var6.leftSwingProgress;
      } else {
         return var1;
      }
   }

   @Inject(
      method = {"method_3228"},
      at = {@At("HEAD")}
   )
   private void bbsPov$beforeRenderFirstPersonItem(
      class_742 var1,
      float var2,
      float var3,
      class_1268 var4,
      float var5,
      class_1799 var6,
      float var7,
      class_4587 var8,
      class_4597 var9,
      int var10,
      CallbackInfo var11
   ) {
      if (PovHandPlayback.isActive()) {
         var8.method_22903();
         PovHandPlayback.applyHandAnimations(var8, var4);
      }
   }

   @Inject(
      method = {"method_3228"},
      at = {@At("RETURN")}
   )
   private void bbsPov$afterRenderFirstPersonItem(
      class_742 var1,
      float var2,
      float var3,
      class_1268 var4,
      float var5,
      class_1799 var6,
      float var7,
      class_4587 var8,
      class_4597 var9,
      int var10,
      CallbackInfo var11
   ) {
      if (PovHandPlayback.isActive()) {
         var8.method_22909();
      }
   }

   @Inject(
      method = {"method_3228"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$renderEmptyOffHand(
      class_742 var1,
      float var2,
      float var3,
      class_1268 var4,
      float var5,
      class_1799 var6,
      float var7,
      class_4587 var8,
      class_4597 var9,
      int var10,
      CallbackInfo var11
   ) {
      if (PovHandPlayback.isActive() && var4 == class_1268.field_5810 && var6.method_7960() && !var1.method_5767()) {
         class_1306 var12 = var1.method_6068().method_5928();
         if (PovHandPlayback.shouldRenderArm(var12)) {
            ((HeldItemRendererPovAccessor)this).bbsPov$renderArmHoldingItem(var8, var9, var10, var7, var5, var12);
            var11.cancel();
         }
      }
   }

   @Redirect(
      method = {"method_3228"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_742;method_31550()Z"
      )}
   )
   private boolean bbsPov$neverHideSpyglassHand(class_742 var1) {
      return PovHandPlayback.isActive() ? false : var1.method_31550();
   }

   @Redirect(
      method = {"method_3228"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1799;method_7976()Lnet/minecraft/class_1839;"
      )}
   )
   private class_1839 bbsPov$overrideUseAction(class_1799 var1) {
      class_1839 var3 = var1.method_7976();
      HandState var2;
      return PovHandPlayback.isActive() && (var2 = PovHandPlayback.getActiveState()) != null && var2.usingItem && var3 == class_1839.field_8952
         ? class_1839.field_8950
         : var3;
   }

   @Redirect(
      method = {"method_3218"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1799;method_7935(Lnet/minecraft/class_1309;)I"
      )}
   )
   private int bbsPov$overrideMaxUseTime(class_1799 var1, class_1309 var2) {
      int var3 = var1.method_7935(var2);
      return PovHandPlayback.isActive() && var3 <= 0 ? 32 : var3;
   }

   @Inject(
      method = {"method_3233"},
      at = {@At("HEAD")}
   )
   private void bbsPov$applyItemPose(
      class_1309 var1, class_1799 var2, class_811 var3, boolean var4, class_4587 var5, class_4597 var6, int var7, CallbackInfo var8
   ) {
      this.bbsPov$itemPosePushed = false;
      if (PovHandPlayback.isActive() && !PovHandPicking.isStencilPass()) {
         String var9 = PovHandPlayback.getItemBone(var4);
         PoseTransform var10 = PovHandPlayback.getItemPose(var4);
         Matrix4f var11 = new Matrix4f(var5.method_23760().method_23761());
         var5.method_22903();
         PovItemPose.apply(var5, var10);
         this.bbsPov$itemPosePushed = true;
         PovHandMatrices.captureItem(var9, var11, var5.method_23760().method_23761());
         class_310 var12 = class_310.method_1551();
         class_1087 var13 = var12.method_1480().method_4019(var2, var1.method_37908(), var1, var1.method_5628());
         class_4587 var14 = new class_4587();
         MatrixStackUtils.multiply(var14, var5.method_23760().method_23761());
         var13.method_4709().method_3503(var3).method_23075(var4, var14);
         var14.method_46416(-0.5F, -0.5F, -0.5F);
         PovHandPicking.captureItemBounds(var9, var14.method_23760().method_23761());
      }
   }

   @Inject(
      method = {"method_3233"},
      at = {@At("RETURN")}
   )
   private void bbsPov$restoreItemPose(
      class_1309 var1, class_1799 var2, class_811 var3, boolean var4, class_4587 var5, class_4597 var6, int var7, CallbackInfo var8
   ) {
      if (this.bbsPov$itemPosePushed) {
         var5.method_22909();
         this.bbsPov$itemPosePushed = false;
      }
   }

   @Inject(
      method = {"method_3233"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideItemFromHandStencil(
      class_1309 var1, class_1799 var2, class_811 var3, boolean var4, class_4587 var5, class_4597 var6, int var7, CallbackInfo var8
   ) {
      if (PovHandPicking.isStencilPass()) {
         var8.cancel();
      }
   }
}
