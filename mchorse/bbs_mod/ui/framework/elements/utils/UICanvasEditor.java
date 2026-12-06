package mchorse.bbs_mod.ui.framework.elements.utils;

import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public abstract class UICanvasEditor extends UICanvas {
   private static Area processed = new Area();
   public UIElement editor = new UIElement();
   protected int w;
   protected int h;

   public UICanvasEditor() {
      this.editor.relative(this).xy(1.0F, 1.0F).w(130).anchor(1.0F, 1.0F).column().stretch().vertical().padding(6);
      this.add(this.editor);
   }

   public int getWidth() {
      return this.w;
   }

   public int getHeight() {
      return this.h;
   }

   public void setSize(int w, int h) {
      this.w = w;
      this.h = h;
      int x = -this.w / 2;
      int y = -this.h / 2;
      this.scaleX.set(0.0, 2.0);
      this.scaleY.set(0.0, 2.0);
      this.scaleX.viewOffset((double)x, (double)(x + w), 20.0);
      this.scaleY.viewOffset((double)y, (double)(y + h), 20.0);
      double min = Math.min(this.scaleX.getZoom(), this.scaleY.getZoom());
      this.scaleX.setZoom(min);
      this.scaleY.setZoom(min);
   }

   public Vector2i getHoverPixel(int x, int y) {
      return new Vector2i((int)Math.floor(this.scaleX.from((double)x)) + this.w / 2, (int)Math.floor(this.scaleY.from((double)y)) + this.h / 2);
   }

   @Override
   protected void renderCanvas(UIContext context) {
      this.renderBackground(context);
      int x = -this.w / 2;
      int y = -this.h / 2;
      Area area = this.calculate(x, y, x + this.w, y + this.h);
      context.batcher.box((float)(area.x - 1), (float)(area.y - 1), (float)(area.ex() + 1), (float)(area.ey() + 1), -15198184);
      if (this.shouldDrawCanvas(context)) {
         context.batcher.clip(this.area, context);
         int ox = (this.area.x - area.x) % 16;
         int oy = (this.area.y - area.y) % 16;
         processed.copy(this.area);
         processed.offsetX(ox < 0 ? 16 + ox : ox);
         processed.offsetY(oy < 0 ? 16 + oy : oy);
         processed.clamp(area);
         this.renderCheckboard(context, area);
         this.renderCanvasFrame(context);
         context.batcher.unclip(context);
         this.renderForeground(context);
      }
   }

   protected void renderCheckboard(UIContext context, Area processed) {
      context.batcher.iconArea(Icons.CHECKBOARD, (float)processed.x, (float)processed.y, (float)processed.w, (float)processed.h);
   }

   protected void renderBackground(UIContext context) {
      this.area.render(context.batcher, -13684945);
   }

   protected void renderForeground(UIContext context) {
   }

   protected abstract void renderCanvasFrame(UIContext var1);

   protected boolean shouldDrawCanvas(UIContext context) {
      return true;
   }

   protected Area calculate(int ix1, int iy1, int ix2, int iy2) {
      int x1 = this.toX((double)ix1);
      int y1 = this.toY((double)iy1);
      int x2 = this.toX((double)ix2);
      int y2 = this.toY((double)iy2);
      int fw = x2 - x1;
      int fh = y2 - y1;
      Area.SHARED.set(x1, y1, fw, fh);
      return Area.SHARED;
   }
}
