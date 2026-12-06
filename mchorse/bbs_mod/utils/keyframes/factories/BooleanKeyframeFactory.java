package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ByteType;
import mchorse.bbs_mod.utils.interps.IInterp;

public class BooleanKeyframeFactory implements IKeyframeFactory<Boolean> {
   public int contentHash(Boolean value) {
      return value.hashCode();
   }

   public Boolean fromData(BaseType data) {
      return data.isNumeric() && data.asNumeric().boolValue();
   }

   public BaseType toData(Boolean value) {
      return new ByteType(value);
   }

   public Boolean createEmpty() {
      return false;
   }

   @Override
   public boolean isStepped() {
      return true;
   }

   public Boolean copy(Boolean value) {
      return value;
   }

   public Boolean interpolate(Boolean preA, Boolean a, Boolean b, Boolean postB, IInterp interpolation, float x) {
      return a;
   }
}
