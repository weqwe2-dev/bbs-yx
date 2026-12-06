package Glaxium.POV.actions.gui.clip;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1799;

public final class GuiSlotChannels {
   private GuiSlotChannels() {
   }

   public static List<KeyframeChannel<class_1799>> containerSlots(GuiPovActionClip var0, String var1) {
      ArrayList var2 = new ArrayList();
      if ("crafting_table".equals(var1)) {
         for (int var3 = 0; var3 < 9; var3++) {
            var2.add(var0.getNamedSlot("crafting_slot_" + var3));
         }

         var2.add(var0.getNamedSlot("craft_result_slot"));
      } else if ("inventory".equals(var1)) {
         for (int var4 = 0; var4 < 4; var4++) {
            var2.add(var0.getNamedSlot("crafting_slot_" + var4));
         }

         var2.add(var0.getNamedSlot("craft_result_slot"));
      } else if ("anvil".equals(var1)) {
         var2.add(var0.getNamedSlot("anvil_input_0"));
         var2.add(var0.getNamedSlot("anvil_input_1"));
         var2.add(var0.getNamedSlot("anvil_result"));
      } else if ("furnace".equals(var1) || "blast_furnace".equals(var1) || "smoker".equals(var1)) {
         var2.add(var0.getNamedSlot("furnace_input"));
         var2.add(var0.getNamedSlot("furnace_fuel"));
         var2.add(var0.getNamedSlot("furnace_result"));
      } else if ("enchanting_table".equals(var1)) {
         var2.add(var0.getNamedSlot("enchant_item"));
         var2.add(var0.getNamedSlot("enchant_lapis"));
      } else if ("brewing_stand".equals(var1)) {
         var2.add(var0.getNamedSlot("brewing_potion_0"));
         var2.add(var0.getNamedSlot("brewing_potion_1"));
         var2.add(var0.getNamedSlot("brewing_potion_2"));
         var2.add(var0.getNamedSlot("brewing_ingredient"));
         var2.add(var0.getNamedSlot("brewing_fuel"));
      } else if ("smithing_table".equals(var1)) {
         var2.add(var0.getNamedSlot("smithing_template"));
         var2.add(var0.getNamedSlot("smithing_base"));
         var2.add(var0.getNamedSlot("smithing_addition"));
         var2.add(var0.getNamedSlot("smithing_result"));
      } else if ("grindstone".equals(var1)) {
         var2.add(var0.getNamedSlot("grindstone_top"));
         var2.add(var0.getNamedSlot("grindstone_bottom"));
         var2.add(var0.getNamedSlot("grindstone_result"));
      } else if ("stonecutter".equals(var1)) {
         var2.add(var0.getNamedSlot("stonecutter_input"));
         var2.add(var0.getNamedSlot("stonecutter_result"));
      } else if ("cartography_table".equals(var1)) {
         var2.add(var0.getNamedSlot("cartography_map"));
         var2.add(var0.getNamedSlot("cartography_addition"));
         var2.add(var0.getNamedSlot("cartography_result"));
      } else if ("loom".equals(var1)) {
         var2.add(var0.getNamedSlot("loom_banner"));
         var2.add(var0.getNamedSlot("loom_dye"));
         var2.add(var0.getNamedSlot("loom_pattern"));
         var2.add(var0.getNamedSlot("loom_result"));
      } else if ("large_chest".equals(var1)) {
         for (int var5 = 0; var5 < 54; var5++) {
            var2.add(var0.getNamedSlot("container_slot_" + var5));
         }
      } else if ("chest".equals(var1) || "barrel".equals(var1) || "ender_chest".equals(var1) || "shulker_box".equals(var1)) {
         for (int var8 = 0; var8 < 27; var8++) {
            var2.add(var0.getNamedSlot("container_slot_" + var8));
         }
      } else if ("hopper".equals(var1)) {
         for (int var6 = 0; var6 < 5; var6++) {
            var2.add(var0.getNamedSlot("container_slot_" + var6));
         }
      } else if ("dispenser".equals(var1) || "dropper".equals(var1) || "crafter".equals(var1)) {
         for (int var7 = 0; var7 < 9; var7++) {
            var2.add(var0.getNamedSlot("container_slot_" + var7));
         }
      } else if ("villager".equals(var1)) {
         var2.add(var0.getNamedSlot("villager_input_1"));
         var2.add(var0.getNamedSlot("villager_input_2"));
         var2.add(var0.getNamedSlot("villager_result"));
      } else if ("horse".equals(var1)) {
         var2.add(var0.getNamedSlot("horse_saddle"));
         var2.add(var0.getNamedSlot("horse_armor"));
      }

      return var2;
   }

   public static KeyframeChannel<class_1799> legacySlot(GuiPovActionClip var0, String var1, String var2) {
      if (var2.startsWith("container_")) {
         return var0.namedSlots.get("container_slot_" + var2.substring(10));
      } else if (var2.startsWith("craft_")) {
         return var0.namedSlots.get("crafting_slot_" + var2.substring(6));
      } else if ("craft_result".equals(var2)) {
         return var0.namedSlots.get("craft_result_slot");
      } else {
         String var3 = switch (var1) {
            case "anvil" -> "anvil_";
            case "furnace", "blast_furnace", "smoker" -> "furnace_";
            case "enchanting_table" -> "enchant_";
            case "brewing_stand" -> "brewing_";
            case "smithing_table" -> "smithing_";
            case "grindstone" -> "grindstone_";
            case "stonecutter" -> "stonecutter_";
            case "cartography_table" -> "cartography_";
            case "loom" -> "loom_";
            case "villager" -> "villager_";
            case "horse" -> "horse_";
            default -> "";
         };
         String var4 = var3 + var2;
         if ("inventory".equals(var1) && var2.startsWith("craft_")) {
            var4 = "crafting_slot_" + var2.substring(6);
         }

         if ("inventory".equals(var1) && "craft_result".equals(var2)) {
            var4 = "craft_result_slot";
         }

         if ("enchanting_table".equals(var1) && "item".equals(var2)) {
            var4 = "enchant_item";
         }

         if ("smithing_table".equals(var1) && "input_0".equals(var2)) {
            var4 = "smithing_template";
         }

         return var0.namedSlots.get(var4);
      }
   }
}
