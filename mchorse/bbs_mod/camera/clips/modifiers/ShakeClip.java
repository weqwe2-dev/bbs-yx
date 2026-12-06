package mchorse.bbs_mod.camera.clips.modifiers;

import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.interps.Lerps;

public class ShakeClip extends ComponentClip {
   public final ValueFloat shake = new ValueFloat("shake", 0.0F);
   public final ValueFloat shakeAmount = new ValueFloat("shakeAmount", 0.0F);
   public final ValueBoolean noise = new ValueBoolean("noise", false);

   public ShakeClip() {
      this.add(this.shake);
      this.add(this.shakeAmount);
      this.add(this.noise);
      this.active.set(Integer.valueOf(24));
   }

   @Override
   public void applyClip(ClipContext context, Position position) {
      float shake = this.shake.get();
      float amount = this.shakeAmount.get();
      float time = (float)context.ticks + context.transition;
      float period = shake == 0.0F ? 1.0F : shake;
      float x = time / period;
      boolean isX = this.isActive(0);
      boolean isY = this.isActive(1);
      boolean isZ = this.isActive(2);
      boolean isYaw = this.isActive(3);
      boolean isPitch = this.isActive(4);
      boolean isRoll = this.isActive(5);
      boolean isFov = this.isActive(6);
      if (this.noise.get()) {
         float n = time / (period * (float) (Math.PI / 2));
         if (isX) {
            position.point.x = position.point.x + (double)(noise(n, 0) * amount);
         }

         if (isY) {
            position.point.y = position.point.y + (double)(noise(n, 1) * amount);
         }

         if (isZ) {
            position.point.z = position.point.z + (double)(noise(n, 2) * amount);
         }

         if (isYaw) {
            position.angle.yaw = position.angle.yaw + noise(n, 3) * amount;
         }

         if (isPitch) {
            position.angle.pitch = position.angle.pitch + noise(n, 4) * amount;
         }

         if (isRoll) {
            position.angle.roll = position.angle.roll + noise(n, 5) * amount;
         }

         if (isFov) {
            position.angle.fov = position.angle.fov + noise(n, 6) * amount;
         }
      } else {
         double sin = Math.sin((double)x);
         double cos = Math.cos((double)x);
         if (isYaw && isPitch && !isX && !isY && !isZ && !isRoll && !isFov) {
            float swingX = (float)(sin * sin * cos * Math.cos((double)(x / 2.0F)));
            float swingY = (float)(cos * sin * sin);
            position.angle.yaw += swingX * amount;
            position.angle.pitch += swingY * amount;
         } else {
            if (isX) {
               position.point.x += sin * (double)amount;
            }

            if (isY) {
               position.point.y -= sin * (double)amount;
            }

            if (isZ) {
               position.point.z += cos * (double)amount;
            }

            if (isYaw) {
               position.angle.yaw = (float)((double)position.angle.yaw + sin * (double)amount);
            }

            if (isPitch) {
               position.angle.pitch = (float)((double)position.angle.pitch + cos * (double)amount);
            }

            if (isRoll) {
               position.angle.roll = (float)((double)position.angle.roll + sin * (double)amount);
            }

            if (isFov) {
               position.angle.fov = (float)((double)position.angle.fov + cos * (double)amount);
            }
         }
      }
   }

   private static float noise(float x, int channel) {
      int cell = (int)Math.floor((double)x);
      float t = x - (float)cell;
      t = t * t * (3.0F - 2.0F * t);
      return Lerps.lerp(hash(cell, channel), hash(cell + 1, channel), t);
   }

   private static float hash(int cell, int channel) {
      int h = cell * 374761393 + channel * 668265263;
      h = (h ^ h >>> 13) * 1274126177;
      h ^= h >>> 16;
      return (float)(h >>> 8) / 1.6777216E7F * 2.0F - 1.0F;
   }

   @Override
   public Clip create() {
      return new ShakeClip();
   }
}
