package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1277;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3956;
import net.minecraft.class_3975;
import net.minecraft.class_5455;
import net.minecraft.class_8786;
import net.minecraft.class_9696;

public final class StonecutterGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final StonecutterGuiRenderer INSTANCE = new StonecutterGuiRenderer();
   private static final class_2960 STONECUTTER_SCROLLER = class_2960.method_60654("container/stonecutter/scroller");
   private static final class_2960 STONECUTTER_SCROLLER_DISABLED = class_2960.method_60654("container/stonecutter/scroller_disabled");
   private static final class_2960 STONECUTTER_RECIPE = class_2960.method_60654("container/stonecutter/recipe");
   private static final class_2960 STONECUTTER_RECIPE_SELECTED = class_2960.method_60654("container/stonecutter/recipe_selected");
   private static final class_2960 STONECUTTER_RECIPE_HOVER = class_2960.method_60654("container/stonecutter/recipe_highlighted");

   private StonecutterGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawChrome(var1.batcher, var1.clip, var1.localTick, var2, var3, var1.hover);
   }

   @Override
   public void drawLateItems(GuiRenderContext var1) {
      drawRecipeItems(var1.batcher, var1.clip, var1.localTick);
   }

   private static void drawChrome(Batcher2D var0, GuiPovActionClip var1, float var2, float var3, float var4, GuiPointerHover var5) {
      List var6 = listStonecutterRecipes(GuiSlotRenderer.sampleSlot(var1, "stonecutter", "input", var2));
      class_1799 var7 = GuiSlotRenderer.sampleSlot(var1, "stonecutter", "result", var2);
      int var8 = findStonecutterSelection(var6, var7);
      int var9 = stonecutterTopRow(var1, var2, var6.size(), var8);
      int var10 = Math.max(0, class_3532.method_38788(var6.size(), 4) - 3);
      boolean var11 = var6.size() > 12;
      int var12 = var10 == 0 ? 0 : Math.round((float)var9 * 41.0F / (float)var10);
      var0.getContext().method_52706(var11 ? STONECUTTER_SCROLLER : STONECUTTER_SCROLLER_DISABLED, 119, 15 + var12, 12, 15);
      int var13 = var9 * 4;
      int var14 = Math.min(12, var6.size() - var13);

      for (int var15 = 0; var15 < var14; var15++) {
         int var16 = var13 + var15;
         int var17 = 52 + var15 % 4 * 16;
         int var18 = 14 + var15 / 4 * 18 + 2;
         boolean var19 = GuiTextRenderer.inBounds(var3, var4, var17, var18 - 1, 16, 18);
         class_2960 var20 = var16 == var8 ? STONECUTTER_RECIPE_SELECTED : (var19 ? STONECUTTER_RECIPE_HOVER : STONECUTTER_RECIPE);
         var0.getContext().method_52706(var20, var17, var18 - 1, 16, 18);
         if (var19) {
            var5.item = (class_1799)var6.get(var16);
         }
      }
   }

   private static void drawRecipeItems(Batcher2D var0, GuiPovActionClip var1, float var2) {
      List var3 = listStonecutterRecipes(GuiSlotRenderer.sampleSlot(var1, "stonecutter", "input", var2));
      class_1799 var4 = GuiSlotRenderer.sampleSlot(var1, "stonecutter", "result", var2);
      int var5 = findStonecutterSelection(var3, var4);
      int var6 = stonecutterTopRow(var1, var2, var3.size(), var5);
      int var7 = var6 * 4;
      int var8 = Math.min(12, var3.size() - var7);
      class_308.method_24211();

      for (int var9 = 0; var9 < var8; var9++) {
         int var10 = 52 + var9 % 4 * 16;
         int var11 = 14 + var9 / 4 * 18 + 2;
         var0.getContext().method_51448().method_22903();
         var0.getContext().method_51448().method_46416(0.0F, 0.0F, 100.0F);
         var0.getContext().method_51427((class_1799)var3.get(var7 + var9), var10, var11);
         var0.getContext().method_51448().method_22909();
      }
   }

   private static List<class_1799> listStonecutterRecipes(class_1799 var0) {
      ArrayList var1 = new ArrayList();
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var0 != null && !var0.method_7960()) {
         class_5455 var3 = var2.field_1687.method_30349();
         class_1277 var4 = new class_1277(new class_1799[]{var0.method_7972()});

         for (class_8786 var6 : var2.field_1687.method_8433().method_17877(class_3956.field_17641, new class_9696(var4.method_5438(0)), var2.field_1687)) {
            class_1799 var7 = ((class_3975)var6.comp_1933()).method_8110(var3);
            if (var7 != null && !var7.method_7960()) {
               var1.add(var7.method_7972());
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static int findStonecutterSelection(List<class_1799> var0, class_1799 var1) {
      if (var1 != null && !var1.method_7960()) {
         for (int var2 = 0; var2 < var0.size(); var2++) {
            if (class_1799.method_7984((class_1799)var0.get(var2), var1)) {
               return var2;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private static int stonecutterTopRow(GuiPovActionClip var0, float var1, int var2, int var3) {
      int var5 = Math.max(0, class_3532.method_38788(var2, 4) - 3);
      int var4 = var3 < 0 ? 0 : class_3532.method_15340(var3 / 4, 0, var5);
      return var0.stonecutterRow != null && !var0.stonecutterRow.isEmpty()
         ? class_3532.method_15340(var0.stonecutterRow.interpolate(var1, var4), 0, var5)
         : var4;
   }
}
