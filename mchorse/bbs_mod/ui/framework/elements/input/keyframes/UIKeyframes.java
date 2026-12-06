package mchorse.bbs_mod.ui.framework.elements.input.keyframes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.math.Operation;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.IUIKeyframeGraph;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.KeyframeType;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeGraph;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.overlays.UIKeyframeStyleOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.overlays.UITrackStyleOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.UIDraggable;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelineCanvas;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scroll;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.presets.UICopyPasteController;
import mchorse.bbs_mod.ui.utils.renderers.TimelineRulerRenderer;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.presets.PresetManager;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIKeyframes extends UITimelineCanvas {
   private int dragging = -1;
   private boolean scrubbing;
   private boolean controlFirst;
   private Pair<Keyframe, KeyframeType> draggingData;
   private boolean scaling;
   private float scalingAnchor;
   private Map<Keyframe, Float> scaleTicks = new HashMap<>();
   private boolean single;
   private boolean stacking;
   private float stackOffset;
   private float originalT;
   private Object originalV;
   private Runnable changeCallback;
   private final UIKeyframeLoops loops = new UIKeyframeLoops(this);
   private final UIKeyframeMotionShift motionShift = new UIKeyframeMotionShift(this);
   public final Area graphArea = new Area();
   private final UIKeyframeDopeSheet dopeSheet = new UIKeyframeDopeSheet(this);
   private IUIKeyframeGraph currentGraph = this.dopeSheet;
   private final Consumer<Keyframe> callback;
   private Consumer<UIContext> backgroundRender;
   private Consumer<UIContext> rulerRender;
   private Supplier<Integer> duration;
   private UIKeyframes.SheetCache cache;
   private UICopyPasteController copyPasteController;
   private UIDraggable labelResizer;
   public static final int LABEL_WIDTH_DEFAULT = 120;

   public UIKeyframes(Consumer<Keyframe> callback) {
      this.xAxis.area = this.graphArea;
      this.callback = callback;
      this.tooltip = new UIKeyframePreviewTooltip(this);
      this.labelResizer = new UIDraggable(context -> {
         int w = context.mouseX - this.area.x;
         BBSSettings.editorLayoutSettings.setKeyframeLabelWidth(w);
         this.resize();

         for (UIElement p = this.getParent(); p != null; p = p.getParent()) {
            p.resize();
         }
      });
      this.labelResizer.hoverOnly().cursors(221189, 221189);
      this.add(this.labelResizer);
      this.copyPasteController = new UICopyPasteController(PresetManager.KEYFRAMES, "_CopyKeyframes")
         .supplier(this::serializeKeyframes)
         .consumer((data, mouseX, mouseY) -> {
            double offset = BBSSettings.editorSnapToTicks.get() ? (double)Math.round(this.fromGraphX(mouseX)) : this.fromGraphX(mouseX);
            this.pasteKeyframes(parseKeyframes(data), (float)offset, mouseY);
         })
         .canCopy(() -> this.currentGraph.getSelected() != null)
         .labels(UIKeys.KEYFRAMES_CONTEXT_COPY, UIKeys.KEYFRAMES_CONTEXT_PASTE);
      this.context(
         menu -> {
            UIContext context = this.getContext();
            int mouseX = context.mouseX;
            int mouseY = context.mouseY;
            boolean hasSelected = this.currentGraph.getSelected() != null;
            this.copyPasteController.install(menu, context, mouseX, mouseY);
            this.loops.menu(menu, context);
            menu.icon(MenuVerb.REMOVE, () -> this.currentGraph.removeSelected()).label(UIKeys.KEYFRAMES_CONTEXT_REMOVE).enabled(hasSelected);
            UIKeyframeSheet hovered = this.currentGraph.getSheet(mouseY);
            if (!this.single) {
               if (this.isEditing()) {
                  menu.action(Icons.CLOSE, UIKeys.KEYFRAMES_CONTEXT_EXIT_TRACK, () -> this.editSheet(null));
               } else if (hovered != null && KeyframeFactories.isNumeric(hovered.channel.getFactory())) {
                  menu.action(Icons.EDIT, UIKeys.KEYFRAMES_CONTEXT_EDIT_TRACK.format(hovered.id), () -> this.editSheet(hovered));
               }
            }

            if (hovered != null) {
               menu.action(
                  Icons.BUCKET,
                  UIKeys.KEYFRAMES_CONTEXT_TRACK_STYLE,
                  () -> UIOverlay.addOverlay(this.getContext(), new UITrackStyleOverlayPanel(hovered, this::refreshTrackStyles), 220, 160)
               );
            }

            if (hasSelected) {
               menu.action(Icons.SHAPES, UIKeys.KEYFRAMES_CONTEXT_KEYFRAME_STYLE, this::editKeyframeStyle);
            }

            menu.action(Icons.SEARCH, UIKeys.KEYFRAMES_CONTEXT_ADJUST_VALUES, () -> this.adjustValues());
            menu.action(Icons.ARROW_LEFT, UIKeys.KEYFRAMES_KEYS_SELECT_LEFT, () -> this.selectAfter(mouseX, mouseY, -1));
            menu.action(Icons.ARROW_RIGHT, UIKeys.KEYFRAMES_KEYS_SELECT_RIGHT, () -> this.selectAfter(mouseX, mouseY, 1));
            menu.action(Icons.MAXIMIZE, UIKeys.KEYFRAMES_CONTEXT_MAXIMIZE, this::resetView);
            menu.action(Icons.FULLSCREEN, UIKeys.KEYFRAMES_CONTEXT_SELECT_ALL, () -> this.currentGraph.selectAll());
            if (hasSelected) {
               menu.action(Icons.EXCHANGE, UIKeys.KEYFRAMES_CONTEXT_FLIP, this::flipKeyframes);
               menu.action(Icons.CONVERT, UIKeys.KEYFRAMES_CONTEXT_SPREAD, this::spreadKeyframes);
               menu.action(Icons.OUTLINE_SPHERE, UIKeys.KEYFRAMES_CONTEXT_ROUND, () -> {
                  for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
                     List<Keyframe> selected = sheet.selection.getSelected();
                     if (!selected.isEmpty()) {
                        sheet.channel.preNotify();

                        for (Keyframe kf : selected) {
                           kf.setTick(sheet.channel.constrainKeyframeTick(kf, (float)Math.round(kf.getTick())), false);
                        }

                        sheet.channel.postNotify();
                     }
                  }
               });
            }
         }
      );
      IKey category = UIKeys.KEYFRAMES_KEYS_CATEGORY;
      Supplier<Boolean> canModify = () -> !this.scaling;
      this.keys().register(Keys.KEYFRAMES_MAXIMIZE, this::resetView).inside().category(category);
      this.keys().register(Keys.KEYFRAMES_SELECT_ALL, () -> this.currentGraph.selectAll()).inside().category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SELECT_TRACK, this::selectAllOnTrackUnderCursor).inside().category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SELECT_TRACK_LEFT, () -> this.selectTrackSideUnderCursor(-1)).inside().category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SELECT_TRACK_RIGHT, () -> this.selectTrackSideUnderCursor(1)).inside().category(category).active(canModify);
      this.keys().register(Keys.COPY, () -> {
         if (this.copyPasteController.copy()) {
            UIUtils.playClick();
         }
      }).inside().category(category);
      this.keys().register(Keys.PASTE, () -> {
         UIContext context = this.getContext();
         if (this.copyPasteController.paste(context.mouseX, context.mouseY)) {
            UIUtils.playClick();
         }
      }).inside().category(category).active(canModify);
      this.keys().register(Keys.PRESETS, () -> {
         UIContext context = this.getContext();
         if (this.copyPasteController.canPreviewPresets()) {
            this.copyPasteController.openPresets(context, context.mouseX, context.mouseY);
            UIUtils.playClick();
         }
      }).inside().category(category).active(canModify);
      this.keys().register(Keys.DELETE, () -> this.currentGraph.removeSelected()).inside().category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SELECT_LEFT, () -> {
         UIContext context = this.getContext();
         this.selectAfter(context.mouseX, context.mouseY, -1);
      }).category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SELECT_RIGHT, () -> {
         UIContext context = this.getContext();
         this.selectAfter(context.mouseX, context.mouseY, 1);
      }).category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SELECT_SAME, this::selectSame).category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_SCALE_TIME, this::scaleTime).inside().category(category);
      this.keys().register(Keys.KEYFRAMES_STACK_KEYFRAMES, () -> this.stackKeyframes(false)).inside().category(category);
      this.keys().register(Keys.KEYFRAMES_SELECT_PREV, () -> this.selectNextKeyframe(-1)).category(category);
      this.keys().register(Keys.KEYFRAMES_SELECT_NEXT, () -> this.selectNextKeyframe(1)).category(category);
      this.keys().register(Keys.KEYFRAMES_SPREAD, this::spreadKeyframes).category(category);
      this.keys().register(Keys.KEYFRAMES_FLIP, this::flipKeyframes).category(category).active(canModify);
      this.keys().register(Keys.KEYFRAMES_ADJUST_VALUES, this::adjustValues).category(category);
   }

   public int getLabelWidth() {
      return BBSSettings.editorLayoutSettings.getKeyframeLabelWidth();
   }

   public UIKeyframes single() {
      this.single = true;
      return this;
   }

   private void editKeyframeStyle() {
      Keyframe selected = this.currentGraph.getSelected();
      if (selected != null) {
         UIOverlay.addOverlay(this.getContext(), new UIKeyframeStyleOverlayPanel(selected.getStyle(), style -> {
            for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
               for (Keyframe keyframe : sheet.selection.getSelected()) {
                  keyframe.setStyle(style);
               }
            }
         }), 220, 200);
      }
   }

   private void adjustValues() {
      this.getContext().replaceContextMenu(menu2 -> {
         menu2.autoKeys();
         menu2.action(Icons.ARROW_LEFT, UIKeys.KEYFRAMES_CONTEXT_ADJUST_VALUES_LEFT, () -> this.adjustValues(false));
         menu2.action(Icons.ARROW_RIGHT, UIKeys.KEYFRAMES_CONTEXT_ADJUST_VALUES_RIGHT, () -> this.adjustValues(true));
      });
   }

   private void adjustValues(boolean last) {
      for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
         List<Keyframe> selected = sheet.selection.getSelected();
         IKeyframeFactory factory = sheet.channel.getFactory();
         if (selected.size() >= 2 && KeyframeFactories.isNumeric(factory)) {
            sheet.channel.preNotify();
            int index = last ? selected.size() - 1 : 0;
            int previous = last ? selected.size() - 2 : 1;
            Keyframe kf = selected.get(index);
            Keyframe prevKf = selected.get(previous);
            double difference = factory.getY(kf.getValue()) - factory.getY(prevKf.getValue());
            selected.remove(index);

            for (Keyframe keyframe : selected) {
               keyframe.setValue(factory.yToValue(factory.getY(keyframe.getValue()) + difference));
            }

            sheet.channel.postNotify();
         }
      }
   }

   public UIKeyframes changed(Runnable runnable) {
      this.changeCallback = runnable;
      return this;
   }

   public void triggerChange() {
      if (this.changeCallback != null) {
         this.changeCallback.run();
      }
   }

   public UIKeyframeDopeSheet getDopeSheet() {
      return this.dopeSheet;
   }

   private void selectAllOnTrackUnderCursor() {
      UIContext context = this.getContext();
      UIKeyframeSheet sheet = this.currentGraph.getSheet(context.mouseY);
      if (sheet != null) {
         this.currentGraph.clearSelection();
         sheet.selection.all();
         this.currentGraph.pickSelected();
      }
   }

   private void selectTrackSideUnderCursor(int direction) {
      UIContext context = this.getContext();
      UIKeyframeSheet sheet = this.currentGraph.getSheet(context.mouseY);
      if (sheet != null) {
         float tick = (float)this.fromGraphX(context.mouseX);
         this.currentGraph.clearSelection();
         sheet.selection.after(tick, direction);
         this.currentGraph.pickSelected();
      }
   }

   protected void selectNextKeyframe(int direction) {
      IUIKeyframeGraph graph = this.getGraph();
      Keyframe keyframe = graph.getSelected();
      if (keyframe == null) {
         UIContext context = this.getContext();
         UIKeyframeSheet sheet = this.getGraph().getSheet(context.mouseY);
         if (sheet == null) {
            return;
         }

         KeyframeSegment segment = sheet.channel.find((float)this.fromGraphX(context.mouseX));
         if (segment != null) {
            keyframe = direction < 0 ? segment.a : segment.b;
            graph.clearSelection();
            graph.selectKeyframe(keyframe);
            return;
         }
      }

      if (keyframe != null) {
         KeyframeChannel channel = (KeyframeChannel)keyframe.getParent();
         int existingIndex = channel.getKeyframes().indexOf(keyframe);
         int index = MathUtils.cycler(existingIndex + direction, channel.getAll());
         Keyframe nextKeyframe = channel.get(index);
         graph.clearSelection();
         graph.selectKeyframe(nextKeyframe);
      }
   }

   private void selectAfter(int mouseX, int mouseY, int direction) {
      float tick = (float)this.fromGraphX(mouseX);
      if (!Window.isShiftPressed()) {
         this.currentGraph.selectAfter(tick, direction);
      } else {
         UIKeyframeSheet sheet = this.currentGraph.getSheet(mouseY);
         if (sheet == null) {
            return;
         }

         sheet.selection.after(tick, direction);
         this.currentGraph.pickSelected();
      }
   }

   private void selectSame() {
      UIContext context = this.getContext();
      Pair<Keyframe, KeyframeType> keyframe = this.currentGraph.findKeyframe(context.mouseX, context.mouseY);
      if (keyframe != null) {
         if (!Window.isShiftPressed()) {
            this.currentGraph.clearSelection();
         }

         for (UIKeyframeSheet sheet : this.currentGraph.getSheets()) {
            List<Keyframe> list = sheet.channel.getList();

            for (int i = 0; i < list.size(); i++) {
               Keyframe kf = list.get(i);
               if (kf.getFactory().compare(keyframe.a.getValue(), kf.getValue())) {
                  sheet.selection.add(i);
               }
            }
         }

         this.currentGraph.pickSelected();
      }
   }

   private void scaleTime() {
      if (this.scaling) {
         this.scaling = false;
      } else {
         UIContext context = this.getContext();
         this.scaling = true;
         this.scaleTicks.clear();
         this.scalingAnchor = 2.1474836E9F;
         this.initialX = context.mouseX;
         this.initialY = context.mouseY;

         for (UIKeyframeSheet sheet : this.currentGraph.getSheets()) {
            for (Keyframe keyframe : sheet.selection.getSelected()) {
               this.scaleTicks.put(keyframe, keyframe.getTick());
               this.scalingAnchor = Math.min(this.scalingAnchor, keyframe.getTick());
            }
         }
      }
   }

   private void stackKeyframes(boolean cancel) {
      if (!this.stacking) {
         this.stacking = true;
         this.stackOffset = 1.0F;
      } else {
         this.stacking = false;
         if (!cancel) {
            UIContext context = this.getContext();
            List<UIKeyframeSheet> sheets = new ArrayList<>();
            float currentTick = (float)this.fromGraphX(context.mouseX);

            for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
               if (sheet.selection.hasAny()) {
                  sheets.add(sheet);
               }
            }

            for (UIKeyframeSheet current : sheets) {
               List<Keyframe> selected = current.selection.getSelected();
               float mMin = 2.1474836E9F;
               float mMax = -2.1474836E9F;

               for (Keyframe keyframe : selected) {
                  mMin = Math.min(keyframe.getTick(), mMin);
                  mMax = Math.max(keyframe.getTick(), mMax);
               }

               float length = mMax - mMin + this.getStackOffset();
               int times = (int)Math.max(1.0, Math.ceil((double)((currentTick - mMax) / length)));
               float x = 0.0F;
               current.selection.clear();

               for (int i = 0; i < times; i++) {
                  for (Keyframe keyframe : selected) {
                     float tick = mMax + this.getStackOffset() + (keyframe.getTick() - mMin) + x;
                     int index = current.channel.insert(tick, keyframe.getFactory().copy(keyframe.getValue()));
                     Keyframe kf = current.channel.get(index);
                     kf.copy(keyframe);
                     kf.setTick(current.channel.getSourceTick(tick));
                     current.selection.add(index);
                  }

                  x += length;
               }
            }
         }
      }
   }

   public boolean isStacking() {
      return this.stacking;
   }

   public float getStackOffset() {
      return this.stackOffset;
   }

   private void flipKeyframes() {
      float min = Float.MAX_VALUE;
      float max = -Float.MAX_VALUE;

      for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
         for (Keyframe keyframe : sheet.selection.getSelected()) {
            min = Math.min(min, keyframe.getTick());
            max = Math.max(max, keyframe.getTick());
         }
      }

      if (!(min > max)) {
         float pivot = min + max;

         for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
            if (sheet.selection.hasAny()) {
               sheet.channel.preNotify();

               for (Keyframe keyframe : sheet.selection.getSelected()) {
                  keyframe.setTick(sheet.channel.constrainKeyframeTick(keyframe, pivot - keyframe.getTick()), false);
               }

               sheet.channel.postNotify();
               sheet.sort();
            }
         }

         this.getGraph().pickSelected();
      }
   }

   private void spreadKeyframes() {
      for (UIKeyframeSheet sheet : this.getGraph().getSheets()) {
         List<Keyframe> selected = sheet.selection.getSelected();
         if (!selected.isEmpty()) {
            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;

            for (Keyframe keyframe : selected) {
               int index = sheet.channel.getKeyframes().indexOf(keyframe);
               min = Math.min(min, index);
               max = Math.max(max, index);
            }

            Keyframe minKf = sheet.channel.get(min);
            Keyframe maxKf = sheet.channel.get(max);
            int count = max - min;
            float distance = (maxKf.getTick() - minKf.getTick()) / (float)count;
            sheet.channel.preNotify();

            for (int i = 1; i < count; i++) {
               int index = i + min;
               Keyframe kf = sheet.channel.get(index);
               kf.setTick(sheet.channel.constrainKeyframeTick(kf, minKf.getTick() + (float)i * distance));
            }

            sheet.channel.postNotify();
            sheet.selection.clear();

            for (int i = min; i <= max; i++) {
               sheet.selection.add(i);
            }
         }
      }

      this.getGraph().pickSelected();
   }

   public boolean isEditing() {
      return this.currentGraph != this.dopeSheet;
   }

   public void editSheet(UIKeyframeSheet sheet) {
      this.motionShift.release(false);
      if (sheet == null) {
         this.currentGraph = this.dopeSheet;
      } else {
         this.dopeSheet.clearSelection();
         this.dopeSheet.pickSelected();
         this.currentGraph = new UIKeyframeGraph(this, sheet);
         this.resetView();
      }

      this.resize();
   }

   public void cacheKeyframes() {
      this.cache = new UIKeyframes.SheetCache(this.currentGraph.getSheets());
   }

   public void submitKeyframes() {
      Map<UIKeyframeSheet, Pair<List<Integer>, List<Integer>>> selection = new HashMap<>();

      for (UIKeyframeSheet sheet : this.currentGraph.getSheets()) {
         List<Integer> last = sheet.sort();
         selection.put(sheet, new Pair<>(last, new ArrayList<>(sheet.selection.getIndices())));
      }

      UIKeyframes.SheetCache cache = new UIKeyframes.SheetCache(this.currentGraph.getSheets());

      for (Pair<BaseType, UIKeyframeSheet> pair : this.cache.data) {
         pair.b.channel.fromData(pair.a);
         pair.b.selection.clear();
         pair.b.selection.addAll((Collection<Integer>)selection.get(pair.b).a);
         pair.b.channel.preNotify(1);
      }

      for (Pair<BaseType, UIKeyframeSheet> pair : cache.data) {
         pair.b.channel.fromData(pair.a);
         pair.b.selection.clear();
         pair.b.selection.addAll((Collection<Integer>)selection.get(pair.b).b);
         pair.b.channel.postNotify(1);
      }

      this.cache = null;
   }

   public static Map<String, UIKeyframes.PastedKeyframes> parseKeyframes(MapType data) {
      if (data == null) {
         return Collections.emptyMap();
      } else {
         Map<String, UIKeyframes.PastedKeyframes> temp = new HashMap<>();

         for (String key : data.keys()) {
            MapType map = data.getMap(key);
            ListType list = map.getList("keyframes");
            IKeyframeFactory serializer = KeyframeFactories.FACTORIES.get(map.getString("type"));
            int i = 0;

            for (int c = list.size(); i < c; i++) {
               UIKeyframes.PastedKeyframes pastedKeyframes = temp.computeIfAbsent(key, k -> new UIKeyframes.PastedKeyframes(serializer));
               Keyframe keyframe = new Keyframe("", serializer);
               keyframe.fromData(list.getMap(i));
               pastedKeyframes.keyframes.add(keyframe);
            }
         }

         return temp;
      }
   }

   private MapType serializeKeyframes() {
      MapType keyframes = new MapType();

      for (UIKeyframeSheet property : this.currentGraph.getSheets()) {
         List<Keyframe> selected = property.selection.getSelected();
         if (!selected.isEmpty()) {
            MapType data = new MapType();
            ListType list = new ListType();
            data.putString("type", CollectionUtils.getKey(KeyframeFactories.FACTORIES, property.channel.getFactory()));
            data.put("keyframes", list);

            for (Keyframe keyframe : selected) {
               list.add(keyframe.toData());
            }

            if (!list.isEmpty()) {
               keyframes.put(property.id, data);
            }
         }
      }

      return keyframes;
   }

   protected void pasteKeyframes(Map<String, UIKeyframes.PastedKeyframes> keyframes, float offset, int mouseY) {
      this.pasteKeyframes(keyframes, offset, mouseY, false);
   }

   private void pasteKeyframes(Map<String, UIKeyframes.PastedKeyframes> keyframes, float offset, int mouseY, boolean keepTracks) {
      List<UIKeyframeSheet> sheets = this.currentGraph.getSheets();
      this.currentGraph.clearSelection();
      if (keyframes.size() == 1 && !keepTracks) {
         UIKeyframeSheet current = this.currentGraph.getSheet(mouseY);
         if (current == null) {
            current = this.currentGraph.getFirstTrackSheet();
         }

         if (current == null) {
            return;
         }

         this.pasteKeyframesTo(current, keyframes.get(keyframes.keySet().iterator().next()), offset);
      } else {
         float min = Float.MAX_VALUE;

         for (Entry<String, UIKeyframes.PastedKeyframes> entry : keyframes.entrySet()) {
            if (!entry.getValue().keyframes.isEmpty()) {
               entry.getValue().keyframes.sort((a, b) -> Float.compare(a.getTick(), b.getTick()));
               min = Math.min(min, entry.getValue().keyframes.get(0).getTick());
            }
         }

         for (Entry<String, UIKeyframes.PastedKeyframes> entryx : keyframes.entrySet()) {
            float entryMin = entryx.getValue().keyframes.get(0).getTick();

            for (UIKeyframeSheet property : sheets) {
               if (property.id.equals(entryx.getKey())) {
                  float d = min == Float.MAX_VALUE ? 0.0F : entryMin - min;
                  this.pasteKeyframesTo(property, entryx.getValue(), offset + d);
               }
            }
         }
      }

      this.currentGraph.pickSelected();
   }

   private void pasteKeyframesTo(UIKeyframeSheet sheet, UIKeyframes.PastedKeyframes pastedKeyframes, float offset) {
      if (sheet.channel.getFactory() == pastedKeyframes.factory) {
         float firstX = pastedKeyframes.keyframes.get(0).getTick();
         List<Keyframe> toSelect = new ArrayList<>();

         for (Keyframe keyframe : pastedKeyframes.keyframes) {
            keyframe.setTick(sheet.channel.getSourceTick(keyframe.getTick() - firstX + offset));
            int index = sheet.channel.insert(keyframe.getTick(), keyframe.getValue());
            Keyframe inserted = sheet.channel.get(index);
            inserted.copy(keyframe);
            toSelect.add(inserted);
         }

         for (Keyframe select : toSelect) {
            sheet.selection.add(sheet.channel.getKeyframes().indexOf(select));
         }
      }
   }

   public UIKeyframes rulerRenderer(Consumer<UIContext> rulerRender) {
      this.rulerRender = rulerRender;
      return this;
   }

   public UIKeyframes duration(Supplier<Integer> duration) {
      this.duration = duration;
      return this;
   }

   public IUIKeyframeGraph getGraph() {
      return this.currentGraph;
   }

   public int getDuration() {
      return this.duration == null ? 0 : this.duration.get();
   }

   public float getTick() {
      return (float)this.fromGraphX(this.getContext().mouseX);
   }

   public float getPlayheadTick(UIContext context) {
      return this.getTick();
   }

   public Float getAutoKeyframeTick() {
      return null;
   }

   public boolean isSelecting() {
      return this.marquee.isPressed();
   }

   public boolean isInteracting() {
      return this.scrubbing
         || this.loops.isDragging()
         || this.motionShift.isDragging()
         || this.dragging >= 0
         || this.marquee.isPressed()
         || this.navigating
         || this.scaling
         || this.stacking;
   }

   public void removeAllSheets() {
      this.motionShift.release(false);
      this.loops.reset();
      this.dopeSheet.removeAllSheets();
   }

   public void addSheet(UIKeyframeSheet sheet) {
      this.dopeSheet.addSheet(sheet);
   }

   public void refreshTrackStyles() {
      for (UIKeyframeSheet sheet : this.dopeSheet.getSheets()) {
         sheet.applyStyle();
      }
   }

   public void pickKeyframe(Keyframe keyframe) {
      this.getGraph().onCallback(keyframe);
      if (this.callback != null) {
         this.callback.accept(keyframe);
      }
   }

   public void resetView() {
      this.currentGraph.resetView();
   }

   public void resetViewX() {
      int c = 0;
      int min = Integer.MAX_VALUE;
      int max = Integer.MIN_VALUE;

      for (UIKeyframeSheet property : this.currentGraph.getSheets()) {
         List keyframes = property.channel.getKeyframes();

         for (Object object : keyframes) {
            Keyframe frame = (Keyframe)object;
            min = Integer.min((int)frame.getTick(), min);
            max = Integer.max((int)frame.getTick(), max);
         }

         c = Math.max(c, keyframes.size());
         if (!property.channel.getLoops().isEmpty()) {
            max = Math.max(max, (int)Math.ceil(property.channel.getLength()));
            c = Math.max(c, 2);
         }
      }

      if (c <= 1) {
         min = 0;
         max = this.getDuration();
      }

      if ((float)Math.abs(max - min) > 0.01F) {
         this.xAxis.viewOffset((double)min, (double)max, (double)this.area.w, 30.0);
      } else {
         this.xAxis.set(0.0, 2.0);
      }
   }

   public Area getGrabbingArea(UIContext context) {
      Area area = new Area();
      area.copy(this.marquee.getArea());
      area.offset(3);
      return area;
   }

   @Override
   public void resize() {
      double minValue = this.xAxis.getMinValue();
      double maxValue = this.xAxis.getMaxValue();
      int labelWidth = this.getLabelWidth();
      boolean showLabelResizer = this.currentGraph == this.dopeSheet;
      this.labelResizer.setVisible(showLabelResizer);
      if (showLabelResizer) {
         this.labelResizer.relative(this).x(labelWidth - 3).y(0.35F).w(6).h(0.3F);
      }

      super.resize();
      if (showLabelResizer) {
         this.graphArea.copy(this.area);
         this.graphArea.x += labelWidth;
         this.graphArea.w -= labelWidth;
      } else {
         this.graphArea.copy(this.area);
      }

      this.currentGraph.resize();
      if (!Operation.equals(minValue, maxValue)) {
         this.xAxis.view(minValue, maxValue);
      }
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      this.updateModifierOrder();
      if (this.area.isInside(context)) {
         this.xAxis.stopZoom();
         this.currentGraph.stopZoom();
      }

      if (this.hasCursor()
         && !this.scaling
         && !this.stacking
         && context.mouseButton == 0
         && !Window.isAltPressed()
         && !Window.isCtrlPressed()
         && this.graphArea.isInside(context)
         && context.mouseY < TimelineRulerRenderer.getRulerBottom(this.area)) {
         this.scrubbing = true;
         this.moveNoKeyframes(context);
         return true;
      } else if (this.scaling
         || this.stacking
         || context.mouseButton != 0
         || !this.graphArea.isInside(context)
         || !this.isDuplicatingAtPlayhead() && !this.isCreatingAtPlayhead()) {
         if (!this.scaling && !this.stacking && this.motionShift.mouseClicked(context)) {
            return true;
         } else if (!this.scaling && !this.stacking && this.loops.mouseClicked(context)) {
            return true;
         } else if (this.currentGraph.mouseClicked(context)) {
            return true;
         } else if (this.scaling) {
            this.scaling = false;
            return true;
         } else if (this.stacking) {
            this.stackKeyframes(context.mouseButton == 1);
            return true;
         } else if (!this.graphArea.isInside(context)) {
            return super.subMouseClicked(context);
         } else {
            this.lastX = this.initialX = context.mouseX;
            this.lastY = this.initialY = context.mouseY;
            if (Window.isCtrlPressed() && context.mouseButton == 0) {
               this.removeOrCreateKeyframe(context);
            } else if (Window.isAltPressed() && context.mouseButton == 0) {
               this.duplicateOrSelectColumn(context);
            } else if (context.mouseButton == 0) {
               this.pickOrStartSelectingKeyframes(context);
            } else if (context.mouseButton == 2) {
               this.navigating = true;
            }

            return context.mouseButton != 1;
         }
      } else {
         if (this.isCreatingAtPlayhead()) {
            this.removeOrCreateKeyframe(context);
         } else {
            this.duplicateOrSelectColumn(context);
         }

         return true;
      }
   }

   private void removeOrCreateKeyframe(UIContext context) {
      if (this.isCreatingAtPlayhead()) {
         this.currentGraph.addKeyframeAt(this.getCreationTick(context), context.mouseY);
      } else {
         Pair<Keyframe, KeyframeType> keyframe = this.currentGraph.findKeyframe(context.mouseX, context.mouseY);
         if (keyframe != null) {
            this.currentGraph.removeKeyframe(keyframe.a);
         } else {
            this.currentGraph.addKeyframe(context.mouseX, context.mouseY);
         }
      }
   }

   private void duplicateOrSelectColumn(UIContext context) {
      if (this.currentGraph.getSelected() != null && !Window.isShiftPressed()) {
         this.pasteKeyframes(parseKeyframes(this.serializeKeyframes()), this.getDuplicationTick(context), context.mouseY, this.isDuplicatingAtPlayhead());
      } else {
         this.currentGraph.selectByX(context.mouseX);
      }
   }

   public boolean isDuplicatingAtPlayhead() {
      this.updateModifierOrder();
      return !this.controlFirst && Window.isAltPressed() && Window.isCtrlPressed() && !Window.isShiftPressed() && this.currentGraph.getSelected() != null;
   }

   private void updateModifierOrder() {
      if (!Window.isAltPressed() || !Window.isCtrlPressed()) {
         this.controlFirst = Window.isCtrlPressed();
      }
   }

   public boolean isCreatingAtPlayhead() {
      return this.hasCursor() && Window.isCtrlPressed() && Window.isAltPressed() && !this.isDuplicatingAtPlayhead();
   }

   public boolean isRemovingKeyframe() {
      return Window.isCtrlPressed() && !this.isDuplicatingAtPlayhead() && !this.isCreatingAtPlayhead();
   }

   public float getCreationTick(UIContext context) {
      return this.isCreatingAtPlayhead() ? this.getPlayheadTick(context) : this.fromGraphCursor(context.mouseX);
   }

   public float getDuplicationTick(UIContext context) {
      return this.isDuplicatingAtPlayhead() ? this.getPlayheadTick(context) : this.fromGraphCursor(context.mouseX);
   }

   private void pickOrStartSelectingKeyframes(UIContext context) {
      Pair<Keyframe, KeyframeType> pair = this.currentGraph.findKeyframe(context.mouseX, context.mouseY);
      Keyframe found = pair == null ? null : pair.a;
      boolean shift = Window.isShiftPressed();
      if (shift && found == null) {
         this.marquee.press(context.mouseX, context.mouseY);
      }

      if (found != null) {
         UIKeyframeSheet sheet = this.currentGraph.getSheet(found);
         if (!shift && !sheet.selection.has(found)) {
            this.currentGraph.clearSelection();
         }

         sheet.selection.add(found);
         found = this.currentGraph.getSelected();
         this.pickKeyframe(found);
      } else if (!this.marquee.isPressed()) {
         this.currentGraph.clearSelection();
         this.pickKeyframe(null);
      }

      if (!this.marquee.isPressed()) {
         this.dragging = 0;
         this.draggingData = pair;
         if (pair != null && pair.b != KeyframeType.REGULAR) {
            found = pair.a;
         }

         this.cacheKeyframes();
         if (found != null) {
            this.originalT = found.getTick();
            this.originalV = found.getFactory().copy(found.getValue());
         }
      }
   }

   @Override
   protected boolean subMouseReleased(UIContext context) {
      if (context.mouseButton == 0 && this.motionShift.isDragging()) {
         this.motionShift.handleMouse(context);
         return this.motionShift.release(false);
      } else if (this.scrubbing && context.mouseButton == 0) {
         this.moveNoKeyframes(context);
         this.scrubbing = false;
         return true;
      } else if (this.loops.release(false)) {
         return true;
      } else {
         this.currentGraph.mouseReleased(context);
         if (this.marquee.isPressed()) {
            this.marquee.update(context.mouseX, context.mouseY);
            this.currentGraph.selectInArea(this.getGrabbingArea(context));
         }

         if (this.dragging > 0) {
            this.submitKeyframes();
            this.currentGraph.pickSelected();
         }

         this.navigating = false;
         this.marquee.reset();
         this.dragging = -1;
         return super.subMouseReleased(context);
      }
   }

   @Override
   protected boolean subMouseScrolled(UIContext context) {
      if (this.motionShift.isDragging()) {
         return true;
      } else if (this.area.isInside(context) && this.stacking) {
         this.stackOffset = (float)Math.max(0.05F, (double)this.stackOffset + Math.copySign(Window.isShiftPressed() ? 0.05F : 1.0, context.mouseWheel));
         return true;
      } else if (this.area.isInside(context) && !this.navigating && !this.scaling) {
         this.currentGraph.mouseScrolled(context);
         return true;
      } else {
         return super.subMouseScrolled(context);
      }
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      if (this.motionShift.keyPressed(context)) {
         return true;
      } else {
         this.updateModifierOrder();
         if (!Window.isCtrlPressed() || !context.isPressed(342) && !context.isPressed(346)) {
            if (Window.isAltPressed() && (context.isPressed(341) || context.isPressed(345))) {
               this.controlFirst = false;
            }
         } else {
            this.controlFirst = true;
         }

         this.xAxis.stopZoom();
         this.currentGraph.stopZoom();
         if (this.loops.keyPressed(context)) {
            return true;
         } else if (this.currentGraph != this.dopeSheet && context.isPressed(256) && !this.single) {
            this.editSheet(null);
            return true;
         } else if ((this.scaling || this.stacking) && context.isPressed(256)) {
            this.scaling = false;
            if (this.stacking) {
               this.stackKeyframes(true);
            }

            for (Entry<Keyframe, Float> entry : this.scaleTicks.entrySet()) {
               entry.getKey().setTick(entry.getValue(), true);
            }

            return true;
         } else {
            return super.subKeyPressed(context);
         }
      }
   }

   @Override
   public void render(UIContext context) {
      this.updateModifierOrder();
      if (this.isInteracting()) {
         this.xAxis.stopZoom();
         this.currentGraph.stopZoom();
      } else {
         this.xAxis.updateZoom();
         this.currentGraph.updateZoom();
      }

      super.render(context);
      BBSProfiler.begin(BBSProfiler.Timer.UI_TIMELINE);
      this.handleMouse(context);
      context.batcher.clip(this.area, context);
      this.renderBackground(context);
      this.currentGraph.render(context);
      this.renderMarquee(context);
      this.currentGraph.postRender(context);
      this.renderOverlay(context);
      context.batcher.unclip(context);
      if (this.labelResizer.isVisible() && (this.labelResizer.area.isInside(context) || this.labelResizer.isDragging())) {
         Area a = this.labelResizer.area;
         Scroll.bar(context.batcher, a.x, a.y, a.ex(), a.ey());
      }

      BBSProfiler.end(BBSProfiler.Timer.UI_TIMELINE);
   }

   protected void renderOverlay(UIContext context) {
      this.loops.render(context);
      this.motionShift.render(context);
      this.currentGraph.renderTopmostKeyframes(context);
      this.loops.renderStatus(context);
   }

   public void renderRuler(UIContext context) {
      if (this.rulerRender != null) {
         this.rulerRender.accept(context);
      }
   }

   protected void handleMouse(UIContext context) {
      if (this.motionShift.isDragging()) {
         this.motionShift.handleMouse(context);
      } else if (this.scrubbing) {
         this.moveNoKeyframes(context);
      } else if (this.loops.isDragging()) {
         this.loops.handleMouse(context);
      } else {
         this.currentGraph.handleMouse(context, this.lastX, this.lastY);
         int mouseX = context.mouseX;
         int mouseY = context.mouseY;
         boolean mouseHasMoved = Math.abs(mouseX - this.initialX) > 2 || Math.abs(mouseY - this.initialY) > 2;
         if (this.scaling) {
            float tick = (float)this.fromGraphX(context.mouseX);
            float originalTick = (float)this.fromGraphX(this.initialX);
            float ratio = (tick - this.scalingAnchor) / (originalTick - this.scalingAnchor);

            for (Entry<Keyframe, Float> entry : this.scaleTicks.entrySet()) {
               Keyframe keyframe = entry.getKey();
               float oldTick = entry.getValue();
               float newTick = this.scalingAnchor + (oldTick - this.scalingAnchor) * ratio;
               if (Window.isCtrlPressed()) {
                  newTick = (float)Math.round(newTick);
               }

               keyframe.setTick(((KeyframeChannel)keyframe.getParent()).constrainKeyframeTick(keyframe, newTick), true);
            }
         } else if (this.dragging == 0 && mouseHasMoved) {
            this.dragging = 1;
         } else if (this.dragging == 1) {
            if (this.currentGraph.getSelected() != null) {
               this.currentGraph.dragKeyframes(context, this.draggingData, this.initialX, this.initialY, this.originalT, this.originalV);
            } else {
               this.moveNoKeyframes(context);
            }
         }

         this.lastX = mouseX;
         this.lastY = mouseY;
      }
   }

   protected void moveNoKeyframes(UIContext context) {
   }

   protected boolean hasCursor() {
      return false;
   }

   protected void renderBackground(UIContext context) {
      this.area.render(context.batcher, BBSSettings.baseSurface());
      this.graphArea.render(context.batcher, BBSSettings.deepSurface());
      int duration = this.getDuration();
      if (duration > 0) {
         int leftBorder = this.toGraphX(0.0);
         if (leftBorder > this.graphArea.x) {
            int leftEx = Math.min(this.graphArea.ex(), leftBorder);
            context.batcher
               .box((float)this.graphArea.x, (float)this.graphArea.y, (float)leftEx, (float)(this.graphArea.y + this.graphArea.h), BBSSettings.sunkenSurface());
         }
      }

      if (this.backgroundRender != null) {
         if (this.currentGraph == this.dopeSheet) {
            context.batcher.clip(this.graphArea, context);
            this.backgroundRender.accept(context);
            context.batcher.unclip(context);
         } else {
            this.backgroundRender.accept(context);
         }
      }
   }

   public KeyframeState cacheState() {
      KeyframeState state = new KeyframeState();
      state.extra.putDouble("x_min", this.xAxis.getMinValue());
      state.extra.putDouble("x_max", this.xAxis.getMaxValue());
      this.currentGraph.saveState(state.extra);

      for (UIKeyframeSheet property : this.currentGraph.getSheets()) {
         state.selected.add(new ArrayList<>(property.selection.getIndices()));
      }

      return state;
   }

   public void applyState(KeyframeState state) {
      this.xAxis.view(state.extra.getDouble("x_min"), state.extra.getDouble("x_max"));
      this.currentGraph.restoreState(state.extra);
      List<UIKeyframeSheet> properties = this.currentGraph.getSheets();

      for (int i = 0; i < properties.size(); i++) {
         if (CollectionUtils.inRange(state.selected, i)) {
            properties.get(i).selection.clear();
            properties.get(i).selection.addAll(state.selected.get(i));
         }
      }

      this.currentGraph.pickSelected();
   }

   public void copyViewport(UIKeyframes lastEditor) {
      this.getDopeSheet().setTrackHeight(lastEditor.getDopeSheet().getTrackHeight());
      this.getXAxis().copy(lastEditor.getXAxis());
      this.getDopeSheet().getYAxis().copy(lastEditor.getDopeSheet().getYAxis());
   }

   @Environment(EnvType.CLIENT)
   public static class PastedKeyframes {
      public IKeyframeFactory factory;
      public List<Keyframe> keyframes = new ArrayList<>();

      public PastedKeyframes(IKeyframeFactory factory) {
         this.factory = factory;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class SheetCache {
      public List<Pair<BaseType, UIKeyframeSheet>> data = new ArrayList<>();

      public SheetCache(Collection<UIKeyframeSheet> sheets) {
         for (UIKeyframeSheet sheet : sheets) {
            if (sheet.selection.hasAny()) {
               this.data.add(new Pair<>(sheet.channel.toData(), sheet));
            }
         }
      }
   }
}
