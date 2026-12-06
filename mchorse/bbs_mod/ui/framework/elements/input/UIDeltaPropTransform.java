package mchorse.bbs_mod.ui.framework.elements.input;

import java.util.function.Consumer;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.joml.Vectors;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public abstract class UIDeltaPropTransform extends UIPropTransform {
   protected abstract void applyToSelection(Consumer<Transform> var1);

   protected Transform getTargetTransform() {
      return this.getTransform();
   }

   protected void applyToTarget(Consumer<Transform> consumer) {
      this.applyToSelection(consumer);
   }

   protected void syncTargetTransform() {
      Transform transform = this.getTargetTransform();
      if (transform != null) {
         this.setTransform(transform);
      }
   }

   @Override
   public void setT(Axis axis, double x, double y, double z) {
      Transform transform = this.getTargetTransform();
      if (transform != null) {
         float dx = (float)(x - (double)transform.translate.x);
         float dy = (float)(y - (double)transform.translate.y);
         float dz = (float)(z - (double)transform.translate.z);
         this.preCallback();
         this.applyToTarget(t -> {
            t.translate.x += dx;
            t.translate.y += dy;
            t.translate.z += dz;
         });
         this.postCallback();
         this.syncTargetTransform();
      }
   }

   @Override
   public void setS(Axis axis, double x, double y, double z) {
      Transform transform = this.getTargetTransform();
      if (transform != null) {
         float dx = (float)(x - (double)transform.scale.x);
         float dy = (float)(y - (double)transform.scale.y);
         float dz = (float)(z - (double)transform.scale.z);
         this.preCallback();
         this.applyToTarget(t -> {
            t.scale.x += dx;
            t.scale.y += dy;
            t.scale.z += dz;
         });
         this.postCallback();
         this.syncTargetTransform();
      }
   }

   @Override
   public void setR(Axis axis, double x, double y, double z) {
      Transform transform = this.getTargetTransform();
      if (transform != null) {
         float dx = MathUtils.toRad((float)x) - transform.rotate.x;
         float dy = MathUtils.toRad((float)y) - transform.rotate.y;
         float dz = MathUtils.toRad((float)z) - transform.rotate.z;
         this.preCallback();
         this.applyToTarget(t -> {
            if (t.rotationMode == Transform.RotationMode.QUATERNION) {
               Vector3f euler = Matrices.toEulerZYXRadians(t.quat, new Vector3f());
               t.quat.set(Matrices.toQuaternionZYXRadians(euler.x + dx, euler.y + dy, euler.z + dz));
            } else {
               t.rotate.x += dx;
               t.rotate.y += dy;
               t.rotate.z += dz;
            }
         });
         this.postCallback();
         this.syncTargetTransform();
      }
   }

   @Override
   protected void applyRotationMode(boolean quaternion) {
      this.applyToTarget(t -> {
         if (quaternion) {
            t.setModeQuaternion();
         } else {
            t.setModeEuler();
         }
      });
   }

   @Override
   public void setRQuat(Quaternionf quat) {
      Transform transform = this.getTargetTransform();
      if (transform != null) {
         Quaternionf delta = new Quaternionf(quat).mul(transform.createRotation().invert());
         this.preCallback();
         this.applyToTarget(t -> {
            Quaternionf result = new Quaternionf(delta).mul(t.createRotation());
            if (t.rotationMode == Transform.RotationMode.QUATERNION) {
               t.quat.set(result);
            } else {
               Matrices.toCompatibleEulerZYXRadians(result, t.rotate, t.rotate);
            }
         });
         this.postCallback();
         this.syncTargetTransform();
      }
   }

   @Override
   public void pasteTranslation(Vector3d translation) {
      this.preCallback();
      this.applyToTarget(transform -> transform.translate.set(translation));
      this.postCallback();
      this.syncTargetTransform();
   }

   @Override
   public void pasteScale(Vector3d scale) {
      this.preCallback();
      this.applyToTarget(transform -> transform.scale.set(scale));
      this.postCallback();
      this.syncTargetTransform();
   }

   @Override
   public void pasteRotation(Vector3d rotation) {
      this.preCallback();
      this.applyToTarget(transform -> {
         transform.rotate.set(Vectors.toRad(rotation));
         if (transform.rotationMode == Transform.RotationMode.QUATERNION) {
            transform.quat.set(Matrices.toQuaternionZYXRadians(transform.rotate.x, transform.rotate.y, transform.rotate.z));
         }
      });
      this.postCallback();
      this.syncTargetTransform();
   }
}
