package mchorse.bbs_mod.ui.textures;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBreadcrumbs extends UIElement {
   private static final int GAP = 6;
   private static final String SEPARATOR = "›";
   private final UITextureBrowser browser;
   private final List<UIBreadcrumbs.Crumb> crumbs = new ArrayList<>();
   private final List<Integer> starts = new ArrayList<>();
   private final List<Integer> ends = new ArrayList<>();
   private int hovered = -1;

   public UIBreadcrumbs(UITextureBrowser browser) {
      this.browser = browser;
   }

   public void setPath(Link path) {
      this.crumbs.clear();
      if (path != null && !path.source.isEmpty()) {
         this.crumbs.add(new UIBreadcrumbs.Crumb(path.source, new Link(path.source, "")));
         String walked = "";

         for (String segment : path.path.split("/")) {
            if (!segment.isEmpty()) {
               walked = walked + segment + "/";
               this.crumbs.add(new UIBreadcrumbs.Crumb(segment, new Link(path.source, walked)));
            }
         }
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context) && context.mouseButton == 0) {
         if (this.hovered == -2) {
            this.browser.navigate(new Link("", ""));
         } else if (this.hovered >= 0) {
            this.browser.navigate(this.crumbs.get(this.hovered).link());
         } else {
            this.browser.editPath();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void render(UIContext context) {
      FontRenderer font = context.batcher.getFont();
      boolean inside = this.area.isInside(context);
      int x = this.area.x + 6;
      int textY = this.area.y + (this.area.h - font.getHeight()) / 2 + 1;
      int homeEnd = x + 16;
      this.starts.clear();
      this.ends.clear();
      this.hovered = -1;
      boolean homeHover = inside && context.mouseX < homeEnd + 3;
      if (homeHover) {
         this.hovered = -2;
      }

      context.batcher.icon(Icons.GLOBE, homeHover ? -3355444 : -1, (float)x, (float)(this.area.my() - 8));
      x = homeEnd + 6;

      for (int i = 0; i < this.crumbs.size(); i++) {
         UIBreadcrumbs.Crumb crumb = this.crumbs.get(i);
         boolean last = i == this.crumbs.size() - 1;
         context.batcher.text("›", (float)x, (float)textY, -7829368);
         x += font.getWidth("›") + 6;
         int w = font.getWidth(crumb.label());
         boolean hover = inside && !homeHover && context.mouseX >= x - 3 && context.mouseX < x + w + 3;
         if (hover && !last) {
            this.hovered = i;
         }

         this.starts.add(x);
         this.ends.add(x + w);
         context.batcher.textShadow(crumb.label(), (float)x, (float)textY, last ? -1 : (hover ? -3355444 : -5592406));
         x += w + 6;
      }

      if (TextureFiles.isReadOnly(this.browser.getPath())) {
         context.batcher.icon(Icons.GEAR, -5592406, (float)(this.area.ex() - 20), (float)(this.area.my() - 8));
      }

      if (this.hovered != -1) {
         context.requestCursor(221188);
      } else if (inside) {
         context.requestCursor(221186);
      }

      super.render(context);
   }

   @Environment(EnvType.CLIENT)
   private static record Crumb(String label, Link link) {
   }
}
