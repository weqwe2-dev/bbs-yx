package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1088;
import net.minecraft.class_1726;
import net.minecraft.class_1746;
import net.minecraft.class_1767;
import net.minecraft.class_1769;
import net.minecraft.class_1799;
import net.minecraft.class_2582;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5602;
import net.minecraft.class_630;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import net.minecraft.class_823;
import net.minecraft.class_9307;
import net.minecraft.class_9334;
import net.minecraft.class_9307.class_9308;

public final class LoomGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final LoomGuiRenderer INSTANCE = new LoomGuiRenderer();
   private static class_630 loomBannerField;

   private LoomGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawChrome(var1.batcher, var1.clip, var1.localTick, var1.originX, var1.originY, var1.scaleX, var1.scaleY, var2, var3);
   }

   private static void drawChrome(Batcher2D var0, GuiPovActionClip var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      class_1799 var10 = GuiSlotRenderer.sampleSlot(var1, "loom", "banner", var2);
      class_1799 var11 = GuiSlotRenderer.sampleSlot(var1, "loom", "dye", var2);
      class_1799 var12 = GuiSlotRenderer.sampleSlot(var1, "loom", "pattern", var2);
      class_1799 var13 = GuiSlotRenderer.sampleSlot(var1, "loom", "result", var2);
      boolean var14 = var10.method_7909() instanceof class_1746
         && var11.method_7909() instanceof class_1769
         && ((class_9307)var10.method_57825(class_9334.field_49619, class_9307.field_49404)).comp_2428().size() < 6;
      List var15 = var14 ? getLoomPatterns(var10, var11, var12) : List.of();
      int var16 = findSelectedLoomPattern(var15, var13);
      int var17 = class_3532.method_38788(var15.size(), 4);
      int var18 = Math.max(0, var17 - 4);
      int var19 = var16 < 0 ? 0 : var16 / 4;
      int var20 = class_3532.method_15340(var1.loomRow.interpolate(var2, var19), 0, var18);
      int var21 = var18 == 0 ? 0 : Math.round((float)var20 * 41.0F / (float)var18);
      float var22 = Math.min(var5, var6);
      var0.getContext().method_52706(class_2960.method_60654(var14 ? "container/loom/scroller" : "container/loom/scroller_disabled"), 119, 13 + var21, 12, 15);
      int var23 = var20 * 4;
      int var24 = Math.min(16, var15.size() - var23);

      for (int var9 = 0; var9 < var24; var9++) {
         int var26 = var23 + var9;
         int var27 = 60 + var9 % 4 * 14;
         int var28 = 13 + var9 / 4 * 14;
         boolean var25 = var7 >= (float)var27 && var7 < (float)(var27 + 14) && var8 >= (float)var28 && var8 < (float)(var28 + 14);
         String var30 = var26 == var16 ? "container/loom/pattern_selected" : (var25 ? "container/loom/pattern_highlighted" : "container/loom/pattern");
         var0.getContext().method_52706(class_2960.method_60654(var30), var27, var28, 14, 14);
      }

      var0.getContext().method_51452();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.clear(256, class_310.field_1703);
      class_308.method_24210();

      for (int var31 = 0; var31 < var24; var31++) {
         int var32 = 60 + var31 % 4 * 14;
         int var34 = 13 + var31 / 4 * 14;
         renderLoomPattern(var0, (class_6880<class_2582>)var15.get(var23 + var31), var3 + (float)var32 * var5, var4 + (float)var34 * var6, 6.0F * var22, var22);
      }

      if (var13.method_7909() instanceof class_1746 var35) {
         renderBannerCanvas(
            var0,
            (class_9307)var13.method_57825(class_9334.field_49619, class_9307.field_49404),
            var35.method_7706(),
            var3 + 139.0F * var5,
            var4 + 52.0F * var6,
            24.0F * var22,
            var22,
            false
         );
      }

      var0.getContext().method_51452();
      class_308.method_24211();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
   }

   private static List<class_6880<class_2582>> getLoomPatterns(class_1799 var0, class_1799 var1, class_1799 var2) {
      class_746 var3 = class_310.method_1551().field_1724;
      if (var3 == null) {
         return List.of();
      } else {
         class_1726 var4 = new class_1726(0, var3.method_31548());
         var4.method_17428().method_53512(var0.method_7972());
         var4.method_17429().method_53512(var1.method_7972());
         var4.method_17430().method_53512(var2.method_7972());
         var4.method_7609(var4.method_17428().field_7871);
         return List.copyOf(var4.method_43706());
      }
   }

   private static int findSelectedLoomPattern(List<class_6880<class_2582>> var0, class_1799 var1) {
      List var2 = ((class_9307)var1.method_57825(class_9334.field_49619, class_9307.field_49404)).comp_2428();
      if (var2.isEmpty()) {
         return -1;
      } else {
         class_6880 var3 = ((class_9308)var2.get(var2.size() - 1)).comp_2429();

         for (int var4 = 0; var4 < var0.size(); var4++) {
            if (((class_6880)var0.get(var4)).equals(var3)) {
               return var4;
            }
         }

         return -1;
      }
   }

   private static void renderLoomPattern(Batcher2D var0, class_6880<class_2582> var1, float var2, float var3, float var4, float var5) {
      renderBannerCanvas(var0, new class_9307(List.of(new class_9308(var1, class_1767.field_7952))), class_1767.field_7944, var2, var3, var4, var5, true);
   }

   private static void renderBannerCanvas(Batcher2D var0, class_9307 var1, class_1767 var2, float var3, float var4, float var5, float var6, boolean var7) {
      if (loomBannerField == null) {
         loomBannerField = class_310.method_1551().method_31974().method_32072(class_5602.field_27678).method_32086("flag");
      }

      class_4587 var8 = new class_4587();
      var8.method_22903();
      if (var7) {
         var8.method_46416(var3 + 0.5F * var6, var4 + 16.0F * var6, 0.0F);
      } else {
         var8.method_46416(var3, var4, 0.0F);
      }

      var8.method_22905(var5, -var5, 1.0F);
      if (var7) {
         var8.method_46416(0.5F, 0.5F, 0.0F);
      }

      var8.method_46416(0.5F, 0.5F, 0.5F);
      var8.method_22905(0.6666667F, -0.6666667F, -0.6666667F);
      loomBannerField.field_3654 = 0.0F;
      loomBannerField.field_3656 = -32.0F;
      class_823.method_29999(
         var8, var0.getContext().method_51450(), 15728880, class_4608.field_21444, loomBannerField, class_1088.field_20847, true, var2, var1
      );
      var8.method_22909();
   }
}
