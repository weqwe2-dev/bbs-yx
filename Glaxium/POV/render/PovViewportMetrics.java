package Glaxium.POV.render;

import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.dashboard.panels.UIDashboardPanel;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIScreen;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

public final class PovViewportMetrics {
   private PovViewportMetrics() {
   }

   public static int getRealWindowWidth() {
      class_310 var0 = class_310.method_1551();
      long var1 = var0.method_22683().method_4490();
      int[] var3 = new int[1];
      int[] var4 = new int[1];
      GLFW.glfwGetFramebufferSize(var1, var3, var4);
      return var3[0] > 0 ? var3[0] : var0.method_22683().method_4480();
   }

   public static int getRealWindowHeight() {
      class_310 var0 = class_310.method_1551();
      long var1 = var0.method_22683().method_4490();
      int[] var3 = new int[1];
      int[] var4 = new int[1];
      GLFW.glfwGetFramebufferSize(var1, var3, var4);
      return var4[0] > 0 ? var4[0] : var0.method_22683().method_4507();
   }

   public static int getMinecraftGuiScale() {
      class_310 var1 = class_310.method_1551();
      int var2 = (Integer)var1.field_1690.method_42474().method_41753();
      boolean var3 = var1.method_1573();
      if (var2 > 0) {
         int var6 = var2;
         if (var3 && var2 % 2 != 0) {
            var6 = var2 + 1;
         }

         return Math.max(1, var6);
      } else {
         int var4 = getRealWindowWidth();
         int var5 = getRealWindowHeight();
         int var0 = 1;

         while (var0 < var4 && var0 < var5 && var4 / (var0 + 1) >= 320 && var5 / (var0 + 1) >= 240) {
            var0++;
         }

         if (var3 && var0 % 2 != 0) {
            var0++;
         }

         return Math.max(1, var0);
      }
   }

   public static int getFilmGuiScale() {
      if (!BBSRendering.isCustomSize()) {
         return getMinecraftGuiScale();
      } else {
         int var1 = BBSRendering.getVideoWidth();
         int var2 = BBSRendering.getVideoHeight();
         if (var1 > 0 && var2 > 0) {
            class_310 var3 = class_310.method_1551();
            int var4 = (Integer)var3.field_1690.method_42474().method_41753();
            boolean var5 = var3.method_1573();
            if (var4 > 0) {
               int var6 = getRealWindowHeight();
               if (var6 > 0 && var2 != var6) {
                  double var10 = (double)var2 / (double)var6;
                  int var9 = (int)Math.round((double)var4 * var10);
                  if (var5 && var9 % 2 != 0) {
                     var9++;
                  }

                  return Math.max(1, var9);
               } else {
                  int var7 = var4;
                  if (var5 && var4 % 2 != 0) {
                     var7 = var4 + 1;
                  }

                  return Math.max(1, var7);
               }
            } else {
               int var0 = 1;

               while (var0 < var1 && var0 < var2 && var1 / (var0 + 1) >= 320 && var2 / (var0 + 1) >= 240) {
                  var0++;
               }

               if (var5 && var0 % 2 != 0) {
                  var0++;
               }

               return Math.max(1, var0);
            }
         } else {
            return getMinecraftGuiScale();
         }
      }
   }

   public static int getFilmScaledWidth() {
      if (!BBSRendering.isCustomSize()) {
         return getMinecraftScaledWidth();
      } else {
         int var0 = BBSRendering.getVideoWidth();
         int var1 = BBSRendering.getVideoHeight();
         if (var0 > 0 && var1 > 0) {
            int var2 = getFilmGuiScale();
            return Math.max(1, (int)Math.ceil((double)var0 / (double)var2));
         } else {
            return getMinecraftScaledWidth();
         }
      }
   }

   public static int getFilmScaledHeight() {
      if (!BBSRendering.isCustomSize()) {
         return getMinecraftScaledHeight();
      } else {
         int var0 = BBSRendering.getVideoWidth();
         int var1 = BBSRendering.getVideoHeight();
         if (var0 > 0 && var1 > 0) {
            int var2 = getFilmGuiScale();
            return Math.max(1, (int)Math.ceil((double)var1 / (double)var2));
         } else {
            return getMinecraftScaledHeight();
         }
      }
   }

   public static int getMinecraftScaledWidth() {
      return class_310.method_1551().method_22683().method_4486();
   }

   public static int getMinecraftScaledHeight() {
      return class_310.method_1551().method_22683().method_4502();
   }

   public static UIFilmPanel resolveFilmPanel() {
      if (UIScreen.getCurrentMenu() instanceof UIDashboard var1) {
         UIDashboardPanel var2 = var1.getPanels().panel;
         if (var2 instanceof UIFilmPanel) {
            return (UIFilmPanel)var2;
         }
      }

      return null;
   }
}
