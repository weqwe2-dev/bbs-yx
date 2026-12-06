package Glaxium.POV.actions.bossbar;

import java.util.Locale;
import net.minecraft.class_2960;
import net.minecraft.class_1259.class_1260;
import net.minecraft.class_1259.class_1261;

public final class BossBarLooks {
   public static final String[] COLORS = new String[]{"pink", "blue", "red", "green", "yellow", "purple", "white"};
   public static final String[] STYLES = new String[]{"progress", "notched_6", "notched_10", "notched_12", "notched_20"};
   private static final class_2960[] BACKGROUNDS = new class_2960[COLORS.length];
   private static final class_2960[] PROGRESS = new class_2960[COLORS.length];
   private static final class_2960[] NOTCHED_BACKGROUNDS = new class_2960[]{
      class_2960.method_60654("boss_bar/notched_6_background"),
      class_2960.method_60654("boss_bar/notched_10_background"),
      class_2960.method_60654("boss_bar/notched_12_background"),
      class_2960.method_60654("boss_bar/notched_20_background")
   };
   private static final class_2960[] NOTCHED_PROGRESS = new class_2960[]{
      class_2960.method_60654("boss_bar/notched_6_progress"),
      class_2960.method_60654("boss_bar/notched_10_progress"),
      class_2960.method_60654("boss_bar/notched_12_progress"),
      class_2960.method_60654("boss_bar/notched_20_progress")
   };

   private BossBarLooks() {
   }

   public static String colorId(class_1260 var0) {
      return var0 == null ? "pink" : var0.method_5421();
   }

   public static String styleId(class_1261 var0) {
      return var0 == null ? "progress" : var0.method_5425();
   }

   public static int colorIndex(String var0) {
      String var1 = normalize(var0, COLORS[0]);

      for (int var2 = 0; var2 < COLORS.length; var2++) {
         if (COLORS[var2].equals(var1)) {
            return var2;
         }
      }

      return 0;
   }

   public static int styleIndex(String var0) {
      String var1 = normalize(var0, STYLES[0]);

      for (int var2 = 0; var2 < STYLES.length; var2++) {
         if (STYLES[var2].equals(var1)) {
            return var2;
         }
      }

      return 0;
   }

   public static String nextColor(String var0) {
      return COLORS[(colorIndex(var0) + 1) % COLORS.length];
   }

   public static String nextStyle(String var0) {
      return STYLES[(styleIndex(var0) + 1) % STYLES.length];
   }

   public static String displayColor(String var0) {
      String var1 = COLORS[colorIndex(var0)];
      return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
   }

   public static String displayStyle(String var0) {
      return switch (styleIndex(var0)) {
         case 1 -> "Notched 6";
         case 2 -> "Notched 10";
         case 3 -> "Notched 12";
         case 4 -> "Notched 20";
         default -> "Progress";
      };
   }

   public static class_2960 background(String var0) {
      return BACKGROUNDS[colorIndex(var0)];
   }

   public static class_2960 progress(String var0) {
      return PROGRESS[colorIndex(var0)];
   }

   public static class_2960 notchedBackground(String var0) {
      int var1 = styleIndex(var0) - 1;
      return var1 < 0 ? null : NOTCHED_BACKGROUNDS[var1];
   }

   public static class_2960 notchedProgress(String var0) {
      int var1 = styleIndex(var0) - 1;
      return var1 < 0 ? null : NOTCHED_PROGRESS[var1];
   }

   private static String normalize(String var0, String var1) {
      return var0 != null && !var0.isBlank() ? var0.toLowerCase(Locale.ROOT).trim() : var1;
   }

   static {
      for (int var0 = 0; var0 < COLORS.length; var0++) {
         BACKGROUNDS[var0] = class_2960.method_60654("boss_bar/" + COLORS[var0] + "_background");
         PROGRESS[var0] = class_2960.method_60654("boss_bar/" + COLORS[var0] + "_progress");
      }
   }
}
