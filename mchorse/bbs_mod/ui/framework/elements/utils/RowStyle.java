package mchorse.bbs_mod.ui.framework.elements.utils;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RowStyle {
   public static final int STRIPE = 2;
   private static final float HEADER_NEAR = 0.2F;
   private static final float HEADER_FAR = 0.04F;
   private static final float HOVER_NEAR = 0.22F;
   private static final float HOVER_FAR = 0.03F;
   private static final float PICK_NEAR = 0.5F;
   private static final float PICK_HOVER_NEAR = 0.62F;
   private static final float PICK_FAR = 0.08F;
   private static final float CARRIED_NEAR = 0.3F;
   private static final float CARRIED_FAR = 0.05F;
   private static final float DROP_NEAR = 0.35F;
   private static final float DROP_FAR = 0.05F;
   private static final int SWATCH = 24;
   private static final float SWATCH_NEAR = 0.25F;
   private static final float REST_TEXT = 0.85F;

   public static int textColor(boolean lit) {
      return lit ? -1 : Colors.setA(-1, 0.85F);
   }

   public static int textColor(boolean lit, int color) {
      return lit ? 0xFF000000 | color : Colors.mulA(0xFF000000 | color, 0.85F);
   }

   public static int iconColor(boolean lit) {
      return textColor(lit);
   }

   public static void row(Batcher2D batcher, int x, int y, int w, int h, int color, boolean header, boolean hover, boolean picked) {
      if (header) {
         wash(batcher, x, y, w, h, tint(color), 0.2F, 0.04F);
      }

      if (picked) {
         wash(batcher, x, y, w, h, accent(), hover ? 0.62F : 0.5F, 0.08F);
      } else if (hover) {
         wash(batcher, x, y, w, h, tint(color), 0.22F, 0.03F);
      }

      int bar = color != 0 ? color : (picked ? accent() : 0);
      if (bar != 0) {
         bar(batcher, x, y, h, bar);
      }
   }

   public static void carried(Batcher2D batcher, int x, int y, int w, int h) {
      wash(batcher, x, y, w, h, accent(), 0.3F, 0.05F);
   }

   public static void hover(Batcher2D batcher, int x, int y, int w, int h, int color) {
      wash(batcher, x, y, w, h, tint(color), 0.22F, 0.03F);
   }

   public static void swatch(Batcher2D batcher, int x, int y, int h, int color) {
      wash(batcher, x, y, 24, h, color, 0.25F, 0.0F);
      bar(batcher, x, y, h, color);
   }

   public static void cellWash(Batcher2D batcher, int x, int y, int w, int h, boolean hover, boolean lit) {
      if (lit) {
         washUp(batcher, x, y, w, h, accent(), hover ? 0.62F : 0.5F, 0.08F);
      } else if (hover) {
         washUp(batcher, x, y, w, h, accent(), 0.22F, 0.03F);
      }
   }

   public static void cellBar(Batcher2D batcher, int x, int y, int w, int h) {
      batcher.box((float)x, (float)(y + h - 2), (float)(x + w), (float)(y + h), 0xFF000000 | accent());
   }

   public static void dropTarget(Batcher2D batcher, int x, int y, int w, int h) {
      int accent = accent();
      wash(batcher, x, y, w, h, accent, 0.35F, 0.05F);
      bar(batcher, x, y, h, accent);
   }

   private static void bar(Batcher2D batcher, int x, int y, int h, int color) {
      batcher.box((float)x, (float)y, (float)(x + 2), (float)(y + h), 0xFF000000 | color);
   }

   private static void wash(Batcher2D batcher, int x, int y, int w, int h, int color, float near, float far) {
      batcher.gradientHBox((float)x, (float)y, (float)(x + w), (float)(y + h), Colors.setA(color, near), Colors.setA(color, far));
   }

   private static void washUp(Batcher2D batcher, int x, int y, int w, int h, int color, float near, float far) {
      batcher.gradientVBox((float)x, (float)y, (float)(x + w), (float)(y + h), Colors.setA(color, far), Colors.setA(color, near));
   }

   private static int tint(int color) {
      return color == 0 ? accent() : color;
   }

   private static int accent() {
      return BBSSettings.primaryColor.get() & 16777215;
   }
}
