package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.IntType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.BezierUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class IntegerKeyframeFactory implements IKeyframeFactory<Integer> {
   public int contentHash(Integer value) {
      return value.hashCode();
   }

   public Integer fromData(BaseType data) {
      return data.isNumeric() ? data.asNumeric().intValue() : 0;
   }

   public BaseType toData(Integer value) {
      return new IntType(value);
   }

   public Integer createEmpty() {
      return 0;
   }

   @Override
   public boolean isStepped() {
      return true;
   }

   public Integer copy(Integer value) {
      return value;
   }

   public Integer interpolate(Keyframe<Integer> preA, Keyframe<Integer> a, Keyframe<Integer> b, Keyframe<Integer> postB, IInterp interpolation, float x) {
      if (interpolation.has(Interpolations.BEZIER)) {
         return (int)BezierUtils.get((double)a.getValue().intValue(), (double)b.getValue().intValue(), a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x);
      } else {
         return !interpolation.has(Interpolations.AUTO) && !interpolation.has(Interpolations.AUTO_CLAMPED)
            ? IKeyframeFactory.super.interpolate(preA, a, b, postB, interpolation, x)
            : (int)AutoBezier.get(
               (double)preA.getValue().intValue(),
               (double)a.getValue().intValue(),
               (double)b.getValue().intValue(),
               (double)postB.getValue().intValue(),
               preA.getTick(),
               a.getTick(),
               b.getTick(),
               postB.getTick(),
               interpolation.has(Interpolations.AUTO_CLAMPED),
               x
            );
      }
   }

   public Integer interpolate(Integer preA, Integer a, Integer b, Integer postB, IInterp interpolation, float x) {
      return (int)interpolation.interpolate(
         IInterp.context.set((double)preA.intValue(), (double)a.intValue(), (double)b.intValue(), (double)postB.intValue(), (double)x)
      );
   }

   public double getY(Integer value) {
      return (double)value.intValue();
   }

   @Override
   public Object yToValue(double y) {
      return (int)y;
   }
}
