package mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.items.FoldState;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.shapes.IKeyframeShapeRenderer;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.shapes.KeyframeShapeRenderers;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scroll;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.renderers.TimelineRulerRenderer;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.KeyframeShape;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class UIKeyframeDopeSheet implements IUIKeyframeGraph {
   private static final int FOLD_BASE_INDENT = 4;
   private static final int FOLD_DEPTH_STEP = 4;
   private static final float TRACK_BAR_ALPHA = 0.3F;
   private static final int LABEL_ARROW_SIZE = 10;
   private static final int LABEL_TEXT_LEFT = 5;
   private static final int LABEL_RIGHT_PAD = 2;
   private static final int LABEL_ICON_SIZE = 16;
   private static final int LABEL_TEXT_ICON_GAP = 3;
   private static final int LABEL_COMPACT_WIDTH = 60;
   private static final int CULL_MARGIN = 20;
   private UIKeyframes keyframes;
   private List<UIKeyframeSheet> sheets = new ArrayList<>();
   private Map<UIKeyframeSheet, Integer> sheetYCache = new HashMap<>();
   private Map<UIKeyframeSheet, Integer> sheetRowCache = new HashMap<>();
   private UIKeyframeSheet lastSheet;
   private final Map<UIKeyframeSheet.Section, Integer> sectionYCache = new LinkedHashMap<>();
   private FoldState<String> folds = new FoldState<>();
   private IKey emptyLabel;
   private IKey emptyHint;
   private Scroll dopeSheet;
   private double trackHeight;

   public static IKeyframeShapeRenderer renderShape(Keyframe frame, UIContext context, class_287 builder, Matrix4f matrix, int x, int y, int offset, int c) {
      KeyframeShape keyframeShape = frame.getStyle().getShape();
      IKeyframeShapeRenderer shape = KeyframeShapeRenderers.SHAPES.get(keyframeShape);
      shape.renderKeyframe(context, builder, matrix, x, y, offset, c);
      return shape;
   }

   public static int keyframeColor(Keyframe frame, UIKeyframeSheet sheet) {
      Color color = frame.getStyle().getColor();
      return color != null ? color.getRGBColor() | 0xFF000000 : sheet.color;
   }

   public static int keyframeCoreColor(Keyframe frame, UIKeyframeSheet sheet, boolean selected) {
      return selected ? -16742145 : (frame.getStyle().isFilled() ? keyframeColor(frame, sheet) : 0) | 0xFF000000;
   }

   public UIKeyframeDopeSheet(UIKeyframes keyframes) {
      this.keyframes = keyframes;
      this.dopeSheet = new Scroll(this.keyframes.area);
      this.dopeSheet.smoothScrolling(() -> !BBSSettings.scrollingDisableSmoothnessInEditors.get());
      this.dopeSheet.wheelScrollStep(() -> (int)this.trackHeight);
      this.setTrackHeight(16.0);
   }

   @Override
   public UIKeyframes getKeyframes() {
      return this.keyframes;
   }

   public double getTrackHeight() {
      return this.trackHeight;
   }

   public void setTrackHeight(double height) {
      this.trackHeight = MathUtils.clamp(height, 8.0, 100.0);
      this.updateScrollSize();
   }

   private void updateScrollSize() {
      this.sheetYCache.clear();
      this.sheetRowCache.clear();
      this.sectionYCache.clear();
      int y = 0;
      int row = 0;

      for (UIKeyframeSheet sheet : this.sheets) {
         if (sheet.section != null && !this.sectionYCache.containsKey(sheet.section)) {
            this.sectionYCache.put(sheet.section, y);
            y += (int)this.trackHeight;
            row++;
         }

         if (this.isVisible(sheet)) {
            this.sheetYCache.put(sheet, y);
            this.sheetRowCache.put(sheet, row);
            y += this.getTrackHeight(sheet);
            row++;
         }
      }

      this.dopeSheet.scrollSize = y + 21;
      this.dopeSheet.clamp();
   }

   public int getTrackHeight(UIKeyframeSheet sheet) {
      return (int)this.trackHeight;
   }

   private boolean isVisible(UIKeyframeSheet sheet) {
      if (sheet.section != null && !this.folds.isExpanded(sheet.section.id())) {
         return false;
      } else {
         for (UIKeyframeSheet parent = sheet.parent; parent != null; parent = parent.parent) {
            if (!this.isUnfolded(parent)) {
               return false;
            }
         }

         return true;
      }
   }

   private boolean isUnfolded(UIKeyframeSheet sheet) {
      return this.folds.isExpanded(sheet.id);
   }

   private int getSheetIndent(UIKeyframeSheet sheet) {
      int depth = sheet.getDepth() + (sheet.section == null ? 0 : 1);
      if (depth == 0) {
         return 0;
      } else {
         int labelWidth = Math.max(1, this.keyframes.getLabelWidth());
         float scale = MathUtils.clamp((float)labelWidth / 120.0F, 0.75F, 1.5F);
         int baseIndent = Math.max(1, Math.round(4.0F * scale));
         int depthStep = Math.max(1, Math.round(4.0F * scale));
         return baseIndent + (depth - 1) * depthStep;
      }
   }

   private boolean hasChildren(UIKeyframeSheet sheet) {
      return !sheet.children.isEmpty();
   }

   private List<UIKeyframeSheet> getInteractiveSheets() {
      List<UIKeyframeSheet> sheets = new ArrayList<>();

      for (UIKeyframeSheet sheet : this.sheets) {
         if (this.isVisible(sheet)) {
            sheets.add(sheet);
         }
      }

      return sheets;
   }

   public Scroll getYAxis() {
      return this.dopeSheet;
   }

   public int getDopeSheetY() {
      return this.keyframes.area.y + 21 - (int)this.dopeSheet.getScroll();
   }

   public int getDopeSheetY(int sheet) {
      return this.getDopeSheetY(this.sheets.get(sheet));
   }

   public int getDopeSheetY(UIKeyframeSheet sheet) {
      Integer y = this.sheetYCache.get(sheet);
      return this.getDopeSheetY() + (y == null ? 0 : y);
   }

   public static boolean isNear(double x, double y, int mouseX, int mouseY, boolean checkOnlyX) {
      return checkOnlyX ? Math.pow((double)mouseX - x, 2.0) < 25.0 : Math.pow((double)mouseX - x, 2.0) + Math.pow((double)mouseY - y, 2.0) < 25.0;
   }

   @Override
   public void resetView() {
      this.keyframes.resetViewX();
   }

   @Override
   public UIKeyframeSheet getLastSheet() {
      List<UIKeyframeSheet> sheets = this.getInteractiveSheets();
      return this.lastSheet != null && sheets.contains(this.lastSheet) ? this.lastSheet : CollectionUtils.getSafe(sheets, 0);
   }

   @Override
   public List<UIKeyframeSheet> getSheets() {
      return this.sheets;
   }

   public void setExpanded(FoldState<String> folds) {
      this.folds = folds == null ? new FoldState<>() : folds;
      this.updateScrollSize();
   }

   public boolean hasSections() {
      return !this.sectionYCache.isEmpty();
   }

   public boolean hasExpandedSections() {
      for (UIKeyframeSheet.Section section : this.sectionYCache.keySet()) {
         if (this.folds.isExpanded(section.id())) {
            return true;
         }
      }

      return false;
   }

   public void setAllSectionsExpanded(boolean expanded) {
      for (UIKeyframeSheet.Section section : this.sectionYCache.keySet()) {
         this.folds.set(section.id(), expanded);
      }

      if (!expanded) {
         for (UIKeyframeSheet sheet : this.sheets) {
            if (sheet.section != null) {
               sheet.selection.clear();
            }
         }
      }

      this.updateScrollSize();
      this.pickSelected();
   }

   public void removeAllSheets() {
      this.sheets.clear();
      this.updateScrollSize();
   }

   public void addSheet(UIKeyframeSheet sheet) {
      this.sheets.add(sheet);
      this.updateScrollSize();
   }

   @Override
   public void clearSelection() {
      for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
         sheet.selection.clear();
      }

      this.pickKeyframe(null);
   }

   @Override
   public void selectAll() {
      for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
         sheet.selection.all();
      }

      this.pickSelected();
   }

   @Override
   public void selectAfter(float tick, int direction) {
      for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
         sheet.selection.after(tick, direction);
      }

      this.pickSelected();
   }

   @Override
   public Keyframe getSelected() {
      for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
         Keyframe first = sheet.selection.getFirst();
         if (first != null) {
            return first;
         }
      }

      return null;
   }

   @Override
   public UIKeyframeSheet getSheet(String id) {
      for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
         if (sheet.id.equals(id)) {
            return sheet;
         }
      }

      return null;
   }

   @Override
   public void removeSelected() {
      for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
         sheet.selection.removeSelected();
      }

      this.pickKeyframe(null);
   }

   @Override
   public void selectByX(int mouseX) {
      for (int i = 0; i < this.sheets.size(); i++) {
         UIKeyframeSheet sheet = this.sheets.get(i);
         List keyframes = sheet.channel.getKeyframes();

         for (int j = 0; j < keyframes.size(); j++) {
            Keyframe keyframe = (Keyframe)keyframes.get(j);
            int x = this.keyframes.toGraphX((double)keyframe.getTick());
            int y = this.getDopeSheetY(sheet) + this.getTrackHeight(sheet) / 2;
            if (isNear((double)x, (double)y, mouseX, 0, true)) {
               sheet.selection.add(j);
            }
         }
      }

      this.pickSelected();
   }

   @Override
   public void selectInArea(Area area) {
      List<UIKeyframeSheet> sheets = this.getInteractiveSheets();

      for (int i = 0; i < sheets.size(); i++) {
         UIKeyframeSheet sheet = sheets.get(i);
         List keyframes = sheet.channel.getKeyframes();

         for (int j = 0; j < keyframes.size(); j++) {
            Keyframe keyframe = (Keyframe)keyframes.get(j);
            int x = this.keyframes.toGraphX((double)keyframe.getTick());
            int y = this.getDopeSheetY(sheet) + this.getTrackHeight(sheet) / 2;
            if (area.isInside(x, y)) {
               sheet.selection.add(j);
            }
         }
      }

      this.pickSelected();
   }

   @Override
   public UIKeyframeSheet getSheet(int mouseY) {
      int relY = mouseY - this.getDopeSheetY();

      for (Entry<UIKeyframeSheet, Integer> entry : this.sheetYCache.entrySet()) {
         int y = entry.getValue();
         if (relY >= y && relY < y + this.getTrackHeight(entry.getKey())) {
            return entry.getKey();
         }
      }

      return null;
   }

   @Override
   public boolean addKeyframe(int mouseX, int mouseY) {
      return this.addKeyframeAt(this.keyframes.fromGraphCursor(mouseX), mouseY);
   }

   @Override
   public boolean addKeyframeAt(float tick, int mouseY) {
      UIKeyframeSheet sheet = this.getSheet(mouseY);
      if (sheet != null) {
         this.addKeyframeManually(sheet, tick, null);
      }

      return sheet != null;
   }

   @Override
   public Pair<Keyframe, KeyframeType> findKeyframe(int mouseX, int mouseY) {
      UIKeyframeSheet sheet = this.getSheet(mouseY);
      if (sheet == null) {
         return null;
      } else {
         List keyframes = sheet.channel.getKeyframes();

         for (int j = 0; j < keyframes.size(); j++) {
            Keyframe keyframe = (Keyframe)keyframes.get(j);
            int x = this.keyframes.toGraphX((double)keyframe.getTick());
            int y = this.getDopeSheetY(sheet) + this.getTrackHeight(sheet) / 2;
            if (isNear((double)x, (double)y, mouseX, mouseY, false)) {
               return new Pair<>(keyframe, KeyframeType.REGULAR);
            }
         }

         return null;
      }
   }

   @Override
   public void onCallback(Keyframe keyframe) {
      UIKeyframeSheet sheet = this.getSheet(keyframe);
      if (sheet != null) {
         this.lastSheet = sheet;
      }
   }

   @Override
   public void selectKeyframe(Keyframe keyframe) {
      this.clearSelection();
      UIKeyframeSheet sheet = this.getSheet(keyframe);
      if (sheet != null) {
         sheet.selection.add(keyframe);
         this.pickKeyframe(keyframe);
         double x = (double)keyframe.getTick();
         Integer sheetY = this.sheetYCache.get(sheet);
         int y = (sheetY == null ? 0 : sheetY) + 21;
         this.keyframes.getXAxis().shiftIntoMiddle(x);
         this.dopeSheet.scrollTo((double)((int)((double)y - ((double)this.dopeSheet.area.h - this.trackHeight) / 2.0)));
      }
   }

   @Override
   public void resize() {
      this.dopeSheet.clamp();
   }

   @Override
   public boolean mouseClicked(UIContext context) {
      if (this.dopeSheet.mouseClicked(context)) {
         return true;
      } else if (context.mouseButton == 0 && this.keyframes.area.isInside(context)) {
         return context.mouseX > this.keyframes.area.x + this.keyframes.getLabelWidth() ? false : this.clickSheets(context);
      } else {
         return false;
      }
   }

   private boolean clickSheets(UIContext context) {
      int labelWidth = this.keyframes.getLabelWidth();

      for (Entry<UIKeyframeSheet.Section, Integer> entry : this.sectionYCache.entrySet()) {
         int sectionY = this.getDopeSheetY() + entry.getValue();
         if (context.mouseY >= sectionY && context.mouseY < sectionY + (int)this.trackHeight) {
            UIKeyframeSheet.Section section = entry.getKey();
            boolean expanded = !this.folds.isExpanded(section.id());
            this.folds.set(section.id(), expanded);

            for (UIKeyframeSheet sheet : this.sheets) {
               if (section.equals(sheet.section) && !expanded) {
                  sheet.selection.clear();
               }
            }

            this.updateScrollSize();
            this.pickSelected();
            return true;
         }
      }

      for (UIKeyframeSheet sheetx : this.sheets) {
         if (this.isVisible(sheetx)) {
            int height = this.getTrackHeight(sheetx);
            int y = this.getDopeSheetY(sheetx);
            if (context.mouseY >= y && context.mouseY < y + height) {
               if (this.hasChildren(sheetx) && this.isFoldToggleHit(context, sheetx, y, labelWidth)) {
                  this.toggleFold(sheetx, Window.isShiftPressed());
                  return true;
               }

               this.addKeyframeManually(sheetx, this.keyframes.getTick(), null);
               return true;
            }
         }
      }

      return false;
   }

   private void toggleFold(UIKeyframeSheet sheet, boolean branch) {
      boolean unfold = !this.isUnfolded(sheet);
      this.setFolded(sheet, unfold, branch);
      this.updateScrollSize();
   }

   private void setFolded(UIKeyframeSheet sheet, boolean unfold, boolean branch) {
      this.folds.set(sheet.id, unfold);
      if (!unfold) {
         sheet.selection.clear();
      }

      if (!branch) {
         if (!unfold) {
            clearSelectionBelow(sheet);
         }
      } else {
         for (UIKeyframeSheet child : sheet.children) {
            this.setFolded(child, unfold, true);
         }
      }
   }

   private static void clearSelectionBelow(UIKeyframeSheet sheet) {
      for (UIKeyframeSheet child : sheet.children) {
         child.selection.clear();
         clearSelectionBelow(child);
      }
   }

   @Override
   public void mouseReleased(UIContext context) {
      this.dopeSheet.mouseReleased(context);
   }

   @Override
   public void mouseScrolled(UIContext context) {
      if (context.mouseWheelHorizontal != 0.0) {
         this.keyframes.panTime(context.mouseWheelHorizontal);
      } else if (Window.isShiftPressed() && !Window.isCtrlPressed()) {
         this.dopeSheet.mouseScroll(context);
      } else if (Window.isAltPressed() && context.mouseWheel != 0.0) {
         if (this.getSelected() != null) {
            float delta = (float)(context.mouseWheel * 1.0);
            this.moveSelectedBy(delta, true);
         } else {
            this.setTrackHeight(this.trackHeight - context.mouseWheel);
         }
      } else if (context.mouseWheel != 0.0) {
         this.keyframes.zoomTimeAt(context, context.mouseWheel);
      }
   }

   @Override
   public void handleMouse(UIContext context, int lastX, int lastY) {
      this.dopeSheet.drag(context);
      if (this.keyframes.isNavigating()) {
         this.keyframes.dragTimeBy(context.mouseX - lastX);
         this.dopeSheet.scrollBy((double)(-(context.mouseY - lastY)));
      }
   }

   @Override
   public void dragKeyframes(UIContext context, Pair<Keyframe, KeyframeType> type, int originalX, int originalY, float originalT, Object originalV) {
      float offset = (float)(this.keyframes.fromGraphX(originalX) - (double)originalT);
      float tick = (float)this.keyframes.fromGraphX(context.mouseX) - offset;
      if (this.keyframes.isSnappingToTicks()) {
         tick = (float)Math.round(this.keyframes.fromGraphX(context.mouseX) - (double)offset);
      }

      this.setTick(tick, false);
      this.keyframes.triggerChange();
   }

   @Override
   public void render(UIContext context) {
      this.renderGrid(context);
      this.renderGraph(context);
      this.renderTimelineGrid(context);
      this.renderPreviewHints(context);
      this.renderEmptyState(context);
   }

   public void setEmptyState(IKey label, IKey hint) {
      this.emptyLabel = label;
      this.emptyHint = hint;
   }

   private void renderEmptyState(UIContext context) {
      if (this.emptyLabel != null && this.sheets.isEmpty()) {
         Area area = this.keyframes.graphArea;
         FontRenderer font = context.batcher.getFont();
         int w = (int)((float)area.w / 1.5F);
         int x = area.mx() - w / 2;
         int y = area.my() - font.getHeight();
         context.batcher.wallText(this.emptyLabel.get(), x, y, Colors.setA(-1, 0.5F), w, 12, 0.5F, 0.0F, true);
         if (this.emptyHint != null) {
            context.batcher.wallText(this.emptyHint.get(), x, y + font.getHeight() + 6, Colors.setA(-1, 0.25F), w, 12, 0.5F, 0.0F, true);
         }
      }
   }

   private void renderTimelineGrid(UIContext context) {
      if (BBSSettings.editorTimelineGrid.get()) {
         Area area = this.keyframes.graphArea;
         int ht = (int)this.keyframes.fromGraphX(area.x);
         TimelineRulerRenderer.renderGrid(
            context,
            area,
            TimelineRulerRenderer.getRulerBottom(area),
            Math.max(ht, 0),
            this.keyframes.getDuration(),
            this.keyframes::toGraphX,
            TimeUtils::formatTime
         );
      }
   }

   protected void renderGrid(UIContext context) {
      Area area = this.keyframes.graphArea;
      int ht = (int)this.keyframes.fromGraphX(area.x);
      int duration = this.keyframes.getDuration();
      TimelineRulerRenderer.render(context, area, Math.max(ht, 0), duration, this.keyframes::toGraphX, TimeUtils::formatTime, this.keyframes::renderRuler);
   }

   private void renderPreviewHints(UIContext context) {
      Area area = this.keyframes.graphArea;
      if (area.isInside(context)) {
         if (this.keyframes.isStacking()) {
            List<UIKeyframeSheet> sheets = new ArrayList<>();
            float currentTick = (float)this.keyframes.fromGraphX(context.mouseX);

            for (UIKeyframeSheet sheet : this.getInteractiveSheets()) {
               if (sheet.selection.hasAny()) {
                  sheets.add(sheet);
               }
            }

            for (UIKeyframeSheet current : sheets) {
               List<Keyframe> selected = current.selection.getSelected();
               float mmin = 2.1474836E9F;
               float mmax = -2.1474836E9F;

               for (Keyframe keyframe : selected) {
                  mmin = Math.min(keyframe.getTick(), mmin);
                  mmax = Math.max(keyframe.getTick(), mmax);
               }

               float length = mmax - mmin + this.keyframes.getStackOffset();
               int times = (int)Math.max(1.0, Math.ceil((double)((currentTick - mmax) / length)));
               float x = 0.0F;

               for (int i = 0; i < times; i++) {
                  for (Keyframe keyframe : selected) {
                     float tick = mmax + this.keyframes.getStackOffset() + (keyframe.getTick() - mmin) + x;
                     this.renderPreviewKeyframe(context, current, (double)tick, 16777011);
                  }

                  x += length;
               }
            }
         } else if (Window.isCtrlPressed() && !this.keyframes.isDuplicatingAtPlayhead()) {
            UIKeyframeSheet sheetx = this.getSheet(context.mouseY);
            if (sheetx != null) {
               float tick = this.keyframes.getCreationTick(context);
               this.renderPreviewKeyframe(context, sheetx, (double)tick, -1);
            }
         } else if (Window.isAltPressed() && !Window.isShiftPressed()) {
            List<UIKeyframeSheet> sheets = new ArrayList<>();
            boolean atPlayhead = this.keyframes.isDuplicatingAtPlayhead();
            float tick = this.keyframes.getDuplicationTick(context);

            for (UIKeyframeSheet sheetx : atPlayhead ? this.getSheets() : this.getInteractiveSheets()) {
               if (sheetx.selection.hasAny()) {
                  sheets.add(sheetx);
               }
            }

            if (sheets.size() == 1 && !atPlayhead) {
               UIKeyframeSheet current = sheets.get(0);
               UIKeyframeSheet hovered = this.getSheet(context.mouseY);
               if (hovered == null || current.channel.getFactory() != hovered.channel.getFactory()) {
                  return;
               }

               List<Keyframe> selected = current.selection.getSelected();

               for (int i = 0; i < selected.size(); i++) {
                  Keyframe first = selected.get(0);
                  Keyframe keyframe = selected.get(i);
                  this.renderPreviewKeyframe(context, hovered, (double)(tick + (keyframe.getTick() - first.getTick())), 16777011);
               }
            } else {
               float min = Float.MAX_VALUE;

               for (UIKeyframeSheet sheetxx : sheets) {
                  for (Keyframe keyframe : sheetxx.selection.getSelected()) {
                     min = Math.min(min, keyframe.getTick());
                  }
               }

               for (UIKeyframeSheet sheetxx : sheets) {
                  if (this.isVisible(sheetxx)) {
                     List<Keyframe> selected = sheetxx.selection.getSelected();

                     for (int i = 0; i < selected.size(); i++) {
                        Keyframe keyframe = selected.get(i);
                        this.renderPreviewKeyframe(context, sheetxx, (double)(tick + (keyframe.getTick() - min)), 16777011);
                     }
                  }
               }
            }
         }
      }
   }

   private void renderPreviewKeyframe(UIContext context, UIKeyframeSheet sheet, double tick, int color) {
      int x = this.keyframes.toGraphX(tick);
      int y = this.getDopeSheetY(sheet) + this.getTrackHeight(sheet) / 2;
      float a = (float)Math.sin((double)context.getTickTransition() / 2.0) * 0.1F + 0.5F;
      int r = 4;
      context.batcher.box((float)(x - r), (float)(y - r), (float)(x + r), (float)(y + r), Colors.setA(color, a));
   }

   protected void renderGraph(UIContext context) {
      if (!this.sheets.isEmpty()) {
         Area area = this.keyframes.graphArea;
         int rulerBottom = TimelineRulerRenderer.getRulerBottom(area);
         Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
         class_287 builder = null;
         context.batcher.clipBox(area.x, rulerBottom, area.ex(), area.ey(), context);
         this.renderSheets(context, builder, matrix, area);
         this.renderOutOfRangeShading(context, builder, matrix, area);
         context.batcher.unclip(context);
      }
   }

   private void renderOutOfRangeShading(UIContext context, class_287 builder, Matrix4f matrix, Area area) {
      int timelineBottom = TimelineRulerRenderer.getTimelineBottom(area);
      int contentY = Math.min(area.ey(), timelineBottom);
      if (contentY < area.ey()) {
         int startX = this.keyframes.toGraphX(0.0);
         if (startX > area.x) {
            int leftEx = Math.min(startX, area.ex());
            context.batcher.box((float)area.x, (float)contentY, (float)leftEx, (float)area.ey(), BBSSettings.sunkenSurface());
         }

         int endX = this.keyframes.toGraphX((double)this.keyframes.getDuration());
         if (endX < area.ex()) {
            int rightX = Math.max(endX, area.x);
            context.batcher.box((float)rightX, (float)contentY, (float)area.ex(), (float)area.ey(), BBSSettings.sunkenSurface());
         }
      }
   }

   private void renderLabels(UIContext context) {
      Area area = this.keyframes.area;
      int w = this.keyframes.getLabelWidth();
      context.batcher.clipBox(area.x, area.y, area.x + w, area.ey(), context);

      for (Entry<UIKeyframeSheet.Section, Integer> entry : this.sectionYCache.entrySet()) {
         UIKeyframeSheet.Section section = entry.getKey();
         int sy = this.getDopeSheetY() + entry.getValue();
         int height = (int)this.trackHeight;
         if (sy + height >= area.y && sy <= area.ey()) {
            boolean hover = area.isInside(context) && context.mouseY >= sy && context.mouseY < sy + height;
            RowStyle.row(context.batcher, area.x, sy, w, height, section.color(), true, hover, false);
            Icon icon = section.icon();
            boolean hasIcon = icon != null && height >= 12;
            int iconX = area.x + w - 2 - 16;
            this.renderFoldArrow(context, (float)this.getArrowX(area.x, w, hasIcon) + 5.0F, (float)(sy + height / 2), this.folds.isExpanded(section.id()));
            if (hasIcon) {
               context.batcher.icon(icon, (float)iconX, (float)(sy + (height - icon.h) / 2));
            }

            if (w > 60) {
               FontRenderer font = context.batcher.getFont();
               int right = (hasIcon ? iconX - 3 : area.x + w - 2) - 10;
               String title = font.limitToWidth(section.title().get(), Math.max(0, right - area.x - 5));
               context.batcher.textShadow(title, (float)(area.x + 5), (float)(sy + (height - font.getHeight()) / 2), -1);
            }
         }
      }

      for (UIKeyframeSheet sheet : this.sheets) {
         if (this.isVisible(sheet)) {
            this.renderSheetLabel(context, area, sheet, this.getDopeSheetY(sheet), w);
         }
      }

      context.batcher.unclip(context);
   }

   private void renderSheetLabel(UIContext context, Area area, UIKeyframeSheet sheet, int y, int w) {
      int height = this.getTrackHeight(sheet);
      if (y + height >= area.y && y <= area.ey()) {
         boolean hover = area.isInside(context) && context.mouseY >= y && context.mouseY < y + height;
         int my = y + height / 2;
         int lx = area.x;
         RowStyle.row(context.batcher, lx, y, w, height, sheet.color, false, hover, false);
         Icon icon = sheet.getIcon();
         boolean hasIcon = icon != null && (double)height >= 12.0;
         boolean foldable = this.hasChildren(sheet);
         int iconX = lx + w - 2 - 16;
         if (foldable) {
            this.renderFoldArrow(context, (float)this.getArrowX(lx, w, hasIcon) + 5.0F, (float)my, this.isUnfolded(sheet));
         }

         if (w > 60) {
            FontRenderer font = context.batcher.getFont();
            int textColor = hover ? -1 : Colors.setA(-1, 0.75F);
            int textX = lx + 5 + this.getSheetIndent(sheet);
            int textRight = hasIcon ? iconX - 3 : lx + w - 2;
            if (foldable) {
               textRight -= 10;
            }

            String title = font.limitToWidth(sheet.title.get(), Math.max(0, textRight - textX));
            context.batcher.textShadow(title, (float)textX, (float)(my - font.getHeight() / 2), textColor);
         }

         if (hasIcon) {
            context.batcher.icon(icon, (float)iconX, (float)(my - icon.h / 2));
         }
      }
   }

   private void renderSheets(UIContext context, class_287 builder, Matrix4f matrix, Area area) {
      if (area.isInside(context)) {
         for (Entry<UIKeyframeSheet.Section, Integer> entry : this.sectionYCache.entrySet()) {
            int y = this.getDopeSheetY() + entry.getValue();
            int height = (int)this.trackHeight;
            if (context.mouseY >= y && context.mouseY < y + height) {
               context.batcher.box((float)area.x, (float)y, (float)area.ex(), (float)(y + height), Colors.setA(entry.getKey().color(), 0.12F));
               break;
            }
         }
      }

      for (UIKeyframeSheet sheet : this.sheets) {
         if (this.isVisible(sheet)) {
            this.renderSheet(context, builder, matrix, area, sheet, this.getDopeSheetY(sheet));
         }
      }
   }

   private void renderSheet(UIContext context, class_287 builder, Matrix4f matrix, Area area, UIKeyframeSheet sheet, int y) {
      if (this.isVisible(sheet)) {
         int height = this.getTrackHeight(sheet);
         if (y + height >= area.y && y <= area.ey()) {
            List keyframes = sheet.channel.getKeyframes();
            boolean hover = area.isInside(context) && context.mouseY >= y && context.mouseY < y + height;
            int my = y + height / 2;
            int bh = Math.max(2, height);
            int row = this.sheetRowCache.getOrDefault(sheet, 0);
            int trackWidth = BBSSettings.editorTrackWidth.get();
            int surface = row % 2 == 0 ? BBSSettings.deepSurface() : BBSSettings.baseSurface();
            context.batcher.box((float)area.x, (float)y, (float)area.ex(), (float)(y + bh), surface);
            if (hover) {
               context.batcher.box((float)area.x, (float)y, (float)area.ex(), (float)(y + bh), Colors.setA(sheet.color, 0.12F));
            }

            builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
            int cullMinX = area.x - 20;
            int cullMaxX = area.ex() + 20;

            for (int j = 1; j < keyframes.size(); j++) {
               Keyframe previous = (Keyframe)keyframes.get(j - 1);
               Keyframe frame = (Keyframe)keyframes.get(j);
               int c = Colors.setA(sheet.color, 0.3F);
               int xx = this.keyframes.toGraphX((double)previous.getTick());
               int xxx = this.keyframes.toGraphX((double)frame.getTick());
               if (xxx >= cullMinX) {
                  if (xx > cullMaxX) {
                     break;
                  }

                  if (previous.getFactory().compare(previous.getValue(), frame.getValue())) {
                     int w = trackWidth + 2;
                     context.batcher
                        .fillRect(
                           builder,
                           matrix,
                           (float)xx,
                           (float)(my - w / 2),
                           (float)(this.keyframes.toGraphX((double)frame.getTick()) - xx),
                           (float)w,
                           c,
                           c,
                           c,
                           c
                        );
                  }

                  if (Math.abs(xxx - xx) < 5) {
                     c = Colors.setA(sheet.color, 0.5F);
                     context.batcher.fillRect(builder, matrix, (float)(xx - 2), (float)(my + trackWidth / 2 + 4), (float)(xxx - xx + 4), 2.0F, c, c, c, c);
                  }
               }
            }

            this.renderMotionShiftBars(context, builder, matrix, area, sheet, my, trackWidth + 2);
            int forcedIndex = 0;

            for (int jx = 0; jx < keyframes.size(); jx++) {
               Keyframe frame = (Keyframe)keyframes.get(jx);
               float tick = frame.getTick();
               int x1 = this.keyframes.toGraphX((double)tick);
               int x2 = this.keyframes.toGraphX((double)(tick + frame.getDuration()));
               if (x1 > cullMaxX) {
                  break;
               }

               if (x1 != x2) {
                  if (Math.max(x1, x2) >= cullMinX) {
                     int y1 = my - 8 + (forcedIndex % 2 == 1 ? -4 : 0);
                     int color = sheet.selection.has(jx) ? -1 : Colors.setA(Colors.mulRGB(sheet.color, 0.9F), 0.75F);
                     context.batcher.fillRect(builder, matrix, (float)x1, (float)(y1 - 2), 1.0F, 5.0F, color, color, color, color);
                     context.batcher.fillRect(builder, matrix, (float)x2, (float)(y1 - 2), 1.0F, 5.0F, color, color, color, color);
                     context.batcher.fillRect(builder, matrix, (float)(x1 + 1), (float)y1, (float)(x2 - x1), 1.0F, color, color, color, color);
                  }

                  forcedIndex++;
               }
            }

            RenderSystem.enableBlend();
            RenderSystem.setShader(class_757::method_34540);
            class_9801 __bbsBuilt = builder.method_60794();
            if (__bbsBuilt != null) {
               class_286.method_43433(__bbsBuilt);
            }
         }
      }
   }

   private void renderMotionShiftBars(UIContext context, class_287 builder, Matrix4f matrix, Area area, UIKeyframeSheet sheet, int y, int width) {
      boolean shifted = false;

      for (Object entry : sheet.channel.getKeyframes()) {
         Keyframe<?> key = (Keyframe<?>)entry;
         if (key.getMotionShift() != 0.0F && key.supportsMotionShift()) {
            shifted = true;
            break;
         }
      }

      if (shifted) {
         Keyframe<?> previousA = null;
         Keyframe<?> previousB = null;
         boolean same = false;

         for (int x = area.x; x < area.ex(); x += 2) {
            int end = Math.min(x + 2, area.ex());
            float tick = (float)this.keyframes.fromGraphX((x + end) / 2);
            KeyframeSegment<?> segment = sheet.channel.find(tick);
            if (segment != null && !segment.isSame() && segment.a.getMotionShift() != 0.0F && segment.a.supportsMotionShift()) {
               if (segment.a != previousA || segment.b != previousB) {
                  previousA = segment.a;
                  previousB = segment.b;
                  same = segment.a.getFactory().compare(segment.a.getValue(), segment.b.getValue());
               }

               if (!same) {
                  float shift = segment.a.getMotionShift();
                  float start = segment.a.getTick() + segment.timeOffset;
                  float finish = segment.b.getTick() + segment.timeOffset;
                  float midpoint = start + segment.duration * (0.5F + shift);
                  int left = Math.max(x, this.keyframes.toGraphX(shift > 0.0F ? (double)start : (double)midpoint));
                  int right = Math.min(end, this.keyframes.toGraphX(shift > 0.0F ? (double)Math.min(midpoint, finish) : (double)finish));
                  if (right > left) {
                     float alpha = 0.3F * Math.min(1.0F, Math.abs(shift) / 0.49F);
                     if (!(alpha < 0.003921569F)) {
                        int color = Colors.setA(sheet.color, alpha);
                        context.batcher
                           .fillRect(builder, matrix, (float)left, (float)(y - width / 2), (float)(right - left), (float)width, color, color, color, color);
                     }
                  }
               }
            }
         }
      }
   }

   private void renderSheetKeyframeShapes(UIContext context, class_287 builder, Matrix4f matrix, Area area, UIKeyframeSheet sheet, int y) {
      if (this.isVisible(sheet)) {
         int height = this.getTrackHeight(sheet);
         if (y + height >= area.y && y <= area.ey()) {
            List keyframes = sheet.channel.getKeyframes();
            int my = y + height / 2;
            int forcedIndex = 0;
            int cullMinX = area.x - 20;
            int cullMaxX = area.ex() + 20;

            for (int j = 0; j < keyframes.size(); j++) {
               Keyframe frame = (Keyframe)keyframes.get(j);
               float tick = frame.getTick();
               int x1 = this.keyframes.toGraphX((double)tick);
               int x2 = this.keyframes.toGraphX((double)(tick + frame.getDuration()));
               if (x1 > cullMaxX) {
                  break;
               }

               if (Math.max(x1, x2) >= cullMinX) {
                  if (x1 != x2) {
                     forcedIndex++;
                  }

                  boolean isPointHover = isNear((double)x1, (double)my, context.mouseX, context.mouseY, Window.isAltPressed() && Window.isShiftPressed());
                  boolean toRemove = this.keyframes.isRemovingKeyframe() && isPointHover;
                  if (this.keyframes.isSelecting()) {
                     isPointHover = isPointHover || this.keyframes.getGrabbingArea(context).isInside(x1, my);
                  }

                  int kc = keyframeColor(frame, sheet);
                  int c = (!sheet.selection.has(j) && !isPointHover ? kc : -1) | 0xFF000000;
                  if (toRemove) {
                     c = -49063;
                  }

                  int pointOffset = toRemove ? 4 : 3;
                  renderShape(frame, context, builder, matrix, x1, my, pointOffset, c);
               }
            }

            for (int j = 0; j < keyframes.size(); j++) {
               Keyframe framex = (Keyframe)keyframes.get(j);
               int mx = this.keyframes.toGraphX((double)framex.getTick());
               if (mx >= cullMinX) {
                  if (mx > cullMaxX) {
                     break;
                  }

                  int mc = keyframeCoreColor(framex, sheet, sheet.selection.has(j));
                  IKeyframeShapeRenderer shapeResult = renderShape(framex, context, builder, matrix, mx, my, 2, mc);
                  shapeResult.renderKeyframeBackground(context, builder, matrix, mx, my, 2, mc);
               }
            }
         }
      }
   }

   private void renderSheetsTopmostKeyframes(UIContext context, class_287 builder, Matrix4f matrix, Area area) {
      for (UIKeyframeSheet sheet : this.sheets) {
         if (this.isVisible(sheet)) {
            this.renderSheetKeyframeShapes(context, builder, matrix, area, sheet, this.getDopeSheetY(sheet));
         }
      }
   }

   private void renderSectionKeyframes(UIContext context, class_287 builder, Matrix4f matrix, Area area) {
      for (UIKeyframeSheet sheet : this.sheets) {
         Integer offset = this.sectionYCache.get(sheet.section);
         if (offset != null) {
            int y = this.getDopeSheetY() + offset + (int)this.trackHeight / 2;
            if (y + 3 >= area.y && y - 3 <= area.ey()) {
               for (int i = 0; i < sheet.channel.getKeyframes().size(); i++) {
                  Keyframe frame = (Keyframe)sheet.channel.getKeyframes().get(i);
                  int x = this.keyframes.toGraphX((double)frame.getTick());
                  if (x >= area.x - 20) {
                     if (x > area.ex() + 20) {
                        break;
                     }

                     int color = sheet.section.color() | 0xFF000000;
                     context.batcher.fillRect(builder, matrix, (float)(x - 3), (float)(y - 3), 6.0F, 6.0F, color, color, color, color);
                  }
               }
            }
         }
      }
   }

   @Override
   public void renderTopmostKeyframes(UIContext context) {
      if (!this.sheets.isEmpty()) {
         Area area = this.keyframes.graphArea;
         int rulerBottom = TimelineRulerRenderer.getRulerBottom(area);
         Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
         context.batcher.clipBox(area.x, rulerBottom, area.ex(), area.ey(), context);
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         this.renderSectionKeyframes(context, builder, matrix, area);
         this.renderSheetsTopmostKeyframes(context, builder, matrix, area);
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }

         context.batcher.unclip(context);
      }
   }

   private int getArrowX(int labelX, int labelWidth, boolean hasIcon) {
      int iconX = labelX + labelWidth - 2 - 16;
      return hasIcon ? iconX - 10 : iconX + 3;
   }

   private void renderFoldArrow(UIContext context, float cx, float cy, boolean unfolded) {
      class_4587 matrices = context.batcher.getContext().method_51448();
      matrices.method_22903();
      matrices.method_46416(cx, cy, 0.0F);
      matrices.method_49278(class_7833.field_40718.rotationDegrees(unfolded ? 90.0F : 0.0F), 0.0F, 0.0F, 0.0F);
      context.batcher.icon(Icons.ARROW_SMALL, -1, 0.0F, 0.0F, 0.5F, 0.5F);
      matrices.method_22909();
   }

   private boolean isFoldToggleHit(UIContext context, UIKeyframeSheet sheet, int y, int labelWidth) {
      int height = this.getTrackHeight(sheet);
      boolean hasIcon = sheet.getIcon() != null && (double)height >= 12.0;
      int x = this.getArrowX(this.keyframes.area.x, labelWidth, hasIcon);
      int right = this.keyframes.area.x + labelWidth - 2;
      return context.mouseX >= x && context.mouseX < right && context.mouseY >= y && context.mouseY < y + height;
   }

   @Override
   public void postRender(UIContext context) {
      if (!this.sheets.isEmpty()) {
         this.renderLabels(context);
      }

      this.dopeSheet.renderScrollbar(context.batcher);
   }

   @Override
   public void saveState(MapType extra) {
      extra.putDouble("track_height", this.trackHeight);
      extra.putDouble("scroll", this.dopeSheet.getScroll());
   }

   @Override
   public void restoreState(MapType extra) {
      this.setTrackHeight(extra.getDouble("track_height"));
      this.dopeSheet.setScroll(extra.getDouble("scroll"));
   }
}
