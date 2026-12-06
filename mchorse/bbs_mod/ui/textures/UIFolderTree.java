package mchorse.bbs_mod.ui.textures;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.items.FoldState;
import mchorse.bbs_mod.ui.framework.elements.input.items.ItemDrag;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.NaturalOrderComparator;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFolderTree extends UIList<UIFolderTree.Node> {
   public static final int ROW = 16;
   public static final int INDENT = 10;
   private final IFolderTreeHost browser;
   private final FoldState<Link> folds = new FoldState<>();
   private final Map<Link, Boolean> branches = new HashMap<>();
   private boolean pinsExpanded = true;
   private UIFolderTree.Node contextNode;

   public UIFolderTree(IFolderTreeHost browser) {
      super(null);
      this.browser = browser;
      this.scroll.scrollItemSize = 16;
      this.scroll.scrollSpeed = 32;
      this.cancelScrollEdge();
      this.context(this::buildContextMenu);
   }

   public void refresh() {
      this.branches.clear();
      this.rebuild();
   }

   public void reveal(Link path) {
      if (path != null && !path.source.isEmpty()) {
         List<Link> above = new ArrayList<>();
         Link folder = TextureEntry.folderLink(path);

         while (!folder.path.isEmpty()) {
            folder = TextureEntry.folderLink(folder.parent());
            above.add(folder);
         }

         above.add(new Link(path.source, ""));
         this.folds.expandAll(above);
      }

      this.rebuild();
   }

   private void rebuild() {
      this.clear();
      List<Link> pinned = TexturePins.getPins();
      if (!pinned.isEmpty()) {
         this.add(UIFolderTree.Node.pinsHeader(this.pinsExpanded));
         if (this.pinsExpanded) {
            for (Link pin : pinned) {
               this.add(UIFolderTree.Node.pin(pin));
            }
         }
      }

      List<String> sources = new ArrayList<>(BBSMod.getProvider().getSourceKeys());
      sources.sort((a, b) -> NaturalOrderComparator.compare(true, a, b));

      for (String source : sources) {
         this.addBranch(new Link(source, ""), 0);
      }

      this.update();
   }

   private void addBranch(Link folder, int depth) {
      boolean branch = this.isBranch(folder);
      boolean open = branch && this.folds.isExpanded(folder);
      this.add(UIFolderTree.Node.folder(folder, depth, branch, open));
      if (open) {
         List<Link> children = new ArrayList<>();

         for (Link link : BBSMod.getProvider().getLinksFromPath(folder, false)) {
            if (link.path.endsWith("/")) {
               children.add(link);
            }
         }

         children.sort((a, b) -> NaturalOrderComparator.compare(true, a.path, b.path));

         for (Link child : children) {
            this.addBranch(child, depth + 1);
         }
      }
   }

   private boolean isBranch(Link folder) {
      return this.branches.computeIfAbsent(folder, f -> {
         for (Link link : BBSMod.getProvider().getLinksFromPath(f, false)) {
            if (link.path.endsWith("/")) {
               return true;
            }
         }

         return false;
      });
   }

   protected int indent(UIFolderTree.Node node) {
      return node.depth() * 10;
   }

   protected Boolean branch(UIFolderTree.Node node) {
      return node.branch() ? node.expanded() : null;
   }

   protected void toggle(UIFolderTree.Node node) {
      if (node.header()) {
         this.pinsExpanded = !this.pinsExpanded;
      } else {
         this.folds.toggle(node.link());
      }

      this.rebuild();
   }

   private void openPin(UIFolderTree.Node node) {
      if (node.folder()) {
         this.browser.navigate(node.link());
      } else {
         this.browser.openPinned(node.link());
      }
   }

   private String nameOf(UIFolderTree.Node node) {
      return node.link().path.isEmpty() ? node.link().source : StringUtils.fileName(node.link().path).replace("/", "");
   }

   private boolean isMissing(UIFolderTree.Node node) {
      File file = TextureFiles.file(node.link());
      return file != null && !file.exists();
   }

   @Override
   protected boolean sortElements() {
      return false;
   }

   private void buildContextMenu(ContextMenuManager menu) {
      UIFolderTree.Node node = this.contextNode;
      if (node != null && TexturePins.canPin(node.link())) {
         Link link = node.link();
         if (node.pin()) {
            menu.action(Icons.MOVE_UP, UIKeys.TEXTURES_BROWSER_PIN_UP, () -> this.shiftPin(link, -1));
            menu.action(Icons.MOVE_DOWN, UIKeys.TEXTURES_BROWSER_PIN_DOWN, () -> this.shiftPin(link, 1));
            menu.action(Icons.BOOKMARK, UIKeys.TEXTURES_BROWSER_UNPIN, () -> this.togglePin(link));
         } else {
            menu.action(Icons.BOOKMARK, TexturePins.isPinned(link) ? UIKeys.TEXTURES_BROWSER_UNPIN : UIKeys.TEXTURES_BROWSER_PIN, () -> this.togglePin(link));
         }
      }
   }

   private void togglePin(Link link) {
      TexturePins.toggle(link);
      this.rebuild();
   }

   private void shiftPin(Link link, int delta) {
      TexturePins.shift(link, delta);
      this.rebuild();
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (context.mouseButton == 1 && this.area.isInside(context)) {
         int index = this.scroll.getIndex(context.mouseX, context.mouseY);
         this.contextNode = this.exists(index) ? this.getList().get(index) : null;
         return false;
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   protected boolean pressItem(int index, UIContext context) {
      UIFolderTree.Node node = this.getList().get(index);
      if (node.header()) {
         this.toggle(node);
         return true;
      } else if (node.pin()) {
         this.openPin(node);
         return true;
      } else if (this.pressArrow(index, context)) {
         return true;
      } else {
         boolean expanded = node.branch() && node.expanded();
         this.cursor = index;
         this.browser.navigate(node.link());
         if (node.branch()) {
            this.folds.set(node.link(), !expanded);
            this.rebuild();
         }

         return true;
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      this.browser.release();
      return false;
   }

   public void renderListElement(UIContext context, UIFolderTree.Node node, int i, int x, int y, boolean hover, boolean selected) {
      int h = this.rowHeight();
      if (node.header()) {
         RowStyle.row(context.batcher, x, y, this.area.w, h, 0, false, hover, false);
         this.renderHeader(context, node, x, y, hover);
      } else {
         ItemDrag<TextureEntry> drag = this.browser.getDrag();
         boolean current = this.isCurrent(node);
         boolean target = false;
         if (hover && node.folder() && drag != null && drag.isActive() && drag.getItems().stream().noneMatch(entry -> entry.link().equals(node.link()))) {
            drag.setTarget(node.link());
            target = true;
         }

         RowStyle.row(context.batcher, x, y, this.area.w, h, 0, false, hover, current);
         if (target) {
            RowStyle.dropTarget(context.batcher, x, y, this.area.w, h);
         }

         this.renderElementPart(context, node, i, x, y, hover, selected);
      }
   }

   private boolean isCurrent(UIFolderTree.Node node) {
      return node.folder() ? this.browser.isCurrentFolder(node.link()) : this.browser.isCurrentTexture(node.link());
   }

   protected void renderElementPart(UIContext context, UIFolderTree.Node node, int i, int x, int y, boolean hover, boolean selected) {
      FontRenderer font = context.batcher.getFont();
      int ix = x + this.rowContentX(node);
      int h = this.rowHeight();
      int my = y + h / 2;
      boolean missing = node.pin() && this.isMissing(node);
      boolean lit = hover || this.isCurrent(node);
      int color = missing ? RowStyle.textColor(lit, -7829368) : RowStyle.textColor(lit);
      int iconColor = missing ? color : RowStyle.iconColor(lit);
      int nameColor = !node.pin() && TextureFiles.isReadOnly(node.link()) ? Colors.mulA(color, 0.4F) : color;
      int iconX = ix + 10;
      int textX = iconRowTextX(ix);
      this.renderArrow(context, node, x, y, lit);
      if (node.folder()) {
         context.batcher.icon(Icons.FOLDER, iconColor, (float)iconX, (float)(my - 8));
      } else if (missing) {
         context.batcher.icon(Icons.IMAGE, color, (float)iconX, (float)(my - 8));
      } else {
         this.renderThumbnail(context, node.link(), iconX, my - 8, iconColor);
      }

      String name = font.limitToWidth(this.nameOf(node), this.area.ex() - 4 - textX);
      context.batcher.textShadow(name, (float)textX, (float)(y + (h - font.getHeight()) / 2 + 1), nameColor);
   }

   private void renderHeader(UIContext context, UIFolderTree.Node node, int x, int y, boolean hover) {
      FontRenderer font = context.batcher.getFont();
      int ix = x + this.rowContentX(node);
      int h = this.rowHeight();
      int my = y + h / 2;
      int color = RowStyle.textColor(hover);
      int iconColor = RowStyle.iconColor(hover);
      int textX = iconRowTextX(ix);
      this.renderArrow(context, node, x, y, hover);
      context.batcher.icon(Icons.BOOKMARK, iconColor, (float)(ix + 10), (float)(my - 8));
      String title = font.limitToWidth(UIKeys.TEXTURES_BROWSER_PINNED.get(), this.area.ex() - 4 - textX);
      context.batcher.textShadow(title, (float)textX, (float)(y + (h - font.getHeight()) / 2 + 1), color);
   }

   private void renderThumbnail(UIContext context, Link link, int x, int y, int color) {
      Texture texture = BBSModClient.getTextures().getTexture(link);
      if (texture != null && texture != BBSModClient.getTextures().getError()) {
         int tw = Math.max(1, texture.width);
         int th = Math.max(1, texture.height);
         float scale = Math.min(16.0F / (float)tw, 16.0F / (float)th);
         int w = Math.max(1, Math.round((float)tw * scale));
         int h = Math.max(1, Math.round((float)th * scale));
         context.batcher.iconArea(Icons.CHECKBOARD, (float)(x + (16 - w) / 2), (float)(y + (16 - h) / 2), (float)w, (float)h);
         context.batcher.fullTexturedBox(texture, (float)(x + (16 - w) / 2), (float)(y + (16 - h) / 2), (float)w, (float)h);
      } else {
         context.batcher.icon(Icons.IMAGE, color, (float)x, (float)y);
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Kind {
      FOLDER,
      PIN,
      HEADER;
   }

   @Environment(EnvType.CLIENT)
   public static record Node(Link link, int depth, boolean branch, boolean expanded, UIFolderTree.Kind kind) {
      public static UIFolderTree.Node folder(Link link, int depth, boolean branch, boolean expanded) {
         return new UIFolderTree.Node(link, depth, branch, expanded, UIFolderTree.Kind.FOLDER);
      }

      public static UIFolderTree.Node pin(Link link) {
         return new UIFolderTree.Node(link, 1, false, false, UIFolderTree.Kind.PIN);
      }

      public static UIFolderTree.Node pinsHeader(boolean expanded) {
         return new UIFolderTree.Node(new Link("", ""), 0, true, expanded, UIFolderTree.Kind.HEADER);
      }

      public boolean pin() {
         return this.kind == UIFolderTree.Kind.PIN;
      }

      public boolean header() {
         return this.kind == UIFolderTree.Kind.HEADER;
      }

      public boolean folder() {
         return this.link.path.isEmpty() || this.link.path.endsWith("/");
      }
   }
}
