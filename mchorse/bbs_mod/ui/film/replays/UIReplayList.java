package mchorse.bbs_mod.ui.film.replays;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.Replays;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.structure.StructureCut;
import mchorse.bbs_mod.forms.structure.StructureManager;
import mchorse.bbs_mod.forms.structure.StructureSelection;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.math.IExpression;
import mchorse.bbs_mod.math.MathBuilder;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueForm;
import mchorse.bbs_mod.settings.values.core.ValueLink;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.context.UIContextMenu;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIConfirmOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIFolderOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UINumberOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.model_blocks.UIModelBlockEntityList;
import mchorse.bbs_mod.ui.textures.TextureFiles;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.presets.UICopyPasteController;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.categories.Category;
import mchorse.bbs_mod.utils.categories.CategoryPath;
import mchorse.bbs_mod.utils.categories.CategoryTree;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.presets.PresetManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import org.joml.Vector3d;

@Environment(EnvType.CLIENT)
public class UIReplayList extends UIList<ReplayListEntry> {
   private static String LAST_OFFSET = "0";
   public UIFilmPanel panel;
   private final Consumer<Form> formConsumer;
   private final UICopyPasteController presetController;
   private static final int INDENT = 10;
   private static final int PREVIEW = 40;
   private String contextFolderPath;
   private String pressedFolder;

   public UIReplayList(Consumer<List<Replay>> callback, Consumer<Form> formConsumer, UIFilmPanel panel) {
      super(
         entries -> callback.accept(replaysFromEntries(entries)),
         (a, b) -> a.kind == b.kind && (a.isReplay() ? a.replay == b.replay : a.folderPath.equals(b.folderPath))
      );
      this.formConsumer = formConsumer;
      this.panel = panel;
      this.presetController = new UICopyPasteController(PresetManager.REPLAYS, "_CopyReplay")
         .supplier(() -> this.hasReplaySelection() ? this.replaysToData() : null)
         .consumer((data, mouseX, mouseY) -> this.pasteReplay(data))
         .canCopy(this::hasReplaySelection)
         .canPaste(() -> this.panel != null && this.panel.getData() != null)
         .labels(UIKeys.SCENE_REPLAYS_CONTEXT_COPY, UIKeys.SCENE_REPLAYS_CONTEXT_PASTE);
      this.multi().sorting();
      this.emptyState(UIKeys.SCENE_REPLAYS_EMPTY, BBSSettings::deepSurface);
      this.context(
         menu -> {
            Film film = this.panel.getData();
            UIContext context = this.getContext();
            this.presetController.install(menu, context, context.mouseX, context.mouseY);
            menu.icon(MenuVerb.ADD, this::addReplay).label(UIKeys.SCENE_REPLAYS_CONTEXT_ADD);
            menu.icon(MenuVerb.REMOVE, this::removeReplay).label(UIKeys.SCENE_REPLAYS_CONTEXT_REMOVE).enabled(this.hasReplaySelection());
            String folder = this.contextFolderPath == null ? "" : this.contextFolderPath;
            if (film != null) {
               menu.action(Icons.FOLDER, UIKeys.SCENE_REPLAYS_CONTEXT_ADD_CATEGORY, () -> this.openAddCategoryOverlay(folder));
            }

            if (film != null && this.contextFolderPath != null) {
               boolean enabled = this.isCategoryEnabled(folder);
               menu.action(Icons.EDIT, UIKeys.SCENE_REPLAYS_CONTEXT_EDIT_CATEGORY, () -> this.openCategoryEditMenu(folder));
               menu.action(
                  enabled ? Icons.INVISIBLE : Icons.VISIBLE,
                  enabled ? UIKeys.SCENE_REPLAYS_CONTEXT_DISABLE_CATEGORY : UIKeys.SCENE_REPLAYS_CONTEXT_ENABLE_CATEGORY,
                  () -> this.setCategoryEnabled(folder, !enabled)
               );
               menu.action(Icons.TRASH, UIKeys.SCENE_REPLAYS_CONTEXT_REMOVE_CATEGORY, () -> this.removeReplayCategory(folder));
            }

            if (film != null && StructureSelection.isReady()) {
               menu.action(Icons.BLOCK, UIKeys.STRUCTURE_CUT_TITLE, this::cutSelectionIntoReplay);
            }

            if (film != null) {
               int duration = film.camera.calculateDuration();
               if (duration > 0) {
                  menu.action(Icons.PLAY, UIKeys.SCENE_REPLAYS_CONTEXT_FROM_CAMERA, () -> this.fromCamera(duration));
               }
            }

            menu.action(Icons.BLOCK, UIKeys.SCENE_REPLAYS_CONTEXT_FROM_MODEL_BLOCK, this::fromModelBlock);
            if (this.hasReplaySelection()) {
               boolean shift = Window.isShiftPressed();
               MapType data = Window.getClipboardMap("_CopyKeyframes");
               if (film != null) {
                  menu.action(Icons.SHIFT_TO, UIKeys.SCENE_REPLAYS_CONTEXT_MOVE_TO_CATEGORY, this::openMoveToCategoryContextMenu);
               }

               menu.action(Icons.ALL_DIRECTIONS, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS, this::processReplays);
               menu.action(Icons.TIME, UIKeys.SCENE_REPLAYS_CONTEXT_OFFSET_TIME, this::offsetTimeReplays);
               if (this.getSelectedReplays().size() > 1) {
                  menu.action(Icons.MATERIAL, UIKeys.SCENE_REPLAYS_CONTEXT_RANDOM_TEXTURES, this::openRandomTexturesOverlay);
               }

               if (data != null) {
                  menu.action(Icons.PASTE, UIKeys.SCENE_REPLAYS_CONTEXT_PASTE_KEYFRAMES, () -> this.pasteToReplays(data));
               }

               menu.action(
                  Icons.DUPE,
                  UIKeys.SCENE_REPLAYS_CONTEXT_DUPE,
                  () -> {
                     if (!Window.isShiftPressed() && !shift) {
                        UINumberOverlayPanel numberPanel = new UINumberOverlayPanel(
                           UIKeys.SCENE_REPLAYS_CONTEXT_DUPE, UIKeys.SCENE_REPLAYS_CONTEXT_DUPE_DESCRIPTION, n -> {
                              for (int i = 0; (double)i < n; i++) {
                                 this.dupeReplay();
                              }
                           }
                        );
                        numberPanel.value.limit(1.0).integer();
                        numberPanel.value.setValue(1.0);
                        UIOverlay.addOverlay(this.getContext(), numberPanel);
                     } else {
                        this.dupeReplay();
                     }
                  }
               );
            }
         }
      );
      this.keys()
         .register(Keys.DELETE, this::removeReplay)
         .inside()
         .label(UIKeys.SCENE_REPLAYS_CONTEXT_REMOVE)
         .active(this::hasReplaySelection)
         .category(UIKeys.FILM_REPLAY_TITLE);
      this.keys()
         .register(Keys.COPY, this::copyReplay)
         .inside()
         .label(UIKeys.SCENE_REPLAYS_CONTEXT_COPY)
         .active(this::hasReplaySelection)
         .category(UIKeys.FILM_REPLAY_TITLE);
      this.keys().register(Keys.PASTE, () -> {
         MapType data = Window.getClipboardMap("_CopyReplay");
         if (data != null) {
            this.pasteReplay(data);
         }
      }).inside().label(UIKeys.SCENE_REPLAYS_CONTEXT_PASTE).active(() -> this.panel != null && this.panel.getData() != null).category(UIKeys.FILM_REPLAY_TITLE);
      this.keys()
         .register(Keys.REPLAYS_DUPE, this::dupeReplay)
         .inside()
         .label(UIKeys.SCENE_REPLAYS_CONTEXT_DUPE)
         .active(this::hasReplaySelection)
         .category(UIKeys.FILM_REPLAY_TITLE);
      this.keys().register(Keys.REPLAYS_SELECT_ALL, this::selectAllReplays).inside().category(UIKeys.FILM_REPLAY_TITLE);
      this.keys().register(Keys.FORMS_EDIT, () -> {
         Replay r = this.getSelectedReplayFirst();
         if (r != null) {
            this.openFormEditor(r.form, true, null);
         }
      }).inside().category(UIKeys.FILM_REPLAY_TITLE);
   }

   @Override
   protected boolean clearsOnEmpty() {
      return true;
   }

   @Override
   public void selectAll() {
      this.selectAllReplays();
   }

   private void selectAllReplays() {
      if (this.multi) {
         List<ReplayListEntry> replays = new ArrayList<>();

         for (ReplayListEntry e : this.list) {
            if (e.isReplay()) {
               replays.add(e);
            }
         }

         this.selection.setAll(replays);
         this.fireSelectionCallback();
      }
   }

   @Override
   public UIContextMenu createContextMenu(UIContext context) {
      this.contextFolderPath = null;
      int idx = this.getIndexAtCursor(context);
      if (this.exists(idx)) {
         ReplayListEntry e = this.list.get(idx);
         if (e.isFolder() && !e.folderPath.isEmpty()) {
            this.contextFolderPath = e.folderPath;
         }
      }

      UIContextMenu var7;
      try {
         var7 = super.createContextMenu(context);
      } finally {
         this.contextFolderPath = null;
      }

      return var7;
   }

   private void removeReplayCategory(String path) {
      Film film = this.panel.getData();
      if (film != null && !path.isEmpty()) {
         String parent = CategoryPath.parent(path);

         for (Replay replay : film.replays.getList()) {
            String category = Replay.normalizeCategory(replay.category.get());
            if (CategoryPath.isInside(category, path)) {
               replay.category.set(CategoryPath.reparent(category, path, parent));
            }
         }

         film.replayCategories.removeRecord(path);
         film.replayCategories.renameSubtree(path, parent);
         this.refreshReplayList();
         this.updateFilmEditor();
      }
   }

   private static List<Replay> replaysFromEntries(List<ReplayListEntry> entries) {
      List<Replay> out = new ArrayList<>();

      for (ReplayListEntry e : entries) {
         if (e.isReplay()) {
            out.add(e.replay);
         }
      }

      return out;
   }

   public void scrollToReplay(Replay replay) {
      if (replay != null) {
         this.expandTo(Replay.normalizeCategory(replay.category.get()));
         this.refreshReplayList();

         for (int i = 0; i < this.list.size(); i++) {
            ReplayListEntry e = this.list.get(i);
            if (e.isReplay() && e.replay == replay) {
               this.pick(i);
               this.scroll.setScroll((double)(i * this.scroll.scrollItemSize));
               return;
            }
         }
      }
   }

   public List<Replay> getSelectedReplays() {
      return replaysFromEntries(this.selection.getItems());
   }

   public Replay getSelectedReplayFirst() {
      List<Replay> replays = this.getSelectedReplays();
      return replays.isEmpty() ? null : replays.get(0);
   }

   public boolean hasReplaySelection() {
      return this.getSelectedReplayFirst() != null;
   }

   private List<Replay> getSelectedReplaysInViewOrder() {
      List<Replay> out = new ArrayList<>();

      for (ReplayListEntry e : this.list) {
         if (e.isReplay() && this.selection.contains(e)) {
            out.add(e.replay);
         }
      }

      return out;
   }

   public void refreshReplayList() {
      Film film = this.panel.getData();
      if (film == null) {
         this.clear();
      } else {
         List<Replay> all = film.replays.getList();
         List<ReplayListEntry> entries = new ArrayList<>();
         this.addFolderRows(entries, film, all, CategoryTree.byParent(this.collectCategoryPaths(film)), "", 0, 0, 0);
         List<ReplayListEntry> keep = new ArrayList<>();

         for (ReplayListEntry picked : this.selection.getItems()) {
            int index = this.selection.indexOf(entries, picked);
            if (index != -1) {
               keep.add(entries.get(index));
            }
         }

         this.setList(entries);
         this.selection.setAll(keep);
      }
   }

   private void addFolderRows(
      List<ReplayListEntry> entries, Film film, List<Replay> all, Map<String, List<String>> children, String parent, int depth, int lines, int color
   ) {
      List<String> folders = children.getOrDefault(parent, Collections.emptyList());
      List<Replay> replays = this.replaysIn(all, parent);

      for (int i = 0; i < folders.size(); i++) {
         String path = folders.get(i);
         boolean last = i == folders.size() - 1 && replays.isEmpty();
         Category category = film.replayCategories.getByPath(path);
         int stripe = category != null && category.color.get() != 0 ? category.color.get() : color;
         entries.add(ReplayListEntry.folder(path, depth, lines, last, this.countReplays(path), stripe));
         if (film.replayCategories.isExpanded(path)) {
            this.addFolderRows(entries, film, all, children, path, depth + 1, childGuideLines(lines, depth, last), stripe);
         }
      }

      for (int ix = 0; ix < replays.size(); ix++) {
         entries.add(ReplayListEntry.replay(replays.get(ix), depth, lines, ix == replays.size() - 1, color));
      }
   }

   private List<Replay> replaysIn(List<Replay> all, String path) {
      List<Replay> replays = new ArrayList<>();

      for (Replay replay : all) {
         if (path.equals(Replay.normalizeCategory(replay.category.get()))) {
            replays.add(replay);
         }
      }

      return replays;
   }

   private List<String> collectCategoryPaths(Film film) {
      List<String> used = new ArrayList<>();

      for (Replay replay : film.replays.getList()) {
         used.add(replay.category.get());
      }

      return CategoryTree.paths(film.replayCategories, used);
   }

   private void expandTo(String path) {
      Film film = this.panel.getData();
      if (film != null) {
         for (String walk = path; !walk.isEmpty(); walk = CategoryPath.parent(walk)) {
            film.replayCategories.setExpanded(walk, true);
         }
      }
   }

   private void expandSubtree(String path) {
      Film film = this.panel.getData();
      if (film != null) {
         this.expandTo(path);

         for (String other : this.collectCategoryPaths(film)) {
            if (CategoryPath.isInside(other, path)) {
               film.replayCategories.setExpanded(other, true);
            }
         }
      }
   }

   private void selectCategory(String path) {
      this.expandSubtree(path);
      this.refreshReplayList();
      List<ReplayListEntry> picked = new ArrayList<>();

      for (ReplayListEntry entry : this.list) {
         if (entry.isReplay() && CategoryPath.isInside(Replay.normalizeCategory(entry.replay.category.get()), path)) {
            picked.add(entry);
         }
      }

      this.selection.setAll(picked);
   }

   private int countReplays(String path) {
      Film film = this.panel.getData();
      if (film == null) {
         return 0;
      } else {
         int count = 0;

         for (Replay replay : film.replays.getList()) {
            if (CategoryPath.isInside(Replay.normalizeCategory(replay.category.get()), path)) {
               count++;
            }
         }

         return count;
      }
   }

   private boolean isCategoryEnabled(String path) {
      Film film = this.panel.getData();
      if (film == null) {
         return false;
      } else {
         for (Replay replay : film.replays.getList()) {
            if (replay.enabled.get() && CategoryPath.isInside(Replay.normalizeCategory(replay.category.get()), path)) {
               return true;
            }
         }

         return false;
      }
   }

   private void setCategoryEnabled(String path, boolean enabled) {
      Film film = this.panel.getData();
      if (film != null) {
         for (Replay replay : film.replays.getList()) {
            if (CategoryPath.isInside(Replay.normalizeCategory(replay.category.get()), path)) {
               replay.enabled.set(Boolean.valueOf(enabled));
            }
         }

         this.updateFilmEditor();
      }
   }

   private void assignReplayCategoryValue(Replay replay, String rawCategory) {
      String path = Replay.normalizeCategory(rawCategory);
      Film film = this.panel.getData();
      replay.category.set(path);
      if (!path.isEmpty() && film != null) {
         film.replayCategories.ensure(path);
         this.expandTo(path);
      }
   }

   private void openAddCategoryOverlay(String parent) {
      this.openCategoryNameOverlay(UIKeys.SCENE_REPLAYS_ADD_CATEGORY_TITLE, UIKeys.SCENE_REPLAYS_ADD_CATEGORY_DESCRIPTION, "", name -> {
         Film film = this.panel.getData();
         String path = CategoryPath.join(parent, name);
         if (film != null && !path.isEmpty()) {
            film.replayCategories.ensure(path);
            this.expandTo(path);
            this.refreshReplayList();
            this.updateFilmEditor();
         }
      });
   }

   private void openCategoryEditMenu(String path) {
      Film film = this.panel.getData();
      UIContext context = this.getContext();
      if (film != null && context != null) {
         Category category = film.replayCategories.getByPath(path);
         context.replaceContextMenu(new UIReplayCategoryContextMenu(this, path, category == null ? 0 : category.color.get()));
      }
   }

   String applyCategoryEdit(String path, String name, int color) {
      Film film = this.panel.getData();
      if (film == null) {
         return path;
      } else {
         String renamed = CategoryPath.join(CategoryPath.parent(path), name);
         if (renamed.isEmpty() || this.collectCategoryPaths(film).contains(renamed)) {
            renamed = path;
         }

         if (!renamed.equals(path)) {
            for (Replay replay : film.replays.getList()) {
               String category = Replay.normalizeCategory(replay.category.get());
               if (CategoryPath.isInside(category, path)) {
                  replay.category.set(CategoryPath.reparent(category, path, renamed));
               }
            }

            film.replayCategories.renameSubtree(path, renamed);
         }

         film.replayCategories.ensure(renamed).color.set(Integer.valueOf(color));
         this.expandTo(renamed);
         this.refreshReplayList();
         this.updateFilmEditor();
         return renamed;
      }
   }

   private void openCategoryNameOverlay(IKey title, IKey description, String initial, Consumer<String> consumer) {
      UITextbox box = new UITextbox(1000, text -> {
      });
      box.setText(initial);
      box.placeholder(UIKeys.SCENE_REPLAYS_ADD_CATEGORY_PLACEHOLDER);
      UIConfirmOverlayPanel panel = new UIConfirmOverlayPanel(title, description, ok -> {
         if (ok) {
            consumer.accept(box.getText());
         }
      });
      box.relative(panel.confirm).y(-1.0F, -5).w(1.0F).h(20);
      panel.confirm.w(1.0F, -10);
      panel.content.add(box);
      UIOverlay.addOverlay(this.getContext(), panel);
   }

   private void openMoveToCategoryContextMenu() {
      Film film = this.panel.getData();
      if (film != null) {
         List<Replay> selected = new ArrayList<>(this.getSelectedReplays());
         if (!selected.isEmpty()) {
            UIContext context = this.getContext();
            if (context != null) {
               context.replaceContextMenu(
                  add -> {
                     add.action(Icons.ARROW_DOWN, UIKeys.SCENE_REPLAYS_CATEGORY_NONE, () -> this.applyReplayCategory(selected, ""));
                     add.action(
                        Icons.ADD,
                        UIKeys.SCENE_REPLAYS_CATEGORY_NEW,
                        () -> this.openCategoryNameOverlay(
                              UIKeys.SCENE_REPLAYS_ADD_CATEGORY_TITLE,
                              UIKeys.SCENE_REPLAYS_ADD_CATEGORY_DESCRIPTION,
                              "",
                              name -> this.applyReplayCategory(selected, name)
                           )
                     );

                     for (String path : this.collectCategoryPaths(film)) {
                        add.action(Icons.FOLDER, IKey.raw(path), () -> this.applyReplayCategory(selected, path));
                     }
                  }
               );
            }
         }
      }
   }

   private void applyReplayCategory(List<Replay> selected, String rawCategory) {
      for (Replay replay : selected) {
         this.assignReplayCategoryValue(replay, rawCategory);
      }

      this.refreshReplayList();
      this.fireSelectionCallback();
      this.updateFilmEditor();
   }

   private void fireSelectionCallback() {
      if (this.callback != null && !this.selection.isEmpty()) {
         this.callback.accept(this.getCurrent());
      }
   }

   @Override
   public boolean isSelected() {
      return this.hasReplaySelection();
   }

   @Override
   protected boolean sortElements() {
      return false;
   }

   protected int indent(ReplayListEntry element) {
      return element.depth * 10;
   }

   @Override
   protected int indentStep() {
      return 10;
   }

   protected Boolean branch(ReplayListEntry element) {
      Film film = this.panel.getData();
      return element.isFolder() && film != null ? film.replayCategories.isExpanded(element.folderPath) : null;
   }

   protected void toggle(ReplayListEntry element) {
      Film film = this.panel.getData();
      if (element.isFolder() && film != null) {
         film.replayCategories.setExpanded(element.folderPath, !film.replayCategories.isExpanded(element.folderPath));
         this.refreshReplayList();
      }
   }

   private boolean pressFolder(ReplayListEntry entry, int index, UIContext context) {
      this.pressedFolder = null;
      if (this.hitsArrow(entry, this.contentX(context))) {
         this.toggle(entry);
      } else if (Window.isCtrlPressed()) {
         this.selectCategory(entry.folderPath);
      } else {
         this.pressedFolder = entry.folderPath;
         this.startDragging(entry, context);
      }

      this.cursor = index;
      this.fireSelectionCallback();
      this.update();
      return true;
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      String pressed = this.pressedFolder;
      this.pressedFolder = null;
      if (pressed != null && !this.drag.isActive() && this.area.isInside(context)) {
         int index = this.indexAt(this.contentX(context), this.contentY(context));
         List<ReplayListEntry> visible = this.visible();
         if (index >= 0 && index < visible.size()) {
            ReplayListEntry entry = visible.get(index);
            if (entry.isFolder() && entry.folderPath.equals(pressed)) {
               this.toggle(entry);
               this.update();
            }
         }
      }

      return super.subMouseReleased(context);
   }

   @Override
   protected boolean pressItem(int index, UIContext context) {
      ReplayListEntry entry = this.visible().get(index);
      return entry.isFolder() ? this.pressFolder(entry, index, context) : super.pressItem(index, context);
   }

   private void startDragging(ReplayListEntry entry, UIContext context) {
      List<ReplayListEntry> payload = this.dragPayload(entry);
      if (payload != null && !payload.isEmpty()) {
         this.drag.start(payload, context.mouseX, context.mouseY);
      }
   }

   protected List<ReplayListEntry> dragPayload(ReplayListEntry item) {
      if (!item.isFolder()) {
         return super.dragPayload(item);
      } else {
         return this.sorting && !this.isFiltering() && !item.folderPath.isEmpty() ? Collections.singletonList(item) : null;
      }
   }

   protected boolean acceptsDrop(ReplayListEntry element) {
      if (!element.isFolder()) {
         return false;
      } else {
         List<ReplayListEntry> dragged = this.drag.getItems();
         return dragged.isEmpty() || !dragged.get(0).isFolder() || !CategoryPath.isInside(element.folderPath, dragged.get(0).folderPath);
      }
   }

   protected int dropInset(ReplayListEntry element) {
      return 4 + this.indent(element);
   }

   @Override
   protected void onDrop(Object target, List<ReplayListEntry> items) {
      ReplayListEntry dragged = items.isEmpty() ? null : items.get(0);
      if (target instanceof ReplayListEntry folder && folder.isFolder() && dragged != null) {
         if (dragged.isFolder()) {
            this.moveCategory(dragged.folderPath, folder.folderPath, "");
         } else {
            this.applyReplayCategory(this.draggedReplays(items), folder.folderPath);
         }

         return;
      }
   }

   @Override
   protected void reorder(List<ReplayListEntry> items, int insertion) {
      ReplayListEntry dragged = items.isEmpty() ? null : items.get(0);
      if (dragged != null) {
         if (dragged.isFolder()) {
            this.moveCategoryToSlot(dragged.folderPath, insertion);
         } else {
            List<Replay> moving = this.draggedReplays(items);
            int slot = insertion;

            for (Replay replay : moving) {
               this.moveReplayToSlot(replay, slot);
               int row = this.rowOfReplay(replay);
               slot = row == -1 ? slot : row + 1;
            }

            this.selectReplays(moving);
         }
      }
   }

   private List<Replay> draggedReplays(List<ReplayListEntry> items) {
      return replaysFromEntries(this.inViewOrder(items));
   }

   private int rowOfReplay(Replay replay) {
      for (int i = 0; i < this.list.size(); i++) {
         ReplayListEntry entry = this.list.get(i);
         if (entry.isReplay() && entry.replay == replay) {
            return i;
         }
      }

      return -1;
   }

   private void selectReplays(List<Replay> replays) {
      List<ReplayListEntry> picked = new ArrayList<>();

      for (ReplayListEntry entry : this.list) {
         if (entry.isReplay() && CollectionUtils.getIndex(replays, entry.replay) != -1) {
            picked.add(entry);
         }
      }

      this.selection.setAll(picked);
      this.fireSelectionCallback();
   }

   private void moveCategoryToSlot(String path, int insertion) {
      String parent = "";
      String before = "";
      if (insertion >= 0 && insertion < this.list.size()) {
         ReplayListEntry at = this.list.get(insertion);
         if (at.isFolder()) {
            if (at.folderPath.equals(path)) {
               return;
            }

            parent = CategoryPath.parent(at.folderPath);
            before = at.folderPath;
         } else {
            parent = Replay.normalizeCategory(at.replay.category.get());
         }
      }

      this.moveCategory(path, parent, before);
   }

   private void moveCategory(String path, String parent, String before) {
      Film film = this.panel.getData();
      if (film != null && !path.isEmpty() && !CategoryPath.isInside(parent, path)) {
         String moved = CategoryPath.join(parent, CategoryPath.name(path));
         if (!moved.equals(path)) {
            if (this.collectCategoryPaths(film).contains(moved)) {
               return;
            }

            for (Replay replay : film.replays.getList()) {
               String category = Replay.normalizeCategory(replay.category.get());
               if (CategoryPath.isInside(category, path)) {
                  replay.category.set(CategoryPath.reparent(category, path, moved));
               }
            }

            film.replayCategories.renameSubtree(path, moved);
         }

         film.replayCategories.moveBefore(moved, before.equals(path) ? "" : before);
         this.expandTo(moved);
         this.refreshReplayList();
         this.updateFilmEditor();
      }
   }

   private String slotCategory(int insertion) {
      if (insertion >= this.list.size()) {
         return "";
      } else {
         ReplayListEntry at = this.list.get(insertion);
         if (at.isReplay()) {
            return Replay.normalizeCategory(at.replay.category.get());
         } else {
            ReplayListEntry above = insertion > 0 ? this.list.get(insertion - 1) : null;
            if (above == null) {
               return "";
            } else {
               return above.isReplay() ? Replay.normalizeCategory(above.replay.category.get()) : above.folderPath;
            }
         }
      }
   }

   private void moveReplayToSlot(Replay moved, int insertion) {
      Film data = this.panel.getData();
      if (data != null) {
         String category = this.slotCategory(insertion);
         Replay above = this.neighbourInCategory(insertion - 1, -1, category, moved);
         Replay below = this.neighbourInCategory(insertion, 1, category, moved);
         Replays replays = data.replays;
         data.preNotify(1);
         this.assignReplayCategoryValue(moved, category);
         replays.remove(moved);
         List<Replay> all = replays.getList();
         int target = all.size();
         if (above != null) {
            target = all.indexOf(above) + 1;
         } else if (below != null) {
            target = all.indexOf(below);
         }

         replays.add(MathUtils.clamp(target, 0, all.size()), moved);
         data.postNotify(1);
         this.refreshReplayList();
         this.updateFilmEditor();

         for (int i = 0; i < this.list.size(); i++) {
            ReplayListEntry e = this.list.get(i);
            if (e.isReplay() && e.replay == moved) {
               this.pick(i);
               break;
            }
         }
      }
   }

   private Replay neighbourInCategory(int from, int step, String category, Replay skip) {
      int i = from;

      while (i >= 0 && i < this.list.size()) {
         ReplayListEntry entry = this.list.get(i);
         if (entry.isReplay() && entry.replay != skip && Replay.normalizeCategory(entry.replay.category.get()).equals(category)) {
            return entry.replay;
         }

         i += step;
      }

      return null;
   }

   private void pasteToReplays(MapType data) {
      List<Replay> selectedReplays = this.getSelectedReplays();
      if (data != null) {
         Map<String, UIKeyframes.PastedKeyframes> parsedKeyframes = UIKeyframes.parseKeyframes(data);
         if (!parsedKeyframes.isEmpty()) {
            UINumberOverlayPanel offsetPanel = new UINumberOverlayPanel(
               UIKeys.SCENE_REPLAYS_CONTEXT_PASTE_KEYFRAMES_TITLE, UIKeys.SCENE_REPLAYS_CONTEXT_PASTE_KEYFRAMES_DESCRIPTION, n -> {
                  UIContext context = this.getContext();
                  float tick = this.panel.getKeyframeCursor(context == null ? 0.0F : context.getTransition());

                  for (Replay replay : selectedReplays) {
                     int randomOffset = (int)((double)n.intValue() * Math.random());

                     for (Entry<String, UIKeyframes.PastedKeyframes> entry : parsedKeyframes.entrySet()) {
                        String id = entry.getKey();
                        UIKeyframes.PastedKeyframes pastedKeyframes = entry.getValue();
                        KeyframeChannel channel = (KeyframeChannel)replay.keyframes.get(id);
                        if (channel == null || channel.getFactory() != pastedKeyframes.factory) {
                           channel = replay.properties.getOrCreate(replay.form.get(), id);
                        }

                        if (channel != null) {
                           float min = 2.1474836E9F;

                           for (Keyframe kf : pastedKeyframes.keyframes) {
                              min = Math.min(kf.getTick(), min);
                           }

                           for (Keyframe kf : pastedKeyframes.keyframes) {
                              float finalTick = tick + (kf.getTick() - min) + (float)randomOffset;
                              int idx = channel.insert(finalTick, kf.getValue());
                              Keyframe inserted = channel.get(idx);
                              inserted.copy(kf);
                              inserted.setTick(finalTick);
                           }

                           channel.sort();
                        }
                     }
                  }
               }
            );
            UIOverlay.addOverlay(this.getContext(), offsetPanel);
         }
      }
   }

   private void openRandomTexturesOverlay() {
      List<Replay> selected = new ArrayList<>(this.getSelectedReplays());
      if (selected.size() >= 2) {
         UIFolderOverlayPanel panel = new UIFolderOverlayPanel(
               UIKeys.SCENE_REPLAYS_RANDOM_TEXTURES_TITLE,
               UIKeys.SCENE_REPLAYS_RANDOM_TEXTURES_DESCRIPTION,
               folder -> this.applyRandomTextures(folder, selected, this.getContext())
            )
            .confirmLabel(UIKeys.SCENE_REPLAYS_RANDOM_TEXTURES_APPLY);
         UIOverlay.addOverlay(this.getContext(), panel, 320, 0.8F);
      }
   }

   private void applyRandomTextures(Link folder, List<Replay> replays, UIContext context) {
      if (folder != null && !folder.source.isEmpty()) {
         List<Link> textures = this.collectTextures(folder);
         if (textures.isEmpty()) {
            context.notifyError(UIKeys.SCENE_REPLAYS_RANDOM_TEXTURES_ERROR);
         } else {
            int applied = 0;
            Random random = new Random();

            for (Replay replay : replays) {
               Form form = replay.form.get();
               if (form != null) {
                  Form copy = FormUtils.copy(form);
                  BaseValue property = FormUtils.getProperty(copy, "texture");
                  if (property instanceof ValueLink valueLink) {
                     valueLink.set(textures.get(random.nextInt(textures.size())));
                     replay.form.set(copy);
                     applied++;
                  }
               }
            }

            if (applied == 0) {
               context.notifyError(UIKeys.SCENE_REPLAYS_RANDOM_TEXTURES_ERROR);
            } else {
               this.updateFilmEditor();
            }
         }
      } else {
         context.notifyError(UIKeys.SCENE_REPLAYS_RANDOM_TEXTURES_ERROR);
      }
   }

   private List<Link> collectTextures(Link folder) {
      List<Link> textures = new ArrayList<>();

      for (Link link : BBSMod.getProvider().getLinksFromPath(folder, false)) {
         if (!link.path.endsWith("/") && TextureFiles.isTexture(link)) {
            textures.add(link);
         }
      }

      return textures;
   }

   private void processReplays() {
      Replay first = this.getSelectedReplayFirst();
      if (first != null) {
         UIOverlay.addOverlay(this.getContext(), new UIProcessReplaysPanel(this.panel, this.getSelectedReplaysInViewOrder()), 320, 320);
      }
   }

   private void offsetTimeReplays() {
      Replay first = this.getSelectedReplayFirst();
      if (first != null) {
         UITextbox tick = new UITextbox(t -> LAST_OFFSET = t);
         UIConfirmOverlayPanel panel = new UIConfirmOverlayPanel(
            UIKeys.SCENE_REPLAYS_CONTEXT_OFFSET_TIME_TITLE, UIKeys.SCENE_REPLAYS_CONTEXT_OFFSET_TIME_DESCRIPTION, b -> {
               if (b) {
                  MathBuilder builder = new MathBuilder();
                  int min = Integer.MAX_VALUE;
                  builder.register("i");
                  builder.register("o");
                  IExpression parse = null;

                  try {
                     parse = builder.parse(tick.getText());
                  } catch (Exception var13) {
                  }

                  Film film = this.panel.getData();
                  List<Replay> selected = this.getSelectedReplaysInViewOrder();
                  List<Replay> all = film.replays.getList();

                  for (Replay replay : selected) {
                     int index = CollectionUtils.getIndex(all, replay);
                     if (index >= 0) {
                        min = Math.min(min, index);
                     }
                  }

                  if (min == Integer.MAX_VALUE) {
                     return;
                  }

                  for (Replay replayx : selected) {
                     int index = CollectionUtils.getIndex(all, replayx);
                     if (index >= 0) {
                        builder.variables.get("i").set((double)index);
                        builder.variables.get("o").set((double)(index - min));
                        float tickv = parse == null ? 0.0F : (float)parse.doubleValue();
                        BaseValue.edit(replayx, r -> r.shift(tickv));
                     }
                  }
               }
            }
         );
         tick.setText(LAST_OFFSET);
         tick.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_OFFSET_TIME_EXPRESSION_TOOLTIP);
         tick.relative(panel.confirm).y(-1.0F, -5).w(1.0F).h(20);
         panel.confirm.w(1.0F, -10);
         panel.content.add(tick);
         UIOverlay.addOverlay(this.getContext(), panel);
      }
   }

   public void copyReplay() {
      Window.setClipboard(this.replaysToData(), "_CopyReplay");
   }

   private MapType replaysToData() {
      MapType replays = new MapType();
      ListType replayList = new ListType();
      replays.put("replays", replayList);

      for (Replay replay : this.getSelectedReplays()) {
         replayList.add(replay.toData());
      }

      return replays;
   }

   public void openReplayPresets() {
      UIContext context = this.getContext();
      if (context != null) {
         this.presetController.openPresets(context, context.mouseX, context.mouseY);
      }
   }

   public void pasteReplay(MapType data) {
      Film film = this.panel.getData();
      ListType replays = data.getList("replays");
      Replay last = null;

      for (BaseType replayType : replays) {
         Replay replay = film.replays.addReplay();
         BaseValue.edit(replay, r -> r.fromData(replayType));
         this.assignReplayCategoryValue(replay, replay.category.get());
         last = replay;
      }

      if (last != null) {
         this.showNewReplay(last);
      }
   }

   public void openFormEditor(ValueForm form, boolean editing, Consumer<Form> consumer) {
      UIElement target = this.panel;
      if (this.getRoot() != null) {
         target = this.getParentContainer();
      }

      UIFormPalette palette = UIFormPalette.open(target, editing, form.get(), f -> {
         for (Replay replay : this.getSelectedReplays()) {
            replay.form.set(FormUtils.copy(f));
         }

         this.updateFilmEditor();
         if (consumer != null) {
            consumer.accept(f);
         } else if (this.formConsumer != null) {
            this.formConsumer.accept(f);
         }
      });
      palette.updatable();
   }

   public void addReplay() {
      class_1937 world = class_310.method_1551().field_1687;
      Camera camera = this.panel.getCamera();
      class_3965 blockHitResult = RayTracing.rayTrace(world, camera, 64.0);
      class_243 p = blockHitResult.method_17784();
      Vector3d position = new Vector3d(p.field_1352, p.field_1351, p.field_1350);
      if (blockHitResult.method_17783() == class_240.field_1333) {
         position.set(camera.getLookDirection()).mul(5.0).add(camera.position);
      }

      this.addReplay(position, camera.rotation.x, camera.rotation.y + (float) Math.PI);
   }

   private void fromCamera(int duration) {
      Replay replay = ReplayFactory.fromCamera(this.panel.getData(), duration);
      this.showNewReplay(replay);
      this.openFormEditor(replay.form, false, null);
   }

   private void fromModelBlock() {
      UIModelBlockEntityList list = new UIModelBlockEntityList(null);
      UISearchList<ModelBlockEntity> search = new UISearchList<>(list);
      UIConfirmOverlayPanel panel = new UIConfirmOverlayPanel(
         UIKeys.SCENE_REPLAYS_CONTEXT_FROM_MODEL_BLOCK_TITLE, UIKeys.SCENE_REPLAYS_CONTEXT_FROM_MODEL_BLOCK_DESCRIPTION, b -> {
            ModelBlockEntity modelBlock = b ? list.getCurrentFirst() : null;
            if (modelBlock != null) {
               this.fromModelBlock(modelBlock);
            }
         }
      );
      list.setBlocks(BBSRendering.capturedModelBlocks);
      list.background();
      search.label(UIKeys.GENERAL_SEARCH);
      search.relative(panel.confirm).y(-5).w(1.0F).h(160).anchor(0.0F, 1.0F);
      panel.confirm.w(1.0F, -10);
      panel.content.add(search);
      UIOverlay.addOverlay(this.getContext(), panel, 240, 300);
   }

   private void fromModelBlock(ModelBlockEntity modelBlock) {
      this.showNewReplay(ReplayFactory.fromModelBlock(this.panel.getData(), modelBlock));
   }

   private void cutSelectionIntoReplay() {
      Film film = this.panel.getData();
      if (film != null && StructureSelection.isReady()) {
         String path = StructureCut.nextPath(film.getId());
         String id = StructureManager.assetId(path);
         class_2338 min = StructureSelection.getMin();
         class_2338 max = StructureSelection.getMax();
         class_2382 size = StructureSelection.getSize();
         IKey message = UIKeys.STRUCTURE_CUT_CONFIRM.format(String.valueOf(StructureSelection.getVolume()), id);
         UIOverlay.addOverlay(this.getContext(), new UIConfirmOverlayPanel(UIKeys.STRUCTURE_CUT_TITLE, message, confirmed -> {
            if (confirmed) {
               StructureCut.request(path, min, max, ok -> {
                  if (ok) {
                     this.addStructureReplay(id, min, size);
                  }
               });
            }
         }), 300, 140);
      }
   }

   private void addStructureReplay(String id, class_2338 min, class_2382 size) {
      Film film = this.panel.getData();
      if (film != null) {
         this.showNewReplay(ReplayFactory.fromStructure(film, id, min, size));
      }
   }

   public void addReplay(Vector3d position, float pitch, float yaw) {
      Film film = this.panel.getData();
      if (film != null) {
         Replay replay = ReplayFactory.atPosition(film, position, pitch, yaw);
         this.showNewReplay(replay);
         this.openFormEditor(replay.form, false, null);
      }
   }

   private void showNewReplay(Replay replay) {
      this.refreshReplayList();
      this.update();
      this.panel.replayEditor.setReplay(replay);
      this.scrollToReplay(replay);
      this.updateFilmEditor();
   }

   private void updateFilmEditor() {
      this.panel.getController().createEntities();
      this.panel.replayEditor.updateChannelsList();
   }

   public void dupeReplay() {
      if (this.hasReplaySelection()) {
         Replay last = null;

         for (Replay replay : this.getSelectedReplays()) {
            Film film = this.panel.getData();
            Replay newReplay = film.replays.addReplay();
            newReplay.copy(replay);
            last = newReplay;
         }

         if (last != null) {
            this.showNewReplay(last);
         }
      }
   }

   public void removeReplay() {
      if (this.hasReplaySelection()) {
         Film film = this.panel.getData();
         List<Replay> removing = new ArrayList<>(this.getSelectedReplays());
         Replay focus = removing.get(0);
         int globalFocus = film.replays.getList().indexOf(focus);

         for (Replay replay : removing) {
            film.replays.remove(replay);
         }

         List<Replay> remaining = film.replays.getList();
         this.refreshReplayList();
         this.update();
         if (remaining.isEmpty()) {
            this.panel.replayEditor.setReplay(null);
         } else {
            int idx = MathUtils.clamp(globalFocus, 0, remaining.size() - 1);
            Replay next = remaining.get(idx);
            this.panel.replayEditor.setReplay(next);
            this.scrollToReplay(next);
         }

         this.updateFilmEditor();
      }
   }

   protected String elementToString(UIContext context, int i, ReplayListEntry element) {
      if (element.isFolder()) {
         return element.folderName();
      } else {
         int w = this.area.w - 20 - this.indent(element);
         return context.batcher.getFont().limitToWidth(element.replay.getName(), w);
      }
   }

   protected int rowColor(ReplayListEntry element) {
      return element.color;
   }

   protected void renderElementPart(UIContext context, ReplayListEntry element, int i, int x, int y, boolean hover, boolean selected) {
      int rowHeight = this.scroll.scrollItemSize;
      int textY = y + (rowHeight - context.batcher.getFont().getHeight()) / 2;
      if (element.isFolder()) {
         int iconX = x + this.rowContentX(element) + 10;
         int textX = x + iconRowTextX(this.rowContentX(element));
         this.renderTreeGuides(context, x, y, element.depth, element.lines, element.last, iconX);
         this.renderArrow(context, element, x, y, hover || selected);
         context.batcher.icon(Icons.FOLDER, RowStyle.iconColor(hover || selected), (float)iconX, (float)(y + (rowHeight - 16) / 2));
         context.batcher.textShadow(this.elementToString(context, i, element), (float)textX, (float)textY, RowStyle.textColor(hover || selected));
         String count = String.valueOf(element.count);
         context.batcher.textShadow(count, (float)(this.area.ex() - 4 - context.batcher.getFont().getWidth(count)), (float)textY, -7829368);
      } else {
         Replay replay = element.replay;
         this.renderTreeGuides(context, x, y, element.depth, element.lines, element.last, x + this.rowContentX(element));
         if (replay.enabled.get()) {
            super.renderElementPart(context, element, i, x, y, hover, selected);
         } else {
            context.batcher
               .textShadow(
                  this.elementToString(context, i, element),
                  (float)(x + this.rowContentX(element)),
                  (float)textY,
                  RowStyle.textColor(hover || selected, -7829368)
               );
         }

         Form form = replay.form.get();
         if (form != null) {
            int formX = this.area.x + this.area.w - 30;
            int my = y + rowHeight / 2;
            int formY = my - 20;
            if (BBSSettings.listModelPreview.get()) {
               context.batcher.clip(formX, y, 40, rowHeight, context);
               FormUtilsClient.renderUI(form, context, formX, formY, formX + 40, formY + 40);
               context.batcher.unclip(context);
            }

            if (replay.fp.get()) {
               context.batcher.outlinedIcon(Icons.ARROW_UP, (float)formX, (float)my, 0.5F, 0.5F);
            }
         }
      }
   }
}
