package Glaxium.POV.actions.menu.schema;

import net.minecraft.class_418;
import net.minecraft.class_423;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_746;

public final class MenuTypeResolver {
   private MenuTypeResolver() {
   }

   public static String resolve(class_437 var0) {
      class_433 var1;
      if (var0 instanceof class_433 && (var1 = (class_433)var0).method_53558()) {
         return "game_menu";
      } else if (var0 instanceof class_418) {
         return "death";
      } else {
         return var0 instanceof class_423 ? "sleep" : null;
      }
   }

   public static String resolveLive(class_437 var0, class_746 var1) {
      String var2 = resolve(var0);
      if (var2 != null) {
         return var2;
      } else {
         return var1 != null && var1.method_7297() > 0 ? "sleep" : null;
      }
   }
}
