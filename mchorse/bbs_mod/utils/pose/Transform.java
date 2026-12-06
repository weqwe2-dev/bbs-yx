package mchorse.bbs_mod.utils.pose;

import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.joml.Matrices;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Transform implements IMapSerializable {
   private static final Vector3f DEFAULT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);
   public static final Transform DEFAULT = new Transform();
   public final Vector3f translate = new Vector3f();
   public final Vector3f scale = new Vector3f(DEFAULT_SCALE);
   public Transform.RotationMode rotationMode = Transform.RotationMode.EULER;
   public final Vector3f rotate = new Vector3f();
   public final Quaternionf quat = new Quaternionf();

   public void lerp(Transform transform, float a) {
      this.translate.lerp(transform.translate, a);
      this.scale.lerp(transform.scale, a);
      this.lerpRotation(transform, a);
   }

   public void lerpRotation(Transform transform, float a) {
      if (this.rotationMode != Transform.RotationMode.QUATERNION && transform.rotationMode != Transform.RotationMode.QUATERNION) {
         this.rotate.lerp(transform.rotate, a);
      } else {
         this.quat.set(this.createRotation()).slerp(transform.createRotation(), a);
         this.rotationMode = Transform.RotationMode.QUATERNION;
      }
   }

   public void lerp(Transform preA, Transform a, Transform b, Transform postB, IInterp interp, float x) {
      this.lerp(this.translate, preA.translate, a.translate, b.translate, postB.translate, interp, x);
      this.lerp(this.scale, preA.scale, a.scale, b.scale, postB.scale, interp, x);
      if (a.rotationMode != Transform.RotationMode.QUATERNION && b.rotationMode != Transform.RotationMode.QUATERNION) {
         this.lerp(this.rotate, eulerControl(preA, a.rotate), a.rotate, b.rotate, eulerControl(postB, b.rotate), interp, x);
         this.rotationMode = Transform.RotationMode.EULER;
      } else {
         this.interpolateQuat(
            preA, a, b, postB, (pre, av, bv, post) -> interp.interpolate(IInterp.context.set((double)pre, (double)av, (double)bv, (double)post, (double)x))
         );
      }
   }

   private void lerp(Vector3f target, Vector3f preA, Vector3f a, Vector3f b, Vector3f postB, IInterp interp, float x) {
      target.x = (float)interp.interpolate(IInterp.context.set((double)preA.x, (double)a.x, (double)b.x, (double)postB.x, (double)x));
      target.y = (float)interp.interpolate(IInterp.context.set((double)preA.y, (double)a.y, (double)b.y, (double)postB.y, (double)x));
      target.z = (float)interp.interpolate(IInterp.context.set((double)preA.z, (double)a.z, (double)b.z, (double)postB.z, (double)x));
   }

   public void autoLerp(Transform preA, Transform a, Transform b, Transform postB, float pt, float at, float bt, float qt, boolean clamped, float x) {
      this.autoLerp(this.translate, preA.translate, a.translate, b.translate, postB.translate, pt, at, bt, qt, clamped, x);
      this.autoLerp(this.scale, preA.scale, a.scale, b.scale, postB.scale, pt, at, bt, qt, clamped, x);
      if (a.rotationMode != Transform.RotationMode.QUATERNION && b.rotationMode != Transform.RotationMode.QUATERNION) {
         this.autoLerp(this.rotate, eulerControl(preA, a.rotate), a.rotate, b.rotate, eulerControl(postB, b.rotate), pt, at, bt, qt, clamped, x);
         this.rotationMode = Transform.RotationMode.EULER;
      } else {
         this.interpolateQuat(
            preA, a, b, postB, (pre, av, bv, post) -> AutoBezier.get((double)pre, (double)av, (double)bv, (double)post, pt, at, bt, qt, clamped, x)
         );
      }
   }

   private static Vector3f eulerControl(Transform t, Vector3f ref) {
      return t.rotationMode == Transform.RotationMode.QUATERNION ? Matrices.toCompatibleEulerZYXRadians(t.quat, ref, new Vector3f()) : t.rotate;
   }

   private void autoLerp(
      Vector3f target, Vector3f preA, Vector3f a, Vector3f b, Vector3f postB, float pt, float at, float bt, float qt, boolean clamped, float x
   ) {
      target.x = (float)AutoBezier.get((double)preA.x, (double)a.x, (double)b.x, (double)postB.x, pt, at, bt, qt, clamped, x);
      target.y = (float)AutoBezier.get((double)preA.y, (double)a.y, (double)b.y, (double)postB.y, pt, at, bt, qt, clamped, x);
      target.z = (float)AutoBezier.get((double)preA.z, (double)a.z, (double)b.z, (double)postB.z, pt, at, bt, qt, clamped, x);
   }

   private void interpolateQuat(Transform preA, Transform a, Transform b, Transform postB, Transform.QuatComponent kernel) {
      Quaternionf qpre = preA.createRotation();
      Quaternionf qa = a.createRotation();
      Quaternionf qb = b.createRotation();
      Quaternionf qpost = postB.createRotation();
      if (qb.dot(qa) < 0.0F) {
         negate(qb);
      }

      if (qpre.dot(qa) < 0.0F) {
         negate(qpre);
      }

      if (qpost.dot(qb) < 0.0F) {
         negate(qpost);
      }

      this.quat
         .set(
            (float)kernel.get(qpre.x, qa.x, qb.x, qpost.x),
            (float)kernel.get(qpre.y, qa.y, qb.y, qpost.y),
            (float)kernel.get(qpre.z, qa.z, qb.z, qpost.z),
            (float)kernel.get(qpre.w, qa.w, qb.w, qpost.w)
         )
         .normalize();
      this.rotationMode = Transform.RotationMode.QUATERNION;
   }

   private static void negate(Quaternionf q) {
      q.set(-q.x, -q.y, -q.z, -q.w);
   }

   public void add(Transform transform) {
      this.translate.add(transform.translate);
      this.scale.mul(transform.scale);
      this.addRotation(transform);
   }

   public void addRotation(Transform transform) {
      if (this.rotationMode != Transform.RotationMode.QUATERNION && transform.rotationMode != Transform.RotationMode.QUATERNION) {
         this.rotate.add(transform.rotate);
      } else {
         this.quat.set(this.createRotation()).mul(transform.createRotation());
         this.rotationMode = Transform.RotationMode.QUATERNION;
      }
   }

   public void identity() {
      this.translate.set(0.0F, 0.0F, 0.0F);
      this.scale.set(1.0F, 1.0F, 1.0F);
      this.rotate.set(0.0F, 0.0F, 0.0F);
      this.quat.identity();
      this.rotationMode = Transform.RotationMode.EULER;
   }

   public void resetRotation() {
      this.rotate.set(0.0F, 0.0F, 0.0F);
      this.quat.identity();
   }

   public void mirrorX() {
      this.translate.mul(-1.0F, 1.0F, 1.0F);
      if (this.rotationMode == Transform.RotationMode.QUATERNION) {
         this.quat.set(this.quat.x, -this.quat.y, -this.quat.z, this.quat.w);
      } else {
         this.rotate.mul(1.0F, -1.0F, -1.0F);
      }
   }

   public Quaternionf createRotation() {
      return this.rotationMode == Transform.RotationMode.QUATERNION
         ? new Quaternionf(this.quat)
         : Matrices.toQuaternionZYXRadians(this.rotate.x, this.rotate.y, this.rotate.z);
   }

   public void setModeQuaternion() {
      if (this.rotationMode != Transform.RotationMode.QUATERNION) {
         this.quat.set(Matrices.toQuaternionZYXRadians(this.rotate.x, this.rotate.y, this.rotate.z));
         this.rotationMode = Transform.RotationMode.QUATERNION;
      }
   }

   public void setModeEuler() {
      if (this.rotationMode != Transform.RotationMode.EULER) {
         Matrices.toCompatibleEulerZYXRadians(this.quat, this.rotate, this.rotate);
         this.rotationMode = Transform.RotationMode.EULER;
      }
   }

   public Vector3f getEulerRotation(Vector3f dest) {
      return this.rotationMode == Transform.RotationMode.QUATERNION ? Matrices.toEulerZYXRadians(this.quat, dest) : dest.set(this.rotate);
   }

   public Matrix3f createRotationMatrix() {
      return new Matrix3f().rotation(this.createRotation());
   }

   public Matrix4f createMatrix() {
      return this.setupMatrix(new Matrix4f());
   }

   public Matrix4f setupMatrix(Matrix4f matrix) {
      matrix.translate(this.translate);
      matrix.rotate(this.createRotation());
      matrix.scale(this.scale);
      return matrix;
   }

   public void fromMatrix(Matrix4f matrix) {
      Matrix3f basis = matrix.get3x3(new Matrix3f());
      Vector3f axis = new Vector3f();
      this.translate.set(matrix.m30(), matrix.m31(), matrix.m32());
      this.scale.set(basis.getColumn(0, axis).length(), basis.getColumn(1, axis).length(), basis.getColumn(2, axis).length());
      if (basis.determinant() < 0.0F) {
         this.scale.x = -this.scale.x;
      }

      for (int i = 0; i < 3; i++) {
         float length = i == 0 ? this.scale.x : (i == 1 ? this.scale.y : this.scale.z);
         if (Math.abs(length) < 1.0E-6F) {
            axis.set(i == 0 ? 1.0F : 0.0F, i == 1 ? 1.0F : 0.0F, i == 2 ? 1.0F : 0.0F);
         } else {
            basis.getColumn(i, axis).div(length);
         }

         basis.setColumn(i, axis);
      }

      Quaternionf rotation = new Quaternionf().setFromNormalized(basis);
      if (this.rotationMode == Transform.RotationMode.QUATERNION) {
         this.quat.set(rotation);
      } else {
         Matrices.toCompatibleEulerZYXRadians(rotation, this.rotate, this.rotate);
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (super.equals(obj)) {
         return true;
      } else if (obj instanceof Transform transform) {
         if (this.rotationMode == transform.rotationMode && this.translate.equals(transform.translate) && this.scale.equals(transform.scale)) {
            return this.rotationMode == Transform.RotationMode.QUATERNION ? this.quat.equals(transform.quat) : this.rotate.equals(transform.rotate);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public int contentHash() {
      int hash = this.translate.hashCode();
      hash = 31 * hash + this.scale.hashCode();
      hash = 31 * hash + this.rotate.hashCode();
      hash = 31 * hash + this.quat.hashCode();
      return 31 * hash + this.rotationMode.ordinal();
   }

   public Transform copy() {
      Transform transform = new Transform();
      transform.copy(this);
      return transform;
   }

   public void copy(Transform transform) {
      this.translate.set(transform.translate);
      this.scale.set(transform.scale);
      this.rotate.set(transform.rotate);
      this.quat.set(transform.quat);
      this.rotationMode = transform.rotationMode;
   }

   public boolean isDefault() {
      return this.equals(DEFAULT);
   }

   public void toRad() {
      this.rotate.x = MathUtils.toRad(this.rotate.x);
      this.rotate.y = MathUtils.toRad(this.rotate.y);
      this.rotate.z = MathUtils.toRad(this.rotate.z);
   }

   public void toDeg() {
      this.rotate.x = MathUtils.toDeg(this.rotate.x);
      this.rotate.y = MathUtils.toDeg(this.rotate.y);
      this.rotate.z = MathUtils.toDeg(this.rotate.z);
   }

   @Override
   public void toData(MapType data) {
      if (!this.isDefault()) {
         data.put("t", DataStorageUtils.vector3fToData(this.translate));
         data.put("s", DataStorageUtils.vector3fToData(this.scale));
         if (this.rotationMode == Transform.RotationMode.QUATERNION) {
            data.put("q", DataStorageUtils.quaternionfToData(this.quat));
         } else {
            data.put("r", DataStorageUtils.vector3fToData(this.rotate));
         }
      }
   }

   public void fromData(MapType data) {
      this.identity();
      this.translate.set(DataStorageUtils.vector3fFromData(data.getList("t")));
      this.scale.set(DataStorageUtils.vector3fFromData(data.getList("s"), DEFAULT_SCALE));
      if (data.has("q")) {
         this.rotationMode = Transform.RotationMode.QUATERNION;
         this.quat.set(DataStorageUtils.quaternionfFromData(data.getList("q")));
      } else {
         this.rotationMode = Transform.RotationMode.EULER;
         this.rotate.set(DataStorageUtils.vector3fFromData(data.getList("r")));
         if (data.has("r2")) {
            Vector3f rotate2 = DataStorageUtils.vector3fFromData(data.getList("r2"));
            if (rotate2.x != 0.0F || rotate2.y != 0.0F || rotate2.z != 0.0F) {
               Quaternionf folded = Matrices.toQuaternionZYXRadians(this.rotate.x, this.rotate.y, this.rotate.z)
                  .mul(Matrices.toQuaternionZYXRadians(rotate2.x, rotate2.y, rotate2.z));
               Vector3f reference = new Vector3f(this.rotate).add(rotate2);
               Matrices.toCompatibleEulerZYXRadians(folded, reference, this.rotate);
            }
         }
      }
   }

   @FunctionalInterface
   private interface QuatComponent {
      double get(float var1, float var2, float var3, float var4);
   }

   public static enum RotationMode {
      EULER,
      QUATERNION;
   }
}
