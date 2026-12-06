package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.recording.GuiSlotDragPreview;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Set;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1058;
import net.minecraft.class_1723;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class GuiSlotRenderer {
   private GuiSlotRenderer() {
   }

   public static class_1799 sampleSlot(GuiPovActionClip var0, String var1, String var2, float var3) {
      KeyframeChannel var4 = var0.getGuiSlot(var1, var2);
      class_1799 var5 = var4 != null && !var4.isEmpty() ? var4.interpolate(var3, class_1799.field_8037) : class_1799.field_8037;
      return var5 == null ? class_1799.field_8037 : var5;
   }

   public static boolean isSlotEmpty(GuiPovActionClip var0, String var1, String var2, float var3) {
      KeyframeChannel var4 = var0.getGuiSlot(var1, var2);
      class_1799 var5 = var4 != null && !var4.isEmpty() ? var4.interpolate(var3, class_1799.field_8037) : class_1799.field_8037;
      return var5 == null || var5.method_7960();
   }

   public static void drawGuiSlotPlaceholder(
      Batcher2D var0, GuiPovActionClip var1, String var2, String var3, float var4, String var5, int var6, int var7, int var8
   ) {
      if (isSlotEmpty(var1, var2, var3, var4)) {
         var0.getContext().method_52706(class_2960.method_60654(var5), var6, var7, var8, var8);
      }
   }

   public static void drawCyclingSlotPlaceholder(
      Batcher2D var0, GuiPovActionClip var1, String var2, String var3, float var4, List<class_2960> var5, int var6, int var7, float var8
   ) {
      if (isSlotEmpty(var1, var2, var3, var4) && !var5.isEmpty()) {
         int var9 = Math.max(0, (int)Math.floor((double)(var4 / 30.0F)));
         int var10 = var9 % var5.size();
         if (var4 >= 30.0F && var5.size() > 1) {
            float var11 = Math.min(var4 % 30.0F, 4.0F) / 4.0F;
            int var12 = (var10 + var5.size() - 1) % var5.size();
            drawBlockAtlasPlaceholder(var0, (class_2960)var5.get(var12), var6, var7, var8 * (1.0F - var11));
            drawBlockAtlasPlaceholder(var0, (class_2960)var5.get(var10), var6, var7, var8 * var11);
         } else {
            drawBlockAtlasPlaceholder(var0, (class_2960)var5.get(var10), var6, var7, var8);
         }

         var0.getContext().method_51422(1.0F, 1.0F, 1.0F, var8);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var8);
      }
   }

   public static void drawBlockAtlasPlaceholder(Batcher2D var0, class_2960 var1, int var2, int var3, float var4) {
      if (!(var4 <= 0.0F)) {
         class_1058 var5 = (class_1058)class_310.method_1551().method_1549(class_1723.field_21668).apply(var1);
         var0.getContext().method_48465(var2, var3, 0, 16, 16, var5, 1.0F, 1.0F, 1.0F, var4);
         var0.getContext().method_51452();
         var0.getContext().method_51422(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public static class_1799 processSlot(Batcher2D var0, KeyframeChannel<class_1799> var1, float var2, int var3, int var4, float var5, float var6) {
      return processSlot(var0, var1, var2, var3, var4, var5, var6, false);
   }

   public static class_1799 processSlot(Batcher2D var0, KeyframeChannel<class_1799> var1, float var2, int var3, int var4, float var5, float var6, boolean var7) {
      class_1799 var8 = var1 != null && !var1.isEmpty() ? var1.interpolate(var2, class_1799.field_8037) : class_1799.field_8037;
      boolean var9 = var5 >= (float)var3 && var5 <= (float)(var3 + 16) && var6 >= (float)var4 && var6 <= (float)(var4 + 16);
      class_1799 var10 = drawSlotContents(var0, var8, var3, var4, var7, var9);
      return var9 && var10 != null && !var10.method_7960() ? var10 : null;
   }

   public static class_1799 drawSlotContents(Batcher2D var0, class_1799 var1, int var2, int var3, boolean var4, boolean var5) {
      if (var4) {
         drawSlotPreviewHighlight(var0, var2, var3);
      }

      if (var1 != null && !var1.method_7960()) {
         drawSlotItem(var0, var1, var2, var3);
      }

      if (var5) {
         drawSlotHighlight(var0, var2, var3);
      }

      return var1;
   }

   public static Set<String> dragPreviewKeys(GuiPovActionClip var0, String var1, float var2) {
      return GuiSlotDragPreview.decodeKeys(dragPreviewEncoded(var0, var1, var2));
   }

   public static String dragPreviewEncoded(GuiPovActionClip var0, String var1, float var2) {
      KeyframeChannel var3 = var0.getDragSlots(var1);
      return var3 != null && !var3.isEmpty() ? var3.interpolate(var2, "") : "";
   }

   public static class_1799 dragPaintItem(GuiPovActionClip var0, RecordedHudData var1, float var2, String var3, float var4, String var5, Set<String> var6) {
      class_1799 var8 = GuiSlotDragPreview.decodeItem(var5);
      if (var8 != null && !var8.method_7960()) {
         return var8;
      } else {
         KeyframeChannel var9 = var1 != null && !var1.cursorItem.isEmpty() ? var1.cursorItem : var0.getCursorItem(var3);
         float var10 = var1 != null && !var1.cursorItem.isEmpty() ? var2 : var4;
         class_1799 var7 = var9 != null && !var9.isEmpty() ? var9.interpolate(var10, class_1799.field_8037) : class_1799.field_8037;
         if (var7 != null && !var7.method_7960()) {
            return var7;
         } else {
            for (String var13 : var6) {
               KeyframeChannel var14;
               class_1799 var15;
               if (!var13.startsWith("inv_")
                  && !var13.startsWith("hotbar_")
                  && (
                        var15 = (var14 = var0.getGuiSlot(var3, var13)) != null && !var14.isEmpty()
                           ? var14.interpolate(var4, class_1799.field_8037)
                           : class_1799.field_8037
                     )
                     != null
                  && !var15.method_7960()) {
                  return var15;
               }
            }

            return class_1799.field_8037;
         }
      }
   }

   public static void drawSlotPreviewHighlight(Batcher2D var0, int var1, int var2) {
      var0.getContext().method_25294(var1, var2, var1 + 16, var2 + 16, -2130706433);
   }

   public static void drawSlotHighlight(Batcher2D var0, int var1, int var2) {
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.colorMask(true, true, true, false);
      var0.getContext().method_48196(class_1921.method_51785(), var1, var2, var1 + 16, var2 + 16, 0, -2130706433);
      var0.getContext().method_51452();
      RenderSystem.colorMask(true, true, true, true);
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
   }

   public static void drawSlotItem(Batcher2D var0, class_1799 var1, int var2, int var3) {
      if (var1 != null && !var1.method_7960()) {
         try {
            var0.getContext().method_51427(var1, var2, var3);
            var0.getContext().method_51431(class_310.method_1551().field_1772, var1, var2, var3);
         } catch (Exception var5) {
         }
      }
   }

   public static class_1799 renderDefault(GuiRenderContext var0) {
      float var1 = var0.cursorVisible ? var0.cursorGuiX : -1000.0F;
      float var2 = var0.cursorVisible ? var0.cursorGuiY : -1000.0F;
      return renderContainerSlots(
         var0.batcher, var0.replayKeyframes, var0.clip, var0.guiId, var0.localTick, var0.globalTick, var0.opacity, var1, var2, var0.hover
      );
   }

   public static class_1799 renderContainerSlots(
      Batcher2D var0,
      ReplayKeyframes var1,
      GuiPovActionClip var2,
      String var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      GuiPointerHover var9
   ) {
      class_1799 var11 = null;
      GuiSlotSchema var12 = GuiSlotSchema.get(var3);
      byte var13 = 0;
      byte var14 = 0;
      int var15 = 8;
      int var16 = 84;
      if ("beacon".equals(var3)) {
         var15 = 36;
         var16 = 137;
      } else if ("large_chest".equals(var3)) {
         var16 = 139;
      } else if ("chest".equals(var3) || "barrel".equals(var3) || "ender_chest".equals(var3)) {
         var16 = 85;
      } else if ("hopper".equals(var3)) {
         var16 = 51;
      } else if ("villager".equals(var3)) {
         var15 = 108;
      }

      var15 += var13;
      var16 += var14;
      GuiEquipmentRenderer.renderEmptySlotPlaceholders(var0, var2, var3, var4, var6);
      Set var17 = dragPreviewKeys(var2, var3, var4);
      RecordedHudData var18 = null;
      if (var1 instanceof ReplayKeyframesPovAccess var19) {
         var18 = var19.bbsPov$getHud();
      }

      String var33 = dragPreviewEncoded(var2, var3, var4);
      class_1799 var20 = dragPaintItem(var2, var18, var5, var3, var4, var33, var17);
      class_1799 var10;
      if (var12.playerInventory
         && (var10 = GuiPlayerInventoryRenderer.render(var0, var1, var18, var2, var3, var4, var5, var7, var8, var15, var16, var17, var33, var20, var9)) != null
         && !var10.method_7960()) {
         var11 = var10;
      }

      for (GuiSlotSchema.Slot var22 : var12.slots) {
         if (!var12.isChestSlot(var22) || var2.isMountChestOpen(var3, var4)) {
            boolean var24 = var17.contains(var22.id());
            KeyframeChannel var25 = var2.getGuiSlot(var3, var22.id());
            class_1799 var23 = var25 != null && !var25.isEmpty() ? var25.interpolate(var4, class_1799.field_8037) : class_1799.field_8037;
            if (var24 && var20 != null && !var20.method_7960()) {
               int var27 = var23 != null && !var23.method_7960() ? var23.method_7947() : 0;
               var23 = var20.method_46651(
                  GuiSlotDragPreview.previewCount(
                     GuiSlotDragPreview.decodeButton(var33), GuiSlotDragPreview.decodeOriginalCount(var33), var17.size(), var20.method_7914(), var27
                  )
               );
            }

            int var34 = var22.x() + var13;
            int var28 = var22.y() + var14;
            boolean var29 = var7 >= (float)var34 && var7 <= (float)(var34 + 16) && var8 >= (float)var28 && var8 <= (float)(var28 + 16);
            class_1799 var30 = drawSlotContents(var0, var23, var34, var28, var24, var29);
            if (var29 && var30 != null && !var30.method_7960()) {
               var11 = var30;
               var9.itemGroup = false;
            }
         }
      }

      return var11;
   }
}
