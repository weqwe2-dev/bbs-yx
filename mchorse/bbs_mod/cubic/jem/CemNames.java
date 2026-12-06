package mchorse.bbs_mod.cubic.jem;

import java.util.Arrays;
import java.util.stream.Stream;

public final class CemNames {
   private static final String BABY = "_baby";
   private static final String[] CLIMATES = new String[]{"cold_", "warm_"};
   private static final String[] MATERIAL_LAYERS = new String[]{
      "_outer", "_saddle", "_armor", "_decor", "_patch", "_collar", "_wool", "_undercoat", "_harness", "_ropes"
   };
   private static final String[] LAYERS = Stream.concat(Arrays.stream(MATERIAL_LAYERS), Stream.of("_charge")).toArray(String[]::new);

   private CemNames() {
   }

   public static CemNames.Layer layer(String file) {
      String name = file;
      String layer = null;
      boolean stripped = true;

      while (stripped) {
         stripped = false;

         for (String suffix : MATERIAL_LAYERS) {
            if (name.endsWith(suffix) && name.length() > suffix.length()) {
               String part = suffix.substring(1);
               layer = layer == null ? part : part + "_" + layer;
               name = name.substring(0, name.length() - suffix.length());
               stripped = true;
            }
         }
      }

      return layer == null ? null : new CemNames.Layer(name, layer);
   }

   public static String entity(String file) {
      String name = stripDigits(file.replace("_baby", ""));

      for (String climate : CLIMATES) {
         if (name.startsWith(climate)) {
            name = name.substring(climate.length());
         }
      }

      boolean stripped = true;

      while (stripped) {
         stripped = false;

         for (String suffix : LAYERS) {
            if (name.endsWith(suffix) && name.length() > suffix.length()) {
               name = stripDigits(name.substring(0, name.length() - suffix.length()));
               stripped = true;
            }
         }
      }

      return name;
   }

   public static boolean baby(String file) {
      return file.contains("_baby");
   }

   public static String stripDigits(String name) {
      int end = name.length();

      while (end > 0 && Character.isDigit(name.charAt(end - 1))) {
         end--;
      }

      return name.substring(0, end);
   }

   public static record Layer(String base, String name) {
   }
}
