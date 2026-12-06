package Glaxium.POV.actions.bossbar.render;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.bossbar.BossBarLooks;
import Glaxium.POV.actions.clip.BossBarPovActionClip;
import Glaxium.POV.integration.access.minecraft.BossBarHudPovAccess;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_345;
import net.minecraft.class_3532;
import net.minecraft.class_5250;

public final class BossBarActionRenderer {
   private static final int WIDTH = 182;
   private static final int HEIGHT = 5;
   private static final int BAR_Y = 12;

   private BossBarActionRenderer() {
   }

   public static void render(Batcher2D var0, RecordedPovActions var1, float var2, int var3, int var4) {
      if (var1 != null) {
         List var5 = var1.getActiveBossBars(var2);
         if (!var5.isEmpty()) {
            int var6 = PovActionType.BOSS_BARS.seedLayer();
            byte var7 = 9;

            for (int var8 = 0; var8 < Math.min(var7, var5.size()); var8++) {
               BossBarPovActionClip var9 = (BossBarPovActionClip)var5.get(var8);
               float var10 = var9.getLocalTick(var2);
               int var11 = Math.max(0, Math.min(8, var9.layer.get() - var6));
               if (var11 < 0 || var11 >= var7) {
                  var11 = var8;
               }

               int var12 = 12 + var11 * 19;
               renderBar(
                  var0,
                  var9.name.interpolate(var10, "Ender Dragon"),
                  var9.percent.interpolate(var10, 1.0F),
                  var9.color.interpolate(var10, "pink"),
                  var9.style.interpolate(var10, "progress"),
                  var3,
                  var12
               );
            }
         }
      }
   }

   public static void renderLive(Batcher2D var0, int var1, int var2) {
      class_310 var4 = class_310.method_1551();
      if ((var4.field_1705 == null ? null : var4.field_1705.method_1740()) instanceof BossBarHudPovAccess var6) {
         Map var7 = var6.bbsPov$getBossBars();
         if (var7 != null && !var7.isEmpty()) {
            int var8 = 0;

            for (class_345 var10 : var7.values()) {
               if (var10 != null) {
                  int var11 = 12 + var8 * 19;
                  renderBar(
                     var0,
                     var10.method_5414().getString(),
                     var10.method_5412(),
                     BossBarLooks.colorId(var10.method_5420()),
                     BossBarLooks.styleId(var10.method_5415()),
                     var1,
                     var11
                  );
                  if (++var8 < 9) {
                     continue;
                  }
                  break;
               }
            }
         }
      }
   }

   private static void renderBar(Batcher2D var0, String var1, float var2, String var3, String var4, int var5, int var6) {
      int var7 = var5 / 2 - 91;
      int var8 = class_3532.method_53063(class_3532.method_15363(var2, 0.0F, 1.0F), 0, 182);
      class_332 var9 = var0.getContext();
      var0.flush();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      var9.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      drawSprite(var9, BossBarLooks.background(var3), var7, var6, 182);
      drawNotched(var9, BossBarLooks.notchedBackground(var4), var7, var6, 182);
      if (var8 > 0) {
         drawSprite(var9, BossBarLooks.progress(var3), var7, var6, var8);
         drawNotched(var9, BossBarLooks.notchedProgress(var4), var7, var6, var8);
      }

      class_327 var10 = class_310.method_1551().field_1772;
      class_5250 var11 = class_2561.method_43470(var1 == null ? "" : var1);
      int var12 = var5 / 2 - var10.method_27525(var11) / 2;
      var9.method_27535(var10, var11, var12, var6 - 9, 16777215);
      var9.method_51452();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      var0.flush();
   }

   private static void drawNotched(class_332 var0, class_2960 var1, int var2, int var3, int var4) {
      if (var1 != null) {
         RenderSystem.enableBlend();
         drawSprite(var0, var1, var2, var3, var4);
         RenderSystem.disableBlend();
      }
   }

   private static void drawSprite(class_332 var0, class_2960 var1, int var2, int var3, int var4) {
      var0.method_52708(var1, 182, 5, 0, 0, var2, var3, var4, 5);
   }
}
