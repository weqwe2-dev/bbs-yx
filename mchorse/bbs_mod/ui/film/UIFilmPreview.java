package mchorse.bbs_mod.ui.film;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.audio.AudioRenderer;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.camera.controller.RunnerCameraController;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.film.Films;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.settings.ui.UISettingsOverlayPanel;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.controller.OrbitViewGizmo;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import mchorse.bbs_mod.ui.film.controller.UIMotionPathContextMenu;
import mchorse.bbs_mod.ui.film.controller.UIOnionSkinContextMenu;
import mchorse.bbs_mod.ui.film.utils.UICameraUtils;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIMessageFolderOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIMessageOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.keys.KeyCodes;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.FFMpegUtils;
import mchorse.bbs_mod.utils.ScreenshotRecorder;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_7833;
import org.joml.Matrix4fStack;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class UIFilmPreview extends UIElement {
   private static final List<Function<UIFilmPreview, UIElement>> OVERLAYS = new ArrayList<>();
   private List<AudioClip> clips = new ArrayList<>();
   private UIFilmPanel panel;
   private UIPlacementGizmo placementGizmo;
   public UIElement icons;
   public UIIcon onionSkin;
   public UIIcon motionPath;
   public UIIcon plause;
   public UIIcon teleport;
   public UIIcon flight;
   public UIIcon control;
   public UIIcon perspective;
   public UIIcon recordReplay;
   public UIIcon recordVideo;
   private boolean iconsVisible = true;
   private static final int CURSOR_SIZE = 24;
   private final PreviewHud hud = new PreviewHud();
   private final Area navBlock = new Area();

   public UIFilmPreview(UIFilmPanel filmPanel) {
      this.panel = filmPanel;
      this.placementGizmo = new UIPlacementGizmo(filmPanel);
      this.icons = UI.row(0, 0);
      this.icons.row().resize();
      this.icons.relative(this).x(0.5F).y(1.0F).anchor(0.5F, 1.0F);
      this.onionSkin = new UIIcon(Icons.ONION_SKIN, b -> this.openOnionSkin());
      this.onionSkin.highlight(() -> this.panel.getController().getOnionSkin().enabled.get(), Direction.BOTTOM);
      this.onionSkin.tooltip(UIKeys.FILM_CONTROLLER_ONION_SKIN_TITLE);
      this.motionPath = new UIIcon(Icons.CURVES, b -> this.openMotionPath());
      this.motionPath.highlight(() -> this.panel.getController().getMotionPath().enabled.get(), Direction.BOTTOM);
      this.motionPath.tooltip(UIKeys.FILM_CONTROLLER_MOTION_PATH_TITLE);
      this.plause = new UIIcon(() -> this.panel.isRunning() ? Icons.PAUSE : Icons.PLAY, b -> this.panel.togglePlayback());
      this.plause.tooltip(UIKeys.CAMERA_EDITOR_KEYS_EDITOR_PLAUSE);
      this.plause
         .context(
            menu -> {
               menu.action(Icons.PLAY, UIKeys.CAMERA_EDITOR_KEYS_EDITOR_PLAY_FILM, () -> {
                  if (!this.panel.checkShowNoCamera()) {
                     this.panel.dashboard.closeThisMenu();
                     Films.playFilm(this.panel.getData().getId(), true);
                  }
               });
               menu.action(
                  Icons.PAUSE,
                  UIKeys.CAMERA_EDITOR_KEYS_EDITOR_FREEZE_PAUSED,
                  !this.panel.getController().isPaused(),
                  () -> this.panel.getController().setPaused(!this.panel.getController().isPaused())
               );
            }
         );
      this.teleport = new UIIcon(Icons.MOVE_TO, b -> this.panel.teleportToCamera());
      this.teleport.tooltip(UIKeys.FILM_TELEPORT_TITLE);
      this.teleport
         .context(
            menu -> {
               menu.action(
                  Icons.MOVE_TO, UIKeys.FILM_TELEPORT_CONTEXT_PLAYER, this.panel.playerToCamera, () -> this.panel.setPlayerToCamera(!this.panel.playerToCamera)
               );
               menu.action(Icons.COPY, UIKeys.CAMERA_PANELS_CONTEXT_COPY_POSITION, () -> {
                  Position current = new Position(this.panel.getCamera());
                  Map<String, Double> mapx = new LinkedHashMap<>();
                  UICameraUtils.copyPoint(mapx, current.point);
                  UICameraUtils.copyAngle(mapx, current.angle);
                  Window.setClipboard(UICameraUtils.mapToString(mapx));
               });
               Map<String, Double> map = UICameraUtils.stringToMap(Window.getClipboard());
               if (!map.isEmpty()) {
                  menu.action(Icons.PASTE, UIKeys.CAMERA_PANELS_CONTEXT_PASTE_POSITION, () -> {
                     Position position = new Position();
                     Point point = UICameraUtils.createPoint(map);
                     Angle angle = UICameraUtils.createAngle(map);
                     if (point != null && angle != null) {
                        position.point.set(point);
                        position.angle.set(angle);
                     }

                     this.panel.cameraEditor.editClip(position);
                  });
               }
            }
         );
      this.flight = new UIIcon(Icons.PLANE, b -> this.panel.toggleFlight());
      this.flight.highlight(this.panel::isFlying, Direction.BOTTOM);
      this.flight.tooltip(UIKeys.CAMERA_EDITOR_KEYS_MODES_FLIGHT);
      this.control = new UIIcon(Icons.POSE, b -> this.panel.getController().toggleControl());
      this.control.highlight(() -> this.panel.getController().isControlling(), Direction.BOTTOM);
      this.control.tooltip(UIKeys.FILM_CONTROLLER_KEYS_TOGGLE_CONTROL);
      this.perspective = new UIIcon(this.panel.getController()::getOrbitModeIcon, b -> this.panel.getController().toggleOrbitMode());
      this.perspective.tooltip(UIKeys.FILM_CONTROLLER_KEYS_CHANGE_CAMERA_MODE);
      this.perspective.context(menu -> {
         UIFilmController controller = this.panel.getController();
         if (controller.getPovMode() == 2) {
            menu.action(Icons.MOVE_TO, UIKeys.FILM_REPLAY_ORBIT_TELEPORT_TO_RECORDING, controller::teleportOrbitPivotToReplay);
            menu.action(Icons.LINK, UIKeys.FILM_CONTROLLER_KEYS_ATTACH_ORBIT, controller.orbit.isAttached(), controller::toggleOrbitAttachment);
            menu.action(Icons.FRUSTUM, UIKeys.FILM_CONTROLLER_KEYS_TOGGLE_ORTHO, controller.orbit.isOrtho(), controller.orbit::toggleOrtho);
         }
      });
      this.recordReplay = new UIIcon(Icons.SPHERE, b -> this.panel.getController().pickRecording());
      this.recordReplay.highlight(() -> this.panel.getController().isRecording(), Direction.BOTTOM);
      this.recordReplay.tooltip(UIKeys.FILM_REPLAY_RECORD);
      this.recordReplay
         .context(
            menu -> {
               menu.action(Icons.KEY, UIKeys.FILM_AUTO_KEYFRAME, BBSSettings.autoKeyframe.get(), this::toggleAutoKeyframe);
               menu.action(
                  Icons.DOWNLOAD,
                  UIKeys.FILM_CONTROLLER_KEYS_TOGGLE_INSTANT_KEYFRAMES,
                  this.panel.getController().isInstantKeyframes(),
                  () -> this.panel.getController().toggleInstantKeyframes()
               );
               menu.action(Icons.MOVE_TO, UIKeys.FILM_REPLAY_TELEPORT_TO_PLAYER, () -> this.panel.getController().keyframes.insertPlayerFrame());
            }
         );
      this.recordVideo = new UIIcon(
         Icons.VIDEO_CAMERA,
         b -> {
            if (this.canExport()) {
               int duration = this.panel.getData().camera.calculateDuration();
               UIFilmPanel.applyExportSizeToBBS();
               BBSRendering.scheduleAfterNextExportFrame(
                  () -> this.panel.recorder.startRecording(duration, BBSRendering.getTexture().id, BBSRendering.getVideoWidth(), BBSRendering.getVideoHeight())
               );
            }
         }
      );
      this.recordVideo.tooltip(UIKeys.CAMERA_TOOLTIPS_RECORD);
      this.recordVideo
         .context(
            menu -> {
               menu.action(
                  Icons.CAMERA,
                  UIKeys.FILM_SCREENSHOT,
                  () -> {
                     ScreenshotRecorder recorder = BBSModClient.getScreenshotRecorder();
                     File output = Window.isAltPressed() ? null : recorder.getScreenshotFile();
                     UIFilmPanel.applyExportSizeToBBS();
                     BBSRendering.scheduleAfterNextExportFrame(
                        () -> {
                           Texture texture = BBSRendering.getTexture();
                           int w = BBSRendering.getVideoWidth();
                           int h = BBSRendering.getVideoHeight();
                           recorder.takeScreenshot(output, texture.id, w, h);
                           this.panel.restorePreviewSize();
                           UIBaseMenu currentMenu = UIScreen.getCurrentMenu();
                           if (currentMenu != null) {
                              UIMessageFolderOverlayPanel overlayPanel = new UIMessageFolderOverlayPanel(
                                 UIKeys.FILM_SCREENSHOT_TITLE, UIKeys.FILM_SCREENSHOT_DESCRIPTION, recorder.getScreenshots()
                              );
                              UIOverlay.addOverlay(currentMenu.context, overlayPanel);
                           }
                        }
                     );
                  }
               );
               menu.action(Icons.FILM, UIKeys.CAMERA_TOOLTIPS_OPEN_VIDEOS, () -> this.panel.recorder.openMovies());
               menu.action(Icons.GEAR, UIKeys.CAMERA_TOOLTIPS_OPEN_VIDEO_SETTINGS, () -> {
                  UISettingsOverlayPanel panel = new UISettingsOverlayPanel();
                  panel.showCategory("bbs", "video");
                  UIOverlay.addOverlay(this.getContext(), panel, 430, 400);
               });
               menu.action(Icons.VIDEO_CAMERA, UIKeys.FILM_RENDER_QUEUE, this::exportQueueFromTabs);
               menu.action(Icons.SOUND, UIKeys.FILM_RENDER_AUDIO, this::renderAudio);
               menu.action(
                  Icons.REFRESH,
                  UIKeys.FILM_RESET_REPLAYS,
                  this.panel.recorder.resetReplays,
                  () -> this.panel.recorder.resetReplays = !this.panel.recorder.resetReplays
               );
            }
         );
      this.icons
         .add(this.onionSkin, this.motionPath, this.teleport, this.flight, this.plause, this.control, this.perspective, this.recordReplay, this.recordVideo);
      this.add(this.icons);

      for (Function<UIFilmPreview, UIElement> factory : OVERLAYS) {
         this.add(factory.apply(this));
      }
   }

   public static void registerOverlay(Function<UIFilmPreview, UIElement> factory) {
      OVERLAYS.add(factory);
   }

   private void toggleAutoKeyframe() {
      BBSSettings.autoKeyframe.set(Boolean.valueOf(!BBSSettings.autoKeyframe.get()));
      UIUtils.playClick();
   }

   public void openOnionSkin() {
      this.getContext().replaceContextMenu(new UIOnionSkinContextMenu(this.panel, this.panel.getController().getOnionSkin()));
   }

   public void openMotionPath() {
      this.getContext().replaceContextMenu(new UIMotionPathContextMenu(this.panel, this.panel.getController().getMotionPath()));
   }

   private void exportQueueFromTabs() {
      if (this.canExport()) {
         this.panel.startQueueExportFromOpenTabs();
      }
   }

   private boolean canExport() {
      if (this.panel.checkShowNoCamera()) {
         return false;
      } else if (!FFMpegUtils.checkFFMPEG()) {
         UIMessageOverlayPanel panel = new UIMessageOverlayPanel(UIKeys.GENERAL_WARNING, UIKeys.GENERAL_FFMPEG_ERROR_DESCRIPTION);
         UIIcon guide = new UIIcon(Icons.HELP, bb -> UIUtils.openWebLink(UIKeys.GENERAL_FFMPEG_ERROR_GUIDE_LINK.get()));
         guide.tooltip(UIKeys.GENERAL_FFMPEG_ERROR_GUIDE, Direction.LEFT);
         panel.icons.add(guide);
         UIOverlay.addOverlay(this.getContext(), panel);
         return false;
      } else {
         return true;
      }
   }

   private void renderAudio() {
      Clips camera = this.panel.getData().camera;
      List<AudioClip> audioClips = camera.getClips(AudioClip.class);
      String name = StringUtils.createTimestampFilename() + ".wav";
      File videos = BBSRendering.getVideoFolder();
      UIContext context = this.getContext();
      Vector2i range = BBSSettings.editorLoop.get() ? this.panel.getLoopingRange() : new Vector2i();
      if (AudioRenderer.renderAudio(
         new File(videos, name), audioClips, camera.calculateDuration(), 48000, TimeUtils.toSeconds((float)range.x), TimeUtils.toSeconds((float)range.y)
      )) {
         UIOverlay.addOverlay(context, new UIMessageFolderOverlayPanel(UIKeys.GENERAL_SUCCESS, UIKeys.FILM_RENDER_AUDIO_SUCCESS, videos));
      } else {
         UIOverlay.addOverlay(context, new UIMessageOverlayPanel(UIKeys.GENERAL_ERROR, UIKeys.FILM_RENDER_AUDIO_ERROR));
      }
   }

   public Area getViewport() {
      int width = BBSRendering.getVideoWidth();
      int height = BBSRendering.getVideoHeight();
      int w = this.area.w;
      int h = this.area.h;
      Camera camera = new Camera();
      camera.copy(this.panel.getWorldCamera());
      camera.updatePerspectiveProjection(width, height);
      Vector2i size = Vectors.resize((float)width / (float)height, w, h);
      Area area = new Area();
      area.setSize(size.x, size.y);
      area.setPos(this.area.mx() - area.w / 2, this.area.my() - area.h / 2);
      return area;
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      Area area = this.getViewport();
      if (area.isInside(context)) {
         if (this.panel.getController().picker.pickTarget(context)) {
            return true;
         } else if (this.panel.getController().orbitGizmo.mouseClicked(context, this.navBlock)) {
            return true;
         } else {
            return this.placementGizmo.mouseClicked(context, area) ? true : this.panel.replayEditor.clickViewport(context, area);
         }
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   protected boolean subMouseReleased(UIContext context) {
      return this.placementGizmo.mouseReleased(context) ? true : super.subMouseReleased(context);
   }

   @Override
   protected boolean subMouseScrolled(UIContext context) {
      Area area = this.getViewport();
      return area.isInside(context) && !this.panel.isFlying() && this.panel.getController().getPovMode() == 2
         ? this.panel.getController().zoomOrbit(context.mouseWheel)
         : super.subMouseScrolled(context);
   }

   private void updateIconsVisibility(UIContext context) {
      if (!BBSSettings.editorPreviewIconsAutoHide.get()) {
         this.iconsVisible = true;
      } else if (!context.hasContextMenu()) {
         this.iconsVisible = this.area.isInside(context.mouseX, context.mouseY);
      }

      this.icons.setVisible(this.iconsVisible);
   }

   @Override
   public void render(UIContext context) {
      Texture texture = BBSRendering.getTexture();
      Area area = this.getViewport();
      Camera camera = this.panel.getCamera();
      camera.copy(this.panel.getWorldCamera());
      camera.view.set(this.panel.lastView);
      camera.projection.set(this.panel.lastProjection);
      context.batcher.flush();
      if (texture != null) {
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

      this.hud.begin(area);
      this.hud.reserve(PreviewHud.Anchor.BOTTOM_CENTER, area.ey() - this.icons.area.y);
      OrbitViewGizmo orbitGizmo = this.panel.getController().orbitGizmo;
      boolean ball = orbitGizmo.isActive();
      int navSize = ball ? orbitGizmo.getSize() : 24;
      this.navBlock.copy(this.hud.push(PreviewHud.Anchor.BOTTOM_LEFT, navSize, navSize));
      if (!ball) {
         this.renderCursor(context);
      }

      boolean needGuides = BBSSettings.editorRuleOfThirds.get() || BBSSettings.editorCenterLines.get() || BBSSettings.editorCrosshair.get();
      if (needGuides) {
         if (BBSSettings.editorRuleOfThirds.get()) {
            int guidesColor = BBSSettings.editorGuidesColor.get();
            context.batcher.box((float)(area.x + area.w / 3 - 1), (float)area.y, (float)(area.x + area.w / 3), (float)(area.y + area.h), guidesColor);
            context.batcher
               .box((float)(area.x + area.w - area.w / 3), (float)area.y, (float)(area.x + area.w - area.w / 3 + 1), (float)(area.y + area.h), guidesColor);
            context.batcher.box((float)area.x, (float)(area.y + area.h / 3 - 1), (float)(area.x + area.w), (float)(area.y + area.h / 3), guidesColor);
            context.batcher
               .box((float)area.x, (float)(area.y + area.h - area.h / 3), (float)(area.x + area.w), (float)(area.y + area.h - area.h / 3 + 1), guidesColor);
         }

         if (BBSSettings.editorCenterLines.get()) {
            int guidesColor = BBSSettings.editorGuidesColor.get();
            int x = area.mx();
            int y = area.my();
            context.batcher.box((float)area.x, (float)y, (float)area.ex(), (float)(y + 1), guidesColor);
            context.batcher.box((float)x, (float)area.y, (float)(x + 1), (float)area.ey(), guidesColor);
         }

         if (BBSSettings.editorCrosshair.get()) {
            int x = area.mx() + 1;
            int y = area.my() + 1;
            context.batcher.box((float)(x - 4), (float)(y - 1), (float)(x + 3), (float)y, Colors.setA(-1, 0.5F));
            context.batcher.box((float)(x - 1), (float)(y - 4), (float)x, (float)(y + 3), Colors.setA(-1, 0.5F));
         }
      }

      this.placementGizmo.render(context, area);
      this.panel.getController().renderHUD(context, this.hud, this.navBlock);
      if (this.panel.replayEditor.isVisible() && BBSSettings.audioWaveformVisibleInPreview.get()) {
         RunnerCameraController runner = this.panel.getRunner();
         int w = (int)((float)area.w * BBSSettings.audioWaveformWidth.get());
         int x = area.x(0.5F, w);
         float tick = (float)this.panel.getCursor() + (runner.isRunning() ? context.getTransition() : 0.0F);
         this.clips.clear();

         for (Clip clip : this.panel.getData().camera.get()) {
            if (clip instanceof AudioClip) {
               this.clips.add((AudioClip)clip);
            }
         }

         int h = BBSSettings.audioWaveformHeight.get();
         if (BBSSettings.audioWaveformPreviewCombined.get()) {
            AudioRenderer.renderPreviewCombined(context.batcher, this.clips, tick, x, area.y + 10, w, h, context.menu.width, context.menu.height);
         } else {
            AudioRenderer.renderAll(context.batcher, this.clips, tick, x, area.y + 10, w, h, context.menu.width, context.menu.height);
         }
      }

      this.updateIconsVisibility(context);
      if (this.iconsVisible) {
         Area a = this.icons.area;
         int barShade = BBSSettings.lightSurfaces() ? -1996488705 : -2013265920;
         context.batcher.gradientVBox((float)a.x, (float)a.y, (float)a.ex(), (float)a.ey(), 0, barShade);
      }

      if (this.panel.getController().isControlling()) {
         String s = UIKeys.FILM_CONTROLLER_CONTROL_MODE_TOOLTIP.format(KeyCodes.getName(Keys.FILM_CONTROLLER_TOGGLE_CONTROL.getMainKey())).get();
         this.hud.label(context, PreviewHud.Anchor.BOTTOM_CENTER, s, -1, -2013265920);
      } else if (this.panel.dashboard.orbitUI.isFreeLook()) {
         String s = UIKeys.FILM_CONTROLLER_FREE_LOOK_TOOLTIP.format(KeyCodes.getName(Keys.FLIGHT.getMainKey())).get();
         this.hud.label(context, PreviewHud.Anchor.BOTTOM_CENTER, s, -1, -2013265920);
      }

      this.hud.flush(context);
      context.batcher.clip(this.area, context);
      super.render(context);
      context.batcher.unclip(context);
   }

   private void renderCursor(UIContext context) {
      class_4184 mcCamera = class_310.method_1551().field_1773.method_19418();
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.mul(context.batcher.getContext().method_51448().method_23760().method_23761());
      stack.translate((float)this.navBlock.mx(), (float)this.navBlock.my(), 0.0F);
      stack.rotate(class_7833.field_40713.rotationDegrees(mcCamera.method_19329()));
      stack.rotate(class_7833.field_40716.rotationDegrees(mcCamera.method_19330()));
      stack.scale(-1.0F, -1.0F, -1.0F);
      RenderSystem.applyModelViewMatrix();
      RenderSystem.renderCrosshair(10);
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }
}
