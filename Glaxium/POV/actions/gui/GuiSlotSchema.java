package Glaxium.POV.actions.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GuiSlotSchema {
   private static final Map<String, GuiSlotSchema> SCHEMAS = new LinkedHashMap<>();
   public final String guiId;
   public final List<GuiSlotSchema.Slot> slots;
   public final boolean groupedSlots;
   public final int groupColumns;
   public final boolean playerInventory;

   private GuiSlotSchema(String var1, List<GuiSlotSchema.Slot> var2, boolean var3, int var4, boolean var5) {
      this.guiId = var1;
      this.slots = Collections.unmodifiableList(var2);
      this.groupedSlots = var3;
      this.groupColumns = var4;
      this.playerInventory = var5;
   }

   public static GuiSlotSchema get(String var0) {
      return SCHEMAS.getOrDefault(var0, SCHEMAS.get("inventory"));
   }

   public static List<GuiSlotSchema> getAll() {
      return List.copyOf(SCHEMAS.values());
   }

   public boolean isCraftingSlot(GuiSlotSchema.Slot var1) {
      return ("inventory".equals(this.guiId) || "crafting_table".equals(this.guiId)) && ("craft_result".equals(var1.id()) || var1.id().startsWith("craft_"));
   }

   public List<GuiSlotSchema.Slot> getCraftingSlots() {
      ArrayList var1 = new ArrayList();

      for (GuiSlotSchema.Slot var3 : this.slots) {
         if (this.isCraftingSlot(var3)) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public boolean hasCraftingSlots() {
      return !this.getCraftingSlots().isEmpty();
   }

   public boolean isChestSlot(GuiSlotSchema.Slot var1) {
      return var1 != null && var1.id().startsWith("chest_");
   }

   public boolean isEquipmentSlot(GuiSlotSchema.Slot var1) {
      return var1 != null && ("saddle".equals(var1.id()) || "armor".equals(var1.id()));
   }

   public List<GuiSlotSchema.Slot> getGroupedSlots() {
      if (!this.groupedSlots) {
         return List.of();
      } else {
         ArrayList var1 = new ArrayList();

         for (GuiSlotSchema.Slot var3 : this.slots) {
            if (this.isChestSlot(var3) || var3.id().startsWith("container_")) {
               var1.add(var3);
            }
         }

         return (List<GuiSlotSchema.Slot>)(var1.isEmpty() ? this.slots : var1);
      }
   }

   public GuiSlotSchema.Slot slotByHandlerIndex(int var1) {
      for (GuiSlotSchema.Slot var3 : this.slots) {
         if (var3.handlerIndex() == var1) {
            return var3;
         }
      }

      return null;
   }

   public static int playerInventoryStart(String var0, int var1) {
      return "inventory".equals(var0) ? 9 : Math.max(0, var1 - 36);
   }

   private static void register(String var0, boolean var1, int var2, boolean var3, GuiSlotSchema.Slot... var4) {
      SCHEMAS.put(var0, new GuiSlotSchema(var0, new ArrayList<>(List.of(var4)), var1, var2, var3));
   }

   private static GuiSlotSchema.Slot slot(String var0, String var1, int var2, int var3, int var4) {
      return new GuiSlotSchema.Slot(var0, var1, var2, var3, var4);
   }

   private static GuiSlotSchema.Slot[] grid(String var0, String var1, int var2, int var3, int var4, int var5, int var6) {
      GuiSlotSchema.Slot[] var7 = new GuiSlotSchema.Slot[var2];

      for (int var8 = 0; var8 < var2; var8++) {
         var7[var8] = slot(var0 + var8, var1, var4 + var8 % var3 * 18, var5 + var8 / var3 * 18, var6 + var8);
      }

      return var7;
   }

   private static GuiSlotSchema.Slot[] concat(GuiSlotSchema.Slot[] var0, GuiSlotSchema.Slot[] var1) {
      GuiSlotSchema.Slot[] var2 = new GuiSlotSchema.Slot[var0.length + var1.length];
      System.arraycopy(var0, 0, var2, 0, var0.length);
      System.arraycopy(var1, 0, var2, var0.length, var1.length);
      return var2;
   }

   static {
      register(
         "inventory",
         false,
         1,
         true,
         slot("craft_result", "Craft Result", 154, 28, 0),
         slot("craft_0", "Crafting", 98, 18, 1),
         slot("craft_1", "Crafting", 116, 18, 2),
         slot("craft_2", "Crafting", 98, 36, 3),
         slot("craft_3", "Crafting", 116, 36, 4),
         slot("armor_head", "Head Armor", 8, 8, 5),
         slot("armor_chest", "Chest Armor", 8, 26, 6),
         slot("armor_legs", "Leg Armor", 8, 44, 7),
         slot("armor_feet", "Feet Armor", 8, 62, 8),
         slot("offhand", "Offhand", 77, 62, 45)
      );
      register(
         "creative_inventory",
         false,
         1,
         true,
         slot("armor_head", "Head Armor", 54, 6, 5),
         slot("armor_chest", "Chest Armor", 54, 33, 6),
         slot("armor_legs", "Leg Armor", 108, 6, 7),
         slot("armor_feet", "Feet Armor", 108, 33, 8),
         slot("offhand", "Offhand", 35, 20, 45)
      );
      register(
         "crafting_table",
         false,
         1,
         true,
         concat(new GuiSlotSchema.Slot[]{slot("craft_result", "Craft Result", 124, 35, 0)}, grid("craft_", "Crafting", 9, 3, 30, 17, 1))
      );
      register("anvil", false, 1, true, slot("input_0", "Input", 27, 47, 0), slot("input_1", "Input", 76, 47, 1), slot("result", "Result", 134, 47, 2));
      register(
         "smithing_table",
         false,
         1,
         true,
         slot("template", "Template", 8, 48, 0),
         slot("base", "Base", 26, 48, 1),
         slot("addition", "Addition", 44, 48, 2),
         slot("result", "Result", 98, 48, 3)
      );
      register(
         "grindstone", false, 1, true, slot("top", "Top Input", 49, 19, 0), slot("bottom", "Bottom Input", 49, 40, 1), slot("result", "Result", 129, 34, 2)
      );
      register("stonecutter", false, 1, true, slot("input", "Input", 20, 33, 0), slot("result", "Result", 143, 33, 1));
      register(
         "cartography_table", false, 1, true, slot("map", "Map", 15, 15, 0), slot("addition", "Addition", 15, 52, 1), slot("result", "Result", 145, 39, 2)
      );
      register(
         "loom",
         false,
         1,
         true,
         slot("banner", "Banner", 13, 26, 0),
         slot("dye", "Dye", 33, 26, 1),
         slot("pattern", "Pattern", 23, 45, 2),
         slot("result", "Result", 143, 57, 3)
      );
      GuiSlotSchema.Slot[] var0 = new GuiSlotSchema.Slot[]{
         slot("input", "Input", 56, 17, 0), slot("fuel", "Fuel", 56, 53, 1), slot("result", "Result", 116, 35, 2)
      };
      register("furnace", false, 1, true, var0);
      register("blast_furnace", false, 1, true, var0);
      register("smoker", false, 1, true, var0);
      register(
         "brewing_stand",
         false,
         1,
         true,
         slot("potion_0", "Potion", 56, 51, 0),
         slot("potion_1", "Potion", 79, 58, 1),
         slot("potion_2", "Potion", 102, 51, 2),
         slot("ingredient", "Ingredient", 79, 17, 3),
         slot("fuel", "Fuel", 17, 17, 4)
      );
      register("chest", true, 9, true, grid("container_", "Chest Slot", 27, 9, 8, 18, 0));
      register("barrel", true, 9, true, grid("container_", "Barrel Slot", 27, 9, 8, 18, 0));
      register("ender_chest", true, 9, true, grid("container_", "Ender Chest Slot", 27, 9, 8, 18, 0));
      register("shulker_box", true, 9, true, grid("container_", "Shulker Slot", 27, 9, 8, 18, 0));
      register("large_chest", true, 9, true, grid("container_", "Chest Slot", 54, 9, 8, 18, 0));
      register("hopper", true, 5, true, grid("container_", "Hopper Slot", 5, 5, 44, 20, 0));
      register("dispenser", true, 3, true, grid("container_", "Dispenser Slot", 9, 3, 62, 17, 0));
      register("dropper", true, 3, true, grid("container_", "Dropper Slot", 9, 3, 62, 17, 0));
      register("crafter", true, 3, true, grid("container_", "Crafter Slot", 9, 3, 26, 17, 0));
      register("enchanting_table", false, 1, true, slot("item", "Item", 15, 47, 0), slot("lapis", "Lapis", 35, 47, 1));
      register(
         "villager",
         false,
         1,
         true,
         slot("input_0", "Trade Input", 136, 37, 0),
         slot("input_1", "Trade Input", 162, 37, 1),
         slot("result", "Trade Result", 220, 37, 2)
      );
      register("horse", false, 1, true, slot("saddle", "Saddle", 8, 18, 0), slot("armor", "Armor", 8, 36, 1));
      register(
         "donkey", true, 5, true, concat(new GuiSlotSchema.Slot[]{slot("saddle", "Saddle", 8, 18, 0)}, grid("chest_", "Donkey Storage", 15, 5, 80, 18, 2))
      );
      register("beacon", false, 1, true, slot("payment", "Payment", 136, 110, 0));
      register("book", false, 1, false);
      register("gamemode_switcher", false, 1, false);
   }

   public static record Slot(String id, String label, int x, int y, int handlerIndex) {
   }
}
