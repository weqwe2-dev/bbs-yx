package mchorse.bbs_mod.ui.utils;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Marquee extends DragGesture {
   private final Area area = new Area();
   private int endX;
   private int endY;

   @Override
   public void press(int x, int y) {
      super.press(x, y);
      this.endX = x;
      this.endY = y;
   }

   @Override
   public boolean update(int x, int y) {
      if (this.isPressed()) {
         this.endX = x;
         this.endY = y;
      }

      return super.update(x, y);
   }

   public Area getArea() {
      int x1 = Math.min(this.startX, this.endX);
      int y1 = Math.min(this.startY, this.endY);
      int x2 = Math.max(this.startX, this.endX);
      int y2 = Math.max(this.startY, this.endY);
      this.area.set(x1, y1, x2 - x1, y2 - y1);
      return this.area;
   }

   public void render(UIContext context, int offsetX, int offsetY) {
      if (this.isActive()) {
         Area area = this.getArea();
         int x1 = area.x + offsetX;
         int y1 = area.y + offsetY;
         int x2 = area.ex() + offsetX;
         int y2 = area.ey() + offsetY;
         int primary = BBSSettings.primaryColor.get();
         context.batcher.box((float)x1, (float)y1, (float)x2, (float)y2, 1140850688 | primary);
         context.batcher.outline((float)x1, (float)y1, (float)x2, (float)y2, 0xFF000000 | primary, 1);
      }
   }
}
