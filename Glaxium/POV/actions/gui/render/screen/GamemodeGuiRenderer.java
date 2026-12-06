package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_5250;

public final class GamemodeGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final GamemodeGuiRenderer INSTANCE = new GamemodeGuiRenderer();
   private static final class_2960 GAMEMODE_SLOT_TEXTURE = class_2960.method_60654("gamemode_switcher/slot");
   private static final class_2960 GAMEMODE_SELECTION_TEXTURE = class_2960.method_60654("gamemode_switcher/selection");
   private static final class_1799 GRASS_BLOCK_STACK = new class_1799(class_1802.field_8270);
   private static final class_1799 IRON_SWORD_STACK = new class_1799(class_1802.field_8371);
   private static final class_1799 MAP_STACK = new class_1799(class_1802.field_8895);
   private static final class_1799 ENDER_EYE_STACK = new class_1799(class_1802.field_8449);

   private static void drawSwitcher(Batcher2D var0, GuiPovActionClip var1, float var2, float var3, float var4, float var5, float var6) {
      int var8 = var1.gamemodeSelection.isEmpty() ? 0 : var1.gamemodeSelection.interpolate(var2, 0);
      var8 = class_3532.method_15340(var8, 0, 3);
      String var7;
      byte var10000;
      switch (var8) {
         case 1:
            var7 = "Creative Mode";
            var10000 = 0;
            break;
         case 2:
            var7 = "Adventure Mode";
            var10000 = 2;
            break;
         case 3:
            var7 = "Spectator Mode";
            var10000 = 3;
            break;
         default:
            var7 = "Survival Mode";
            var10000 = 1;
      }

      byte var9 = var10000;
      class_327 var10 = class_310.method_1551().field_1772;
      class_332 var11 = var0.getContext();
      class_4587 var12 = var11.method_51448();
      var12.method_22903();
      var12.method_46416(var3, var4, 0.0F);
      var12.method_22905(var5, var6, 1.0F);
      var11.method_25300(var10, var7, 62, 7, 16777215);
      class_1799[] var13 = new class_1799[]{GRASS_BLOCK_STACK, IRON_SWORD_STACK, MAP_STACK, ENDER_EYE_STACK};

      for (int var14 = 0; var14 < 4; var14++) {
         int var15 = 3 + var14 * 31;
         byte var16 = 27;
         boolean var17 = var14 == var9;
         var11.method_52706(GAMEMODE_SLOT_TEXTURE, var15, var16, 26, 26);
         if (var17) {
            var11.method_52706(GAMEMODE_SELECTION_TEXTURE, var15, var16, 26, 26);
         }

         class_308.method_24211();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         GuiSlotRenderer.drawSlotItem(var0, var13[var14], var15 + 5, var16 + 5);
         var0.flush();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         class_308.method_24210();
      }

      class_5250 var19 = class_2561.method_43473()
         .method_10852(class_2561.method_43470("[ F4 ]").method_27692(class_124.field_1075))
         .method_10852(class_2561.method_43470(" Next").method_27692(class_124.field_1068));
      var11.method_27534(var10, var19, 62, 63, 16777215);
      var12.method_22909();
      var0.flush();
   }

   private GamemodeGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawPreview(GuiRenderContext var1) {
      drawSwitcher(var1.batcher, var1.clip, var1.localTick, var1.originX, var1.originY, var1.scaleX, var1.scaleY);
   }
}
