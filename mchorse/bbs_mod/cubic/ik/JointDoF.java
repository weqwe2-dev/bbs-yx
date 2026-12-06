package mchorse.bbs_mod.cubic.ik;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.MathUtils;

public class JointDoF implements IMapSerializable {
   public static final float DEFAULT_MIN = -180.0F;
   public static final float DEFAULT_MAX = 180.0F;
   public static final JointDoF FREE = new JointDoF();
   public boolean lockX;
   public boolean lockY;
   public boolean lockZ;
   public boolean limitX;
   public boolean limitY;
   public boolean limitZ;
   public float minX = -180.0F;
   public float minY = -180.0F;
   public float minZ = -180.0F;
   public float maxX = 180.0F;
   public float maxY = 180.0F;
   public float maxZ = 180.0F;
   public float stiffnessX;
   public float stiffnessY;
   public float stiffnessZ;

   public boolean isFree() {
      return !this.lockX
         && !this.lockY
         && !this.lockZ
         && !this.limitX
         && !this.limitY
         && !this.limitZ
         && this.stiffnessX <= 0.0F
         && this.stiffnessY <= 0.0F
         && this.stiffnessZ <= 0.0F;
   }

   public void identity() {
      this.lockX = this.lockY = this.lockZ = false;
      this.limitX = this.limitY = this.limitZ = false;
      this.minX = this.minY = this.minZ = -180.0F;
      this.maxX = this.maxY = this.maxZ = 180.0F;
      this.stiffnessX = this.stiffnessY = this.stiffnessZ = 0.0F;
   }

   public JointDoF copy() {
      JointDoF joint = new JointDoF();
      joint.copy(this);
      return joint;
   }

   public void copy(JointDoF other) {
      this.lockX = other.lockX;
      this.lockY = other.lockY;
      this.lockZ = other.lockZ;
      this.limitX = other.limitX;
      this.limitY = other.limitY;
      this.limitZ = other.limitZ;
      this.minX = other.minX;
      this.minY = other.minY;
      this.minZ = other.minZ;
      this.maxX = other.maxX;
      this.maxY = other.maxY;
      this.maxZ = other.maxZ;
      this.stiffnessX = other.stiffnessX;
      this.stiffnessY = other.stiffnessY;
      this.stiffnessZ = other.stiffnessZ;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof JointDoF joint)
            ? false
            : this.lockX == joint.lockX
               && this.lockY == joint.lockY
               && this.lockZ == joint.lockZ
               && this.limitX == joint.limitX
               && this.limitY == joint.limitY
               && this.limitZ == joint.limitZ
               && this.minX == joint.minX
               && this.minY == joint.minY
               && this.minZ == joint.minZ
               && this.maxX == joint.maxX
               && this.maxY == joint.maxY
               && this.maxZ == joint.maxZ
               && this.stiffnessX == joint.stiffnessX
               && this.stiffnessY == joint.stiffnessY
               && this.stiffnessZ == joint.stiffnessZ;
      }
   }

   @Override
   public void toData(MapType data) {
      if (this.lockX || this.lockY || this.lockZ) {
         ListType lock = new ListType();
         lock.addBool(this.lockX);
         lock.addBool(this.lockY);
         lock.addBool(this.lockZ);
         data.put("lock", lock);
      }

      if (this.limitX || this.limitY || this.limitZ) {
         ListType limited = new ListType();
         limited.addBool(this.limitX);
         limited.addBool(this.limitY);
         limited.addBool(this.limitZ);
         data.put("limited", limited);
         ListType min = new ListType();
         min.addFloat(this.minX);
         min.addFloat(this.minY);
         min.addFloat(this.minZ);
         data.put("min", min);
         ListType max = new ListType();
         max.addFloat(this.maxX);
         max.addFloat(this.maxY);
         max.addFloat(this.maxZ);
         data.put("max", max);
      }

      if (this.stiffnessX > 0.0F || this.stiffnessY > 0.0F || this.stiffnessZ > 0.0F) {
         ListType stiffness = new ListType();
         stiffness.addFloat(this.stiffnessX);
         stiffness.addFloat(this.stiffnessY);
         stiffness.addFloat(this.stiffnessZ);
         data.put("stiffness", stiffness);
      }
   }

   public void fromData(MapType data) {
      this.identity();
      if (data.has("lock", 1)) {
         ListType list = data.getList("lock");
         this.lockX = list.getBool(0);
         this.lockY = list.getBool(1);
         this.lockZ = list.getBool(2);
      }

      if (data.has("limited", 1)) {
         ListType list = data.getList("limited");
         this.limitX = list.getBool(0);
         this.limitY = list.getBool(1);
         this.limitZ = list.getBool(2);
      }

      if (data.has("min", 1)) {
         ListType list = data.getList("min");
         this.minX = getFloat(list, 0, -180.0F);
         this.minY = getFloat(list, 1, -180.0F);
         this.minZ = getFloat(list, 2, -180.0F);
      }

      if (data.has("max", 1)) {
         ListType list = data.getList("max");
         this.maxX = getFloat(list, 0, 180.0F);
         this.maxY = getFloat(list, 1, 180.0F);
         this.maxZ = getFloat(list, 2, 180.0F);
      }

      if (data.has("stiffness", 1)) {
         ListType list = data.getList("stiffness");
         this.stiffnessX = MathUtils.clamp(getFloat(list, 0, 0.0F), 0.0F, 1.0F);
         this.stiffnessY = MathUtils.clamp(getFloat(list, 1, 0.0F), 0.0F, 1.0F);
         this.stiffnessZ = MathUtils.clamp(getFloat(list, 2, 0.0F), 0.0F, 1.0F);
      }
   }

   private static float getFloat(ListType list, int index, float def) {
      BaseType element = list == null ? null : list.get(index);
      return BaseType.isNumeric(element) ? element.asNumeric().floatValue() : def;
   }
}
