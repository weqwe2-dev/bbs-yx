package mchorse.bbs_mod.ui.film;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PreviewHud {
   public static final int MARGIN = 3;
   public static final int GAP = 3;
   public static final int CARD_PADDING = 3;
   private static final int BACKDROP_FADE = 12;
   private final Area frame = new Area();
   private final int[] used = new int[PreviewHud.Anchor.values().length];
   private final int[] inset = new int[PreviewHud.Anchor.values().length];
   private final List<List<PreviewHud.Entry>> entries = new ArrayList<>();
   private final List<Area> backdrops = new ArrayList<>();

   public PreviewHud() {
      for (int i = 0; i < PreviewHud.Anchor.values().length; i++) {
         this.entries.add(new ArrayList<>());
      }
   }

   public void begin(Area area) {
      this.frame.copy(area);
      this.backdrops.clear();

      for (int i = 0; i < this.used.length; i++) {
         this.used[i] = 0;
         this.inset[i] = 0;
         this.entries.get(i).clear();
      }
   }

   public Area getFrame() {
      return this.frame;
   }

   public Area push(PreviewHud.Anchor anchor, int w, int h) {
      int offset = this.used[anchor.ordinal()];
      int inset = this.inset[anchor.ordinal()];
      int left = this.frame.x + 3 + (anchor.horizontal < 0.5F ? inset : 0);
      int right = this.frame.ex() - 3 - (anchor.horizontal > 0.5F ? inset : 0);
      Area block = new Area();
      block.setSize(w, h);
      block.setPos(
         Math.round((float)left + (float)(right - left - w) * anchor.horizontal), anchor.top ? this.frame.y + 3 + offset : this.frame.ey() - 3 - offset - h
      );
      this.used[anchor.ordinal()] = offset + h + 3;
      return block;
   }

   public void inset(PreviewHud.Anchor anchor, int amount) {
      this.inset[anchor.ordinal()] = amount;
   }

   public void reserve(PreviewHud.Anchor anchor, int amount) {
      if (amount > 0) {
         this.used[anchor.ordinal()] += amount;
      }
   }

   public Area icon(UIContext context, PreviewHud.Anchor anchor, Icon icon, int color) {
      Area block = this.push(anchor, icon.w, icon.h);
      return this.add(anchor, block, c -> c.batcher.icon(icon, color, (float)block.x, (float)block.y));
   }

   public Area text(UIContext context, PreviewHud.Anchor anchor, String text, int color) {
      Area block = this.push(anchor, context.batcher.getFont().getWidth(text), context.batcher.getFont().getHeight());
      return this.add(anchor, block, c -> c.batcher.text(text, (float)block.x, (float)block.y, color, true));
   }

   public Area label(UIContext context, PreviewHud.Anchor anchor, String text, int color, int background) {
      Area block = this.push(anchor, cardWidth(context, text), cardHeight(context));
      return this.add(anchor, block, c -> drawLabel(c, block, text, color, background));
   }

   public Area include(PreviewHud.Anchor anchor, Area block, Consumer<UIContext> draw) {
      return this.add(anchor, block, draw);
   }

   public void backdrop(Area block) {
      Area copy = new Area();
      copy.copy(block);
      this.backdrops.add(copy);
   }

   private Area add(PreviewHud.Anchor anchor, Area block, Consumer<UIContext> draw) {
      this.entries.get(anchor.ordinal()).add(new PreviewHud.Entry(block, draw));
      return block;
   }

   public void flush(UIContext context) {
      this.renderBackdrops(context);

      for (PreviewHud.Anchor anchor : PreviewHud.Anchor.values()) {
         for (PreviewHud.Entry entry : this.entries.get(anchor.ordinal())) {
            entry.draw.accept(context);
         }
      }
   }

   private void renderBackdrops(UIContext context) {
      if (!this.backdrops.isEmpty()) {
         int shade = BBSSettings.lightSurfaces() ? -1996488705 : -2013265920;

         for (Area block : this.backdrops) {
            int y1 = Math.max(this.frame.y, block.y - 3);
            int y2 = Math.min(this.frame.ey(), block.ey() + 3);
            if (block.mx() > this.frame.mx()) {
               context.batcher.gradientHBox((float)(block.x - 12), (float)y1, (float)this.frame.ex(), (float)y2, 0, shade);
            } else {
               context.batcher.gradientHBox((float)this.frame.x, (float)y1, (float)(block.ex() + 12), (float)y2, shade, 0);
            }
         }
      }
   }

   public static int cardWidth(UIContext context, String text) {
      return context.batcher.getFont().getWidth(text) + 6;
   }

   public static int cardHeight(UIContext context) {
      return context.batcher.getFont().getHeight() + 6;
   }

   public static void drawLabel(UIContext context, Area block, String text, int color, int background) {
      drawLabel(context, block.x, block.y, text, color, background);
   }

   public static void drawLabel(UIContext context, int x, int y, String text, int color, int background) {
      context.batcher.textCard(text, (float)(x + 3), (float)(y + 3), color, background);
   }

   @Environment(EnvType.CLIENT)
   public static enum Anchor {
      TOP_LEFT(0.0F, true),
      TOP_CENTER(0.5F, true),
      TOP_RIGHT(1.0F, true),
      BOTTOM_LEFT(0.0F, false),
      BOTTOM_CENTER(0.5F, false),
      BOTTOM_RIGHT(1.0F, false);

      public final float horizontal;
      public final boolean top;

      private Anchor(float horizontal, boolean top) {
         this.horizontal = horizontal;
         this.top = top;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Entry {
      public final Area block;
      public final Consumer<UIContext> draw;

      public Entry(Area block, Consumer<UIContext> draw) {
         this.block = block;
         this.draw = draw;
      }
   }
}
