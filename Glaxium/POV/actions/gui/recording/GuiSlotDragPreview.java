package Glaxium.POV.actions.gui.recording;

import Glaxium.POV.actions.gui.GuiSlotSchema;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class GuiSlotDragPreview {
   private GuiSlotDragPreview() {
   }

   public static String keyForSlot(String var0, class_1735 var1) {
      if (var1 == null) {
         return null;
      } else {
         if (var1.field_7871 instanceof class_1661) {
            int var3 = var1.method_34266();
            if (var3 >= 0 && var3 < 9) {
               return "hotbar_" + var3;
            }

            if (var3 >= 9 && var3 < 36) {
               return "inv_" + (var3 - 9);
            }
         }

         GuiSlotSchema var2;
         if ((var2 = GuiSlotSchema.get(var0)) != null) {
            for (GuiSlotSchema.Slot var4 : var2.slots) {
               if (var4.handlerIndex() == var1.field_7874) {
                  return var4.id();
               }
            }

            for (GuiSlotSchema.Slot var7 : var2.slots) {
               if (var7.x() == var1.field_7873 && var7.y() == var1.field_7872) {
                  return var7.id();
               }
            }
         }

         return keyAt(var0, var1.field_7873, var1.field_7872);
      }
   }

   public static String keyAt(String var0, int var1, int var2) {
      GuiSlotSchema var3 = GuiSlotSchema.get(var0);

      for (GuiSlotSchema.Slot var5 : var3.slots) {
         if (var5.x() == var1 && var5.y() == var2) {
            return var5.id();
         }
      }

      int var8 = inventoryX(var0);
      int var9 = inventoryY(var0);
      int var6 = var9 + 58;
      if ("creative_inventory".equals(var0)) {
         var8 = 9;
         var9 = 54;
         var6 = 112;
      }

      if (var3.playerInventory) {
         for (int var7 = 0; var7 < 27; var7++) {
            if (var1 == var8 + var7 % 9 * 18 && var2 == var9 + var7 / 9 * 18) {
               return "inv_" + var7;
            }
         }

         for (int var10 = 0; var10 < 9; var10++) {
            if (var1 == var8 + var10 * 18 && var2 == var6) {
               return "hotbar_" + var10;
            }
         }
      }

      return null;
   }

   public static class_1799 previewStack(class_1703 var0, class_1735 var1, class_1799 var2, Set<class_1735> var3, int var4) {
      if (var1 != null && var2 != null && !var2.method_7960()) {
         int var5 = Math.min(var2.method_7914(), var1.method_7676(var2));
         int var6 = var1.method_7677().method_7960() ? 0 : var1.method_7677().method_7947();
         int var7 = Math.min(var5, class_1703.method_7617(var3, var4, var2) + var6);
         return var2.method_46651(var7);
      } else {
         return class_1799.field_8037;
      }
   }

   public static String encode(int var0, int var1, class_1799 var2, List<String> var3) {
      if (var3 != null && !var3.isEmpty()) {
         String var5 = "";
         class_2960 var4;
         if (var2 != null && !var2.method_7960() && (var4 = class_7923.field_41178.method_10221(var2.method_7909())) != null) {
            var5 = var4.toString();
         }

         return var0 + "|" + var1 + "|" + var5 + "|" + String.join(",", var3);
      } else {
         return "";
      }
   }

   public static String encode(int var0, int var1, List<String> var2) {
      return encode(var0, var1, class_1799.field_8037, var2);
   }

   public static class_1799 decodeItem(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String[] var1 = var0.split("\\|", 4);
         if (var1.length >= 4 && !var1[2].isBlank()) {
            try {
               class_2960 var2 = class_2960.method_60654(var1[2]);
               class_1792 var3 = (class_1792)class_7923.field_41178.method_10223(var2);
               if (var3 != null && var3 != class_1802.field_8162) {
                  return new class_1799(var3);
               }
            } catch (Exception var4) {
            }
         }

         return class_1799.field_8037;
      } else {
         return class_1799.field_8037;
      }
   }

   public static Set<String> decodeKeys(String var0) {
      String var1 = payload(var0);
      if (var1.isEmpty()) {
         return Set.of();
      } else {
         LinkedHashSet var2 = new LinkedHashSet();

         for (String var6 : var1.split(",")) {
            if (!var6.isBlank()) {
               var2.add(var6);
            }
         }

         return var2;
      }
   }

   public static int decodeButton(String var0) {
      return partInt(var0, 0, 0);
   }

   public static int decodeOriginalCount(String var0) {
      return partInt(var0, 1, 0);
   }

   public static int previewCount(int var0, int var1, int var2, int var3, int var4) {
      if (var2 <= 0) {
         return var4;
      } else {
         int var5 = switch (var0) {
            case 1 -> 1;
            case 2 -> var3;
            default -> Math.max(1, var1 / var2);
         };
         return Math.min(var3, var5 + var4);
      }
   }

   public static List<String> keys(Set<class_1735> var0, String var1) {
      if (var0 != null && var0.size() > 1) {
         ArrayList var2 = new ArrayList();

         for (class_1735 var4 : var0) {
            String var5 = keyForSlot(var1, var4);
            if (var5 != null) {
               var2.add(var5);
            }
         }

         Collections.sort(var2);
         return var2;
      } else {
         return List.of();
      }
   }

   private static String payload(String var0) {
      if (var0 != null && !var0.isBlank()) {
         int var1 = var0.lastIndexOf(124);
         return var1 < 0 ? var0 : var0.substring(var1 + 1);
      } else {
         return "";
      }
   }

   private static int partInt(String var0, int var1, int var2) {
      if (var0 != null && !var0.isBlank()) {
         String[] var3 = var0.split("\\|", 3);
         if (var1 >= var3.length) {
            return var2;
         } else {
            try {
               return Integer.parseInt(var3[var1]);
            } catch (NumberFormatException var5) {
               return var2;
            }
         }
      } else {
         return var2;
      }
   }

   private static int inventoryX(String var0) {
      return "villager".equals(var0) ? 108 : ("beacon".equals(var0) ? 36 : 8);
   }

   private static int inventoryY(String var0) {
      return switch (var0) {
         case "beacon" -> 137;
         case "large_chest" -> 139;
         case "chest", "barrel", "ender_chest" -> 85;
         case "hopper" -> 51;
         default -> 84;
      };
   }
}
