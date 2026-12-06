package mchorse.bbs_mod.utils;

import java.io.File;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.utils.UIUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;
import sun.misc.Unsafe;

@Environment(EnvType.CLIENT)
public class VideoRecorder {
   private static final Link RENDER_COMPLETE_SOUND = Link.assets("sounds/render_complete.ogg");
   private Process process;
   private WritableByteChannel channel;
   private boolean recording;
   private ByteBuffer buffer;
   private int textureId = -1;
   private int textureWidth;
   private int textureHeight;
   private int counter;
   public int serverTicks;
   public int lastServerTicks;
   private int[] pbos;
   private int pboIndex;

   public boolean isRecording() {
      return this.recording;
   }

   public int getTextureId() {
      return this.textureId;
   }

   public int getCounter() {
      return this.counter;
   }

   public void startRecording(String movieName, File audioFile, int textureId, int width, int height) {
      if (!this.recording) {
         this.counter = 0;
         this.textureId = textureId;
         this.textureWidth = width;
         this.textureHeight = height;
         int size = width * height * 3;
         if (this.buffer == null) {
            this.buffer = MemoryUtil.memAlloc(size);
         }

         try {
            File movies = BBSRendering.getVideoFolder();
            movies.mkdirs();
            Path path = Paths.get(movies.toString());
            if (movieName == null || movieName.isEmpty()) {
               movieName = StringUtils.createTimestampFilename();
            }

            String params = audioFile == null ? BBSSettings.videoArguments.get() : BBSSettings.videoArgumentsAudio.get();
            StringBuilder filters = new StringBuilder("vflip");
            float frameRate = (float)BBSRendering.getVideoFrameRate();
            int motionBlur = BBSRendering.getMotionBlur();

            for (int i = 0; i < motionBlur; i++) {
               filters.append(",tblend=all_mode=average,framestep=2");
            }

            List<String> args = new ArrayList<>();
            String encoder = FFMpegUtils.getFFMPEG();
            args.add(encoder);

            for (String arg : params.split(" ")) {
               if (!arg.isEmpty()) {
                  arg = arg.replace("%WIDTH%", String.valueOf(width));
                  arg = arg.replace("%HEIGHT%", String.valueOf(height));
                  arg = arg.replace("%FPS%", String.valueOf(frameRate));
                  arg = arg.replace("%NAME%", movieName);
                  arg = arg.replace("%FILTERS%", filters.toString());
                  if (audioFile != null) {
                     arg = arg.replace("%AUDIO_TRACK%", audioFile.getAbsolutePath());
                  }

                  args.add(arg);
               }
            }

            System.out.println("Recording video with following arguments: " + args);
            if (OS.CURRENT == OS.MACOS) {
               this.pbos = null;
            } else {
               this.pbos = new int[2];
               this.pboIndex = 0;

               for (int i = 0; i < 2; i++) {
                  this.pbos[i] = GL30.glGenBuffers();
                  GL30.glBindBuffer(35051, this.pbos[i]);
                  GL30.glBufferData(35051, (long)size, 35041);
               }

               GL30.glBindBuffer(35051, 0);
            }

            ProcessBuilder builder = new ProcessBuilder(args);
            File log = path.resolve(movieName.concat(".log")).toFile();
            if (!BBSSettings.videoEncoderLog.get()) {
               log = BBSMod.getSettingsPath("video.log");
            }

            builder.directory(path.toFile());
            builder.redirectErrorStream(true);
            builder.redirectOutput(log);
            this.process = builder.start();
            OutputStream os = this.process.getOutputStream();
            Unsafe unsafe = UnsafeUtils.getUnsafe();
            if (os instanceof FilterOutputStream) {
               try {
                  Field outField = FilterOutputStream.class.getDeclaredField("out");
                  os = (OutputStream)unsafe.getObject(os, unsafe.objectFieldOffset(outField));
               } catch (Exception var20) {
                  var20.printStackTrace();
               }
            }

            this.channel = Channels.newChannel(os);
            this.recording = true;
            UIUtils.playClick(2.0F);
         } catch (Exception var21) {
            var21.printStackTrace();
         }

         this.serverTicks = this.lastServerTicks = 0;
      }
   }

   public void stopRecording() {
      this.stopRecording(true);
   }

   public void stopRecording(boolean finishEffects) {
      if (this.recording) {
         if (this.pbos != null) {
            for (int pbo : this.pbos) {
               GL30.glDeleteBuffers(pbo);
            }
         }

         this.pbos = null;
         this.textureId = -1;
         if (this.buffer != null) {
            MemoryUtil.memFree(this.buffer);
            this.buffer = null;
         }

         try {
            if (this.channel != null && this.channel.isOpen()) {
               this.channel.close();
            }

            this.channel = null;
         } catch (IOException var7) {
            var7.printStackTrace();
         }

         try {
            if (this.process != null) {
               this.process.waitFor(1L, TimeUnit.MINUTES);
               this.process.destroy();
            }

            this.process = null;
         } catch (InterruptedException var6) {
            var6.printStackTrace();
         }

         this.recording = false;
         if (finishEffects) {
            this.playFinishEffects();
         }

         this.serverTicks = this.lastServerTicks = 0;
      }
   }

   public void playFinishEffects() {
      if (BBSSettings.videoPlaySoundAfterExport.get() && BBSModClient.getSounds().play(RENDER_COMPLETE_SOUND) == null) {
         UIUtils.playClick(0.5F);
      }

      if (BBSSettings.videoOpenFolderAfterExport.get()) {
         File folder = BBSRendering.getVideoFolder();
         class_310.method_1551().execute(() -> UIUtils.openFolder(folder));
      }
   }

   public void recordFrame() {
      if (this.recording) {
         if (OS.CURRENT == OS.MACOS) {
            this.recordFrameDirect();
         } else {
            this.recordFramePBO();
         }

         this.counter++;
      }
   }

   private void recordFramePBO() {
      try {
         int pbo = this.pboIndex;
         int nextPbo = (this.pboIndex + 1) % this.pbos.length;
         GL30.glPixelStorei(3333, 1);
         GL30.glBindBuffer(35051, this.pbos[pbo]);
         GL30.glBindTexture(3553, this.textureId);
         GL30.glGetTexImage(3553, 0, 32992, 5121, 0L);
         GL30.glBindBuffer(35051, this.pbos[nextPbo]);
         ByteBuffer mappedBuffer = GL30.glMapBuffer(35051, 35000);
         if (mappedBuffer != null && this.counter != 0) {
            this.channel.write(mappedBuffer);
         }

         GL30.glUnmapBuffer(35051);
         GL30.glBindBuffer(35051, 0);
         this.pboIndex = nextPbo;
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   private void recordFrameDirect() {
      this.buffer.clear();
      GL11.glPixelStorei(3333, 1);
      GL11.glBindTexture(3553, this.textureId);
      GL11.glGetTexImage(3553, 0, 32992, 5121, this.buffer);
      this.buffer.rewind();

      try {
         this.channel.write(this.buffer);
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   public void toggleRecording(int textureId, int textureWidth, int textureHeight) {
      if (this.recording) {
         this.stopRecording();
      } else {
         this.startRecording(StringUtils.createTimestampFilename(), null, textureId, textureWidth, textureHeight);
      }

      UIUtils.playClick();
   }
}
