package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.gui.GuiTypeEntry;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

public final class GuiStandardLayoutRenderer {
   private GuiStandardLayoutRenderer() {
   }

   public static void render(GuiRenderContext var0, GuiScreenChrome var1) {
      if (var1 == null) {
         var1 = GuiScreenChrome.EMPTY;
      }

      class_4587 var2 = var0.matrices;
      Batcher2D var3 = var0.batcher;
      float var4 = var0.globalTick;
      float var5 = var0.localTick;
      int var6 = var0.screenWidth;
      int var7 = var0.screenHeight;
      GuiTypeEntry var8 = var0.entry;
      String var9 = var0.guiId;
      float var10 = var0.scaleX;
      float var11 = var0.scaleY;
      float var12 = var0.opacity;
      float var13 = var0.bgOpacity;
      float var14 = var0.originX;
      float var15 = var0.originY;
      boolean var16 = var0.recipeOpen;
      boolean var17 = var0.cursorVisible;
      float var18 = var0.cursorGuiX;
      float var19 = var0.cursorGuiY;
      GuiPointerHover var20 = var0.hover;
      int var21 = (int)(192.0F * var12 * var13);
      int var22 = (int)(208.0F * var12 * var13);
      if (!var0.skipEntityPreview && var22 > 0) {
         int var23 = var21 << 24 | 1052688;
         int var24 = var22 << 24 | 1052688;
         var3.flush();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         var3.getContext().method_51740(class_1921.method_51785(), 0, 0, var6, var7, var23, var24, 0);
         var3.flush();
      }

      var3.flush();
      var2.method_22903();
      var2.method_46416(var14, var15, 0.0F);
      if (var0.transform != null && var0.transform.rotate.z != 0.0F) {
         float var27 = (float)var8.regionWidth * var10 / 2.0F;
         float var29 = (float)var8.regionHeight * var11 / 2.0F;
         var2.method_46416(var27, var29, 0.0F);
         var2.method_22907(class_7833.field_40718.rotation(var0.transform.rotate.z));
         var2.method_46416(-var27, -var29, 0.0F);
      }

      var2.method_22905(var10, var11, 1.0F);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      var3.getContext().method_51422(1.0F, 1.0F, 1.0F, var12);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var12);
      var1.drawBackground(var0);
      var1.drawEarlyChrome(var0);
      if (var16) {
         GuiRecipeBookRenderer.render(
            var3,
            var0.clip,
            var0.replayKeyframes,
            var9,
            var5,
            var4,
            var14,
            var15,
            var10,
            var11,
            var6,
            var7,
            var12,
            var17 ? var18 : -1000.0F,
            var17 ? var19 : -1000.0F,
            var20
         );
      }

      var3.getContext().method_51452();
      int var28 = (int)(255.0F * var12) << 24 | 4210752;
      boolean var30 = false;
      if (var8.title != null && !var8.title.isBlank() && !"villager".equals(var8.id)) {
         int var25 = var8.titleX;
         if (var25 < 0) {
            var25 = (var8.regionWidth - class_310.method_1551().field_1772.method_1727(var8.title)) / 2;
         }

         var3.text(var8.title, (float)var25, (float)var8.titleY, var28, false);
         var30 = true;
      }

      if (var8.inventoryTitleX >= 0) {
         var3.text("Inventory", (float)var8.inventoryTitleX, (float)var8.inventoryTitleY, var28, false);
         var30 = true;
      }

      if (var30) {
         var3.flush();
      }

      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.clear(256, class_310.field_1703);
      class_308.method_24211();
      class_1799 var31 = var1.renderItems(var0);
      var1.drawLateItems(var0);
      if (var16) {
         GuiRecipeBookRenderer.renderItems(
            var3,
            var0.clip,
            var0.replayKeyframes,
            var9,
            var5,
            var4,
            var14,
            var15,
            var10,
            var11,
            var6,
            var7,
            var17 ? var18 : -1000.0F,
            var17 ? var19 : -1000.0F,
            var20
         );
      }

      if (var16) {
         class_1799 var26 = GuiRecipeBookRenderer.renderGhosts(
            var3, var0.clip, var0.replayKeyframes, var9, var5, var4, var12, var17 ? var18 : -1000.0F, var17 ? var19 : -1000.0F
         );
         if (var20.item == null && var26 != null && !var26.method_7960()) {
            var20.item = var26;
            var20.itemGroup = false;
         }
      }

      if (var20.item != null && !var20.item.method_7960()) {
         var31 = var20.item;
         var20.itemGroup = false;
      }

      var1.drawPreview(var0);
      var3.flush();
      class_308.method_24210();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      var2.method_22909();
      GuiCursorRenderer.renderTooltips(var0, var31);
      var3.getContext().method_51422(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
