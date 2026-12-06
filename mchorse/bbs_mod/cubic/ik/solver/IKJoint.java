package mchorse.bbs_mod.cubic.ik.solver;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class IKJoint {
   public final Vector3f startPosition = new Vector3f();
   public final Quaternionf startWorldRotation = new Quaternionf();
   public final Vector3f startAngles = new Vector3f();
   public final Vector3f angles = new Vector3f();
   public final boolean[] locked = new boolean[3];
   public final boolean[] limited = new boolean[3];
   public final float[] limitMin = new float[3];
   public final float[] limitMax = new float[3];
   public final float[] stiffness = new float[3];
   public final Vector3f position = new Vector3f();
   public final Quaternionf parentRotation = new Quaternionf();
   public final Quaternionf worldRotation = new Quaternionf();

   public float weight(int axis) {
      float w = 1.0F - this.stiffness[axis];
      return w < 0.0F ? 0.0F : Math.min(w, 1.0F);
   }

   public void clampLimits() {
      for (int axis = 0; axis < 3; axis++) {
         if (this.limited[axis]) {
            float value = get(this.angles, axis);
            float clamped = Math.max(this.limitMin[axis], Math.min(this.limitMax[axis], value));
            if (clamped != value) {
               set(this.angles, axis, clamped);
            }
         }
      }
   }

   static float get(Vector3f v, int axis) {
      return axis == 0 ? v.x : (axis == 1 ? v.y : v.z);
   }

   static void set(Vector3f v, int axis, float value) {
      if (axis == 0) {
         v.x = value;
      } else if (axis == 1) {
         v.y = value;
      } else {
         v.z = value;
      }
   }
}
