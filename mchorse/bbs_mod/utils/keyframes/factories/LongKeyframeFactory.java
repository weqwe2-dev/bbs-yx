package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.LongType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.BezierUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class LongKeyframeFactory implements IKeyframeFactory<Long> {
   public int contentHash(Long value) {
      return value.hashCode();
   }

   public Long fromData(BaseType data) {
      return data.isNumeric() ? data.asNumeric().longValue() : 0L;
   }

   public BaseType toData(Long value) {
      return new LongType(value);
   }

   public Long createEmpty() {
      return 0L;
   }

   public Long copy(Long value) {
      return value;
   }

   public Long interpolate(Keyframe<Long> preA, Keyframe<Long> a, Keyframe<Long> b, Keyframe<Long> postB, IInterp interpolation, float x) {
      if (interpolation.has(Interpolations.BEZIER)) {
         return (long)BezierUtils.get((double)a.getValue().longValue(), (double)b.getValue().longValue(), a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x);
      } else {
         return !interpolation.has(Interpolations.AUTO) && !interpolation.has(Interpolations.AUTO_CLAMPED)
            ? IKeyframeFactory.super.interpolate(preA, a, b, postB, interpolation, x)
            : (long)AutoBezier.get(
               (double)preA.getValue().longValue(),
               (double)a.getValue().longValue(),
               (double)b.getValue().longValue(),
               (double)postB.getValue().longValue(),
               preA.getTick(),
               a.getTick(),
               b.getTick(),
               postB.getTick(),
               interpolation.has(Interpolations.AUTO_CLAMPED),
               x
            );
      }
   }

   public Long interpolate(Long preA, Long a, Long b, Long postB, IInterp interpolation, float x) {
      return (long)interpolation.interpolate(
         IInterp.context.set((double)preA.longValue(), (double)a.longValue(), (double)b.longValue(), (double)postB.longValue(), (double)x)
      );
   }

   public double getY(Long value) {
      return (double)value.longValue();
   }

   @Override
   public Object yToValue(double y) {
      return (long)y;
   }
}
