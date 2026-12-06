package mchorse.bbs_mod.utils.colors;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.interps.Lerps;

public class Colors {
   public static final int RGB = 16777215;
   public static final int A100 = -16777216;
   public static final int A90 = -301989888;
   public static final int A75 = -1157627904;
   public static final int A50 = -2013265920;
   public static final int A25 = 1140850688;
   public static final int A12 = 570425344;
   public static final int A6 = 285212672;
   public static final int WHITE = -1;
   public static final int LIGHTEST_GRAY = -3355444;
   public static final int LIGHTER_GRAY = -5592406;
   public static final int GRAY = -7829368;
   public static final int DARKER_GRAY = -12303292;
   public static final int DARK_GRAY = 6776679;
   public static final int DARKEST_GRAY = -14540254;
   public static final int RED = 16728153;
   public static final int GREEN = 5888320;
   public static final int BLUE = 4223999;
   public static final int PLANE_XZ = -2539303;
   public static final int PLANE_XY = -12540199;
   public static final int PLANE_ZY = -2500288;
   public static final int YELLOW = 16777011;
   public static final int CYAN = 3407871;
   public static final int MAGENTA = 16738047;
   public static final int DEEP_PINK = 16716947;
   public static final int PINK = 16752033;
   public static final int ORANGE = 16746530;
   public static final int CONTROL_BAR = -15461353;
   public static final int ACTIVE = 35071;
   public static final int POSITIVE = 5888320;
   public static final int NEGATIVE = 16728153;
   public static final int INACTIVE = 16759552;
   public static final int HIGHLIGHT = 14540287;
   public static final int CURSOR = -11012822;
   public static final Color COLOR = new Color();

   public static int opaque(int color) {
      return 0xFF000000 | color & 16777215;
   }

   public static int mulRGB(int color, float factor) {
      COLOR.set(color);
      COLOR.r *= factor;
      COLOR.g *= factor;
      COLOR.b *= factor;
      return COLOR.getARGBColor();
   }

   public static int lerp(int a, int b, float x) {
      x = MathUtils.clamp(x, 0.0F, 1.0F);
      Color aColor = new Color().set(a);
      Color bColor = new Color().set(b);
      return COLOR.set(
            Lerps.lerp(aColor.r, bColor.r, x), Lerps.lerp(aColor.g, bColor.g, x), Lerps.lerp(aColor.b, bColor.b, x), Lerps.lerp(aColor.a, bColor.a, x)
         )
         .getARGBColor();
   }

   public static float getA(int color) {
      return (float)(color >> 24 & 0xFF) / 255.0F;
   }

   public static float getR(int color) {
      return (float)(color >> 16 & 0xFF) / 255.0F;
   }

   public static float getG(int color) {
      return (float)(color >> 8 & 0xFF) / 255.0F;
   }

   public static float getB(int color) {
      return (float)(color & 0xFF) / 255.0F;
   }

   public static int setA(int color, float alpha) {
      COLOR.set(color);
      COLOR.a = alpha;
      return COLOR.getARGBColor();
   }

   public static int mulA(int color, float factor) {
      COLOR.set(color);
      COLOR.a *= factor;
      return COLOR.getARGBColor();
   }

   public static int a(float alpha) {
      return setA(0, alpha);
   }

   public static void interpolate(Color target, int a, int b, float x) {
      interpolate(target, a, b, x, true);
   }

   public static void interpolate(Color target, int a, int b, float x, boolean alpha) {
      target.set(a, alpha);
      COLOR.set(b, alpha);
      target.r = Lerps.lerp(target.r, COLOR.r, x);
      target.g = Lerps.lerp(target.g, COLOR.g, x);
      target.b = Lerps.lerp(target.b, COLOR.b, x);
      if (alpha) {
         target.a = Lerps.lerp(target.a, COLOR.a, x);
      }
   }

   public static int parse(String color) {
      return parse(color, 0);
   }

   public static int parse(String color, int orDefault) {
      try {
         return parseWithException(color);
      } catch (Exception var3) {
         return orDefault;
      }
   }

   public static int parseWithException(String color) throws Exception {
      if (color.startsWith("#")) {
         color = color.substring(1);
      }

      if (color.length() != 6 && color.length() != 8) {
         throw new Exception("Given color \"" + color + "\" can't be parsed!");
      } else {
         return StringUtils.parseHex(color);
      }
   }

   public static int randomBright() {
      return HSVtoRGB((float)Math.random(), 0.75F, 1.0F).getRGBColor();
   }

   public static Color HSVtoRGB(float h, float s, float v) {
      return HSVtoRGB(new Color(), h, s, v);
   }

   public static Color HSVtoRGB(Color color, float h, float s, float v) {
      h *= 360.0F;
      h %= 360.0F;
      float c = v * s;
      float x = c * (1.0F - Math.abs(h / 60.0F % 2.0F - 1.0F));
      float m = v - c;
      if (h >= 0.0F && h < 60.0F) {
         color.set(c, x, 0.0F);
      } else if (h >= 60.0F && h < 120.0F) {
         color.set(x, c, 0.0F);
      } else if (h >= 120.0F && h < 180.0F) {
         color.set(0.0F, c, x);
      } else if (h >= 180.0F && h < 240.0F) {
         color.set(0.0F, x, c);
      } else if (h >= 240.0F && h < 300.0F) {
         color.set(x, 0.0F, c);
      } else {
         color.set(c, 0.0F, x);
      }

      color.r += m;
      color.g += m;
      color.b += m;
      return color;
   }

   public static Color RGBtoHSV(float r, float g, float b) {
      return RGBtoHSV(new Color(), r, g, b);
   }

   public static Color RGBtoHSV(Color color, float r, float g, float b) {
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float delta = max - min;
      if (delta == 0.0F) {
         color.r = 0.0F;
      } else if (max == r) {
         color.r = 60.0F * ((g - b) / delta % 6.0F);
      } else if (max == g) {
         color.r = 60.0F * ((b - r) / delta + 2.0F);
      } else if (max == b) {
         color.r = 60.0F * ((r - g) / delta + 4.0F);
      }

      color.r /= 360.0F;
      if (color.r < 0.0F) {
         color.r++;
      }

      color.g = max == 0.0F ? 0.0F : delta / max;
      color.b = max;
      return color;
   }
}
