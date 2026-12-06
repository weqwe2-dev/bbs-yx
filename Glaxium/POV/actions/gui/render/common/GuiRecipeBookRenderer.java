package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1129;
import net.minecraft.class_1662;
import net.minecraft.class_1729;
import net.minecraft.class_1799;
import net.minecraft.class_1860;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2952;
import net.minecraft.class_2960;
import net.minecraft.class_299;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_314;
import net.minecraft.class_3532;
import net.minecraft.class_516;
import net.minecraft.class_5455;
import net.minecraft.class_8786;

public final class GuiRecipeBookRenderer {
   public static final int RECIPE_BOOK_WIDTH = 147;
   public static final int RECIPE_BOOK_HEIGHT = 166;
   public static final int RECIPE_OPEN_SHIFT = 77;
   private static final class_2960 RECIPE_BUTTON = class_2960.method_60654("recipe_book/button");
   private static final class_2960 RECIPE_BUTTON_HIGHLIGHTED = class_2960.method_60654("recipe_book/button_highlighted");
   private static final class_2960 RECIPE_BOOK_TEXTURE = class_2960.method_60654("textures/gui/recipe_book.png");
   private static final class_2960 RECIPE_FILTER_ON = class_2960.method_60654("recipe_book/filter_enabled");
   private static final class_2960 RECIPE_FILTER_OFF = class_2960.method_60654("recipe_book/filter_disabled");
   private static final class_2960 RECIPE_FILTER_ON_HOVER = class_2960.method_60654("recipe_book/filter_enabled_highlighted");
   private static final class_2960 RECIPE_FILTER_OFF_HOVER = class_2960.method_60654("recipe_book/filter_disabled_highlighted");
   private static final class_2960 RECIPE_TAB = class_2960.method_60654("recipe_book/tab");
   private static final class_2960 RECIPE_TAB_SELECTED = class_2960.method_60654("recipe_book/tab_selected");
   private static final class_2960 RECIPE_SLOT_CRAFTABLE = class_2960.method_60654("recipe_book/slot_craftable");
   private static final class_2960 RECIPE_SLOT_UNCRAFTABLE = class_2960.method_60654("recipe_book/slot_uncraftable");
   private static final class_2960 RECIPE_PAGE_FORWARD = class_2960.method_60654("recipe_book/page_forward");
   private static final class_2960 RECIPE_PAGE_BACKWARD = class_2960.method_60654("recipe_book/page_backward");
   private static String cachedRecipeKey = null;
   private static List<GuiRecipeBookRenderer.RecipeIcon> cachedRecipeIcons = List.of();
   private static String cachedRecipeSearchQuery = null;
   private static Set<class_516> cachedRecipeSearchHits = null;

   private GuiRecipeBookRenderer() {
   }

   public static void drawRecipeButton(Batcher2D var0, GuiPovActionClip var1, String var2, float var3, int var4, int var5, float var6, float var7) {
      boolean var9 = var6 >= (float)var4 && var6 < (float)(var4 + 20) && var7 >= (float)var5 && var7 < (float)(var5 + 18);
      KeyframeChannel var10 = var1.getRecipeButton(var2);
      boolean var11 = GuiTextRenderer.sampleBool(var10, var3, false);
      KeyframeChannel var12 = var1.getMouseButtons(var2);
      int var13 = var12 != null && !var12.isEmpty() ? var12.interpolate(var3, 0) : 0;
      boolean var8 = var13 != 0 && !var9;
      boolean var15 = var10 != null && !var10.isEmpty() ? var9 || var11 && !var8 : var9;
      var0.getContext().method_52706(var15 ? RECIPE_BUTTON_HIGHLIGHTED : RECIPE_BUTTON, var4, var5, 20, 18);
   }

   public static void render(
      Batcher2D var0,
      GuiPovActionClip var1,
      ReplayKeyframes var2,
      String var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      int var11,
      float var12,
      float var13,
      float var14,
      GuiPointerHover var15
   ) {
      int var16 = recipeBookX(var6, var8, var10);
      int var17 = recipeBookY(var7, var9, var11);
      String var18 = GuiTextRenderer.sampleString(var1.getRecipeSearch(var3), var4, "");
      boolean var19 = GuiTextRenderer.sampleBool(var1.getRecipeShowing(var3), var4, false);
      int var20 = GuiTextRenderer.sampleInt(var1.getRecipeCategory(var3), var4, 0);
      var0.getContext().method_25302(RECIPE_BOOK_TEXTURE, var16, var17, 1, 1, 147, 166);
      boolean var21 = GuiTextRenderer.inBounds(var13, var14, var16 + 25, var17 + 13, 81, 14);
      boolean var22 = GuiTextRenderer.isSearchFocused(var1.getRecipeSearchFocus(var3), var4, var18, var21);
      GuiTextRenderer.drawSearchField(
         var0,
         var18,
         var16 + 25,
         var17 + 13,
         81,
         14,
         var22,
         true,
         var12,
         GuiTextRenderer.sampleInt(var1.getRecipeSearchSelStart(var3), var4, var18.length()),
         GuiTextRenderer.sampleInt(var1.getRecipeSearchSelEnd(var3), var4, var18.length())
      );
      if (GuiRecipeBook.hasCategories(var3)) {
         List var23 = GuiRecipeBook.visibleGroups(var3);
         int var24 = class_3532.method_15340(var20, 0, Math.max(0, var23.size() - 1));

         for (int var25 = 0; var25 < var23.size(); var25++) {
            int var26 = var16 - 30 - (var25 == var24 ? 2 : 0);
            int var27 = var17 + 3 + var25 * 27;
            var0.getContext().method_52706(var25 == var24 ? RECIPE_TAB_SELECTED : RECIPE_TAB, var26, var27, 35, 27);
         }
      }

      boolean var37 = GuiTextRenderer.inBounds(var13, var14, var16 + 110, var17 + 12, 26, 16);
      class_2960 var38 = var19 ? (var37 ? RECIPE_FILTER_ON_HOVER : RECIPE_FILTER_ON) : (var37 ? RECIPE_FILTER_OFF_HOVER : RECIPE_FILTER_OFF);
      var0.getContext().method_52706(var38, var16 + 110, var17 + 12, 26, 16);
      if (var37) {
         var15.widget = recipeFilterTooltip(var3, var19);
      }

      class_1662 var39 = buildRecipeMatcher(var1, var2, var3, var4, var5);
      List var40 = listRecipeIcons(var3, var20, var18, var19, var39, var4);
      int var41 = Math.max(1, class_3532.method_38788(var40.size(), 20));
      int var28 = class_3532.method_15340(GuiTextRenderer.sampleInt(var1.getRecipePage(var3), var4, 0), 0, var41 - 1);
      int var29 = var28 * 20;
      int var30 = Math.min(20, var40.size() - var29);

      for (int var31 = 0; var31 < var30; var31++) {
         int var32 = var31 % 5;
         int var33 = var31 / 5;
         int var34 = var16 + 11 + var32 * 25;
         int var35 = var17 + 31 + var33 * 25;
         GuiRecipeBookRenderer.RecipeIcon var36 = (GuiRecipeBookRenderer.RecipeIcon)var40.get(var29 + var31);
         var0.getContext().method_52706(var36.craftable ? RECIPE_SLOT_CRAFTABLE : RECIPE_SLOT_UNCRAFTABLE, var34, var35, 25, 25);
      }

      if (var41 > 1) {
         String var42 = var28 + 1 + "/" + var41;
         int var43 = class_310.method_1551().field_1772.method_1727(var42);
         int var44 = (int)(255.0F * var12) << 24 | 16777215;
         var0.text(var42, (float)(var16 + 73 - var43 / 2), (float)(var17 + 141), var44, false);
         if (var28 > 0) {
            var0.getContext().method_52706(RECIPE_PAGE_BACKWARD, var16 + 38, var17 + 137, 12, 17);
         }

         if (var28 < var41 - 1) {
            var0.getContext().method_52706(RECIPE_PAGE_FORWARD, var16 + 93, var17 + 137, 12, 17);
         }
      }
   }

   public static void renderItems(
      Batcher2D var0,
      GuiPovActionClip var1,
      ReplayKeyframes var2,
      String var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      int var11,
      float var12,
      float var13,
      GuiPointerHover var14
   ) {
      int var15 = recipeBookX(var6, var8, var10);
      int var16 = recipeBookY(var7, var9, var11);
      String var17 = GuiTextRenderer.sampleString(var1.getRecipeSearch(var3), var4, "");
      boolean var18 = GuiTextRenderer.sampleBool(var1.getRecipeShowing(var3), var4, false);
      int var19 = GuiTextRenderer.sampleInt(var1.getRecipeCategory(var3), var4, 0);
      class_308.method_24211();
      if (GuiRecipeBook.hasCategories(var3)) {
         List var20 = GuiRecipeBook.visibleGroups(var3);
         int var21 = class_3532.method_15340(var19, 0, Math.max(0, var20.size() - 1));

         for (int var22 = 0; var22 < var20.size(); var22++) {
            List var23 = ((class_314)var20.get(var22)).method_1623();
            if (!var23.isEmpty()) {
               int var24 = var15 - 30 - (var22 == var21 ? 2 : 0);
               int var25 = var16 + 3 + var22 * 27;
               var0.getContext().method_51448().method_22903();
               var0.getContext().method_51448().method_46416(0.0F, 0.0F, 100.0F);
               if (var23.size() == 1) {
                  var0.getContext().method_51427((class_1799)var23.get(0), var24 + 9, var25 + 5);
               } else {
                  var0.getContext().method_51427((class_1799)var23.get(0), var24 + 3, var25 + 5);
                  var0.getContext().method_51427((class_1799)var23.get(1), var24 + 14, var25 + 5);
               }

               var0.getContext().method_51448().method_22909();
            }
         }
      }

      class_1662 var32 = buildRecipeMatcher(var1, var2, var3, var4, var5);
      List var33 = listRecipeIcons(var3, var19, var17, var18, var32, var4);
      int var34 = Math.max(1, class_3532.method_38788(var33.size(), 20));
      int var35 = class_3532.method_15340(GuiTextRenderer.sampleInt(var1.getRecipePage(var3), var4, 0), 0, var34 - 1);
      int var36 = var35 * 20;
      int var37 = Math.min(20, var33.size() - var36);

      for (int var26 = 0; var26 < var37; var26++) {
         GuiRecipeBookRenderer.RecipeIcon var27 = (GuiRecipeBookRenderer.RecipeIcon)var33.get(var36 + var26);
         if (!var27.output.method_7960()) {
            int var28 = var26 % 5;
            int var29 = var26 / 5;
            int var30 = var15 + 11 + var28 * 25;
            int var31 = var16 + 31 + var29 * 25;
            var0.getContext().method_51448().method_22903();
            var0.getContext().method_51448().method_46416(0.0F, 0.0F, 100.0F);
            var0.getContext().method_51427(var27.output, var30 + 4, var31 + 4);
            var0.getContext().method_51448().method_22909();
            if (GuiTextRenderer.inBounds(var12, var13, var30, var31, 25, 25)) {
               var14.item = var27.output;
            }
         }
      }
   }

   private static int recipeBookX(float var0, float var1, int var2) {
      float var3 = ((float)var2 - 147.0F * var1) / 2.0F - 86.0F * var1;
      return Math.round((var3 - var0) / var1);
   }

   private static int recipeBookY(float var0, float var1, int var2) {
      float var3 = ((float)var2 - 166.0F * var1) / 2.0F;
      return Math.round((var3 - var0) / var1);
   }

   public static class_1799 renderGhosts(
      Batcher2D var0, GuiPovActionClip var1, ReplayKeyframes var2, String var3, float var4, float var5, float var6, float var7, float var8
   ) {
      String var10 = GuiTextRenderer.sampleString(var1.getRecipeSelected(var3), var4, "");
      if (var10 != null && !var10.isBlank()) {
         class_310 var11 = class_310.method_1551();
         if (var11.field_1687 == null) {
            return null;
         } else {
            class_2960 var12 = class_2960.method_12829(var10);
            class_8786 var13 = var12 == null ? null : (class_8786)var11.field_1687.method_8433().method_8130(var12).orElse(null);
            if (var13 == null) {
               return null;
            } else {
               class_1860 var14 = var13.comp_1933();
               class_5455 var15 = var11.field_1687.method_30349();
               class_1799 var16 = var14.method_8110(var15);
               GuiSlotSchema var17 = GuiSlotSchema.get(var3);
               class_1799[] var18 = new class_1799[]{null};
               GuiSlotSchema.Slot var9;
               if (var16 != null
                  && !var16.method_7960()
                  && (var9 = var17.slots.stream().filter(var0x -> "craft_result".equals(var0x.id()) || "result".equals(var0x.id())).findFirst().orElse(null))
                     != null
                  && GuiSlotRenderer.isSlotEmpty(var1, var3, var9.id(), var4)) {
                  drawRecipeGhostSlot(var0, var16, var9.x(), var9.y(), "crafting_table".equals(var3) || GuiRecipeBook.isFurnace(var3), true);
                  if (GuiTextRenderer.inBounds(var7, var8, var9.x(), var9.y(), 16, 16)) {
                     var18[0] = var16;
                  }
               }

               class_2952 var19 = (var8x, var9x, var10x, var11x, var12x) -> {
                  if (!var8x.method_8103()) {
                     GuiSlotSchema.Slot var14x = var17.slotByHandlerIndex(var9x);
                     if (var14x != null && GuiSlotRenderer.isSlotEmpty(var1, var3, var14x.id(), var4)) {
                        class_1799[] var15x = var8x.method_8105();
                        if (var15x.length != 0) {
                           drawRecipeGhostSlot(var0, var15x[0], var14x.x(), var14x.y(), false, false);
                           if (GuiTextRenderer.inBounds(var7, var8, var14x.x(), var14x.y(), 16, 16)) {
                              var18[0] = var15x[0];
                           }
                        }
                     }
                  }
               };
               var19.method_12816(
                  GuiRecipeBook.gridWidth(var3), GuiRecipeBook.gridHeight(var3), GuiRecipeBook.resultSlotIndex(var3), var13, var14.method_8117().iterator(), 0
               );
               return var18[0];
            }
         }
      } else {
         return null;
      }
   }

   private static void drawRecipeGhostSlot(Batcher2D var0, class_1799 var1, int var2, int var3, boolean var4, boolean var5) {
      if (var4) {
         var0.getContext().method_25294(var2 - 4, var3 - 4, var2 + 20, var3 + 20, 822018048);
      } else {
         var0.getContext().method_25294(var2, var3, var2 + 16, var3 + 16, 822018048);
      }

      var0.getContext().method_51445(var1, var2, var3);
      var0.getContext().method_51739(class_1921.method_51787(), var2, var3, var2 + 16, var3 + 16, 822083583);
      if (var5) {
         var0.getContext().method_51431(class_310.method_1551().field_1772, var1, var2, var3);
      }
   }

   private static class_1662 buildRecipeMatcher(GuiPovActionClip var0, ReplayKeyframes var1, String var2, float var3, float var4) {
      class_1662 var6 = new class_1662();
      GuiSlotSchema var7 = GuiSlotSchema.get(var2);
      RecordedHudData var8 = null;
      if (var1 instanceof ReplayKeyframesPovAccess var9) {
         var8 = var9.bbsPov$getHud();
      }

      class_310 var14 = class_310.method_1551();
      if (var8 == null && var14.field_1724 != null) {
         var14.field_1724.method_31548().method_7387(var6);
         if (var14.field_1724.field_7512 instanceof class_1729 var16) {
            var16.method_7654(var6);
         }

         return var6;
      } else {
         if (var7.playerInventory && var8 != null) {
            for (int var5 = 0; var5 < Math.min(27, var8.inventory.size()); var5++) {
               var6.method_7404(sampleSlotStack(var8.inventory.get(var5), var4));
            }
         }

         if (var1 != null && var1.hotbar != null) {
            for (int var13 = 0; var13 < Math.min(9, var1.hotbar.size()); var13++) {
               var6.method_7404(sampleSlotStack(var1.hotbar.get(var13), var4));
            }
         }

         for (GuiSlotSchema.Slot var11 : var7.slots) {
            String var12 = var11.id();
            if (!"craft_result".equals(var12)
               && !"result".equals(var12)
               && !var12.startsWith("armor_")
               && !"offhand".equals(var12)
               && (var12.startsWith("craft_") || "input".equals(var12) || "fuel".equals(var12))) {
               var6.method_7400(GuiSlotRenderer.sampleSlot(var0, var2, var12, var3));
            }
         }

         return var6;
      }
   }

   private static class_1799 sampleSlotStack(KeyframeChannel<class_1799> var0, float var1) {
      class_1799 var2 = var0 != null && !var0.isEmpty() ? var0.interpolate(var1, class_1799.field_8037) : class_1799.field_8037;
      return var2 == null ? class_1799.field_8037 : var2;
   }

   private static List<GuiRecipeBookRenderer.RecipeIcon> listRecipeIcons(String var0, int var1, String var2, boolean var3, class_1662 var4, float var5) {
      class_310 var6 = class_310.method_1551();
      if (var6.field_1687 != null && var6.field_1724 != null) {
         String var7 = var2 == null ? "" : var2.trim().toLowerCase(Locale.ROOT);
         String var8 = var0 + ":" + var1 + ":" + var7 + ":" + var3 + ":" + (int)var5;
         if (var8.equals(cachedRecipeKey)) {
            return cachedRecipeIcons;
         } else {
            ArrayList var9 = new ArrayList();
            class_5455 var10 = var6.field_1687.method_30349();
            List var11 = GuiRecipeBook.visibleGroups(var0);
            class_314 var12 = var11.isEmpty() ? class_314.field_1809 : (class_314)var11.get(class_3532.method_15340(var1, 0, var11.size() - 1));
            class_299 var13 = var6.field_1724.method_3130();
            List var14 = var13.method_1396(var12);
            Set var15 = recipeSearchHits(var6, var7);
            int var16 = GuiRecipeBook.gridWidth(var0);
            int var17 = GuiRecipeBook.gridHeight(var0);

            for (class_516 var19 : var14) {
               var19.method_2647(var13);
               var19.method_2649(var4, var16, var17, var13);
               class_1799 var21;
               List var22;
               if (var19.method_2652()
                  && var19.method_2657()
                  && (!var3 || var19.method_2655())
                  && (var15 == null || var15.contains(var19))
                  && (var22 = var19.method_2651(false)) != null
                  && !var22.isEmpty()
                  && (var21 = ((class_8786)var22.get(0)).comp_1933().method_8110(var10)) != null
                  && !var21.method_7960()) {
                  var9.add(new GuiRecipeBookRenderer.RecipeIcon(var21, var19.method_2655()));
               }
            }

            cachedRecipeKey = var8;
            cachedRecipeIcons = var9;
            return var9;
         }
      } else {
         return List.of();
      }
   }

   private static Set<class_516> recipeSearchHits(class_310 var0, String var1) {
      if (var1 == null || var1.isEmpty()) {
         return null;
      } else if (var1.equals(cachedRecipeSearchQuery)) {
         return cachedRecipeSearchHits;
      } else {
         try {
            class_1129 var2 = var0.method_1562().method_60347().method_60364();
            if (var2 != null) {
               HashSet var3 = new HashSet(var2.method_4810(var1));
               cachedRecipeSearchQuery = var1;
               cachedRecipeSearchHits = var3;
               return var3;
            }
         } catch (Exception var4) {
         }

         return null;
      }
   }

   private static class_2561 recipeFilterTooltip(String var0, boolean var1) {
      if (!var1) {
         return class_2561.method_43471("gui.recipebook.toggleRecipes.all");
      } else {
         String var2 = switch (var0) {
            case "furnace" -> "gui.recipebook.toggleRecipes.smeltable";
            case "blast_furnace" -> "gui.recipebook.toggleRecipes.blastable";
            case "smoker" -> "gui.recipebook.toggleRecipes.smokable";
            default -> "gui.recipebook.toggleRecipes.craftable";
         };
         return class_2561.method_43471(var2);
      }
   }

   private static record RecipeIcon(class_1799 output, boolean craftable) {
   }
}
