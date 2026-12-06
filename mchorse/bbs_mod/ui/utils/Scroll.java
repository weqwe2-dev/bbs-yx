package mchorse.bbs_mod.ui.utils;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class Scroll {
   private static Area temporary = new Area();
   public int scrollItemSize;
   public int scrollSize;
   private double scroll;
   public boolean dragging;
   public int scrollSpeed = 10;
   public ScrollDirection direction = ScrollDirection.VERTICAL;
   public boolean opposite;
   public boolean cancelScrollEdge = false;
   public boolean scrollbar = true;
   public final Area area;
   private float scrollbarRatio;
   private double targetScroll;
   private BooleanSupplier smoothScrolling;
   private IntSupplier wheelScrollStep;
   public static final int HANDLE_COLOR = -11709862;
   public static final int HANDLE_ACTIVE_COLOR = -9538436;
   public static final int AUTO_SCROLL_EDGE = 24;
   public static final int AUTO_SCROLL_SPEED = 6;

   public static void bar(Batcher2D batcher, int x1, int y1, int x2, int y2) {
      bar(batcher, x1, y1, x2, y2, -11709862);
   }

   public static void bar(Batcher2D batcher, int x1, int y1, int x2, int y2, int fill) {
      if (x2 - x1 != 0 && y2 - y1 != 0) {
         batcher.surfaceBox(x1, y1, x2, y2, fill, true, false);
      }
   }

   public Scroll(Area area) {
      this.area = area;
      this.area.scroll = this;
   }

   public Scroll(Area area, int itemSize) {
      this(area);
      this.scrollItemSize = itemSize;
   }

   public Scroll(Area area, int itemSize, ScrollDirection direction) {
      this(area, itemSize);
      this.direction = direction;
   }

   public Scroll cancelScrolling() {
      this.cancelScrollEdge = true;
      return this;
   }

   public Scroll opposite() {
      this.opposite = true;
      return this;
   }

   public Scroll noScrollbar() {
      this.scrollbar = false;
      return this;
   }

   public Scroll smoothScrolling(BooleanSupplier supplier) {
      this.smoothScrolling = supplier;
      return this;
   }

   public Scroll wheelScrollStep(IntSupplier supplier) {
      this.wheelScrollStep = supplier;
      return this;
   }

   private int getWheelScrollStep() {
      return this.wheelScrollStep == null ? 0 : Math.max(0, this.wheelScrollStep.getAsInt());
   }

   private void scrollByStep(double scroll) {
      int step = this.getWheelScrollStep();
      if (step > 0 && scroll != 0.0) {
         double target = this.targetScroll;
         double epsilon = 1.0E-4;
         boolean forward = scroll > 0.0;
         if (forward) {
            double snapped = Math.floor(target / (double)step) * (double)step;
            if (target - snapped > epsilon) {
               this.scrollTo(snapped + (double)step);
            } else {
               this.scrollTo(target + (double)step);
            }
         } else {
            double snapped = Math.ceil(target / (double)step) * (double)step;
            if (snapped - target > epsilon) {
               this.scrollTo(snapped - (double)step);
            } else {
               this.scrollTo(target - (double)step);
            }
         }
      } else {
         this.scrollBy(scroll);
      }
   }

   public int getScrollbarWidth() {
      return BBSSettings.scrollbarWidth.get();
   }

   public void setSize(int items) {
      this.scrollSize = items * this.scrollItemSize;
   }

   public double getScroll() {
      return this.scroll;
   }

   public void setScroll(double x) {
      this.scroll = this.targetScroll = x;
      this.clamp();
   }

   public void scrollBy(double x) {
      this.scrollTo(this.targetScroll + x);
   }

   public void autoScrollAt(int x, int y, int edge, double speed) {
      if (this.area.isInside(x, y)) {
         boolean vertical = this.direction == ScrollDirection.VERTICAL;
         int position = vertical ? y : x;
         int start = vertical ? this.area.y : this.area.x;
         int end = vertical ? this.area.ey() : this.area.ex();
         if (position < start + edge) {
            this.scrollBy(-speed);
         } else if (position > end - edge) {
            this.scrollBy(speed);
         }
      }
   }

   public void scrollTo(double x) {
      this.targetScroll = x;
      this.clamp();
   }

   public void scrollToEnd() {
      this.setScroll(2.147483647E9);
   }

   public void scrollIntoView(int x) {
      this.scrollIntoView(x, this.scrollItemSize, 0);
   }

   public void scrollIntoView(int x, int bottomOffset) {
      this.scrollIntoView(x, bottomOffset, 0);
   }

   public void scrollIntoView(int x, int bottomOffset, int topOffset) {
      if (this.scroll + (double)topOffset > (double)x) {
         this.scrollTo((double)(x - topOffset));
      } else if ((double)x > this.scroll + (double)this.direction.getSide(this.area) - (double)bottomOffset) {
         this.scrollTo((double)(x - this.direction.getSide(this.area) + bottomOffset));
      }
   }

   public void clamp() {
      int size = this.direction.getSide(this.area);
      if (this.scrollSize <= size) {
         this.scroll = this.targetScroll = 0.0;
      } else {
         this.scroll = MathUtils.clamp(this.scroll, 0.0, (double)(this.scrollSize - size));
         this.targetScroll = MathUtils.clamp(this.targetScroll, 0.0, (double)(this.scrollSize - size));
      }
   }

   public void updateTarget() {
      this.scroll = this.targetScroll;
   }

   public void copy(Scroll scroll) {
      this.scroll = scroll.scroll;
      this.targetScroll = scroll.targetScroll;
      this.scrollSize = scroll.scrollSize;
   }

   public int getIndex(int x, int y) {
      int axis = this.direction.getScroll(this.area, this, x, y);
      int index = axis / this.scrollItemSize;
      if (axis < 0) {
         return -1;
      } else if (axis > this.scrollSize) {
         return -2;
      } else {
         return index > this.scrollSize / this.scrollItemSize ? -1 : index;
      }
   }

   public boolean hasScrollbar() {
      return this.scrollSize > this.direction.getSide(this.area);
   }

   public int getScrollbar() {
      int maxSize = this.direction.getSide(this.area);
      if (this.scrollSize < maxSize) {
         return 0;
      } else {
         float finalSize = (1.0F - (float)(this.scrollSize - maxSize) / (float)this.scrollSize) * (float)maxSize;
         return Math.max(4, (int)finalSize);
      }
   }

   public Area getScrollArea() {
      int maxSize = this.direction.getSide(this.area);
      if (this.scrollSize < maxSize) {
         temporary.set(0, 0, 0, 0);
      } else {
         int width = this.getScrollbarWidth();
         if (this.direction == ScrollDirection.VERTICAL) {
            temporary.set(this.area.x + (this.opposite ? 0 : this.area.w - width), this.area.y, width, this.area.h);
         } else {
            temporary.set(this.area.x, this.area.y + (this.opposite ? 0 : this.area.h - width), this.area.w, width);
         }
      }

      return temporary;
   }

   public Area getScrollbarArea() {
      int maxSize = this.direction.getSide(this.area);
      if (this.scrollSize < maxSize) {
         temporary.set(0, 0, 0, 0);
      } else {
         int scrollbar = this.getScrollbarWidth();
         int h = this.getScrollbar();
         if (this.direction == ScrollDirection.HORIZONTAL) {
            int y = this.opposite ? this.area.y : this.area.ey() - scrollbar;
            int x = this.area.x + (int)(this.scroll / (double)((float)(this.scrollSize - this.area.w)) * (double)(this.area.w - h));
            temporary.set(x, y, h, scrollbar);
         } else {
            int x = this.opposite ? this.area.x : this.area.ex() - scrollbar;
            int y = this.area.y + (int)(this.scroll / (double)((float)(this.scrollSize - this.area.h)) * (double)(this.area.h - h));
            temporary.set(x, y, scrollbar, h);
         }
      }

      return temporary;
   }

   public boolean mouseClicked(UIContext context) {
      return context.mouseButton == 0 && this.mouseClicked(context.mouseX, context.mouseY);
   }

   public boolean mouseClicked(int x, int y) {
      if (!this.scrollbar) {
         return false;
      } else {
         boolean isInside = this.hasScrollbar() && this.getScrollArea().isInside(x, y);
         if (isInside) {
            this.dragging = true;
            Area area = this.getScrollbarArea();
            if (area.isInside(x, y)) {
               this.scrollbarRatio = (this.direction.getMouse(x, y) - (float)this.direction.getPosition(area, 0.0F)) / (float)this.direction.getSide(area);
            } else {
               this.scrollbarRatio = 0.5F;
            }
         }

         return isInside;
      }
   }

   public boolean mouseScroll(UIContext context) {
      boolean canceled = this.mouseScroll(context.mouseX, context.mouseY, context.mouseWheel);
      if (canceled) {
         context.markUpdateScroll();
      }

      return canceled;
   }

   public boolean mouseScroll(int x, int y, double scroll) {
      scroll = -scroll;
      boolean isInside = this.area.isInside(x, y);
      double lastScroll = this.targetScroll;
      if (isInside) {
         if (class_310.field_1703) {
            this.scrollByStep(scroll * (double)BBSSettings.scrollingSensitivity.get().floatValue());
         } else if (scroll != 0.0) {
            int step = this.getWheelScrollStep();
            if (step > 0) {
               this.scrollByStep(Math.copySign(1.0, scroll));
            } else {
               this.scrollBy((double)((int)(Math.copySign((double)this.scrollSpeed, scroll) * (double)BBSSettings.scrollingSensitivity.get().floatValue())));
            }
         }
      }

      return isInside && (this.cancelScrollEdge && this.scrollSize > this.direction.getSide(this.area) || lastScroll != this.targetScroll);
   }

   public void mouseReleased(UIContext context) {
      this.mouseReleased(context.mouseX, context.mouseY);
   }

   public void mouseReleased(int x, int y) {
      this.dragging = false;
   }

   public void drag(UIContext context) {
      this.drag(context.mouseX, context.mouseY);
   }

   public void drag(int x, int y) {
      float smoothing = BBSSettings.getScrollSmoothingIntensity();
      if (!(smoothing > 0.0F) || this.smoothScrolling != null && !this.smoothScrolling.getAsBoolean()) {
         this.scroll = this.targetScroll;
      } else {
         float delta = class_310.method_1551().method_60646().method_60636();
         this.scroll = Lerps.lerp(this.scroll, this.targetScroll, (double)Math.min(1.0F, delta / (2.5F * smoothing)));
      }

      if (this.dragging) {
         int scrollbar = this.getScrollbar();
         int h = this.direction.getSide(this.area) - scrollbar;
         float progress = (this.direction.getMouse(x, y) - ((float)this.direction.getPosition(this.area, 0.0F) + (float)scrollbar * this.scrollbarRatio))
            / (float)h;
         float to = progress * (float)(this.scrollSize - this.direction.getSide(this.area));
         this.scrollTo((double)to);
      }
   }

   public void renderScrollbar(Batcher2D batcher) {
      if (this.hasScrollbar()) {
         int side = this.direction.getSide(this.area);
         int shadow = Colors.mulRGB(-2013265920 | BBSSettings.primaryColor.get(), 0.75F);
         if (this.scrollbar) {
            Area scrollbar = this.getScrollbarArea();
            bar(batcher, scrollbar.x, scrollbar.y, scrollbar.ex(), scrollbar.ey(), this.dragging ? -9538436 : -11709862);
         } else if (this.direction == ScrollDirection.VERTICAL) {
            if (this.scroll > 0.0) {
               batcher.gradientVBox((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)(this.area.y + 20), shadow, 0);
            }

            if (this.scroll < (double)(this.scrollSize - side)) {
               batcher.gradientVBox((float)this.area.x, (float)(this.area.ey() - 20), (float)this.area.ex(), (float)this.area.ey(), 0, shadow);
            }
         } else if (this.direction == ScrollDirection.HORIZONTAL) {
            if (this.scroll > 0.0) {
               batcher.gradientHBox((float)this.area.x, (float)this.area.y, (float)(this.area.x + 20), (float)this.area.ey(), shadow, 0);
            }

            if (this.scroll < (double)(this.scrollSize - side)) {
               batcher.gradientHBox((float)(this.area.ex() - 20), (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), 0, shadow);
            }
         }
      }
   }
}
