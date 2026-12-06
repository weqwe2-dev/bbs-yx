package Glaxium.POV.actions.gui.render.common;

import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_7706;

public final class GuiItemRenderer {
   private static boolean itemGroupsPopulated = false;

   private GuiItemRenderer() {
   }

   public static void drawSlotItem(Batcher2D var0, class_1799 var1, int var2, int var3) {
      GuiSlotRenderer.drawSlotItem(var0, var1, var2, var3);
   }

   public static void ensureItemGroupsPopulated() {
      if (!itemGroupsPopulated) {
         class_310 var0 = class_310.method_1551();
         if (var0.field_1687 != null) {
            try {
               class_7706.method_47330(var0.field_1687.method_45162(), true, var0.field_1687.method_30349());
               itemGroupsPopulated = true;
            } catch (Exception var2) {
            }
         }
      }
   }
}
