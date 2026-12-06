package mchorse.bbs_mod.ui.utils.resizers.layout;

import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.resizers.AutomaticResizer;
import mchorse.bbs_mod.ui.utils.resizers.ChildResizer;
import mchorse.bbs_mod.ui.utils.resizers.IResizer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GridResizer extends AutomaticResizer {
   private int i;
   private int x;
   private int y;
   private int h;
   private int items = 2;
   private int width = 0;
   private boolean resizes = true;

   public static GridResizer apply(UIElement element, int margin) {
      GridResizer resizer = new GridResizer(element, margin);
      element.post(resizer);
      return resizer;
   }

   protected GridResizer(UIElement parent, int margin) {
      super(parent, margin);
   }

   public GridResizer resizes(boolean resizes) {
      this.resizes = resizes;
      return this;
   }

   public GridResizer items(int items) {
      this.items = items;
      return this;
   }

   public GridResizer width(int width) {
      this.width = width;
      return this;
   }

   @Override
   public void apply(Area area) {
      this.i = this.x = this.y = this.h = 0;
   }

   @Override
   public void apply(Area area, IResizer resizer, ChildResizer child) {
      if (!child.element.isVisible()) {
         area.set(this.parent.area.x, this.parent.area.y, 0, 0);
      } else {
         if (this.width > 0) {
            if (this.x + this.width > this.parent.area.w - this.padding * 2) {
               this.y = this.y + this.h + this.margin;
               this.h = 0;
               this.x = 0;
            }

            int w = this.width;
            int h = resizer == null ? 0 : resizer.getH();
            int x = this.parent.area.x + this.padding + this.x;
            int y = this.parent.area.y + this.padding + this.y;
            if (h <= 0) {
               h = this.height;
            }

            if (h <= 0) {
               h = w;
            }

            this.h = Math.max(this.h, h);
            area.set(x, y, w, h);
            this.x = this.x + this.width + this.margin;
         } else {
            if (this.i != 0 && this.i % this.items == 0) {
               this.y = this.y + this.h + this.margin;
               this.h = 0;
               this.i = 0;
            }

            int wx = (this.parent.area.w - this.padding * 2 - this.margin * (this.items - 1)) / this.items;
            int hx = resizer == null ? 0 : resizer.getH();
            int xx = this.parent.area.x + this.padding + (wx + this.margin) * this.i;
            int yx = this.parent.area.y + this.padding + this.y;
            if (hx <= 0) {
               hx = this.height;
            }

            if (hx <= 0) {
               hx = wx;
            }

            this.h = Math.max(this.h, hx);
            this.i++;
            area.set(xx, yx, wx, hx);
         }
      }
   }

   @Override
   public int getH() {
      if (!this.resizes) {
         return super.getH();
      } else {
         int i = 0;
         int x = 0;
         int y = 0;
         int maxH = 0;
         int width = this.parent.area.w;
         if (this.width > 0) {
            for (ChildResizer child : this.getResizers()) {
               if (child.element.isVisible()) {
                  if (x + this.width > width - this.padding * 2) {
                     y += maxH + this.margin;
                     maxH = 0;
                     x = 0;
                  }

                  int w = this.width;
                  int h = child.resizer == null ? 0 : child.resizer.getH();
                  if (h <= 0) {
                     h = this.height;
                  }

                  if (h <= 0) {
                     h = w;
                  }

                  maxH = Math.max(maxH, h);
                  x += this.width + this.margin;
               }
            }
         } else {
            for (ChildResizer childx : this.getResizers()) {
               if (childx.element.isVisible()) {
                  if (i != 0 && i % this.items == 0) {
                     y += maxH + this.margin;
                     maxH = 0;
                     i = 0;
                  }

                  int wx = (width - this.padding * 2 - this.margin * (this.items - 1)) / this.items;
                  int hx = childx.resizer == null ? 0 : childx.resizer.getH();
                  if (hx <= 0) {
                     hx = this.height;
                  }

                  if (hx <= 0) {
                     hx = wx;
                  }

                  maxH = Math.max(maxH, hx);
                  i++;
               }
            }
         }

         return y + maxH + this.padding * 2;
      }
   }
}
