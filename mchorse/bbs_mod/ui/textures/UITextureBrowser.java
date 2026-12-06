package mchorse.bbs_mod.ui.textures;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSResources;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.textures.data.TextureAnimation;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UITexturePicker;
import mchorse.bbs_mod.ui.framework.elements.input.items.ItemDrag;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIConfirmOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.UISplitter;
import mchorse.bbs_mod.ui.framework.elements.utils.UIUndoKeys;
import mchorse.bbs_mod.ui.utils.UIFileDialogs;
import mchorse.bbs_mod.ui.utils.UIStrip;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.cells.CellState;
import mchorse.bbs_mod.ui.utils.cells.DragGhost;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.context.UIChoiceMenu;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.Timer;
import mchorse.bbs_mod.utils.resources.GifFrames;
import mchorse.bbs_mod.utils.resources.LinkUtils;
import mchorse.bbs_mod.utils.resources.PlayerSkins;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITextureBrowser extends UIElement implements IFolderTreeHost {
   public static final int BAR_HEIGHT = 20;
   public static final int STATUS_HEIGHT = 16;
   private static final int SEARCH_CAP = 400;
   private static final int MIN_SIDE = 100;
   private static final int MAX_SIDE = 400;
   private final UISplitter leftHandle = UISplitter.pixels("texture_browser.left", 140, 100, 400);
   private final UISplitter infoHandle = UISplitter.pixels("texture_browser.info", 150, 100, 400);
   public final UITexturePicker picker;
   public UIStrip bar;
   public UIIcon back;
   public UIIcon treeToggle;
   public UIIcon multiToggle;
   public UITextbox search;
   public UIIcon sort;
   public UIIcon everywhere;
   public UIIcon newTexture;
   public UITextbox text;
   public UIBreadcrumbs crumbs;
   public UIElement left;
   public UIFolderTree tree;
   public UITextureGrid grid;
   public UITextureInfoPanel info;
   private boolean multiskin;
   private final List<Link> clipboard = new ArrayList<>();
   private boolean cut;
   public UIIcon clearClipboard;
   private Link path = new Link("", "");
   private final List<TextureEntry> entries = new ArrayList<>();
   private String query = "";
   private boolean searchEverywhere;
   private final Deque<UITextureBrowser.Change> undos = new ArrayDeque<>();
   private final Deque<UITextureBrowser.Change> redos = new ArrayDeque<>();
   private int seenVersion = -1;
   private TextureEntry contextEntry;
   private final Timer lastTyped = new Timer(1000L);
   private String typed = "";

   public UITextureBrowser(UITexturePicker picker) {
      this.picker = picker;
      this.bar = new UIStrip(20);
      this.back = new UIIcon(Icons.ARROW_LEFT, b -> this.up());
      this.back.tooltip(UIKeys.TEXTURES_BROWSER_BACK, Direction.BOTTOM);
      this.treeToggle = new UIIcon(Icons.TREE, b -> this.setMultiskin(false));
      this.treeToggle.tooltip(UIKeys.TEXTURES_BROWSER_TREE, Direction.BOTTOM);
      this.treeToggle.highlight(() -> !this.multiskin, Direction.BOTTOM);
      this.multiToggle = new UIIcon(Icons.GALLERY, b -> {
         if (picker.multiLink == null) {
            picker.toggleMulti();
         } else {
            this.setMultiskin(true);
         }
      });
      this.multiToggle.tooltip(UIKeys.TEXTURE_MULTISKIN, Direction.BOTTOM);
      this.multiToggle.highlight(() -> this.multiskin, Direction.BOTTOM);
      this.search = new UITextbox(100, this::onSearch).placeholder(UIKeys.TEXTURES_BROWSER_SEARCH);
      this.sort = new UIIcon(Icons.LIST, b -> this.openSortMenu());
      this.sort.tooltip(UIKeys.TEXTURES_BROWSER_SORT, Direction.BOTTOM);
      this.sort.highlight(() -> this.getSort() != TextureSort.NAME, Direction.BOTTOM);
      this.everywhere = new UIIcon(Icons.GLOBE, b -> {
         this.searchEverywhere = !this.searchEverywhere;
         this.refresh();
      });
      this.everywhere.tooltip(UIKeys.TEXTURES_BROWSER_EVERYWHERE, Direction.BOTTOM);
      this.everywhere.highlight(() -> this.searchEverywhere, Direction.BOTTOM);
      this.newTexture = new UIIcon(Icons.MATERIAL, b -> this.promptNewTexture());
      this.newTexture.tooltip(UIKeys.TEXTURES_BROWSER_NEW_TEXTURE, Direction.BOTTOM);
      this.text = new UITextbox(1000, this::onPathTyped);
      this.text.delayedInput();
      this.text.setVisible(false);
      this.clearClipboard = new UIIcon(Icons.CLOSE, b -> this.setClipboard(Collections.emptyList(), false));
      this.clearClipboard.tooltip(UIKeys.TEXTURES_BROWSER_CLIPBOARD_CLEAR, Direction.TOP);
      this.clearClipboard.setVisible(false);
      this.crumbs = new UIBreadcrumbs(this);
      this.left = new UIElement();
      this.tree = new UIFolderTree(this);
      this.grid = new UITextureGrid(this);
      this.info = new UITextureInfoPanel(this);
      picker.multiList.relative(this.left).xy(0, 0).w(1.0F).h(1.0F, -20);
      picker.buttons.relative(this.left).y(1.0F, -20).w(1.0F).h(20);
      this.tree.relative(this.left).xy(0, 0).w(1.0F).h(1.0F);
      this.left.add(this.tree, picker.multiList, picker.buttons);
      this.leftHandle.measure(this).onChange(this::layout).range(100.0F, () -> (float)Math.min(400, this.area.w - this.infoHandle.getPixels() - 100));
      this.infoHandle.measure(this).fromEnd().onChange(this::layout).range(100.0F, () -> (float)Math.min(400, this.area.w - this.leftHandle.getPixels() - 100));
      this.leftHandle.relative(this.left).x(1.0F).y(0.5F).w(6).h(40).anchor(0.5F, 0.5F);
      this.infoHandle.relative(this.info).x(0).y(0.5F).w(6).h(40).anchor(0.5F, 0.5F);
      this.bar.relative(this).xy(0, 0).w(1.0F).h(20);
      this.bar.add(this.back, this.treeToggle, this.multiToggle, this.search, this.everywhere, this.sort, this.newTexture, picker.close);
      this.add(
         new IUIElement[]{
            this.bar, this.crumbs, this.text, this.grid, this.left, this.info, picker.editor, this.leftHandle, this.infoHandle, this.clearClipboard
         }
      );
      this.add(new UIUndoKeys(this::undo, this::redo).full(this));
      this.layout();
      this.setMultiskin(false);
      this.grid.context(this::buildContextMenu);
      this.markContainer();
      this.navigate(defaultFolder());
   }

   private static Link defaultFolder() {
      Link textures = Link.assets("textures/");
      return TextureFiles.isFolder(textures) ? textures : new Link("", "");
   }

   private void layout() {
      int top = 40;
      int leftWidth = this.leftHandle.getPixels();
      int infoWidth = this.infoHandle.getPixels();
      this.crumbs.relative(this).xy(0, 20).w(1.0F, -infoWidth).h(20);
      this.text.relative(this).xy(0, 20).w(1.0F, -infoWidth).h(20);
      this.info.relative(this).x(1.0F, -infoWidth).y(20).w(infoWidth).h(1.0F, -36);
      this.left.relative(this).xy(0, top).w(leftWidth).h(1.0F, -top - 16);
      this.grid.relative(this).xy(leftWidth, top).w(1.0F, -leftWidth - infoWidth).h(1.0F, -top - 16);
      this.picker.editor.relative(this).xy(leftWidth, 20).w(1.0F, -leftWidth).h(1.0F, -36);
      this.clearClipboard.relative(this).x(1.0F, -16).y(1.0F, -16).wh(16, 16);
      if (this.area.w > 0) {
         this.resize();
      }
   }

   public void setMultiskin(boolean multiskin) {
      this.multiskin = multiskin && this.picker.multiLink != null;
      if (!this.multiskin) {
         this.picker.closeEditor();
      }

      this.tree.setVisible(!this.multiskin);
      this.picker.multiList.setVisible(this.multiskin);
      this.picker.buttons.setVisible(this.multiskin);
   }

   public void setEditing(boolean editing) {
      this.crumbs.setVisible(!editing);
      this.text.setVisible(false);
      this.grid.setVisible(!editing);
      this.info.setVisible(!editing);
   }

   public Link getPath() {
      return this.path;
   }

   public List<TextureEntry> getEntries() {
      return this.entries;
   }

   public boolean isSearching() {
      return !this.query.isEmpty();
   }

   @Override
   public boolean isCurrentFolder(Link folder) {
      return !this.isSearching() && TextureEntry.folderLink(folder).equals(this.path);
   }

   @Override
   public boolean isCurrentTexture(Link link) {
      return link.equals(this.getCurrent());
   }

   @Override
   public void openPinned(Link link) {
      this.picker.selectCurrent(link);
      this.setCurrent(link, true);
   }

   public Link getCurrent() {
      return this.picker.current;
   }

   @Override
   public ItemDrag<TextureEntry> getDrag() {
      return this.grid.drag;
   }

   public TextureSort getSort() {
      return TextureSort.byId(BBSSettings.textureSort.get());
   }

   public TextureEntry getCurrentEntry() {
      int index = this.indexOf(this.getCurrent());
      return index != -1 ? this.entries.get(index) : (this.entries.isEmpty() ? null : this.entries.get(0));
   }

   private int indexOf(Link link) {
      if (link == null) {
         return -1;
      } else {
         for (int i = 0; i < this.entries.size(); i++) {
            if (this.entries.get(i).link().equals(link)) {
               return i;
            }
         }

         return -1;
      }
   }

   @Override
   public void navigate(Link folder) {
      this.path = folder == null ? new Link("", "") : TextureEntry.folderLink(folder);
      this.grid.selection.clear();
      this.hidePathEditor();
      this.refresh();
      this.crumbs.setPath(this.path);
      this.tree.reveal(this.path);
      this.grid.scroll.setScroll(0.0);
      this.info.set(this.path.source.isEmpty() ? null : this.path);
   }

   private void up() {
      if (!this.path.source.isEmpty()) {
         this.navigate(this.path.path.isEmpty() ? new Link("", "") : this.path.parent());
      }
   }

   private void record(UITextureBrowser.Change change) {
      this.undos.addLast(change);
      this.redos.clear();
   }

   private boolean copied(Link source, Link created) {
      if (created != null) {
         this.record(new UITextureBrowser.CopyChange(source, created));
      }

      return created != null;
   }

   private void notify(IKey what, int count) {
      if (count > 0 && this.getContext() != null) {
         this.getContext().notifyInfo(what.format(String.valueOf(count)));
      }
   }

   private void undo() {
      UITextureBrowser.Change change = this.undos.pollLast();
      if (change != null && change.undo(this)) {
         this.redos.addLast(change);
         this.refresh();
         this.tree.refresh();
      }
   }

   private void redo() {
      UITextureBrowser.Change change = this.redos.pollLast();
      if (change != null && change.redo(this)) {
         this.undos.addLast(change);
         this.refresh();
         this.tree.refresh();
      }
   }

   public void refresh() {
      this.entries.clear();
      this.entries.addAll(this.isSearching() ? this.searchEntries() : this.folderEntries());
      this.grid.selection.retain(entry -> this.indexOf(entry.link()) != -1);
      this.grid.relayout();
      this.newTexture.setEnabled(TextureFiles.isFolder(this.path));
      this.seenVersion = BBSResources.getAssetsVersion();
   }

   private List<TextureEntry> folderEntries() {
      List<TextureEntry> list = new ArrayList<>();
      if (this.path.source.isEmpty()) {
         for (String source : BBSMod.getProvider().getSourceKeys()) {
            list.add(TextureEntry.source(source));
         }
      } else {
         for (Link link : BBSMod.getProvider().getLinksFromPath(this.path, false)) {
            if (link.path.endsWith("/") || TextureFiles.isTexture(link)) {
               list.add(TextureEntry.of(link));
            }
         }
      }

      list.sort(this.getSort()::compare);
      return list;
   }

   private List<TextureEntry> searchEntries() {
      List<TextureEntry> list = new ArrayList<>();
      List<Link> roots = new ArrayList<>();
      String needle = this.query.toLowerCase();
      if (!this.searchEverywhere && !this.path.source.isEmpty()) {
         roots.add(this.path);
      } else {
         for (String source : BBSMod.getProvider().getSourceKeys()) {
            roots.add(new Link(source, ""));
         }
      }

      for (Link root : roots) {
         for (Link link : BBSMod.getProvider().getLinksFromPath(root, true)) {
            if (TextureFiles.isTexture(link) && !link.path.contains("textures/banners/") && StringUtils.fileName(link.path).toLowerCase().contains(needle)) {
               TextureEntry hit = TextureEntry.hit(link, root);
               list.add(roots.size() > 1 ? hit.withCaption(link.toString()) : hit);
               if (list.size() >= 400) {
                  list.sort(this.getSort()::compare);
                  return list;
               }
            }
         }
      }

      list.sort(this.getSort()::compare);
      return list;
   }

   private void onSearch(String query) {
      this.query = query == null ? "" : query.trim();
      this.grid.selection.clear();
      this.refresh();
      this.grid.scroll.setScroll(0.0);
   }

   private void openSortMenu() {
      UIChoiceMenu.of(TextureSort.values()).current(this.getSort()).icon(sort -> sort.icon).label(sort -> sort.label).open(this.getContext(), sort -> {
         BBSSettings.textureSort.set(sort.id);
         this.refresh();
      });
   }

   public void editPath() {
      Link current = this.getCurrent();
      this.text.setText(current != null ? current.toString() : this.path.toString());
      this.text.setVisible(true);
      this.crumbs.setVisible(false);
      this.getContext().focus(this.text);
   }

   private void hidePathEditor() {
      this.text.setVisible(false);
      this.crumbs.setVisible(this.grid.isVisible());
   }

   private void onPathTyped(String typed) {
      String value = typed == null ? "" : typed.trim();
      if (value.isEmpty()) {
         this.hidePathEditor();
      } else {
         Link link = LinkUtils.create(value);
         if (link != null) {
            if (!TextureFiles.isFolder(link) && !link.path.isEmpty()) {
               this.picker.selectCurrent(link);
               this.setCurrent(link, true);
               this.hidePathEditor();
            } else {
               this.navigate(link);
               this.text.setVisible(true);
               this.crumbs.setVisible(false);
            }
         }
      }
   }

   public void setCurrent(Link link, boolean scroll) {
      if (link == null || BBSMod.getProvider().getSourceKeys().contains(link.source)) {
         if (link != null && !this.isSearching()) {
            Link parent = TextureEntry.folderLink(link.parent());
            if (!parent.equals(this.path)) {
               this.navigate(parent);
            }
         }

         this.info.set(link == null ? (this.path.source.isEmpty() ? null : this.path) : link);
         if (scroll) {
            this.grid.scrollTo(this.indexOf(link));
         }
      }
   }

   private List<Link> pickedLinks() {
      List<Link> links = new ArrayList<>();

      for (TextureEntry entry : this.grid.selection.getItems()) {
         links.add(entry.link());
      }

      return links;
   }

   private List<Link> pickedFrames() {
      List<Link> links = new ArrayList<>();

      for (TextureEntry entry : this.entries) {
         if (!entry.folder() && this.grid.selection.contains(entry)) {
            links.add(entry.link());
         }
      }

      return links;
   }

   private boolean isPicked(Link link) {
      return this.grid.selection.contains(TextureEntry.of(link));
   }

   private boolean isGrouped(Link link) {
      return this.grid.selection.isGroup() && this.isPicked(link);
   }

   private List<Link> subjects() {
      if (!this.grid.selection.isEmpty()) {
         return this.pickedLinks();
      } else {
         Link current = this.getCurrent();
         return current != null && !current.path.endsWith("/") ? Collections.singletonList(current) : Collections.emptyList();
      }
   }

   private List<Link> modifiableSubjects() {
      return this.keep(this.subjects(), true);
   }

   private List<Link> deletableSubjects() {
      return this.keep(this.subjects(), false);
   }

   private List<Link> modifiable(List<Link> subjects) {
      return this.keep(subjects, true);
   }

   private List<Link> deletable(List<Link> subjects) {
      return this.keep(subjects, false);
   }

   private List<Link> keep(List<Link> subjects, boolean modifiable) {
      List<Link> kept = new ArrayList<>();

      for (Link link : subjects) {
         if (modifiable ? TextureFiles.canModify(link) : TextureFiles.canDelete(link)) {
            kept.add(link);
         }
      }

      if (kept.isEmpty() && !subjects.isEmpty()) {
         this.getContext().notifyError(UIKeys.TEXTURES_BROWSER_READ_ONLY);
      }

      return kept;
   }

   private boolean isCopyDrag() {
      if (this.grid.drag.isCopy()) {
         return true;
      } else {
         for (TextureEntry entry : this.grid.drag.getItems()) {
            if (TextureFiles.canModify(entry.link())) {
               return false;
            }
         }

         return true;
      }
   }

   private boolean accepts(Link folder, boolean copy) {
      if (folder != null && TextureFiles.isFolder(folder)) {
         for (TextureEntry entry : this.grid.drag.getItems()) {
            Link link = entry.link();
            if (!link.equals(folder)
               && !TextureEntry.folderLink(link).equals(TextureEntry.folderLink(folder))
               && (copy || !TextureEntry.folderLink(link.parent()).equals(TextureEntry.folderLink(folder)))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void copyToClipboard(boolean cut) {
      List<Link> subjects = this.subjects();
      if (!subjects.isEmpty()) {
         this.setClipboard(subjects, cut);
      }
   }

   private void setClipboard(List<Link> links, boolean cut) {
      this.clipboard.clear();
      this.clipboard.addAll(links);
      this.cut = cut && !links.isEmpty();
      this.clearClipboard.setVisible(!links.isEmpty());
   }

   private boolean paste() {
      if (!this.clipboard.isEmpty() && TextureFiles.isFolder(this.path) && !this.isSearching()) {
         Link current = this.getCurrent();
         int pasted = 0;

         for (Link link : this.clipboard) {
            if (this.cut && TextureFiles.canModify(link)) {
               Link moved = TextureFiles.move(link, this.path);
               if (moved != null) {
                  this.record(new UITextureBrowser.MoveChange(link, moved));
                  pasted++;
                  if (link.equals(current)) {
                     this.picker.selectCurrent(moved);
                  }
               }
            } else if (this.copied(link, TextureFiles.copyInto(link, this.path))) {
               pasted++;
            }
         }

         if (this.cut) {
            this.setClipboard(Collections.emptyList(), false);
         }

         this.notify(UIKeys.TEXTURES_BROWSER_NOTIFY_PASTED, pasted);
         this.refresh();
         this.tree.refresh();
         return true;
      } else {
         return false;
      }
   }

   private void promptImport() {
      File into = TextureFiles.file(this.path);
      if (into != null && into.isDirectory()) {
         UIFileDialogs.pickFile(UIKeys.TEXTURES_BROWSER_IMPORT_TITLE, into, new String[]{"*.png", "*.gif"}, UIKeys.TEXTURES_BROWSER_IMPORT_FILTER, file -> {
            if (file != null && file.isFile()) {
               try {
                  Files.copy(file.toPath(), new File(into, file.getName()).toPath());
                  BBSResources.markAssetsChanged();
               } catch (IOException var3) {
                  var3.printStackTrace();
               }
            }
         });
      }
   }

   public void setContextEntry(TextureEntry entry) {
      this.contextEntry = entry;
   }

   private void duplicate(List<Link> links) {
      int made = 0;

      for (Link link : links) {
         if (this.copied(link, TextureFiles.duplicate(link))) {
            made++;
         }
      }

      this.notify(UIKeys.TEXTURES_BROWSER_NOTIFY_DUPLICATED, made);
      this.refresh();
   }

   private List<Link> group(Link link) {
      return this.isGrouped(link) ? this.pickedLinks() : Collections.singletonList(link);
   }

   public void deleteEntries(List<TextureEntry> entries) {
      List<Link> links = new ArrayList<>();

      for (TextureEntry entry : entries) {
         links.add(entry.link());
      }

      this.confirmDelete(this.deletable(links));
   }

   private void togglePins(List<Link> links) {
      TexturePins.toggle(links);
      this.tree.refresh();
   }

   public void openInEditor(Link link) {
      if (link != null && !link.path.endsWith("/") && !link.path.isEmpty()) {
         this.picker.openTexture(link);
      }
   }

   public void openFolder() {
      File target = TextureFiles.file(this.path);
      if (target != null && target.isDirectory()) {
         UIUtils.openFolder(target);
      }
   }

   public void drop(Link target, List<TextureEntry> entries) {
      boolean copy = this.isCopyDrag();
      if (this.accepts(target, copy)) {
         Link current = this.getCurrent();
         int copies = 0;
         int moves = 0;

         for (TextureEntry entry : entries) {
            Link link = entry.link();
            if (!copy && TextureFiles.canModify(link)) {
               Link moved = TextureFiles.move(link, target);
               if (moved != null) {
                  this.record(new UITextureBrowser.MoveChange(link, moved));
                  moves++;
                  if (link.equals(current)) {
                     this.picker.selectCurrent(moved);
                  }
               }
            } else if (this.copied(link, TextureFiles.copyInto(link, target))) {
               copies++;
            }
         }

         this.notify(UIKeys.TEXTURES_BROWSER_NOTIFY_COPIED, copies);
         this.notify(UIKeys.TEXTURES_BROWSER_NOTIFY_MOVED, moves);
         this.grid.selection.clear();
         this.refresh();
         this.tree.refresh();
      }
   }

   private void promptNewTexture() {
      if (TextureFiles.isFolder(this.path)) {
         UIOverlay.addOverlay(this.getContext(), new UINewTextureOverlayPanel((name, width, height) -> {
            Link created = TextureFiles.create(this.path, name, width, height);
            if (created != null) {
               this.refresh();
               this.picker.selectCurrent(created);
               this.picker.openTexture(created);
            }
         }));
      }
   }

   private Link combineFolder(List<Link> frames) {
      if (TextureFiles.isFolder(this.path)) {
         return this.path;
      } else {
         Link parent = frames.isEmpty() ? null : TextureEntry.folderLink(frames.get(0).parent());
         return TextureFiles.isFolder(parent) ? parent : null;
      }
   }

   private static String defaultAnimationName(List<Link> frames, Link folder) {
      String first = StringUtils.removeExtension(StringUtils.fileName(frames.get(0).path));
      String prefix = first;

      for (Link frame : frames) {
         String name = StringUtils.removeExtension(StringUtils.fileName(frame.path));
         int i = 0;

         while (i < prefix.length() && i < name.length() && prefix.charAt(i) == name.charAt(i)) {
            i++;
         }

         prefix = prefix.substring(0, i);
      }

      while (!prefix.isEmpty() && !Character.isLetterOrDigit(prefix.charAt(prefix.length() - 1))) {
         prefix = prefix.substring(0, prefix.length() - 1);
      }

      return TextureFiles.freeName(folder, prefix.isEmpty() ? first : prefix);
   }

   private void promptCombine(List<Link> frames) {
      if (frames.size() >= 2) {
         Link folder = this.combineFolder(frames);
         if (folder == null) {
            this.getContext().notifyError(UIKeys.TEXTURES_BROWSER_COMBINE_NO_FOLDER);
         } else {
            IKey message = UIKeys.TEXTURES_BROWSER_COMBINE_DESCRIPTION
               .format(String.valueOf(frames.size()), StringUtils.fileName(frames.get(0).path), StringUtils.fileName(frames.get(frames.size() - 1).path));
            UIOverlay.addOverlay(
               this.getContext(),
               new UICombineTexturesOverlayPanel(
                  message, defaultAnimationName(frames, folder), (name, frametime) -> this.combine(frames, folder, name, frametime)
               )
            );
         }
      }
   }

   private void combine(List<Link> frames, Link folder, String name, int frametime) {
      Link created = TextureFiles.combine(frames, folder, name, frametime);
      if (created == null) {
         this.getContext().notifyError(UIKeys.TEXTURES_BROWSER_COMBINE_FAILED);
      } else {
         this.record(new UITextureBrowser.CombineChange(frames, folder, frametime, created));
         this.notify(UIKeys.TEXTURES_BROWSER_NOTIFY_COMBINED, frames.size());
         this.grid.selection.clear();
         this.refresh();
         this.tree.refresh();
         this.picker.selectCurrent(created);
         this.picker.openTexture(created);
      }
   }

   private void promptNewFolder() {
      if (TextureFiles.isFolder(this.path)) {
         UIPromptOverlayPanel panel = new UIPromptOverlayPanel(
            UIKeys.TEXTURES_BROWSER_NEW_FOLDER_TITLE, UIKeys.TEXTURES_BROWSER_NEW_FOLDER_DESCRIPTION, name -> {
               if (TextureFiles.newFolder(this.path, name) != null) {
                  this.refresh();
                  this.tree.refresh();
               }
            }
         );
         panel.text.filename();
         UIOverlay.addOverlay(this.getContext(), panel);
      }
   }

   private void promptRename(Link link) {
      String name = StringUtils.fileName(link.path).replace("/", "");
      UIPromptOverlayPanel panel = new UIPromptOverlayPanel(UIKeys.TEXTURES_BROWSER_RENAME_TITLE, UIKeys.TEXTURES_BROWSER_RENAME_DESCRIPTION, newName -> {
         Link renamed = TextureFiles.rename(link, newName);
         if (renamed != null) {
            if (link.equals(this.getCurrent())) {
               this.picker.selectCurrent(renamed);
            }

            this.refresh();
            this.tree.refresh();
         }
      });
      panel.text.filename();
      panel.text.setText(name);
      panel.text.textbox.selectFilename();
      UIOverlay.addOverlay(this.getContext(), panel);
   }

   private void confirmDelete(List<Link> links) {
      if (!links.isEmpty()) {
         String what = links.size() == 1 ? StringUtils.fileName(links.get(0).path) : String.valueOf(links.size());
         UIConfirmOverlayPanel panel = new UIConfirmOverlayPanel(
            UIKeys.TEXTURES_BROWSER_DELETE_TITLE, UIKeys.TEXTURES_BROWSER_DELETE_DESCRIPTION.format(what), confirm -> {
               if (confirm) {
                  Link current = this.getCurrent();

                  for (Link link : links) {
                     if (TextureFiles.delete(link) && link.equals(current)) {
                        this.picker.selectCurrent(null);
                     }
                  }

                  this.grid.selection.clear();
                  this.refresh();
                  this.tree.refresh();
               }
            }
         );
         UIOverlay.addOverlay(this.getContext(), panel);
      }
   }

   private void buildContextMenu(ContextMenuManager menu) {
      this.buildEntryActions(menu, this.contextEntry);
      this.buildFolderActions(menu, this.contextEntry);
   }

   private void buildEntryActions(ContextMenuManager menu, TextureEntry entry) {
      if (entry != null) {
         Link link = entry.link();
         boolean texture = !entry.folder();
         boolean group = this.isGrouped(link);
         boolean modifiable = TextureFiles.canModify(link);
         if (texture) {
            menu.action(Icons.EDIT, UIKeys.GENERAL_EDIT, () -> this.openInEditor(link));
         }

         if (TexturePins.canPin(link)) {
            List<Link> links = this.group(link);
            boolean pinned = TexturePins.arePinned(links);
            IKey label = group
               ? (pinned ? UIKeys.TEXTURES_BROWSER_UNPIN_SELECTED : UIKeys.TEXTURES_BROWSER_PIN_SELECTED).format(String.valueOf(links.size()))
               : (pinned ? UIKeys.TEXTURES_BROWSER_UNPIN : UIKeys.TEXTURES_BROWSER_PIN);
            menu.action(Icons.BOOKMARK, label, () -> this.togglePins(links));
         }

         if (modifiable && !group) {
            if (texture) {
               menu.action(Icons.DUPE, UIKeys.FORMS_CATEGORIES_CONTEXT_DUPLICATE_FORM, () -> this.duplicate(Collections.singletonList(link)));
            }

            menu.action(Icons.EDIT, UIKeys.GENERAL_RENAME, () -> this.promptRename(link));
         }

         if (texture) {
            menu.action(Icons.COPY, UIKeys.TEXTURES_COPY, () -> Window.setClipboard(link.toString()));
            String nickname = PlayerSkins.nickname(link);
            if (nickname != null) {
               menu.action(Icons.REFRESH, UIKeys.TEXTURES_PLAYER_SKIN_REFRESH, () -> this.fetchPlayerSkin(nickname, true));
            }

            File file = TextureFiles.file(link);
            List<Link> frames = group ? this.pickedFrames() : Collections.emptyList();
            if (frames.size() >= 2) {
               menu.action(Icons.FILM, UIKeys.TEXTURES_BROWSER_COMBINE.format(String.valueOf(frames.size())), () -> this.promptCombine(frames));
            } else if (file != null && file.isFile() && !GifFrames.isGif(link) && !TextureAnimation.file(file).isFile()) {
               menu.action(Icons.FILM, UIKeys.TEXTURES_MAKE_ANIMATED, () -> this.picker.openTextureAnimated(link));
            }
         }

         if (TextureFiles.canDelete(link)) {
            List<Link> links = this.group(link);
            menu.icon(MenuVerb.REMOVE, () -> this.confirmDelete(links))
               .label(group ? UIKeys.TEXTURES_BROWSER_DELETE_SELECTED.format(String.valueOf(links.size())) : UIKeys.GENERAL_REMOVE);
         }
      }
   }

   private void buildFolderActions(ContextMenuManager menu, TextureEntry entry) {
      if (TextureFiles.isFolder(this.path)) {
         if (entry == null && TexturePins.canPin(this.path)) {
            menu.action(
               Icons.BOOKMARK,
               TexturePins.isPinned(this.path) ? UIKeys.TEXTURES_BROWSER_UNPIN : UIKeys.TEXTURES_BROWSER_PIN_FOLDER,
               () -> this.togglePins(Collections.singletonList(this.path))
            );
         }

         if (!this.clipboard.isEmpty()) {
            menu.action(Icons.PASTE, UIKeys.GENERAL_PASTE, this::paste);
         }

         menu.icon(MenuVerb.ADD, this::promptNewTexture).label(UIKeys.TEXTURES_BROWSER_NEW_TEXTURE);
         menu.action(Icons.ADD, UIKeys.TEXTURES_BROWSER_NEW_FOLDER, this::promptNewFolder);
         menu.action(Icons.UPLOAD, UIKeys.TEXTURES_BROWSER_IMPORT, this::promptImport);
         menu.action(Icons.FOLDER, UIKeys.TEXTURE_OPEN_FOLDER, this::openFolder);
      }

      if (Link.isAssets(this.path)) {
         menu.action(Icons.DOWNLOAD, UIKeys.TEXTURES_DOWNLOAD, () -> this.picker.download(""));
      }

      if ("player".equals(this.path.source)) {
         menu.action(Icons.DOWNLOAD, UIKeys.TEXTURES_PLAYER_SKIN, this::promptPlayerSkin);
      }
   }

   private void promptPlayerSkin() {
      UIPromptOverlayPanel panel = new UIPromptOverlayPanel(
         UIKeys.TEXTURES_PLAYER_SKIN_TITLE, UIKeys.TEXTURES_PLAYER_SKIN_DESCRIPTION, nickname -> this.fetchPlayerSkin(nickname.trim(), false)
      );
      UIOverlay.addOverlay(this.getContext(), panel);
   }

   private void fetchPlayerSkin(String nickname, boolean refetch) {
      if (PlayerSkins.isNickname(nickname)) {
         Link link = new Link("player", nickname + ".png");
         if (refetch) {
            PlayerSkins.forget(nickname);
         }

         PlayerSkins.request(link, nickname, loaded -> {
            if (loaded) {
               this.picker.selectCurrent(link);
            } else if (this.getContext() != null) {
               this.getContext().notifyError(UIKeys.TEXTURES_PLAYER_SKIN_ERROR.format(nickname));
            }
         });
      }
   }

   public boolean handleKey(UIContext context) {
      if (context.isPressed(Keys.COPY)) {
         this.copyToClipboard(false);
         return !this.clipboard.isEmpty();
      } else if (context.isPressed(Keys.CUT)) {
         this.copyToClipboard(true);
         return !this.clipboard.isEmpty();
      } else if (context.isPressed(Keys.PASTE)) {
         return this.paste();
      } else if (context.isPressed(Keys.DELETE)) {
         this.confirmDelete(this.deletableSubjects());
         return true;
      } else if (context.isPressed(65) && Window.isCtrlPressed()) {
         this.grid.selectAll();
         return true;
      } else if (context.isPressed(68) && Window.isCtrlPressed()) {
         this.duplicate(this.subjects());
         return true;
      } else if (context.isPressed(291)) {
         List<Link> subjects = this.modifiableSubjects();
         if (subjects.size() == 1) {
            this.promptRename(subjects.get(0));
         }

         return true;
      } else if (context.isPressed(257)) {
         TextureEntry entry = this.getCurrentEntry();
         if (entry != null) {
            if (entry.folder()) {
               this.navigate(entry.link());
            } else {
               this.picker.selectCurrent(entry.link());
            }
         }

         this.typed = "";
         return true;
      } else {
         int perRow = this.grid.getLayout().getPerRow();
         if (context.isHeld(265)) {
            return this.moveCurrent(-perRow, Window.isShiftPressed());
         } else if (context.isHeld(264)) {
            return this.moveCurrent(perRow, Window.isShiftPressed());
         } else if (context.isHeld(263)) {
            return this.moveCurrent(-1, false);
         } else if (context.isHeld(262)) {
            return this.moveCurrent(1, false);
         } else if (context.isPressed(259)) {
            this.up();
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean moveCurrent(int delta, boolean end) {
      if (this.entries.isEmpty()) {
         return false;
      } else {
         int index = this.indexOf(this.getCurrent());
         int length = this.entries.size();
         index = index == -1 ? (delta > 0 ? 0 : length - 1) : index + delta;
         if (end) {
            index = delta > 0 ? length - 1 : 0;
         }

         index = (index % length + length) % length;
         this.pick(this.entries.get(index));
         this.typed = "";
         return true;
      }
   }

   private void pick(TextureEntry entry) {
      this.grid.selection.set(entry, null);
      this.show(entry);
      this.grid.scrollTo(this.indexOf(entry.link()));
   }

   public void show(TextureEntry entry) {
      if (entry.folder()) {
         this.info.set(entry.link());
      } else {
         this.picker.selectCurrent(entry.link());
      }
   }

   public boolean pickByTyping(char inputChar) {
      if (this.lastTyped.checkReset()) {
         this.typed = "";
      }

      this.typed = this.typed + Character.toString(inputChar);
      this.lastTyped.mark();

      for (TextureEntry entry : this.entries) {
         if (entry.name().startsWith(this.typed)) {
            this.pick(entry);
            return true;
         }
      }

      return true;
   }

   @Override
   public void render(UIContext context) {
      if (this.seenVersion != BBSResources.getAssetsVersion()) {
         this.refresh();
         this.tree.refresh();
      }

      if (this.text.isVisible() && !this.text.isFocused()) {
         this.hidePathEditor();
      }

      this.back.setEnabled(!this.path.source.isEmpty());
      int strip = BBSSettings.color(BBSSettings.chromeSurface(), -2013265920);
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)(this.area.y + 20), strip);
      if (this.crumbs.isVisible() || this.text.isVisible()) {
         context.batcher.box((float)this.crumbs.area.x, (float)this.crumbs.area.y, (float)this.crumbs.area.ex(), (float)this.crumbs.area.ey(), strip);
      }

      context.batcher.box((float)this.left.area.x, (float)this.left.area.y, (float)this.left.area.ex(), (float)this.left.area.ey(), strip);
      this.renderStatus(context, strip);
      super.render(context);
      if (!this.lastTyped.check() && this.lastTyped.enabled) {
         int x = this.grid.area.x + 6;
         int y = this.grid.area.y + 6;
         context.batcher.textCard(this.typed, (float)(x + 2), (float)(y + 2), -1, -2013265920 | BBSSettings.primaryColor.get(), 2.0F);
      }

      if (this.grid.drag.isActive()) {
         this.renderGhost(context);
      }
   }

   private void renderStatus(UIContext context, int strip) {
      Batcher2D batcher = context.batcher;
      FontRenderer font = batcher.getFont();
      int y = this.area.ey() - 16;
      int textY = y + (16 - font.getHeight()) / 2 + 1;
      int x = this.area.x + 6;
      batcher.box((float)this.area.x, (float)y, (float)this.area.ex(), (float)this.area.ey(), strip);
      int files = 0;

      for (TextureEntry entry : this.entries) {
         if (!entry.folder()) {
            files++;
         }
      }

      String count = UIKeys.TEXTURES_BROWSER_STATUS_FILES.format(String.valueOf(files)).get();
      batcher.text(count, (float)x, (float)textY, -7829368);
      x += font.getWidth(count) + 12;
      if (!this.grid.selection.isEmpty()) {
         batcher.text(UIKeys.TEXTURES_BROWSER_STATUS_SELECTED.format(String.valueOf(this.grid.selection.size())).get(), (float)x, (float)textY, -5592406);
      }

      if (!this.clipboard.isEmpty()) {
         IKey key = this.cut ? UIKeys.TEXTURES_BROWSER_STATUS_CUT : UIKeys.TEXTURES_BROWSER_STATUS_COPIED;
         String label = key.format(String.valueOf(this.clipboard.size())).get();
         batcher.textShadow(label, (float)(this.area.ex() - 16 - 6 - font.getWidth(label)), (float)textY, -1);
      }
   }

   private void renderGhost(UIContext context) {
      boolean copy = this.isCopyDrag();
      boolean landing = this.accepts(this.grid.drag.getTarget() instanceof Link folder ? folder : null, copy);
      int size = Math.min(this.grid.getCellSize(), 48);
      TextureEntry front = this.grid.drag.getItems().get(0);
      CellState plain = new CellState();
      this.grid.drag.renderGhost(context, size, size, landing, (ctx, x, y, w, h) -> TextureCellRenderer.render(ctx, front, x, y, w, h, plain));
      if (copy) {
         DragGhost.label(context, UIKeys.TEXTURES_BROWSER_COPYING.get(), context.mouseX, context.mouseY, size, landing);
      }
   }

   @Environment(EnvType.CLIENT)
   private interface Change {
      boolean undo(UITextureBrowser var1);

      boolean redo(UITextureBrowser var1);
   }

   @Environment(EnvType.CLIENT)
   private static class CombineChange implements UITextureBrowser.Change {
      private final List<Link> frames;
      private final Link folder;
      private final int frametime;
      private Link created;

      public CombineChange(List<Link> frames, Link folder, int frametime, Link created) {
         this.frames = frames;
         this.folder = folder;
         this.frametime = frametime;
         this.created = created;
      }

      @Override
      public boolean undo(UITextureBrowser browser) {
         if (this.created.equals(browser.getCurrent())) {
            browser.picker.selectCurrent(null);
         }

         return TextureFiles.delete(this.created);
      }

      @Override
      public boolean redo(UITextureBrowser browser) {
         Link again = TextureFiles.combine(this.frames, this.folder, StringUtils.fileName(this.created.path), this.frametime);
         if (again != null) {
            this.created = again;
         }

         return again != null;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class CopyChange implements UITextureBrowser.Change {
      private final Link source;
      private Link created;

      public CopyChange(Link source, Link created) {
         this.source = source;
         this.created = created;
      }

      @Override
      public boolean undo(UITextureBrowser browser) {
         if (this.created.equals(browser.getCurrent())) {
            browser.picker.selectCurrent(this.source);
         }

         return TextureFiles.delete(this.created);
      }

      @Override
      public boolean redo(UITextureBrowser browser) {
         Link again = TextureFiles.copyInto(this.source, TextureEntry.folderLink(this.created.parent()));
         if (again != null) {
            this.created = again;
         }

         return again != null;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class MoveChange implements UITextureBrowser.Change {
      private final Link from;
      private Link to;

      public MoveChange(Link from, Link to) {
         this.from = from;
         this.to = to;
      }

      @Override
      public boolean undo(UITextureBrowser browser) {
         Link back = TextureFiles.move(this.to, TextureEntry.folderLink(this.from.parent()));
         if (back != null && this.to.equals(browser.getCurrent())) {
            browser.picker.selectCurrent(back);
         }

         return back != null;
      }

      @Override
      public boolean redo(UITextureBrowser browser) {
         Link moved = TextureFiles.move(this.from, TextureEntry.folderLink(this.to.parent()));
         if (moved != null) {
            this.to = moved;
         }

         return moved != null;
      }
   }
}
