package Glaxium.POV.actions.gui.data;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1914;
import net.minecraft.class_1916;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_9306;

public final class MerchantSnapshot {
   private static final String[] PROFESSIONS = new String[]{
      "None",
      "Armorer",
      "Butcher",
      "Cartographer",
      "Cleric",
      "Farmer",
      "Fisherman",
      "Fletcher",
      "Leatherworker",
      "Librarian",
      "Mason",
      "Nitwit",
      "Shepherd",
      "Toolsmith",
      "Weaponsmith"
   };
   private static final String[] LEVELS = new String[]{"Novice", "Apprentice", "Journeyman", "Expert", "Master"};
   public final String offers;
   public final int profession;
   public final int level;
   public final int experience;
   public final int selectedOffer;
   public final int scrollOffset;
   public final String title;
   public final boolean canLevel;

   public MerchantSnapshot(String var1, int var2, int var3, int var4, int var5, int var6, String var7, boolean var8) {
      this.offers = var1 == null ? "" : var1;
      this.profession = Math.max(0, Math.min(PROFESSIONS.length - 1, var2));
      this.level = Math.max(1, Math.min(5, var3));
      this.experience = Math.max(0, var4);
      this.selectedOffer = Math.max(0, var5);
      this.scrollOffset = Math.max(0, var6);
      this.title = var7 == null ? "" : var7;
      this.canLevel = var8;
   }

   public static MerchantSnapshot fromOffers(class_1916 var0, int var1, int var2, int var3, int var4, int var5, String var6, boolean var7) {
      String var8 = pack(var0);
      int var9 = Math.max(0, Math.min(PROFESSIONS.length - 1, var1));
      int var10 = Math.max(1, Math.min(5, var2));
      String var11 = var6 != null && !var6.isEmpty() ? var6 : getDefaultTitle(var9, var10, var7);
      return new MerchantSnapshot(var8, var9, var10, var3, var4, var5, var11, var7);
   }

   public static String getProfessionName(int var0) {
      return var0 >= 0 && var0 < PROFESSIONS.length ? PROFESSIONS[var0] : "Villager";
   }

   public static String getLevelName(int var0) {
      int var1 = Math.max(1, Math.min(5, var0)) - 1;
      return LEVELS[var1];
   }

   public static String formatTitle(String var0, int var1, int var2, boolean var3) {
      if (var0 != null && var0.contains(" - ")) {
         return var0;
      } else {
         String var4 = var0 != null && !var0.isEmpty() && !"Merchant".equalsIgnoreCase(var0) ? var0 : getProfessionName(var1);
         return var3 && !"None".equals(var4) && !"Nitwit".equals(var4) && !"Villager".equals(var4) && !"Wandering Trader".equals(var4)
            ? var4 + " - " + getLevelName(var2)
            : var4;
      }
   }

   public static String getDefaultTitle(int var0, int var1, boolean var2) {
      return formatTitle("", var0, var1, var2);
   }

   public static String pack(class_1916 var0) {
      if (var0 != null && !var0.isEmpty()) {
         StringBuilder var1 = new StringBuilder();

         for (int var2 = 0; var2 < var0.size(); var2++) {
            if (var2 > 0) {
               var1.append(';');
            }

            class_1914 var3 = (class_1914)var0.get(var2);
            packStack(var1, var3.method_8246());
            var1.append('|');
            packStack(var1, var3.method_57557().<class_1799>map(class_9306::comp_2427).orElse(class_1799.field_8037));
            var1.append('|');
            packStack(var1, var3.method_8250());
            var1.append('|').append(var3.method_8249());
            var1.append('|').append(var3.method_8248());
            var1.append('|').append(var3.method_19277());
            var1.append('|').append(var3.method_8255() ? 1 : 0);
         }

         return var1.toString();
      } else {
         return "";
      }
   }

   private static void packStack(StringBuilder var0, class_1799 var1) {
      if (var1 != null && !var1.method_7960()) {
         class_2960 var2 = class_7923.field_41178.method_10221(var1.method_7909());
         var0.append(var2 != null ? var2.toString() : "minecraft:air").append('*').append(var1.method_7947());
      } else {
         var0.append("empty");
      }
   }

   public static List<MerchantSnapshot.ParsedOffer> parse(String var0) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && !var0.isEmpty()) {
         for (String var6 : var0.split(";", -1)) {
            String[] var7;
            if (!var6.isEmpty() && (var7 = var6.split("\\|", -1)).length >= 7) {
               class_1799 var8 = parseStack(var7[0]);
               class_1799 var9 = parseStack(var7[1]);
               class_1799 var10 = parseStack(var7[2]);
               int var11 = parseInt(var7[3], 0);
               int var12 = parseInt(var7[4], 12);
               int var13 = parseInt(var7[5], 0);
               boolean var14 = parseInt(var7[6], 0) == 1 || var11 >= var12;
               var2.add(new MerchantSnapshot.ParsedOffer(var8, var9, var10, var11, var12, var13, var14));
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   private static class_1799 parseStack(String var0) {
      if (var0 != null && !var0.isEmpty() && !"empty".equals(var0)) {
         int var1 = var0.indexOf(42);
         String var2 = var1 >= 0 ? var0.substring(0, var1) : var0;
         int var3 = var1 >= 0 ? parseInt(var0.substring(var1 + 1), 1) : 1;

         try {
            class_2960 var4 = class_2960.method_12829(var2);
            if (var4 != null && class_7923.field_41178.method_10250(var4)) {
               class_1792 var5 = (class_1792)class_7923.field_41178.method_10223(var4);
               return new class_1799(var5, Math.max(1, var3));
            }
         } catch (Exception var6) {
         }

         return class_1799.field_8037;
      } else {
         return class_1799.field_8037;
      }
   }

   private static int parseInt(String var0, int var1) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            return Integer.parseInt(var0.trim());
         } catch (NumberFormatException var3) {
            return var1;
         }
      } else {
         return var1;
      }
   }

   public static record ParsedOffer(class_1799 buy1, class_1799 buy2, class_1799 sell, int uses, int maxUses, int specialPrice, boolean disabled) {
   }
}
