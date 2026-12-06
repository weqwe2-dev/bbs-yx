package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_2960;
import net.minecraft.class_3532;

public final class BrewingGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final BrewingGuiRenderer INSTANCE = new BrewingGuiRenderer();
   private static final class_2960 BREWING_FUEL = class_2960.method_60654("container/brewing_stand/fuel_length");
   private static final class_2960 BREWING_ARROW = class_2960.method_60654("container/brewing_stand/brew_progress");
   private static final class_2960 BREWING_BUBBLES = class_2960.method_60654("container/brewing_stand/bubbles");
   private static final int[] BREWING_BUBBLE_FRAMES = new int[]{0, 6, 11, 16, 20, 24, 29};

   private BrewingGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      drawProgress(var1.batcher, var1.clip, var1.guiId, var1.localTick);
   }

   private static void drawProgress(Batcher2D var0, GuiPovActionClip var1, String var2, float var3) {
      float var7 = class_3532.method_15363(GuiTextRenderer.sampleFloat(var1.getBrewFuel(var2), var3, 0.0F), 0.0F, 1.0F);
      float var8 = class_3532.method_15363(GuiTextRenderer.sampleFloat(var1.getBrewProgress(var2), var3, 0.0F), 0.0F, 1.0F);
      boolean var9 = GuiTextRenderer.sampleBool(var1.getBrewBubbles(var2), var3, false);
      int var10 = class_3532.method_15340(Math.round(var7 * 18.0F), 0, 18);
      if (var10 > 0) {
         var0.getContext().method_52708(BREWING_FUEL, 18, 4, 0, 0, 60, 44, var10, 4);
      }

      int var6;
      if ((var6 = class_3532.method_15340(Math.round(var8 * 28.0F), 0, 28)) > 0) {
         var0.getContext().method_52708(BREWING_ARROW, 9, 28, 0, 0, 97, 16, 9, var6);
      }

      int var5;
      if (var9 && (var5 = BREWING_BUBBLE_FRAMES[Math.floorMod((int)var3 / 2, BREWING_BUBBLE_FRAMES.length)]) > 0) {
         var0.getContext().method_52708(BREWING_BUBBLES, 12, 29, 0, 29 - var5, 63, 43 - var5, 12, var5);
      }
   }
}
