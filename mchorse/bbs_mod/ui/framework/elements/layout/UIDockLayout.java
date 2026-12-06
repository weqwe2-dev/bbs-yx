package mchorse.bbs_mod.ui.framework.elements.layout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.ui.EditorLayoutNode;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.utils.UIDraggable;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.framework.elements.utils.UITabStrip;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class UIDockLayout extends UIElement {
   private static final int DRAG_STRIP_HEIGHT_PX = 20;
   private static final int SPLITTER_HANDLE_PX = 14;
   private static final int SPLITTER_HANDLE_LINE_PX = 1;
   private static final int SPLITTER_LINK_HITBOX_PADDING_PX = 8;
   private static final int DROP_ZONE_CENTER = -1;
   private static final int DROP_EDITOR_EDGE_PX = 16;
   private static final int DROP_PANEL_EDGE_PX = 48;
   private static final float DROP_PANEL_EDGE_MAX = 0.25F;
   private static final float DROP_ROOT_RATIO = 0.25F;
   private static final int DROP_OUTLINE_PX = 2;
   private static final float DROP_HIGHLIGHT_RATIO = 0.2F;
   private static final int DOCK_STACK_TABS_HEIGHT_PX = 20;
   private static final int MIN_PANEL_SIZE_PX = 80;
   private static final int DRAG_START_THRESHOLD_PX = 4;
   private static final long SPRING_LOAD_DELAY_MS = 500L;
   private static final int LAYOUT_UNDO_CAP = 32;
   private static final long SPLITTER_DOUBLE_CLICK_MS = 300L;
   private static final int PANEL_GAP_PX = 4;
   private static final float PANEL_EDGE_EPS = 0.001F;
   private static final float SPLITTER_HANDLE_THICKNESS_NORM = 0.02F;
   private static final int[] NO_GUTTER = new int[4];
   private final Map<String, UIDockLayout.UIDockSlot> slotById = new LinkedHashMap<>();
   private final Map<String, Icon> iconById = new HashMap<>();
   private final Map<String, IKey> labelById = new HashMap<>();
   private final List<UIDraggable> splitterHandles = new ArrayList<>();
   private final List<UIDockLayout.SplitterHandleInfo> splitterHandleInfos = new ArrayList<>();
   private final List<UIDockLayout.UIDockStackTabs> dockStackTabs = new ArrayList<>();
   private final Map<String, UIDockLayout.DockStackInfo> dockStackByPanelId = new HashMap<>();
   private final List<Integer> draggedSplitterIndices = new ArrayList<>();
   private final List<UIDockLayout.LayoutSnapshot> layoutUndo = new ArrayList<>();
   private EditorLayoutNode splitterDragUndoRoot;
   private int lastSplitterClickIndex = -1;
   private long lastSplitterClickTime;
   private final UIRenderable canvas = new UIRenderable(this::renderCanvas);
   private final UIRenderable dropHighlight = new UIRenderable(this::renderDropZoneHighlight);
   private boolean layoutLocked = true;
   private String draggingPanelId;
   private String dropTargetPanelId;
   private boolean dropTargetIsRoot;
   private int dropTargetZone = -1;
   private UIDockLayout.UIDockStackTabs dropTargetTabStrip;
   private int dropTargetTabIndex = -1;
   private String maximizedPanelId;
   private String tabPressPanelId;
   private int tabPressX;
   private int tabPressY;
   private boolean dragFromTab;
   private boolean panelDragCancelled;
   private String springTabPanelId;
   private long springTabSince;
   private String pendingSpringPanelId;
   private ILayoutSource source;
   private String framelessPanelId;
   private Supplier<Boolean> gate = () -> true;
   private Runnable onChanged = () -> {
   };
   private Runnable onLayoutSettled = () -> {
   };
   private UnaryOperator<EditorLayoutNode> ensureFn = UnaryOperator.identity();

   public UIDockLayout source(ILayoutSource source) {
      this.source = source;
      return this;
   }

   public UIDockLayout locked(boolean locked) {
      this.layoutLocked = locked;
      return this;
   }

   public UIDockLayout frameless(String panelId) {
      this.framelessPanelId = panelId;
      return this;
   }

   public UIDockLayout gate(Supplier<Boolean> gate) {
      this.gate = gate;
      return this;
   }

   public UIDockLayout onChanged(Runnable onChanged) {
      this.onChanged = onChanged;
      return this;
   }

   public UIDockLayout onLayoutSettled(Runnable onLayoutSettled) {
      this.onLayoutSettled = onLayoutSettled;
      return this;
   }

   public UIDockLayout ensure(UnaryOperator<EditorLayoutNode> ensureFn) {
      this.ensureFn = ensureFn;
      return this;
   }

   public UIDockLayout addPanel(String id, UIElement panel, Icon icon, IKey label) {
      this.iconById.put(id, icon == null ? Icons.FILE : icon);
      this.labelById.put(id, label == null ? IKey.EMPTY : label);
      this.slotById.put(id, new UIDockLayout.UIDockSlot(this, id, panel));
      return this;
   }

   public void mount() {
      this.add(this.canvas);

      for (UIDockLayout.UIDockSlot slot : this.slotById.values()) {
         this.add(slot);
      }

      this.add(this.dropHighlight);
      this.setupFlex(false);
   }

   public static int dragStripHeightPx() {
      return 20;
   }

   public UIElement getPanel(String id) {
      UIDockLayout.UIDockSlot slot = this.slotById.get(id);
      return slot == null ? null : slot.panel;
   }

   public boolean isLocked() {
      return this.layoutLocked;
   }

   public boolean isPanelActive(String panelId) {
      UIDockLayout.DockStackInfo stack = this.dockStackByPanelId.get(panelId);
      return stack != null && panelId.equals(stack.activePanelId);
   }

   public boolean isAnySplitterDragging() {
      for (UIDraggable handle : this.splitterHandles) {
         if (handle.isDragging()) {
            return true;
         }
      }

      return false;
   }

   public void refreshVisibility() {
      this.updateTabVisibility();
   }

   private Icon getDockPanelIcon(String panelId) {
      return this.iconById.getOrDefault(panelId, Icons.FILE);
   }

   public IKey getPanelLabel(String panelId) {
      return this.labelById.getOrDefault(panelId, IKey.EMPTY);
   }

   private EditorLayoutNode layoutRoot() {
      return this.source.getRoot();
   }

   private void setLayoutRoot(EditorLayoutNode root) {
      this.source.setRoot(root);
   }

   public void refresh() {
      this.layoutUndo.clear();
      this.maximizedPanelId = null;
      this.clearPanelDragState();
      this.clearSplitterDragState();
      this.setupFlex(true);
   }

   public void toggleLock() {
      this.layoutLocked = !this.layoutLocked;
      this.clearPanelDragState();
      this.clearSplitterDragState();
      this.setupFlex(true);
   }

   public void resetLayout() {
      this.pushLayoutUndo(this.layoutRoot());
      this.maximizedPanelId = null;
      this.source.setHiddenPanels(new HashSet<>());
      this.setLayoutRoot(this.source.getDefault());
      this.clearPanelDragState();
      this.clearSplitterDragState();
      this.setupFlex(true);
   }

   public EditorLayoutNode getLayoutRoot() {
      return this.ensureLayoutPanels(this.layoutRoot());
   }

   public void applyLayoutRoot(EditorLayoutNode root) {
      if (root != null) {
         this.pushLayoutUndo(this.layoutRoot());
         this.maximizedPanelId = null;
         this.setLayoutRoot(root);
         this.setupFlex(true);
      }
   }

   public boolean undoLayout() {
      if (this.layoutUndo.isEmpty()) {
         return false;
      } else {
         UIDockLayout.LayoutSnapshot snapshot = this.layoutUndo.remove(this.layoutUndo.size() - 1);
         this.maximizedPanelId = null;
         this.clearPanelDragState();
         this.clearSplitterDragState();
         this.source.setHiddenPanels(snapshot.hidden);
         this.setLayoutRoot(snapshot.root);
         this.setupFlex(true);
         return true;
      }
   }

   public boolean toggleMaximizeUnderCursor() {
      UIContext context = this.getContext();
      if (context != null && this.gate.get()) {
         if (this.maximizedPanelId != null) {
            this.toggleMaximizePanel(this.maximizedPanelId);
            return true;
         } else {
            for (Entry<String, UIDockLayout.UIDockSlot> entry : this.slotById.entrySet()) {
               UIDockLayout.UIDockSlot slot = entry.getValue();
               if (slot.isVisible() && slot.area.isInside(context.mouseX, context.mouseY)) {
                  this.toggleMaximizePanel(entry.getKey());
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private void toggleMaximizePanel(String panelId) {
      this.maximizedPanelId = panelId.equals(this.maximizedPanelId) ? null : panelId;
      this.clearPanelDragState();
      this.clearSplitterDragState();
      this.setupFlex(true);
   }

   private void pushLayoutUndo(EditorLayoutNode root) {
      this.layoutUndo.add(new UIDockLayout.LayoutSnapshot(root, this.source.getHiddenPanels()));

      while (this.layoutUndo.size() > 32) {
         this.layoutUndo.remove(0);
      }
   }

   public boolean cycleDockStackTab(int offset) {
      if (offset == 0) {
         return false;
      } else {
         UIDockLayout.DockStackInfo stack = this.resolveDockStackForKeyboardCycle();
         if (stack != null && stack.isStacked() && !stack.panelIds.isEmpty()) {
            int currentIndex = stack.panelIds.indexOf(stack.activePanelId);
            if (currentIndex < 0) {
               currentIndex = 0;
            }

            int size = stack.panelIds.size();
            int nextIndex = (currentIndex + offset) % size;
            if (nextIndex < 0) {
               nextIndex += size;
            }

            this.activateDockStackTab(stack.getAnchorPanelId(), stack.panelIds.get(nextIndex));
            return true;
         } else {
            return false;
         }
      }
   }

   private UIDockLayout.DockStackInfo resolveDockStackForKeyboardCycle() {
      UIContext context = this.getContext();
      if (context == null) {
         return null;
      } else {
         for (UIDockLayout.UIDockStackTabs tabs : this.dockStackTabs) {
            if (tabs.isVisible() && tabs.area.isInside(context.mouseX, context.mouseY)) {
               UIDockLayout.DockStackInfo hoveredStack = this.dockStackByPanelId.get(tabs.anchorPanelId);
               if (hoveredStack != null && hoveredStack.isStacked()) {
                  return hoveredStack;
               }
            }
         }

         for (Entry<String, UIDockLayout.UIDockSlot> entry : this.slotById.entrySet()) {
            UIDockLayout.UIDockSlot slot = entry.getValue();
            if (slot.isVisible() && slot.area.isInside(context.mouseX, context.mouseY)) {
               UIDockLayout.DockStackInfo stack = this.dockStackByPanelId.get(entry.getKey());
               if (stack != null && stack.isStacked()) {
                  return stack;
               }
            }
         }

         return null;
      }
   }

   private void activateDockStackTab(String stackPanelId, String panelId) {
      if (stackPanelId != null && panelId != null) {
         EditorLayoutNode root = this.layoutRoot();
         EditorLayoutNode next = EditorLayoutNode.copyWithStackActivePanel(root, stackPanelId, panelId);
         if (next != root) {
            this.setLayoutRoot(next);
            this.setupFlex(true);
         }
      }
   }

   private EditorLayoutNode ensureLayoutPanels(EditorLayoutNode root) {
      EditorLayoutNode out = this.ensureRegisteredPanels(this.ensureFn.apply(this.pruneUnknownPanels(root)));
      this.reconcileHiddenPanels(out);
      return out;
   }

   private void reconcileHiddenPanels(EditorLayoutNode root) {
      Set<String> hidden = this.source.getHiddenPanels();
      if (!hidden.isEmpty()) {
         HashSet<String> present = new HashSet<>();
         EditorLayoutNode.collectPanelIds(root, present);
         if (hidden.removeAll(present)) {
            this.source.setHiddenPanels(hidden);
         }
      }
   }

   private EditorLayoutNode pruneUnknownPanels(EditorLayoutNode root) {
      HashSet<String> ids = new HashSet<>();
      EditorLayoutNode.collectPanelIds(root, ids);
      EditorLayoutNode out = root;

      for (String id : ids) {
         if (!this.slotById.containsKey(id)) {
            out = EditorLayoutNode.copyWithRemovedPanel(out, id);
         }
      }

      return out;
   }

   private EditorLayoutNode ensureRegisteredPanels(EditorLayoutNode root) {
      HashSet<String> ids = new HashSet<>();
      EditorLayoutNode.collectPanelIds(root, ids);
      Set<String> hidden = this.source.getHiddenPanels();
      EditorLayoutNode out = root;

      for (String id : this.slotById.keySet()) {
         if (!ids.contains(id) && !hidden.contains(id)) {
            out = EditorLayoutNode.copyWithInsertSplitAtRoot(out, id, 1, 0.25F);
         }
      }

      return out;
   }

   public void setupFlex(boolean resize) {
      EditorLayoutNode originalRoot = this.layoutRoot();
      EditorLayoutNode root = this.ensureLayoutPanels(originalRoot);
      if (root != originalRoot) {
         this.setLayoutRoot(root);
      }

      UIDockLayout.LayoutPass pass = this.computeLayoutPass(this.effectiveLayoutTree(root));
      boolean reuseHandles = resize && pass.handles.size() == this.splitterHandles.size();
      this.splitterHandleInfos.clear();
      this.splitterHandleInfos.addAll(pass.handles);
      if (!reuseHandles) {
         this.clearSplitterDragState();

         for (UIDraggable handle : this.splitterHandles) {
            handle.removeFromParent();
         }

         this.splitterHandles.clear();

         for (int i = 0; i < pass.handles.size(); i++) {
            UIDraggable handle = this.createSplitterHandle(i);
            this.splitterHandles.add(handle);
            this.addBefore(this.dropHighlight, handle);
         }
      }

      this.applyPanelBoundsFromStacks(pass.slots);
      if (!reuseHandles || !this.updateDockStackTabsBoundsOnly(pass.slots)) {
         this.rebuildDockStackTabs(pass.slots);
      }

      this.syncSplitterHandleBounds();
      this.updateTabVisibility();
      if (resize) {
         this.resize();
         if (this.draggedSplitterIndices.isEmpty()) {
            this.onLayoutSettled.run();
         }
      }
   }

   private UIDockLayout.LayoutPass computeLayoutPass(EditorLayoutNode root) {
      UIDockLayout.LayoutPass pass = new UIDockLayout.LayoutPass();
      this.collectLayout(root, 0.0F, 0.0F, 1.0F, 1.0F, pass);
      float[] frameless = null;
      if (this.framelessPanelId != null) {
         for (UIDockLayout.DockStackInfo slot : pass.slots) {
            if (slot.panelIds.contains(this.framelessPanelId)) {
               frameless = new float[]{slot.x, slot.y, slot.w, slot.h};
               break;
            }
         }
      }

      for (UIDockLayout.DockStackInfo slotx : pass.slots) {
         slotx.gutter = this.panelGutter(slotx, frameless);
      }

      return pass;
   }

   private void collectLayout(EditorLayoutNode node, float x, float y, float w, float h, UIDockLayout.LayoutPass out) {
      if (node instanceof EditorLayoutNode.PanelNode) {
         String panelId = ((EditorLayoutNode.PanelNode)node).getPanelId();
         List<String> ids = new ArrayList<>();
         ids.add(panelId);
         out.slots.add(new UIDockLayout.DockStackInfo(ids, panelId, x, y, w, h));
      } else if (node instanceof EditorLayoutNode.StackNode stack) {
         out.slots.add(new UIDockLayout.DockStackInfo(new ArrayList<>(stack.getPanelIds()), stack.getActivePanelId(), x, y, w, h));
      } else if (node instanceof EditorLayoutNode.SplitterNode splitter) {
         float half = 0.01F;
         if (splitter.isHorizontal()) {
            float h1 = h * splitter.getRatio();
            out.handles.add(new UIDockLayout.SplitterHandleInfo(splitter, x, y + h1 - half, w, 0.02F, x, y, w, h, true));
            this.collectLayout(splitter.getFirst(), x, y, w, h1, out);
            this.collectLayout(splitter.getSecond(), x, y + h1, w, h - h1, out);
         } else {
            float w1 = w * splitter.getRatio();
            out.handles.add(new UIDockLayout.SplitterHandleInfo(splitter, x + w1 - half, y, 0.02F, h, x, y, w, h, false));
            this.collectLayout(splitter.getFirst(), x, y, w1, h, out);
            this.collectLayout(splitter.getSecond(), x + w1, y, w - w1, h, out);
         }
      }
   }

   private void updateTabVisibility() {
      boolean show = this.gate.get();

      for (Entry<String, UIDockLayout.UIDockSlot> entry : this.slotById.entrySet()) {
         String panelId = entry.getKey();
         UIDockLayout.UIDockSlot slot = entry.getValue();
         boolean active = this.isPanelActive(panelId);
         slot.setVisible(show && active);
         slot.dragHandle.setVisible(show && !this.layoutLocked && active);
      }

      for (UIDockLayout.UIDockStackTabs tabs : this.dockStackTabs) {
         tabs.setVisible(show);
      }

      this.onChanged.run();
   }

   private void applySplitterHandleBounds(UIDraggable handle, UIDockLayout.SplitterHandleInfo info) {
      int half = 7;
      handle.referenceAxis(!info.horizontal, info.horizontal);
      if (info.horizontal) {
         handle.relative(this).x(info.hx).y(info.hy + info.hh * 0.5F, -half).w(info.hw).h(14);
      } else {
         handle.relative(this).x(info.hx + info.hw * 0.5F, -half).y(info.hy).w(14).h(info.hh);
      }
   }

   private void syncSplitterHandleBounds() {
      for (int i = 0; i < this.splitterHandles.size() && i < this.splitterHandleInfos.size(); i++) {
         this.applySplitterHandleBounds(this.splitterHandles.get(i), this.splitterHandleInfos.get(i));
      }
   }

   private UIDraggable createSplitterHandle(int index) {
      UIDraggable handle = new UIDraggable(context -> this.applySplitterDrag(context.mouseX, context.mouseY)) {
         @Override
         protected boolean subMouseClicked(UIContext context) {
            if (context.mouseButton == 0
               && this.area.isInside(context)
               && BBSSettings.editorResizablePanels.get()
               && UIDockLayout.this.consumeSplitterDoubleClick(index)) {
               return true;
            } else {
               UIDockLayout.this.beginSplitterDrag(index, context.mouseX, context.mouseY);
               boolean handled = super.subMouseClicked(context);
               if (!handled) {
                  UIDockLayout.this.clearSplitterDragState();
               }

               return handled;
            }
         }
      };
      handle.enabled(() -> BBSSettings.editorResizablePanels.get());
      handle.dragEnd(() -> {
         if (this.splitterDragUndoRoot != null && this.splitterDragUndoRoot != this.layoutRoot()) {
            this.pushLayoutUndo(this.splitterDragUndoRoot);
         }

         this.clearSplitterDragState();
         this.onLayoutSettled.run();
      });
      handle.reference(() -> this.getSplitterHandleReferencePosition(index));
      handle.rendering(context -> this.renderSplitter(context, index));
      return handle;
   }

   private boolean consumeSplitterDoubleClick(int index) {
      long now = System.currentTimeMillis();
      boolean paired = index == this.lastSplitterClickIndex && now - this.lastSplitterClickTime <= 300L;
      this.lastSplitterClickIndex = paired ? -1 : index;
      this.lastSplitterClickTime = now;
      if (paired && index >= 0 && index < this.splitterHandleInfos.size()) {
         Map<EditorLayoutNode.SplitterNode, Float> ratios = new HashMap<>();
         ratios.put(this.splitterHandleInfos.get(index).node, 0.5F);
         EditorLayoutNode root = this.layoutRoot();
         EditorLayoutNode next = EditorLayoutNode.copyWithSplitterRatios(root, ratios);
         if (next != root) {
            this.pushLayoutUndo(root);
            this.setLayoutRoot(next);
            this.setupFlex(true);
         }

         return true;
      } else {
         return false;
      }
   }

   private void beginSplitterDrag(int index, int mouseX, int mouseY) {
      if (BBSSettings.editorResizablePanels.get() && index >= 0 && index < this.splitterHandleInfos.size()) {
         this.splitterDragUndoRoot = this.layoutRoot();
         this.draggedSplitterIndices.clear();
         this.draggedSplitterIndices.add(index);
         boolean horizontal = this.splitterHandleInfos.get(index).horizontal;

         for (int i = 0; i < this.splitterHandles.size() && i < this.splitterHandleInfos.size(); i++) {
            if (i != index && this.splitterHandleInfos.get(i).horizontal != horizontal) {
               UIDraggable handle = this.splitterHandles.get(i);
               if (this.isInsideSplitterIntersectionHitbox(handle, mouseX, mouseY)) {
                  this.draggedSplitterIndices.add(i);
               }
            }
         }
      } else {
         this.clearSplitterDragState();
      }
   }

   private boolean isInsideSplitterIntersectionHitbox(UIDraggable handle, int mouseX, int mouseY) {
      int padding = 8;
      return mouseX >= handle.area.x - padding
         && mouseX < handle.area.ex() + padding
         && mouseY >= handle.area.y - padding
         && mouseY < handle.area.ey() + padding;
   }

   private void clearSplitterDragState() {
      this.draggedSplitterIndices.clear();
      this.splitterDragUndoRoot = null;
   }

   private void applySplitterDrag(int mouseX, int mouseY) {
      if (!this.draggedSplitterIndices.isEmpty()) {
         Map<EditorLayoutNode.SplitterNode, Float> ratios = new HashMap<>();

         for (int draggedIndex : this.draggedSplitterIndices) {
            if (draggedIndex >= 0 && draggedIndex < this.splitterHandleInfos.size()) {
               UIDockLayout.SplitterHandleInfo info = this.splitterHandleInfos.get(draggedIndex);
               ratios.put(info.node, this.getSplitterRatioFromMouse(info, mouseX, mouseY));
            }
         }

         EditorLayoutNode root = this.layoutRoot();
         EditorLayoutNode next = EditorLayoutNode.copyWithSplitterRatios(root, ratios);
         if (next != root) {
            this.setLayoutRoot(next);
            this.setupFlex(true);
         }
      }
   }

   private float getSplitterRatioFromMouse(UIDockLayout.SplitterHandleInfo info, int mouseX, int mouseY) {
      int ex = this.area.x;
      int ey = this.area.y;
      int ew = Math.max(1, this.area.w);
      int eh = Math.max(1, this.area.h);
      float ratio = info.horizontal
         ? ((float)mouseY - ((float)ey + info.py * (float)eh)) / (info.ph * (float)eh)
         : ((float)mouseX - ((float)ex + info.px * (float)ew)) / (info.pw * (float)ew);
      float lo = 0.05F;
      float hi = 0.95F;
      float lengthPx = info.horizontal ? info.ph * (float)eh : info.pw * (float)ew;
      float need = lengthPx > 0.0F ? 80.0F / lengthPx : 1.0F;
      if (need <= 0.5F) {
         lo = Math.max(lo, need);
         hi = Math.min(hi, 1.0F - need);
      }

      return MathUtils.clamp(ratio, lo, hi);
   }

   private Vector2i getSplitterHandleReferencePosition(int index) {
      if (index >= 0 && index < this.splitterHandleInfos.size()) {
         UIDockLayout.SplitterHandleInfo info = this.splitterHandleInfos.get(index);
         float r = info.node.getRatio();
         int ex = this.area.x;
         int ey = this.area.y;
         int ew = Math.max(1, this.area.w);
         int eh = Math.max(1, this.area.h);
         int hx = ex + (int)((info.px + (info.horizontal ? info.pw * 0.5F : r * info.pw)) * (float)ew);
         int hy = ey + (int)((info.py + (info.horizontal ? r * info.ph : info.ph * 0.5F)) * (float)eh);
         return new Vector2i(hx, hy);
      } else {
         return new Vector2i(this.area.x, this.area.y);
      }
   }

   private void renderSplitter(UIContext context, int index) {
      if (index >= 0 && index < this.splitterHandles.size() && index < this.splitterHandleInfos.size()) {
         UIDraggable splitter = this.splitterHandles.get(index);
         UIDockLayout.SplitterHandleInfo info = this.splitterHandleInfos.get(index);
         int lineColor = BBSSettings.primaryColor(-16777216);
         if ((splitter.isDragging() || splitter.area.isInside(context)) && BBSSettings.editorResizablePanels.get()) {
            context.requestCursor(this.getSplitterCursor(index, context.mouseX, context.mouseY));
         }

         if (splitter.isDragging() || this.draggedSplitterIndices.contains(index)) {
            if (info.horizontal) {
               int cy = splitter.area.y + splitter.area.h / 2;
               int half = 0;
               context.batcher.box((float)splitter.area.x, (float)(cy - half), (float)splitter.area.ex(), (float)(cy - half + 1), lineColor);
            } else {
               int cx = splitter.area.x + splitter.area.w / 2;
               int half = 0;
               context.batcher.box((float)(cx - half), (float)splitter.area.y, (float)(cx - half + 1), (float)splitter.area.ey(), lineColor);
            }
         }
      }
   }

   private int getSplitterCursor(int index, int mouseX, int mouseY) {
      if (index >= 0 && index < this.splitterHandleInfos.size()) {
         UIDockLayout.SplitterHandleInfo info = this.splitterHandleInfos.get(index);
         return this.isInsideSplitterIntersection(index, mouseX, mouseY) ? 221187 : (info.horizontal ? 221190 : 221189);
      } else {
         return 221185;
      }
   }

   private boolean isInsideSplitterIntersection(int index, int mouseX, int mouseY) {
      if (index >= 0 && index < this.splitterHandleInfos.size()) {
         boolean horizontal = this.splitterHandleInfos.get(index).horizontal;

         for (int i = 0; i < this.splitterHandles.size() && i < this.splitterHandleInfos.size(); i++) {
            if (i != index
               && this.splitterHandleInfos.get(i).horizontal != horizontal
               && this.isInsideSplitterIntersectionHitbox(this.splitterHandles.get(i), mouseX, mouseY)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int[] panelGutter(UIDockLayout.DockStackInfo info, float[] frameless) {
      int half = 2;
      float x = info.x;
      float y = info.y;
      float w = info.w;
      float h = info.h;
      boolean left = x <= 0.001F;
      boolean top = y <= 0.001F;
      boolean right = x + w >= 0.999F;
      boolean bottom = y + h >= 0.999F;
      if (frameless != null) {
         float vx = frameless[0];
         float vy = frameless[1];
         float vw = frameless[2];
         float vh = frameless[3];
         boolean spanY = y < vy + vh - 0.001F && y + h > vy + 0.001F;
         boolean spanX = x < vx + vw - 0.001F && x + w > vx + 0.001F;
         left |= spanY && Math.abs(x - (vx + vw)) <= 0.001F;
         right |= spanY && Math.abs(x + w - vx) <= 0.001F;
         top |= spanX && Math.abs(y - (vy + vh)) <= 0.001F;
         bottom |= spanX && Math.abs(y + h - vy) <= 0.001F;
      }

      return new int[]{left ? 4 : half, top ? 4 : half, right ? 4 : half, bottom ? 4 : half};
   }

   private void applyPanelBoundsFromStacks(List<UIDockLayout.DockStackInfo> stackInfos) {
      this.dockStackByPanelId.clear();
      int inset = this.layoutLocked ? 0 : dragStripHeightPx();

      for (UIDockLayout.DockStackInfo info : stackInfos) {
         int topOffset = info.isStacked() ? 20 : 0;

         for (String panelId : info.panelIds) {
            UIDockLayout.UIDockSlot slot = this.slotById.get(panelId);
            if (slot != null) {
               int[] g = this.isFrameless(panelId) ? NO_GUTTER : info.gutter;
               slot.relative(this).x(info.x, g[0]).y(info.y, topOffset + g[1]).w(info.w, -g[0] - g[2]).h(info.h, -topOffset - g[1] - g[3]);
               slot.setContentInset(inset);
               this.dockStackByPanelId.put(panelId, info);
            }
         }
      }
   }

   private void rebuildDockStackTabs(List<UIDockLayout.DockStackInfo> stackInfos) {
      for (UIDockLayout.UIDockStackTabs tabs : this.dockStackTabs) {
         tabs.removeFromParent();
      }

      this.dockStackTabs.clear();

      for (UIDockLayout.DockStackInfo info : stackInfos) {
         if (info.isStacked()) {
            UIDockLayout.UIDockStackTabs tabs = new UIDockLayout.UIDockStackTabs(this);
            int[] g = info.gutter;
            tabs.configure(info);
            tabs.relative(this).x(info.x, g[0]).y(info.y, g[1]).w(info.w, -g[0] - g[2]).h(20);
            this.dockStackTabs.add(tabs);
            this.add(tabs);
         }
      }
   }

   private boolean updateDockStackTabsBoundsOnly(List<UIDockLayout.DockStackInfo> stackInfos) {
      List<UIDockLayout.DockStackInfo> stackedInfos = new ArrayList<>();

      for (UIDockLayout.DockStackInfo info : stackInfos) {
         if (info.isStacked()) {
            stackedInfos.add(info);
         }
      }

      if (stackedInfos.size() != this.dockStackTabs.size()) {
         return false;
      } else {
         for (int i = 0; i < stackedInfos.size(); i++) {
            if (!this.dockStackTabs.get(i).matches(stackedInfos.get(i))) {
               return false;
            }
         }

         for (int ix = 0; ix < stackedInfos.size(); ix++) {
            UIDockLayout.UIDockStackTabs tabs = this.dockStackTabs.get(ix);
            UIDockLayout.DockStackInfo infox = stackedInfos.get(ix);
            int[] g = infox.gutter;
            tabs.configure(infox);
            tabs.relative(this).x(infox.x, g[0]).y(infox.y, g[1]).w(infox.w, -g[0] - g[2]).h(20);
         }

         return true;
      }
   }

   private void clearPanelDragState() {
      this.draggingPanelId = null;
      this.tabPressPanelId = null;
      this.dragFromTab = false;
      this.panelDragCancelled = false;
      this.clearSpringLoad();
      this.clearDropTarget();
   }

   private void clearDropTarget() {
      this.dropTargetPanelId = null;
      this.dropTargetIsRoot = false;
      this.dropTargetZone = -1;
      this.dropTargetTabStrip = null;
      this.dropTargetTabIndex = -1;
   }

   private boolean hasDropTarget() {
      return this.dropTargetIsRoot || this.dropTargetPanelId != null;
   }

   private void applyPanelDropResult(String dragId, String targetId, int zone) {
      EditorLayoutNode root = this.layoutRoot();
      EditorLayoutNode newRoot;
      if (targetId == null) {
         newRoot = EditorLayoutNode.copyWithInsertSplitAtRoot(root, dragId, zone, 0.25F);
      } else if (zone == -1 && Window.isShiftPressed()) {
         newRoot = EditorLayoutNode.copyWithSwappedPanels(root, dragId, targetId);
      } else if (zone == -1) {
         newRoot = EditorLayoutNode.copyWithInsertStackAt(root, targetId, dragId);
      } else {
         newRoot = EditorLayoutNode.copyWithInsertSplitAt(root, targetId, dragId, zone);
      }

      if (newRoot != null && newRoot != root) {
         this.pushLayoutUndo(root);
         this.setLayoutRoot(newRoot);
         this.setupFlex(true);
      }
   }

   private UIDraggable createPanelDragHandle(String panelId) {
      UIDraggable handle = new UIDraggable(context -> {
         if (!this.panelDragCancelled) {
            if (this.draggingPanelId == null) {
               this.draggingPanelId = panelId;
            }

            this.updateDropTarget(context.mouseX, context.mouseY);
         }
      });
      handle.dragEnd(this::finishPanelDrag);
      handle.hoverOnly().cursors(221188, 221188).rendering(context -> this.renderPanelDragHandle(context, handle));
      return handle;
   }

   private void updateDropTarget(int mouseX, int mouseY) {
      this.clearDropTarget();
      if (this.maximizedPanelId != null) {
         this.clearSpringLoad();
      } else {
         for (UIDockLayout.UIDockStackTabs tabs : this.dockStackTabs) {
            if (tabs.isVisible() && tabs.area.isInside(mouseX, mouseY)) {
               int index = tabs.getTabIndex(mouseX, mouseY);
               if (index >= 0) {
                  String targetPanelId = tabs.panelIds.get(index);
                  this.dropTargetPanelId = targetPanelId;
                  this.dropTargetTabStrip = tabs;
                  this.dropTargetTabIndex = index;
                  this.updateSpringLoad(targetPanelId);
                  return;
               }
               break;
            }
         }

         this.clearSpringLoad();
         int editorEdge = nearestEdge(this.area, mouseX, mouseY, 16, 16);
         if (editorEdge != -1) {
            this.dropTargetIsRoot = true;
            this.dropTargetZone = editorEdge;
         } else {
            for (Entry<String, UIDockLayout.UIDockSlot> e : this.slotById.entrySet()) {
               UIDockLayout.UIDockSlot slot = e.getValue();
               if (slot.isVisible() && slot.area.isInside(mouseX, mouseY)) {
                  int zone = this.computeDropZone(slot.area, mouseX, mouseY);
                  this.dropTargetPanelId = this.resolveEdgeDropTarget(e.getKey(), zone);
                  this.dropTargetZone = zone;
                  break;
               }
            }
         }
      }
   }

   private String resolveEdgeDropTarget(String panelId, int zone) {
      if (zone != -1 && panelId.equals(this.draggingPanelId)) {
         UIDockLayout.DockStackInfo stack = this.dockStackByPanelId.get(panelId);
         if (stack != null && stack.isStacked()) {
            for (String id : stack.panelIds) {
               if (!id.equals(this.draggingPanelId)) {
                  return id;
               }
            }

            return panelId;
         } else {
            return panelId;
         }
      } else {
         return panelId;
      }
   }

   private void updateSpringLoad(String tabPanelId) {
      if (tabPanelId.equals(this.draggingPanelId)) {
         this.clearSpringLoad();
      } else {
         long now = System.currentTimeMillis();
         if (!tabPanelId.equals(this.springTabPanelId)) {
            this.springTabPanelId = tabPanelId;
            this.springTabSince = now;
         } else {
            if (now - this.springTabSince >= 500L) {
               this.pendingSpringPanelId = tabPanelId;
               this.clearSpringLoad();
            }
         }
      }
   }

   private void clearSpringLoad() {
      this.springTabPanelId = null;
      this.springTabSince = 0L;
      this.pendingSpringPanelId = null;
   }

   private void finishPanelDrag() {
      boolean ontoItself = this.draggingPanelId != null && this.draggingPanelId.equals(this.dropTargetPanelId);
      if (!this.panelDragCancelled && this.draggingPanelId != null && this.hasDropTarget() && !ontoItself) {
         this.applyPanelDropResult(this.draggingPanelId, this.dropTargetPanelId, this.dropTargetZone);
      }

      this.clearPanelDragState();
   }

   private void cancelPanelDrag() {
      this.draggingPanelId = null;
      this.tabPressPanelId = null;
      this.dragFromTab = false;
      this.panelDragCancelled = true;
      this.clearSpringLoad();
      this.clearDropTarget();
   }

   private void onTabPressed(String panelId, int mouseX, int mouseY) {
      this.tabPressPanelId = panelId;
      this.tabPressX = mouseX;
      this.tabPressY = mouseY;
      this.panelDragCancelled = false;
   }

   private void onTabsReleased() {
      String pressed = this.tabPressPanelId;
      if (pressed == null) {
         if (this.draggingPanelId == null) {
            this.panelDragCancelled = false;
         }
      } else if (this.dragFromTab && this.draggingPanelId != null) {
         this.finishPanelDrag();
      } else {
         boolean cancelled = this.panelDragCancelled;
         this.tabPressPanelId = null;
         this.panelDragCancelled = false;
         if (!cancelled) {
            this.activateDockStackTab(pressed, pressed);
         }
      }
   }

   private void updateTabDrag(UIContext context) {
      if (this.tabPressPanelId != null && !this.panelDragCancelled) {
         if (!Window.isMouseButtonPressed(0)) {
            this.onTabsReleased();
         } else {
            if (this.draggingPanelId == null) {
               if (this.layoutLocked) {
                  return;
               }

               int moved = Math.abs(context.mouseX - this.tabPressX) + Math.abs(context.mouseY - this.tabPressY);
               if (moved < 4) {
                  return;
               }

               this.draggingPanelId = this.tabPressPanelId;
               this.dragFromTab = true;
            }

            if (this.dragFromTab) {
               context.requestCursor(221188);
               this.updateDropTarget(context.mouseX, context.mouseY);
            }
         }
      }
   }

   private boolean canHidePanel(String panelId) {
      HashSet<String> present = new HashSet<>();
      EditorLayoutNode.collectPanelIds(this.layoutRoot(), present);
      return present.contains(panelId) && present.size() > 1;
   }

   private void hidePanel(String panelId) {
      if (this.canHidePanel(panelId)) {
         EditorLayoutNode root = this.layoutRoot();
         this.pushLayoutUndo(root);
         Set<String> hidden = this.source.getHiddenPanels();
         hidden.add(panelId);
         this.source.setHiddenPanels(hidden);
         if (panelId.equals(this.maximizedPanelId)) {
            this.maximizedPanelId = null;
         }

         this.setLayoutRoot(EditorLayoutNode.copyWithRemovedPanel(root, panelId));
         this.setupFlex(true);
      }
   }

   private void showPanel(String panelId) {
      Set<String> hidden = this.source.getHiddenPanels();
      if (hidden.remove(panelId)) {
         this.pushLayoutUndo(this.layoutRoot());
         this.source.setHiddenPanels(hidden);
         this.setupFlex(true);
      }
   }

   public void fillHiddenPanelsMenu(ContextMenuManager menu) {
      Set<String> hidden = this.source.getHiddenPanels();

      for (String id : this.slotById.keySet()) {
         if (hidden.contains(id)) {
            menu.action(Icons.VISIBLE, UIKeys.DOCK_SHOW.format(this.getPanelLabel(id).get()), () -> this.showPanel(id));
         }
      }
   }

   private void fillSlotContextMenu(ContextMenuManager menu, String panelId) {
      if (!this.layoutLocked && this.gate.get()) {
         boolean maximized = panelId.equals(this.maximizedPanelId);
         menu.action(
            maximized ? Icons.MINIMIZE : Icons.MAXIMIZE, maximized ? UIKeys.DOCK_RESTORE : UIKeys.DOCK_MAXIMIZE, () -> this.toggleMaximizePanel(panelId)
         );
         if (this.canHidePanel(panelId)) {
            menu.action(Icons.INVISIBLE, UIKeys.DOCK_HIDE.format(this.getPanelLabel(panelId).get()), () -> this.hidePanel(panelId));
         }

         this.fillHiddenPanelsMenu(menu);
      }
   }

   private EditorLayoutNode effectiveLayoutTree(EditorLayoutNode root) {
      if (this.maximizedPanelId != null && (!this.slotById.containsKey(this.maximizedPanelId) || this.source.getHiddenPanels().contains(this.maximizedPanelId))
         )
       {
         this.maximizedPanelId = null;
      }

      return (EditorLayoutNode)(this.maximizedPanelId == null ? root : new EditorLayoutNode.PanelNode(this.maximizedPanelId));
   }

   private boolean isSwapDrop() {
      return !this.dropTargetIsRoot
         && this.dropTargetPanelId != null
         && this.draggingPanelId != null
         && !this.draggingPanelId.equals(this.dropTargetPanelId)
         && Window.isShiftPressed();
   }

   private void renderPanelDragHandle(UIContext context, UIDraggable handle) {
      boolean active = handle.area.isInside(context) || handle.isDragging();
      int color = active ? -1 : Colors.setA(-1, 0.6F);
      context.batcher.icon(Icons.ALL_DIRECTIONS, color, (float)handle.area.mx(), (float)handle.area.my(), 0.5F, 0.5F);
   }

   private int computeDropZone(Area area, int mouseX, int mouseY) {
      return nearestEdge(area, mouseX, mouseY, panelEdgeBand(area.w), panelEdgeBand(area.h));
   }

   private static int panelEdgeBand(int size) {
      return Math.min(48, (int)((float)size * 0.25F));
   }

   private static int nearestEdge(Area area, int mouseX, int mouseY, int bandX, int bandY) {
      int left = mouseX - area.x;
      int right = area.ex() - 1 - mouseX;
      int top = mouseY - area.y;
      int bottom = area.ey() - 1 - mouseY;
      if (left >= 0 && right >= 0 && top >= 0 && bottom >= 0) {
         int zone = -1;
         int best = Integer.MAX_VALUE;
         if (left < bandX && left < best) {
            best = left;
            zone = 0;
         }

         if (right < bandX && right < best) {
            best = right;
            zone = 1;
         }

         if (top < bandY && top < best) {
            best = top;
            zone = 2;
         }

         if (bottom < bandY && bottom < best) {
            zone = 3;
         }

         return zone;
      } else {
         return -1;
      }
   }

   private boolean isFrameless(String panelId) {
      return this.framelessPanelId != null && this.framelessPanelId.equals(panelId);
   }

   private void renderCanvas(UIContext context) {
      this.area.render(context.batcher, BBSSettings.baseSurface());
   }

   @Override
   public void render(UIContext context) {
      if (this.pendingSpringPanelId != null) {
         String panelId = this.pendingSpringPanelId;
         this.pendingSpringPanelId = null;
         this.activateDockStackTab(panelId, panelId);
      }

      this.updateTabDrag(context);
      super.render(context);
      this.renderDragOverlay(context);
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      if (context.getKeyCode() != 256 || this.draggingPanelId == null && this.tabPressPanelId == null) {
         return super.subKeyPressed(context);
      } else {
         this.cancelPanelDrag();
         return true;
      }
   }

   private void renderDragOverlay(UIContext context) {
      if (this.draggingPanelId != null && !this.panelDragCancelled && this.maximizedPanelId == null) {
         if (this.dropTargetTabStrip != null && this.dropTargetTabStrip.isVisible() && this.dropTargetTabIndex >= 0) {
            this.dropTargetTabStrip.renderInsertionCaret(context, this.dropTargetTabIndex);
         }

         String label = this.getPanelLabel(this.draggingPanelId).get();
         context.batcher.icon(this.getDockPanelIcon(this.draggingPanelId), -1, (float)(context.mouseX + 16), (float)(context.mouseY + 16), 0.5F, 0.5F);
         if (!label.isEmpty()) {
            context.batcher.textCard(label, (float)(context.mouseX + 26), (float)(context.mouseY + 12));
         }
      }
   }

   private void renderDropZoneHighlight(UIContext context) {
      if (!this.layoutLocked && this.draggingPanelId != null && this.hasDropTarget()) {
         Area a = this.area;
         if (!this.dropTargetIsRoot) {
            UIDockLayout.UIDockSlot target = this.slotById.get(this.dropTargetPanelId);
            if (target == null) {
               return;
            }

            a = target.area;
         }

         if (this.dropTargetZone != -1) {
            this.renderDropEdge(context, a, this.dropTargetZone);
         } else {
            this.renderDropGlow(context, a);
            if (this.isSwapDrop()) {
               UIDockLayout.UIDockSlot dragged = this.slotById.get(this.draggingPanelId);
               if (dragged != null && dragged.isVisible()) {
                  this.renderDropGlow(context, dragged.area);
               }

               context.batcher.icon(Icons.EXCHANGE, -1, (float)a.mx(), (float)a.my(), 0.5F, 0.5F);
            }
         }
      }
   }

   private void renderDropEdge(UIContext context, Area a, int zone) {
      int strong = BBSSettings.primaryColor(-2013265920);
      int fade = BBSSettings.primaryColor(0);
      int line = BBSSettings.primaryColor(-16777216);
      int w = (int)((float)a.w * 0.2F);
      int h = (int)((float)a.h * 0.2F);
      switch (zone) {
         case 0:
            context.batcher.gradientHBox((float)a.x, (float)a.y, (float)(a.x + w), (float)a.ey(), strong, fade);
            context.batcher.box((float)a.x, (float)a.y, (float)(a.x + 2), (float)a.ey(), line);
            break;
         case 1:
            context.batcher.gradientHBox((float)(a.ex() - w), (float)a.y, (float)a.ex(), (float)a.ey(), fade, strong);
            context.batcher.box((float)(a.ex() - 2), (float)a.y, (float)a.ex(), (float)a.ey(), line);
            break;
         case 2:
            context.batcher.gradientVBox((float)a.x, (float)a.y, (float)a.ex(), (float)(a.y + h), strong, fade);
            context.batcher.box((float)a.x, (float)a.y, (float)a.ex(), (float)(a.y + 2), line);
            break;
         case 3:
            context.batcher.gradientVBox((float)a.x, (float)(a.ey() - h), (float)a.ex(), (float)a.ey(), fade, strong);
            context.batcher.box((float)a.x, (float)(a.ey() - 2), (float)a.ex(), (float)a.ey(), line);
            break;
         default:
            this.renderDropGlow(context, a);
      }
   }

   private void renderDropGlow(UIContext context, Area a) {
      int strong = BBSSettings.primaryColor(-2013265920);
      int fade = BBSSettings.primaryColor(0);
      int rim = BBSSettings.primaryColor(-16777216);
      int dx = Math.max(1, Math.min((int)((float)a.w * 0.2F), a.w / 2));
      int dy = Math.max(1, Math.min((int)((float)a.h * 0.2F), a.h / 2));
      context.batcher.gradientVBox((float)a.x, (float)a.y, (float)a.ex(), (float)(a.y + dy), strong, fade);
      context.batcher.gradientVBox((float)a.x, (float)(a.ey() - dy), (float)a.ex(), (float)a.ey(), fade, strong);
      context.batcher.gradientHBox((float)a.x, (float)a.y, (float)(a.x + dx), (float)a.ey(), strong, fade);
      context.batcher.gradientHBox((float)(a.ex() - dx), (float)a.y, (float)a.ex(), (float)a.ey(), fade, strong);
      context.batcher.box((float)a.x, (float)a.y, (float)a.ex(), (float)(a.y + 2), rim);
      context.batcher.box((float)a.x, (float)(a.ey() - 2), (float)a.ex(), (float)a.ey(), rim);
      context.batcher.box((float)a.x, (float)a.y, (float)(a.x + 2), (float)a.ey(), rim);
      context.batcher.box((float)(a.ex() - 2), (float)a.y, (float)a.ex(), (float)a.ey(), rim);
   }

   @Environment(EnvType.CLIENT)
   private static class DockStackInfo {
      public final List<String> panelIds;
      public final String activePanelId;
      public final float x;
      public final float y;
      public final float w;
      public final float h;
      public int[] gutter = UIDockLayout.NO_GUTTER;

      public DockStackInfo(List<String> panelIds, String activePanelId, float x, float y, float w, float h) {
         this.panelIds = panelIds;
         this.activePanelId = activePanelId;
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
      }

      public boolean isStacked() {
         return this.panelIds.size() > 1;
      }

      public String getAnchorPanelId() {
         return this.panelIds.isEmpty() ? "" : this.panelIds.get(0);
      }
   }

   @Environment(EnvType.CLIENT)
   private static class LayoutPass {
      public final List<UIDockLayout.DockStackInfo> slots = new ArrayList<>();
      public final List<UIDockLayout.SplitterHandleInfo> handles = new ArrayList<>();
   }

   @Environment(EnvType.CLIENT)
   private static class LayoutSnapshot {
      public final EditorLayoutNode root;
      public final Set<String> hidden;

      public LayoutSnapshot(EditorLayoutNode root, Set<String> hidden) {
         this.root = root;
         this.hidden = hidden;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class SplitterHandleInfo {
      public final EditorLayoutNode.SplitterNode node;
      public final float hx;
      public final float hy;
      public final float hw;
      public final float hh;
      public final float px;
      public final float py;
      public final float pw;
      public final float ph;
      public final boolean horizontal;

      public SplitterHandleInfo(
         EditorLayoutNode.SplitterNode node, float hx, float hy, float hw, float hh, float px, float py, float pw, float ph, boolean horizontal
      ) {
         this.node = node;
         this.hx = hx;
         this.hy = hy;
         this.hw = hw;
         this.hh = hh;
         this.px = px;
         this.py = py;
         this.pw = pw;
         this.ph = ph;
         this.horizontal = horizontal;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class UIDockSlot extends UIElement {
      private final UIDockLayout layout;
      private final String panelId;
      private final UIElement panel;
      private final UIDraggable dragHandle;

      public UIDockSlot(UIDockLayout layout, String panelId, UIElement panel) {
         this.layout = layout;
         this.panelId = panelId;
         this.panel = panel;
         this.dragHandle = layout.createPanelDragHandle(panelId);
         panel.relative(this).x(0.0F).y(0.0F).w(1.0F).h(1.0F);
         this.dragHandle.relative(this).x(0.0F).y(0).w(1.0F).h(20);
         this.dragHandle.context(menu -> layout.fillSlotContextMenu(menu, panelId));
         this.add(new IUIElement[]{panel, this.dragHandle});
      }

      public void setContentInset(int inset) {
         this.panel.y(0.0F, inset).h(1.0F, -inset);
      }

      public boolean isFramed() {
         return !this.layout.isFrameless(this.panelId);
      }

      @Override
      public void render(UIContext context) {
         if (this.isFramed()) {
            this.area.render(context.batcher, BBSSettings.deepSurface());
         }

         super.render(context);
         if (this.isFramed() && BBSSettings.interfaceShadows.get()) {
            int fade = Colors.setA(-16777216, 0.0F);
            Area a = this.area;
            context.batcher.gradientVBox((float)a.x, (float)a.y, (float)a.ex(), (float)(a.y + 4), 1140850688, fade);
            context.batcher.gradientVBox((float)a.x, (float)(a.ey() - 4), (float)a.ex(), (float)a.ey(), fade, 1140850688);
            context.batcher.gradientHBox((float)a.x, (float)a.y, (float)(a.x + 4), (float)a.ey(), 1140850688, fade);
            context.batcher.gradientHBox((float)(a.ex() - 4), (float)a.y, (float)a.ex(), (float)a.ey(), fade, 1140850688);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static class UIDockStackTabs extends UITabStrip {
      private final UIDockLayout layout;
      private String anchorPanelId = "";
      private final List<String> panelIds = new ArrayList<>();
      private String activePanelId;

      public UIDockStackTabs(UIDockLayout layout) {
         super(ScrollDirection.HORIZONTAL);
         this.layout = layout;
         this.fixed();
         this.background(BBSSettings::chromeSurface);
         this.activeEdge(Direction.BOTTOM);
         this.active(() -> this.panelIds.indexOf(this.activePanelId));
         this.hoverLabels(index -> this.layout.getPanelLabel(this.panelIds.get(index)));
      }

      public void configure(UIDockLayout.DockStackInfo info) {
         this.anchorPanelId = info.getAnchorPanelId();
         this.activePanelId = info.activePanelId;
         if (!this.panelIds.equals(info.panelIds)) {
            this.panelIds.clear();
            this.panelIds.addAll(info.panelIds);
            this.removeAll();

            for (String panelId : this.panelIds) {
               UIIcon tab = new UIIcon(this.layout.getDockPanelIcon(panelId), null);
               tab.hoverColor(-1).wh(20, 20);
               this.addTab(tab);
            }
         }

         this.setVisible(info.isStacked());
      }

      public boolean matches(UIDockLayout.DockStackInfo info) {
         return this.anchorPanelId.equals(info.getAnchorPanelId()) && this.panelIds.equals(info.panelIds);
      }

      @Override
      protected boolean pressTab(int index, UIContext context) {
         this.layout.onTabPressed(this.panelIds.get(index), context.mouseX, context.mouseY);
         return true;
      }

      @Override
      protected boolean subMouseReleased(UIContext context) {
         this.layout.onTabsReleased();
         return super.subMouseReleased(context);
      }

      @Override
      protected boolean canShowHoverCard() {
         return this.layout.draggingPanelId == null && this.layout.tabPressPanelId == null;
      }

      @Override
      public void render(UIContext context) {
         if (this.area.isInside(context)) {
            context.requestCursor(221188);
         }

         super.render(context);
      }
   }
}
