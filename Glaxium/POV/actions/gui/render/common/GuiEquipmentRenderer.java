package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1058;
import net.minecraft.class_1723;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_8052;

public final class GuiEquipmentRenderer {
   private static final class_2960 HORSE_SADDLE_SLOT = class_2960.method_60654("container/horse/saddle_slot");
   private static final class_2960 HORSE_ARMOR_SLOT = class_2960.method_60654("container/horse/armor_slot");
   private static final class_2960 HORSE_CHEST_SLOTS = class_2960.method_60654("container/horse/chest_slots");
   private static final List<class_2960> SMITHING_TEMPLATE_PLACEHOLDERS = List.of(
      class_2960.method_60654("item/empty_slot_smithing_template_armor_trim"), class_2960.method_60654("item/empty_slot_smithing_template_netherite_upgrade")
   );

   private GuiEquipmentRenderer() {
   }

   public static void renderEmptyEquipmentSlots(Batcher2D var0, GuiPovActionClip var1, String var2, float var3) {
      String[] var5 = new String[]{"armor_head", "armor_chest", "armor_legs", "armor_feet", "offhand"};
      class_2960[] var6 = new class_2960[]{
         class_1723.field_21669, class_1723.field_21670, class_1723.field_21671, class_1723.field_21672, class_1723.field_21673
      };
      int[][] var4;
      if ("creative_inventory".equals(var2)) {
         int[][] var7 = new int[][]{{54, 6}, {54, 33}, {108, 6}, {108, 33}, null};
         var4 = var7;
         var7[4] = new int[]{35, 20};
      } else {
         int[][] var13 = new int[][]{{8, 8}, {8, 26}, {8, 44}, {8, 62}, null};
         var4 = var13;
         var13[4] = new int[]{77, 62};
      }

      int[][] var14 = var4;

      for (int var8 = 0; var8 < var5.length; var8++) {
         KeyframeChannel var10 = var1.getGuiSlot(var2, var5[var8]);
         class_1799 var9 = var10 != null && !var10.isEmpty() ? var10.interpolate(var3, class_1799.field_8037) : class_1799.field_8037;
         if (var9 == null || var9.method_7960()) {
            class_1058 var12 = (class_1058)class_310.method_1551().method_1549(class_1723.field_21668).apply(var6[var8]);
            var0.getContext().method_25298(var14[var8][0], var14[var8][1], 0, 16, 16, var12);
         }
      }
   }

   public static void renderEmptySlotPlaceholders(Batcher2D var0, GuiPovActionClip var1, String var2, float var3, float var4) {
      if ("inventory".equals(var2)) {
         renderEmptyEquipmentSlots(var0, var1, var2, var3);
      } else if ("loom".equals(var2)) {
         GuiSlotRenderer.drawGuiSlotPlaceholder(var0, var1, var2, "banner", var3, "container/loom/banner_slot", 13, 26, 16);
         GuiSlotRenderer.drawGuiSlotPlaceholder(var0, var1, var2, "dye", var3, "container/loom/dye_slot", 33, 26, 16);
         GuiSlotRenderer.drawGuiSlotPlaceholder(var0, var1, var2, "pattern", var3, "container/loom/pattern_slot", 23, 45, 16);
      } else if ("smithing_table".equals(var2)) {
         GuiSlotRenderer.drawCyclingSlotPlaceholder(var0, var1, var2, "template", var3, SMITHING_TEMPLATE_PLACEHOLDERS, 8, 48, var4);
         KeyframeChannel var7 = var1.getGuiSlot(var2, "template");
         class_1799 var6 = var7 != null && !var7.isEmpty() ? var7.interpolate(var3, class_1799.field_8037) : class_1799.field_8037;
         class_1792 var5;
         if (var6 != null && (var5 = var6.method_7909()) instanceof class_8052) {
            class_8052 var9 = (class_8052)var5;
            GuiSlotRenderer.drawCyclingSlotPlaceholder(var0, var1, var2, "base", var3, var9.method_48423(), 26, 48, var4);
            GuiSlotRenderer.drawCyclingSlotPlaceholder(var0, var1, var2, "addition", var3, var9.method_48413(), 44, 48, var4);
         }
      } else if ("enchanting_table".equals(var2) && GuiSlotRenderer.isSlotEmpty(var1, var2, "lapis", var3)) {
         GuiSlotRenderer.drawBlockAtlasPlaceholder(var0, class_2960.method_60654("item/empty_slot_lapis_lazuli"), 35, 47, var4);
      } else if ("horse".equals(var2)) {
         var0.getContext().method_52706(HORSE_SADDLE_SLOT, 7, 17, 18, 18);
         var0.getContext().method_52706(HORSE_ARMOR_SLOT, 7, 35, 18, 18);
      } else if ("donkey".equals(var2)) {
         var0.getContext().method_52706(HORSE_SADDLE_SLOT, 7, 17, 18, 18);
         if (var1.isMountChestOpen(var2, var3)) {
            var0.getContext().method_52706(HORSE_CHEST_SLOTS, 79, 17, 90, 54);
         }
      }
   }
}
