package Glaxium.POV.hand.playback;

import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.RecordedHandData;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1799;

public final class HandSampler {
   private HandSampler() {
   }

   public static HandState sample(RecordedHandData var0, ReplayKeyframes var1, float var2) {
      HandState var3 = new HandState();
      Pose var4 = var0.getBasePose();
      Pose var5 = var4 != null ? var4.copy() : new Pose();
      var3.visible = var0.visible.interpolate(var2, true);
      var3.model = var0.model.interpolate(var2, null);
      var3.texture = var0.texture.interpolate(var2, null);
      var3.color = var0.color.isEmpty() ? null : var0.color.interpolate(var2, null);
      var3.colorOverlay = var0.colorOverlay.isEmpty() ? null : var0.colorOverlay.interpolate(var2, null);
      var3.cameraOffset.copy(var0.cameraOffset.interpolate(var2, new Transform()));
      var3.pose.copy(var0.pose.interpolate(var2, var5));
      var3.itemPose.copy(var0.itemPose.interpolate(var2, var5));
      var3.rightHandVisible = var0.rightHandVisible.interpolate(var2, true);
      var3.leftHandVisible = var0.leftHandVisible.interpolate(var2, false);
      PoseTransform var6 = var4 != null && var4.get("right_arm") != null ? copyPoseTransform(var4.get("right_arm")) : new PoseTransform();
      PoseTransform var7 = var4 != null && var4.get("left_arm") != null ? copyPoseTransform(var4.get("left_arm")) : new PoseTransform();
      var3.rightPose.copy(var0.rightPose.interpolate(var2, var6));
      var3.leftPose.copy(var0.leftPose.interpolate(var2, var7));
      var3.mainHand = copyItem(var1.getMainHandStack(var2));
      var3.offHand = copyItem(var1.offHand.interpolate(var2, class_1799.field_8037));
      var3.previousRightSwingProgress = var3.rightSwingProgress = sampleSwingProgress(var0.rightSwingProgress, var2);
      var3.previousLeftSwingProgress = var3.leftSwingProgress = sampleSwingProgress(var0.leftSwingProgress, var2);
      var3.mainEquipProgress = clamp(var0.mainEquipProgress.interpolate(var2, 0.0F), 0.0F, 1.0F);
      var3.previousMainEquipProgress = clamp(var0.mainEquipProgress.interpolate(var2 - 1.0F, var3.mainEquipProgress), 0.0F, 1.0F);
      var3.offEquipProgress = clamp(var0.offEquipProgress.interpolate(var2, 0.0F), 0.0F, 1.0F);
      var3.previousOffEquipProgress = clamp(var0.offEquipProgress.interpolate(var2 - 1.0F, var3.offEquipProgress), 0.0F, 1.0F);
      int var8 = (int)Math.floor((double)var2);
      int var9 = var0.activeHand.interpolate((float)var8, 0);
      var3.usingItem = var9 != 0;
      var3.activeHand = var9 == 2 ? class_1268.field_5810 : class_1268.field_5808;
      var3.activeItem = copyItem(var0.activeItem.interpolate((float)var8, class_1799.field_8037));
      var3.showUseParticles = var0.showUseParticles.interpolate(var2, true);
      var3.useTime = sampleUseTime(var0, var2, var9);
      var3.bobPhase = var0.bobPhase.interpolate(var2, 0.0F);
      var3.previousBobPhase = var0.bobPhase.interpolate(var2 - 1.0F, var3.bobPhase);
      var3.bobStrength = Math.max(0.0F, var0.bobStrength.interpolate(var2, 0.0F));
      var3.previousBobStrength = Math.max(0.0F, var0.bobStrength.interpolate(var2 - 1.0F, var3.bobStrength));
      var3.mainArm = var0.mainArm.interpolate(var2, false) ? class_1306.field_6182 : class_1306.field_6183;
      var3.viewYaw = var1.yaw.interpolate(var2, 0.0).floatValue();
      var3.previousViewYaw = var1.yaw.interpolate(var2 - 1.0F, (double)var3.viewYaw).floatValue();
      var3.viewPitch = var1.pitch.interpolate(var2, 0.0).floatValue();
      var3.previousViewPitch = var1.pitch.interpolate(var2 - 1.0F, (double)var3.viewPitch).floatValue();
      var3.renderYaw = var0.renderYaw.interpolate(var2, var3.viewYaw);
      var3.previousRenderYaw = var0.renderYaw.interpolate(var2 - 1.0F, var3.renderYaw);
      var3.renderPitch = var0.renderPitch.interpolate(var2, var3.viewPitch);
      var3.previousRenderPitch = var0.renderPitch.interpolate(var2 - 1.0F, var3.renderPitch);
      var3.worldInteraction = var0.worldInteraction.interpolate(var2, false);
      var3.replayInteraction = var0.replayInteraction.interpolate(var2, false);
      return var3;
   }

   private static float sampleSwingProgress(KeyframeChannel<Float> var0, float var1) {
      int var2 = (int)Math.floor((double)var1);
      float var3 = var1 - (float)var2;
      float var4 = clamp(var0.interpolate((float)var2, 0.0F), 0.0F, 1.0F);
      if (var3 <= 0.0F) {
         return var4;
      } else {
         float var5 = clamp(var0.interpolate((float)var2 + 1.0F, var4), 0.0F, 1.0F);
         if (var4 > 0.0F && var5 < var4) {
            float var6 = var4 + (var5 + 1.0F - var4) * var3;
            return var6 >= 1.0F ? var6 - 1.0F : var6;
         } else {
            return clamp(var0.interpolate(var1, var4), 0.0F, 1.0F);
         }
      }
   }

   private static float sampleUseTime(RecordedHandData var0, float var1, int var2) {
      if (var2 == 0) {
         return 0.0F;
      } else {
         int var3 = (int)Math.floor((double)var1);
         float var4 = var1 - (float)var3;
         int var5 = Math.max(0, var0.useTime.interpolate((float)var3, 0));
         if (var4 <= 0.0F) {
            return (float)var5;
         } else {
            int var6 = var0.activeHand.interpolate((float)var3 + 1.0F, 0);
            int var7 = Math.max(0, var0.useTime.interpolate((float)var3 + 1.0F, var5));
            if (var6 != var2) {
               return (float)var5;
            } else if (var7 < var5) {
               return (float)var5 + (float)(var7 - var5) * var4;
            } else {
               return var7 - var5 > 2 ? (float)var5 : (float)var5 + (float)(var7 - var5) * var4;
            }
         }
      }
   }

   private static class_1799 copyItem(class_1799 var0) {
      return var0 == null ? class_1799.field_8037 : var0.method_7972();
   }

   private static PoseTransform copyPoseTransform(Transform var0) {
      PoseTransform var1 = new PoseTransform();
      if (var0 != null) {
         var1.copy(var0);
      }

      return var1;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }
}
