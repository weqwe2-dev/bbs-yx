package mchorse.bbs_mod.ui.framework.elements.overlay;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.utils.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIStatusLogOverlayPanel extends UIOverlayPanel {
   public UIStatusLogOverlayPanel.UIStatusList list = new UIStatusLogOverlayPanel.UIStatusList(null);

   public UIStatusLogOverlayPanel(IKey title) {
      super(title);
      this.list.full(this.content);
      this.content.add(this.list);
   }

   @Environment(EnvType.CLIENT)
   public static class UIStatusList extends UIList<Pair<Integer, IKey>> {
      public UIStatusList(Consumer<List<Pair<Integer, IKey>>> callback) {
         super(callback);
         this.scroll.scrollItemSize = 16;
      }

      protected void renderElementPart(UIContext context, Pair<Integer, IKey> element, int i, int x, int y, boolean hover, boolean selected) {
         int h = this.scroll.scrollItemSize;
         context.batcher.box((float)x, (float)y, (float)(x + 2), (float)(y + h), 0xFF000000 | element.a);
         context.batcher.gradientHBox((float)(x + 2), (float)y, (float)(x + 24), (float)(y + h), 1140850688 | element.a, element.a);
         super.renderElementPart(context, element, i, x + 2, y, hover, selected);
      }

      protected String elementToString(UIContext context, int i, Pair<Integer, IKey> element) {
         return element.b.get();
      }
   }
}
