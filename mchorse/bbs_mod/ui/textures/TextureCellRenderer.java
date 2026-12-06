package mchorse.bbs_mod.ui.textures;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.utils.cells.CellPainter;
import mchorse.bbs_mod.ui.utils.cells.CellState;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureCellRenderer {
   public static final int NAME_THRESHOLD = 80;
   public static final float READ_ONLY_ALPHA = 0.4F;
   private static final int PADDING = 3;

   public static boolean hasName(TextureEntry entry, int w) {
      return entry.folder() || w >= 80;
   }

   public static boolean showsWholeName(UIContext context, TextureEntry entry, int w) {
      return hasName(entry, w) && CellPainter.captionFits(context, entry.caption(), w);
   }

   public static void render(UIContext context, TextureEntry entry, int x, int y, int w, int h, CellState state) {
      context.batcher.clip(x, y, w, h, context);
      float alpha = isReadOnly(entry) ? 0.4F : 1.0F;
      CellPainter.marks(context, x, y, w, h, state);
      if (entry.folder()) {
         renderFolder(context, entry, x, y, w, h, state);
      } else {
         renderTexture(context, entry, x, y, w, h, state);
      }

      CellPainter.dim(context, x, y, w, h, state);
      if (entry.folder() || hasName(entry, w)) {
         CellPainter.caption(context, entry.caption(), x, y, w, h, state.hover || state.selected, alpha);
      }

      renderMarks(context, entry, x, y);
      CellPainter.bar(context, x, y, w, h, state);
      context.batcher.unclip(context);
   }

   private static void renderMarks(UIContext context, TextureEntry entry, int x, int y) {
      if (TexturePins.isPinned(entry.link())) {
         context.batcher.icon(Icons.BOOKMARK, -5592406, (float)(x + 2), (float)(y + 2));
      }
   }

   public static boolean isReadOnly(TextureEntry entry) {
      return entry.folder() ? TextureFiles.isReadOnly(entry.link()) : !TextureFiles.canModify(entry.link());
   }

   private static void renderFolder(UIContext context, TextureEntry entry, int x, int y, int w, int h, CellState state) {
      int room = h - 14;
      int size = Math.max(16, Math.min(w / 2, room - 8));
      int cy = y + room / 2;
      context.batcher.scaledIcon(Icons.FOLDER, state.hover ? -3355444 : -1, (float)(x + (w - size) / 2), (float)(cy - size / 2), (float)size);
   }

   private static void renderTexture(UIContext context, TextureEntry entry, int x, int y, int w, int h, CellState state) {
      Batcher2D batcher = context.batcher;
      Texture texture = BBSModClient.getTextures().getTexture(entry.link());
      int px = x + 3;
      int py = y + 3;
      int pw = w - 6;
      int ph = h - 6 - (hasName(entry, w) ? 11 : 0);
      if (texture != null && texture != BBSModClient.getTextures().getError()) {
         int tw = Math.max(1, texture.width);
         int th = Math.max(1, texture.height);
         float scale = Math.min((float)pw / (float)tw, (float)ph / (float)th);
         int fw = Math.max(1, Math.round((float)tw * scale));
         int fh = Math.max(1, Math.round((float)th * scale));
         int fx = px + (pw - fw) / 2;
         int fy = py + (ph - fh) / 2;
         batcher.iconArea(Icons.CHECKBOARD, (float)fx, (float)fy, (float)fw, (float)fh);
         batcher.fullTexturedBox(texture, (float)fx, (float)fy, (float)fw, (float)fh);
      } else {
         batcher.icon(Icons.IMAGE, -7829368, (float)(x + w / 2), (float)(py + ph / 2), 0.5F, 0.5F);
      }
   }
}
