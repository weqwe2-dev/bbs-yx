package mchorse.bbs_mod.ui.utils.renderers;

import mchorse.bbs_mod.graphics.line.LineBuilder;
import mchorse.bbs_mod.graphics.line.SolidColorLineRenderer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.tooltips.styles.TooltipStyle;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.InterpolationUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.interps.IInterp;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class InterpolationRenderer {
   public static final int PREVIEW_WIDTH = 140;
   public static final int PREVIEW_HEIGHT = 130;
   private static Color color = new Color();

   public static void renderInterpolationPreview(IInterp interp, UIContext context, Area area, int duration) {
      if (interp != null) {
         int x = area.x;
         int y = area.y;
         int w = area.w;
         int h = area.h;
         TooltipStyle style = TooltipStyle.get();
         style.renderBackground(context, area);
         Color fg = color.set(style.getForegroundColor(), false);
         int fontColor = style.getTextColor();
         fg.a = 0.2F;
         String name = InterpolationUtils.getName(interp).get();
         int fh = context.batcher.getFont().getHeight() + 2;
         context.batcher.textShadow(name, (float)(x + 10), (float)(y + 10), fontColor);
         renderInterpolationGraph(interp, context, fg, fontColor, x + 10, y + 10 + fh, w - 20, h - 20 - fh, duration, 10);
      }
   }

   public static void renderInterpolationGraph(
      IInterp interp, UIContext context, Color fg, int fontColor, int x, int y, int w, int h, int duration, int padding
   ) {
      if (interp != null) {
         float iterations = 40.0F;
         LineBuilder grid = new LineBuilder(0.25F);
         grid.add((float)x, (float)y);
         grid.add((float)x, (float)(y + h));
         grid.add((float)(x + w), (float)(y + h));
         grid.add((float)(x + w), (float)y);
         grid.add((float)x, (float)y);
         grid.push();
         grid.add((float)(x + w / 2), (float)y);
         grid.add((float)(x + w / 2), (float)(y + h));
         grid.push();
         grid.add((float)x, (float)(y + h / 2));
         grid.add((float)(x + w), (float)(y + h / 2));
         grid.push();
         grid.add((float)x, (float)(y + h - padding));
         grid.add((float)(x + w), (float)(y + h - padding));
         grid.push();
         grid.add((float)x, (float)(y + padding));
         grid.add((float)(x + w), (float)(y + padding));
         grid.render(context.batcher, SolidColorLineRenderer.get(fg));
         fg.a = 1.0F;
         context.batcher.clip(x - 1, y, w + 10, h, context);
         LineBuilder line = new LineBuilder(0.75F);

         for (int i = 0; (float)i <= 40.0F; i++) {
            float factor = (float)i / 40.0F;
            float value = 1.0F - interp.interpolate(0.0F, 1.0F, factor);
            float x1 = (float)x + factor * (float)w;
            float y1 = (float)(y + padding) + value * ((float)h - (float)padding * 2.0F);
            line.add(x1, y1);
         }

         line.render(context.batcher, SolidColorLineRenderer.get(fg));
         context.batcher.text("A", (float)(x + 4), (float)(y + h - padding + 4), fontColor);
         context.batcher.text("B", (float)(x + w - 9), (float)(y + padding - context.batcher.getFont().getHeight() - 4), fontColor);
         float tick = context.getTickTransition() % (float)(duration + 20);
         float factor = MathUtils.clamp(tick / (float)duration, 0.0F, 1.0F);
         int px = x + w + 5;
         int py = y + padding + (int)((1.0F - interp.interpolate(0.0F, 1.0F, factor)) * ((float)h - (float)padding * 2.0F));
         context.batcher.box((float)(px - 2), (float)(py - 2), (float)(px + 2), (float)(py + 2), -16777216 + fg.getRGBColor());
         context.batcher.unclip(context);
      }
   }
}
