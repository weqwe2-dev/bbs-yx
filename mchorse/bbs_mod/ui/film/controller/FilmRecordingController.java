package mchorse.bbs_mod.ui.film.controller;

import java.util.Arrays;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.controller.RunnerCameraController;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.replays.UIRecordOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class FilmRecordingController {
   private final UIFilmController controller;
   private int recordingTick;
   private boolean recording;
   private int recordingCountdown;
   private List<String> recordingGroups;
   private BaseType recordingOld;

   public FilmRecordingController(UIFilmController controller) {
      this.controller = controller;
   }

   public boolean isRecording() {
      return this.recording;
   }

   public int getRecordingCountdown() {
      return this.recordingCountdown;
   }

   public List<String> getRecordingGroups() {
      return this.recordingGroups;
   }

   public void startRecording(List<String> groups) {
      if (groups != null && groups.contains("outside")) {
         class_310.method_1551().method_1507(null);
         Replay replay = this.controller.panel.replayEditor.getReplay();
         int index = this.controller.panel.getData().replays.getList().indexOf(replay);
         if (index >= 0) {
            BBSModClient.getFilms().startRecording(this.controller.panel.getData(), index, this.controller.panel.getCursor(), true);
         }
      } else {
         this.recordingTick = this.controller.getTick();
         this.recording = true;
         this.recordingCountdown = Math.max(0, TimeUtils.toTick(BBSSettings.recordingCountdown.get()));
         this.recordingGroups = groups;
         this.recordingOld = this.controller.getReplay().keyframes.toData();
         if (groups != null) {
            if (groups.contains("lstick")) {
               this.controller.setMouseMode(1);
            } else if (groups.contains("rstick")) {
               this.controller.setMouseMode(2);
            } else if (groups.contains("triggers")) {
               this.controller.setMouseMode(3);
            } else if (groups.contains("extra1")) {
               this.controller.setMouseMode(4);
            } else if (groups.contains("extra2")) {
               this.controller.setMouseMode(5);
            } else {
               this.controller.setMouseMode(0);
            }
         }

         if (this.controller.getControlled() == null) {
            this.controller.toggleControl();
         }

         this.controller.toggleMousePointer(this.controller.getControlled() != null);
         this.startPlayback();
      }
   }

   private void startPlayback() {
      if (this.recordingCountdown <= 0 && !this.controller.panel.getRunner().isRunning()) {
         this.controller.panel.togglePlayback();
      }
   }

   public void stopRecording() {
      if (this.recording) {
         this.recording = false;
         this.recordingGroups = null;
         if (this.controller.getControlled() != null) {
            this.controller.toggleControl();
         }

         this.controller.panel.setCursor(this.recordingTick);
         if (this.controller.panel.getRunner().isRunning()) {
            this.controller.panel.togglePlayback();
         }

         if (this.recordingCountdown <= 0) {
            Replay replay = this.controller.getReplay();
            if (replay != null && this.recordingOld != null) {
               for (KeyframeChannel<?> channel : replay.keyframes.getChannels()) {
                  channel.simplify();
               }

               BaseType newData = replay.keyframes.toData();
               replay.keyframes.fromData(this.recordingOld);
               replay.keyframes.preNotify();
               replay.keyframes.fromData(newData);
               replay.keyframes.postNotify();
               this.recordingOld = null;
            }

            this.controller.setMouseMode(ClientNetwork.isIsBBSModOnServer() ? 0 : 1);
         }
      }
   }

   public void pickRecording() {
      if (this.controller.panel.replayEditor.getReplay() != null) {
         if (this.recording) {
            this.stopRecording();
         } else {
            this.controller.toggleMousePointer(false);
            UIRecordOverlayPanel overlay = new UIRecordOverlayPanel(
               UIKeys.FILM_CONTROLLER_RECORD_TITLE, UIKeys.FILM_CONTROLLER_RECORD_DESCRIPTION, this::startRecording
            );
            UIIcon icon = new UIIcon(Icons.UPLOAD, b -> overlay.submit(Arrays.asList("outside")));
            icon.tooltip(UIKeys.FILM_GROUPS_OUTSIDE);
            overlay.bar.add(icon);
            overlay.keys().register(Keys.RECORDING_GROUP_OUTSIDE, icon::clickItself);
            UIOverlay.addOverlay(this.controller.getContext(), overlay);
         }
      }
   }

   public void update(RunnerCameraController runner) {
      if (this.recording) {
         if (this.recordingCountdown > 0) {
            this.recordingCountdown--;
            this.startPlayback();
         }

         if (this.recordingCountdown <= 0) {
            boolean stopped = !runner.isRunning();
            if (BBSSettings.editorLoop.get()) {
               Vector2i loop = this.controller.panel.getLoopingRange();
               int min = loop.x;
               int max = loop.y;
               int ticks = this.controller.panel.getCursor();
               if (min >= 0 && max >= 0 && min < max && (ticks >= max - 1 || ticks < min) || stopped) {
                  this.stopRecording();
               }
            } else if (stopped) {
               this.stopRecording();
            }
         }
      }
   }
}
