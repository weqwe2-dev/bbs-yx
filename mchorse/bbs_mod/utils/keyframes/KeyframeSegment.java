package mchorse.bbs_mod.utils.keyframes;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;

public class KeyframeSegment<T> {
   public Keyframe<T> a;
   public Keyframe<T> b;
   public Keyframe<T> preA;
   public Keyframe<T> postB;
   public Keyframe<T> nextStart;
   public float duration;
   public float offset;
   public float x;
   public float timeOffset;

   public KeyframeSegment() {
   }

   public KeyframeSegment(Keyframe<T> a, Keyframe<T> b) {
      this.fill(a, b);
   }

   public KeyframeSegment(Keyframe<T> a, Keyframe<T> b, int index) {
      this.fill(a, b, index);
   }

   public void setup(Keyframe<T> a, Keyframe<T> b, float ticks) {
      this.fill(a, b);
      this.setup(ticks);
   }

   public void fill(Keyframe<T> a, Keyframe<T> b) {
      KeyframeChannel<T> channel = (KeyframeChannel<T>)a.getParent();
      this.fill(a, b, channel.indexOf(a));
   }

   public void fill(Keyframe<T> a, Keyframe<T> b, int index) {
      this.timeOffset = 0.0F;
      this.a = a;
      this.b = b;
      this.nextStart = b;
      KeyframeChannel<T> channel = (KeyframeChannel<T>)a.getParent();
      if (index >= 0) {
         Keyframe<T> preA = channel.get(index - 1);
         Keyframe<T> postB = channel.get(index + 2);
         this.preA = preA == null ? a : preA;
         this.postB = postB == null ? b : postB;
      } else {
         this.preA = a;
         this.postB = b;
      }
   }

   public void setup(float ticks) {
      ticks -= this.timeOffset;
      float forcedDuration = this.a.getDuration();
      this.duration = forcedDuration > 0.0F ? forcedDuration : this.b.getTick() - this.a.getTick();
      this.offset = ticks - this.a.getTick();
      this.x = MathUtils.clamp(this.duration == 0.0F ? 0.0F : this.offset / this.duration, 0.0F, 1.0F);
   }

   public T createInterpolated() {
      IKeyframeFactory<T> factory = this.a.getFactory();
      if (this.isSame()) {
         return factory.copy(this.a.getValue());
      } else {
         double duration = IInterp.context.duration;
         double startTick = IInterp.context.startTick;
         IInterp.context.segment((double)this.duration, (double)this.a.getTick());

         Object var6;
         try {
            var6 = factory.copy(factory.interpolate(this.preA, this.a, this.b, this.postB, this.a.getInterpolation(), this.getInterpolationProgress()));
         } finally {
            IInterp.context.segment(duration, startTick);
         }

         return (T)var6;
      }
   }

   public float getInterpolationProgress() {
      return this.getInterpolationProgress(false);
   }

   public float getInterpolationProgress(boolean destinationInterpolation) {
      float progress = this.a.remapMotion(this.x);
      Keyframe<T> interpolationKey = destinationInterpolation ? this.b : this.a;
      if (!(this.x <= 0.0F) && !(this.x >= 1.0F) && this.a.supportsMotionShift() && isSpline(interpolationKey) && hasFullDuration(this.a, this.b)) {
         double midpoint = 0.5 + (double)this.a.getMotionShift();
         double startSlope = (1.0 - midpoint) / midpoint;
         double endSlope = midpoint / (1.0 - midpoint);
         double start = startSlope;
         double end = endSlope;
         if (this.preA.supportsMotionShift() && hasFullDuration(this.preA, this.a) && isSpline(destinationInterpolation ? this.a : this.preA)) {
            double previousMidpoint = 0.5 + (double)this.preA.getMotionShift();
            start = Math.sqrt(startSlope * previousMidpoint / (1.0 - previousMidpoint));
         }

         if (this.nextStart.supportsMotionShift()
            && hasFullDuration(this.nextStart, this.postB)
            && isSpline(destinationInterpolation ? this.postB : this.nextStart)) {
            double nextMidpoint = 0.5 + (double)this.nextStart.getMotionShift();
            end = Math.sqrt(endSlope * (1.0 - nextMidpoint) / nextMidpoint);
         }

         if (start == startSlope && end == endSlope) {
            return progress;
         } else {
            double middleSlope = 1.0 / (4.0 * midpoint * (1.0 - midpoint));
            return (double)this.x <= midpoint
               ? (float)remapHalf((double)this.x / midpoint, midpoint, start, middleSlope)
               : (float)(0.5 + remapHalf(((double)this.x - midpoint) / (1.0 - midpoint), 1.0 - midpoint, middleSlope, end));
         }
      } else {
         return progress;
      }
   }

   private static boolean isSpline(Keyframe<?> keyframe) {
      IInterp interp = keyframe.getInterpolation();
      return interp.has(Interpolations.CUBIC)
         || interp.has(Interpolations.HERMITE)
         || interp.has(Interpolations.BSPLINE)
         || interp.has(Interpolations.AUTO)
         || interp.has(Interpolations.AUTO_CLAMPED);
   }

   private static boolean hasFullDuration(Keyframe<?> start, Keyframe<?> end) {
      float gap = end.getTick() - start.getTick();
      return gap > 0.0F && (start.getDuration() <= 0.0F || start.getDuration() == gap);
   }

   private static double remapHalf(double t, double width, double start, double end) {
      double secant = 0.5 / width;
      double product = t * (1.0 - t);
      return 0.5 * (secant * t * t + start * product) / (secant + (start + end - 2.0 * secant) * product);
   }

   public boolean isSame() {
      return this.a == this.b;
   }

   public Keyframe<T> getClosest() {
      return this.x > 0.5F ? this.b : this.a;
   }
}
