package Glaxium.POV.actions.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.class_299;
import net.minecraft.class_310;
import net.minecraft.class_314;
import net.minecraft.class_3956;
import net.minecraft.class_516;
import net.minecraft.class_5421;

public final class GuiRecipeBook {
   private static final Set<String> ALL = Set.of("inventory", "crafting_table", "furnace", "blast_furnace", "smoker");

   private GuiRecipeBook() {
   }

   public static boolean supports(String var0) {
      return ALL.contains(var0);
   }

   public static boolean isFurnace(String var0) {
      return "furnace".equals(var0) || "blast_furnace".equals(var0) || "smoker".equals(var0);
   }

   public static boolean hasCategories(String var0) {
      return groups(var0).size() > 1;
   }

   public static class_5421 category(String var0) {
      return switch (var0) {
         case "furnace" -> class_5421.field_25764;
         case "blast_furnace" -> class_5421.field_25765;
         case "smoker" -> class_5421.field_25766;
         default -> class_5421.field_25763;
      };
   }

   public static class_3956<?> recipeType(String var0) {
      return switch (var0) {
         case "furnace" -> class_3956.field_17546;
         case "blast_furnace" -> class_3956.field_17547;
         case "smoker" -> class_3956.field_17548;
         default -> class_3956.field_17545;
      };
   }

   public static List<class_314> groups(String var0) {
      return class_314.method_30285(category(var0));
   }

   public static List<class_314> visibleGroups(String var0) {
      List var1 = groups(var0);
      class_310 var2 = class_310.method_1551();
      if (var2.field_1724 == null) {
         return var1;
      } else {
         class_299 var3 = var2.field_1724.method_3130();
         ArrayList var4 = new ArrayList();

         for (class_314 var6 : var1) {
            if (isSearch(var6) || hasKnownRecipes(var3, var6)) {
               var4.add(var6);
            }
         }

         return (List<class_314>)(var4.isEmpty() ? var1 : var4);
      }
   }

   public static boolean isSearch(class_314 var0) {
      return var0 == class_314.field_1809 || var0 == class_314.field_1804 || var0 == class_314.field_17110 || var0 == class_314.field_17113;
   }

   private static boolean hasKnownRecipes(class_299 var0, class_314 var1) {
      List var2 = var0.method_1396(var1);
      if (var2 != null && !var2.isEmpty()) {
         for (class_516 var4 : var2) {
            if (!var4.method_2652()) {
               var4.method_2647(var0);
            }

            if (var4.method_2657()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static int gridWidth(String var0) {
      return switch (var0) {
         case "inventory" -> 2;
         case "furnace", "blast_furnace", "smoker" -> 1;
         default -> 3;
      };
   }

   public static int gridHeight(String var0) {
      return gridWidth(var0);
   }

   public static int resultSlotIndex(String var0) {
      return switch (var0) {
         case "furnace", "blast_furnace", "smoker" -> 2;
         default -> 0;
      };
   }
}
