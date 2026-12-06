package mchorse.bbs_mod.ui.film.controller;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.editor.FilmEditorTool;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.controller.RunnerCameraController;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.FilmTarget;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.settings.values.ui.ValueMotionPath;
import mchorse.bbs_mod.settings.values.ui.ValueOnionSkin;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.PreviewHud;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplayList;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.context.UISimpleContextMenu;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.GizmoInteraction;
import mchorse.bbs_mod.ui.utils.GizmoViewport;
import mchorse.bbs_mod.ui.utils.StencilFormFramebuffer;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.context.UIChoiceMenu;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.keys.KeyAction;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.PlayerUtils;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1937;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3675;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3675.class_306;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIFilmController extends UIElement implements GizmoViewport {
   private static final List<Function<UIFilmController, FilmEditorTool>> TOOL_FACTORIES = new ArrayList<>();
   private final List<FilmEditorTool> addonTools = new ArrayList<>();
   public static final int CAMERA_MODE_CAMERA = 0;
   public static final int CAMERA_MODE_FREE = 1;
   public static final int CAMERA_MODE_ORBIT = 2;
   public static final int CAMERA_MODE_FIRST_PERSON = 3;
   public static final int CAMERA_MODE_THIRD_PERSON_BACK = 4;
   public static final int CAMERA_MODE_THIRD_PERSON_FRONT = 5;
   public final UIFilmPanel panel;
   public FilmEditorController editorController;
   private Map<String, Integer> actors;
   private IEntity controlled;
   public final FilmKeyframeInsertion keyframes = new FilmKeyframeInsertion(this);
   public final MotionPathPin motionPathPin = new MotionPathPin(this);
   private final FilmControllerHud hud = new FilmControllerHud(this);
   public final ActorMouseControl mouse = new ActorMouseControl();
   private IEntity previousEntity;
   private Form playerForm;
   private boolean instantKeyframes;
   public final FilmRecordingController recorder = new FilmRecordingController(this);
   private final GizmoInteraction gizmo = new GizmoInteraction(this);
   public final FilmStencilPicker picker = new FilmStencilPicker(this);
   public final OrbitFilmCameraController orbit = new OrbitFilmCameraController(this);
   public final OrbitViewGizmo orbitGizmo = new OrbitViewGizmo(this);
   private int pov;
   private boolean paused;
   private WorldRenderContext worldRenderContext;
   private static final List<Integer> CAMERA_MODES = List.of(0, 1, 2, 3, 4, 5);

   public static void registerTool(Function<UIFilmController, FilmEditorTool> factory) {
      TOOL_FACTORIES.add(Objects.requireNonNull(factory));
   }

   public UIFilmController(UIFilmPanel panel) {
      this.panel = panel;
      this.setPov(BBSSettings.editorCameraMode.get());
      IKey category = UIKeys.FILM_CONTROLLER_KEYS_CATEGORY;
      Supplier<Boolean> hasActor = () -> this.getCurrentEntity() != null;
      Supplier<Boolean> hasTwoOrMoreReplays = () -> this.panel.getData() != null && this.panel.getData().replays.getList().size() >= 2;
      this.keys().register(Keys.FILM_CONTROLLER_START_RECORDING, this::pickRecording).active(hasActor).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_INSERT_FRAME, () -> {
         this.keyframes.insertFrame();
         UIUtils.playClick();
      }).active(hasActor).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_CONTROL, this::toggleControl).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_ORBIT_MODE, this::toggleOrbitMode).category(category);
      this.keys()
         .register(Keys.FILM_CONTROLLER_TELEPORT_ORBIT, this::teleportOrbitPivotToReplay)
         .strict()
         .active(() -> this.getPovMode() == 2)
         .category(category);
      this.keys().register(Keys.FILM_CONTROLLER_ATTACH_ORBIT, () -> {
         this.toggleOrbitAttachment();
         UIUtils.playClick();
      }).strict().active(() -> this.getPovMode() == 2).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_ORTHO, () -> {
         this.orbit.toggleOrtho();
         UIUtils.playClick();
      }).strict().active(() -> this.getPovMode() == 2).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_REPLAY_MENU, this::toggleReplayMenu).category(category);
      this.keys()
         .register(
            Keys.FILM_CONTROLLER_MOVE_REPLAY_TO_CURSOR,
            () -> {
               Area area = this.panel.preview.getViewport();
               UIContext context = this.getContext();
               class_1937 world = class_310.method_1551().field_1687;
               Camera camera = this.panel.getCamera();
               Vector3f rayOffset = new Vector3f();
               Vector3f rayDirection = camera.getMouseRay(context.mouseX, context.mouseY, area.x, area.y, area.w, area.h, rayOffset);
               class_239 result = RayTracing.rayTrace(
                  world,
                  RayTracing.fromVector3d(new Vector3d(camera.position).add((double)rayOffset.x, (double)rayOffset.y, (double)rayOffset.z)),
                  RayTracing.fromVector3f(rayDirection),
                  512.0
               );
               if (result.method_17783() == class_240.field_1332) {
                  this.panel.replayEditor.moveReplay(result.method_17784().field_1352, result.method_17784().field_1351, result.method_17784().field_1350);
               }
            }
         )
         .active(hasActor)
         .category(category);
      this.keys().register(Keys.FILM_CONTROLLER_RESTART_ACTIONS, this.panel::restartActions).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_ONION_SKIN, () -> {
         this.getOnionSkin().enabled.toggle();
         UIUtils.playClick();
      }).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_MOTION_PATH, () -> {
         this.getMotionPath().enabled.toggle();
         UIUtils.playClick();
      }).strict().active(() -> !this.panel.hasSelectedClip()).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_TOGGLE_MOTION_PATH_PIN, () -> {
         this.motionPathPin.toggle();
         UIUtils.playClick();
      }).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_OPEN_REPLAYS, () -> this.panel.showPanel(this.panel.replayEditor)).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_PREV_REPLAY, () -> this.switchReplay(-1)).active(hasTwoOrMoreReplays).category(category);
      this.keys().register(Keys.FILM_CONTROLLER_NEXT_REPLAY, () -> this.switchReplay(1)).active(hasTwoOrMoreReplays).category(category);

      for (Function<UIFilmController, FilmEditorTool> factory : TOOL_FACTORIES) {
         FilmEditorTool tool = Objects.requireNonNull(factory.apply(this));
         this.addonTools.add(tool);
         this.add(tool);
      }

      this.noCulling();
   }

   private void switchReplay(int direction) {
      List<Replay> list = this.panel.getData().replays.getList();
      int index = list.indexOf(this.getReplay());
      int newIndex = MathUtils.cycler(index + direction, list);
      Replay replay = list.get(newIndex);
      this.panel.replayEditor.setReplay(replay);
      UIUtils.playClick();
   }

   public boolean isInstantKeyframes() {
      return this.instantKeyframes;
   }

   public void toggleInstantKeyframes() {
      this.instantKeyframes = !this.instantKeyframes;
   }

   public boolean isPaused() {
      return this.paused;
   }

   public void setPaused(boolean paused) {
      this.paused = paused;
   }

   void toggleMousePointer(boolean disable) {
      ActorMouseControl.togglePointer(disable);
   }

   public ValueOnionSkin getOnionSkin() {
      return BBSSettings.editorOnionSkin;
   }

   public ValueMotionPath getMotionPath() {
      return BBSSettings.editorMotionPath;
   }

   int getTick() {
      return this.panel.getCursor();
   }

   Replay getReplay() {
      return this.panel.replayEditor.getReplay();
   }

   int getCurrentReplayIndex() {
      if (this.panel.getData() == null) {
         return -1;
      } else {
         Replay replay = this.getReplay();
         return replay == null ? -1 : this.panel.getData().replays.getList().indexOf(replay);
      }
   }

   public StencilFormFramebuffer getStencil() {
      return this.picker.getStencil();
   }

   WorldRenderContext worldRenderContext() {
      return this.worldRenderContext;
   }

   GizmoInteraction gizmo() {
      return this.gizmo;
   }

   public IEntity getCurrentEntity() {
      Replay replay = this.getReplay();
      return replay == null ? null : this.getEntities().get(replay.getId());
   }

   public int getPovMode() {
      return this.pov;
   }

   public void setPov(int pov) {
      this.pov = Math.floorMod(pov, 6);
      this.orbit.enabled = this.pov > 1;
      BBSSettings.editorCameraMode.set(Integer.valueOf(this.pov));
   }

   void setMouseMode(int mode) {
      if (!ClientNetwork.isIsBBSModOnServer() && mode == 0) {
         mode = 1;
         this.getContext().notifyError(UIKeys.FILM_CONTROLLER_SERVER_WARNING);
      }

      this.mouse.setMode(mode, this.controlled);
   }

   public void createEntities() {
      String controlledKey = this.controlled == null ? null : CollectionUtils.getKey(this.getEntities(), this.controlled);
      this.editorController = new FilmEditorController(this.panel.getData(), this);
      this.editorController.createEntities();
      Map<String, IEntity> entities = this.panel.getRunner().getContext().entities;
      entities.clear();
      entities.putAll(this.editorController.getEntities());
      this.restoreControl(controlledKey);
   }

   private void restoreControl(String key) {
      if (key != null) {
         IEntity rebuilt = this.getEntities().get(key);
         if (rebuilt == null) {
            if (this.previousEntity != null) {
               this.controlled.setForm(this.playerForm);
               this.previousEntity = null;
               this.playerForm = null;
            }

            this.controlled = null;
            this.toggleMousePointer(false);
            this.stopRecording();
         } else {
            if (this.previousEntity != null) {
               this.previousEntity = rebuilt;
               this.editorController.getEntities().put(key, this.controlled);
               this.panel.getRunner().getContext().entities.put(key, this.controlled);
            } else {
               this.controlled = rebuilt;
            }
         }
      }
   }

   public Map<String, IEntity> getEntities() {
      return this.editorController == null ? Collections.emptyMap() : this.editorController.getEntities();
   }

   public Map<String, Integer> getActors() {
      return this.actors;
   }

   public void updateActors(Map<String, Integer> actors) {
      this.actors = actors;
   }

   public IEntity getControlled() {
      return this.controlled;
   }

   public boolean isControlling() {
      return this.controlled != null;
   }

   public void toggleControl() {
      this.getContext().unfocus();
      if (this.panel.replayEditor.isVisible()) {
         this.panel.replayEditor.pickReplayCategory();
      }

      boolean replacePlayer = ClientNetwork.isIsBBSModOnServer();
      Map<String, IEntity> entities = this.getEntities();
      if (this.controlled != null) {
         if (replacePlayer && this.previousEntity != null) {
            this.controlled.setForm(this.playerForm);
            entities.put(CollectionUtils.getKey(entities, this.controlled), this.previousEntity);
            this.previousEntity = null;
         }

         this.controlled = null;
      } else if (this.panel.replayEditor.replaysList.replays.isSelected()) {
         this.controlled = this.getCurrentEntity();
         if (replacePlayer && this.controlled != null) {
            MCEntity player = Morph.getMorph(class_310.method_1551().field_1724).entity;
            this.playerForm = player.getForm();
            this.previousEntity = this.controlled;
            player.copy(this.controlled);
            PlayerUtils.teleport(
               this.controlled.getX(),
               this.controlled.getY(),
               this.controlled.getZ(),
               this.controlled.getHeadYaw(),
               this.controlled.getBodyYaw(),
               this.controlled.getPitch()
            );
            entities.put(CollectionUtils.getKey(entities, this.controlled), player);
            this.controlled = player;
         }
      }

      this.setMouseMode(this.mouse.getMode());
      this.toggleMousePointer(this.controlled != null);
      if (this.controlled == null && this.isRecording()) {
         this.stopRecording();
      }
   }

   public boolean canControl() {
      UIContext context = this.getContext();
      return this.controlled != null && context != null && !UIOverlay.has(context);
   }

   public boolean isRecording() {
      return this.recorder.isRecording();
   }

   public int getRecordingCountdown() {
      return this.recorder.getRecordingCountdown();
   }

   public List<String> getRecordingGroups() {
      return this.recorder.getRecordingGroups();
   }

   public void startRecording(List<String> groups) {
      this.recorder.startRecording(groups);
   }

   public void stopRecording() {
      this.recorder.stopRecording();
   }

   public void pickRecording() {
      this.recorder.pickRecording();
   }

   public boolean isPlaying() {
      boolean playing = !UIOverlay.has(this.getContext()) && this.panel.isRunning();
      if (this.isPaused()) {
         playing = true;
      }

      return playing;
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      for (FilmEditorTool tool : this.addonTools) {
         if (tool.click(context)) {
            return true;
         }
      }

      if (this.canControl()) {
         return true;
      } else if (this.picker.pickTarget(context)) {
         return true;
      } else {
         boolean gizmoShown = this.canShowGizmo();
         if (gizmoShown && this.gizmo.mouseClickedHandle(context)) {
            return true;
         } else if (context.mouseButton == 0 && this.picker.getHoveredReplayIndex() >= 0) {
            this.pickReplay(this.picker.getHoveredReplayIndex());
            return true;
         } else {
            return gizmoShown && this.gizmo.mouseClickedSphere(context) ? true : super.subMouseClicked(context);
         }
      }
   }

   @Override
   public StencilFormFramebuffer getGizmoStencil() {
      return this.picker.getStencil();
   }

   @Override
   public Matrix4f getGizmoProjection() {
      return this.panel.lastProjection;
   }

   @Override
   public Area getGizmoArea() {
      return this.panel.preview.getViewport();
   }

   @Override
   public boolean startGizmo(UIContext context, int stencilIndex) {
      if (!this.getEditTarget().isNone()) {
         for (FilmEditorTool tool : this.addonTools) {
            Boolean started = tool.startGizmo(context, stencilIndex);
            if (started != null) {
               return started;
            }
         }
      }

      float gizmoTransition = this.panel.getRunner().getTransition(context.getTransition());
      return UIReplaysEditorUtils.startFilmGizmo(this.panel, context, stencilIndex, gizmoTransition);
   }

   @Override
   public void pickGizmoForm(UIContext context, Form form, String bone) {
      this.panel.replayEditor.pickFormWithOffers(context, form, bone);
   }

   private void pickReplay(int index) {
      this.panel.replayEditor.setReplay(this.panel.getData().replays.getList().get(index));
      if (!this.panel.replayEditor.isVisible()) {
         this.panel.showPanel(this.panel.replayEditor);
      }
   }

   public void stopGizmoInteraction() {
      for (FilmEditorTool tool : this.addonTools) {
         tool.stopTool();
      }

      this.gizmo.stop();
   }

   @Override
   protected boolean subMouseReleased(UIContext context) {
      for (FilmEditorTool tool : this.addonTools) {
         if (tool.release(context)) {
            return true;
         }
      }

      if (this.canControl()) {
         return true;
      } else {
         boolean consumed = this.gizmo.mouseReleased(context);
         consumed = this.orbitGizmo.mouseReleased(context) || consumed;
         this.stopGizmoInteraction();
         this.panel.replayEditor.releaseViewport(context, this.orbit.wasDragged());
         this.orbit.stop();
         if (this.panel.isFlying() && context.mouseButton == 2) {
            this.panel.dashboard.orbit.release();
         }

         return consumed || super.subMouseReleased(context);
      }
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      for (FilmEditorTool tool : this.addonTools) {
         if (tool.key(context)) {
            return true;
         }
      }

      if (this.picker.isPickingTarget() && context.isPressed(256)) {
         this.picker.cancelTargetPick();
         return true;
      } else {
         if (this.canControl()) {
            if (this.isControlling() && context.isPressed(256)) {
               this.toggleControl();
               UIUtils.playClick();
               return true;
            }

            if (context.getKeyAction() == KeyAction.PRESSED && context.getKeyCode() >= 49 && context.getKeyCode() <= 54) {
               this.setMouseMode(context.getKeyCode() - 49);
               return true;
            }

            class_306 utilKey = class_3675.method_15985(context.getKeyCode(), context.getScanCode());
            if (this.canControlWithKeyboard(utilKey)) {
               return true;
            }
         }

         return super.subKeyPressed(context);
      }
   }

   private boolean canControlWithKeyboard(class_306 utilKey) {
      if (!ClientNetwork.isIsBBSModOnServer()) {
         return false;
      } else {
         class_315 options = class_310.method_1551().field_1690;
         return options.field_1894.method_1429() == utilKey
            || options.field_1881.method_1429() == utilKey
            || options.field_1913.method_1429() == utilKey
            || options.field_1849.method_1429() == utilKey
            || options.field_1832.method_1429() == utilKey
            || options.field_1867.method_1429() == utilKey
            || options.field_1903.method_1429() == utilKey;
      }
   }

   public Icon getOrbitModeIcon() {
      return this.getOrbitModeIcon(this.getPovMode());
   }

   public static IKey getOrbitModeLabel(int povMode) {
      if (povMode == 1) {
         return UIKeys.FILM_REPLAY_ORBIT_FREE;
      } else if (povMode == 2) {
         return UIKeys.FILM_REPLAY_ORBIT_ORBIT;
      } else if (povMode == 3) {
         return UIKeys.FILM_REPLAY_ORBIT_FIRST_PERSON;
      } else if (povMode == 4) {
         return UIKeys.FILM_REPLAY_ORBIT_THIRD_PERSON_BACK;
      } else {
         return povMode == 5 ? UIKeys.FILM_REPLAY_ORBIT_THIRD_PERSON_FRONT : UIKeys.FILM_REPLAY_ORBIT_CAMERA;
      }
   }

   public Icon getOrbitModeIcon(int povMode) {
      if (povMode == 1) {
         return Icons.REFRESH;
      } else if (povMode == 2) {
         return Icons.ORBIT;
      } else if (povMode == 3) {
         return Icons.VISIBLE;
      } else if (povMode == 4) {
         return Icons.ARROW_UP;
      } else {
         return povMode == 5 ? Icons.ARROW_DOWN : Icons.CAMERA;
      }
   }

   public void teleportOrbitPivotToReplay() {
      this.orbit.teleportPivotToReplay();
   }

   public void toggleOrbitAttachment() {
      this.orbit.toggleAttachment();
   }

   public boolean zoomOrbit(double mouseWheel) {
      return this.orbit.zoom(mouseWheel);
   }

   public void toggleOrbitMode() {
      if (this.controlled != null) {
         this.setPov(this.pov + (Window.isShiftPressed() ? -1 : 1));
      } else {
         UIChoiceMenu.of(CAMERA_MODES)
            .current(this.getPovMode())
            .icon(this::getOrbitModeIcon)
            .label(UIFilmController::getOrbitModeLabel)
            .open(this.getContext(), this::setPov);
      }
   }

   public void toggleReplayMenu() {
      if (this.controlled == null) {
         UISimpleContextMenu menu = new UISimpleContextMenu();
         menu.actions.scroll.scrollItemSize = 30;
         this.getContext().replaceContextMenu(manager -> {
            manager.custom(menu);
            manager.autoKeys();

            for (Replay replay : this.panel.getData().replays.getList()) {
               int color = this.getReplay() == replay ? BBSSettings.primaryColor(0) : 0;
               manager.action(new ReplayContextAction(replay, IKey.raw(replay.getName()), () -> {
                  this.panel.replayEditor.setReplay(replay, false, UIReplaysEditor.OrbitReaction.SWITCH);
                  UIReplayList list = this.panel.replayEditor.replaysList.replays;
                  list.scrollToReplay(replay);
                  UIUtils.playClick();
               }, color));
            }
         });
      }
   }

   public void handleCamera(Camera camera, float transition) {
      if (this.orbit.enabled) {
         if (this.panel.isFlying()) {
            this.orbit.follow(camera, transition);
            return;
         }

         int mode = this.getPovMode();
         if (mode == 2) {
            this.orbit.setup(camera, transition);
         } else if (mode != 1) {
            this.handleFirstThirdPerson(camera, transition, mode);
         }

         camera.fov = BBSSettings.getFov();
      }
   }

   private void handleFirstThirdPerson(Camera camera, float transition, int mode) {
      IEntity controller = this.getCurrentEntity();
      if (controller != null) {
         if (mode == 3) {
            ActorCamera.firstPerson(camera, controller, transition);
         } else {
            ActorCamera.thirdPerson(camera, controller, transition, mode == 4);
         }
      }
   }

   public void update() {
      Film film = this.panel.getData();
      if (film != null) {
         RunnerCameraController runner = this.panel.getRunner();
         this.recorder.update(runner);
         if (this.editorController != null) {
            this.editorController.update();
         }

         if (this.canControl()) {
            this.updateControls();
         }
      }
   }

   private void updateControls() {
      this.mouse.applyTo(this.controlled);
      if (this.instantKeyframes) {
         this.keyframes.insertFrame();
      }
   }

   public void renderHUD(UIContext context, PreviewHud hud, Area navBlock) {
      for (FilmEditorTool tool : this.addonTools) {
         tool.updateTool(context);
      }

      this.hud.render(context, hud, navBlock);
   }

   public void startRenderFrame(float tickDelta) {
      if (this.editorController != null) {
         this.editorController.startRenderFrame(tickDelta);
      }
   }

   public void renderFrame(WorldRenderContext context) {
      this.worldRenderContext = context;
      RenderSystem.enableDepthTest();
      if (this.editorController != null) {
         this.editorController.render(context);
         int povMode = this.panel.getController().getPovMode();
         if (povMode != 0 && BBSSettings.recordingCameraPreview.get()) {
            Recorder.renderCameraPreview(this.panel.getRunner().getPosition(), context.camera(), context.matrixStack());
         }
      }

      this.renderOrbitCenterMarker(context);
      ValueMotionPath motionPath = this.getMotionPath();
      if (motionPath.enabled.get() && !this.isRecording()) {
         boolean pinned = this.motionPathPin.isPinned();
         Replay replay = pinned ? this.motionPathPin.getReplay() : this.getReplay();
         FilmTarget target = pinned ? this.motionPathPin.getTarget() : this.getEditTarget();
         BBSProfiler.begin(BBSProfiler.Timer.MOTION_PATH);
         MotionPath.render(context, motionPath, this, replay, target, replay == null ? 0.0F : (float)replay.getTick(this.getTick()));
         BBSProfiler.end(BBSProfiler.Timer.MOTION_PATH);
      }

      this.mouse.trackCursor(this.canControl(), ClientNetwork.isIsBBSModOnServer());
      RenderSystem.disableDepthTest();

      for (FilmEditorTool tool : this.addonTools) {
         tool.renderTool(context);
      }
   }

   private void renderOrbitCenterMarker(WorldRenderContext context) {
      if (this.getPovMode() == 2 && !this.panel.isFlying() && BBSSettings.editorOrbitCenterMarker.get()) {
         Vector3d center = this.orbit.getOrbitCenter(this.getCurrentTransition());
         if (center != null) {
            class_4184 camera = context.camera();
            double x = center.x - camera.method_19326().field_1352;
            double y = center.y - camera.method_19326().field_1351;
            double z = center.z - camera.method_19326().field_1350;
            float distanceScale = BBSSettings.getScreenSizeScale((float)Math.sqrt(x * x + y * y + z * z));
            class_4587 stack = context.matrixStack();
            stack.method_22903();
            stack.method_22904(x, y, z);
            stack.method_22905(distanceScale, distanceScale, distanceScale);
            Draw.coolerAxes(stack, 0.12F, 0.007F);
            stack.method_22909();
            RenderSystem.enableDepthTest();
         }
      }
   }

   private float getCurrentTransition() {
      UIContext context = this.getContext();
      return context == null ? 0.0F : context.getTransition();
   }

   public Pair<String, TransformSpace> getBone() {
      UIKeyframeEditor keyframeEditor = this.panel.replayEditor.keyframeEditor;
      return keyframeEditor != null ? keyframeEditor.getBone() : null;
   }

   public boolean isAnchorGizmo() {
      UIKeyframeEditor keyframeEditor = this.panel.replayEditor.keyframeEditor;
      return keyframeEditor != null && keyframeEditor.isFormAnchorTrack();
   }

   public TransformSpace getAnchorSpace() {
      UIKeyframeEditor keyframeEditor = this.panel.replayEditor.keyframeEditor;
      return keyframeEditor == null ? TransformSpace.LOCAL : keyframeEditor.getAnchorSpace();
   }

   public FilmTarget getEditTarget() {
      FilmTarget original = this.getDefaultEditTarget();
      if (original.isNone()) {
         return original;
      } else {
         for (FilmEditorTool tool : this.addonTools) {
            FilmTarget target = tool.target(original);
            if (target != null) {
               return target;
            }
         }

         return original;
      }
   }

   private FilmTarget getDefaultEditTarget() {
      if (!this.isRecording() && !this.isCovered()) {
         Pair<String, TransformSpace> bone = this.getBone();
         if (bone != null) {
            return FilmTarget.bone(bone.a, bone.b);
         } else if (this.isAnchorGizmo()) {
            return FilmTarget.anchor(this.getAnchorSpace());
         } else {
            UIReplaysEditor editor = this.panel.replayEditor;
            Replay replay = editor == null ? null : editor.getReplay();
            return editor != null && this.panel.isReplayEditorSelected() && replay != null && replay.enabled.get() && this.getCurrentEntity() != null
               ? FilmTarget.root(editor.replayTransform.getSpace())
               : FilmTarget.NONE;
         }
      } else {
         return FilmTarget.NONE;
      }
   }

   private boolean isCovered() {
      UIElement root = this.panel.getRoot();
      return root != null && !root.getChildren(UIFormPalette.class).isEmpty();
   }

   boolean canShowGizmo() {
      return !this.picker.isPickingTarget() && UIBaseMenu.shouldRenderAxes() && !this.getEditTarget().isNone();
   }
}
