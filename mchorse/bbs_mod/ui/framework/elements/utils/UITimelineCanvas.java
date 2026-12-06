package mchorse.bbs_mod.ui.framework.elements.utils;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Marquee;
import mchorse.bbs_mod.ui.utils.Scale;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UITimelineCanvas extends UIElement {
   protected final Scale xAxis = new Scale(this.area, ScrollDirection.HORIZONTAL);
   protected final Marquee marquee = new Marquee();
   protected boolean navigating;
   protected int lastX;
   protected int lastY;
   protected int initialX;
   protected int initialY;

   public static void renderCursor(UIContext context, String label, Area area, int x) {
      FontRenderer font = context.batcher.getFont();
      int width = font.getWidth(label) + 3;
      int color = BBSSettings.primaryColor.get();
      context.batcher.box((float)x, (float)area.y, (float)(x + 1), (float)area.ey(), color | 0xFF000000);
      if (x + 1 + width > area.ex()) {
         x -= width + 1;
      }

      context.batcher.textCard(label, (float)(x + 3), (float)(area.ey() - 2 - font.getHeight()), -1, Colors.setA(color, 0.78F), 2.0F);
   }

   public Scale getXAxis() {
      return this.xAxis;
   }

   public int toGraphX(double value) {
      return (int)this.xAxis.to(value);
   }

   public double fromGraphX(int mouseX) {
      return this.xAxis.from((double)mouseX);
   }

   public boolean isSnappingToTicks() {
      return BBSSettings.editorSnapToTicks.get() && !Window.isShiftPressed();
   }

   public float fromGraphCursor(int mouseX) {
      double tick = this.fromGraphX(mouseX);
      return (float)(this.isSnappingToTicks() ? (double)Math.round(tick) : tick);
   }

   public boolean isNavigating() {
      return this.navigating;
   }

   protected void setMouse(int x, int y) {
      this.lastX = this.initialX = x;
      this.lastY = this.initialY = y;
   }

   public void panTime(double wheelHorizontal) {
      this.xAxis.setShift(this.xAxis.getShift() - (double)(25.0F * BBSSettings.scrollingSensitivityHorizontal.get()) * wheelHorizontal / this.xAxis.getZoom());
   }

   public void zoomTimeAt(UIContext context, double wheel) {
      this.xAxis.animateZoom(Scale.getAnchorX(context, this.xAxis.area), wheel, this.getZoomSpeed());
   }

   public double getZoomSpeed() {
      return Window.isShiftPressed() && Window.isCtrlPressed() ? 3.0 : 1.0;
   }

   public void dragTimeBy(int dx) {
      this.xAxis.setShift(this.xAxis.getShift() - (double)dx / this.xAxis.getZoom());
   }

   protected void renderMarquee(UIContext context) {
      if (this.marquee.isPressed()) {
         this.marquee.update(context.mouseX, context.mouseY);
         this.marquee.render(context, 0, 0);
      }
   }
}
