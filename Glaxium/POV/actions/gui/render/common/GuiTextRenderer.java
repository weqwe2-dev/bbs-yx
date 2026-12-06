package Glaxium.POV.actions.gui.render.common;

import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3532;

public final class GuiTextRenderer {
   public static final class_2960 SEARCH_FIELD = class_2960.method_60654("widget/text_field");

   private GuiTextRenderer() {
   }

   public static float sampleFloat(KeyframeChannel<Float> var0, float var1, float var2) {
      if (var0 != null && !var0.isEmpty()) {
         Float var3 = var0.interpolate(var1, var2);
         return var3 == null ? var2 : var3;
      } else {
         return var2;
      }
   }

   public static int sampleInt(KeyframeChannel<Integer> var0, float var1, int var2) {
      if (var0 != null && !var0.isEmpty()) {
         Integer var3 = var0.interpolate(var1, var2);
         return var3 == null ? var2 : var3;
      } else {
         return var2;
      }
   }

   public static boolean sampleBool(KeyframeChannel<Boolean> var0, float var1, boolean var2) {
      if (var0 != null && !var0.isEmpty()) {
         Boolean var3 = var0.interpolate(var1, var2);
         return var3 == null ? var2 : var3;
      } else {
         return var2;
      }
   }

   public static String sampleString(KeyframeChannel<String> var0, float var1, String var2) {
      if (var0 != null && !var0.isEmpty()) {
         String var3 = var0.interpolate(var1, var2);
         return var3 == null ? var2 : var3;
      } else {
         return var2;
      }
   }

   public static boolean inBounds(float var0, float var1, int var2, int var3, int var4, int var5) {
      return var0 >= (float)var2 && var0 < (float)(var2 + var4) && var1 >= (float)var3 && var1 < (float)(var3 + var5);
   }

   public static boolean isSearchFocused(KeyframeChannel<Boolean> var0, float var1, String var2, boolean var3) {
      return var0 != null && !var0.isEmpty() ? Boolean.TRUE.equals(var0.interpolate(var1, false)) : var3 || var2 != null && !var2.isBlank();
   }

   public static void drawSearchField(
      Batcher2D var0, String var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, float var8, int var9, int var10
   ) {
      if (var7) {
         var0.getContext().method_52706(SEARCH_FIELD, var2, var3, var4, var5);
      }

      String var14 = var1 == null ? "" : var1;
      int var15 = var2 + (var7 ? 4 : 0);
      int var16 = var7 ? var3 + Math.max(0, (var5 - 8) / 2) : var3;
      int var17 = (int)(255.0F * var8) << 24;
      boolean var18 = var14.isBlank();
      class_327 var19 = class_310.method_1551().field_1772;
      if (var18 && !var6 && var7) {
         var0.getContext().method_25303(var19, "Search...", var15, var16, var17 | 8421504);
      } else {
         if (!var18) {
            var0.getContext().method_25303(var19, var14, var15, var16, var17 | 16777215);
         }

         int var11;
         int var12;
         boolean var13 = (var12 = class_3532.method_15340(Math.min(var9, var10), 0, var14.length()))
            != (var11 = class_3532.method_15340(Math.max(var9, var10), 0, var14.length()));
         if (var13) {
            int var21 = var15 + var19.method_1727(var14.substring(0, var12));
            int var22 = var15 + var19.method_1727(var14.substring(0, var11));
            var0.getContext().method_51739(class_1921.method_51786(), var21, var16 - 1, var22, var16 + 9, -16776961);
         } else if (var6 && class_156.method_658() / 300L % 2L == 0L) {
            int var23 = class_3532.method_15340(var9, 0, var14.length());
            int var24 = var15 + var19.method_1727(var14.substring(0, var23));
            if (var23 < var14.length()) {
               var0.getContext().method_51739(class_1921.method_51785(), var24, var16 - 1, var24 + 1, var16 + 10, var17 | 13684944);
            } else {
               var0.getContext().method_25303(var19, "_", var24, var16, var17 | 16777215);
            }
         }
      }
   }
}
