package mchorse.bbs_mod.ui.framework.elements.input.list;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.NaturalOrderComparator;
import mchorse.bbs_mod.utils.StringUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFileLinkList extends UIList<UIFileLinkList.FileLink> {
   public Consumer<Link> fileCallback;
   public Link path = new Link("", "");
   public Predicate<Link> filter;

   public UIFileLinkList(Consumer<Link> fileCallback) {
      super(null);
      this.callback = list -> {
         UIFileLinkList.FileLink fileLink = list.get(0);
         if (!fileLink.folder) {
            if (this.fileCallback != null) {
               this.fileCallback.accept(fileLink.link);
            }
         } else {
            this.setPath(fileLink.link, !fileLink.title.equals(".."));
         }
      };
      this.fileCallback = fileCallback;
      this.scroll.scrollItemSize = 16;
      this.scroll.scrollSpeed = 16;
   }

   public UIFileLinkList filter(Predicate<Link> filter) {
      this.filter = filter;
      return this;
   }

   public void setPath(Link link) {
      this.setPath(link, true);
   }

   public void setPath(Link link, boolean fastForward) {
      if (link != null && !link.source.isEmpty()) {
         Collection<Link> links = BBSMod.getProvider().getLinksFromPath(link, false);
         if (fastForward && links.size() == 1) {
            Link first = links.iterator().next();
            if (first.path.endsWith("/")) {
               this.setPath(first);
               return;
            }
         }

         this.path = link;
         UIFileLinkList.FileLink parent = link.path.isEmpty()
            ? new UIFileLinkList.FileLink("..", new Link("", ""), true)
            : new UIFileLinkList.FileLink("..", new Link(link.source, StringUtils.parentPath(link.path)), true);
         this.clear();
         this.add(parent);

         for (Link l : links) {
            if (this.filter == null || this.filter.test(l)) {
               this.add(new UIFileLinkList.FileLink(StringUtils.fileName(l.path).replaceAll("/", ""), l, l.path.endsWith("/")));
            }
         }

         this.sort();
      } else {
         this.clear();

         for (String source : BBSMod.getProvider().getSourceKeys()) {
            this.add(new UIFileLinkList.FileLink(source, new Link(source, ""), true));
         }

         this.path = new Link("", "");
         this.sort();
      }
   }

   public void setCurrent(Link link) {
      this.setCurrent(link, false);
   }

   public void setCurrent(Link link, boolean scroll) {
      this.deselect();
      if (link != null) {
         for (UIFileLinkList.FileLink entry : this.list) {
            if (entry.link.equals(link)) {
               if (scroll) {
                  this.setCurrentScroll(entry);
               } else {
                  this.setCurrent(entry);
               }

               return;
            }
         }
      }
   }

   @Override
   protected boolean sortElements() {
      this.list.sort((a, b) -> {
         if (a.folder != b.folder) {
            return a.folder ? -1 : 1;
         } else {
            return NaturalOrderComparator.compare(true, a.title, b.title);
         }
      });
      return true;
   }

   protected void renderElementPart(UIContext context, UIFileLinkList.FileLink element, int i, int x, int y, boolean hover, boolean selected) {
      int h = this.rowHeight();
      context.batcher
         .icon(element.folder ? Icons.FOLDER : Icons.IMAGE, RowStyle.iconColor(hover || selected), (float)(x + 2), (float)y + (float)h / 2.0F, 0.0F, 0.5F);
      context.batcher
         .textShadow(element.title, (float)(x + 20), (float)(y + (h - context.batcher.getFont().getHeight()) / 2), RowStyle.textColor(hover || selected));
   }

   @Environment(EnvType.CLIENT)
   public static class FileLink {
      public String title;
      public Link link;
      public boolean folder;

      public FileLink(String title, Link link, boolean folder) {
         this.title = title;
         this.link = link;
         this.folder = folder;
      }
   }
}
