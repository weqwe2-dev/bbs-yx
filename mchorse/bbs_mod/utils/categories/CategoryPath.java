package mchorse.bbs_mod.utils.categories;

public class CategoryPath {
   public static final String SEPARATOR = "/";
   public static final int MAX_DEPTH = 8;

   public static String normalize(String raw) {
      if (raw == null) {
         return "";
      } else {
         StringBuilder builder = new StringBuilder();
         int depth = 0;

         for (String segment : raw.split("/")) {
            String trimmed = segment.trim();
            if (!trimmed.isEmpty()) {
               if (depth >= 8) {
                  break;
               }

               if (depth > 0) {
                  builder.append("/");
               }

               builder.append(trimmed);
               depth++;
            }
         }

         return builder.toString();
      }
   }

   public static String name(String path) {
      int index = path.lastIndexOf("/");
      return index < 0 ? path : path.substring(index + 1);
   }

   public static String parent(String path) {
      int index = path.lastIndexOf("/");
      return index < 0 ? "" : path.substring(0, index);
   }

   public static String join(String parent, String name) {
      return normalize(parent.isEmpty() ? name : parent + "/" + name);
   }

   public static int depth(String path) {
      if (path.isEmpty()) {
         return 0;
      } else {
         int depth = 1;

         for (int i = 0; i < path.length(); i++) {
            if (path.charAt(i) == '/') {
               depth++;
            }
         }

         return depth;
      }
   }

   public static boolean isInside(String path, String ancestor) {
      return ancestor.isEmpty() ? !path.isEmpty() : path.equals(ancestor) || path.startsWith(ancestor + "/");
   }

   public static String reparent(String path, String from, String to) {
      return !from.isEmpty() && isInside(path, from) ? normalize(to + path.substring(from.length())) : path;
   }
}
