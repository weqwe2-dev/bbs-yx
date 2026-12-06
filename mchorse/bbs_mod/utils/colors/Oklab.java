package mchorse.bbs_mod.utils.colors;

public class Oklab {
   public float l;
   public float a;
   public float b;
   private static final int GAMUT_STEPS = 12;
   private static final double GAMUT_EPSILON = 1.0E-6;
   private final double[] linear = new double[3];

   public Oklab set(int color) {
      double r = toLinear(color >> 16 & 0xFF);
      double g = toLinear(color >> 8 & 0xFF);
      double b = toLinear(color & 0xFF);
      double longW = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
      double mediumW = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
      double shortW = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
      this.l = (float)(0.2104542553 * longW + 0.793617785 * mediumW - 0.0040720468 * shortW);
      this.a = (float)(1.9779984951 * longW - 2.428592205 * mediumW + 0.4505937099 * shortW);
      this.b = (float)(0.0259040371 * longW + 0.7827717662 * mediumW - 0.808675766 * shortW);
      return this;
   }

   public int toRGB() {
      return this.toRGB(this.l);
   }

   public int toRGB(float lightness) {
      float chroma = 1.0F;
      this.toLinearSRGB(lightness, this.a, this.b);
      if (!this.inGamut()) {
         float low = 0.0F;
         float high = 1.0F;

         for (int i = 0; i < 12; i++) {
            float middle = (low + high) / 2.0F;
            this.toLinearSRGB(lightness, this.a * middle, this.b * middle);
            if (this.inGamut()) {
               low = middle;
            } else {
               high = middle;
            }
         }

         this.toLinearSRGB(lightness, this.a * low, this.b * low);
      }

      return 0xFF000000 | toByte(this.linear[0]) << 16 | toByte(this.linear[1]) << 8 | toByte(this.linear[2]);
   }

   private void toLinearSRGB(float l, float a, float b) {
      double longW = (double)l + 0.3963377774 * (double)a + 0.2158037573 * (double)b;
      double mediumW = (double)l - 0.1055613458 * (double)a - 0.0638541728 * (double)b;
      double shortW = (double)l - 0.0894841775 * (double)a - 1.291485548 * (double)b;
      longW = longW * longW * longW;
      mediumW = mediumW * mediumW * mediumW;
      shortW = shortW * shortW * shortW;
      this.linear[0] = 4.0767416621 * longW - 3.3077115913 * mediumW + 0.2309699292 * shortW;
      this.linear[1] = -1.2684380046 * longW + 2.6097574011 * mediumW - 0.3413193965 * shortW;
      this.linear[2] = -0.0041960863 * longW - 0.7034186147 * mediumW + 1.707614701 * shortW;
   }

   private boolean inGamut() {
      for (double channel : this.linear) {
         if (channel < -1.0E-6 || channel > 1.000001) {
            return false;
         }
      }

      return true;
   }

   private static double toLinear(int channel) {
      double value = (double)channel / 255.0;
      return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
   }

   private static int toByte(double linear) {
      double value = linear <= 0.0 ? 0.0 : (linear >= 1.0 ? 1.0 : linear);
      value = value <= 0.0031308 ? value * 12.92 : 1.055 * Math.pow(value, 0.4166666666666667) - 0.055;
      return (int)Math.round(value * 255.0);
   }
}
