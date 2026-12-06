package Glaxium.POV.actions.chat.editor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextarea;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.Cursor;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.TextLine;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;

public class UIFormattedTextarea extends UITextarea<UIFormattedTextarea.FormattedLine> {
   public static final int[][] MC_COLOR_MAP = new int[][]{
      {0, 48},
      {170, 49},
      {43520, 50},
      {43690, 51},
      {11141120, 52},
      {11141290, 53},
      {16755200, 54},
      {11184810, 55},
      {5592405, 56},
      {5592575, 57},
      {5635925, 97},
      {5636095, 98},
      {16733525, 99},
      {16733695, 100},
      {16777045, 101},
      {16777215, 102}
   };
   private String currentActiveFormat = "§f";

   public UIFormattedTextarea(Consumer<String> var1) {
      super(var1);
      this.background().wrap().padding(2);
   }

   @Override
   public int getWrappedWidth() {
      return Math.max(10, this.area.w - this.padding * 2 - 2);
   }

   @Override
   protected void recalculateSizes() {
      super.recalculateSizes();
      this.horizontal.scrollSize = 0;
   }

   protected UIFormattedTextarea.FormattedLine createTextLine(String var1) {
      return new UIFormattedTextarea.FormattedLine(var1);
   }

   public void setFormattedText(String var1) {
      this.text.clear();
      if (var1 != null && !var1.isEmpty()) {
         for (String var6 : var1.split("\n", -1)) {
            StringBuilder var7 = new StringBuilder();
            ArrayList var8 = new ArrayList();
            String var9 = "§f";

            for (int var10 = 0; var10 < var6.length(); var10++) {
               char var11 = var6.charAt(var10);
               if (var11 == 167 && var10 + 1 < var6.length()) {
                  char var12 = var6.charAt(var10 + 1);
                  if (var12 == 'r' || var12 == 'R') {
                     var9 = "§f";
                  } else if ("0123456789abcdef".indexOf(Character.toLowerCase(var12)) >= 0) {
                     var9 = "§" + Character.toLowerCase(var12);
                  } else if ("lmonk".indexOf(Character.toLowerCase(var12)) >= 0) {
                     var9 = var9 + "§" + Character.toLowerCase(var12);
                  }

                  var10++;
               } else {
                  var7.append(var11);
                  var8.add(var9);
               }
            }

            UIFormattedTextarea.FormattedLine var13 = new UIFormattedTextarea.FormattedLine(var7.toString(), var8);
            this.text.add(var13);
         }

         this.cursor.set(0, 0);
         this.deselect();
         if (this.area.w > 0) {
            this.recalculateWrapping();
            this.recalculateSizes();
         }
      } else {
         this.text.add(new UIFormattedTextarea.FormattedLine(""));
         this.cursor.set(0, 0);
         this.deselect();
      }
   }

   public String getFormattedText() {
      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < this.text.size(); var2++) {
         if (var2 > 0) {
            var1.append("\n");
         }

         UIFormattedTextarea.FormattedLine var3 = this.text.get(var2);
         String var4 = null;

         for (int var5 = 0; var5 < var3.text.length(); var5++) {
            String var6 = var5 < var3.formats.size() ? var3.formats.get(var5) : "§f";
            if (!var6.equals(var4)) {
               var1.append(var6);
               var4 = var6;
            }

            var1.append(var3.text.charAt(var5));
         }
      }

      return var1.toString();
   }

   public static int getColorRgb(char var0) {
      char var1 = Character.toLowerCase(var0);

      for (int[] var5 : MC_COLOR_MAP) {
         if (var5[1] == var1) {
            return var5[0];
         }
      }

      return 16777215;
   }

   public static char extractColorChar(String var0) {
      if (var0 == null) {
         return 'f';
      } else {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            if (var0.charAt(var1) == 167 && var1 + 1 < var0.length()) {
               char var2 = Character.toLowerCase(var0.charAt(var1 + 1));
               if ("0123456789abcdef".indexOf(var2) >= 0) {
                  return var2;
               }

               var1++;
            }
         }

         return 'f';
      }
   }

   public int getSelectedColor() {
      if (this.isSelected()) {
         Cursor var1 = this.getMin();
         Cursor var2 = this.getMax();
         if (var1.line != var2.line || var1.offset != var2.offset) {
            Character var3 = null;

            for (int var4 = var1.line; var4 <= var2.line && var4 < this.text.size(); var4++) {
               UIFormattedTextarea.FormattedLine var5 = this.text.get(var4);
               int var6 = var4 == var1.line ? var1.offset : 0;
               int var7 = var4 == var2.line ? var2.offset : var5.text.length();

               for (int var8 = var6; var8 < var7 && var8 < var5.formats.size(); var8++) {
                  char var9 = extractColorChar(var5.formats.get(var8));
                  if (var3 == null) {
                     var3 = var9;
                  } else if (var3 != var9) {
                     return 0;
                  }
               }
            }

            if (var3 != null) {
               return getColorRgb(var3);
            }
         }
      }

      if (this.hasLine(this.cursor.line)) {
         UIFormattedTextarea.FormattedLine var10 = this.text.get(this.cursor.line);
         int var12 = this.cursor.offset;
         if (var12 >= var10.formats.size()) {
            var12 = var10.formats.size() - 1;
         }

         if (var12 >= 0 && var12 < var10.formats.size()) {
            char var13 = extractColorChar(var10.formats.get(var12));
            return getColorRgb(var13);
         }
      }

      char var11 = extractColorChar(this.currentActiveFormat);
      return getColorRgb(var11);
   }

   @Override
   public void writeCharacter(String var1) {
      if (this.hasLine(this.cursor.line)) {
         UIFormattedTextarea.FormattedLine var2 = this.text.get(this.cursor.line);
         int var3 = this.cursor.offset;
         String var4 = this.currentActiveFormat != null
            ? this.currentActiveFormat
            : (var3 > 0 && var3 <= var2.formats.size() ? var2.formats.get(var3 - 1) : "§f");
         super.writeCharacter(var1);

         for (int var5 = 0; var5 < var1.length(); var5++) {
            if (var3 + var5 <= var2.formats.size()) {
               var2.formats.add(var3 + var5, var4);
            } else {
               var2.formats.add(var4);
            }
         }
      } else {
         super.writeCharacter(var1);
      }

      this.notifyFormattedChanged();
   }

   @Override
   public String deleteCharacter() {
      if (this.hasLine(this.cursor.line)) {
         UIFormattedTextarea.FormattedLine var1 = this.text.get(this.cursor.line);
         int var2 = this.cursor.offset;
         if (var2 > 0 && var2 <= var1.formats.size()) {
            var1.formats.remove(var2 - 1);
         }
      }

      String var3 = super.deleteCharacter();
      this.notifyFormattedChanged();
      return var3;
   }

   @Override
   public void deleteSelection() {
      if (this.isSelected()) {
         Cursor var1 = this.getMin();
         Cursor var2 = this.getMax();
         if (var1.line == var2.line && this.hasLine(var1.line)) {
            UIFormattedTextarea.FormattedLine var7 = this.text.get(var1.line);
            int var9 = Math.min(var1.offset, var2.offset);
            int var10 = Math.max(var1.offset, var2.offset);

            for (int var6 = var10 - 1; var6 >= var9 && var6 < var7.formats.size(); var6--) {
               var7.formats.remove(var6);
            }
         } else {
            for (int var3 = var2.line; var3 >= var1.line; var3--) {
               if (this.hasLine(var3)) {
                  UIFormattedTextarea.FormattedLine var5 = this.text.get(var3);
                  if (var3 == var2.line) {
                     for (int var8 = var2.offset - 1; var8 >= 0 && var8 < var5.formats.size(); var8--) {
                        var5.formats.remove(var8);
                     }
                  } else if (var3 == var1.line) {
                     for (int var4 = var5.formats.size() - 1; var4 >= var1.offset; var4--) {
                        var5.formats.remove(var4);
                     }
                  }
               }
            }
         }

         super.deleteSelection();
         this.notifyFormattedChanged();
      }
   }

   @Override
   public void writeNewLine() {
      if (this.hasLine(this.cursor.line)) {
         UIFormattedTextarea.FormattedLine var1 = this.text.get(this.cursor.line);
         int var2 = this.cursor.offset;
         ArrayList var3 = new ArrayList();
         if (var2 < var1.formats.size()) {
            var3.addAll(var1.formats.subList(var2, var1.formats.size()));
            var1.formats.subList(var2, var1.formats.size()).clear();
         }

         super.writeNewLine();
         if (this.hasLine(this.cursor.line)) {
            UIFormattedTextarea.FormattedLine var4 = this.text.get(this.cursor.line);
            var4.formats.clear();
            var4.formats.addAll(var3);
         }
      } else {
         super.writeNewLine();
      }

      this.notifyFormattedChanged();
   }

   public void applyFormat(String var1) {
      if (this.isSelected()) {
         Cursor var2 = this.getMin();
         Cursor var3 = this.getMax();

         for (int var4 = var2.line; var4 <= var3.line && var4 < this.text.size(); var4++) {
            UIFormattedTextarea.FormattedLine var5 = this.text.get(var4);
            int var6 = var4 == var2.line ? var2.offset : 0;
            int var7 = var4 == var3.line ? var3.offset : var5.text.length();

            for (int var8 = var6; var8 < var7 && var8 < var5.formats.size(); var8++) {
               String var9 = var5.formats.get(var8);
               if (isColorCode(var1)) {
                  String var10 = extractStyles(var9);
                  var5.formats.set(var8, var1 + var10);
               } else if (var9.contains(var1)) {
                  var5.formats.set(var8, var9.replace(var1, ""));
               } else {
                  var5.formats.set(var8, var9 + var1);
               }
            }
         }
      } else if (isColorCode(var1)) {
         String var11 = extractStyles(this.currentActiveFormat != null ? this.currentActiveFormat : "§f");
         this.currentActiveFormat = var1 + var11;
      } else {
         String var12 = this.currentActiveFormat != null ? this.currentActiveFormat : "§f";
         this.currentActiveFormat = var12.contains(var1) ? var12.replace(var1, "") : var12 + var1;
      }

      this.notifyFormattedChanged();
   }

   public void applyNormal() {
      if (this.isSelected()) {
         Cursor var1 = this.getMin();
         Cursor var2 = this.getMax();

         for (int var3 = var1.line; var3 <= var2.line && var3 < this.text.size(); var3++) {
            UIFormattedTextarea.FormattedLine var4 = this.text.get(var3);
            int var5 = var3 == var1.line ? var1.offset : 0;
            int var6 = var3 == var2.line ? var2.offset : var4.text.length();

            for (int var7 = var5; var7 < var6 && var7 < var4.formats.size(); var7++) {
               char var8 = extractColorChar(var4.formats.get(var7));
               var4.formats.set(var7, "§" + var8);
            }
         }
      } else {
         char var9 = extractColorChar(this.currentActiveFormat);
         this.currentActiveFormat = "§" + var9;
      }

      this.notifyFormattedChanged();
   }

   private void notifyFormattedChanged() {
      if (this.callback != null) {
         this.callback.accept(this.getFormattedText());
      }
   }

   private static boolean isColorCode(String var0) {
      if (var0 != null && var0.length() >= 2 && var0.charAt(0) == 167) {
         char var1 = Character.toLowerCase(var0.charAt(1));
         return "0123456789abcdef".indexOf(var1) >= 0;
      } else {
         return false;
      }
   }

   private static String extractStyles(String var0) {
      if (var0 == null) {
         return "";
      } else {
         StringBuilder var1 = new StringBuilder();

         for (int var2 = 0; var2 < var0.length(); var2++) {
            if (var0.charAt(var2) == 167 && var2 + 1 < var0.length()) {
               char var3 = Character.toLowerCase(var0.charAt(var2 + 1));
               if ("lmno".indexOf(var3) >= 0) {
                  var1.append("§").append(var3);
               }

               var2++;
            }
         }

         return var1.toString();
      }
   }

   @Override
   protected void renderTextLine(UIContext var1, String var2, int var3, int var4, int var5, int var6) {
      if (var3 >= 0 && var3 < this.text.size()) {
         UIFormattedTextarea.FormattedLine var7 = this.text.get(var3);
         FontRenderer var8 = this.getFont();
         int var9 = var5;
         int var10 = 0;
         if (var7.wrappedLines != null && var4 > 0) {
            for (int var11 = 0; var11 < var4; var11++) {
               var10 += var7.wrappedLines.get(var11).length();
            }
         }

         for (int var15 = 0; var15 < var2.length(); var15++) {
            int var12 = var10 + var15;
            String var13 = var12 < var7.formats.size() ? var7.formats.get(var12) : "§f";
            String var14 = String.valueOf(var2.charAt(var15));
            var1.batcher.text(var13 + var14, (float)var9, (float)var6, -1, true);
            var9 += var8.getWidth(var14);
         }
      } else {
         super.renderTextLine(var1, var2, var3, var4, var5, var6);
      }
   }

   public static class FormattedLine extends TextLine {
      public final List<String> formats = new ArrayList<>();

      public FormattedLine(String var1) {
         super(var1);

         for (int var2 = 0; var2 < var1.length(); var2++) {
            this.formats.add("§f");
         }
      }

      public FormattedLine(String var1, List<String> var2) {
         super(var1);
         this.formats.addAll(var2);

         while (this.formats.size() < var1.length()) {
            this.formats.add("§f");
         }
      }

      @Override
      public void calculateWrappedLines(FontRenderer var1, int var2) {
         if (!this.text.isEmpty() && var1.getWidth(this.text) > var2) {
            ArrayList var3 = new ArrayList();
            int var4 = 0;
            int var5 = this.text.length();

            while (var4 < var5) {
               int var6 = var4;

               while (var6 < var5 && var1.getWidth(this.text.substring(var4, var6 + 1)) <= var2) {
                  var6++;
               }

               if (var6 == var5) {
                  var3.add(this.text.substring(var4));
                  break;
               }

               if (var6 == var4) {
                  var6 = var4 + 1;
               } else {
                  String var7 = this.text.substring(var4, var6);
                  int var8 = var7.lastIndexOf(32);
                  if (var8 > 0 && var8 >= var7.length() - 4) {
                     var6 = var4 + var8 + 1;
                  }
               }

               var3.add(this.text.substring(var4, var6));
               var4 = var6;
            }

            this.wrappedLines = var3.size() < 2 ? null : var3;
         } else {
            this.wrappedLines = null;
         }
      }
   }
}
