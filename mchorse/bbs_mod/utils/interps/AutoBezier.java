package mchorse.bbs_mod.utils.interps;

import mchorse.bbs_mod.utils.MathUtils;

public class AutoBezier {
   private static final double NORM = 2.5614;

   public static double get(double preA, double a, double b, double postB, float preATick, float aTick, float bTick, float postBTick, boolean clamped, float x) {
      if (x <= 0.0F) {
         return a;
      } else if (x >= 1.0F) {
         return b;
      } else {
         double w = (double)(bTick - aTick);
         double h = b - a;
         if (h == 0.0) {
            h = 1.0E-5;
         }

         double[] ah = new double[4];
         double[] bh = new double[4];
         handles((double)preATick, preA, (double)aTick, a, (double)bTick, b, preATick != aTick, true, clamped, ah);
         handles((double)aTick, a, (double)bTick, b, (double)postBTick, postB, true, postBTick != bTick, clamped, bh);
         double x1 = MathUtils.clamp((ah[2] - (double)aTick) / w, 0.0, 1.0);
         double y1 = (ah[3] - a) / h;
         double x2 = MathUtils.clamp((bh[0] - (double)aTick) / w, 0.0, 1.0);
         double y2 = (bh[1] - a) / h;
         return Lerps.bezier(0.0, y1, y2, 1.0, Lerps.bezierX(x1, x2, (double)x)) * h + a;
      }
   }

   public static void handles(
      double prevT, double prevV, double curT, double curV, double nextT, double nextV, boolean hasPrev, boolean hasNext, boolean clamped, double[] out
   ) {
      if (!hasPrev) {
         prevT = 2.0 * curT - nextT;
         prevV = 2.0 * curV - nextV;
      }

      if (!hasNext) {
         nextT = 2.0 * curT - prevT;
         nextV = 2.0 * curV - prevV;
      }

      double dax = curT - prevT;
      double day = curV - prevV;
      double dbx = nextT - curT;
      double dby = nextV - curV;
      double lenA = dax == 0.0 ? 1.0 : dax;
      double lenB = dbx == 0.0 ? 1.0 : dbx;
      double tx = dbx / lenB + dax / lenA;
      double ty = dby / lenB + day / lenA;
      double len = tx * 2.5614;
      out[0] = out[2] = curT;
      out[1] = out[3] = curV;
      if (len != 0.0) {
         lenA = Math.min(lenA, 5.0 * lenB);
         lenB = Math.min(lenB, 5.0 * lenA);
         double la = lenA / len;
         double lb = lenB / len;
         out[0] = curT - tx * la;
         out[1] = curV - ty * la;
         out[2] = curT + tx * lb;
         out[3] = curV + ty * lb;
         if (clamped && hasPrev && hasNext) {
            double yd1 = prevV - curV;
            double yd2 = nextV - curV;
            if ((!(yd1 <= 0.0) || !(yd2 <= 0.0)) && (!(yd1 >= 0.0) || !(yd2 >= 0.0))) {
               boolean leftviolate = false;
               boolean rightviolate = false;
               if (yd1 <= 0.0 ? prevV > out[1] : prevV < out[1]) {
                  out[1] = prevV;
                  leftviolate = true;
               }

               if (yd1 <= 0.0 ? nextV < out[3] : nextV > out[3]) {
                  out[3] = nextV;
                  rightviolate = true;
               }

               if (leftviolate) {
                  out[3] = curV + (curV - out[1]) / (out[0] - curT) * (curT - out[2]);
               } else if (rightviolate) {
                  out[1] = curV + (curV - out[3]) / (curT - out[2]) * (out[0] - curT);
               }
            } else {
               out[1] = curV;
               out[3] = curV;
            }
         }
      }
   }
}
