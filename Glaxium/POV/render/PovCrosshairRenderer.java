package Glaxium.POV.render;

import Glaxium.POV.hud.render.AttackIndicatorRenderer;
import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class PovCrosshairRenderer {
   private static final class_2960 CROSSHAIR_TEXTURE = class_2960.method_60654("hud/crosshair");
   private static final class_2960 ATTACK_BACKGROUND = class_2960.method_60654("hud/crosshair_attack_indicator_background");
   private static final class_2960 ATTACK_PROGRESS = class_2960.method_60654("hud/crosshair_attack_indicator_progress");

   private PovCrosshairRenderer() {
   }

   public static void render(Batcher2D var0, int var1, int var2) {
      render(var0, var1, var2, 1.0F);
   }

   public static void render(Batcher2D var0, int var1, int var2, float var3) {
      class_332 var4 = var0.getContext();
      var0.flush();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.blendFuncSeparate(class_4535.ONE_MINUS_DST_COLOR, class_4534.ONE_MINUS_SRC_COLOR, class_4535.ZERO, class_4534.ONE);
      var4.method_52706(CROSSHAIR_TEXTURE, (var1 - 15) / 2, (var2 - 15) / 2, 15, 15);
      if (AttackIndicatorRenderer.shouldDraw() && var3 >= 0.0F && var3 < 1.0F) {
         int var5 = var1 / 2 - 8;
         int var6 = var2 / 2 - 7 + 16;
         int var7 = (int)(var3 * 17.0F);
         var4.method_52706(ATTACK_BACKGROUND, var5, var6, 16, 4);
         var4.method_52708(ATTACK_PROGRESS, 16, 4, 0, 0, var5, var6, var7, 4);
      }

      var4.method_51452();
      RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ZERO, class_4534.ONE);
   }
}
