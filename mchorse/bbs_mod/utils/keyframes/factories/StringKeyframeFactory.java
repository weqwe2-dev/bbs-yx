package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.StringType;
import mchorse.bbs_mod.utils.interps.IInterp;

public class StringKeyframeFactory implements IKeyframeFactory<String> {
   public int contentHash(String value) {
      return value.hashCode();
   }

   public String fromData(BaseType data) {
      return data.isString() ? data.asString() : "";
   }

   public BaseType toData(String value) {
      return new StringType(value);
   }

   public String createEmpty() {
      return "";
   }

   @Override
   public boolean isStepped() {
      return true;
   }

   public String copy(String value) {
      return value;
   }

   public String interpolate(String preA, String a, String b, String postB, IInterp interpolation, float x) {
      return a;
   }
}
