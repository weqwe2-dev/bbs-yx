package Glaxium.POV.integration.bbs;

import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.film.UIClips;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextarea;
import mchorse.bbs_mod.ui.framework.elements.layout.UIDockLayout;
import mchorse.bbs_mod.ui.framework.elements.utils.UIDraggable;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scroll;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import net.minecraft.class_310;

public final class UiScrollSupport {
   private UiScrollSupport() {
   }

   private static boolean hasWindowHandle() {
      class_310 var0 = class_310.method_1551();
      return var0 != null && var0.method_22683() != null && var0.method_22683().method_4490() != 0L;
   }

   private static boolean isAltOrCtrlPressed() {
      return !hasWindowHandle() ? false : Window.isAltPressed() || Window.isCtrlPressed();
   }

   public static boolean tryClickDopeSheetScrollbar(UIKeyframes var0, UIKeyframeDopeSheet var1, boolean var2, boolean var3, UIContext var4) {
      if (var0 != null && var1 != null && var4 != null) {
         if (var0.getGraph() == var1 && !var2 && !var3 && var4.mouseButton == 0) {
            Scroll var5 = var1.getYAxis();
            if (var5 == null || !var5.scrollbar || !var5.hasScrollbar()) {
               return false;
            } else if (!isOverScrollTrack(var5, var0.area, var4.mouseX, var4.mouseY, 16)) {
               return false;
            } else {
               int var6 = var5.opposite ? var5.area.x : var5.area.ex() - 2;
               if (!var5.mouseClicked(var6, var4.mouseY)) {
                  return false;
               } else {
                  try {
                     var5.drag(var6, var4.mouseY);
                  } catch (Throwable var8) {
                  }

                  if (var0.getXAxis() != null) {
                     var0.getXAxis().stopZoom();
                  }

                  var1.stopZoom();
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean handleDopeSheetWheel(UIKeyframeDopeSheet var0, UIKeyframes var1, UIContext var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else if (var2.mouseWheel == 0.0 || var2.mouseWheelHorizontal != 0.0 || isAltOrCtrlPressed()) {
         return false;
      } else if (!var1.area.isInside(var2)) {
         return false;
      } else {
         Scroll var3 = var0.getYAxis();
         if (var3 == null) {
            return false;
         } else {
            boolean var4 = var2.mouseX <= var1.area.x + var1.getLabelWidth();
            boolean var5 = isOverScrollTrack(var3, var1.area, var2.mouseX, var2.mouseY, 16);
            if (!var4 && !var5) {
               return false;
            } else {
               var3.mouseScroll(var2);
               return true;
            }
         }
      }
   }

   public static boolean handleClipsWheel(UIClips var0, UIContext var1) {
      if (var0 == null || var1 == null || var0.vertical == null) {
         return false;
      } else if (var1.mouseWheel == 0.0 || var1.mouseWheelHorizontal != 0.0 || isAltOrCtrlPressed()) {
         return false;
      } else if (!var0.area.isInside(var1)) {
         return false;
      } else if (!isOverScrollTrack(var0.vertical, var0.vertical.area, var1.mouseX, var1.mouseY, 4)) {
         return false;
      } else {
         var0.vertical.mouseScroll(var1);
         return true;
      }
   }

   public static boolean hasActiveScrollbarAt(UIDockLayout var0, int var1, int var2) {
      if (var0 != null && var0.isVisible() && var0.isEnabled()) {
         if (var0.hasParent() && !var0.canBeSeen()) {
            return false;
         } else if (!var0.area.isInside(var1, var2)) {
            return false;
         } else {
            for (IUIElement var4 : var0.getChildren()) {
               if (!(var4 instanceof UIDraggable) && var4 instanceof UIElement var5 && hasActiveScrollbarInTree(var5, var1, var2)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasActiveScrollbarInTree(UIElement var0, int var1, int var2) {
      if (var0 != null && var0.isVisible() && var0.isEnabled()) {
         if (var0 instanceof UIKeyframes var3) {
            if (var3.getGraph() == var3.getDopeSheet()) {
               Scroll var4 = var3.getDopeSheet().getYAxis();
               if (isPointInActiveScrollbar(var4, var1, var2)) {
                  return true;
               }
            }
         } else {
            if (var0 instanceof UIScrollView var7 && isPointInActiveScrollbar(var7.scroll, var1, var2)) {
               return true;
            }

            if (var0 instanceof UIClips var8 && isPointInActiveScrollbar(var8.vertical, var1, var2)) {
               return true;
            }

            if (var0 instanceof UITextarea var9
               && (isPointInActiveScrollbar(var9.vertical, var1, var2) || isPointInActiveScrollbar(var9.horizontal, var1, var2))) {
               return true;
            }

            if (isPointInActiveScrollbar(var0.area.scroll, var1, var2)) {
               return true;
            }
         }

         if (var0 instanceof UIScrollView && !var0.area.isInside(var1, var2)) {
            return false;
         } else {
            for (IUIElement var10 : var0.getChildren()) {
               if (var10 instanceof UIElement var5 && hasActiveScrollbarInTree(var5, var1, var2)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isPointInActiveScrollbar(Scroll var0, int var1, int var2) {
      return var0 != null && var0.scrollbar && var0.hasScrollbar() ? isOverScrollTrack(var0, var0.area, var1, var2, 10) : false;
   }

   private static boolean isOverScrollTrack(Scroll var0, Area var1, int var2, int var3, int var4) {
      if (var0 != null && var1 != null && var0.scrollbar && var0.hasScrollbar()) {
         if (var0.getScrollArea().isInside(var2, var3)) {
            return true;
         } else if (var0.direction == ScrollDirection.VERTICAL && var1.isInside(var2, var3)) {
            int var5 = Math.max(var0.getScrollbarWidth() + var4, 14);
            return var0.opposite ? var2 < var1.x + var5 : var2 >= var1.ex() - var5;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
