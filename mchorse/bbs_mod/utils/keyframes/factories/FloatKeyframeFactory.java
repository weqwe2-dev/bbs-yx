package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.FloatType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.BezierUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class FloatKeyframeFactory implements IKeyframeFactory<Float> {
   public int contentHash(Float value) {
      return value.hashCode();
   }

   public Float fromData(BaseType data) {
      return data.isNumeric() ? data.asNumeric().floatValue() : 0.0F;
   }

   public BaseType toData(Float value) {
      return new FloatType(value);
   }

   public Float createEmpty() {
      return 0.0F;
   }

   public Float copy(Float value) {
      return value;
   }

   public Float interpolate(Keyframe<Float> preA, Keyframe<Float> a, Keyframe<Float> b, Keyframe<Float> postB, IInterp interpolation, float x) {
      if (interpolation.has(Interpolations.BEZIER)) {
         return (float)BezierUtils.get(
            (double)a.getValue().floatValue(), (double)b.getValue().floatValue(), a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x
         );
      } else {
         return !interpolation.has(Interpolations.AUTO) && !interpolation.has(Interpolations.AUTO_CLAMPED)
            ? IKeyframeFactory.super.interpolate(preA, a, b, postB, interpolation, x)
            : (float)AutoBezier.get(
               (double)preA.getValue().floatValue(),
               (double)a.getValue().floatValue(),
               (double)b.getValue().floatValue(),
               (double)postB.getValue().floatValue(),
               preA.getTick(),
               a.getTick(),
               b.getTick(),
               postB.getTick(),
               interpolation.has(Interpolations.AUTO_CLAMPED),
               x
            );
      }
   }

   public Float interpolate(Float preA, Float a, Float b, Float postB, IInterp interpolation, float x) {
      return (float)interpolation.interpolate(
         IInterp.context.set((double)preA.floatValue(), (double)a.floatValue(), (double)b.floatValue(), (double)postB.floatValue(), (double)x)
      );
   }

   public double getY(Float value) {
      return (double)value.floatValue();
   }

   @Override
   public Object yToValue(double y) {
      return (float)y;
   }
}
