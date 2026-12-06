package mchorse.bbs_mod.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.minecraft.class_5481;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;
import org.joml.Vector4f;

public class StringUtils {
   public static boolean isInteger(String text) {
      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (!Character.isDigit(c) && (i != 0 || c != '-')) {
            return false;
         }
      }

      return true;
   }

   public static String plainText(class_5481 text) {
      StringBuilder builder = new StringBuilder();
      text.accept((index, style, c) -> {
         builder.append((char)c);
         return true;
      });
      return builder.toString();
   }

   public static String createTimestampFilename() {
      return new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
   }

   public static String resolveExportFilename(String format, String filmName, int width, int height, int fps, int durationTicks) {
      if (format != null && !format.trim().isEmpty()) {
         Date now = new Date();
         String resolved = format.replace("{name}", filmName == null ? "" : filmName)
            .replace("{date}", new SimpleDateFormat("yyyy-MM-dd").format(now))
            .replace("{time}", new SimpleDateFormat("HH-mm-ss").format(now))
            .replace("{datetime}", new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(now))
            .replace("{width}", String.valueOf(width))
            .replace("{height}", String.valueOf(height))
            .replace("{fps}", String.valueOf(fps))
            .replace("{duration}", String.valueOf(Math.round((double)durationTicks / 20.0)));
         resolved = sanitizeFilename(resolved);
         return resolved.isEmpty() ? createTimestampFilename() : resolved;
      } else {
         return createTimestampFilename();
      }
   }

   public static String sanitizeFilename(String name) {
      if (name == null) {
         return "";
      } else {
         String cleaned = name.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t\\x00-\\x1F]", "_");
         return cleaned.replaceAll("[. ]+$", "").trim();
      }
   }

   public static String combinePaths(String a, String b) {
      return combinePaths(a, b, "/");
   }

   public static String combinePaths(String a, String b, String delimeter) {
      return a.isEmpty() ? b : (a.endsWith(delimeter) ? a : a + delimeter) + b;
   }

   public static String leftPad(String input, int totalLength, String pad) {
      return repeat(pad, totalLength - input.length()) + input;
   }

   public static String rightPad(String input, int totalLength, String pad) {
      return input + repeat(pad, totalLength - input.length());
   }

   public static String repeat(String string, int total) {
      if (total > 0 && !string.isEmpty()) {
         int length = string.length();
         if (total < length) {
            return string.substring(0, total);
         } else {
            StringBuilder builder;
            for (builder = new StringBuilder(); total >= 0; total -= length) {
               builder.append(total < length ? string.substring(0, total) : string);
            }

            return builder.toString();
         }
      } else {
         return "";
      }
   }

   public static int countMatches(String string, String match) {
      int c = 0;

      for (int i = 0; i != -1; c++) {
         i = string.indexOf(match, i + 1);
      }

      return c;
   }

   public static int parseHex(String string) {
      return parseHex(string.toCharArray());
   }

   public static int parseHex(char[] chars) {
      int result = 0;
      int length = chars.length;
      if (length > 8) {
         throw new NumberFormatException("Given string \"" + new String(chars) + "\" is longer than 8 symbols...");
      } else {
         for (int i = 0; i < length; i++) {
            char letter = chars[length - 1 - i];
            int value = hexCharToInt(letter);
            if (value < 0) {
               throw new NumberFormatException("Given string \"" + new String(chars) + "\" isn't a hex number...");
            }

            result |= value << i * 4;
         }

         return result;
      }
   }

   public static int hexCharToInt(char character) {
      if (character >= '0' && character <= '9') {
         return character - 48;
      } else if (character >= 'a' && character <= 'f') {
         return character - 97 + 10;
      } else {
         return character >= 65 && character <= 70 ? character - 65 + 10 : -1;
      }
   }

   public static String removeExtension(String path) {
      int lastDot = path.lastIndexOf(46);
      return lastDot >= 0 ? path.substring(0, lastDot) : path;
   }

   public static String extension(String path) {
      int lastDot = path.lastIndexOf(46);
      return lastDot >= 0 ? path.substring(lastDot + 1) : "";
   }

   public static String replaceExtension(String path, String extension) {
      path = removeExtension(path);
      return path + "." + extension;
   }

   public static String fileName(String path) {
      int lastSlash = path.endsWith("/") ? path.lastIndexOf(47, path.length() - 2) : path.lastIndexOf(47);
      return lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
   }

   public static String parentPath(String path) {
      int lastSlash = path.endsWith("/") ? path.lastIndexOf(47, path.length() - 2) : path.lastIndexOf(47);
      return lastSlash >= 0 ? path.substring(0, lastSlash) : "";
   }

   public static String processColoredText(String text) {
      if (!text.contains("[")) {
         return text;
      } else {
         StringBuilder builder = new StringBuilder();
         int i = 0;

         for (int c = text.length(); i < c; i++) {
            char character = text.charAt(i);
            if (character == '\\' && i < c - 1 && text.charAt(i + 1) == '[') {
               builder.append('[');
               i++;
            } else {
               builder.append(character == '[' ? "§" : character);
            }
         }

         return builder.toString();
      }
   }

   public static String findCommonPrefix(List<String> strings) {
      if (strings != null && !strings.isEmpty()) {
         String shortest = strings.get(0);

         for (String s : strings) {
            if (s.length() < shortest.length()) {
               shortest = s;
            }
         }

         for (int i = 0; i < shortest.length(); i++) {
            char currentChar = shortest.charAt(i);

            for (String sx : strings) {
               if (sx.charAt(i) != currentChar) {
                  return shortest.substring(0, i);
               }
            }
         }

         return shortest;
      } else {
         return "";
      }
   }

   public static String vector4fToString(Vector4f vector) {
      return "(" + vector.x + ", " + vector.y + ", " + vector.z + ", " + vector.w + ")";
   }

   public static String vector3fToString(Vector3f vector) {
      return "(" + vector.x + ", " + vector.y + ", " + vector.z + ")";
   }

   public static String vector4dToString(Vector4d vector) {
      return "(" + vector.x + ", " + vector.y + ", " + vector.z + ", " + vector.w + ")";
   }

   public static String vector3dToString(Vector3d vector) {
      return "(" + vector.x + ", " + vector.y + ", " + vector.z + ")";
   }
}
