package Glaxium.POV.actions.screeneffect;

import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class ScreenEffectPresetEntry {
   public final String id;
   public final String name;
   public final String description;
   public final String iconItemId;
   public final float defaultIntensity;
   public final int vanillaRenderOrder;

   public ScreenEffectPresetEntry(String var1, String var2, String var3, String var4, float var5, int var6) {
      this.id = var1;
      this.name = var2;
      this.description = var3;
      this.iconItemId = var4;
      this.defaultIntensity = var5;
      this.vanillaRenderOrder = var6;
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
}
