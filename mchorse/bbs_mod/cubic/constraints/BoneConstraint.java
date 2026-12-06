package mchorse.bbs_mod.cubic.constraints;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;

public class BoneConstraint implements IMapSerializable {
   public static final float DEFAULT_MIN = -180.0F;
   public static final float DEFAULT_MAX = 180.0F;
   public static final BoneConstraint DEFAULT = new BoneConstraint();
   public boolean limitX;
   public boolean limitY;
   public boolean limitZ;
   public float minX = -180.0F;
   public float minY = -180.0F;
   public float minZ = -180.0F;
   public float maxX = 180.0F;
   public float maxY = 180.0F;
   public float maxZ = 180.0F;

   public boolean isActive() {
      return this.limitX || this.limitY || this.limitZ;
   }

   public void identity() {
      this.limitX = false;
      this.limitY = false;
      this.limitZ = false;
      this.minX = -180.0F;
      this.minY = -180.0F;
      this.minZ = -180.0F;
      this.maxX = 180.0F;
      this.maxY = 180.0F;
      this.maxZ = 180.0F;
   }

   public void lerp(BoneConstraint preA, BoneConstraint a, BoneConstraint b, BoneConstraint postB, IInterp interp, float x) {
      this.minX = (float)interp.interpolate(IInterp.context.set((double)preA.minX, (double)a.minX, (double)b.minX, (double)postB.minX, (double)x));
      this.minY = (float)interp.interpolate(IInterp.context.set((double)preA.minY, (double)a.minY, (double)b.minY, (double)postB.minY, (double)x));
      this.minZ = (float)interp.interpolate(IInterp.context.set((double)preA.minZ, (double)a.minZ, (double)b.minZ, (double)postB.minZ, (double)x));
      this.maxX = (float)interp.interpolate(IInterp.context.set((double)preA.maxX, (double)a.maxX, (double)b.maxX, (double)postB.maxX, (double)x));
      this.maxY = (float)interp.interpolate(IInterp.context.set((double)preA.maxY, (double)a.maxY, (double)b.maxY, (double)postB.maxY, (double)x));
      this.maxZ = (float)interp.interpolate(IInterp.context.set((double)preA.maxZ, (double)a.maxZ, (double)b.maxZ, (double)postB.maxZ, (double)x));
      this.limitX = a.limitX;
      this.limitY = a.limitY;
      this.limitZ = a.limitZ;
   }

   public void autoLerp(
      BoneConstraint preA, BoneConstraint a, BoneConstraint b, BoneConstraint postB, float pt, float at, float bt, float qt, boolean clamped, float x
   ) {
      this.minX = (float)AutoBezier.get((double)preA.minX, (double)a.minX, (double)b.minX, (double)postB.minX, pt, at, bt, qt, clamped, x);
      this.minY = (float)AutoBezier.get((double)preA.minY, (double)a.minY, (double)b.minY, (double)postB.minY, pt, at, bt, qt, clamped, x);
      this.minZ = (float)AutoBezier.get((double)preA.minZ, (double)a.minZ, (double)b.minZ, (double)postB.minZ, pt, at, bt, qt, clamped, x);
      this.maxX = (float)AutoBezier.get((double)preA.maxX, (double)a.maxX, (double)b.maxX, (double)postB.maxX, pt, at, bt, qt, clamped, x);
      this.maxY = (float)AutoBezier.get((double)preA.maxY, (double)a.maxY, (double)b.maxY, (double)postB.maxY, pt, at, bt, qt, clamped, x);
      this.maxZ = (float)AutoBezier.get((double)preA.maxZ, (double)a.maxZ, (double)b.maxZ, (double)postB.maxZ, pt, at, bt, qt, clamped, x);
      this.limitX = a.limitX;
      this.limitY = a.limitY;
      this.limitZ = a.limitZ;
   }

   public BoneConstraint copy() {
      BoneConstraint constraint = new BoneConstraint();
      constraint.copy(this);
      return constraint;
   }

   public void copy(BoneConstraint other) {
      this.limitX = other.limitX;
      this.limitY = other.limitY;
      this.limitZ = other.limitZ;
      this.minX = other.minX;
      this.minY = other.minY;
      this.minZ = other.minZ;
      this.maxX = other.maxX;
      this.maxY = other.maxY;
      this.maxZ = other.maxZ;
   }

   public boolean isDefault() {
      return this.equals(DEFAULT);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof BoneConstraint constraint)
            ? false
            : this.limitX == constraint.limitX
               && this.limitY == constraint.limitY
               && this.limitZ == constraint.limitZ
               && this.minX == constraint.minX
               && this.minY == constraint.minY
               && this.minZ == constraint.minZ
               && this.maxX == constraint.maxX
               && this.maxY == constraint.maxY
               && this.maxZ == constraint.maxZ;
      }
   }

   @Override
   public void toData(MapType data) {
      data.putBool("limit_x", this.limitX);
      data.putBool("limit_y", this.limitY);
      data.putBool("limit_z", this.limitZ);
      data.putDouble("min_x", (double)this.minX);
      data.putDouble("min_y", (double)this.minY);
      data.putDouble("min_z", (double)this.minZ);
      data.putDouble("max_x", (double)this.maxX);
      data.putDouble("max_y", (double)this.maxY);
      data.putDouble("max_z", (double)this.maxZ);
   }

   public void fromData(MapType data) {
      this.limitX = data.getBool("limit_x", DEFAULT.limitX);
      this.limitY = data.getBool("limit_y", DEFAULT.limitY);
      this.limitZ = data.getBool("limit_z", DEFAULT.limitZ);
      this.minX = (float)data.getDouble("min_x", (double)DEFAULT.minX);
      this.minY = (float)data.getDouble("min_y", (double)DEFAULT.minY);
      this.minZ = (float)data.getDouble("min_z", (double)DEFAULT.minZ);
      this.maxX = (float)data.getDouble("max_x", (double)DEFAULT.maxX);
      this.maxY = (float)data.getDouble("max_y", (double)DEFAULT.maxY);
      this.maxZ = (float)data.getDouble("max_z", (double)DEFAULT.maxZ);
   }
}
