package Glaxium.POV.actions.toast;

import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public class ToastTypeEntry {
   public final String id;
   public final String category;
   public final String title;
   public final String description;
   public final String iconItemId;
   public final String frameType;
   public final String textureId;

   public ToastTypeEntry(String var1, String var2, String var3, String var4, String var5, String var6, String var7) {
      this.id = var1;
      this.category = var2;
      this.title = var3;
      this.description = var4;
      this.iconItemId = var5;
      this.frameType = var6;
      this.textureId = var7;
   }

   public class_1799 createIconStack() {
      if (this.iconItemId != null && !this.iconItemId.isEmpty()) {
         try {
            class_1792 var1 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60654(this.iconItemId));
            if (var1 != null && var1 != class_1802.field_8162) {
               return new class_1799(var1);
            }
         } catch (Exception var2) {
         }
      }

      return new class_1799(class_1802.field_8477);
   }

   public int getTitleColor() {
      if ("challenge".equalsIgnoreCase(this.frameType)) {
         return -43521;
      } else if ("goal".equalsIgnoreCase(this.frameType)) {
         return -11141121;
      } else if ("recipe".equalsIgnoreCase(this.frameType)) {
         return -11534256;
      } else {
         return "system".equalsIgnoreCase(this.frameType) ? -1 : -171;
      }
   }
}
