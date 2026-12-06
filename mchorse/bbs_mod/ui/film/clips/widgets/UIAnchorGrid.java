package mchorse.bbs_mod.ui.film.clips.widgets;

import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.UIUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAnchorGrid extends UIElement {
   public UIAnchorGrid.IAnchorCallback callback;
   private float valueX = -1.0F;
   private float valueY = -1.0F;

   public UIAnchorGrid(UIAnchorGrid.IAnchorCallback callback) {
      this.callback = callback;
      this.h(40);
   }

   public void setValue(float x, float y) {
      this.valueX = x;
      this.valueY = y;
   }

   private float fraction(int index) {
      return (float)index / 2.0F;
   }

   private int cellIndex(int mouse, int start, int size) {
      int index = (mouse - start) * 3 / size;
      return index < 0 ? 0 : Math.min(index, 2);
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context.mouseX, context.mouseY) && context.mouseButton == 0) {
         float x = this.fraction(this.cellIndex(context.mouseX, this.area.x, this.area.w));
         float y = this.fraction(this.cellIndex(context.mouseY, this.area.y, this.area.h));
         this.setValue(x, y);
         if (this.callback != null) {
            this.callback.accept(x, y);
         }

         UIUtils.playClick();
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      this.area.render(context.batcher, -2013265920);
      context.batcher.outline((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -2013265920);
      boolean inside = this.area.isInside(context.mouseX, context.mouseY);
      int hoverX = inside ? this.cellIndex(context.mouseX, this.area.x, this.area.w) : -1;
      int hoverY = inside ? this.cellIndex(context.mouseY, this.area.y, this.area.h) : -1;
      int padding = 6;

      for (int ix = 0; ix < 3; ix++) {
         for (int iy = 0; iy < 3; iy++) {
            float fx = this.fraction(ix);
            float fy = this.fraction(iy);
            int x = this.area.x + padding + (int)((float)(this.area.w - padding * 2) * fx);
            int y = this.area.y + padding + (int)((float)(this.area.h - padding * 2) * fy);
            boolean active = this.valueX == fx && this.valueY == fy;
            boolean hover = ix == hoverX && iy == hoverY;
            int size = !active && !hover ? 1 : 2;
            int color = active ? -1 : (hover ? -3355444 : -7829368);
            context.batcher.box((float)(x - size), (float)(y - size), (float)(x + size + 1), (float)(y + size + 1), color);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public interface IAnchorCallback {
      void accept(float var1, float var2);
   }
}
