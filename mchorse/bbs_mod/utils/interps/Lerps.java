package mchorse.bbs_mod.utils.interps;

public class Lerps {
   public static float lerp(float a, float b, float position) {
      return a + (b - a) * position;
   }

   public static double cubicHermite(double y0, double y1, double y2, double y3, double x) {
      double a = -0.5 * y0 + 1.5 * y1 - 1.5 * y2 + 0.5 * y3;
      double b = y0 - 2.5 * y1 + 2.0 * y2 - 0.5 * y3;
      double c = -0.5 * y0 + 0.5 * y2;
      return ((a * x + b) * x + c) * x + y1;
   }

   public static double bSpline(double p0, double p1, double p2, double p3, double t) {
      double t2 = t * t;
      double t3 = t2 * t;
      double w0 = (1.0 - 3.0 * t + 3.0 * t2 - t3) / 6.0;
      double w1 = (4.0 - 6.0 * t2 + 3.0 * t3) / 6.0;
      double w2 = (1.0 + 3.0 * t + 3.0 * t2 - 3.0 * t3) / 6.0;
      double w3 = t3 / 6.0;
      return w0 * p0 + w1 * p1 + w2 * p2 + w3 * p3;
   }

   public static float cubic(float y0, float y1, float y2, float y3, float x) {
      float a = y3 - y2 - y0 + y1;
      float b = y0 - y1 - a;
      float c = y2 - y0;
      return ((a * x + b) * x + c) * x + y1;
   }

   public static float bezierX(float x1, float x2, float t, float epsilon) {
      float x = t;
      float init = bezier(0.0F, x1, x2, 1.0F, t);
      float factor = Math.copySign(0.1F, t - init);

      while (Math.abs(t - init) > epsilon) {
         x += factor;
         init = bezier(0.0F, x1, x2, 1.0F, x);
         if (Math.copySign(factor, t - init) != factor) {
            factor *= -0.25F;
         }
      }

      return x;
   }

   public static float bezierX(float x1, float x2, float t) {
      return bezierX(x1, x2, t, 5.0E-4F);
   }

   public static float bezier(float x1, float x2, float x3, float x4, float t) {
      float t1 = lerp(x1, x2, t);
      float t2 = lerp(x2, x3, t);
      float t3 = lerp(x3, x4, t);
      float t4 = lerp(t1, t2, t);
      float t5 = lerp(t2, t3, t);
      return lerp(t4, t5, t);
   }

   public static float quadBezier(float x1, float x2, float x3, float t) {
      float t1 = lerp(x1, x2, t);
      float t2 = lerp(x2, x3, t);
      return lerp(t1, t2, t);
   }

   public static float normalizeYaw(float a, float b) {
      float diff = ((b - a) % 360.0F + 540.0F) % 360.0F - 180.0F;
      return a + diff;
   }

   public static float envelope(float x, float duration, float fades) {
      return envelope(x, 0.0F, fades, duration - fades, duration);
   }

   public static float envelope(float x, float lowIn, float lowOut, float highIn, float highOut) {
      if (x < lowIn || x > highOut) {
         return 0.0F;
      } else if (x < lowOut) {
         return (x - lowIn) / (lowOut - lowIn);
      } else {
         return x > highIn ? 1.0F - (x - highIn) / (highOut - highIn) : 1.0F;
      }
   }

   public static double lerp(double a, double b, double position) {
      return a + (b - a) * position;
   }

   public static double lerpYaw(double a, double b, double position) {
      return lerp(a, normalizeYaw(a, b), position);
   }

   public static double cubic(double y0, double y1, double y2, double y3, double x) {
      double a = y3 - y2 - y0 + y1;
      double b = y0 - y1 - a;
      double c = y2 - y0;
      return ((a * x + b) * x + c) * x + y1;
   }

   public static double bezierX(double x1, double x2, double t, double epsilon) {
      double x = t;
      double init = bezier(0.0, x1, x2, 1.0, t);
      double factor = Math.copySign(0.1F, t - init);

      while (Math.abs(t - init) > epsilon) {
         x += factor;
         init = bezier(0.0, x1, x2, 1.0, x);
         if (Math.copySign(factor, t - init) != factor) {
            factor *= -0.25;
         }
      }

      return x;
   }

   public static double bezierX(double x1, double x2, double t) {
      return bezierX(x1, x2, t, 5.0E-4F);
   }

   public static double bezier(double x1, double x2, double x3, double x4, double t) {
      double t1 = lerp(x1, x2, t);
      double t2 = lerp(x2, x3, t);
      double t3 = lerp(x3, x4, t);
      double t4 = lerp(t1, t2, t);
      double t5 = lerp(t2, t3, t);
      return lerp(t4, t5, t);
   }

   public static double quadBezier(double x1, double x2, double x3, double t) {
      double t1 = lerp(x1, x2, t);
      double t2 = lerp(x2, x3, t);
      return lerp(t1, t2, t);
   }

   public static double normalizeYaw(double a, double b) {
      double diff = ((b - a) % 360.0 + 540.0) % 360.0 - 180.0;
      return a + diff;
   }

   public static double envelope(double x, double duration, double fades) {
      return envelope(x, 0.0, fades, duration - fades, duration);
   }

   public static double envelope(double x, double lowIn, double lowOut, double highIn, double highOut) {
      if (x < lowIn || x > highOut) {
         return 0.0;
      } else if (x < lowOut) {
         return (x - lowIn) / (lowOut - lowIn);
      } else {
         return x > highIn ? 1.0 - (x - highIn) / (highOut - highIn) : 1.0;
      }
   }

   public static double bilerp(double tx, double ty, double c00, double c10, double c01, double c11) {
      double a = lerp(c00, c10, tx);
      double b = lerp(c01, c11, tx);
      return lerp(a, b, ty);
   }
}
