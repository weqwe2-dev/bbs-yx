package Glaxium.POV.actions.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

public final class GuiTypeEntry {
   private static final Map<String, GuiTypeEntry> REGISTRY = new LinkedHashMap<>();
   private static final List<GuiTypeEntry> ALL_ENTRIES = new ArrayList<>();
   public final String id;
   public final String name;
   public final String category;
   public final class_2960 texture;
   public final int u;
   public final int v;
   public final int regionWidth;
   public final int regionHeight;
   public final int textureWidth;
   public final int textureHeight;
   public final String title;
   public final int titleX;
   public final int titleY;
   public final int inventoryTitleX;
   public final int inventoryTitleY;
   public static final GuiTypeEntry INVENTORY = register(
      "inventory", "Inventory", "Player", "textures/gui/container/inventory.png", 0, 0, 176, 166, 256, 256, "Crafting", 97, 6
   );
   public static final GuiTypeEntry CREATIVE = register(
      "creative_inventory", "Creative Inventory", "Player", "textures/gui/container/creative_inventory/tab_items.png", 0, 0, 195, 136, 256, 256, "", 0, 0
   );
   public static final GuiTypeEntry CRAFTING_TABLE = register(
      "crafting_table", "Crafting Table", "Crafting", "textures/gui/container/crafting_table.png", 0, 0, 176, 166, 256, 256, "Crafting", 29, 6
   );
   public static final GuiTypeEntry ANVIL = register(
      "anvil", "Anvil", "Crafting", "textures/gui/container/anvil.png", 0, 0, 176, 166, 256, 256, "Repair & Name", 60, 6
   );
   public static final GuiTypeEntry SMITHING_TABLE = register(
      "smithing_table", "Smithing Table", "Crafting", "textures/gui/container/smithing.png", 0, 0, 176, 166, 256, 256, "Upgrade Gear", 44, 15
   );
   public static final GuiTypeEntry GRINDSTONE = register(
      "grindstone", "Grindstone", "Crafting", "textures/gui/container/grindstone.png", 0, 0, 176, 166, 256, 256, "Repair & Disenchant", 8, 6
   );
   public static final GuiTypeEntry STONECUTTER = register(
      "stonecutter", "Stonecutter", "Crafting", "textures/gui/container/stonecutter.png", 0, 0, 176, 166, 256, 256, "Stonecutter", 8, 6
   );
   public static final GuiTypeEntry CARTOGRAPHY_TABLE = register(
      "cartography_table", "Cartography Table", "Crafting", "textures/gui/container/cartography_table.png", 0, 0, 176, 166, 256, 256, "Cartography Table", 8, 4
   );
   public static final GuiTypeEntry LOOM = register("loom", "Loom", "Crafting", "textures/gui/container/loom.png", 0, 0, 176, 166, 256, 256, "Loom", 8, 6);
   public static final GuiTypeEntry FURNACE = register(
      "furnace", "Furnace", "Smelting", "textures/gui/container/furnace.png", 0, 0, 176, 166, 256, 256, "Furnace", -1, 6
   );
   public static final GuiTypeEntry BLAST_FURNACE = register(
      "blast_furnace", "Blast Furnace", "Smelting", "textures/gui/container/blast_furnace.png", 0, 0, 176, 166, 256, 256, "Blast Furnace", -1, 6
   );
   public static final GuiTypeEntry SMOKER = register(
      "smoker", "Smoker", "Smelting", "textures/gui/container/smoker.png", 0, 0, 176, 166, 256, 256, "Smoker", -1, 6
   );
   public static final GuiTypeEntry BREWING_STAND = register(
      "brewing_stand", "Brewing Stand", "Brewing", "textures/gui/container/brewing_stand.png", 0, 0, 176, 166, 256, 256, "Brewing Stand", -1, 6
   );
   public static final GuiTypeEntry CHEST_SMALL = register(
      "chest", "Chest (Small 9x3)", "Containers", "textures/gui/container/generic_54.png", 0, 0, 176, 168, 256, 256, "Chest", 8, 6
   );
   public static final GuiTypeEntry CHEST_LARGE = register(
      "large_chest", "Chest (Large 9x6)", "Containers", "textures/gui/container/generic_54.png", 0, 0, 176, 222, 256, 256, "Large Chest", 8, 6
   );
   public static final GuiTypeEntry BARREL = register(
      "barrel", "Barrel", "Containers", "textures/gui/container/generic_54.png", 0, 0, 176, 168, 256, 256, "Barrel", 8, 6
   );
   public static final GuiTypeEntry ENDER_CHEST = register(
      "ender_chest", "Ender Chest", "Containers", "textures/gui/container/generic_54.png", 0, 0, 176, 168, 256, 256, "Ender Chest", 8, 6
   );
   public static final GuiTypeEntry SHULKER_BOX = register(
      "shulker_box", "Shulker Box", "Containers", "textures/gui/container/shulker_box.png", 0, 0, 176, 166, 256, 256, "Shulker Box", 8, 6
   );
   public static final GuiTypeEntry HOPPER = register(
      "hopper", "Hopper", "Containers", "textures/gui/container/hopper.png", 0, 0, 176, 133, 256, 256, "Item Hopper", 8, 6
   );
   public static final GuiTypeEntry DISPENSER = register(
      "dispenser", "Dispenser", "Redstone", "textures/gui/container/dispenser.png", 0, 0, 176, 166, 256, 256, "Dispenser", -1, 6
   );
   public static final GuiTypeEntry DROPPER = register(
      "dropper", "Dropper", "Redstone", "textures/gui/container/dispenser.png", 0, 0, 176, 166, 256, 256, "Dropper", -1, 6
   );
   public static final GuiTypeEntry ENCHANTING_TABLE = register(
      "enchanting_table", "Enchanting Table", "Enchanting", "textures/gui/container/enchanting_table.png", 0, 0, 176, 166, 256, 256, "Enchant", 8, 5
   );
   public static final GuiTypeEntry BEACON = register("beacon", "Beacon", "Special", "textures/gui/container/beacon.png", 0, 0, 230, 219, 256, 256, "", 0, 0);
   public static final GuiTypeEntry VILLAGER = register(
      "villager", "Villager Trading", "Trading", "textures/gui/container/villager.png", 0, 0, 276, 166, 512, 256, "Merchant", 136, 6
   );
   public static final GuiTypeEntry HORSE = register(
      "horse", "Horse Inventory", "Entities", "textures/gui/container/horse.png", 0, 0, 176, 166, 256, 256, "Horse", 8, 6
   );
   public static final GuiTypeEntry DONKEY = register(
      "donkey", "Donkey Inventory", "Entities", "textures/gui/container/horse.png", 0, 0, 176, 166, 256, 256, "Donkey", 8, 6
   );
   public static final int BOOK_SCREEN_Y = 2;
   public static final GuiTypeEntry BOOK = register("book", "Book", "Special", "textures/gui/book.png", 0, 0, 192, 220, 256, 256, "", 0, 0);
   public static final GuiTypeEntry GAMEMODE_SWITCHER = register(
      "gamemode_switcher", "Gamemode Switcher", "Special", "textures/gui/container/gamemode_switcher.png", 0, 0, 125, 75, 128, 128, "", 0, 0
   );

   public GuiTypeEntry(
      String var1, String var2, String var3, class_2960 var4, int var5, int var6, int var7, int var8, int var9, int var10, String var11, int var12, int var13
   ) {
      this.id = var1;
      this.name = var2;
      this.category = var3;
      this.texture = var4;
      this.u = var5;
      this.v = var6;
      this.regionWidth = var7;
      this.regionHeight = var8;
      this.textureWidth = var9;
      this.textureHeight = var10;
      this.title = var11;
      this.titleX = var12;
      this.titleY = var13;
      this.inventoryTitleX = inventoryTitleX(var1);
      this.inventoryTitleY = this.inventoryTitleX < 0 ? -1 : var8 - 94;
   }

   private static int inventoryTitleX(String var0) {
      return switch (var0) {
         case "inventory", "creative_inventory", "beacon", "book", "gamemode_switcher" -> -1;
         case "villager" -> 107;
         default -> 8;
      };
   }

   public class_1799 getIcon() {
      String var1 = this.id;

      return switch (var1) {
         case "inventory" -> new class_1799(class_1802.field_8106);
         case "creative_inventory" -> new class_1799(class_1802.field_8251);
         case "crafting_table" -> new class_1799(class_1802.field_8465);
         case "anvil" -> new class_1799(class_1802.field_8782);
         case "smithing_table" -> new class_1799(class_1802.field_16308);
         case "grindstone" -> new class_1799(class_1802.field_16311);
         case "stonecutter" -> new class_1799(class_1802.field_16305);
         case "cartography_table" -> new class_1799(class_1802.field_16313);
         case "loom" -> new class_1799(class_1802.field_8772);
         case "furnace" -> new class_1799(class_1802.field_8732);
         case "blast_furnace" -> new class_1799(class_1802.field_16306);
         case "smoker" -> new class_1799(class_1802.field_16309);
         case "brewing_stand" -> new class_1799(class_1802.field_8740);
         case "chest", "large_chest" -> new class_1799(class_1802.field_8106);
         case "barrel" -> new class_1799(class_1802.field_16307);
         case "ender_chest" -> new class_1799(class_1802.field_8466);
         case "shulker_box" -> new class_1799(class_1802.field_8545);
         case "hopper" -> new class_1799(class_1802.field_8239);
         case "dispenser" -> new class_1799(class_1802.field_8357);
         case "dropper" -> new class_1799(class_1802.field_8878);
         case "enchanting_table" -> new class_1799(class_1802.field_8657);
         case "beacon" -> new class_1799(class_1802.field_8668);
         case "villager" -> new class_1799(class_1802.field_8687);
         case "horse" -> new class_1799(class_1802.field_8175);
         case "donkey" -> new class_1799(class_1802.field_8106);
         case "book" -> new class_1799(class_1802.field_8674);
         case "gamemode_switcher" -> new class_1799(class_1802.field_8866);
         default -> new class_1799(class_1802.field_8106);
      };
   }

   public static int getCategoryColor(String var0) {
      String var1 = var0 == null ? "" : var0;

      return switch (var1) {
         case "Player" -> -13928234;
         case "Crafting" -> -2525148;
         case "Smelting" -> -2078682;
         case "Brewing" -> -6735144;
         case "Containers" -> -7577031;
         case "Redstone" -> -2742232;
         case "Enchanting" -> -4708680;
         case "Special" -> -2843885;
         case "Trading" -> -14305204;
         case "Entities" -> -6269924;
         default -> -7829368;
      };
   }

   public static GuiTypeEntry register(
      String var0, String var1, String var2, String var3, int var4, int var5, int var6, int var7, int var8, int var9, String var10, int var11, int var12
   ) {
      class_2960 var13 = class_2960.method_60655("minecraft", var3);
      GuiTypeEntry var14 = new GuiTypeEntry(var0, var1, var2, var13, var4, var5, var6, var7, var8, var9, var10, var11, var12);
      REGISTRY.put(var0, var14);
      ALL_ENTRIES.add(var14);
      return var14;
   }

   public static List<GuiTypeEntry> getAll() {
      return Collections.unmodifiableList(ALL_ENTRIES);
   }

   public static GuiTypeEntry findById(String var0) {
      if (var0 != null && !var0.isBlank()) {
         GuiTypeEntry var1 = REGISTRY.get(var0);
         if (var1 != null) {
            return var1;
         } else {
            for (GuiTypeEntry var3 : ALL_ENTRIES) {
               if (var3.id.equalsIgnoreCase(var0) || var3.id.endsWith(":" + var0) || var0.endsWith(":" + var3.id)) {
                  return var3;
               }
            }

            return INVENTORY;
         }
      } else {
         return INVENTORY;
      }
   }

   @Override
   public String toString() {
      return this.name + " " + this.id + " " + this.category;
   }
}
