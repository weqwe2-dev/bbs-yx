package mchorse.bbs_mod.ui.film;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.actions.ActionState;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.modifiers.TranslateClip;
import mchorse.bbs_mod.camera.clips.overwrite.IdleClip;
import mchorse.bbs_mod.camera.controller.CameraController;
import mchorse.bbs_mod.camera.controller.RunnerCameraController;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.renderer.MorphRenderer;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.film.markers.FilmMarker;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.settings.values.IValueListener;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.ui.EditorLayoutNode;
import mchorse.bbs_mod.settings.values.ui.ValueEditorLayout;
import mchorse.bbs_mod.ui.ContentType;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.dashboard.panels.IFlightSupported;
import mchorse.bbs_mod.ui.dashboard.panels.UIDataDashboardPanel;
import mchorse.bbs_mod.ui.dashboard.panels.overlay.UICRUDOverlayPanel;
import mchorse.bbs_mod.ui.dashboard.utils.IUIOrbitKeysHandler;
import mchorse.bbs_mod.ui.film.audio.UIAudioRecorder;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.film.utils.UIFilmUndoHandler;
import mchorse.bbs_mod.ui.film.utils.undo.UIUndoHistoryOverlay;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.layout.ILayoutSource;
import mchorse.bbs_mod.ui.framework.elements.layout.UIDockLayout;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIMessageOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UINumberOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.ScrollMemory;
import mchorse.bbs_mod.ui.framework.elements.utils.UIUndoKeys;
import mchorse.bbs_mod.ui.onboarding.TourAnchors;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.presets.UICopyPasteController;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.PlayerUtils;
import mchorse.bbs_mod.utils.Timer;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.joml.Vectors;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.presets.PresetManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.joml.Matrix4f;
import org.joml.Vector2i;
import org.joml.Vector3d;

@Environment(EnvType.CLIENT)
public class UIFilmPanel extends UIDataDashboardPanel<Film> implements IFlightSupported, IUIOrbitKeysHandler, ICursor {
   private static final int PREVIEW_MODE_EXPORT = 0;
   private static final int PREVIEW_MODE_CUSTOM = 1;
   private static final int PREVIEW_MODE_AUTO = 2;
   private RunnerCameraController runner;
   private boolean lastRunning;
   private boolean restartPending;
   private int lastRestartCursor = -1;
   private final Position position = new Position(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   private final Position lastPosition = new Position(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   public UIElement main;
   public UIElement editArea;
   public UIDockLayout dock;
   public UIFilmRecorder recorder;
   public UIFilmPreview preview;
   public UIIcon duplicateFilm;
   public UIClipsPanel cameraEditor;
   public UIReplaysEditor replayEditor;
   public UIClipsPanel actionEditor;
   public UIIcon openFilmMenu;
   public UIIcon openCameraEditor;
   public UIIcon openReplayEditor;
   public UIIcon layoutLock;
   private UICopyPasteController layoutPresetsController;
   private Camera camera = new Camera();
   private boolean entered;
   public boolean playerToCamera;
   private UIFilmController controller = new UIFilmController(this);
   private UIFilmUndoHandler undoHandler;
   public final Matrix4f lastView = new Matrix4f();
   public final Matrix4f lastProjection = new Matrix4f();
   private Timer flightEditTime = new Timer(100L);
   private long lastTime;
   private double timeSpentActiveAccumulator;
   private final FilmEditorUserActivity filmUserActivity = new FilmEditorUserActivity();
   private List<UIElement> panels = new ArrayList<>();
   private UIElement secretPlay;
   private boolean newFilm;
   private double timelineXMin = Double.NaN;
   private double timelineXMax = Double.NaN;
   private final ScrollMemory<String> cameraScrolls = new ScrollMemory<>();
   private final ScrollMemory<String> actionScrolls = new ScrollMemory<>();
   private final ScrollMemory<String> replayScrolls = new ScrollMemory<>();
   private FilmQueueExporter queueExporter;
   private static final String PANEL_MAIN_ID = "main";
   private static final String PANEL_PREVIEW_ID = "preview";
   private static final String PANEL_EDIT_AREA_ID = "editArea";
   private static final String PANEL_REPLAYS_LIST_ID = "replaysList";
   private static final String PANEL_REPLAY_PROPS_ID = "replayProps";
   private UIElement selectedMainEditorPanel;

   public UIFilmPanel(UIDashboard dashboard) {
      super(dashboard);
      this.playerToCamera = BBSSettings.editorPlayerFollowsCamera.get();
      this.runner = new RunnerCameraController(this, playing -> this.notifyServer(playing ? ActionState.PLAY : ActionState.PAUSE));
      this.runner.getContext().captureSnapshots();
      this.recorder = new UIFilmRecorder(this);
      this.main = new UIElement();
      this.editArea = new UIElement();
      this.preview = new UIFilmPreview(this);
      this.cameraEditor = new UIClipsPanel(this, BBSMod.getFactoryCameraClips()).target(this.editArea);
      this.cameraEditor.full(this.main);
      this.cameraEditor.clips.context(menu -> UIAudioRecorder.addOption(this, menu));
      this.replayEditor = new UIReplaysEditor(this);
      this.replayEditor.full(this.main).setVisible(false);
      this.actionEditor = new UIClipsPanel(this, BBSMod.getFactoryActionClips()).target(this.editArea);
      this.actionEditor.setVisible(false);
      this.replayEditor.attachActionTimeline(this.actionEditor);
      this.selectedMainEditorPanel = this.cameraEditor;
      this.openFilmMenu = new UIIcon(Icons.GEAR, b -> this.getContext().replaceContextMenu(this::fillFilmContextMenu));
      this.openCameraEditor = new UIIcon(Icons.FRUSTUM, b -> this.showPanel(this.cameraEditor));
      this.openReplayEditor = new UIIcon(Icons.SCENE, b -> this.showPanel(this.replayEditor));
      this.layoutLock = new UIIcon(() -> this.dock.isLocked() ? Icons.LOCKED : Icons.UNLOCKED, b -> this.toggleLayoutLock());
      this.layoutLock.tooltip(() -> (this.dock.isLocked() ? UIKeys.FILM_LAYOUT_UNLOCK : UIKeys.FILM_LAYOUT_LOCK).get());
      this.layoutPresetsController = new UICopyPasteController(PresetManager.LAYOUTS, "_CopyFilmLayout")
         .supplier(this::getFilmLayoutPresetData)
         .consumer(this::applyFilmLayoutFromPreset);
      this.openFilmMenu.tooltip(UIKeys.FILM_OPTIONS);
      this.openCameraEditor.tooltip(UIKeys.FILM_OPEN_CAMERA_EDITOR);
      this.openReplayEditor.tooltip(UIKeys.FILM_OPEN_REPLAY_EDITOR);
      TourAnchors.register("film.preview", () -> this.preview);
      TourAnchors.register("film.editors", () -> this.openCameraEditor, () -> this.openReplayEditor);
      TourAnchors.register("film.timeline", () -> this.main);
      TourAnchors.register("film.properties", () -> this.editArea);
      TourAnchors.register("film.export", () -> this.preview.recordVideo);
      this.actions()
         .editor(this.openCameraEditor, this.cameraEditor::isVisible)
         .editor(this.openReplayEditor, this.replayEditor::isVisible)
         .layout(this.layoutLock, () -> this.dock.isLocked())
         .menu(this.openFilmMenu);
      this.main.add(this.cameraEditor, this.replayEditor);
      this.add(this.controller);
      this.overlay.namesList.setFileIcon(Icons.FILM);
      IKey modes = UIKeys.CAMERA_EDITOR_KEYS_MODES_TITLE;
      IKey editor = UIKeys.CAMERA_EDITOR_KEYS_EDITOR_TITLE;
      IKey looping = UIKeys.CAMERA_EDITOR_KEYS_LOOPING_TITLE;
      Supplier<Boolean> active = () -> !this.isFlying();
      this.keys().register(Keys.PLAUSE, () -> this.preview.plause.clickItself()).active(active).category(editor);
      this.keys().register(Keys.NEXT_CLIP, () -> this.setCursor(this.data.camera.findNextTick(this.getCursor()))).active(active).category(editor);
      this.keys().register(Keys.PREV_CLIP, () -> this.setCursor(this.data.camera.findPreviousTick(this.getCursor()))).active(active).category(editor);
      this.keys().register(Keys.NEXT, () -> this.setCursor(this.getCursor() + 1)).active(active).category(editor);
      this.keys().register(Keys.PREV, () -> this.setCursor(this.getCursor() - 1)).active(active).category(editor);
      this.keys().register(Keys.UNDO, this::undo).category(editor);
      this.keys().register(Keys.REDO, this::redo).category(editor);
      this.keys().register(Keys.FLIGHT, this::toggleFlight).active(() -> this.data != null).category(modes);
      this.keys().register(Keys.LOOPING, () -> {
         BBSSettings.editorLoop.set(Boolean.valueOf(!BBSSettings.editorLoop.get()));
         this.getContext().notifyInfo(UIKeys.CAMERA_EDITOR_KEYS_LOOPING_TOGGLE_NOTIFICATION);
      }).active(active).category(looping);
      this.keys().register(Keys.LOOPING_SET_MIN, () -> this.cameraEditor.clips.setLoopMin()).active(active).category(looping);
      this.keys().register(Keys.LOOPING_SET_MAX, () -> this.cameraEditor.clips.setLoopMax()).active(active).category(looping);
      Supplier<Boolean> hasFilm = () -> active.get() && this.data != null;
      this.keys().register(Keys.MARKER_ADD, this::addMarkerAtCursor).active(hasFilm).category(editor);
      this.keys().register(Keys.MARKER_NEXT, () -> this.setCursor(this.data.markers.findNextTick(this.getCursor()))).active(hasFilm).category(editor);
      this.keys().register(Keys.MARKER_PREV, () -> this.setCursor(this.data.markers.findPreviousTick(this.getCursor()))).active(hasFilm).category(editor);
      this.keys().register(Keys.JUMP_FORWARD, () -> this.setCursor(this.getCursor() + BBSSettings.editorJump.get())).active(active).category(editor);
      this.keys().register(Keys.JUMP_BACKWARD, () -> this.setCursor(this.getCursor() - BBSSettings.editorJump.get())).active(active).category(editor);
      this.keys().register(Keys.FILM_CONTROLLER_CYCLE_EDITORS, () -> {
         this.showPanel(MathUtils.cycler(this.getPanelIndex() + 1, this.panels));
         UIUtils.playClick();
      }).category(editor);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_ACTIONS, () -> {
         this.showPanel(this.replayEditor);
         this.replayEditor.setActionsMode(!this.replayEditor.isActionsMode());
         UIUtils.playClick();
      }).category(editor);
      this.keys().register(Keys.FILM_CONTROLLER_NEXT_DOCK_TAB, () -> {
         if (this.dock.cycleDockStackTab(1)) {
            UIUtils.playClick();
         }
      }).active(active).category(editor);
      this.keys().register(Keys.FILM_CONTROLLER_PREV_DOCK_TAB, () -> {
         if (this.dock.cycleDockStackTab(-1)) {
            UIUtils.playClick();
         }
      }).active(active).category(editor);
      this.keys().register(Keys.DOCK_MAXIMIZE, () -> {
         if (this.dock.toggleMaximizeUnderCursor()) {
            UIUtils.playClick();
         }
      }).active(active).category(editor);
      this.keys().register(Keys.DOCK_UNDO_LAYOUT, () -> {
         if (this.dock.undoLayout()) {
            UIUtils.playClick();
         }
      }).active(active).category(editor);
      this.dock = new UIDockLayout();
      this.dock.relative(this.editor).w(1.0F).h(1.0F);
      this.dock
         .source(this.createLayoutSource())
         .locked(!BBSSettings.editorLayoutSettings.isDockUnlocked("film"))
         .frameless("preview")
         .gate(this::hasFilmInCurrentTab)
         .ensure(this::ensureFilmLayoutPanels)
         .onChanged(this::onDockLayoutChanged)
         .onLayoutSettled(this::applyPreviewSizeToBBS);
      this.dock.addPanel("editArea", this.editArea, Icons.EDITOR, UIKeys.FILM_PANELS_EDIT_AREA);
      this.dock.addPanel("main", this.main, Icons.FILM, UIKeys.FILM_PANELS_MAIN);
      this.dock.addPanel("preview", this.preview, Icons.VIDEO_CAMERA, UIKeys.FILM_PANELS_PREVIEW);
      this.dock.addPanel("replaysList", this.replayEditor.replaysList, Icons.LIST, UIKeys.FILM_PANELS_REPLAYS_LIST);
      this.dock.addPanel("replayProps", this.replayEditor.replayProperties, Icons.PROPERTIES, UIKeys.FILM_PANELS_REPLAY_PROPS);
      this.dock.mount();
      this.editor.add(this.dock);
      this.fill(null);
      this.flightEditTime.mark();
      this.panels.add(this.cameraEditor);
      this.panels.add(this.replayEditor);
      this.secretPlay = new UIElement();
      this.secretPlay
         .keys()
         .register(Keys.PLAUSE, () -> this.preview.plause.clickItself())
         .active(() -> !this.isFlying() && !this.canBeSeen() && this.data != null)
         .category(editor);
      this.setUndoId("film_panel");
      this.cameraEditor.setUndoId("camera_editor");
      this.replayEditor.setUndoId("replay_editor");
      this.actionEditor.setUndoId("action_editor");
      UIElement element = new UIElement() {
         @Override
         protected boolean subMouseScrolled(UIContext context) {
            if (Window.isCtrlPressed() && !UIFilmPanel.this.isFlying() && UIFilmPanel.this.isCursorOverTimeline(context)) {
               int magnitude = Window.isShiftPressed() ? BBSSettings.editorJump.get() : 1;
               int newCursor = UIFilmPanel.this.getCursor() + (int)Math.copySign((double)magnitude, context.mouseWheel);
               UIFilmPanel.this.setCursor(newCursor);
               return true;
            } else {
               return super.subMouseScrolled(context);
            }
         }
      };
      this.add(element);
      this.add(new UIUndoKeys(this::undo, this::redo).full(this));
      IValueListener refreshPreviewOnVideoResolution = (v, f) -> {
         if (this.isVisible()) {
            this.applyPreviewSizeToBBS();
         }
      };
      BBSSettings.videoWidth.postCallback(refreshPreviewOnVideoResolution);
      BBSSettings.videoHeight.postCallback(refreshPreviewOnVideoResolution);
      BBSSettings.editorPreviewSizeMode.postCallback(refreshPreviewOnVideoResolution);
      BBSSettings.editorPreviewCustomWidth.postCallback(refreshPreviewOnVideoResolution);
      BBSSettings.editorPreviewCustomHeight.postCallback(refreshPreviewOnVideoResolution);
      BBSSettings.editorPreviewResolutionScale.postCallback(refreshPreviewOnVideoResolution);
      this.mountLanding();
      this.onOpen(this::pickUpRecording);
      this.onAppear(this::enterEditing);
      this.onDisappear(this::leaveEditing);
      this.onClose(this::leaveScreen);
   }

   private boolean isCursorOverTimeline(UIContext context) {
      return this.isCursorOverClipsTimeline(this.cameraEditor, context)
         || this.isCursorOverClipsTimeline(this.actionEditor, context)
         || this.isCursorOverReplayTimeline(context);
   }

   private boolean isCursorOverClipsTimeline(UIClipsPanel panel, UIContext context) {
      return panel != null && panel.isVisible() && panel.clips != null && panel.clips.isVisible() && panel.clips.area.isInside(context);
   }

   private boolean isCursorOverReplayTimeline(UIContext context) {
      return this.replayEditor != null
         && this.replayEditor.isVisible()
         && this.replayEditor.keyframeEditor != null
         && this.replayEditor.keyframeEditor.view != null
         && this.replayEditor.keyframeEditor.view.isVisible()
         && this.replayEditor.keyframeEditor.view.area.isInside(context);
   }

   @Override
   public IKey getNewTabLabel() {
      return UIKeys.FILM_TABS_NEW_TAB;
   }

   @Override
   public Icon getTabIcon(String id) {
      return id == null ? Icons.SEARCH : Icons.FILM;
   }

   public void updateTabVisibility() {
      this.dock.refreshVisibility();
   }

   private void onDockLayoutChanged() {
      this.updateMainEditorVisibility(this.hasFilmInCurrentTab());
      this.syncLanding();
   }

   private boolean hasFilmInCurrentTab() {
      return this.tabs.getCurrentId() != null;
   }

   private void updateMainEditorVisibility(boolean hasFilm) {
      UIElement selected = (UIElement)(this.selectedMainEditorPanel == null ? this.cameraEditor : this.selectedMainEditorPanel);
      boolean mainActive = this.dock.isPanelActive("main");
      boolean editAreaActive = this.dock.isPanelActive("editArea");
      boolean visible = hasFilm && (mainActive || editAreaActive);
      boolean cameraVisible = visible && selected == this.cameraEditor;
      boolean replayVisible = visible && selected == this.replayEditor;
      this.cameraEditor.setVisible(cameraVisible);
      this.replayEditor.setVisible(replayVisible);
      this.cameraEditor.setTimelineVisible(mainActive && cameraVisible);
      this.cameraEditor.setPropertiesVisible(editAreaActive && cameraVisible);
      this.replayEditor.setTimelineVisible(mainActive && replayVisible);
      this.replayEditor.setPropertiesVisible(editAreaActive && replayVisible);
   }

   private ValueEditorLayout getFilmLayoutSettings() {
      return BBSSettings.editorLayoutSettings;
   }

   private void toggleLayoutLock() {
      this.dock.toggleLock();
      this.getFilmLayoutSettings().setDockUnlocked("film", !this.dock.isLocked());
   }

   public boolean isReplayEditorSelected() {
      return this.selectedMainEditorPanel == this.replayEditor;
   }

   private String currentEditorLayoutId() {
      return this.selectedMainEditorPanel == this.replayEditor ? "film.replay" : "film.camera";
   }

   private String currentLayoutId() {
      String id = this.currentEditorLayoutId();
      return this.getFilmLayoutSettings().isBound(id) ? id : "film";
   }

   private EditorLayoutNode getCurrentFilmLayoutRoot() {
      return this.getFilmLayoutSettings().getLayout(this.currentLayoutId(), EditorLayoutNode::defaultFilmLayout);
   }

   private void setCurrentFilmLayoutRoot(EditorLayoutNode root) {
      this.getFilmLayoutSettings().setLayout(this.currentLayoutId(), root);
   }

   private boolean isCurrentFilmLayoutBound() {
      return this.getFilmLayoutSettings().isBound(this.currentEditorLayoutId());
   }

   private void toggleCurrentFilmLayoutBinding() {
      ValueEditorLayout layout = this.getFilmLayoutSettings();
      String id = this.currentEditorLayoutId();
      layout.setBound(id, !layout.isBound(id), this.getCurrentFilmLayoutRoot());
      this.dock.refresh();
   }

   private ILayoutSource createLayoutSource() {
      return new ILayoutSource() {
         @Override
         public EditorLayoutNode getRoot() {
            return UIFilmPanel.this.getCurrentFilmLayoutRoot();
         }

         @Override
         public void setRoot(EditorLayoutNode root) {
            UIFilmPanel.this.setCurrentFilmLayoutRoot(root);
         }

         @Override
         public EditorLayoutNode getDefault() {
            return EditorLayoutNode.defaultFilmLayout();
         }

         @Override
         public Set<String> getHiddenPanels() {
            return UIFilmPanel.this.getFilmLayoutSettings().getHiddenPanels(UIFilmPanel.this.currentLayoutId());
         }

         @Override
         public void setHiddenPanels(Set<String> hidden) {
            UIFilmPanel.this.getFilmLayoutSettings().setHiddenPanels(UIFilmPanel.this.currentLayoutId(), hidden);
         }
      };
   }

   private MapType getFilmLayoutPresetData() {
      MapType data = new MapType();
      data.put("film_layout", this.dock.getLayoutRoot().toData());
      return data;
   }

   public void applyLayoutPreset(MapType data) {
      this.applyFilmLayoutFromPreset(data, 0, 0);
   }

   private void applyFilmLayoutFromPreset(MapType data, int mouseX, int mouseY) {
      BaseType layoutData = data.get("film_layout");
      if (layoutData != null) {
         this.dock.applyLayoutRoot(EditorLayoutNode.fromData(layoutData));
      }
   }

   private void resetFilmLayout() {
      this.dock.resetLayout();
   }

   private EditorLayoutNode ensureFilmLayoutPanels(EditorLayoutNode root) {
      HashSet<String> ids = new HashSet<>();
      EditorLayoutNode.collectPanelIds(root, ids);
      boolean hasList = ids.contains("replaysList");
      boolean hasProps = ids.contains("replayProps");
      if (hasList && hasProps) {
         return root;
      } else {
         EditorLayoutNode out = root;
         if (!hasList) {
            out = EditorLayoutNode.copyWithInsertSplitAt(root, "editArea", "replaysList", 3);
         }

         if (!hasProps) {
            out = EditorLayoutNode.copyWithInsertSplitAt(out, "replaysList", "replayProps", 1);
         }

         return out;
      }
   }

   private void fillFilmContextMenu(ContextMenuManager menu) {
      menu.action(Icons.LAYOUT, UIKeys.FILM_LAYOUT_PRESETS, this::openLayoutPresetsMenu);
      menu.action(Icons.LINK, UIKeys.FILM_LAYOUT_BIND_TO_EDITOR, this.isCurrentFilmLayoutBound(), this::toggleCurrentFilmLayoutBinding);
      menu.action(Icons.REFRESH, UIKeys.FILM_LAYOUT_RESET, this::resetFilmLayout);
      this.dock.fillHiddenPanelsMenu(menu);
      menu.action(
         Icons.LIST,
         UIKeys.FILM_OPEN_HISTORY,
         () -> {
            this.flushUndo();
            UIOverlay.addOverlay(
               this.getContext(), new UIUndoHistoryOverlay(UIKeys.FILM_HISTORY_TITLE, this.getUndoHandler().getUndoManager(), this::getData, null), 200, 0.6F
            );
         }
      );
      menu.action(Icons.ARROW_RIGHT, UIKeys.FILM_MOVE_TITLE, () -> {
         UIFilmMoveOverlayPanel panel = new UIFilmMoveOverlayPanel(vector -> {
            int topLayer = this.data.camera.getTopLayer() + 1;
            int duration = this.data.camera.calculateDuration();
            double dx = vector.x;
            double dy = vector.y;
            double dz = vector.z;
            BaseValue.edit(this.data, __ -> {
               TranslateClip clip = new TranslateClip();
               clip.layer.set(Integer.valueOf(topLayer));
               clip.duration.set(Integer.valueOf(duration));
               clip.translate.get().set(dx, dy, dz);
               __.camera.addClip(clip);

               for (Replay replay : __.replays.getList()) {
                  for (Keyframe<Double> keyframe : replay.keyframes.x.getKeyframes()) {
                     keyframe.setValue(keyframe.getValue() + dx);
                  }

                  for (Keyframe<Double> keyframe : replay.keyframes.y.getKeyframes()) {
                     keyframe.setValue(keyframe.getValue() + dy);
                  }

                  for (Keyframe<Double> keyframe : replay.keyframes.z.getKeyframes()) {
                     keyframe.setValue(keyframe.getValue() + dz);
                  }

                  replay.actions.shift(dx, dy, dz);
               }
            });
         });
         panel.difference(this::getMoveToPlayerOffset);
         UIOverlay.addOverlay(this.getContext(), panel, 240, 140);
      });
      menu.action(Icons.TIME, UIKeys.FILM_INSERT_SPACE_TITLE, () -> {
         UINumberOverlayPanel panel = new UINumberOverlayPanel(UIKeys.FILM_INSERT_SPACE_TITLE, UIKeys.FILM_INSERT_SPACE_DESCRIPTION, d -> {
            if (d.intValue() > 0) {
               for (Replay replay : this.data.replays.getList()) {
                  for (KeyframeChannel<?> channel : replay.keyframes.getChannels()) {
                     channel.insertSpace(this.getCursor(), d.intValue());
                  }

                  for (KeyframeChannel channel : replay.properties.tracks.values()) {
                     channel.insertSpace(this.getCursor(), d.intValue());
                  }
               }
            }
         });
         panel.value.limit(1.0).integer().setValue(1.0);
         UIOverlay.addOverlay(this.getContext(), panel);
      });
      menu.action(
         Icons.GEAR,
         UIKeys.FILM_PLAYER_SETTINGS,
         () -> UIOverlay.addOverlay(this.getContext(), new UIFilmPlayerSettingsOverlayPanel(this.getData(), this.getCursor()), 280, 0.4F)
      );
      menu.action(
         Icons.HELP,
         L10n.lang("bbs.ui.film.details.button"),
         () -> UIOverlay.addOverlay(this.getContext(), new UIFilmDetailsOverlayPanel(this.getData()), 300, 260)
      );
   }

   private Vector3d getMoveToPlayerOffset(boolean round) {
      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return new Vector3d();
      } else {
         Vector3d first = this.getFirstReplayPosition();
         double px = round ? (double)Math.round(player.method_23317()) : player.method_23317();
         double py = round ? (double)Math.round(player.method_23318()) : player.method_23318();
         double pz = round ? (double)Math.round(player.method_23321()) : player.method_23321();
         return new Vector3d(px - first.x, py - first.y, pz - first.z);
      }
   }

   private Vector3d getFirstReplayPosition() {
      Replay selected = this.replayEditor.getReplay();
      if (selected == null || selected.keyframes.x.isEmpty() && selected.keyframes.y.isEmpty() && selected.keyframes.z.isEmpty()) {
         for (Replay replay : this.data.replays.getList()) {
            if (!replay.keyframes.x.isEmpty() || !replay.keyframes.y.isEmpty() || !replay.keyframes.z.isEmpty()) {
               return new Vector3d(
                  replay.keyframes.x.isEmpty() ? 0.0 : replay.keyframes.x.get(0).getValue(),
                  replay.keyframes.y.isEmpty() ? 0.0 : replay.keyframes.y.get(0).getValue(),
                  replay.keyframes.z.isEmpty() ? 0.0 : replay.keyframes.z.get(0).getValue()
               );
            }
         }

         return new Vector3d();
      } else {
         return new Vector3d(
            selected.keyframes.x.isEmpty() ? 0.0 : selected.keyframes.x.get(0).getValue(),
            selected.keyframes.y.isEmpty() ? 0.0 : selected.keyframes.y.get(0).getValue(),
            selected.keyframes.z.isEmpty() ? 0.0 : selected.keyframes.z.get(0).getValue()
         );
      }
   }

   private void openLayoutPresetsMenu() {
      UIContext context = this.getContext();
      this.layoutPresetsController.openPresets(context, context.mouseX, context.mouseY);
   }

   @Override
   public void resize() {
      super.resize();
      this.updateTabVisibility();
      if (!this.recorder.isExporting() && !this.dock.isAnySplitterDragging() && this.preview.area.w >= 2 && this.preview.area.h >= 2) {
         this.applyPreviewSizeToBBS();
      }
   }

   public void startQueueExportFromOpenTabs() {
      UIContext context = this.getContext();
      if (!this.recorder.isExporting() && this.queueExporter == null) {
         FilmQueueExporter exporter = FilmQueueExporter.fromOpenTabs(this);
         if (exporter == null) {
            if (context != null) {
               context.notifyError(UIKeys.FILM_RENDER_QUEUE_EMPTY);
            }
         } else {
            this.queueExporter = exporter;
            if (context != null) {
               context.notifyInfo(UIKeys.FILM_RENDER_QUEUE_STARTED.format(exporter.totalCount()));
            }

            exporter.start();
         }
      }
   }

   public void clearQueueExporter(FilmQueueExporter exporter) {
      if (this.queueExporter == exporter) {
         this.queueExporter = null;
      }
   }

   public static void applyExportSizeToBBS() {
      int w = Math.max(2, BBSSettings.videoWidth.get());
      int h = Math.max(2, BBSSettings.videoHeight.get());
      if (w % 2 != 0) {
         w++;
      }

      if (h % 2 != 0) {
         h++;
      }

      BBSRendering.setCustomSize(true, w, h);
   }

   public void restorePreviewSize() {
      this.applyPreviewSizeToBBS();
   }

   private void applyPreviewSizeToBBS() {
      if (!this.recorder.isExporting()) {
         int previewMode = BBSSettings.editorPreviewSizeMode.get();
         int w;
         int h;
         if (previewMode == 0) {
            w = Math.max(2, BBSSettings.videoWidth.get());
            h = Math.max(2, BBSSettings.videoHeight.get());
         } else if (previewMode == 1) {
            w = Math.max(2, BBSSettings.editorPreviewCustomWidth.get());
            h = Math.max(2, BBSSettings.editorPreviewCustomHeight.get());
         } else {
            float scale = BBSSettings.editorPreviewResolutionScale.get();
            if (this.cameraEditor.isVisible()) {
               int previewW = Math.max(2, this.preview.area.w);
               int previewH = Math.max(2, this.preview.area.h);
               int exportW = Math.max(2, BBSSettings.videoWidth.get());
               int exportH = Math.max(2, BBSSettings.videoHeight.get());
               Vector2i resized = Vectors.resize((float)exportW / (float)exportH, previewW, previewH);
               w = Math.max(2, (int)((float)resized.x * scale));
               h = Math.max(2, (int)((float)resized.y * scale));
            } else {
               int previewW = this.preview.area.w;
               int previewH = this.preview.area.h;
               w = Math.max(2, (int)((float)previewW * scale));
               h = Math.max(2, (int)((float)previewH * scale));
            }
         }

         if (w % 2 != 0) {
            w++;
         }

         if (h % 2 != 0) {
            h++;
         }

         boolean applied = w != BBSRendering.getVideoWidth() || h != BBSRendering.getVideoHeight();
         if (applied) {
            BBSRendering.setCustomSize(true, w, h);
         }
      }
   }

   public void pickClip(Clip clip, UIClipsPanel panel) {
      if (panel == this.cameraEditor) {
         this.setFlight(false);
      }
   }

   public int getPanelIndex() {
      for (int i = 0; i < this.panels.size(); i++) {
         if (this.panels.get(i).isVisible()) {
            return i;
         }
      }

      return -1;
   }

   public void showPanel(int index) {
      if (index >= 0 && index < this.panels.size()) {
         this.showPanel(this.panels.get(index));
      }
   }

   public void showPanel(UIElement element) {
      this.cameraEditor.clips.embedView(null);
      EditorLayoutNode previousRoot = this.getCurrentFilmLayoutRoot();
      int index = this.getPanelIndex();
      if (index >= 0) {
         this.captureTimelineViewport(this.panels.get(index));
      }

      this.selectedMainEditorPanel = element;
      if (previousRoot != this.getCurrentFilmLayoutRoot()) {
         this.dock.refresh();
      } else {
         this.updateMainEditorVisibility(this.hasFilmInCurrentTab());
      }

      this.applyTimelineViewport(element);
      this.applyPreviewSizeToBBS();
      if (this.isFlying()) {
         this.toggleFlight();
      }
   }

   private void captureTimelineViewport(UIElement panel) {
      if (panel == this.cameraEditor) {
         this.timelineXMin = this.cameraEditor.clips.getXAxis().getMinValue();
         this.timelineXMax = this.cameraEditor.clips.getXAxis().getMaxValue();
      } else if (panel == this.replayEditor && this.replayEditor.keyframeEditor != null) {
         this.timelineXMin = this.replayEditor.keyframeEditor.view.getXAxis().getMinValue();
         this.timelineXMax = this.replayEditor.keyframeEditor.view.getXAxis().getMaxValue();
      }
   }

   private void applyTimelineViewport(UIElement panel) {
      if (!Double.isNaN(this.timelineXMin) && !Double.isNaN(this.timelineXMax) && !(this.timelineXMin >= this.timelineXMax)) {
         if (panel == this.cameraEditor) {
            this.cameraEditor.clips.getXAxis().view(this.timelineXMin, this.timelineXMax);
         } else if (panel == this.replayEditor && this.replayEditor.keyframeEditor != null) {
            this.replayEditor.keyframeEditor.view.getXAxis().view(this.timelineXMin, this.timelineXMax);
         }
      }
   }

   private void captureTimelineScroll() {
      if (this.data != null && this.data.getId() != null) {
         String id = this.data.getId();
         this.cameraScrolls.save(id, this.cameraEditor.clips.vertical.getScroll());
         this.actionScrolls.save(id, this.actionEditor.clips.vertical.getScroll());
         if (this.replayEditor.keyframeEditor != null) {
            this.replayScrolls.save(id, this.replayEditor.keyframeEditor.view.getDopeSheet().getYAxis().getScroll());
         }
      }
   }

   private void restoreTimelineScroll() {
      if (this.data != null && this.data.getId() != null) {
         String id = this.data.getId();
         if (this.cameraScrolls.has(id)) {
            this.restoreClipsScroll(this.cameraEditor.clips, this.cameraScrolls.get(id));
         }

         if (this.actionScrolls.has(id)) {
            this.restoreClipsScroll(this.actionEditor.clips, this.actionScrolls.get(id));
         }

         if (this.replayScrolls.has(id) && this.replayEditor.keyframeEditor != null) {
            this.replayEditor.keyframeEditor.view.getDopeSheet().getYAxis().setScroll(this.replayScrolls.get(id));
         }
      }
   }

   private void restoreClipsScroll(UIClips clips, double scroll) {
      if (clips.getClips() != null) {
         clips.updateScrollSize();
         clips.vertical.setScroll(scroll);
      }
   }

   public UIFilmController getController() {
      return this.controller;
   }

   public UIFilmUndoHandler getUndoHandler() {
      return this.undoHandler;
   }

   public RunnerCameraController getRunner() {
      return this.runner;
   }

   @Override
   protected UICRUDOverlayPanel createOverlayPanel() {
      UIFilmOverlayPanel crudPanel = new UIFilmOverlayPanel(this.getTitle(), this, this::pickData);
      this.duplicateFilm = new UIIcon(
         Icons.SCENE,
         b -> {
            UIPromptOverlayPanel panel = new UIPromptOverlayPanel(
               UIKeys.GENERAL_DUPE, UIKeys.PANELS_MODALS_DUPE, str -> this.dupeData(crudPanel.namesList.getPath(str).toString())
            );
            panel.text.setText(crudPanel.namesList.getCurrentFirst().getLast());
            panel.text.filename();
            UIOverlay.addOverlay(this.getContext(), panel);
         }
      );
      crudPanel.icons.add(this.duplicateFilm);
      return crudPanel;
   }

   private void dupeData(String name) {
      if (this.getData() != null && !this.overlay.namesList.hasInHierarchy(name)) {
         this.save();
         this.overlay.namesList.addFile(name);
         Film data = this.createDuplicateFilm(name, this.data);
         this.fill(data);
         this.save();
      }
   }

   private Film createDuplicateFilm(String name, Film source) {
      Film data = new Film();
      Position position = new Position();
      IdleClip idle = new IdleClip();
      int tick = this.getCursor();
      position.set(this.getCamera());
      idle.duration.set(Integer.valueOf(BBSSettings.getDefaultDuration()));
      idle.position.set(position);
      data.camera.addClip(idle);
      data.setId(name);
      data.stampCreationTimeNow();

      for (Replay replay : source.replays.getList()) {
         Replay copy = new Replay(replay.getId());
         copy.form.set(FormUtils.copy(replay.form.get()));

         for (KeyframeChannel<?> channel : replay.keyframes.getChannels()) {
            if (!channel.isEmpty()) {
               KeyframeChannel newChannel = (KeyframeChannel)copy.keyframes.get(channel.getId());
               newChannel.insert(0.0F, channel.interpolate((float)tick));
            }
         }

         for (Entry<TrackId, KeyframeChannel> entry : replay.properties.tracks.entrySet()) {
            KeyframeChannel channelx = entry.getValue();
            if (!channelx.isEmpty()) {
               KeyframeChannel newChannel = new KeyframeChannel(channelx.getId(), channelx.getFactory());
               KeyframeSegment segment = channelx.find((float)tick);
               if (segment != null) {
                  newChannel.insert(0.0F, segment.createInterpolated());
               }

               if (!newChannel.isEmpty()) {
                  copy.properties.put(entry.getKey(), newChannel);
               }
            }
         }

         data.replays.add(copy);
      }

      return data;
   }

   private void pickUpRecording() {
      Recorder recorder = BBSModClient.getFilms().stopRecording();
      if (recorder != null && !recorder.hasNotStarted()) {
         this.applyRecordedKeyframes(recorder, this.data);
      }
   }

   public void receiveActions(String filmId, int replayId, int tick, BaseType clips) {
      Film film = this.data;
      if (film != null && film.getId().equals(filmId) && CollectionUtils.inRange(film.replays.getList(), replayId)) {
         BaseValue.edit(film.replays.getList().get(replayId), 1, replay -> {
            Clips newClips = new Clips("", BBSMod.getFactoryActionClips());
            newClips.fromData(clips);
            replay.actions.copyOver(newClips, tick);
         });
      }

      this.save();
   }

   public void applyRecordedKeyframes(Recorder recorder, Film film) {
      int replayId = recorder.exception;
      Replay rp = CollectionUtils.getSafe(film.replays.getList(), replayId);
      recorder.keyframes.compressItemChannels();
      if (rp != null) {
         BaseValue.edit(film, f -> {
            rp.keyframes.copyOver(recorder.keyframes, 0);
            f.hp.set(Float.valueOf(recorder.hp));
            f.hunger.set(Float.valueOf(recorder.hunger));
            f.xpLevel.set(Integer.valueOf(recorder.xpLevel));
            f.xpProgress.set(Float.valueOf(recorder.xpProgress));
         });
      }

      this.applyRecordedMobs(recorder, film);
   }

   private void applyRecordedMobs(Recorder recorder, Film film) {
      if (!recorder.mobs.isEmpty()) {
         BaseValue.edit(film, f -> {
            for (Recorder.RecordedMob mob : recorder.mobs) {
               Replay replay = f.replays.addReplay();
               mob.keyframes.compressItemChannels();
               replay.category.set("");
               replay.form.set(mob.form);
               replay.keyframes.copyOver(mob.keyframes, 0);
            }
         });
         this.replayEditor.replaysList.replays.refreshReplayList();
         this.controller.createEntities();
      }
   }

   private void enterEditing() {
      if (this.getContext() != null) {
         if (this.data != null) {
            BBSModClient.getFilms().unfreeze(this.data.getId());
         }

         BBSRendering.setCustomSize(true);
         MorphRenderer.hidePlayer = true;
         CameraController cameraController = this.getCameraController();
         this.fillData();
         this.setFlight(false);
         cameraController.add(this.runner);
         this.getContext().menu.getRoot().add(this.secretPlay);
         this.notifyServer(ActionState.RESTART);
      }
   }

   private void leaveScreen() {
      if (this.queueExporter != null) {
         this.queueExporter.cancel();
      }

      this.cameraEditor.embedView(null);
      this.replayEditor.close();
      this.freezeFrame();
   }

   private void freezeFrame() {
      if (this.data != null && class_310.method_1551().field_1687 != null && this.dashboard.getPanels().panel == this) {
         if (BBSSettings.editorKeepFrameOnExit.get()) {
            BBSModClient.getFilms().freeze(this.data, this.getCursor(), this.controller.isPaused());
         } else {
            BBSModClient.getFilms().unfreeze(this.data.getId());
         }
      }
   }

   private void leaveEditing() {
      BBSRendering.setCustomSize(false);
      MorphRenderer.hidePlayer = false;
      this.setFlight(false);
      this.getCameraController().remove(this.runner);
      this.disableContext();
      this.secretPlay.removeFromParent();
      this.notifyServer(ActionState.STOP);
   }

   private void disableContext() {
      this.runner.getContext().shutdown();
   }

   @Override
   public boolean needsBackground() {
      return true;
   }

   @Override
   public boolean canPause() {
      return false;
   }

   @Override
   public boolean canRefresh() {
      return false;
   }

   @Override
   public ContentType getType() {
      return ContentType.FILMS;
   }

   @Override
   public IKey getTitle() {
      return UIKeys.FILM_TITLE;
   }

   @Override
   public IKey getCreateLabel() {
      return UIKeys.FILM_LANDING_NEW;
   }

   @Override
   public IKey getListLabel() {
      return UIKeys.FILM_LANDING_LIST;
   }

   public void fillDefaultData(Film data) {
      super.fillDefaultData(data);
      IdleClip clip = new IdleClip();
      Camera camera = new Camera();
      class_310 mc = class_310.method_1551();
      camera.set(mc.field_1724, MathUtils.toRad((float)((Integer)mc.field_1690.method_41808().method_41753()).intValue()));
      clip.layer.set(Integer.valueOf(8));
      clip.duration.set(Integer.valueOf(BBSSettings.getDefaultDuration()));
      clip.fromCamera(camera);
      data.camera.addClip(clip);
      data.stampCreationTimeNow();
      this.newFilm = true;
   }

   public void fill(Film data) {
      this.notifyServer(ActionState.STOP);
      this.captureTimelineScroll();
      super.fill(data);
      this.restoreTimelineScroll();
      this.notifyServer(ActionState.RESTART);
   }

   protected void fillData(Film data) {
      if (this.data != null) {
         this.disableContext();
      }

      if (data != null) {
         this.undoHandler = new UIFilmUndoHandler(this);
         data.preCallback(this.undoHandler::handlePreValues);
      } else {
         this.undoHandler = null;
      }

      this.openFilmMenu.setEnabled(data != null);
      this.layoutLock.setEnabled(data != null);
      this.openCameraEditor.setEnabled(data != null);
      this.openReplayEditor.setEnabled(data != null);
      this.duplicateFilm.setEnabled(data != null);
      this.actionEditor.setClips(null);
      this.runner.setWork(data == null ? null : data.camera);
      this.cameraEditor.setClips(data == null ? null : data.camera);
      this.replayEditor.setFilm(data);
      this.cameraEditor.pickClip(null);
      this.fillData();
      this.controller.createEntities();
      if (this.newFilm) {
         Clip main = this.data.camera.get(0);
         this.cameraEditor.clips.setSelected(main);
         this.cameraEditor.pickClip(main);
      }

      this.entered = data != null;
      this.newFilm = false;
      if (data != null) {
         this.filmUserActivity.onFilmOpened();
      } else {
         this.filmUserActivity.reset();
      }

      this.updateTabVisibility();
   }

   public void undo() {
      this.flushUndo();
      if (this.data != null && this.undoHandler.getUndoManager().undo(this.data)) {
         UIUtils.playClick();
      }
   }

   public void redo() {
      this.flushUndo();
      if (this.data != null && this.undoHandler.getUndoManager().redo(this.data)) {
         UIUtils.playClick();
      }
   }

   public void flushUndo() {
      if (this.undoHandler != null) {
         this.undoHandler.submitUndo(true);
      }
   }

   public boolean isFlying() {
      return this.dashboard.orbitUI.canControl();
   }

   public void toggleFlight() {
      this.setFlight(!this.isFlying());
   }

   public void setFlight(boolean flight) {
      if (flight) {
         this.controller.stopGizmoInteraction();
      }

      if (!this.isRunning() || !flight) {
         if (!flight) {
            this.persistFlightFov();
            if (this.undoHandler != null) {
               this.undoHandler.getUndoManager().markLastUndoNoMerging();
            } else {
               this.lastPosition.set(Position.ZERO);
            }
         } else {
            this.lastPosition.set(Position.ZERO);
            this.dashboard.orbit.apply(this.position);
         }

         this.runner.setManual(flight ? this.position : null);
         this.dashboard.orbitUI.setControl(flight);
      }
   }

   private void persistFlightFov() {
      if (BBSSettings.fov != null) {
         BBSSettings.fov.set(Float.valueOf(this.position.angle.fov));
      }
   }

   public Vector2i getLoopingRange() {
      Clip clip = this.cameraEditor.getClip();
      int min = -1;
      int max = -1;
      if (clip != null) {
         min = clip.tick.get();
         max = min + clip.duration.get();
      }

      UIClips clips = this.cameraEditor.clips;
      if (clips.loopMin != clips.loopMax && clips.loopMin >= 0 && clips.loopMin < clips.loopMax) {
         min = clips.loopMin;
         max = clips.loopMax;
      }

      max = Math.min(max, this.data.camera.calculateDuration());
      return new Vector2i(min, max);
   }

   @Override
   public void update() {
      if (this.getContext() != null && this.secretPlay.getParent() == null) {
         this.getContext().menu.getRoot().add(this.secretPlay);
      }

      this.playerToCamera = BBSSettings.editorPlayerFollowsCamera.get();
      this.controller.update();
      this.updateRestartOnSeek();
      if (this.playerToCamera && this.data != null && !this.controller.isControlling()) {
         this.teleportToCamera();
      }

      super.update();
   }

   @Override
   public void renderPanelBackground(UIContext context) {
      super.renderPanelBackground(context);
      Texture texture = BBSRendering.getTexture();
      if (texture != null) {
         context.batcher.box(0.0F, 0.0F, (float)context.menu.width, (float)context.menu.height, -16777216);
         int w = context.menu.width;
         int h = context.menu.height;
         Vector2i resize = Vectors.resize((float)texture.width / (float)texture.height, w, h);
         Area area = new Area();
         area.setSize(resize.x, resize.y);
         area.setPos((w - area.w) / 2, (h - area.h) / 2);
         context.batcher
            .texturedBox(
               texture.id,
               -1,
               (float)area.x,
               (float)area.y,
               (float)area.w,
               (float)area.h,
               0.0F,
               (float)texture.height,
               (float)texture.width,
               0.0F,
               texture.width,
               texture.height
            );
      }

      this.updateLogic(context);
   }

   @Override
   public void render(UIContext context) {
      if (this.lastTime == 0L) {
         this.lastTime = System.currentTimeMillis();
      }

      long now = System.currentTimeMillis();
      long diff = now - this.lastTime;
      this.lastTime = now;
      if (this.getData() != null) {
         class_310 mc = class_310.method_1551();
         if (this.filmUserActivity.shouldAccumulateActiveTime(mc, context, now)) {
            this.timeSpentActiveAccumulator += (double)diff;
         }

         if (this.timeSpentActiveAccumulator >= 1000.0) {
            long ticks = (long)(this.timeSpentActiveAccumulator / 50.0);
            this.getData().timeSpentActive.set(Long.valueOf(this.getData().timeSpentActive.get() + ticks));
            this.timeSpentActiveAccumulator -= (double)(ticks * 50L);
         }
      }

      this.dashboard
         .orbitUI
         .setFreeLook(this.isFlying() && BBSSettings.editorFlightFreeLook.get() && !this.controller.isControlling() && !UIOverlay.has(context));
      if (this.controller.isControlling() || this.dashboard.orbitUI.isFreeLook()) {
         context.mouseX = context.mouseY = -1;
      }

      this.controller.orbit.update(context);
      if (this.undoHandler != null) {
         this.undoHandler.submitUndo();
      }

      if (this.queueExporter != null) {
         this.queueExporter.tick(context);
      }

      this.updateLogic(context);
      this.area.render(context.batcher, BBSSettings.baseSurface());
      if (this.editor.isVisible()) {
         this.preview.area.render(context.batcher, -1157627904);
      }

      BBSSettings.lightInputs = true;

      try {
         super.render(context);
      } finally {
         BBSSettings.lightInputs = false;
      }

      if (this.entered) {
         class_746 player = class_310.method_1551().field_1724;
         class_243 pos = player.method_19538();
         Vector3d cameraPos = this.camera.position;
         double distance = cameraPos.distance(pos.field_1352, pos.field_1351, pos.field_1350);
         int value = (Integer)class_310.method_1551().field_1690.method_42503().method_41753();
         if (distance > (double)(value * 12)) {
            this.getContext().notifyError(UIKeys.FILM_TELEPORT_DESCRIPTION);
         }

         this.entered = false;
      }
   }

   private void updateLogic(UIContext context) {
      Clip clip = this.cameraEditor.getClip();
      if (BBSSettings.editorLoop.get() && this.isRunning()) {
         Vector2i loop = this.getLoopingRange();
         int min = loop.x;
         int max = loop.y;
         int ticks = this.getCursor();
         if (!this.recorder.isRecording() && !this.controller.isRecording() && min >= 0 && max >= 0 && min < max && (ticks >= max - 1 || ticks < min)) {
            this.setCursor(min);
         }
      }

      if (this.dashboard.orbitUI.canControl()) {
         this.dashboard.orbit.apply(this.position);
         Position current = new Position(this.getCamera());
         boolean check = this.flightEditTime.check();
         if (this.cameraEditor.getClip() != null
            && this.cameraEditor.isVisible()
            && this.controller.getPovMode() != 1
            && !this.lastPosition.equals(current)
            && check) {
            this.cameraEditor.editClip(current);
         }

         if (check) {
            this.lastPosition.set(current);
         }
      } else {
         this.dashboard.orbit.setup(this.getCamera());
      }

      if (this.lastRunning && !this.isRunning()) {
         this.lastRunning = this.runner.isRunning();
         if (BBSSettings.editorRewind.get()) {
            this.setCursor(0);
            this.notifyServer(ActionState.RESTART);
         }
      }
   }

   @Override
   public void startRenderFrame(float tickDelta) {
      super.startRenderFrame(tickDelta);
      this.controller.startRenderFrame(tickDelta);
   }

   @Override
   public void renderInWorld(WorldRenderContext context) {
      super.renderInWorld(context);
      if (!BBSRendering.isIrisShadowPass()) {
         this.lastProjection.set(RenderSystem.getProjectionMatrix());
         this.lastView.set(context.positionMatrix());
      }

      this.controller.renderFrame(context);
   }

   public void notifyServer(ActionState state) {
      if (this.data != null && ClientNetwork.isIsBBSModOnServer()) {
         String id = this.data.getId();
         int tick = this.getCursor();
         ClientNetwork.sendActionState(id, state, tick);
      }
   }

   public Camera getCamera() {
      return this.camera;
   }

   public Camera getWorldCamera() {
      return BBSModClient.getCameraController().camera;
   }

   public CameraController getCameraController() {
      return BBSModClient.getCameraController();
   }

   @Override
   public int getCursor() {
      return this.runner.ticks;
   }

   @Override
   public void setCursor(int value) {
      this.setCursor((float)value);
   }

   @Override
   public float getCursor(float transition) {
      return this.runner.getCursor(transition);
   }

   @Override
   public void setCursor(float value) {
      int ticks = (int)Math.max(0.0F, value);
      boolean moved = ticks != this.runner.ticks;
      this.flightEditTime.mark();
      this.lastPosition.set(Position.ZERO);
      this.runner.setCursor(value);
      this.notifyServer(ActionState.SEEK);
      if (moved && BBSSettings.editorRestartOnSeek.get()) {
         this.restartPending = true;
      }
   }

   private void addMarkerAtCursor() {
      if (this.data != null) {
         int tick = this.getCursor();
         FilmMarker marker = this.data.markers.getAt(tick);
         if (marker == null) {
            this.data.markers.addMarker(tick);
         } else {
            this.cameraEditor.clips.editMarker(marker);
         }
      }
   }

   public void restartActions() {
      this.restartPending = false;
      this.notifyServer(ActionState.RESTART);
      this.controller.createEntities();
   }

   private void updateRestartOnSeek() {
      int cursor = this.getCursor();
      boolean settled = cursor == this.lastRestartCursor;
      this.lastRestartCursor = cursor;
      if (this.restartPending && settled) {
         if (BBSSettings.editorRestartOnSeek.get() && this.canRestartOnSeek()) {
            this.restartActions();
         } else {
            this.restartPending = false;
         }
      }
   }

   private boolean canRestartOnSeek() {
      return this.data != null
         && !this.isRunning()
         && !this.controller.isRecording()
         && !this.controller.isControlling()
         && !this.recorder.isRecording()
         && !this.recorder.isExporting();
   }

   @Override
   public boolean isRunning() {
      return this.runner.isRunning();
   }

   public void togglePlayback() {
      this.setFlight(false);
      this.runner.toggle(this.getCursor());
      this.lastRunning = this.runner.isRunning();
      if (this.runner.isRunning()) {
         this.cameraEditor.clips.getXAxis().shiftIntoMiddle((double)this.getCursor());
         if (this.replayEditor.keyframeEditor != null) {
            this.replayEditor.keyframeEditor.view.getXAxis().shiftIntoMiddle((double)this.getCursor());
         }
      }
   }

   public boolean canUseKeybinds() {
      return !this.isFlying();
   }

   public boolean hasSelectedClip() {
      return this.cameraEditor != null && this.cameraEditor.isVisible() && this.cameraEditor.getClip() != null
         || this.actionEditor != null && this.actionEditor.isVisible() && this.actionEditor.getClip() != null;
   }

   public void fillData() {
      this.cameraEditor.fillData();
      this.actionEditor.fillData();
      if (this.replayEditor.keyframeEditor != null && this.replayEditor.keyframeEditor.editor != null) {
         this.replayEditor.keyframeEditor.editor.update();
      }
   }

   public void teleportToCamera() {
      Camera camera = this.getCamera();
      Vector3d cameraPos = camera.position;
      double x = cameraPos.x;
      double y = cameraPos.y;
      double z = cameraPos.z;
      PlayerUtils.teleport(x, y, z, MathUtils.toDeg(camera.rotation.y) - 180.0F, MathUtils.toDeg(camera.rotation.x));
   }

   public void setPlayerToCamera(boolean value) {
      this.playerToCamera = value;
      BBSSettings.editorPlayerFollowsCamera.set(Boolean.valueOf(value));
   }

   public boolean checkShowNoCamera() {
      boolean noCamera = this.getData().camera.calculateDuration() <= 0;
      if (noCamera) {
         UIOverlay.addOverlay(this.getContext(), new UIMessageOverlayPanel(UIKeys.FILM_NO_CAMERA_TITLE, UIKeys.FILM_NO_CAMERA_DESCRIPTION));
      }

      return noCamera;
   }

   public void updateActors(String filmId, Map<String, Integer> actors) {
      if (this.data != null && this.data.getId().equals(filmId)) {
         this.controller.updateActors(actors);
      }
   }

   @Override
   public boolean handleKeyPressed(UIContext context) {
      return this.controller.orbit.keyPressed(context, this.preview.area);
   }

   @Override
   public void applyUndoData(MapType data) {
      super.applyUndoData(data);
      this.showPanel(data.getInt("panel"));
      this.setCursor(data.getFloat("tick"));
      this.controller.createEntities();
   }

   @Override
   public void collectUndoData(MapType data) {
      super.collectUndoData(data);
      data.putInt("panel", this.getPanelIndex());
      data.putFloat("tick", this.getCursor(0.0F));
   }

   @Override
   protected boolean canSave(UIContext context) {
      return !this.recorder.isRecording();
   }
}
