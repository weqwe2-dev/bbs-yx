package mchorse.bbs_mod.video;

import java.io.File;
import java.io.InputStream;
import java.lang.ProcessBuilder.Redirect;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.utils.FFMpegUtils;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class VideoPlayer {
   private static final Pattern SIZE_PATTERN = Pattern.compile("Video:.*?(\\d{2,5})x(\\d{2,5})");
   private static final Pattern FPS_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?) fps");
   private static final Pattern DURATION_PATTERN = Pattern.compile("Duration: (\\d+):(\\d+):(\\d+(?:\\.\\d+)?)");
   private static final float SEQUENTIAL_AHEAD_SECONDS = 0.5F;
   private static final long JUMP_SETTLE_MS = 150L;
   private static final int MAX_CATCH_UP_FRAMES = 4;
   private static final int STATE_UNPROBED = 0;
   private static final int STATE_VALID = 1;
   private static final int STATE_INVALID = 2;
   private final File file;
   private int width;
   private int height;
   private float fps;
   private float duration;
   private volatile int state = 0;
   private Process process;
   private ReadableByteChannel channel;
   private ByteBuffer frameBuffer;
   private Texture texture;
   private int currentFrame = -1;
   private volatile int streamFrame;
   private volatile boolean ended;
   private int settlingTarget = -1;
   private long settlingSince;
   private Thread seekThread;
   private volatile boolean seeking;
   private volatile boolean pendingReady;
   private volatile int pendingFrame = -1;

   public VideoPlayer(File file) {
      this.file = file;
   }

   public boolean isValid() {
      return this.state == 1;
   }

   public boolean isInvalid() {
      return this.state == 2;
   }

   public float getDuration() {
      return this.duration;
   }

   public void ensureProbed() {
      if (this.state == 0) {
         this.finishSeek();
         if (this.state == 0) {
            this.probe();
         }
      }
   }

   private void probe() {
      try {
         ProcessBuilder builder = new ProcessBuilder(FFMpegUtils.getFFMPEG(), "-i", this.file.getAbsolutePath());
         builder.redirectErrorStream(true);
         Process probe = builder.start();

         String output;
         try (InputStream stream = probe.getInputStream()) {
            output = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
         } finally {
            probe.destroy();
         }

         Matcher var16 = SIZE_PATTERN.matcher(output);
         Matcher fps = FPS_PATTERN.matcher(output);
         Matcher duration = DURATION_PATTERN.matcher(output);
         if (!var16.find() || !duration.find()) {
            this.state = 2;
            return;
         }

         this.width = Integer.parseInt(var16.group(1));
         this.height = Integer.parseInt(var16.group(2));
         this.fps = fps.find() ? Float.parseFloat(fps.group(1)) : 30.0F;
         this.duration = (float)(Integer.parseInt(duration.group(1)) * 3600 + Integer.parseInt(duration.group(2)) * 60) + Float.parseFloat(duration.group(3));
         if (this.width <= 0 || this.height <= 0 || this.fps <= 0.0F || this.duration <= 0.0F) {
            this.state = 2;
            return;
         }

         this.state = 1;
      } catch (Exception var15) {
         var15.printStackTrace();
         this.state = 2;
      }
   }

   public Texture getFrame(float seconds) {
      if (this.state == 2) {
         return null;
      } else {
         boolean recording = BBSModClient.getVideoRecorder().isRecording();
         if (recording) {
            this.finishSeek();
            if (this.state == 0) {
               this.probe();
            }
         } else if (this.state == 0) {
            if (!this.seeking) {
               this.startSeek(seconds);
            }

            return null;
         }

         if (this.state != 1) {
            return null;
         } else {
            seconds = MathUtils.clamp(seconds, 0.0F, this.duration);
            int target = Math.min((int)(seconds * this.fps), (int)(this.duration * this.fps));
            if (this.texture != null && target == this.currentFrame) {
               this.settlingTarget = -1;
               return this.texture;
            } else if (this.seeking) {
               return this.texture;
            } else {
               if (this.pendingReady) {
                  this.pendingReady = false;
                  if (this.pendingFrame == target) {
                     this.upload(target);
                     return this.texture;
                  }
               }

               boolean sequential = this.process != null
                  && this.process.isAlive()
                  && target >= this.streamFrame
                  && target <= this.streamFrame + (int)(this.fps * 0.5F);
               if (!sequential) {
                  if (this.ended && this.texture != null && target >= this.streamFrame) {
                     return this.texture;
                  }

                  if (!recording) {
                     long now = System.currentTimeMillis();
                     int window = (int)(this.fps * 0.5F);
                     if (this.settlingTarget >= 0 && Math.abs(target - this.settlingTarget) <= window) {
                        this.settlingTarget = target;
                        if (now - this.settlingSince < 150L) {
                           return this.texture;
                        }

                        this.settlingTarget = -1;
                        this.startSeek(seconds);
                        return this.texture;
                     }

                     this.settlingTarget = target;
                     this.settlingSince = now;
                     return this.texture;
                  }

                  this.settlingTarget = -1;
                  this.restart((float)target / this.fps, target);
               }

               int read = 0;

               while (this.streamFrame <= target && (recording || read++ < 4)) {
                  if (!this.readFrame()) {
                     this.ended = true;
                     break;
                  }

                  this.streamFrame++;
                  if (this.streamFrame - 1 == target) {
                     this.upload(target);
                  }
               }

               return this.texture;
            }
         }
      }
   }

   private void startSeek(float seconds) {
      this.seeking = true;
      this.seekThread = new Thread(() -> {
         try {
            if (this.state == 0) {
               this.probe();
            }

            if (this.state != 1) {
               return;
            }

            float clamped = MathUtils.clamp(seconds, 0.0F, this.duration);
            int target = Math.min((int)(clamped * this.fps), (int)(this.duration * this.fps));
            this.restart((float)target / this.fps, target);
            if (this.readFrame()) {
               this.streamFrame = target + 1;
               this.pendingFrame = target;
               this.pendingReady = true;
            } else {
               this.streamFrame = target;
               this.ended = true;
            }
         } finally {
            this.seeking = false;
         }
      }, "BBS Video Seek");
      this.seekThread.setDaemon(true);
      this.seekThread.start();
   }

   private void finishSeek() {
      Thread thread = this.seekThread;
      if (thread != null && thread.isAlive()) {
         try {
            thread.join(3000L);
         } catch (InterruptedException var3) {
         }
      }
   }

   private void restart(float seconds, int frame) {
      this.stop();

      try {
         if (this.frameBuffer == null) {
            this.frameBuffer = MemoryUtil.memAlloc(this.width * this.height * 4);
         }

         ProcessBuilder builder = new ProcessBuilder(
            FFMpegUtils.getFFMPEG(),
            "-ss",
            String.valueOf(seconds),
            "-i",
            this.file.getAbsolutePath(),
            "-an",
            "-sn",
            "-dn",
            "-f",
            "rawvideo",
            "-pix_fmt",
            "rgba",
            "pipe:1"
         );
         builder.redirectError(Redirect.DISCARD);
         this.process = builder.start();
         this.channel = Channels.newChannel(this.process.getInputStream());
         this.streamFrame = frame;
         this.ended = false;
      } catch (Exception var4) {
         var4.printStackTrace();
         this.stop();
         this.state = 2;
      }
   }

   private boolean readFrame() {
      if (this.channel == null) {
         return false;
      } else {
         try {
            this.frameBuffer.clear();

            while (this.frameBuffer.hasRemaining()) {
               if (this.channel.read(this.frameBuffer) < 0) {
                  return false;
               }
            }

            this.frameBuffer.flip();
            return true;
         } catch (Exception var2) {
            return false;
         }
      }
   }

   private void upload(int frame) {
      if (this.texture == null) {
         this.texture = new Texture();
         this.texture.setFilter(9729);
         this.texture.setWrap(33071);
      }

      this.texture.bind();
      this.texture.uploadTexture(3553, 0, this.width, this.height, this.frameBuffer);
      this.texture.unbind();
      this.currentFrame = frame;
   }

   public void stop() {
      if (this.process != null) {
         this.process.destroy();
         this.process = null;
      }

      if (this.channel != null) {
         try {
            this.channel.close();
         } catch (Exception var2) {
         }

         this.channel = null;
      }

      this.ended = false;
   }

   public void delete() {
      this.stop();
      this.finishSeek();
      if (this.texture != null) {
         this.texture.delete();
         this.texture = null;
      }

      if (this.frameBuffer != null) {
         MemoryUtil.memFree(this.frameBuffer);
         this.frameBuffer = null;
      }

      this.state = 2;
   }
}
