package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import java.util.ArrayList;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_124;
import net.minecraft.class_1761;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_7706;
import net.minecraft.class_9304;
import net.minecraft.class_9334;
import net.minecraft.class_1761.class_7916;

public final class GuiCursorRenderer {
   private GuiCursorRenderer() {
   }

   public static void renderTooltips(GuiRenderContext var0, class_1799 var1) {
      if (var0.cursorVisible && !var0.cursorHasItem) {
         Batcher2D var2 = var0.batcher;
         GuiPointerHover var3 = var0.hover;
         float var4 = var0.curScreenX;
         float var5 = var0.curScreenY;
         if (var3.lines != null && !var3.lines.isEmpty()) {
            try {
               var2.getContext().method_51434(class_310.method_1551().field_1772, var3.lines, (int)var4, (int)var5);
               var2.getContext().method_51452();
            } catch (Exception var11) {
            }
         } else if (var3.widget != null) {
            try {
               var2.getContext().method_51438(class_310.method_1551().field_1772, var3.widget, (int)var4, (int)var5);
               var2.getContext().method_51452();
            } catch (Exception var10) {
            }
         } else if (var1 != null && !var1.method_7960()) {
            try {
               GuiItemRenderer.ensureItemGroupsPopulated();
               ArrayList var6 = new ArrayList(class_437.method_25408(class_310.method_1551(), var1));
               if (var3.itemGroup && !hidesItemGroupLine(var1)) {
                  int var7 = Math.min(1, var6.size());

                  for (class_1761 var9 : class_7706.method_47335()) {
                     if (var9.method_47312() != class_7916.field_41055 && var9.method_47312() != class_7916.field_41054 && var9.method_45412(var1)) {
                        var6.add(var7, var9.method_7737().method_27661().method_27692(class_124.field_1078));
                        break;
                     }
                  }
               }

               var2.getContext().method_51434(class_310.method_1551().field_1772, var6, (int)var4, (int)var5);
               var2.getContext().method_51452();
            } catch (Exception var12) {
            }
         }
      }
   }

   private static boolean hidesItemGroupLine(class_1799 var0) {
      if (var0 == null || var0.method_7960()) {
         return true;
      } else {
         return var0.method_7942() ? true : !((class_9304)var0.method_57825(class_9334.field_49643, class_9304.field_49385)).method_57543();
      }
   }
}
