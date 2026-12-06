package mchorse.bbs_mod.film;

import java.io.File;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.actions.ActionState;
import mchorse.bbs_mod.audio.AudioRenderer;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.WorldExportWindowSession;
import mchorse.bbs_mod.utils.clips.Clips;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class WorldVideoExportSession extends VideoExportSession {
   private final WorldExportWindowSession windowSession = new WorldExportWindowSession();
   private String filmId;
   private Film film;
   private boolean firstTickPaused;

   public String getFilmId() {
      return this.filmId;
   }

   public boolean start(String filmId, Film film) {
      if (!this.isExporting() && !this.getRecorder().isRecording()) {
         class_1041 window = class_310.method_1551().method_22683();
         WorldVideoExportSession.VideoSize size = this.getVideoSize(window);
         this.applyWindowSize(size);
         this.filmId = filmId;
         this.film = film;
         this.firstTickPaused = false;
         long delayMs = (long)(Math.max(0.0F, BBSSettings.videoDelay.get()) * 1000.0F);
         boolean started = this.begin(BBSRendering.getTexture().id, size.width, size.height, delayMs);
         if (!started) {
            this.windowSession.restore();
            this.filmId = null;
            this.film = null;
            return false;
         } else {
            if (filmId != null) {
               Films.playFilm(filmId, false);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   protected boolean prepare() {
      if (this.film != null && BBSSettings.videoExportAudio.get()) {
         try {
            Clips camera = this.film.camera;
            List<AudioClip> audioClips = camera.getClips(AudioClip.class);
            File file = new File(BBSRendering.getVideoFolder(), StringUtils.createTimestampFilename() + ".wav");
            if (AudioRenderer.renderAudio(file, audioClips, camera.calculateDuration(), 48000, 0.0F, 0.0F)) {
               this.audioFile = file;
            }
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }

      return true;
   }

   @Override
   protected void applyExportTarget() {
      BBSRendering.setCustomSize(true, this.width, this.height);
   }

   @Override
   protected boolean shouldAbortWarmup() {
      return this.filmId != null && !BBSModClient.getFilms().has(this.filmId);
   }

   @Override
   protected boolean isWarmupReady() {
      if (this.filmId != null && !this.firstTickPaused) {
         BaseFilmController controller = BBSModClient.getFilms().getController(this.filmId);
         if (controller != null && controller.getTick() >= 1) {
            if (!controller.paused) {
               controller.togglePause();
            }

            if (ClientNetwork.isIsBBSModOnServer()) {
               ClientNetwork.sendActionState(this.filmId, ActionState.PAUSE, controller.getTick());
            }

            this.firstTickPaused = true;
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   @Override
   protected void onRecordingStarted() {
      if (this.firstTickPaused) {
         BaseFilmController controller = BBSModClient.getFilms().getController(this.filmId);
         int tick = 0;
         if (controller != null) {
            tick = Math.max(controller.getTick(), 0);
            if (controller.paused) {
               controller.togglePause();
            }
         }

         if (ClientNetwork.isIsBBSModOnServer()) {
            ClientNetwork.sendActionState(this.filmId, ActionState.PLAY, tick);
         }
      }

      BBSRendering.setCustomSize(this.getRecorder().isRecording(), this.width, this.height);
   }

   @Override
   protected boolean isFinished() {
      return this.filmId != null && !BBSModClient.getFilms().has(this.filmId);
   }

   @Override
   protected void teardown(boolean cancelled) {
      if (cancelled && this.filmId != null && BBSModClient.getFilms().has(this.filmId)) {
         Films.playFilm(this.filmId, false);
      }

      BBSRendering.setCustomSize(false, 0, 0);
      this.windowSession.restore();
      this.filmId = null;
      this.film = null;
      this.firstTickPaused = false;
   }

   private void applyWindowSize(WorldVideoExportSession.VideoSize size) {
      if (BBSSettings.worldExportResizeWindow.get()) {
         this.windowSession.begin(size.width, size.height);
      } else {
         this.windowSession.clear();
      }
   }

   private WorldVideoExportSession.VideoSize getVideoSize(class_1041 window) {
      return BBSSettings.worldExportResizeWindow.get()
         ? new WorldVideoExportSession.VideoSize(even(BBSSettings.videoWidth.get()), even(BBSSettings.videoHeight.get()))
         : new WorldVideoExportSession.VideoSize(even(window.method_4480()), even(window.method_4507()));
   }

   private static int even(int value) {
      value = Math.max(value, 2);
      return value % 2 == 0 ? value : value - 1;
   }

   @Environment(EnvType.CLIENT)
   private static class VideoSize {
      private final int width;
      private final int height;

      private VideoSize(int width, int height) {
         this.width = width;
         this.height = height;
      }
   }
}
