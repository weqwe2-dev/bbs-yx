package mchorse.bbs_mod.ui.film;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.events.TimelineEvents;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.clips.ClipFactoryData;
import mchorse.bbs_mod.camera.clips.converters.IClipConverter;
import mchorse.bbs_mod.camera.clips.overwrite.KeyframeClip;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.markers.FilmMarker;
import mchorse.bbs_mod.film.markers.FilmMarkers;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.clips.renderer.IUIClipRenderer;
import mchorse.bbs_mod.ui.film.clips.renderer.UIClipRenderers;
import mchorse.bbs_mod.ui.film.markers.UIMarkerOverlayPanel;
import mchorse.bbs_mod.ui.film.markers.UIMarkersController;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelineCanvas;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scroll;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.context.UIChoiceMenu;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.presets.UICopyPasteController;
import mchorse.bbs_mod.ui.utils.renderers.TimelineRulerRenderer;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.factory.IFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.presets.PresetManager;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3i;

@Environment(EnvType.CLIENT)
public class UIClips extends UITimelineCanvas {
   public static final IKey KEYS_CATEGORY = UIKeys.CAMERA_EDITOR_KEYS_CLIPS_TITLE;
   private static final int MARGIN = 10;
   private static final int LAYER_HEIGHT_MIN = 12;
   private static final int LAYER_HEIGHT_MAX = 48;
   private static final int SNAP_DISTANCE = 10;
   private static final Area CLIP_AREA = new Area();
   private IUIClipsDelegate delegate;
   private Clips clips;
   private IFactory<Clip, ClipFactoryData> factory;
   public Scroll vertical = new Scroll(new Area());
   private boolean canGrab;
   private boolean grabbing;
   private boolean scrubbing;
   private int grabMode;
   private final UIMarkersController markers = new UIMarkersController(this::getFilmMarkers);
   public int loopMin = 0;
   public int loopMax = 0;
   private int selectingLoop = -1;
   private List<Integer> selection = new ArrayList<>();
   private UIIcon embeddedClose;
   private UIElement embedded;
   private Vector3i addPreview;
   private int layers;
   private boolean centerScrollOnRender;
   private UIClipRenderers renderers = new UIClipRenderers();
   private List<Clip> grabbedClips = Collections.emptyList();
   private List<Clip> otherClips = Collections.emptyList();
   private Set<Integer> snappingPoints = new TreeSet<>();
   private List<Vector3i> grabbedData = new ArrayList<>();
   private UICopyPasteController copyPasteController;
   private int layerHeight = 20;

   public UIClips(IUIClipsDelegate delegate, IFactory<Clip, ClipFactoryData> factory) {
      this.vertical.smoothScrolling(() -> !BBSSettings.scrollingDisableSmoothnessInEditors.get());
      this.vertical.wheelScrollStep(this::getLayerHeight);
      this.copyPasteController = new UICopyPasteController(PresetManager.CLIPS, "_CopyClips")
         .supplier(this::copyClips)
         .consumer(this::pasteClips)
         .canCopy(() -> this.delegate.getClip() != null)
         .labels(UIKeys.CAMERA_TIMELINE_CONTEXT_COPY, UIKeys.CAMERA_TIMELINE_CONTEXT_PASTE);
      this.delegate = delegate;
      this.factory = factory;
      this.embeddedClose = new UIIcon(Icons.CLOSE, b -> this.embedView(null));
      this.embeddedClose.relative(this);
      this.context(menu -> {
         UIContext context = this.getContext();
         int mouseX = context.mouseX;
         int mouseY = context.mouseY;
         boolean hasSelected = this.delegate.getClip() != null;
         this.copyPasteController.install(menu, context, mouseX, mouseY);
         if (!this.addMarkerOptions(menu, mouseX, mouseY)) {
            if (this.fromLayerY(mouseY) >= 0) {
               menu.icon(MenuVerb.ADD, () -> this.showAdds(mouseX, mouseY)).label(UIKeys.CAMERA_TIMELINE_CONTEXT_ADD);
               menu.icon(MenuVerb.REMOVE, this::removeSelected).label(UIKeys.CAMERA_TIMELINE_CONTEXT_REMOVE_CLIPS).enabled(hasSelected);
               if (hasSelected) {
                  this.addConverters(menu, context);
                  menu.action(Icons.CUT, UIKeys.CAMERA_TIMELINE_CONTEXT_CUT, this::cut);
                  menu.action(Icons.MOVE_TO, UIKeys.CAMERA_TIMELINE_CONTEXT_SHIFT, this::shiftToCursor);
                  menu.action(Icons.SHIFT_TO, UIKeys.CAMERA_TIMELINE_CONTEXT_SHIFT_DURATION, this::shiftDurationToCursor);
               }

               menu.action(Icons.EXCHANGE, UIKeys.CAMERA_TIMELINE_CONTEXT_REORGANIZE, () -> this.clips.sortLayers());
            }
         }
      });
      Supplier<Boolean> canUseKeybinds = () -> this.delegate.canUseKeybinds() && !this.hasEmbeddedView();
      Supplier<Boolean> canUseKeybindsSelected = () -> this.delegate.getClip() != null && canUseKeybinds.get();
      this.keys().register(Keys.KEYFRAMES_MAXIMIZE, this::resetView).category(KEYS_CATEGORY);
      this.keys().register(Keys.DESELECT, () -> this.pickClip(null)).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.ADD_ON_TOP, this::showAddsOnTop).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.ADD_AT_CURSOR, this::showAddsAtCursor).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.ADD_AT_TICK, this::showAddsAtTick).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.COPY, () -> {
         if (this.copyPasteController.copy()) {
            UIUtils.playClick();
         }
      }).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.PASTE, () -> {
         UIContext context = this.getContext();
         if (this.copyPasteController.paste(context.mouseX, context.mouseY)) {
            UIUtils.playClick();
         }
      }).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.PRESETS, () -> {
         UIContext context = this.getContext();
         if (this.copyPasteController.canPreviewPresets()) {
            this.copyPasteController.openPresets(context, context.mouseX, context.mouseY);
            UIUtils.playClick();
         }
      }).inside().category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_CUT, this::cut).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SHIFT, this::shiftToCursor).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_DURATION, this::shiftDurationToCursor).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.DELETE, this::removeSelected).label(UIKeys.CAMERA_TIMELINE_CONTEXT_REMOVE_CLIPS).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_ENABLE, this::toggleEnabled).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SELECT_ALL, this::selectAll).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SELECT_TRACK, this::selectTrack).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SELECT_TRACK_BEFORE, this::selectTrackBefore).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SELECT_TRACK_AFTER, this::selectTrackAfter).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SELECT_AFTER, this::selectAfter).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_SELECT_BEFORE, this::selectBefore).category(KEYS_CATEGORY).active(canUseKeybinds);
      this.keys().register(Keys.CLIP_LAYER_UP, () -> this.moveSelectedBy(0, 1)).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.CLIP_LAYER_DOWN, () -> this.moveSelectedBy(0, -1)).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.FADE_IN, () -> {
         Clip clip = this.delegate.getClip();
         int tick = Math.max(0, this.delegate.getCursor() - clip.tick.get());
         clip.envelope.fadeIn.set(Float.valueOf((float)tick));
         this.delegate.fillData();
      }).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
      this.keys().register(Keys.FADE_OUT, () -> {
         Clip clip = this.delegate.getClip();
         int tick = Math.max(0, clip.tick.get() + clip.duration.get() - this.delegate.getCursor());
         clip.envelope.fadeOut.set(Float.valueOf((float)tick));
         this.delegate.fillData();
      }).category(KEYS_CATEGORY).active(canUseKeybindsSelected);
   }

   public IFactory<Clip, ClipFactoryData> getFactory() {
      return this.factory;
   }

   public String getClipDisplayName(Clip clip) {
      if (!clip.title.get().isEmpty()) {
         return clip.title.get();
      } else {
         return !BBSSettings.editorClipAutoName.get() ? "" : this.renderers.get(clip).getDefaultLabel(this, clip);
      }
   }

   private void showAdds(int mouseX, int mouseY) {
      UIContext context = this.getContext();
      context.replaceContextMenu(add -> {
         add.action(Icons.CURSOR, UIKeys.CAMERA_TIMELINE_CONTEXT_ADD_AT_CURSOR, () -> this.showAddsAtCursor(context, mouseX, mouseY));
         add.action(Icons.SHIFT_TO, UIKeys.CAMERA_TIMELINE_CONTEXT_ADD_AT_TICK, () -> this.showAddsAtTick(context, mouseX, mouseY));
         if (this.delegate.getClip() != null) {
            add.action(Icons.UPLOAD, UIKeys.CAMERA_TIMELINE_CONTEXT_ADD_ON_TOP, this::showAddsOnTop);
         }

         if (this.factory.getKeys().contains(Link.bbs("keyframe"))) {
            add.action(Icons.EDITOR, UIKeys.CAMERA_TIMELINE_CONTEXT_FROM_PLAYER_RECORDING, () -> this.fromReplay(mouseX, mouseY));
         }
      });
   }

   private void showAddsAtCursor() {
      UIContext context = this.getContext();
      this.showAddsAtCursor(context, context.mouseX, context.mouseY);
   }

   private void showAddsAtCursor(UIContext context, int mouseX, int mouseY) {
      this.showAddClips(context, this.checkSize(this.fromGraphTick(mouseX), this.fromLayerY(mouseY), BBSSettings.getDefaultDuration()));
   }

   private void showAddsAtTick() {
      UIContext context = this.getContext();
      this.showAddsAtTick(context, context.mouseX, context.mouseY);
   }

   private void showAddsAtTick(UIContext context, int mouseX, int mouseY) {
      this.showAddClips(context, this.checkSize(this.delegate.getCursor(), this.fromLayerY(mouseY), BBSSettings.getDefaultDuration()));
   }

   private void showAddsOnTop() {
      Clip clip = this.delegate.getClip();
      UIContext context = this.getContext();
      this.showAddClips(context, this.checkSize(clip.tick.get(), clip.layer.get() + 1, clip.duration.get()));
   }

   private Vector3i checkSize(int tick, int layer, int duration) {
      for (Clip clip : this.clips.get()) {
         if (clip.layer.get() == layer) {
            int l1 = clip.tick.get();
            int r1 = l1 + clip.duration.get();
            int r2 = tick + duration;
            if (MathUtils.isInside((double)l1, (double)r1, (double)tick, (double)r2)) {
               if (l1 < r2 && r2 <= r1) {
                  int diff = r2 - l1;
                  duration -= diff;
               } else if (tick < r1 && r1 <= r2) {
                  int diff = r1 - tick;
                  tick = r1;
                  duration -= diff;
               }
            }
         }
      }

      return duration <= 0 ? null : new Vector3i(tick, layer, duration);
   }

   private void showAddClips(UIContext context, Vector3i preview) {
      if (preview == null) {
         this.addPreview = null;
         this.getContext().notifyError(UIKeys.CAMERA_TIMELINE_CANT_FIT_NOTIFICATION);
      } else {
         context.replaceContextMenu(
            add -> {
               UIChoiceMenu.of(this.factory.getKeys())
                  .icon(type -> this.factory.getData(type).icon)
                  .label(type -> UIKeys.C_CLIP.get(type))
                  .color(type -> this.factory.getData(type).color)
                  .build(add, UIKeys.CAMERA_TIMELINE_KEYS_CLIPS, type -> this.addClip(type, preview.x, preview.y, preview.z));
               add.onClose(m -> this.addPreview = null);
            }
         );
         this.addPreview = preview;
      }
   }

   private void addClip(Link type, int tick, int layer, int duration) {
      Clip clip = this.factory.create(type);
      if (clip instanceof CameraClip) {
         ((CameraClip)clip).fromCamera(this.delegate.getCamera());
      }

      this.addClip(clip, tick, layer, duration);
   }

   private void addClip(Clip clip, int tick, int layer, int duration) {
      clip.layer.set(Integer.valueOf(layer));
      clip.tick.set(Integer.valueOf(tick));
      clip.duration.set(Integer.valueOf(duration));
      this.clips.addClip(clip);
      this.pickClip(clip);
   }

   private MapType copyClips() {
      MapType data = new MapType();
      ListType clips = new ListType();
      data.put("clips", clips);

      for (Clip clip : this.getClipsFromSelection()) {
         clips.add(this.factory.toData(clip));
      }

      return data;
   }

   private void pasteClips(MapType data, int mouseX, int mouseY) {
      this.pasteClips(data, this.fromGraphTick(mouseX));
   }

   private void pasteClips(MapType data, int tick) {
      this.clearSelection();
      ListType clipsList = data.getList("clips");
      List<Clip> newClips = new ArrayList<>();
      int min = Integer.MAX_VALUE;

      try {
         for (BaseType type : clipsList) {
            MapType typeMap = type.asMap();
            Clip clip = this.factory.fromData(typeMap);
            min = Math.min(min, clip.tick.get());
            newClips.add(clip);
         }

         for (Clip clip : newClips) {
            clip.tick.set(Integer.valueOf(tick + (clip.tick.get() - min)));
            clip.layer.set(Integer.valueOf(this.clips.findFreeLayer(clip)));
            this.clips.addClip(clip);
            this.addSelected(clip);
         }

         this.pickLastSelectedClip();
      } catch (Exception var10) {
         var10.printStackTrace();
         this.getContext().notifyError(UIKeys.CAMERA_TIMELINE_INCOMPATIBLE_PASTE);
      }
   }

   private void cut() {
      List<Clip> selectedClips = (List<Clip>)(this.isSelecting() ? this.getClipsFromSelection() : new ArrayList<>(this.clips.get()));
      Clip original = this.delegate.getClip();
      int offset = this.delegate.getCursor();
      this.clips.preNotify();

      for (Clip clip : selectedClips) {
         if (clip.isInside(offset)) {
            Clip copy = clip.breakDown(offset - clip.tick.get());
            if (copy != null) {
               clip.duration.set(Integer.valueOf(clip.duration.get() - copy.duration.get()));
               copy.tick.set(Integer.valueOf(copy.tick.get() + clip.duration.get()));
               this.clips.addClip(copy);
               this.addSelected(copy);
            }
         }
      }

      this.clips.postNotify();
      this.addSelected(original);
   }

   private void addConverters(ContextMenuManager menu, UIContext context) {
      ClipFactoryData data = this.factory.getData(this.delegate.getClip());
      Collection<Link> converters = data.converters.keySet();
      if (!converters.isEmpty()) {
         menu.action(Icons.REFRESH, UIKeys.CAMERA_TIMELINE_CONTEXT_CONVERT, () -> context.replaceContextMenu(add -> {
               for (Link type : converters) {
                  IKey label = UIKeys.CAMERA_TIMELINE_CONTEXT_CONVERT_TO.format(UIKeys.C_CLIP.get(type));
                  add.action(Icons.REFRESH, label, this.factory.getData(type).color, () -> this.convertTo(type));
               }
            }));
      }
   }

   private void convertTo(Link type) {
      List<Clip> clipsFromSelection = this.getClipsFromSelection();
      if (!clipsFromSelection.isEmpty()) {
         for (Clip clip : clipsFromSelection) {
            if (clip.getClass() != clipsFromSelection.get(0).getClass()) {
               return;
            }
         }

         ClipFactoryData data = this.factory.getData(clipsFromSelection.get(clipsFromSelection.size() - 1));
         IClipConverter converter = data.converters.get(type);
         List<Clip> newClips = new ArrayList<>();

         for (Clip clipx : clipsFromSelection) {
            Clip converted = converter.convert(clipx);
            if (converted != null) {
               this.clips.remove(clipx);
               this.clips.addClip(converted);
               newClips.add(converted);
            }
         }

         if (!newClips.isEmpty()) {
            this.clearSelection();

            for (Clip newClip : newClips) {
               this.addSelected(newClip);
            }

            this.pickLastSelectedClip();
         }
      }
   }

   private void fromReplay(int mouseX, int mouseY) {
      Film film = this.delegate.getFilm();
      this.getContext()
         .replaceContextMenu(
            menu -> {
               for (Replay replay : film.replays.getList()) {
                  Form form = replay.form.get();
                  menu.action(
                     Icons.EDITOR,
                     IKey.constant(form == null ? "-" : form.getFormIdOrName()),
                     () -> {
                        KeyframeClip clip = new KeyframeClip();
                        clip.fov.insert(0.0F, 50.0);
                        clip.x.copyKeyframes(replay.keyframes.x);
                        clip.y.copyKeyframes(replay.keyframes.y);
                        clip.z.copyKeyframes(replay.keyframes.z);
                        clip.yaw.copyKeyframes(replay.keyframes.yaw);
                        clip.pitch.copyKeyframes(replay.keyframes.pitch);

                        for (Keyframe<Double> keyframe : clip.yaw.getKeyframes()) {
                           keyframe.setValue(180.0 + keyframe.getValue());
                        }

                        double size = Math.max(
                           clip.x.getLength(),
                           Math.max(clip.y.getLength(), Math.max(clip.z.getLength(), Math.max(clip.yaw.getLength(), clip.pitch.getLength())))
                        );
                        this.addClip(clip, this.fromGraphTick(mouseX), this.fromLayerY(mouseY), (int)size);
                     }
                  );
               }
            }
         );
   }

   private void shiftToCursor() {
      List<Clip> clips = this.getClipsFromSelection();
      if (!clips.isEmpty()) {
         int min = Integer.MAX_VALUE;

         for (Clip clip : clips) {
            min = Math.min(min, clip.tick.get());
         }

         int diff = this.delegate.getCursor() - min;

         for (Clip clip : clips) {
            clip.tick.set(Integer.valueOf(clip.tick.get() + diff));
         }

         this.delegate.fillData();
      }
   }

   private void shiftDurationToCursor() {
      List<Clip> clips = this.getClipsFromSelection();
      if (!clips.isEmpty()) {
         for (Clip clip : clips) {
            int offset = clip.tick.get();
            if (this.delegate.getCursor() > offset) {
               clip.duration.set(Integer.valueOf(this.delegate.getCursor() - offset));
            } else if (this.delegate.getCursor() < offset + clip.duration.get()) {
               clip.tick.set(Integer.valueOf(this.delegate.getCursor()));
               clip.duration.set(Integer.valueOf(clip.duration.get() + offset - this.delegate.getCursor()));
            }
         }

         this.delegate.fillData();
      }
   }

   private void removeSelected() {
      List<Clip> selectedClips = this.getClipsFromSelection();
      if (!selectedClips.isEmpty()) {
         for (Clip clip : selectedClips) {
            this.clips.remove(clip);
         }

         this.pickClip(null);
      }
   }

   private void toggleEnabled() {
      List<Clip> clips = this.getClipsFromSelection();
      if (!clips.isEmpty()) {
         for (Clip clip : clips) {
            clip.enabled.set(Boolean.valueOf(!clip.enabled.get()));
         }

         this.delegate.fillData();
      }
   }

   private void selectBefore() {
      int cursor = this.delegate.getCursor();
      this.selectWhere(clip -> clip.tick.get() < cursor);
   }

   private void selectWhere(Predicate<Clip> test) {
      int i = 0;
      this.clearSelection();

      for (Clip clip : this.clips.get()) {
         if (test.test(clip)) {
            this.selection.add(i);
         }

         i++;
      }

      this.delegate.pickClip(this.selection.isEmpty() ? null : this.clips.get(this.selection.get(0)));
   }

   private int layerUnderMouse() {
      Clip clip = this.delegate.getClip();
      int layer = this.fromLayerY(this.getContext().mouseY);
      return layer < 0 && clip != null ? clip.layer.get() : layer;
   }

   private void selectAll() {
      this.clearSelection();

      for (Clip clip : this.clips.get()) {
         this.addSelected(clip);
      }

      this.pickLastSelectedClip();
   }

   private void selectTrack() {
      int layer = this.layerUnderMouse();
      if (layer >= 0) {
         this.clearSelection();

         for (Clip c : this.clips.get()) {
            if (c.layer.get() == layer) {
               this.addSelected(c);
            }
         }

         this.pickLastSelectedClip();
      }
   }

   private void selectTrackBefore() {
      int layer = this.layerUnderMouse();
      if (layer >= 0) {
         int cursor = this.delegate.getCursor();
         this.selectWhere(c -> c.layer.get() == layer && c.tick.get() < cursor);
      }
   }

   private void selectTrackAfter() {
      int layer = this.layerUnderMouse();
      if (layer >= 0) {
         int cursor = this.delegate.getCursor();
         this.selectWhere(c -> c.layer.get() == layer && c.tick.get() + c.duration.get() > cursor);
      }
   }

   private void selectAfter() {
      int cursor = this.delegate.getCursor();
      this.selectWhere(clip -> clip.tick.get() + clip.duration.get() > cursor);
   }

   private boolean isSelecting() {
      return !this.selection.isEmpty();
   }

   public List<Integer> getSelection() {
      return Collections.unmodifiableList(this.selection);
   }

   public List<Clip> getClipsFromSelection() {
      List<Clip> clips = new ArrayList<>();

      for (int index : this.selection) {
         Clip clip = this.clips.get(index);
         if (clip != null) {
            clips.add(clip);
         }
      }

      return clips;
   }

   public Clip getLastSelectedClip() {
      return !this.isSelecting() ? null : this.clips.get(this.selection.get(this.selection.size() - 1));
   }

   public void setSelection(List<Integer> selection) {
      this.clearSelection();
      this.selection.addAll(selection);
   }

   public void clearSelection() {
      this.selection.clear();
   }

   public void pickClip(Clip clip) {
      this.setSelected(clip);
      this.delegate.pickClip(clip);
   }

   private void pickLastSelectedClip() {
      this.delegate.pickClip(this.getLastSelectedClip());
   }

   public void setSelected(Clip clip) {
      this.clearSelection();
      this.addSelected(clip);
   }

   public void addSelected(Clip clip) {
      int index = this.clips.getIndex(clip);
      if (index >= 0) {
         this.selection.remove(Integer.valueOf(index));
         this.selection.add(index);
      }
   }

   public boolean hasSelected(int clip) {
      return this.selection.contains(clip);
   }

   public Clips getClips() {
      return this.clips;
   }

   public void setClips(Clips clips) {
      this.clips = clips;
      this.addPreview = null;
      this.centerScrollOnRender = true;
      this.clearSelection();
      this.embedView(null);
      this.resetView();
   }

   private void centerScroll() {
      if (this.clips != null) {
         List<Clip> list = this.clips.get();
         if (list.isEmpty()) {
            this.vertical.scrollToEnd();
            this.vertical.updateTarget();
         } else {
            int minLayer = Integer.MAX_VALUE;
            int maxLayer = 0;

            for (Clip clip : list) {
               int layer = clip.layer.get();
               minLayer = Math.min(minLayer, layer);
               maxLayer = Math.max(maxLayer, layer);
            }

            double scroll = (double)this.vertical.scrollSize - (double)(this.vertical.area.h + this.getLayerHeight() * (minLayer + maxLayer + 1)) / 2.0;
            this.vertical.setScroll(scroll);
            this.vertical.updateTarget();
         }
      }
   }

   private void resetView() {
      this.xAxis.anchor(0.0F);
      if (this.clips != null) {
         int duration = this.clips.calculateDuration();
         if (duration > 0) {
            this.xAxis.view(0.0, (double)duration);
         } else {
            this.xAxis.set(0.0, 1.0);
         }
      }
   }

   private boolean isInRuler(int mouseY) {
      return mouseY >= this.area.y && mouseY < TimelineRulerRenderer.getRulerBottom(this.area);
   }

   public int fromLayerY(int mouseY) {
      int bottom = this.area.ey() - 10;
      if (mouseY > bottom) {
         return -1;
      } else {
         mouseY -= this.getScroll();
         return (bottom - mouseY) / this.getLayerHeight();
      }
   }

   public int toLayerY(int layer) {
      int h = this.getLayerHeight();
      return this.area.ey() - 10 - (layer + 1) * h + this.getScroll();
   }

   private int getScroll() {
      return this.vertical.scrollSize < this.vertical.area.h ? 0 : this.vertical.scrollSize - this.vertical.area.h - (int)this.vertical.getScroll();
   }

   private int getLayerHeight() {
      return this.layerHeight;
   }

   public void updateLayers() {
      this.layers = 20;

      for (Clip clip : this.clips.get()) {
         this.layers = Math.max(this.layers, clip.layer.get() + 1);
      }
   }

   public int fromGraphTick(int mouseX) {
      return (int)Math.round(this.fromGraphX(mouseX));
   }

   public void setLoopMin() {
      this.loopMin = this.delegate.getCursor();
   }

   public void setLoopMax() {
      this.loopMax = this.delegate.getCursor();
   }

   private void verifyLoopMinMax() {
      int min = this.loopMin;
      int max = this.loopMax;
      this.loopMin = Math.min(min, max);
      this.loopMax = Math.max(min, max);
   }

   private FilmMarkers getFilmMarkers() {
      Film film = this.delegate == null ? null : this.delegate.getFilm();
      return film == null ? null : film.markers;
   }

   private FilmMarker getMarkerAt(int mouseX, int mouseY) {
      return this.markers.getMarkerAt(this.area, this.xAxis, mouseX, mouseY, 0);
   }

   private boolean addMarkerOptions(ContextMenuManager menu, int mouseX, int mouseY) {
      FilmMarkers markers = this.getFilmMarkers();
      if (markers != null && !this.hasEmbeddedView() && this.markers.isInRuler(this.area, mouseX, mouseY)) {
         FilmMarker marker = this.getMarkerAt(mouseX, mouseY);
         if (marker == null) {
            int tick = Math.max(0, this.fromGraphTick(mouseX));
            menu.action(Icons.ADD, UIKeys.FILM_MARKERS_ADD, () -> this.editMarker(markers.addMarker(tick)));
         } else {
            menu.action(Icons.EDIT, UIKeys.FILM_MARKERS_EDIT, () -> this.editMarker(marker));
            menu.action(Icons.REMOVE, UIKeys.FILM_MARKERS_REMOVE, () -> markers.remove(marker));
         }

         return true;
      } else {
         return false;
      }
   }

   private void commitMarkerDrag() {
      FilmMarker marker = this.markers.getDragged();
      if (marker != null) {
         int tick = this.markers.getDragTick();
         this.markers.stopDrag();
         if (tick != marker.tick.get()) {
            this.delegate.markLastUndoNoMerging();
            marker.tick.set(Integer.valueOf(tick));
         }
      }
   }

   public void editMarker(FilmMarker marker) {
      FilmMarkers markers = this.getFilmMarkers();
      if (markers != null && marker != null) {
         UIOverlay.addOverlay(this.getContext(), new UIMarkerOverlayPanel(markers, marker), 220, 190);
      }
   }

   public boolean hasEmbeddedView() {
      return this.embedded != null;
   }

   public void embedView(UIElement element) {
      this.embeddedClose.removeFromParent();
      if (this.embedded != null) {
         this.embedded.removeFromParent();
      }

      this.embedded = element;
      if (this.embedded != null) {
         this.embedded.resetFlex().full(this);
         this.prepend(this.embedded);
         this.add(this.embeddedClose);
         this.resize();
      }
   }

   @Override
   protected void afterResizeApplied() {
      super.afterResizeApplied();
      this.vertical.area.copy(this.area);
      this.vertical.area.h -= 10;
   }

   public void updateScrollSize() {
      this.updateLayers();
      this.vertical.scrollSize = this.clips == null ? 0 : this.layers * this.getLayerHeight();
      this.vertical.clamp();
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context)) {
         this.xAxis.stopZoom();
      }

      if (this.vertical.mouseClicked(context)) {
         return true;
      } else {
         if (this.area.isInside(context) && !this.hasEmbeddedView()) {
            int mouseX = context.mouseX;
            int mouseY = context.mouseY;
            boolean ctrl = Window.isCtrlPressed();
            boolean shift = Window.isShiftPressed();
            boolean alt = Window.isAltPressed();
            if (context.mouseButton == 0 && this.handleLeftClick(context, mouseX, mouseY, ctrl, shift, alt)) {
               return true;
            }

            if (context.mouseButton == 1 && this.handleRightClick(mouseX, mouseY, ctrl, shift, alt)) {
               return true;
            }

            if (context.mouseButton == 2 && this.handleMiddleClick(mouseX, mouseY, ctrl, shift, alt)) {
               return true;
            }
         }

         return super.subMouseClicked(context);
      }
   }

   private boolean handleLeftClick(UIContext context, int mouseX, int mouseY, boolean ctrl, boolean shift, boolean alt) {
      if (!this.hasEmbeddedView() && !this.isInRuler(mouseY)) {
         int tick = (int)Math.floor(this.xAxis.from((double)mouseX));
         int layerIndex = this.fromLayerY(mouseY);
         Clip original = this.delegate.getClip();
         Clip clip = this.clips.getClipAt(tick, layerIndex);
         if (clip != null) {
            if (clip != original) {
               if (!shift && !this.selection.contains(this.clips.getIndex(clip))) {
                  this.delegate.pickClip(clip);
                  this.setSelected(clip);
               } else {
                  this.addSelected(clip);
                  Clip last = this.getLastSelectedClip();
                  if (last != original) {
                     this.delegate.pickClip(last);
                  }
               }
            }

            this.grabMode = this.getClipHandle(clip, context, this.getLayerHeight());
            this.canGrab = false;
            this.grabbing = true;
            this.grabbedClips = this.getClipsFromSelection();
            this.otherClips = new ArrayList<>(this.clips.get());
            this.otherClips.removeIf(this.grabbedClips::contains);
            this.snappingPoints.clear();
            this.snappingPoints.add(this.delegate.getCursor());
            if (BBSSettings.editorSnapToMarkers.get()) {
               int mult = this.xAxis.getMult() * 2;
               int start = (int)this.xAxis.getMinValue();
               int end = (int)this.xAxis.getMaxValue();
               int max = Integer.MAX_VALUE;
               start -= start % mult;
               end -= end % mult;
               start = MathUtils.clamp(start, 0, max);
               end = MathUtils.clamp(end, mult, max);

               for (int j = start; j <= end; j += mult) {
                  this.snappingPoints.add(j);
               }
            } else {
               this.snappingPoints.add(0);
            }

            for (Clip otherClip : this.otherClips) {
               this.snappingPoints.add(otherClip.tick.get());
               this.snappingPoints.add(otherClip.tick.get() + otherClip.duration.get());
            }

            FilmMarkers filmMarkers = this.getFilmMarkers();
            if (filmMarkers != null && BBSSettings.editorSnapToFilmMarkers.get()) {
               for (FilmMarker marker : filmMarkers.getList()) {
                  this.snappingPoints.add(marker.tick.get());
               }
            }

            this.setMouse(mouseX, mouseY);

            for (Clip selectedClip : this.getClipsFromSelection()) {
               this.grabbedData.add(new Vector3i(selectedClip.tick.get(), selectedClip.layer.get(), selectedClip.duration.get()));
            }

            return true;
         }
      }

      if (shift && !this.hasEmbeddedView() && !this.isInRuler(mouseY)) {
         this.marquee.press(mouseX, mouseY);
         this.setMouse(mouseX, mouseY);
         return true;
      } else if (alt) {
         this.selectingLoop = 0;
         this.loopMin = this.fromGraphTick(mouseX);
         this.verifyLoopMinMax();
         return false;
      } else {
         FilmMarker marker = this.hasEmbeddedView() ? null : this.getMarkerAt(mouseX, mouseY);
         if (marker != null) {
            this.markers.beginDrag(marker);
            this.delegate.stopPlaybackOnScrub();
            this.delegate.setCursor(marker.tick.get());
            this.setMouse(mouseX, mouseY);
            return true;
         } else {
            this.scrubbing = true;
            this.delegate.stopPlaybackOnScrub();
            this.delegate.setCursor(Math.max(0.0F, this.fromGraphCursor(mouseX)));
            return true;
         }
      }
   }

   private boolean handleRightClick(int mouseX, int mouseY, boolean ctrl, boolean shift, boolean alt) {
      if (alt) {
         boolean same = this.loopMin == this.loopMax;
         this.selectingLoop = 1;
         this.loopMax = this.fromGraphTick(mouseX);
         if (same) {
            this.loopMin = this.loopMax;
         } else {
            this.verifyLoopMinMax();
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean handleMiddleClick(int mouseX, int mouseY, boolean ctrl, boolean shift, boolean alt) {
      if (alt) {
         this.loopMin = this.loopMax = 0;
         return false;
      } else {
         this.navigating = true;
         this.setMouse(mouseX, mouseY);
         return true;
      }
   }

   @Override
   public boolean subMouseScrolled(UIContext context) {
      if (this.area.isInside(context) && !this.navigating && !this.hasEmbeddedView()) {
         if (context.mouseWheelHorizontal != 0.0) {
            this.panTime(context.mouseWheelHorizontal);
         } else if (Window.isAltPressed() && context.mouseWheel != 0.0) {
            if (this.isSelecting()) {
               this.moveSelectedBy((int)Math.copySign(1.0, context.mouseWheel), 0);
            } else {
               int step = (int)Math.copySign(2.0, context.mouseWheel);
               this.layerHeight = MathUtils.clamp(this.layerHeight - step, 12, 48);
            }
         } else if (Window.isShiftPressed() && !Window.isCtrlPressed()) {
            this.vertical.mouseScroll(context);
         } else if (context.mouseWheel != 0.0) {
            this.zoomTimeAt(context, context.mouseWheel);
         }

         return true;
      } else {
         return super.subMouseScrolled(context);
      }
   }

   private void moveSelectedBy(int dx, int dy) {
      List<Clip> selected = this.getClipsFromSelection();
      if (!selected.isEmpty()) {
         List<Vector3i> data = new ArrayList<>(selected.size());

         for (Clip clip : selected) {
            data.add(new Vector3i(clip.tick.get(), clip.layer.get(), clip.duration.get()));
         }

         List<Clip> others = new ArrayList<>(this.clips.get());
         others.removeIf(selected::contains);
         int[] adjusted = this.resolveCollisions(others, data, dx, dy);
         if (adjusted[0] != 0 || adjusted[1] != 0) {
            for (int i = 0; i < selected.size(); i++) {
               Vector3i clipData = data.get(i);
               this.setClipData(selected.get(i), clipData.x() + adjusted[0], clipData.y() + adjusted[1], clipData.z());
            }

            this.delegate.fillData();
         }
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      if (this.hasEmbeddedView()) {
         return super.subMouseReleased(context);
      } else {
         this.vertical.mouseReleased(context);
         this.commitMarkerDrag();
         if (this.scrubbing) {
            this.delegate.setCursor(Math.max(0.0F, this.fromGraphCursor(context.mouseX)));
         }

         if (this.marquee.isPressed()) {
            this.pickLastSelectedClip();
         }

         this.grabMode = 0;
         this.grabbing = false;
         this.marquee.reset();
         this.scrubbing = false;
         this.navigating = false;
         this.selectingLoop = -1;
         this.grabbedClips = Collections.emptyList();
         this.otherClips = Collections.emptyList();
         this.snappingPoints.clear();
         this.grabbedData.clear();
         return super.subMouseReleased(context);
      }
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      this.xAxis.stopZoom();
      if (this.embedded != null && context.isPressed(256)) {
         this.embedView(null);
         UIUtils.playClick();
         return true;
      } else {
         return super.subKeyPressed(context);
      }
   }

   @Override
   public void render(UIContext context) {
      if (!this.grabbing
         && !this.scrubbing
         && !this.navigating
         && !this.marquee.isPressed()
         && this.selectingLoop < 0
         && !this.markers.isDragging()
         && !this.hasEmbeddedView()) {
         this.xAxis.updateZoom();
      } else {
         this.xAxis.stopZoom();
      }

      this.updateScrollSize();
      if (this.centerScrollOnRender) {
         this.centerScrollOnRender = false;
         this.centerScroll();
      }

      if (this.clips != null && !this.hasEmbeddedView()) {
         BBSProfiler.begin(BBSProfiler.Timer.UI_TIMELINE);
         this.vertical.drag(context);
         this.handleInput(context.mouseX, context.mouseY);
         this.handleScrolling(context.mouseX, context.mouseY);
         this.renderCameraWork(context);
         BBSProfiler.end(BBSProfiler.Timer.UI_TIMELINE);
      }

      super.render(context);
      if (this.delegate != null) {
         ((TimelineEvents.Overlay)TimelineEvents.OVERLAY.invoker())
            .render(this.delegate.getFilm(), context, this.area, tick -> this.toGraphX((double)((float)tick)));
      }
   }

   private void handleInput(int mouseX, int mouseY) {
      if (this.markers.isDragging()) {
         this.markers.dragTo(this.fromGraphTick(mouseX));
      } else if (this.scrubbing) {
         this.delegate.setCursor(Math.max(0.0F, this.fromGraphCursor(mouseX)));
      } else if (this.selectingLoop == 0) {
         this.loopMin = MathUtils.clamp(this.fromGraphTick(mouseX), 0, this.loopMax);
      } else if (this.selectingLoop == 1) {
         this.loopMax = MathUtils.clamp(this.fromGraphTick(mouseX), this.loopMin, Integer.MAX_VALUE);
      } else if (this.marquee.isPressed()) {
         this.marquee.update(mouseX, mouseY);
         this.captureSelection(this.marquee.getArea());
      } else if (this.grabbing) {
         if (this.canGrab) {
            this.dragClips(mouseX, mouseY);
            this.lastX = mouseX;
            this.lastY = mouseY;
         } else if (Math.abs(mouseX - this.initialX) > 1 || Math.abs(mouseY - this.initialY) > 1 || Window.isAltPressed()) {
            this.canGrab = true;
         }
      }
   }

   private void dragClips(int mouseX, int mouseY) {
      List<Clip> others = Window.isAltPressed() ? Collections.emptyList() : this.otherClips;
      int dx = this.fromGraphTick(mouseX) - this.fromGraphTick(this.initialX);
      int dy = this.fromLayerY(mouseY) - this.fromLayerY(this.initialY);
      if (this.grabMode != 0 && Window.isShiftPressed()) {
         this.dragEnvelope(this.grabMode == 1, mouseX);
      } else if (this.grabMode == 0) {
         this.moveClips(others, dx, dy);
      } else if (this.grabMode == 1) {
         this.dragLeftEdge(others, dx, dy);
      } else if (this.grabMode == 2) {
         this.dragRightEdge(others, dx, dy);
      }

      this.delegate.fillData();
   }

   private void dragEnvelope(boolean left, int mouseX) {
      Clip clip = this.grabbedClips.get(this.grabbedClips.size() - 1);
      Vector3i data = this.grabbedData.get(this.grabbedData.size() - 1);
      int tick = data.x();
      int duration = data.z();
      int mouse = this.fromGraphTick(mouseX);
      this.setClipData(clip, tick, data.y(), duration);
      clip.envelope.enabled.set(Boolean.valueOf(true));
      if (left) {
         clip.envelope.fadeIn.set(Float.valueOf((float)MathUtils.clamp(mouse - tick, 0, duration)));
      } else {
         clip.envelope.fadeOut.set(Float.valueOf((float)MathUtils.clamp(tick + duration - mouse, 0, duration)));
      }
   }

   private void moveClips(List<Clip> others, int dx, int dy) {
      dx += this.snapMove(others, dx, dy);
      int[] adjusted = this.resolveCollisions(others, this.grabbedData, dx, dy);

      for (int i = 0; i < this.grabbedClips.size(); i++) {
         Vector3i v = this.grabbedData.get(i);
         this.setClipData(this.grabbedClips.get(i), v.x() + adjusted[0], v.y() + adjusted[1], v.z());
      }
   }

   private int snapMove(List<Clip> others, int dx, int dy) {
      if (Window.isAltPressed()) {
         return 0;
      } else {
         int edge = this.grabbedEdge() + dx;
         int edgeX = this.toGraphX((double)edge);
         int best = 11;
         int delta = 0;

         for (int point : this.snappingPoints) {
            int pixels = Math.abs(edgeX - this.toGraphX((double)point));
            if (pixels < best && !this.collisionExists(others, this.grabbedData, dx + point - edge, dy)) {
               best = pixels;
               delta = point - edge;
            }
         }

         return delta;
      }
   }

   private int grabbedEdge() {
      int best = Integer.MAX_VALUE;
      int edge = 0;

      for (Vector3i v : this.grabbedData) {
         for (int candidate : new int[]{v.x(), v.x() + v.z()}) {
            int pixels = Math.abs(this.toGraphX((double)candidate) - this.initialX);
            if (pixels < best) {
               best = pixels;
               edge = candidate;
            }
         }
      }

      return edge;
   }

   private void dragLeftEdge(List<Clip> others, int dx, int dy) {
      Vector3i data = this.grabbedData.get(this.grabbedData.size() - 1);
      Clip clip = this.grabbedClips.get(this.grabbedClips.size() - 1);
      int tick = data.x();
      int right = tick + data.z();
      int minLeft = others.stream()
         .filter(o -> this.sameLayer(o, clip) && o.tick.get() + o.duration.get() <= tick)
         .mapToInt(o -> o.tick.get() + o.duration.get())
         .max()
         .orElse(0);
      int newTick = MathUtils.clamp(this.snapEdge(tick + dx), minLeft, right - 1);
      this.setClipData(clip, newTick, data.y(), right - newTick);
   }

   private void dragRightEdge(List<Clip> others, int dx, int dy) {
      Vector3i data = this.grabbedData.get(this.grabbedData.size() - 1);
      Clip clip = this.grabbedClips.get(this.grabbedClips.size() - 1);
      int tick = data.x();
      int maxRight = others.stream()
         .filter(o -> this.sameLayer(o, clip) && o.tick.get() >= tick + data.z())
         .mapToInt(o -> o.tick.get())
         .min()
         .orElse(Integer.MAX_VALUE);
      int newEnd = MathUtils.clamp(this.snapEdge(tick + data.z() + dx), tick + 1, maxRight);
      this.setClipData(clip, tick, data.y(), newEnd - tick);
   }

   private int snapEdge(int tick) {
      if (Window.isAltPressed()) {
         return tick;
      } else {
         int best = 11;
         int tickX = this.toGraphX((double)tick);
         int snapped = tick;

         for (int point : this.snappingPoints) {
            int pixels = Math.abs(tickX - this.toGraphX((double)point));
            if (pixels < best) {
               best = pixels;
               snapped = point;
            }
         }

         return snapped;
      }
   }

   private int[] resolveCollisions(List<Clip> others, List<Vector3i> data, int dx, int dy) {
      for (Vector3i v : data) {
         if (v.x() + dx < 0) {
            dx = -v.x();
         }

         if (v.y() + dy < 0) {
            dy = -v.y();
         }
      }

      for (int dir = 0; this.collisionExists(others, data, dx, dy); dir++) {
         if (dir % 2 == 0 && dx != 0) {
            dx -= Integer.signum(dx);
         }

         if (dir % 2 == 1 && dy != 0) {
            dy -= Integer.signum(dy);
         }
      }

      return new int[]{dx, dy};
   }

   private boolean collisionExists(List<Clip> others, List<Vector3i> data, int dx, int dy) {
      for (int i = 0; i < data.size(); i++) {
         Vector3i v = data.get(i);
         int newTick = v.x() + dx;
         int newLayer = v.y() + dy;
         int newDuration = newTick + v.z();
         if (newTick < 0 || newLayer < 0) {
            return true;
         }

         for (Clip other : others) {
            if (other.layer.get() == newLayer
               && MathUtils.isInside(
                  (double)newTick, (double)newDuration, (double)other.tick.get().intValue(), (double)(other.tick.get() + other.duration.get())
               )) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean sameLayer(Clip a, Clip b) {
      return a.layer.get().equals(b.layer.get());
   }

   private void setClipData(Clip clip, int newTick, int newLayer, int newDuration) {
      if (clip.tick.get() != newTick && clip.duration.get() != newDuration) {
         clip.shiftLeft(newTick);
      }

      clip.tick.set(Integer.valueOf(newTick));
      clip.duration.set(Integer.valueOf(newDuration));
      clip.layer.set(Integer.valueOf(newLayer));
   }

   private void captureSelection(Area area) {
      this.clearSelection();

      for (Clip clip : this.clips.get()) {
         Area clipArea = new Area();
         int x = this.toGraphX((double)clip.tick.get().intValue());
         int y = this.toLayerY(clip.layer.get());
         clipArea.set(x, y, this.toGraphX((double)(clip.tick.get() + clip.duration.get())) - x, this.getLayerHeight());
         if (area.intersects(clipArea)) {
            this.addSelected(clip);
         }
      }
   }

   private void handleScrolling(int mouseX, int mouseY) {
      if (this.navigating) {
         this.dragTimeBy(mouseX - this.lastX);
         this.vertical.scrollBy((double)(this.lastY - mouseY));
         this.vertical.clamp();
         this.lastX = mouseX;
         this.lastY = mouseY;
         this.xAxis.calculateMultiplier();
      }
   }

   private void renderCameraWork(UIContext context) {
      Batcher2D batcher = context.batcher;
      Area area = this.area;
      int h = this.getLayerHeight();
      int leftEdge = this.toGraphX(0.0);
      int rulerBottom = TimelineRulerRenderer.getRulerBottom(area);
      area.render(batcher, BBSSettings.deepSurface());
      batcher.clipBox(this.vertical.area.x, rulerBottom, this.vertical.area.ex(), this.vertical.area.ey(), context);
      batcher.beginBatch();

      try {
         for (int i = 0; i < this.layers; i++) {
            int ly = this.toLayerY(i);
            if (i % 2 != 0) {
               batcher.box((float)leftEdge, (float)ly, (float)this.area.ex(), (float)(ly + h), BBSSettings.baseSurface());
            }
         }
      } finally {
         batcher.endBatch();
      }

      this.renderOutOfRange(batcher, leftEdge);
      batcher.unclip(context);
      batcher.clip(this.area, context);
      this.renderTickMarkers(context, area.y, area.h);
      batcher.unclip(context);
      batcher.clipBox(this.vertical.area.x, rulerBottom, this.vertical.area.ex(), this.vertical.area.ey(), context);
      if (BBSSettings.editorTimelineGrid.get()) {
         TimelineRulerRenderer.renderGrid(
            context, area, rulerBottom, (int)this.xAxis.getMinValue(), this.clips.calculateDuration(), this::toGraphX, TimeUtils::formatTime
         );
      }

      List<Clip> clips = this.clips.get();
      int ix = 0;

      for (int c = clips.size(); ix < c; ix++) {
         Clip clip = clips.get(ix);
         IUIClipRenderer renderer = this.renderers.get(clip);
         Area clipArea = this.getClipArea(clip, CLIP_AREA, h);
         if (clipArea.ex() >= area.x - 20 && clipArea.x <= area.ex() + 20) {
            boolean selected = this.hasSelected(ix);
            if (!this.hasEmbeddedView()) {
               clipArea.y++;
               clipArea.h -= 2;
            }

            renderer.renderClip(context, this, clip, clipArea, selected, this.delegate.getClip() == clip);
            if (!selected && !this.grabbing && !this.marquee.isPressed() && clipArea.isInside(context)) {
               context.batcher.outline((float)clipArea.x, (float)clipArea.y, (float)clipArea.ex(), (float)clipArea.ey(), -1);
            }

            int clipHandle = this.getClipHandle(clip, context, h);
            int color = this.grabMode != 0 ? -1 : -2013265920;
            if (clipHandle != 1 && (!selected || this.grabMode != 1)) {
               if (clipHandle == 2 || selected && this.grabMode == 2) {
                  context.batcher.icon(Icons.CLIP_HANLDE_RIGHT, color, (float)clipArea.ex(), (float)(clipArea.y + 10), 1.0F, 0.5F);
               }
            } else {
               context.batcher.icon(Icons.CLIP_HANLDE_LEFT, color, (float)clipArea.x, (float)(clipArea.y + 10), 0.0F, 0.5F);
            }
         }
      }

      this.renderAddPreview(context, h);
      this.renderLoopingRegion(context, area.y);
      batcher.unclip(context);
      batcher.clip(this.area, context);
      this.markers.render(context, this.area, this.xAxis, 0);
      float cursor = this.delegate.getTimelineCursor(context.getTransition());
      String label = TimeUtils.formatCursorTime(cursor) + "/" + TimeUtils.formatTime((double)this.clips.calculateDuration());
      renderCursor(context, label, area, this.toGraphX((double)cursor));
      this.renderSelection(context);
      batcher.unclip(context);
      batcher.clip(this.vertical.area, context);
      this.vertical.renderScrollbar(batcher);
      batcher.unclip(context);
   }

   private Area getClipArea(Clip clip, Area area, int h) {
      int tick = clip.tick.get();
      int x = this.toGraphX((double)tick);
      int y = this.toLayerY(clip.layer.get());
      int w = this.toGraphX((double)(tick + clip.duration.get())) - x;
      area.set(x, y, w, h);
      return area;
   }

   private int getClipHandle(Clip clip, UIContext context, int h) {
      Area clipArea = this.getClipArea(clip, CLIP_AREA, h);
      int separation = Math.min(clipArea.w / 2, 5);
      if (clipArea.isInside(context)) {
         if (Window.isCtrlPressed()) {
            return 0;
         } else if (context.mouseX - clipArea.x < separation) {
            return 1;
         } else {
            return context.mouseX - clipArea.ex() >= -separation ? 2 : 0;
         }
      } else {
         return -1;
      }
   }

   private void renderAddPreview(UIContext context, int h) {
      if (this.addPreview != null) {
         int x = this.toGraphX((double)this.addPreview.x);
         int y = this.toLayerY(this.addPreview.y);
         int d = this.toGraphX((double)(this.addPreview.x + this.addPreview.z));
         context.batcher.outline((float)x, (float)y, (float)d, (float)(y + h), -1);
      }
   }

   private void renderOutOfRange(Batcher2D batcher, int leftEdge) {
      int color = BBSSettings.sunkenSurface();
      if (leftEdge > this.area.x) {
         batcher.box((float)this.area.x, (float)this.area.y, (float)Math.min(leftEdge, this.area.ex()), (float)this.area.ey(), color);
      }

      int duration = this.clips.calculateDuration();
      if (duration > 0) {
         int rightEdge = this.toGraphX((double)duration);
         if (rightEdge < this.area.ex()) {
            batcher.box((float)Math.max(rightEdge, this.area.x), (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), color);
         }
      }
   }

   private void renderTickMarkers(UIContext context, int y, int h) {
      int start = (int)this.xAxis.getMinValue();
      int duration = this.clips.calculateDuration();
      TimelineRulerRenderer.render(context, this.area, start, duration, this::toGraphX, TimeUtils::formatTime);
   }

   private void renderSelection(UIContext context) {
      this.marquee.render(context, 0, 0);
   }

   private void renderLoopingRegion(UIContext context, int y) {
      if (this.loopMin != this.loopMax) {
         int min = Math.min(this.loopMin, this.loopMax);
         int max = Math.max(this.loopMin, this.loopMax);
         int minX = this.toGraphX((double)min);
         int maxX = this.toGraphX((double)max);
         if (maxX >= this.area.x + 1 && minX < this.area.ex() - 1) {
            minX = MathUtils.clamp(minX, this.area.x + 1, this.area.ex() - 1);
            maxX = MathUtils.clamp(maxX, this.area.x + 1, this.area.ex() - 1);
            float alpha = BBSSettings.editorLoop.get() ? 1.0F : 0.4F;
            int color = Colors.mulRGB(-7798785, alpha);
            context.batcher
               .gradientVBox((float)minX, (float)y, (float)maxX, (float)this.area.ey(), Colors.mulRGB(65535, alpha), Colors.mulRGB(-1442805505, alpha));
            context.batcher.box((float)minX, (float)y, (float)(minX + 1), (float)this.area.ey(), color);
            context.batcher.box((float)(maxX - 1), (float)y, (float)maxX, (float)this.area.ey(), color);
         }
      }
   }
}
