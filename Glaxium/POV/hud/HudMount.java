package Glaxium.POV.hud;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;

public final class HudMount {
   private HudMount() {
   }

   public static class_1309 jumpingMount(class_1657 var0) {
      if (var0 == null) {
         return null;
      } else {
         class_1297 var2 = var0.method_5854();
         class_1309 var1;
         return var2 instanceof class_1309 ? (var1 = (class_1309)var2) : null;
      }
   }

   public static int heartSlots(class_1309 var0) {
      if (var0 != null && !var0.method_31481()) {
         int var1 = (int)(var0.method_6063() + 0.5F) / 2;
         return Math.max(0, Math.min(30, var1));
      } else {
         return 0;
      }
   }
}
