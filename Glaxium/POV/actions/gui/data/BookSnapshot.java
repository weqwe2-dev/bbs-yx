package Glaxium.POV.actions.gui.data;

import java.util.ArrayList;
import java.util.List;

public final class BookSnapshot {
   public static final char PAGE_SEP = '\u001e';
   public final boolean writable;
   public final boolean signing;
   public final int page;
   public final String pages;
   public final String title;
   public final String author;
   public final int selStart;
   public final int selEnd;

   public BookSnapshot(boolean var1, boolean var2, int var3, String var4, String var5, String var6, int var7, int var8) {
      this.writable = var1;
      this.signing = var2;
      this.page = Math.max(0, var3);
      this.pages = var4 == null ? "" : var4;
      this.title = var5 == null ? "" : var5;
      this.author = var6 == null ? "" : var6;
      this.selStart = Math.max(0, var7);
      this.selEnd = Math.max(0, var8);
   }

   public static String pack(List<String> var0) {
      if (var0 != null && !var0.isEmpty()) {
         StringBuilder var1 = new StringBuilder();

         for (int var2 = 0; var2 < var0.size(); var2++) {
            if (var2 > 0) {
               var1.append('\u001e');
            }

            String var3;
            var1.append((var3 = (String)var0.get(var2)) == null ? "" : var3);
         }

         return var1.toString();
      } else {
         return "";
      }
   }

   public static List<String> unpack(String var0) {
      ArrayList var1 = new ArrayList();
      if (var0 != null && !var0.isEmpty()) {
         int var2 = 0;

         for (int var3 = 0; var3 < var0.length(); var3++) {
            if (var0.charAt(var3) == 30) {
               var1.add(var0.substring(var2, var3));
               var2 = var3 + 1;
            }
         }

         var1.add(var0.substring(var2));
         if (var1.isEmpty()) {
            var1.add("");
         }

         return var1;
      } else {
         var1.add("");
         return var1;
      }
   }
}
