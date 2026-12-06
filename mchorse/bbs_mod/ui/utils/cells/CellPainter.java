package mchorse.bbs_mod.ui.utils.cells;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CellPainter {
   public static final int CAPTION_HEIGHT = 14;
   public static final int CAPTION_PADDING = 3;

   public static void marks(UIContext context, int x, int y, int w, int h, CellState state) {
      RowStyle.cellWash(context.batcher, x, y, w, h, state.hover, state.isLit() || state.picked);
   }

   public static void dim(UIContext context, int x, int y, int w, int h, CellState state) {
      if (state.dragged) {
         context.batcher.box((float)x, (float)y, (float)(x + w), (float)(y + h), BBSSettings.color(BBSSettings.baseSurface(), -1157627904));
      }
   }

   public static void bar(UIContext context, int x, int y, int w, int h, CellState state) {
      if (state.isLit()) {
         RowStyle.cellBar(context.batcher, x, y, w, h);
      }
   }

   public static boolean captionFits(UIContext context, String label, int w) {
      return context.batcher.getFont().getWidth(label) < w - 6;
   }

   public static void caption(UIContext context, String label, int x, int y, int w, int h, boolean bright) {
      caption(context, label, x, y, w, h, bright, 1.0F);
   }

   public static void caption(UIContext context, String label, int x, int y, int w, int h, boolean bright, float alpha) {
      Batcher2D batcher = context.batcher;
      FontRenderer font = batcher.getFont();
      label = font.limitToWidth(label, w - 6);
      batcher.textShadow(
         label, (float)(x + (w - font.getWidth(label)) / 2), (float)(y + h - 14 + (14 - font.getHeight()) / 2 + 1), Colors.mulA(bright ? -1 : -3355444, alpha)
      );
   }
}
