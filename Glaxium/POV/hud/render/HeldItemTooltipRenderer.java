package Glaxium.POV.hud.render;

import Glaxium.POV.hud.HudState;
import Glaxium.POV.integration.access.minecraft.InGameHudHeldItemPovAccess;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_5250;
import net.minecraft.class_7172;
import net.minecraft.class_9334;

public final class HeldItemTooltipRenderer {
   private HeldItemTooltipRenderer() {
   }

   public static void renderPlayback(Batcher2D var0, ReplayKeyframes var1, HudState var2, float var3, int var4, int var5) {
      if (var2 != null && var1 != null && var2.visible) {
         int var6 = class_3532.method_15340(var2.selectedSlot, 0, 8);
         class_1799 var7 = var2.items[var6];
         int var8 = remainingFade(var1, var3, var7);
         render(var0, var7, var8, var2.statusBarsVisible, var2.layout, var4, var5);
      }
   }

   public static void renderLive(Batcher2D var0, HudState var1, int var2, int var3) {
      if (var1 != null && var1.visible) {
         class_310 var4 = class_310.method_1551();
         if (var4.field_1705 instanceof InGameHudHeldItemPovAccess var6) {
            class_1799 var7 = var6.bbsPov$getHeldItemTooltipStack();
            if (var7 == null || var7.method_7960()) {
               int var8 = class_3532.method_15340(var1.selectedSlot, 0, 8);
               var7 = var1.items[var8];
            }

            render(var0, var7, var6.bbsPov$getHeldItemTooltipFade(), var1.statusBarsVisible, var1.layout, var2, var3);
         }
      }
   }

   public static void render(Batcher2D var0, class_1799 var1, int var2, boolean var3, Transform var4, int var5, int var6) {
      if (var2 > 0 && var1 != null && !var1.method_7960()) {
         class_5250 var8 = class_2561.method_43473().method_10852(var1.method_7964()).method_27692(var1.method_7932().method_58413());
         if (var1.method_57826(class_9334.field_49631)) {
            var8 = var8.method_27692(class_124.field_1056);
         }

         class_310 var9 = class_310.method_1551();
         class_327 var10 = var9.field_1772;
         int var11 = var10.method_27525(var8);
         float var12 = var4 == null ? 0.0F : var4.translate.x * 2.0F;
         float var13 = var4 == null ? 0.0F : var4.translate.y * 2.0F;
         int var14 = (var5 - var11) / 2 + Math.round(var12);
         int var15 = var6 - 59 - Math.round(var13);
         if (!var3) {
            var15 += 14;
         }

         int var7;
         if ((var7 = (int)((float)var2 * 256.0F / 10.0F)) > 255) {
            var7 = 255;
         }

         if (var7 > 0) {
            class_332 var16 = var0.getContext();
            var0.flush();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int var17 = var9.field_1690.method_19344(0);
            var16.method_25294(var14 - 2, var15 - 2, var14 + var11 + 2, var15 + 9 + 2, var17);
            var16.method_27535(var10, var8, var14, var15, 16777215 + (var7 << 24));
            var16.method_51452();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            var0.flush();
         }
      }
   }

   private static int remainingFade(ReplayKeyframes var0, float var1, class_1799 var2) {
      if (var2 != null && !var2.method_7960()) {
         double var3 = 1.0;
         class_7172 var5 = class_310.method_1551().field_1690.method_48191();
         if (var5 != null && var5.method_41753() != null) {
            var3 = (Double)var5.method_41753();
         }

         int var6 = Math.max(1, (int)(40.0 * var3));

         for (int var7 = 1; var7 <= var6 + 1; var7++) {
            float var8 = var1 - (float)var7;
            if (var8 < 0.0F) {
               return 0;
            }

            int var9 = class_3532.method_15340(var0.getSelectedSlot(var8), 0, 8);
            class_1799 var10 = var0.hotbar.get(var9).interpolate(var8, class_1799.field_8037);
            if (!sameHeldName(var10, var2)) {
               return Math.max(0, var6 - var7 + 1);
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   private static boolean sameHeldName(class_1799 var0, class_1799 var1) {
      boolean var3 = var0 == null || var0.method_7960();
      boolean var2 = var1 == null || var1.method_7960();
      return !var3 && !var2 ? var0.method_31574(var1.method_7909()) && var0.method_7964().equals(var1.method_7964()) : var3 && var2;
   }
}
