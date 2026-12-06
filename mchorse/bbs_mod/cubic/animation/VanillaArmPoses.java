package mchorse.bbs_mod.cubic.animation;

import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_3532;

public class VanillaArmPoses {
   public static void apply(
      VanillaBone right,
      VanillaBone left,
      float headPitch,
      float headYaw,
      class_1799 main,
      class_1799 off,
      ItemUsePose.Use mainUse,
      ItemUsePose.Use offUse,
      boolean sneaking,
      boolean swinging
   ) {
      VanillaArmPoses.Pose rightPose = poseOf(main, mainUse, swinging);
      VanillaArmPoses.Pose leftPose = poseOf(off, offUse, swinging);
      if (rightPose.isTwoHanded()) {
         leftPose = off != null && !off.method_7960() ? VanillaArmPoses.Pose.ITEM : VanillaArmPoses.Pose.EMPTY;
      }

      boolean strict = mainUse != null || offUse != null || rightPose.isTwoHanded() || leftPose.isTwoHanded();
      if (mainUse != null || offUse != null) {
         boolean mainActive = mainUse != null;
         position(mainActive ? rightPose : leftPose, mainActive, right, left, headPitch, headYaw, sneaking, mainActive ? mainUse : offUse, strict);
      } else if (leftPose.isTwoHanded()) {
         position(leftPose, false, right, left, headPitch, headYaw, sneaking, null, strict);
         position(rightPose, true, right, left, headPitch, headYaw, sneaking, null, strict);
      } else {
         position(rightPose, true, right, left, headPitch, headYaw, sneaking, null, strict);
         position(leftPose, false, right, left, headPitch, headYaw, sneaking, null, strict);
      }
   }

   private static VanillaArmPoses.Pose poseOf(class_1799 stack, ItemUsePose.Use use, boolean swinging) {
      if (stack == null || stack.method_7960()) {
         return VanillaArmPoses.Pose.EMPTY;
      } else {
         if (use != null) {
            switch (use.action()) {
               case field_8949:
                  return VanillaArmPoses.Pose.BLOCK;
               case field_8953:
                  return VanillaArmPoses.Pose.BOW_AND_ARROW;
               case field_8951:
                  return VanillaArmPoses.Pose.THROW_SPEAR;
               case field_8947:
                  return VanillaArmPoses.Pose.CROSSBOW_CHARGE;
               case field_27079:
                  return VanillaArmPoses.Pose.SPYGLASS;
               case field_39058:
                  return VanillaArmPoses.Pose.TOOT_HORN;
               case field_42717:
                  return VanillaArmPoses.Pose.BRUSH;
            }
         } else if (!swinging && stack.method_31574(class_1802.field_8399) && class_1764.method_7781(stack)) {
            return VanillaArmPoses.Pose.CROSSBOW_HOLD;
         }

         return VanillaArmPoses.Pose.ITEM;
      }
   }

   private static void position(
      VanillaArmPoses.Pose pose,
      boolean rightSide,
      VanillaBone right,
      VanillaBone left,
      float headPitch,
      float headYaw,
      boolean sneaking,
      ItemUsePose.Use use,
      boolean strict
   ) {
      VanillaBone arm = rightSide ? right : left;
      switch (pose) {
         case EMPTY:
            if (strict) {
               arm.yaw(0.0F);
            }
            break;
         case ITEM:
            arm.pitch(arm.pitch() * 0.5F - (float) (Math.PI / 10));
            if (strict) {
               arm.yaw(0.0F);
            }
            break;
         case BLOCK:
            arm.pitch(arm.pitch() * 0.5F - 0.9424779F + class_3532.method_15363(headPitch, (float) (-Math.PI * 4.0 / 9.0), 0.43633232F));
            arm.yaw((rightSide ? -30.0F : 30.0F) * (float) (Math.PI / 180.0) + class_3532.method_15363(headYaw, (float) (-Math.PI / 6), (float) (Math.PI / 6)));
            break;
         case BOW_AND_ARROW:
            right.yaw(-0.1F + headYaw - (rightSide ? 0.0F : 0.4F));
            left.yaw(0.1F + headYaw + (rightSide ? 0.4F : 0.0F));
            right.pitch((float) (-Math.PI / 2) + headPitch);
            left.pitch((float) (-Math.PI / 2) + headPitch);
            break;
         case THROW_SPEAR:
            arm.pitch(arm.pitch() * 0.5F - (float) Math.PI);
            arm.yaw(0.0F);
            break;
         case CROSSBOW_CHARGE:
            charge(right, left, rightSide, use);
            break;
         case CROSSBOW_HOLD:
            hold(right, left, rightSide, headPitch, headYaw);
            break;
         case SPYGLASS:
            arm.pitch(class_3532.method_15363(headPitch - 1.9198622F - (sneaking ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F));
            arm.yaw(headYaw + (rightSide ? (float) (-Math.PI / 12) : (float) (Math.PI / 12)));
            break;
         case TOOT_HORN:
            arm.pitch(class_3532.method_15363(headPitch, -1.2F, 1.2F) - 1.4835298F);
            arm.yaw(headYaw + (rightSide ? (float) (-Math.PI / 6) : (float) (Math.PI / 6)));
            break;
         case BRUSH:
            arm.pitch(arm.pitch() * 0.5F - (float) (Math.PI / 5));
            arm.yaw(0.0F);
      }
   }

   private static void hold(VanillaBone right, VanillaBone left, boolean rightSide, float headPitch, float headYaw) {
      VanillaBone holding = rightSide ? right : left;
      VanillaBone other = rightSide ? left : right;
      holding.yaw((rightSide ? -0.3F : 0.3F) + headYaw);
      other.yaw((rightSide ? 0.6F : -0.6F) + headYaw);
      holding.pitch((float) (-Math.PI / 2) + headPitch + 0.1F);
      other.pitch(-1.5F + headPitch);
   }

   private static void charge(VanillaBone right, VanillaBone left, boolean rightSide, ItemUsePose.Use use) {
      VanillaBone charging = rightSide ? right : left;
      VanillaBone other = rightSide ? left : right;
      charging.yaw(rightSide ? -0.8F : 0.8F);
      charging.pitch(-0.97079635F);
      other.pitch(charging.pitch());
      float pullTime = use == null ? 25.0F : (float)Math.max(1, ItemUsePose.pullTime(use.stack(), use.user()));
      float used = class_3532.method_15363(use == null ? 0.0F : use.elapsed(), 0.0F, pullTime);
      float progress = used / pullTime;
      other.yaw(class_3532.method_16439(progress, 0.4F, 0.85F) * (rightSide ? 1.0F : -1.0F));
      other.pitch(class_3532.method_16439(progress, other.pitch(), (float) (-Math.PI / 2)));
   }

   public static enum Pose {
      EMPTY,
      ITEM,
      BLOCK,
      BOW_AND_ARROW,
      THROW_SPEAR,
      CROSSBOW_CHARGE,
      CROSSBOW_HOLD,
      SPYGLASS,
      TOOT_HORN,
      BRUSH;

      public boolean isTwoHanded() {
         return this == BOW_AND_ARROW || this == CROSSBOW_CHARGE || this == CROSSBOW_HOLD;
      }
   }
}
