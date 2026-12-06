package Glaxium.POV.actions.gui.schema;

import Glaxium.POV.integration.access.minecraft.HorseScreenPovAccess;
import java.util.Locale;
import net.minecraft.class_1495;
import net.minecraft.class_1496;
import net.minecraft.class_1500;
import net.minecraft.class_1707;
import net.minecraft.class_3802;
import net.minecraft.class_3871;
import net.minecraft.class_3872;
import net.minecraft.class_3873;
import net.minecraft.class_3874;
import net.minecraft.class_3934;
import net.minecraft.class_3979;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_466;
import net.minecraft.class_471;
import net.minecraft.class_472;
import net.minecraft.class_473;
import net.minecraft.class_476;
import net.minecraft.class_479;
import net.minecraft.class_480;
import net.minecraft.class_481;
import net.minecraft.class_486;
import net.minecraft.class_488;
import net.minecraft.class_4895;
import net.minecraft.class_490;
import net.minecraft.class_491;
import net.minecraft.class_492;
import net.minecraft.class_494;
import net.minecraft.class_495;
import net.minecraft.class_5289;
import net.minecraft.class_8898;

public final class GuiTypeResolver {
   private GuiTypeResolver() {
   }

   public static String resolve(class_437 var0) {
      if (var0 instanceof class_473 || var0 instanceof class_3872) {
         return "book";
      } else if (var0 instanceof class_5289) {
         return "gamemode_switcher";
      } else {
         return !(var0 instanceof class_465 var1) ? null : resolveHandled(var1);
      }
   }

   public static String resolveOrInventory(class_465<?> var0) {
      String var1 = resolveHandled(var0);
      return var1 == null ? "inventory" : var1;
   }

   private static String resolveHandled(class_465<?> var0) {
      if (var0 instanceof class_481) {
         return "creative_inventory";
      } else if (var0 instanceof class_490) {
         return "inventory";
      } else if (var0 instanceof class_479) {
         return "crafting_table";
      } else if (var0 instanceof class_471) {
         return "anvil";
      } else if (var0 instanceof class_495) {
         return "shulker_box";
      } else if (var0 instanceof class_480) {
         String var4 = var0.method_25440().getString().toLowerCase(Locale.ROOT);
         return var4.contains("dropper") ? "dropper" : "dispenser";
      } else if (var0 instanceof class_8898) {
         return "crafter";
      } else if (var0 instanceof class_476 var5) {
         String var3 = var0.method_25440().getString().toLowerCase(Locale.ROOT);
         if (var3.contains("barrel")) {
            return "barrel";
         } else if (var3.contains("ender")) {
            return "ender_chest";
         } else {
            return var5.method_17577() instanceof class_1707 && ((class_1707)var5.method_17577()).method_17388() > 3 ? "large_chest" : "chest";
         }
      } else if (var0 instanceof class_3873) {
         return "furnace";
      } else if (var0 instanceof class_3871) {
         return "blast_furnace";
      } else if (var0 instanceof class_3874) {
         return "smoker";
      } else if (var0 instanceof class_486) {
         return "enchanting_table";
      } else if (var0 instanceof class_472) {
         return "brewing_stand";
      } else if (var0 instanceof class_4895) {
         return "smithing_table";
      } else if (var0 instanceof class_3802) {
         return "grindstone";
      } else if (var0 instanceof class_3979) {
         return "stonecutter";
      } else if (var0 instanceof class_3934) {
         return "cartography_table";
      } else if (var0 instanceof class_494) {
         return "loom";
      } else if (var0 instanceof class_488) {
         return "hopper";
      } else if (var0 instanceof class_492) {
         return "villager";
      } else if (var0 instanceof class_491) {
         class_1496 var1;
         if (var0 instanceof HorseScreenPovAccess var2) {
            var1 = var2.bbsPov$getEntity();
         } else {
            var1 = null;
         }

         return resolveMount(var1);
      } else {
         return var0 instanceof class_466 ? "beacon" : null;
      }
   }

   public static String resolveMount(class_1496 var0) {
      return !(var0 instanceof class_1495) && !(var0 instanceof class_1500) ? "horse" : "donkey";
   }
}
