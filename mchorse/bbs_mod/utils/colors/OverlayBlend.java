package mchorse.bbs_mod.utils.colors;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.Lerps;

public class OverlayBlend {
   public static void stack(Color base, Color top) {
      float k1 = MathUtils.clamp(base.a, 0.0F, 1.0F);
      float k2 = MathUtils.clamp(top.a, 0.0F, 1.0F);
      float k = 1.0F - (1.0F - k1) * (1.0F - k2);
      if (k <= 0.0F) {
         base.a = 0.0F;
      } else {
         base.r = (base.r * k1 * (1.0F - k2) + top.r * k2) / k;
         base.g = (base.g * k1 * (1.0F - k2) + top.g * k2) / k;
         base.b = (base.b * k1 * (1.0F - k2) + top.b * k2) / k;
         base.a = k;
      }
   }

   public static boolean isActive(Color overlay) {
      return overlay != null && overlay.a > 0.0F;
   }

   public static void apply(Color color, Color overlay) {
      if (isActive(overlay)) {
         float k = MathUtils.clamp(overlay.a, 0.0F, 1.0F);
         color.r = Lerps.lerp(color.r, overlay.r, k);
         color.g = Lerps.lerp(color.g, overlay.g, k);
         color.b = Lerps.lerp(color.b, overlay.b, k);
      }
   }

   public static int toTexturePixel(Color overlay) {
      if (!isActive(overlay)) {
         return 0;
      } else {
         Color pixel = new Color(overlay.r, overlay.g, overlay.b, 1.0F - MathUtils.clamp(overlay.a, 0.0F, 1.0F));
         return pixel.getARGBColor();
      }
   }
}
