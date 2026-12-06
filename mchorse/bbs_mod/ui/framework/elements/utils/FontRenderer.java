package mchorse.bbs_mod.ui.framework.elements.utils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_327;

@Environment(EnvType.CLIENT)
public class FontRenderer {
   public static final int DEFAULT_LINE_HEIGHT = 12;
   private class_327 renderer;
   private int height;
   private int lineHeight = 12;

   public static List<String> wrap(class_327 renderer, String string, int width) {
      return renderer.method_1728(class_2561.method_43470(string), width).stream().map(ot -> {
         StringBuilder builder = new StringBuilder();
         FontRenderer.StyleHolder holder = new FontRenderer.StyleHolder(class_2583.field_24360);
         ot.accept((a, b, c) -> {
            if (!Objects.equals(b, holder.style)) {
               styleToString(builder, b);
               holder.style = b;
            }

            builder.appendCodePoint(c);
            return true;
         });
         return builder.toString();
      }).collect(Collectors.toList());
   }

   private static void styleToString(StringBuilder b, class_2583 style) {
      if (!style.method_10967()) {
         b.append("§r");
      }

      if (style.method_10973() != null) {
         String var2 = style.method_10973().method_27721();
         switch (var2) {
            case "black":
               b.append("§0");
               break;
            case "dark_blue":
               b.append("§1");
               break;
            case "dark_green":
               b.append("§2");
               break;
            case "dark_aqua":
               b.append("§3");
               break;
            case "dark_red":
               b.append("§4");
               break;
            case "dark_purple":
               b.append("§5");
               break;
            case "gold":
               b.append("§6");
               break;
            case "gray":
               b.append("§7");
               break;
            case "dark_gray":
               b.append("§8");
               break;
            case "blue":
               b.append("§9");
               break;
            case "green":
               b.append("§a");
               break;
            case "aqua":
               b.append("§b");
               break;
            case "red":
               b.append("§c");
               break;
            case "light_purple":
               b.append("§d");
               break;
            case "yellow":
               b.append("§e");
               break;
            case "white":
               b.append("§f");
         }
      }

      if (style.method_10987()) {
         b.append("§k");
      }

      if (style.method_10984()) {
         b.append("§l");
      }

      if (style.method_10986()) {
         b.append("§m");
      }

      if (style.method_10965()) {
         b.append("§n");
      }

      if (style.method_10966()) {
         b.append("§o");
      }
   }

   public void setRenderer(class_327 renderer) {
      this.setRenderer(renderer, 9 - 2, 12);
   }

   public void setRenderer(class_327 renderer, int height, int lineHeight) {
      this.renderer = renderer;
      this.height = height;
      this.lineHeight = lineHeight;
   }

   public class_327 getRenderer() {
      return this.renderer;
   }

   public int getWidth(String string) {
      return this.renderer.method_1727(string);
   }

   public int getHeight() {
      return this.height;
   }

   public int getLineHeight() {
      return this.lineHeight;
   }

   public List<String> wrap(String string, int width) {
      return wrap(this.renderer, string, width);
   }

   public String limitToWidth(String str, int width) {
      return this.limitToWidth(str, "...", width);
   }

   public String limitToWidth(String str, String suffix, int width) {
      if (str.isEmpty()) {
         return str;
      } else {
         int w = this.renderer.method_1727(str);
         if (w < width) {
            return str;
         } else {
            int sw = this.renderer.method_1727(suffix);

            int i;
            for (i = str.length() - 1; w + sw >= width && i > 0; i--) {
               w -= this.renderer.method_1727(String.valueOf(str.charAt(i)));
            }

            str = str.substring(0, i);
            return str.isEmpty() ? str : str + suffix;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static class StyleHolder {
      public class_2583 style;

      public StyleHolder(class_2583 style) {
         this.style = style;
      }
   }
}
