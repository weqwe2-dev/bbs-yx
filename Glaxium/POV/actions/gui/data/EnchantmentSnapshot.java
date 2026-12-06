package Glaxium.POV.actions.gui.data;

import net.minecraft.class_3532;

public final class EnchantmentSnapshot {
   public final String offers;
   public final int seed;
   public final int playerLevel;
   public final boolean creative;
   public final float bookOpen;

   public EnchantmentSnapshot(String var1, int var2, int var3, boolean var4, float var5) {
      this.offers = var1 == null ? "" : var1;
      this.seed = var2;
      this.playerLevel = Math.max(0, var3);
      this.creative = var4;
      this.bookOpen = class_3532.method_15363(var5, 0.0F, 1.0F);
   }

   public static String pack(int[] var0, int[] var1, int[] var2) {
      StringBuilder var3 = new StringBuilder();

      for (int var4 = 0; var4 < 3; var4++) {
         if (var4 > 0) {
            var3.append(';');
         }

         var3.append(at(var0, var4, 0)).append(',').append(at(var1, var4, -1)).append(',').append(at(var2, var4, -1));
      }

      return var3.toString();
   }

   public static int[][] parse(String var0) {
      int[][] var1 = new int[][]{{0, -1, -1}, {0, -1, -1}, {0, -1, -1}};
      if (var0 != null && !var0.isEmpty()) {
         String[] var2 = var0.split(";", -1);

         for (int var3 = 0; var3 < Math.min(3, var2.length); var3++) {
            String[] var4 = var2[var3].split(",", -1);
            var1[var3][0] = parseInt(var4, 0, 0);
            var1[var3][1] = parseInt(var4, 1, -1);
            var1[var3][2] = parseInt(var4, 2, -1);
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static int at(int[] var0, int var1, int var2) {
      return var0 != null && var1 >= 0 && var1 < var0.length ? var0[var1] : var2;
   }

   private static int parseInt(String[] var0, int var1, int var2) {
      if (var0 != null && var1 >= 0 && var1 < var0.length) {
         try {
            return Integer.parseInt(var0[var1].trim());
         } catch (NumberFormatException var4) {
            return var2;
         }
      } else {
         return var2;
      }
   }
}
