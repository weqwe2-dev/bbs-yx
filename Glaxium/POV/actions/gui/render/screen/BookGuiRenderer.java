package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.data.BookSnapshot;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3532;
import net.minecraft.class_5244;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_5481;
import net.minecraft.class_2561.class_2562;

public final class BookGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final BookGuiRenderer INSTANCE = new BookGuiRenderer();
   private static final class_2960 PAGE_FORWARD = class_2960.method_60654("widget/page_forward");
   private static final class_2960 PAGE_FORWARD_HIGHLIGHTED = class_2960.method_60654("widget/page_forward_highlighted");
   private static final class_2960 PAGE_BACKWARD = class_2960.method_60654("widget/page_backward");
   private static final class_2960 PAGE_BACKWARD_HIGHLIGHTED = class_2960.method_60654("widget/page_backward_highlighted");
   private static final class_2960 WIDGET_BUTTON = class_2960.method_60654("widget/button");
   private static final class_2960 WIDGET_BUTTON_HIGHLIGHTED = class_2960.method_60654("widget/button_highlighted");

   private BookGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawChrome(var1.batcher, var1.clip, var1.guiId, var1.localTick, var1.opacity, var2, var3);
   }

   private static void drawChrome(Batcher2D var0, GuiPovActionClip var1, String var2, float var3, float var4, float var5, float var6) {
      boolean var7 = GuiTextRenderer.sampleBool(var1.getBookWritable(var2), var3, false);
      boolean var8 = var7 && GuiTextRenderer.sampleBool(var1.getBookSigning(var2), var3, false);
      List var9 = BookSnapshot.unpack(GuiTextRenderer.sampleString(var1.getBookPages(var2), var3, ""));
      int var10 = Math.max(1, var9.size());
      int var11 = class_3532.method_15340(GuiTextRenderer.sampleInt(var1.getBookPage(var2), var3, 0), 0, var10 - 1);
      String var12 = GuiTextRenderer.sampleString(var1.getBookTitle(var2), var3, "");
      String var13 = GuiTextRenderer.sampleString(var1.getBookAuthor(var2), var3, "");
      int var14 = GuiTextRenderer.sampleInt(var1.getBookSelStart(var2), var3, 0);
      int var15 = GuiTextRenderer.sampleInt(var1.getBookSelEnd(var2), var3, 0);
      class_327 var16 = class_310.method_1551().field_1772;
      int var17 = bookInk(var4);
      if (var8) {
         class_5250 var18 = class_2561.method_43471("book.editTitle");
         var0.getContext().method_51439(var16, var18, 36 + (114 - var16.method_27525(var18)) / 2, 34, var17, false);
         int var19 = 36 + (114 - var16.method_1727(var12)) / 2;
         var0.getContext().method_51433(var16, var12, var19, 50, var17, false);
         class_5250 var20 = class_2561.method_43469("book.byAuthor", new Object[]{var13});
         var0.getContext().method_51439(var16, var20, 36 + (114 - var16.method_27525(var20)) / 2, 60, bookInk(var4) | 5592405, false);
         var0.getContext().method_51440(var16, class_2561.method_43471("book.finalizeWarning"), 36, 82, 114, var17);
         drawBookTitleCaret(var0, var12, var19, 50, var14, var15, var4);
      } else {
         String var25 = (String)var9.get(var11);
         Object var26 = var7 ? class_2561.method_43470(var25) : parseBookPage(var25);
         List var21 = var16.method_1728((class_5348)var26, 114);

         for (int var22 = 0; var22 < var21.size(); var22++) {
            var0.getContext().method_51430(var16, (class_5481)var21.get(var22), 36, 32 + var22 * 9, var17, false);
         }

         class_5250 var27 = class_2561.method_43469("book.pageIndicator", new Object[]{var11 + 1, var10});
         var0.getContext().method_51439(var16, var27, 148 - var16.method_27525(var27), 18, var17, false);
         if (var11 > 0) {
            boolean var23 = GuiTextRenderer.inBounds(var5, var6, 43, 159, 23, 13);
            var0.getContext().method_52706(var23 ? PAGE_BACKWARD_HIGHLIGHTED : PAGE_BACKWARD, 43, 159, 23, 13);
         }

         if (var7 || var11 < var10 - 1) {
            boolean var24 = GuiTextRenderer.inBounds(var5, var6, 116, 159, 23, 13);
            var0.getContext().method_52706(var24 ? PAGE_FORWARD_HIGHLIGHTED : PAGE_FORWARD, 116, 159, 23, 13);
         }

         if (var7) {
            drawBookPageCaret(var0, var25, var14, var15, var4);
         }
      }

      if (var8) {
         drawBookButton(var0, -4, 196, 98, 20, class_2561.method_43471("book.finalizeButton"), var5, var6, var4);
         drawBookButton(var0, 98, 196, 98, 20, class_5244.field_24335, var5, var6, var4);
      } else if (var7) {
         drawBookButton(var0, -4, 196, 98, 20, class_2561.method_43471("book.signButton"), var5, var6, var4);
         drawBookButton(var0, 98, 196, 98, 20, class_5244.field_24334, var5, var6, var4);
      } else {
         drawBookButton(var0, -4, 196, 200, 20, class_5244.field_24334, var5, var6, var4);
      }
   }

   private static class_5348 parseBookPage(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            class_5250 var1 = class_2562.method_10877(var0, class_310.method_1551().field_1687.method_30349());
            return var1 != null ? var1 : class_2561.method_43470(var0);
         } catch (Exception var2) {
            return class_2561.method_43470(var0);
         }
      } else {
         return class_5348.field_25310;
      }
   }

   private static void drawBookButton(Batcher2D var0, int var1, int var2, int var3, int var4, class_2561 var5, float var6, float var7, float var8) {
      boolean var9 = GuiTextRenderer.inBounds(var6, var7, var1, var2, var3, var4);
      var0.getContext().method_52706(var9 ? WIDGET_BUTTON_HIGHLIGHTED : WIDGET_BUTTON, var1, var2, var3, var4);
      class_327 var10 = class_310.method_1551().field_1772;
      int var11 = (int)(255.0F * var8) << 24 | 16777215;
      var0.getContext().method_27534(var10, var5, var1 + var3 / 2, var2 + (var4 - 8) / 2, var11);
   }

   private static int bookInk(float var0) {
      return (int)(255.0F * var0) << 24;
   }

   private static void drawBookPageCaret(Batcher2D var0, String var1, int var2, int var3, float var4) {
      String var5 = var1 == null ? "" : var1;
      class_327 var6 = class_310.method_1551().field_1772;
      ArrayList var7 = new ArrayList();
      var6.method_27527().method_27485(var5, 114, class_2583.field_24360, true, (var2x, var3x, var4x) -> var7.add(var5.substring(var3x, var4x)));
      if (var7.isEmpty()) {
         var7.add("");
      }

      int var8 = class_3532.method_15340(Math.min(var2, var3), 0, var5.length());
      int var9 = class_3532.method_15340(Math.max(var2, var3), 0, var5.length());
      int var10 = 0;

      for (int var11 = 0; var11 < var7.size(); var11++) {
         String var12 = (String)var7.get(var11);
         int var14 = var10 + var12.length();
         int var15 = 32 + var11 * 9;
         if (var8 != var9 && var9 > var10 && var8 < var14) {
            int var16 = 36 + var6.method_1727(var12.substring(0, Math.max(0, var8 - var10)));
            int var17 = 36 + var6.method_1727(var12.substring(0, Math.min(var12.length(), var9 - var10)));
            var0.getContext().method_51739(class_1921.method_51786(), var16, var15 - 1, var17, var15 + 9, -16776961);
         }

         var10 = var14;
      }

      if (var8 == var9 && class_156.method_658() / 300L % 2L == 0L) {
         int var18 = class_3532.method_15340(var2, 0, var5.length());
         byte var20 = 32;
         String var13 = "";

         for (String var23 : var7) {
            if (var18 <= var23.length()) {
               var13 = var23;
               break;
            }

            var18 -= var23.length();
            var20 += 9;
         }

         var18 = class_3532.method_15340(var18, 0, var13.length());
         int var22 = 36 + var6.method_1727(var13.substring(0, var18));
         int var24 = (int)(255.0F * var4) << 24;
         if (var18 < var13.length()) {
            var0.getContext().method_51739(class_1921.method_51785(), var22, var20 - 1, var22 + 1, var20 + 10, var24);
         } else {
            var0.getContext().method_51433(class_310.method_1551().field_1772, "_", var22, var20, var24, false);
         }
      }
   }

   private static void drawBookTitleCaret(Batcher2D var0, String var1, int var2, int var3, int var4, int var5, float var6) {
      String var8 = var1 == null ? "" : var1;
      class_327 var9 = class_310.method_1551().field_1772;
      int var10 = class_3532.method_15340(Math.min(var4, var5), 0, var8.length());
      int var7;
      if (var10 != (var7 = class_3532.method_15340(Math.max(var4, var5), 0, var8.length()))) {
         int var11 = var2 + var9.method_1727(var8.substring(0, var10));
         int var12 = var2 + var9.method_1727(var8.substring(0, var7));
         var0.getContext().method_51739(class_1921.method_51786(), var11, var3 - 1, var12, var3 + 9, -16776961);
      }

      if (var10 == var7 && class_156.method_658() / 300L % 2L == 0L) {
         int var13 = class_3532.method_15340(var4, 0, var8.length());
         int var14 = var2 + var9.method_1727(var8.substring(0, var13));
         var0.getContext().method_51433(var9, "_", var14, var3, bookInk(var6), false);
      }
   }
}
