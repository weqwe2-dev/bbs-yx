package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.CreativeInventoryTabs;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.recording.GuiSlotDragPreview;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.LiveGuiPreviewRenderer;
import Glaxium.POV.actions.gui.render.common.GuiEntityPreviewRenderer;
import Glaxium.POV.actions.gui.render.common.GuiEquipmentRenderer;
import Glaxium.POV.actions.gui.render.common.GuiItemRenderer;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1129;
import net.minecraft.class_1761;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_339;
import net.minecraft.class_3532;
import net.minecraft.class_364;
import net.minecraft.class_437;
import net.minecraft.class_7706;
import net.minecraft.class_1761.class_7916;

public final class CreativeGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final CreativeGuiRenderer INSTANCE = new CreativeGuiRenderer();
   private static String cachedSearchQuery = null;
   private static List<class_1799> cachedSearchResults = List.of();

   private CreativeGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawBackground(GuiRenderContext var1) {
      class_1761 var2 = getSelectedGroup(var1.clip, var1.localTick);
      int var3 = class_3532.method_15340(var1.clip.creativePage.interpolate(var1.localTick, 0), 0, CreativeInventoryTabs.maxPage());
      drawTabBackgrounds(var1.batcher, var2, var3, false);
      var1.batcher.getContext().method_51452();
      var1.batcher.flush();
      class_2960 var4 = var2 == null ? var1.entry.texture : var2.method_7742();
      var1.batcher.getContext().method_25302(var4, 0, 0, 0, 0, 195, 136);
      var1.batcher.getContext().method_51452();
      drawTabBackgrounds(var1.batcher, var2, var3, true);
      var1.batcher.getContext().method_51452();
      float var5 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var6 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawPaginationButtons(var1.batcher, var1.clip, var1.localTick, var3, var5, var6);
      var1.batcher.getContext().method_51452();
   }

   @Override
   public class_1799 renderItems(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      return drawInventory(var1.batcher, var1.clip, var1.replayKeyframes, var1.localTick, var1.globalTick, var2, var3, var1.hover, var1.cursorHasItem);
   }

   @Override
   public void drawPreview(GuiRenderContext var1) {
      class_1761 var3 = getSelectedGroup(var1.clip, var1.localTick);
      boolean var2 = var3 != null && var3.method_47312() == class_7916.field_41053;
      if (var2) {
         GuiEntityPreviewRenderer.drawInventoryPreview(var1, true);
      }
   }

   public static class_1761 getSelectedGroup(GuiPovActionClip var0, float var1) {
      GuiItemRenderer.ensureItemGroupsPopulated();
      List var2 = CreativeInventoryTabs.groups();
      if (var2.isEmpty()) {
         return null;
      } else {
         int var3 = class_3532.method_15340(var0.creativeTab.interpolate(var1, 0), 0, var2.size() - 1);
         return (class_1761)var2.get(var3);
      }
   }

   private static void drawPaginationButtons(Batcher2D var0, GuiPovActionClip var1, float var2, int var3, float var4, float var5) {
      int var6 = CreativeInventoryTabs.maxPage();
      if (var6 > 0) {
         if (CreativeInventoryTabs.isForge()) {
            boolean var8 = GuiTextRenderer.inBounds(var4, var5, 0, -50, 20, 20);
            int var9 = var8 ? -96 : -1;
            var0.getContext()
               .method_52706(var8 ? class_2960.method_60656("widget/button_highlighted") : class_2960.method_60656("widget/button"), 0, -50, 20, 20);
            int var10 = class_310.method_1551().field_1772.method_1727("<");
            var0.getContext().method_27535(class_310.method_1551().field_1772, class_2561.method_43470("<"), 0 + (20 - var10) / 2, -44, var9);
            boolean var11 = GuiTextRenderer.inBounds(var4, var5, 175, -50, 20, 20);
            int var12 = var11 ? -96 : -1;
            var0.getContext()
               .method_52706(var11 ? class_2960.method_60656("widget/button_highlighted") : class_2960.method_60656("widget/button"), 175, -50, 20, 20);
            int var13 = class_310.method_1551().field_1772.method_1727(">");
            var0.getContext().method_27535(class_310.method_1551().field_1772, class_2561.method_43470(">"), 175 + (20 - var13) / 2, -44, var12);
            String var14 = var3 + 1 + " / " + (var6 + 1);
            int var15 = class_310.method_1551().field_1772.method_1727(var14);
            var0.getContext().method_27535(class_310.method_1551().field_1772, class_2561.method_43470(var14), 97 - var15 / 2, -44, -1);
            boolean var16 = false;
            boolean var17 = false;
            class_364 var7;
            if (LiveGuiPreviewRenderer.isRenderingLive()
               && class_310.method_1551().field_1755 != null
               && (var7 = class_310.method_1551().field_1755.method_25399()) instanceof class_339) {
               class_339 var19 = (class_339)var7;
               String var18 = var19.method_25369() != null ? var19.method_25369().getString() : "";
               if ("<".equals(var18)) {
                  var16 = true;
               } else if (">".equals(var18)) {
                  var17 = true;
               }
            }

            if (var16) {
               var0.box(0.0F, -50.0F, 20.0F, -49.0F, -1);
               var0.box(0.0F, -31.0F, 20.0F, -30.0F, -1);
               var0.box(0.0F, -49.0F, 1.0F, -31.0F, -1);
               var0.box(19.0F, -49.0F, 20.0F, -31.0F, -1);
            } else if (var17) {
               var0.box(175.0F, -50.0F, 195.0F, -49.0F, -1);
               var0.box(175.0F, -31.0F, 195.0F, -30.0F, -1);
               var0.box(175.0F, -49.0F, 176.0F, -31.0F, -1);
               var0.box(194.0F, -49.0F, 195.0F, -31.0F, -1);
            }
         } else {
            class_2960 var21 = class_2960.method_60655("fabric", "textures/gui/creative_buttons.png");
            int var22 = var3 > 0 && GuiTextRenderer.inBounds(var4, var5, 170, 4, 11, 12) ? 22 : 0;
            int var23 = var3 > 0 ? 0 : 12;
            var0.getContext().method_25290(var21, 170, 4, (float)var22, (float)var23, 11, 12, 256, 256);
            int var24 = 11 + (var3 < var6 && GuiTextRenderer.inBounds(var4, var5, 181, 4, 11, 12) ? 22 : 0);
            int var25 = var3 < var6 ? 0 : 12;
            var0.getContext().method_25290(var21, 181, 4, (float)var24, (float)var25, 11, 12, 256, 256);
         }
      }
   }

   private static class_1799 drawInventory(
      Batcher2D var0, GuiPovActionClip var1, ReplayKeyframes var2, float var3, float var4, float var5, float var6, GuiPointerHover var7, boolean var8
   ) {
      class_1761 var14 = getSelectedGroup(var1, var3);
      if (var14 == null) {
         return null;
      } else {
         List var15 = CreativeInventoryTabs.groups();
         class_1799 var16 = null;
         Object var17 = null;
         int var18 = class_3532.method_15340(var1.creativePage.interpolate(var3, 0), 0, CreativeInventoryTabs.maxPage());
         drawTabIcons(var0, var18);

         for (class_1761 var20 : var15) {
            if (CreativeInventoryTabs.visibleOnPage(var20, var18)) {
               boolean var22 = CreativeInventoryTabs.isTop(var20, var18);
               int var23 = CreativeInventoryTabs.getColumn(var20, var18);
               int var24 = CreativeInventoryTabs.isSpecial(var20, var18) ? 195 - 27 * (7 - var23) + 1 : 27 * var23;
               int var21 = var22 ? -28 : 132;
               if (var5 >= (float)var24 && var5 <= (float)(var24 + 26) && var6 >= (float)var21 && var6 <= (float)(var21 + 32)) {
                  var17 = var20.method_7737();
               }
            }
         }

         int var36 = CreativeInventoryTabs.maxPage();
         if (var36 > 0 && !CreativeInventoryTabs.isForge() && var5 >= 170.0F && var5 <= 192.0F && var6 >= 4.0F && var6 <= 16.0F) {
            var17 = class_2561.method_43469("fabric.gui.creativeTabPage", new Object[]{var18 + 1, var36 + 1});
         }

         Collection var13 = var14.method_47312() == class_7916.field_41055 ? var14.method_45414() : var14.method_47313();
         Object var12;
         if (var13 instanceof List var37) {
            var12 = var37;
         } else {
            var12 = new ArrayList(var13);
         }

         Object var38 = var12;
         String var11 = var1.creativeSearch.isEmpty() ? "" : var1.creativeSearch.interpolate(var3, "");
         if (var11 == null) {
            var11 = "";
         }

         String var10;
         if (!(var10 = var11.trim()).isEmpty() && var14.method_47312() == class_7916.field_41055) {
            var38 = searchItems(var10);
         }

         if (var14.method_47312() == class_7916.field_41055) {
            boolean var39 = GuiTextRenderer.inBounds(var5, var6, 82, 6, 80, 9);
            boolean var41 = GuiTextRenderer.isSearchFocused(var1.creativeSearchFocus, var3, var11, var39);
            GuiTextRenderer.drawSearchField(
               var0,
               var11,
               82,
               6,
               80,
               9,
               var41,
               false,
               1.0F,
               GuiTextRenderer.sampleInt(var1.creativeSearchSelStart, var3, var11.length()),
               GuiTextRenderer.sampleInt(var1.creativeSearchSelEnd, var3, var11.length())
            );
         }

         RecordedHudData var40 = null;
         if (var2 instanceof ReplayKeyframesPovAccess var42) {
            var40 = var42.bbsPov$getHud();
         }

         Set var43 = GuiSlotRenderer.dragPreviewKeys(var1, "creative_inventory", var3);
         String var25 = GuiSlotRenderer.dragPreviewEncoded(var1, "creative_inventory", var3);
         class_1799 var26 = GuiSlotRenderer.dragPaintItem(var1, var40, var4, "creative_inventory", var3, var25, var43);
         if (var14.method_47312() != class_7916.field_41053) {
            int var27 = Math.max(5, (var38.size() + 8) / 9);
            int var28 = Math.max(0, var27 - 5);
            int var29 = class_3532.method_15340(var1.creativeRow.interpolate(var3, 0), 0, var28);
            int var30 = var29 * 9;

            for (int var31 = 0; var31 < 45 && var30 + var31 < var38.size(); var31++) {
               int var32 = 9 + var31 % 9 * 18;
               int var33 = 18 + var31 / 9 * 18;
               class_1799 var34 = (class_1799)var38.get(var30 + var31);
               GuiSlotRenderer.drawSlotItem(var0, var34, var32, var33);
               if (var5 >= (float)var32 && var5 <= (float)(var32 + 16) && var6 >= (float)var33 && var6 <= (float)(var33 + 16)) {
                  GuiSlotRenderer.drawSlotHighlight(var0, var32, var33);
                  var16 = var34;
                  var7.itemGroup = false;
               }
            }

            if (var14.method_7756()) {
               float var57 = var28 == 0 ? 0.0F : (float)var29 / (float)var28;
               int var61 = 18 + Math.round(var57 * 95.0F);
               var0.getContext().method_52706(class_2960.method_60654("container/creative_inventory/scroller"), 175, var61, 12, 15);
            }
         } else {
            GuiEquipmentRenderer.renderEmptyEquipmentSlots(var0, var1, "creative_inventory", var3);

            for (GuiSlotSchema.Slot var47 : GuiSlotSchema.get("creative_inventory").slots) {
               class_1799 var50 = GuiSlotRenderer.processSlot(
                  var0, var1.getGuiSlot("creative_inventory", var47.id()), var3, var47.x(), var47.y(), var5, var6, var43.contains(var47.id())
               );
               if (var50 != null) {
                  var16 = var50;
                  var7.itemGroup = false;
               }
            }

            for (int var9 = 0; var9 < 27; var9++) {
               int var45 = 9 + var9 % 9 * 18;
               int var48 = 54 + var9 / 9 * 18;
               class_1799 var51 = class_1799.field_8037;
               if (var40 != null && var9 < var40.inventory.size()) {
                  KeyframeChannel var53 = var40.inventory.get(var9);
                  var51 = var53 != null && !var53.isEmpty() ? var53.interpolate(var4, class_1799.field_8037) : class_1799.field_8037;
               } else if (LiveGuiPreviewRenderer.isRenderingLive() && class_310.method_1551().field_1724 != null) {
                  var51 = (class_1799)class_310.method_1551().field_1724.method_31548().field_7547.get(9 + var9);
               }

               boolean var54 = var5 >= (float)var45 && var5 <= (float)(var45 + 16) && var6 >= (float)var48 && var6 <= (float)(var48 + 16);
               boolean var58 = var43.contains("inv_" + var9);
               if (var58 && var26 != null && !var26.method_7960()) {
                  int var62 = var51 != null && !var51.method_7960() ? var51.method_7947() : 0;
                  var51 = var26.method_46651(
                     GuiSlotDragPreview.previewCount(
                        GuiSlotDragPreview.decodeButton(var25), GuiSlotDragPreview.decodeOriginalCount(var25), var43.size(), var26.method_7914(), var62
                     )
                  );
               }

               class_1799 var63 = GuiSlotRenderer.drawSlotContents(var0, var51, var45, var48, var58, var54);
               if (var54 && var63 != null && !var63.method_7960()) {
                  var16 = var63;
                  var7.itemGroup = true;
               }
            }
         }

         for (int var35 = 0; var35 < 9; var35++) {
            int var46 = 9 + var35 * 18;
            byte var49 = 112;
            class_1799 var52 = class_1799.field_8037;
            if (var2 != null) {
               KeyframeChannel var55 = var2.hotbar.get(var35);
               var52 = var55 != null && !var55.isEmpty() ? var55.interpolate(var4, class_1799.field_8037) : class_1799.field_8037;
            } else if (LiveGuiPreviewRenderer.isRenderingLive() && class_310.method_1551().field_1724 != null) {
               var52 = class_310.method_1551().field_1724.method_31548().method_5438(var35);
            }

            boolean var56 = var43.contains("hotbar_" + var35);
            if (var56 && var26 != null && !var26.method_7960()) {
               int var59 = var52 != null && !var52.method_7960() ? var52.method_7947() : 0;
               var52 = var26.method_46651(
                  GuiSlotDragPreview.previewCount(
                     GuiSlotDragPreview.decodeButton(var25), GuiSlotDragPreview.decodeOriginalCount(var25), var43.size(), var26.method_7914(), var59
                  )
               );
            }

            boolean var60 = var5 >= (float)var46 && var5 <= (float)(var46 + 16) && var6 >= (float)var49 && var6 <= (float)(var49 + 16);
            class_1799 var64 = GuiSlotRenderer.drawSlotContents(var0, var52, var46, var49, var56, var60);
            if (var60 && var64 != null && !var64.method_7960()) {
               var16 = var64;
               var7.itemGroup = true;
            }
         }

         if (var14.method_7754()) {
            var0.text(var14.method_7737().getString(), 8.0F, 6.0F, -12566464, false);
         }

         if (var17 != null && !var8) {
            var0.flush();
            var0.getContext().method_51438(class_310.method_1551().field_1772, (class_2561)var17, Math.round(var5), Math.round(var6));
         }

         return var16;
      }
   }

   private static void drawTabBackgrounds(Batcher2D var0, class_1761 var1, int var2, boolean var3) {
      for (class_1761 var5 : CreativeInventoryTabs.groups()) {
         boolean var6 = var5 == var1;
         if (CreativeInventoryTabs.visibleOnPage(var5, var2) && var6 == var3) {
            boolean var8 = CreativeInventoryTabs.isTop(var5, var2);
            int var9 = CreativeInventoryTabs.getColumn(var5, var2);
            int var10 = CreativeInventoryTabs.isSpecial(var5, var2) ? 195 - 27 * (7 - var9) + 1 : 27 * var9;
            int var11 = var8 ? -28 : 132;
            String var12 = "container/creative_inventory/tab_" + (var8 ? "top_" : "bottom_") + (var6 ? "selected_" : "unselected_") + (var9 + 1);
            var0.getContext().method_52706(class_2960.method_60656(var12), var10, var11, 26, 32);
         }
      }
   }

   private static void drawTabIcons(Batcher2D var0, int var1) {
      class_308.method_24211();

      for (class_1761 var3 : CreativeInventoryTabs.groups()) {
         if (CreativeInventoryTabs.visibleOnPage(var3, var1)) {
            boolean var4 = CreativeInventoryTabs.isTop(var3, var1);
            int var5 = CreativeInventoryTabs.getColumn(var3, var1);
            int var6 = CreativeInventoryTabs.isSpecial(var3, var1) ? 195 - 27 * (7 - var5) + 1 : 27 * var5;
            int var7 = var4 ? -28 : 132;
            var0.getContext().method_51448().method_22903();
            var0.getContext().method_51448().method_46416(0.0F, 0.0F, 100.0F);
            var0.getContext().method_51427(var3.method_7747(), var6 + 5, var7 + 8 + (var4 ? 1 : -1));
            var0.getContext().method_51448().method_22909();
         }
      }

      var0.getContext().method_51452();
      class_308.method_24210();
   }

   private static List<class_1799> searchItems(String var0) {
      if (var0 != null && var0.equals(cachedSearchQuery)) {
         return cachedSearchResults;
      } else {
         class_310 var1 = class_310.method_1551();
         String var2 = (var0 == null ? "" : var0).toLowerCase(Locale.ROOT);
         Object var3 = null;

         try {
            if (var2.startsWith("#")) {
               class_1129 var4 = var1.method_1562().method_60347().method_60370();
               var3 = var4 == null ? List.of() : new ArrayList(var4.method_4810(var2.substring(1)));
            } else {
               class_1129 var10 = var1.method_1562().method_60347().method_60372();
               if (var10 != null) {
                  var3 = new ArrayList(var10.method_4810(var2));
               }
            }
         } catch (Exception var9) {
         }

         if (var3 == null) {
            ArrayList var11 = new ArrayList();
            GuiItemRenderer.ensureItemGroupsPopulated();
            class_1761 var5 = class_7706.method_47344();

            for (class_1799 var8 : var5 == null ? List.of() : var5.method_45414()) {
               if (var8 != null && !var8.method_7960() && itemMatchesQuery(var8, var2)) {
                  var11.add(var8);
               }
            }

            var3 = var11;
         }

         cachedSearchQuery = var0;
         cachedSearchResults = (List<class_1799>)var3;
         return (List<class_1799>)var3;
      }
   }

   private static boolean itemMatchesQuery(class_1799 var0, String var1) {
      if (var0.method_7964().getString().toLowerCase(Locale.ROOT).contains(var1)) {
         return true;
      } else if (var0.method_7909().toString().toLowerCase(Locale.ROOT).contains(var1)) {
         return true;
      } else {
         try {
            for (class_2561 var3 : class_437.method_25408(class_310.method_1551(), var0)) {
               if (var3.getString().toLowerCase(Locale.ROOT).contains(var1)) {
                  return true;
               }
            }
         } catch (Exception var4) {
         }

         return false;
      }
   }
}
