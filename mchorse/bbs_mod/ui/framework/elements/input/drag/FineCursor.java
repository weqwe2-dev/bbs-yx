package mchorse.bbs_mod.ui.framework.elements.input.drag;

import mchorse.bbs_mod.graphics.window.Window;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FineCursor {
   private float offsetX;
   private float offsetY;
   private int lastX;
   private int lastY;
   private boolean hasLast;

   public void update(int mouseX, int mouseY) {
      if (!this.hasLast) {
         this.reset(mouseX, mouseY);
      } else {
         if (Window.isShiftPressed()) {
            float keep = 0.9F;
            this.offsetX = this.offsetX + (float)(mouseX - this.lastX) * keep;
            this.offsetY = this.offsetY + (float)(mouseY - this.lastY) * keep;
         }

         this.lastX = mouseX;
         this.lastY = mouseY;
      }
   }

   public void reset(int mouseX, int mouseY) {
      this.offsetX = 0.0F;
      this.offsetY = 0.0F;
      this.lastX = mouseX;
      this.lastY = mouseY;
      this.hasLast = true;
   }

   public void forget() {
      this.hasLast = false;
   }

   public int x(int mouseX) {
      return Math.round((float)mouseX - this.offsetX);
   }

   public int y(int mouseY) {
      return Math.round((float)mouseY - this.offsetY);
   }
}
