package mchorse.bbs_mod.ui.onboarding;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.utils.EventPropagation;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.framework.elements.utils.UIText;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITour extends UIElement {
   private static final int CARD_WIDTH = 220;
   private static final int GAP = 10;
   private static final int PADDING = 8;
   private static final int MARGIN = 4;
   private static final long PATIENCE = 60L;
   private static final int DIMMED = Colors.setA(-1, 0.7F);
   private static final int MUTED = Colors.setA(-1, 0.5F);
   public final TourChapter chapter;
   private final Runnable onFinished;
   private final UIElement card;
   private final UILabel title;
   private final UIText text;
   private final UILabel counter;
   private int index = -1;
   private boolean finished;
   private final Area anchor = new Area();
   private boolean anchored;
   private long missingSince = -1L;

   public UITour(TourChapter chapter, Runnable onFinished) {
      this.chapter = chapter;
      this.onFinished = onFinished;
      this.title = UI.label(IKey.EMPTY, 16);
      this.title.labelAnchor(0.0F, 0.5F);
      this.text = new UIText().color(DIMMED, false).lineHeight(12);
      this.counter = UI.label(IKey.EMPTY, 16).color(MUTED);
      this.counter.labelAnchor(0.0F, 0.5F);
      UIIcon close = new UIIcon(Icons.CLOSE, b -> this.finish());
      UIButton next = new UIButton(UIKeys.ONBOARDING_TOUR_NEXT, b -> this.advance());
      close.w(20).h(16);
      next.w(90);
      UIElement head = new UIElement();
      UIElement foot = new UIElement();
      head.row(0).preferred(0).height(16);
      head.add(this.title, close);
      foot.row(4).preferred(0).height(16);
      foot.add(this.counter, next);
      this.card = new UIElement();
      this.card.relative(this).w(220);
      this.card.column(6).vertical().stretch().padding(8);
      this.card.markContainer().mouseEventPropagataion(EventPropagation.BLOCK_INSIDE);
      this.card.add(head, this.text, foot);
      this.card.setVisible(false);
      this.add(this.card);
   }

   public boolean isFinished() {
      return this.finished;
   }

   public void abandon() {
      this.finished = true;
      this.removeFromParent();
   }

   private void finish() {
      this.finished = true;
      this.removeFromParent();
      this.onFinished.run();
   }

   private void advance() {
      this.index++;
      this.anchored = false;
      this.missingSince = -1L;
      if (this.index >= this.chapter.steps().size()) {
         this.finish();
      } else {
         TourChapter.Step step = this.chapter.steps().get(this.index);
         this.title.label = step.title();
         this.text.text(step.text());
         this.counter.label = UIKeys.ONBOARDING_TOUR_COUNTER.format(this.index + 1, this.chapter.steps().size());
         this.card.resize();
         this.card.resize();
      }
   }

   @Override
   public void render(UIContext context) {
      if (!this.finished) {
         if (this.index < 0) {
            this.advance();
         }

         Area area = this.locate(context);
         if (!this.finished) {
            if (area == null) {
               this.card.setVisible(false);
            } else {
               this.renderHighlight(context, area);
               super.render(context);
            }
         }
      }
   }

   private Area locate(UIContext context) {
      while (!this.finished) {
         TourChapter.Step step = this.chapter.steps().get(this.index);
         Area area = TourAnchors.resolve(step.anchor());
         if (area != null) {
            this.missingSince = -1L;
            if (!this.anchored || !this.anchor.equals(area)) {
               this.anchor.copy(area);
               this.anchored = true;
               this.place();
            }

            return this.anchor;
         }

         if (this.anchored) {
            if (this.missingSince < 0L) {
               this.missingSince = context.getTick();
            }

            if (context.getTick() - this.missingSince < 60L) {
               return null;
            }
         }

         this.advance();
      }

      return null;
   }

   private void place() {
      Area a = this.anchor;
      int w = 220;
      int h = this.card.area.h;
      int x;
      int y;
      if (a.ex() + 10 + w <= this.area.ex() - 4) {
         x = a.ex() + 10;
         y = a.my() - h / 2;
      } else if (a.x - 10 - w >= this.area.x + 4) {
         x = a.x - 10 - w;
         y = a.my() - h / 2;
      } else if (a.ey() + 10 + h <= this.area.ey() - 4) {
         x = a.mx() - w / 2;
         y = a.ey() + 10;
      } else if (a.y - 10 - h >= this.area.y + 4) {
         x = a.mx() - w / 2;
         y = a.y - 10 - h;
      } else {
         x = a.mx() - w / 2;
         y = a.ey() - 10 - h;
      }

      x = MathUtils.clamp(x, this.area.x + 4, this.area.ex() - 4 - w);
      y = MathUtils.clamp(y, this.area.y + 4, this.area.ey() - 4 - h);
      this.card.xy(x - this.area.x, y - this.area.y);
      this.card.setVisible(true);
      this.card.resize();
   }

   private void renderHighlight(UIContext context, Area a) {
      int primary = BBSSettings.primaryColor.get() & 16777215;
      int dim = BBSSettings.overlayBackground();
      float pulse = 0.7F + 0.3F * (float)Math.sin((double)context.getTickTransition() / 8.0);
      Area s = this.area;
      if (Colors.getA(dim) > 0.0F) {
         context.batcher.box((float)s.x, (float)s.y, (float)s.ex(), (float)a.y, dim);
         context.batcher.box((float)s.x, (float)a.ey(), (float)s.ex(), (float)s.ey(), dim);
         context.batcher.box((float)s.x, (float)a.y, (float)a.x, (float)a.ey(), dim);
         context.batcher.box((float)a.ex(), (float)a.y, (float)s.ex(), (float)a.ey(), dim);
      }

      context.batcher.outline((float)(a.x - 2), (float)(a.y - 2), (float)(a.ex() + 2), (float)(a.ey() + 2), Colors.setA(primary, pulse), 2);
      Area c = this.card.area;
      context.batcher.dropShadow(c.x, c.y, c.ex(), c.ey(), 8, BBSSettings.panelShadowOpaqueColor(), BBSSettings.panelShadowTransparentColor());
      context.batcher.box((float)c.x, (float)c.y, (float)c.ex(), (float)c.ey(), BBSSettings.raisedSurface());
      context.batcher.box((float)c.x, (float)c.y, (float)(c.x + 2), (float)c.ey(), 0xFF000000 | primary);
   }
}
