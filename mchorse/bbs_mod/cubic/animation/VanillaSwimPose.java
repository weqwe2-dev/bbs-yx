package mchorse.bbs_mod.cubic.animation;

import net.minecraft.class_3532;

public class VanillaSwimPose {
   private static final float PI = (float) Math.PI;
   private static final float TAU = (float) (Math.PI * 2);
   private static final float QUARTER_TURN = (float) (Math.PI / 2);
   private static final float STROKE = 1.8707964F;
   private static final float LEFT_REACH = 5.012389F;
   private static final float RIGHT_REACH = 1.2707963F;
   private static final float CYCLE = 26.0F;
   private static final float SWEEP_END = 14.0F;
   private static final float REACH_END = 22.0F;
   private static final float KICK_DEPTH = 0.3F;
   private static final float KICK_RATE = 0.33333334F;

   public static void apply(
      VanillaBone rightArm,
      VanillaBone leftArm,
      VanillaBone rightLeg,
      VanillaBone leftLeg,
      float leaningPitch,
      float limbPhase,
      float handSwingProgress,
      boolean usingItem
   ) {
      float phase = limbPhase % 26.0F;
      float rightWeight = handSwingProgress > 0.0F ? 0.0F : leaningPitch;
      if (!usingItem && rightArm != null && leftArm != null) {
         if (phase < 14.0F) {
            float sweep = 1.8707964F * curve(phase) / curve(14.0F);
            leftArm.pitch(lerpAngle(leaningPitch, leftArm.pitch(), 0.0F));
            rightArm.pitch(class_3532.method_16439(rightWeight, rightArm.pitch(), 0.0F));
            leftArm.yaw(lerpAngle(leaningPitch, leftArm.yaw(), (float) Math.PI));
            rightArm.yaw(class_3532.method_16439(rightWeight, rightArm.yaw(), (float) Math.PI));
            leftArm.roll(lerpAngle(leaningPitch, leftArm.roll(), (float) Math.PI + sweep));
            rightArm.roll(class_3532.method_16439(rightWeight, rightArm.roll(), (float) Math.PI - sweep));
         } else if (phase < 22.0F) {
            float reach = (phase - 14.0F) / 8.0F;
            leftArm.pitch(lerpAngle(leaningPitch, leftArm.pitch(), (float) (Math.PI / 2) * reach));
            rightArm.pitch(class_3532.method_16439(rightWeight, rightArm.pitch(), (float) (Math.PI / 2) * reach));
            leftArm.yaw(lerpAngle(leaningPitch, leftArm.yaw(), (float) Math.PI));
            rightArm.yaw(class_3532.method_16439(rightWeight, rightArm.yaw(), (float) Math.PI));
            leftArm.roll(lerpAngle(leaningPitch, leftArm.roll(), 5.012389F - 1.8707964F * reach));
            rightArm.roll(class_3532.method_16439(rightWeight, rightArm.roll(), 1.2707963F + 1.8707964F * reach));
         } else {
            float close = (phase - 22.0F) / 4.0F;
            leftArm.pitch(lerpAngle(leaningPitch, leftArm.pitch(), (float) (Math.PI / 2) - (float) (Math.PI / 2) * close));
            rightArm.pitch(class_3532.method_16439(rightWeight, rightArm.pitch(), (float) (Math.PI / 2) - (float) (Math.PI / 2) * close));
            leftArm.yaw(lerpAngle(leaningPitch, leftArm.yaw(), (float) Math.PI));
            rightArm.yaw(class_3532.method_16439(rightWeight, rightArm.yaw(), (float) Math.PI));
            leftArm.roll(lerpAngle(leaningPitch, leftArm.roll(), (float) Math.PI));
            rightArm.roll(class_3532.method_16439(rightWeight, rightArm.roll(), (float) Math.PI));
         }
      }

      if (leftLeg != null) {
         leftLeg.pitch(class_3532.method_16439(leaningPitch, leftLeg.pitch(), 0.3F * class_3532.method_15362(limbPhase * 0.33333334F + (float) Math.PI)));
      }

      if (rightLeg != null) {
         rightLeg.pitch(class_3532.method_16439(leaningPitch, rightLeg.pitch(), 0.3F * class_3532.method_15362(limbPhase * 0.33333334F)));
      }
   }

   private static float curve(float phase) {
      return -65.0F * phase + phase * phase;
   }

   private static float lerpAngle(float delta, float from, float to) {
      float factor = (to - from) % (float) (Math.PI * 2);
      if (factor < (float) -Math.PI) {
         factor += (float) (Math.PI * 2);
      }

      if (factor >= (float) Math.PI) {
         factor -= (float) (Math.PI * 2);
      }

      return from + delta * factor;
   }
}
