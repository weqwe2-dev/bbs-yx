package mchorse.bbs_mod.film;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.audio.MinecraftSoundCapture;
import mchorse.bbs_mod.audio.MinecraftSoundMixer;
import mchorse.bbs_mod.audio.Wave;
import mchorse.bbs_mod.audio.wav.WaveReader;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.VideoMuxer;
import mchorse.bbs_mod.utils.VideoRecorder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class VideoExportSession {
   protected VideoExportSession.State state = VideoExportSession.State.IDLE;
   protected long warmupEndsAtMs;
   protected File audioFile;
   protected int textureId;
   protected int width;
   protected int height;
   private String movieName;
   private File deferredAudioFile;
   private double recordingFrameRate;
   private long recordingStartedAtMs;
   private VideoExportSession.FinishedListener finishedListener;

   protected VideoRecorder getRecorder() {
      return BBSModClient.getVideoRecorder();
   }

   public boolean isExporting() {
      return this.state != VideoExportSession.State.IDLE;
   }

   public boolean isWarmingUp() {
      return this.state == VideoExportSession.State.WARMUP;
   }

   public boolean isRecording() {
      return this.getRecorder().isRecording();
   }

   public long getWarmupRemainingMs() {
      return this.state != VideoExportSession.State.WARMUP ? 0L : Math.max(0L, this.warmupEndsAtMs - System.currentTimeMillis());
   }

   public void setFinishedListener(VideoExportSession.FinishedListener listener) {
      this.finishedListener = listener;
   }

   protected final boolean begin(int textureId, int width, int height, long delayMs) {
      if (!this.isExporting() && !this.getRecorder().isRecording()) {
         this.textureId = textureId;
         this.width = width;
         this.height = height;
         this.audioFile = null;
         if (!this.prepare()) {
            this.reset();
            return false;
         } else {
            this.applyExportTarget();
            if (delayMs > 0L) {
               this.state = VideoExportSession.State.WARMUP;
               this.warmupEndsAtMs = System.currentTimeMillis() + delayMs;
               this.onWarmupStarted();
            } else {
               this.beginRecording();
            }

            return this.isExporting();
         }
      } else {
         return false;
      }
   }

   public final void update() {
      if (this.state == VideoExportSession.State.WARMUP) {
         if (this.shouldAbortWarmup()) {
            this.cancel();
            return;
         }

         if (!this.isWarmupReady() || System.currentTimeMillis() < this.warmupEndsAtMs) {
            return;
         }

         this.beginRecording();
      } else if (this.state == VideoExportSession.State.RECORDING && this.isFinished()) {
         this.stop();
      }
   }

   private void beginRecording() {
      VideoRecorder recorder = this.getRecorder();
      this.state = VideoExportSession.State.RECORDING;
      String movieName = this.getMovieName();
      if (movieName == null || movieName.isEmpty()) {
         movieName = StringUtils.createTimestampFilename();
      }

      File muxAudioFile = this.audioFile;
      boolean captureSounds = BBSSettings.videoExportMinecraftSounds.get();
      if (captureSounds) {
         this.deferredAudioFile = this.audioFile;
         muxAudioFile = null;
      }

      try {
         recorder.startRecording(movieName, muxAudioFile, this.textureId, this.width, this.height);
      } catch (Exception var6) {
         var6.printStackTrace();
         this.cancel();
         return;
      }

      if (!recorder.isRecording()) {
         this.cancel();
      } else {
         this.movieName = movieName;
         this.recordingStartedAtMs = System.currentTimeMillis();
         if (captureSounds) {
            this.recordingFrameRate = (double)BBSRendering.getVideoFrameRate();
            BBSModClient.getMinecraftSoundCapture().begin();
         }

         this.onRecordingStarted();
      }
   }

   public final void stop() {
      this.finish(false);
   }

   public final void cancel() {
      this.finish(true);
   }

   private void finish(boolean cancelled) {
      if (this.state != VideoExportSession.State.IDLE) {
         VideoRecorder recorder = this.getRecorder();
         int recordedFrames = recorder.getCounter();
         MinecraftSoundCapture capture = BBSModClient.getMinecraftSoundCapture();
         boolean postPass = capture.isActive();
         if (recorder.isRecording()) {
            try {
               recorder.stopRecording(!postPass);
            } catch (Exception var7) {
            }
         }

         if (postPass) {
            this.finishCapturedSounds(capture, recordedFrames);
            recorder.playFinishEffects();
         } else if (this.deferredAudioFile != null) {
            this.deferredAudioFile.delete();
         }

         this.state = VideoExportSession.State.IDLE;
         this.teardown(cancelled);
         this.reset();
         VideoExportSession.FinishedListener listener = this.finishedListener;
         this.finishedListener = null;
         if (listener != null) {
            listener.onFinished(cancelled);
         }
      }
   }

   private void finishCapturedSounds(MinecraftSoundCapture capture, int recordedFrames) {
      capture.end();
      File deferred = this.deferredAudioFile;
      this.deferredAudioFile = null;

      try {
         if (recordedFrames <= 0) {
            if (deferred != null) {
               deferred.delete();
            }

            return;
         }

         File folder = BBSRendering.getVideoFolder();
         File audio = new File(folder, this.movieName + ".wav");
         if (!MinecraftSoundMixer.mixToFile(audio, capture.getSounds(), capture.getFrames(), readWave(deferred), 48000, this.recordingFrameRate, recordedFrames)
            )
          {
            return;
         }

         File video = this.findRecordedVideo(folder);
         if (video != null && VideoMuxer.mux(video, audio, this.movieName) != null && deferred != null) {
            deferred.delete();
         }
      } catch (Throwable var7) {
         var7.printStackTrace();
      }
   }

   private static Wave readWave(File file) {
      if (file != null && file.isFile()) {
         try {
            Wave var2;
            try (InputStream stream = new FileInputStream(file)) {
               var2 = new WaveReader().read(stream);
            }

            return var2;
         } catch (Exception var6) {
            var6.printStackTrace();
            return null;
         }
      } else {
         return null;
      }
   }

   private File findRecordedVideo(File folder) {
      File[] files = folder.listFiles();
      if (files == null) {
         return null;
      } else {
         String prefix = this.movieName + ".";
         long notBefore = this.recordingStartedAtMs - 10000L;
         File found = null;

         for (File file : files) {
            if (file.isFile()
               && file.getName().startsWith(prefix)
               && !isExportArtifact(file.getName().substring(prefix.length()))
               && file.lastModified() >= notBefore
               && (found == null || file.lastModified() > found.lastModified())) {
               found = file;
            }
         }

         return found;
      }
   }

   protected static boolean isExportArtifact(String rest) {
      rest = rest.toLowerCase();
      return rest.equals("wav") || rest.equals("log") || rest.endsWith(".log") || rest.startsWith("tmp.");
   }

   private void reset() {
      this.state = VideoExportSession.State.IDLE;
      this.warmupEndsAtMs = 0L;
      this.audioFile = null;
      this.textureId = 0;
      this.width = 0;
      this.height = 0;
      this.movieName = null;
      this.deferredAudioFile = null;
      this.recordingFrameRate = 0.0;
      this.recordingStartedAtMs = 0L;
   }

   protected String getMovieName() {
      return StringUtils.createTimestampFilename();
   }

   protected abstract boolean prepare();

   protected void applyExportTarget() {
   }

   protected void onWarmupStarted() {
   }

   protected boolean shouldAbortWarmup() {
      return false;
   }

   protected boolean isWarmupReady() {
      return true;
   }

   protected abstract void onRecordingStarted();

   protected abstract boolean isFinished();

   protected abstract void teardown(boolean var1);

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface FinishedListener {
      void onFinished(boolean var1);
   }

   @Environment(EnvType.CLIENT)
   public static enum State {
      IDLE,
      WARMUP,
      RECORDING;
   }
}
