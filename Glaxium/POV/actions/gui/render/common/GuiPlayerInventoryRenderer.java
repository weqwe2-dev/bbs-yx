package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.recording.GuiSlotDragPreview;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.LiveGuiPreviewRenderer;
import Glaxium.POV.hud.RecordedHudData;
import java.util.Set;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1799;
import net.minecraft.class_310;

public final class GuiPlayerInventoryRenderer {
   private GuiPlayerInventoryRenderer() {
   }

   public static class_1799 render(
      Batcher2D var0,
      ReplayKeyframes var1,
      RecordedHudData var2,
      GuiPovActionClip var3,
      String var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      int var10,
      Set<String> var11,
      String var12,
      class_1799 var13,
      GuiPointerHover var14
   ) {
      class_1799 var19 = null;
      boolean var20 = false;

      for (int var21 = 0; var21 < 27; var21++) {
         int var22 = var9 + var21 % 9 * 18;
         int var23 = var10 + var21 / 9 * 18;
         boolean var18 = var7 >= (float)var22 && var7 <= (float)(var22 + 16) && var8 >= (float)var23 && var8 <= (float)(var23 + 16);
         class_1799 var17 = class_1799.field_8037;
         if (var2 != null && var21 < var2.inventory.size()) {
            KeyframeChannel var24 = var2.inventory.get(var21);
            var17 = var24 != null && !var24.isEmpty() ? var24.interpolate(var6, class_1799.field_8037) : class_1799.field_8037;
         } else if (LiveGuiPreviewRenderer.isRenderingLive() && class_310.method_1551().field_1724 != null) {
            var17 = (class_1799)class_310.method_1551().field_1724.method_31548().field_7547.get(9 + var21);
         }

         boolean var16 = var11.contains("inv_" + var21);
         if (var16 && var13 != null && !var13.method_7960()) {
            int var32 = var17 != null && !var17.method_7960() ? var17.method_7947() : 0;
            var17 = var13.method_46651(
               GuiSlotDragPreview.previewCount(
                  GuiSlotDragPreview.decodeButton(var12), GuiSlotDragPreview.decodeOriginalCount(var12), var11.size(), var13.method_7914(), var32
               )
            );
         }

         class_1799 var15 = GuiSlotRenderer.drawSlotContents(var0, var17, var22, var23, var16, var18);
         if (var18 && var15 != null && !var15.method_7960()) {
            var19 = var15;
            var14.itemGroup = var20;
         }
      }

      int var29 = var10 + 58;

      for (int var30 = 0; var30 < 9; var30++) {
         int var31 = var9 + var30 * 18;
         boolean var28 = var7 >= (float)var31 && var7 <= (float)(var31 + 16) && var8 >= (float)var29 && var8 <= (float)(var29 + 16);
         class_1799 var27 = class_1799.field_8037;
         if (var1 != null) {
            KeyframeChannel var33 = var1.hotbar.get(var30);
            var27 = var33 != null && !var33.isEmpty() ? var33.interpolate(var6, class_1799.field_8037) : class_1799.field_8037;
         } else if (LiveGuiPreviewRenderer.isRenderingLive() && class_310.method_1551().field_1724 != null) {
            var27 = class_310.method_1551().field_1724.method_31548().method_5438(var30);
         }

         boolean var26 = var11.contains("hotbar_" + var30);
         if (var26 && var13 != null && !var13.method_7960()) {
            int var34 = var27 != null && !var27.method_7960() ? var27.method_7947() : 0;
            var27 = var13.method_46651(
               GuiSlotDragPreview.previewCount(
                  GuiSlotDragPreview.decodeButton(var12), GuiSlotDragPreview.decodeOriginalCount(var12), var11.size(), var13.method_7914(), var34
               )
            );
         }

         class_1799 var25 = GuiSlotRenderer.drawSlotContents(var0, var27, var31, var29, var26, var28);
         if (var28 && var25 != null && !var25.method_7960()) {
            var19 = var25;
            var14.itemGroup = var20;
         }
      }

      return var19;
   }
}
