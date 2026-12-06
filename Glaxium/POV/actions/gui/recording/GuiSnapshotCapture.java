package Glaxium.POV.actions.gui.recording;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.CreativeInventoryTabs;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.data.AnvilSnapshot;
import Glaxium.POV.actions.gui.data.BeaconSnapshot;
import Glaxium.POV.actions.gui.data.BookSnapshot;
import Glaxium.POV.actions.gui.data.BrewingSnapshot;
import Glaxium.POV.actions.gui.data.CreativeSnapshot;
import Glaxium.POV.actions.gui.data.EnchantmentSnapshot;
import Glaxium.POV.actions.gui.data.FurnaceSnapshot;
import Glaxium.POV.actions.gui.data.GamemodeSnapshot;
import Glaxium.POV.actions.gui.data.GuiCapture;
import Glaxium.POV.actions.gui.data.GuiSnapshot;
import Glaxium.POV.actions.gui.data.LoomSnapshot;
import Glaxium.POV.actions.gui.data.MerchantSnapshot;
import Glaxium.POV.actions.gui.data.MountSnapshot;
import Glaxium.POV.actions.gui.data.RecipeBookSnapshot;
import Glaxium.POV.actions.gui.data.StonecutterSnapshot;
import Glaxium.POV.actions.gui.schema.GuiTypeResolver;
import Glaxium.POV.integration.access.minecraft.BeaconScreenPovAccess;
import Glaxium.POV.integration.access.minecraft.BookEditScreenPovAccess;
import Glaxium.POV.integration.access.minecraft.BookScreenPovAccess;
import Glaxium.POV.integration.access.minecraft.GameModeSelectionScreenPovAccess;
import Glaxium.POV.integration.access.minecraft.HandledScreenPovAccess;
import Glaxium.POV.integration.access.minecraft.HorseScreenPovAccess;
import Glaxium.POV.integration.access.minecraft.MerchantScreenPovAccess;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_1492;
import net.minecraft.class_1496;
import net.minecraft.class_1498;
import net.minecraft.class_1646;
import net.minecraft.class_1703;
import net.minecraft.class_1704;
import net.minecraft.class_1708;
import net.minecraft.class_1720;
import net.minecraft.class_1728;
import net.minecraft.class_1729;
import net.minecraft.class_1735;
import net.minecraft.class_1761;
import net.minecraft.class_1799;
import net.minecraft.class_1916;
import net.minecraft.class_1934;
import net.minecraft.class_2561;
import net.minecraft.class_299;
import net.minecraft.class_310;
import net.minecraft.class_3728;
import net.minecraft.class_3850;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_492;
import net.minecraft.class_507;
import net.minecraft.class_518;
import net.minecraft.class_5348;
import net.minecraft.class_5421;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import net.minecraft.class_1761.class_7916;
import net.minecraft.class_2561.class_2562;
import net.minecraft.class_3872.class_3931;

public final class GuiSnapshotCapture {
   private static AnvilSnapshot anvilCache;
   private static CreativeSnapshot creativeCache;
   private static LoomSnapshot loomCache;
   private static StonecutterSnapshot stonecutterCache;
   private static EnchantmentSnapshot enchantmentCache;
   private static RecipeBookSnapshot recipeBookCache = new RecipeBookSnapshot(false, "", false, 0, "", 0, false, false, 0, 0);

   private GuiSnapshotCapture() {
   }

   public static void updateAnvil(String var0, boolean var1, int var2, int var3, boolean var4) {
      anvilCache = new AnvilSnapshot(var0, var1, var2, var3, var4);
   }

   public static void updateCreative(class_1761 var0, float var1, String var2, int var3, boolean var4, int var5, int var6) {
      List var8 = CreativeInventoryTabs.groups();
      int var9 = var8.indexOf(var0);
      int var10 = var9 < 0 ? 0 : var9;
      float var11 = Math.max(0.0F, Math.min(1.0F, var1));
      String var12 = var2 == null ? "" : var2;
      int var13 = Math.max(0, var3);
      boolean var7 = var0 != null && var0.method_47312() == class_7916.field_41053;
      int var15 = var0 == null ? 0 : (var0.method_47312() == class_7916.field_41055 ? var0.method_45414().size() : var0.method_47313().size());
      int var16 = Math.max(5, (var15 + 8) / 9);
      int var17 = Math.round(var11 * (float)Math.max(0, var16 - 5));
      creativeCache = new CreativeSnapshot(var10, var11, var12, var13, var7, var17, var4, var5, var6);
   }

   public static void resetCreative() {
      creativeCache = null;
   }

   public static void resetScreenCaches() {
      creativeCache = null;
      anvilCache = null;
      loomCache = null;
      stonecutterCache = null;
      enchantmentCache = null;
   }

   public static void updateLoom(int var0) {
      loomCache = new LoomSnapshot(var0);
   }

   public static void updateStonecutter(int var0) {
      stonecutterCache = new StonecutterSnapshot(Math.max(0, var0 / 4));
   }

   public static void updateEnchantment(int[] var0, int[] var1, int[] var2, int var3, int var4, boolean var5, float var6) {
      enchantmentCache = new EnchantmentSnapshot(EnchantmentSnapshot.pack(var0, var1, var2), var3, var4, var5, var6);
   }

   public static void updateRecipeBook(boolean var0, String var1, boolean var2, int var3, String var4, int var5, boolean var6, int var7, int var8) {
      RecipeBookSnapshot var9 = recipeBookCache;
      recipeBookCache = new RecipeBookSnapshot(var0, var1, var2, var3, var4, var5, var9 == null ? false : var9.buttonSelected, var6, var7, var8);
   }

   public static void updateRecipeBook(boolean var0, String var1, boolean var2, int var3, String var4, boolean var5, int var6, int var7) {
      updateRecipeBook(var0, var1, var2, var3, var4, recipeBookCache == null ? 0 : recipeBookCache.page, var5, var6, var7);
   }

   public static void updateRecipePage(int var0) {
      RecipeBookSnapshot var1 = recipeBookCache;
      if (var1 == null) {
         recipeBookCache = new RecipeBookSnapshot(false, "", false, 0, "", Math.max(0, var0), false, false, 0, 0);
      } else {
         recipeBookCache = new RecipeBookSnapshot(
            var1.open,
            var1.search,
            var1.showing,
            var1.category,
            var1.selected,
            var0,
            var1.buttonSelected,
            var1.searchFocused,
            var1.searchSelStart,
            var1.searchSelEnd
         );
      }
   }

   public static void updateRecipeButton(boolean var0) {
      RecipeBookSnapshot var1 = recipeBookCache;
      if (var1 == null) {
         recipeBookCache = new RecipeBookSnapshot(false, "", false, 0, "", 0, var0, false, 0, 0);
      } else {
         recipeBookCache = new RecipeBookSnapshot(
            var1.open, var1.search, var1.showing, var1.category, var1.selected, var1.page, var0, var1.searchFocused, var1.searchSelStart, var1.searchSelEnd
         );
      }
   }

   public static GuiCapture capture(class_437 var0, int var1, int var2) {
      String var3 = GuiTypeResolver.resolve(var0);
      return var3 == null ? null : captureTyped(var0, var3, var1, var2);
   }

   public static GuiCapture captureOrInventory(class_465<?> var0, int var1, int var2) {
      String var3 = GuiTypeResolver.resolveOrInventory(var0);
      return captureTyped(var0, var3, var1, var2);
   }

   private static GuiCapture captureTyped(class_437 var0, String var1, int var2, int var3) {
      class_310 var4 = class_310.method_1551();
      double var5 = var4.field_1729.method_1603() * (double)var2 / (double)var4.method_22683().method_4480();
      double var7 = var4.field_1729.method_1604() * (double)var3 / (double)var4.method_22683().method_4507();
      float var9 = (float)((var5 - (double)var2 / 2.0) / 2.0);
      float var10 = (float)(((double)var3 / 2.0 - var7) / 2.0);
      LinkedHashMap var11 = new LinkedHashMap();
      class_1799 var12 = class_1799.field_8037;
      boolean var13 = false;
      String var14 = "";
      List var15 = List.of();
      if (var0 instanceof class_465 var16) {
         Object var17 = var16.method_17577();
         if ("creative_inventory".equals(var1) && creativeCache != null && creativeCache.inventoryTab && var4.field_1724 != null) {
            var17 = var4.field_1724.field_7498;
         }

         if (var17 != null) {
            GuiSlotSchema var20 = GuiSlotSchema.get(var1);
            if (var20 != null && var20.slots != null) {
               for (GuiSlotSchema.Slot var22 : var20.slots) {
                  if (var22.handlerIndex() >= 0 && var22.handlerIndex() < ((class_1703)var17).field_7761.size()) {
                     class_1799 var23 = ((class_1735)((class_1703)var17).field_7761.get(var22.handlerIndex())).method_7677();
                     var11.put(var22.id(), var23 == null ? class_1799.field_8037 : var23.method_7972());
                  }
               }
            }

            class_1799 var19;
            var12 = (var19 = ((class_1703)var17).method_34255()) == null ? class_1799.field_8037 : var19.method_7972();
            HandledScreenPovAccess var18;
            HandledScreenPovAccess var25 = var16 instanceof HandledScreenPovAccess ? (var18 = (HandledScreenPovAccess)var16) : null;
            var13 = var25 != null
               && var25.bbsPov$isCursorDragging()
               && var25.bbsPov$getCursorDragSlots() != null
               && var25.bbsPov$getCursorDragSlots().size() > 1;
            if (var13) {
               var12 = var12.method_7960() ? class_1799.field_8037 : var12.method_46651(Math.max(0, var25.bbsPov$getDraggedStackRemainder()));
               var15 = GuiSlotDragPreview.keys(var25.bbsPov$getCursorDragSlots(), var1);
               var14 = GuiSlotDragPreview.encode(var25.bbsPov$getHeldButtonType(), var19 == null ? 0 : var19.method_7947(), var19, var15);
            }
         }
      }

      GuiSnapshot var24 = new GuiSnapshot(var1, var9, var10, true, var12, var13, var14, var11, var15);
      return new GuiCapture(
         var24,
         "anvil".equals(var1) ? anvilCache : null,
         "creative_inventory".equals(var1) ? creativeCache : null,
         "loom".equals(var1) ? loomCache : null,
         "stonecutter".equals(var1) ? stonecutterCache : null,
         "enchanting_table".equals(var1) ? enchantmentCache : null,
         captureBeacon(var0, var1),
         GuiRecipeBook.supports(var1) ? captureRecipeBook(var0, var1) : null,
         captureMerchant(var0, var1),
         captureBook(var0, var1),
         captureMount(var0, var1),
         captureGamemode(var0, var1),
         captureFurnace(var0, var1),
         captureBrewing(var0, var1)
      );
   }

   private static RecipeBookSnapshot captureRecipeBook(class_437 var0, String var1) {
      RecipeBookSnapshot var5 = recipeBookCache == null ? new RecipeBookSnapshot(false, "", false, 0, "", 0, false, false, 0, 0) : recipeBookCache;
      boolean var6 = var5.open;
      boolean var7 = var5.showing;
      class_310 var8 = class_310.method_1551();
      if (var8.field_1724 != null) {
         class_299 var11 = var8.field_1724.method_3130();
         class_5421 var12 = GuiRecipeBook.category(var1);
         var6 = var11.method_14887(var12);
         var7 = var11.method_30176(var12);
         class_465 var9;
         class_1703 var10;
         if (var0 instanceof class_465 && (var10 = (var9 = (class_465)var0).method_17577()) instanceof class_1729) {
            class_1729 var13 = (class_1729)var10;
            var7 = var11.method_14880(var13);
         }
      }

      class_518 var3;
      class_507 var4;
      if (var0 instanceof class_518 && (var4 = (var3 = (class_518)var0).method_2659()) != null) {
         var6 = var4.method_2605();
      }

      RecipeBookSnapshot var2;
      recipeBookCache = var2 = new RecipeBookSnapshot(
         var6, var5.search, var7, var5.category, var5.selected, var5.page, var5.buttonSelected, var5.searchFocused, var5.searchSelStart, var5.searchSelEnd
      );
      return var2;
   }

   private static BeaconSnapshot captureBeacon(class_437 var0, String var1) {
      class_465 var4;
      class_1703 var5;
      if ("beacon".equals(var1) && var0 instanceof class_465 && (var5 = (var4 = (class_465)var0).method_17577()) instanceof class_1704) {
         class_1704 var6 = (class_1704)var5;
         class_6880 var2;
         class_6880 var3;
         if (var4 instanceof BeaconScreenPovAccess var7) {
            var3 = var7.bbsPov$getPrimaryEffect();
            var2 = var7.bbsPov$getSecondaryEffect();
         } else {
            var3 = var6.method_17374();
            var2 = var6.method_17375();
         }

         int var8 = var2 == class_1294.field_5924 ? 1 : (var2 != null && var2 == var3 ? 2 : 0);
         return new BeaconSnapshot(beaconPrimaryIndex(var3), var8, var6.method_17373());
      } else {
         return null;
      }
   }

   private static MerchantSnapshot captureMerchant(class_437 var0, String var1) {
      if ("villager".equals(var1) && var0 instanceof class_492 var2) {
         class_1728 var3 = (class_1728)var2.method_17577();
         int var4 = var2 instanceof MerchantScreenPovAccess var5 ? var5.bbsPov$getIndexStartOffset() : 0;
         int var16 = var2 instanceof MerchantScreenPovAccess var6 ? var6.bbsPov$getSelectedIndex() : 0;
         class_1916 var17 = var3.method_17438();
         int var7 = var3.method_19258();
         int var8 = var3.method_19254();
         boolean var9 = var3.method_19259();
         String var10 = var2.method_25440() != null ? var2.method_25440().getString() : "";
         int var11 = 1;
         class_310 var12 = class_310.method_1551();
         if (var12.field_1692 instanceof class_1646 var14) {
            class_3850 var15 = var14.method_7231();
            var11 = class_7923.field_41195.method_10206(var15.method_16924());
         }

         return MerchantSnapshot.fromOffers(var17, var11, var7, var8, var16, var4, var10, var9);
      } else {
         return null;
      }
   }

   private static BookSnapshot captureBook(class_437 var0, String var1) {
      if (!"book".equals(var1)) {
         return null;
      } else {
         class_746 var3 = class_310.method_1551().field_1724;
         String var2 = var3 != null ? var3.method_5477().getString() : "";
         if (var0 instanceof BookEditScreenPovAccess var12) {
            boolean var13 = var12.bbsPov$isSigning();
            class_3728 var14 = var13 ? var12.bbsPov$getTitleSelection() : var12.bbsPov$getPageSelection();
            return new BookSnapshot(
               true,
               var13,
               var12.bbsPov$getCurrentPage(),
               BookSnapshot.pack(var12.bbsPov$getPages()),
               var12.bbsPov$getTitle(),
               var2,
               var14 == null ? 0 : var14.method_16201(),
               var14 == null ? 0 : var14.method_16203()
            );
         } else if (var0 instanceof BookScreenPovAccess var5) {
            class_3931 var6 = var5.bbsPov$getContents();
            ArrayList var7 = new ArrayList();
            int var8 = var6 == null ? 0 : var6.method_17560();

            for (int var9 = 0; var9 < var8; var9++) {
               class_5348 var10 = var6.method_17563(var9);
               if (var10 instanceof class_2561 var11) {
                  var7.add(class_2562.method_10867(var11, class_310.method_1551().field_1687.method_30349()));
               } else {
                  var7.add(var10 == null ? "" : var10.getString());
               }
            }

            return new BookSnapshot(false, false, var5.bbsPov$getPageIndex(), BookSnapshot.pack(var7), "", var2, 0, 0);
         } else {
            return null;
         }
      }
   }

   private static MountSnapshot captureMount(class_437 var0, String var1) {
      if (("horse".equals(var1) || "donkey".equals(var1)) && var0 instanceof class_465 var3) {
         class_1496 var2;
         if (var3 instanceof HorseScreenPovAccess var4) {
            var2 = var4.bbsPov$getEntity();
         } else {
            var2 = null;
         }

         int var5 = 0;
         boolean var6 = false;
         if ("horse".equals(var1) && var2 instanceof class_1498 var7) {
            var5 = GuiPovActionClip.unpackHorseVariant(var7.method_27077().method_27082(), var7.method_27078().method_27079());
         }

         if ("donkey".equals(var1) && var2 instanceof class_1492 var8) {
            var6 = var8.method_6703();
         }

         return new MountSnapshot(var5, var6);
      } else {
         return null;
      }
   }

   private static GamemodeSnapshot captureGamemode(class_437 var0, String var1) {
      if (!"gamemode_switcher".equals(var1)) {
         return null;
      } else {
         byte var2 = 0;
         if (var0 instanceof GameModeSelectionScreenPovAccess var3) {
            Object var4 = var3.bbsPov$getGameMode();
            if (var4 != null) {
               String var5 = var4.toString();
               if ("CREATIVE".equals(var5)) {
                  var2 = 1;
               } else if ("ADVENTURE".equals(var5)) {
                  var2 = 2;
               } else if ("SPECTATOR".equals(var5)) {
                  var2 = 3;
               }
            }
         } else if (class_310.method_1551().field_1761 != null) {
            class_1934 var6 = class_310.method_1551().field_1761.method_2920();
            if (var6 == class_1934.field_9220) {
               var2 = 1;
            } else if (var6 == class_1934.field_9216) {
               var2 = 2;
            } else if (var6 == class_1934.field_9219) {
               var2 = 3;
            }
         }

         return new GamemodeSnapshot(var2);
      }
   }

   private static FurnaceSnapshot captureFurnace(class_437 var0, String var1) {
      class_465 var2;
      class_1703 var3;
      if (GuiRecipeBook.isFurnace(var1) && var0 instanceof class_465 && (var3 = (var2 = (class_465)var0).method_17577()) instanceof class_1720) {
         class_1720 var4 = (class_1720)var3;
         return new FurnaceSnapshot(var4.method_17365() ? var4.method_17364() : 0.0F, var4.method_17363());
      } else {
         return null;
      }
   }

   private static BrewingSnapshot captureBrewing(class_437 var0, String var1) {
      class_465 var2;
      class_1703 var3;
      if ("brewing_stand".equals(var1) && var0 instanceof class_465 && (var3 = (var2 = (class_465)var0).method_17577()) instanceof class_1708) {
         class_1708 var4 = (class_1708)var3;
         int var5 = var4.method_17378();
         return new BrewingSnapshot(var5 > 0 ? 1.0F - (float)var5 / 400.0F : 0.0F, (float)var4.method_17377() / 20.0F, var5 > 0);
      } else {
         return null;
      }
   }

   private static int beaconPrimaryIndex(class_6880<class_1291> var0) {
      if (var0 == class_1294.field_5904) {
         return 1;
      } else if (var0 == class_1294.field_5917) {
         return 2;
      } else if (var0 == class_1294.field_5907) {
         return 3;
      } else if (var0 == class_1294.field_5913) {
         return 4;
      } else {
         return var0 == class_1294.field_5910 ? 5 : 0;
      }
   }
}
