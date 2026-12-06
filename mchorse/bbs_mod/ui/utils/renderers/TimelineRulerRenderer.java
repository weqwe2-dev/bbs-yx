package mchorse.bbs_mod.ui.utils.renderers;

import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TimelineRulerRenderer {
   public static final int TIMELINE_BLOCK_HEIGHT = 21;
   public static final int RULER_BLOCK_HEIGHT = 21;
   private static final int FPS = 20;
   private static final int[] STEPS_TICKS = new int[]{1, 2, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000, 10000, 20000, 50000, 100000};
   private static final int[] STEPS_SECONDS = new int[]{1, 2, 5, 10, 20, 40, 100, 200, 400, 1000, 2000, 4000, 10000, 20000, 40000, 100000};
   private static final int MIN_LABEL_PADDING = 18;
   private static final int MIN_MAJOR_GAP = 44;
   private static final int MIN_MINOR_GAP = 5;
   private static final int ITERATION_CAP = 4096;
   private static final float MAJOR_ALPHA = 0.7F;
   private static final float MINOR_ALPHA = 0.38F;
   private static final float LABEL_ALPHA = 0.72F;
   private static final float GRID_MAJOR_ALPHA = 0.55F;
   private static final float GRID_MINOR_ALPHA = 0.28F;

   public static int getTimelineBottom(Area area) {
      return Math.min(area.ey(), area.y + 21);
   }

   public static int getRulerBottom(Area area) {
      return Math.min(area.ey(), area.y + 21);
   }

   public static void render(UIContext context, Area area, int startTick, int durationTick, IntUnaryOperator toGraphX, IntFunction<String> labelFormatter) {
      render(context, area, startTick, durationTick, toGraphX, labelFormatter, null);
   }

   public static void render(
      UIContext context,
      Area area,
      int startTick,
      int durationTick,
      IntUnaryOperator toGraphX,
      IntFunction<String> labelFormatter,
      Consumer<UIContext> rulerDecorator
   ) {
      int timelineBottom = getTimelineBottom(area);
      int rulerBottom = getRulerBottom(area);
      int timelineEndX = durationTick > 0 ? toGraphX.applyAsInt(durationTick) : Integer.MAX_VALUE;
      int visibleEx = Math.min(area.ex(), timelineEndX);
      context.batcher.clip(area, context);
      context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)rulerBottom, BBSSettings.sunkenSurface());
      if (rulerDecorator != null) {
         rulerDecorator.accept(context);
      }

      renderTicks(context, area, startTick, timelineBottom, visibleEx, toGraphX, labelFormatter);
      context.batcher.unclip(context);
   }

   private static void renderTicks(
      UIContext context, Area area, int startTick, int timelineBottom, int visibleEx, IntUnaryOperator toGraphX, IntFunction<String> labelFormatter
   ) {
      double pxPerTick = pixelsPerTick(toGraphX);
      if (!(pxPerTick <= 0.0)) {
         int step = chooseStep(area, startTick, pxPerTick, context.batcher.getFont(), labelFormatter);
         int minor = minorStep(step, pxPerTick);
         int labelMargin = (int)Math.ceil((double)step * pxPerTick);
         int majorColor = Colors.setA(BBSSettings.dividerColor(), 0.7F);
         int minorColor = Colors.setA(BBSSettings.dividerColor(), 0.38F);
         int labelColor = Colors.setA(-1, 0.72F);
         int lineBottom = timelineBottom - 1;
         int majorTop = area.y + 2;
         int minorTop = lineBottom - Math.max(4, Math.round((float)(lineBottom - majorTop) * 0.4F));
         long first = Math.max(0L, (long)Math.floor((double)startTick / (double)minor) * (long)minor - (long)step);
         context.batcher.beginBatch();

         try {
            long tick = first;

            for (long i = 0L; i < 4096L; i++) {
               int x = toGraphX.applyAsInt((int)tick);
               if (x >= visibleEx) {
                  break;
               }

               boolean major = tick % (long)step == 0L;
               if (x >= area.x) {
                  context.batcher.box((float)x, major ? (float)majorTop : (float)minorTop, (float)(x + 1), (float)lineBottom, major ? majorColor : minorColor);
               }

               if (major && x > area.x - labelMargin) {
                  context.batcher.textShadow(labelFormatter.apply((int)tick), (float)(x + 4), (float)(area.y + 2), labelColor);
               }

               tick += (long)minor;
            }
         } finally {
            context.batcher.endBatch();
         }
      }
   }

   public static void renderGrid(
      UIContext context, Area area, int top, int startTick, int durationTick, IntUnaryOperator toGraphX, IntFunction<String> labelFormatter
   ) {
      double pxPerTick = pixelsPerTick(toGraphX);
      if (!(pxPerTick <= 0.0) && top < area.ey()) {
         int step = chooseStep(area, startTick, pxPerTick, context.batcher.getFont(), labelFormatter);
         int minor = minorStep(step, pxPerTick);
         int timelineEndX = durationTick > 0 ? toGraphX.applyAsInt(durationTick) : Integer.MAX_VALUE;
         int visibleEx = Math.min(area.ex(), timelineEndX);
         int majorColor = Colors.setA(BBSSettings.dividerColor(), 0.55F);
         int minorColor = Colors.setA(BBSSettings.dividerColor(), 0.28F);
         context.batcher.clipBox(area.x, top, area.ex(), area.ey(), context);
         long first = Math.max(0L, (long)Math.floor((double)startTick / (double)minor) * (long)minor);
         context.batcher.beginBatch();

         try {
            long tick = first;

            for (long i = 0L; i < 4096L; i++) {
               int x = toGraphX.applyAsInt((int)tick);
               if (x >= visibleEx) {
                  break;
               }

               if (x >= area.x) {
                  context.batcher.box((float)x, (float)top, (float)(x + 1), (float)area.ey(), tick % (long)step == 0L ? majorColor : minorColor);
               }

               tick += (long)minor;
            }
         } finally {
            context.batcher.endBatch();
         }

         context.batcher.unclip(context);
      }
   }

   private static double pixelsPerTick(IntUnaryOperator toGraphX) {
      int probe = 100000;
      return (double)(toGraphX.applyAsInt(probe) - toGraphX.applyAsInt(0)) / (double)probe;
   }

   private static int chooseStep(Area area, int startTick, double pxPerTick, FontRenderer font, IntFunction<String> labelFormatter) {
      int rightTick = startTick + (int)((double)area.w / pxPerTick);
      int labelWidth = Math.max(font.getWidth(labelFormatter.apply(Math.max(startTick, 0))), font.getWidth(labelFormatter.apply(rightTick)));
      int minMajorPx = Math.max(44, labelWidth + 18);
      return niceStep((double)minMajorPx / pxPerTick);
   }

   private static int minorStep(int step, double pxPerTick) {
      int minor = Math.max(1, step / subdivisions(step));
      return (double)minor * pxPerTick < 5.0 ? step : minor;
   }

   private static int niceStep(double desired) {
      int[] steps = BBSSettings.editorSeconds.get() ? STEPS_SECONDS : STEPS_TICKS;

      for (int step : steps) {
         if ((double)step >= desired) {
            return step;
         }
      }

      return steps[steps.length - 1];
   }

   private static int subdivisions(int step) {
      int decade = 1;

      while (decade * 10 <= step) {
         decade *= 10;
      }

      switch (Math.round((float)step / (float)decade)) {
         case 2:
         case 4:
            return 4;
         default:
            return 5;
      }
   }
}
