package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiRecipeBookRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_2960;
import net.minecraft.class_3532;

public final class FurnaceGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final FurnaceGuiRenderer INSTANCE = new FurnaceGuiRenderer();
   private static final class_2960 FURNACE_LIT = class_2960.method_60654("container/furnace/lit_progress");
   private static final class_2960 FURNACE_COOK = class_2960.method_60654("container/furnace/burn_progress");
   private static final class_2960 BLAST_FURNACE_LIT = class_2960.method_60654("container/blast_furnace/lit_progress");
   private static final class_2960 BLAST_FURNACE_COOK = class_2960.method_60654("container/blast_furnace/burn_progress");
   private static final class_2960 SMOKER_LIT = class_2960.method_60654("container/smoker/lit_progress");
   private static final class_2960 SMOKER_COOK = class_2960.method_60654("container/smoker/burn_progress");

   private FurnaceGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      GuiRecipeBookRenderer.drawRecipeButton(var1.batcher, var1.clip, var1.guiId, var1.localTick, 20, 34, var2, var3);
      drawProgress(var1.batcher, var1.clip, var1.guiId, var1.localTick);
   }

   private static void drawProgress(Batcher2D var0, GuiPovActionClip var1, String var2, float var3) {
      float var4 = class_3532.method_15363(GuiTextRenderer.sampleFloat(var1.getFurnaceLit(var2), var3, 0.0F), 0.0F, 1.0F);
      float var5 = class_3532.method_15363(GuiTextRenderer.sampleFloat(var1.getFurnaceCook(var2), var3, 0.0F), 0.0F, 1.0F);

      class_2960 var6 = switch (var2) {
         case "blast_furnace" -> BLAST_FURNACE_LIT;
         case "smoker" -> SMOKER_LIT;
         default -> FURNACE_LIT;
      };

      class_2960 var7 = switch (var2) {
         case "blast_furnace" -> BLAST_FURNACE_COOK;
         case "smoker" -> SMOKER_COOK;
         default -> FURNACE_COOK;
      };
      if (var4 > 0.0F) {
         int var10 = class_3532.method_15386(var4 * 13.0F) + 1;
         var0.getContext().method_52708(var6, 14, 14, 0, 14 - var10, 56, 50 - var10, 14, var10);
      }

      if (var5 > 0.0F) {
         int var11 = class_3532.method_15386(var5 * 24.0F);
         var0.getContext().method_52708(var7, 24, 16, 0, 0, 79, 34, var11, 16);
      }
   }
}
