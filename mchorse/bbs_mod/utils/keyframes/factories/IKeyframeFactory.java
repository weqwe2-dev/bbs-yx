package mchorse.bbs_mod.utils.keyframes.factories;

import java.util.Objects;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public interface IKeyframeFactory<T> {
   T fromData(BaseType var1);

   BaseType toData(T var1);

   T createEmpty();

   default boolean compare(Object a, Object b) {
      return Objects.equals(a, b);
   }

   T copy(T var1);

   default boolean isStepped() {
      return false;
   }

   default T interpolate(Keyframe<T> preA, Keyframe<T> a, Keyframe<T> b, Keyframe<T> postB, IInterp interpolation, float x) {
      return this.interpolate(preA.getValue(), a.getValue(), b.getValue(), postB.getValue(), interpolation, x);
   }

   T interpolate(T var1, T var2, T var3, T var4, IInterp var5, float var6);

   default int contentHash(T value) {
      return String.valueOf(this.toData(value)).hashCode();
   }

   default double getY(T value) {
      return 0.0;
   }

   default Object yToValue(double y) {
      return y;
   }
}
