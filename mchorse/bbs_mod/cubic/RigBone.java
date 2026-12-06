package mchorse.bbs_mod.cubic;

import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public interface RigBone {
   String getBoneName();

   RigBone getParentBone();

   Transform getBoneTransform();

   Vector3f getRestTranslation();

   Quaternionf evaluatedRotation();

   void composeOrient(Quaternionf var1);

   Quaternionf getOrient();

   void setOrient(Quaternionf var1);

   boolean isRotationInDegrees();

   default Vector3f getChannelRotation(Vector3f dest) {
      dest.set(this.getBoneTransform().rotate);
      return this.isRotationInDegrees() ? dest.mul((float) (Math.PI / 180.0)) : dest;
   }

   default void setChannelRotation(float x, float y, float z) {
      float factor = this.isRotationInDegrees() ? (float) (180.0 / Math.PI) : 1.0F;
      this.getBoneTransform().rotate.set(x * factor, y * factor, z * factor);
   }

   default Vector3f toCompatibleEuler(Vector3f dest) {
      Vector3f reference = this.getBoneTransform().rotate;
      return this.isRotationInDegrees()
         ? Matrices.toCompatibleEulerZYXDegrees(this.evaluatedRotation(), reference, dest)
         : Matrices.toCompatibleEulerZYXRadians(this.evaluatedRotation(), reference, dest);
   }

   default Quaternionf orientFromEuler(Vector3f euler) {
      return this.isRotationInDegrees() ? Matrices.toLocalRotationZYXDegrees(euler) : Matrices.toLocalRotationZYXRadians(euler);
   }

   default float fromDegrees() {
      return this.isRotationInDegrees() ? 1.0F : (float) (Math.PI / 180.0);
   }

   default boolean usesWorldStretchOffset() {
      return !this.isRotationInDegrees();
   }

   Vector3f getOffset();

   void setOffset(Vector3f var1);
}
