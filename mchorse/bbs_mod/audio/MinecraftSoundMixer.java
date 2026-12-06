package mchorse.bbs_mod.audio;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mchorse.bbs_mod.audio.ogg.VorbisReader;
import mchorse.bbs_mod.audio.wav.WaveWriter;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;

@Environment(EnvType.CLIENT)
public class MinecraftSoundMixer {
   private static final float CENTER_GAIN = (float)Math.sqrt(0.5);
   private static final double GAIN_SMOOTHING = 0.005;
   private static final int WINDOW_SAMPLES = 480000;
   private static final long MAX_SAMPLES = 500000000L;

   public static boolean mixToFile(
      File file,
      List<MinecraftSoundCapture.CapturedSound> sounds,
      List<MinecraftSoundCapture.ListenerFrame> frames,
      Wave filmAudio,
      int sampleRate,
      double frameRate,
      int totalFrames
   ) {
      if (totalFrames > 0 && !(frameRate <= 0.0)) {
         long totalSamples = (long)Math.ceil((double)totalFrames / frameRate * (double)sampleRate);
         if (totalSamples <= 0L) {
            return false;
         } else if (totalSamples > 500000000L) {
            System.err
               .println(
                  "Minecraft sounds mix skipped: the recording is longer than the WAV format allows (" + totalSamples / (long)sampleRate / 60L + " minutes)"
               );
            return false;
         } else {
            if (filmAudio != null && filmAudio.bitsPerSample != 16) {
               filmAudio = filmAudio.convertTo16();
            }

            if (filmAudio != null && (filmAudio.numChannels < 1 || filmAudio.data.length == 0)) {
               filmAudio = null;
            }

            List<MinecraftSoundMixer.SoundCursor> cursors = createCursors(sounds, frames, sampleRate, frameRate, totalSamples);
            if (cursors.isEmpty() && filmAudio == null) {
               return false;
            } else {
               try {
                  boolean var25;
                  try (OutputStream stream = new BufferedOutputStream(new FileOutputStream(file))) {
                     WaveWriter.writeHeader(stream, 2, sampleRate, 16, (int)(totalSamples * 4L));
                     float[] left = new float[480000];
                     float[] right = new float[480000];
                     byte[] packed = new byte[1920000];

                     for (long windowStart = 0L; windowStart < totalSamples; windowStart += 480000L) {
                        int length = (int)Math.min(480000L, totalSamples - windowStart);
                        Arrays.fill(left, 0, length, 0.0F);
                        Arrays.fill(right, 0, length, 0.0F);

                        for (MinecraftSoundMixer.SoundCursor cursor : cursors) {
                           try {
                              cursor.mix(left, right, windowStart, length);
                           } catch (Exception var22) {
                              var22.printStackTrace();
                           }
                        }

                        if (filmAudio != null) {
                           mixFilmAudio(left, right, filmAudio, windowStart, length, sampleRate);
                        }

                        pack(left, right, packed, length);
                        stream.write(packed, 0, length * 4);
                     }

                     var25 = true;
                  }

                  return var25;
               } catch (Exception var24) {
                  var24.printStackTrace();
                  file.delete();
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   private static List<MinecraftSoundMixer.SoundCursor> createCursors(
      List<MinecraftSoundCapture.CapturedSound> sounds, List<MinecraftSoundCapture.ListenerFrame> frames, int sampleRate, double frameRate, long totalSamples
   ) {
      List<MinecraftSoundMixer.SoundCursor> cursors = new ArrayList<>();
      Map<class_2960, Wave> waves = new HashMap<>();

      for (MinecraftSoundCapture.CapturedSound sound : sounds) {
         try {
            if (!isSilent(sound)) {
               Wave wave = read(waves, sound.location);
               if (wave != null) {
                  cursors.add(new MinecraftSoundMixer.SoundCursor(sound, wave, frames, sampleRate, frameRate, totalSamples));
               }
            }
         } catch (Exception var12) {
            var12.printStackTrace();
         }
      }

      return cursors;
   }

   private static boolean isSilent(MinecraftSoundCapture.CapturedSound sound) {
      if (sound.volume > 0.0F) {
         return false;
      } else if (sound.track == null) {
         return true;
      } else {
         for (MinecraftSoundCapture.LoopFrame frame : sound.track) {
            if (frame.volume > 0.0F) {
               return false;
            }
         }

         return true;
      }
   }

   private static Wave read(Map<class_2960, Wave> cache, class_2960 location) {
      if (cache.containsKey(location)) {
         return cache.get(location);
      } else {
         Wave wave = null;

         try {
            Optional<class_3298> resource = class_310.method_1551().method_1478().method_14486(location);
            if (resource.isPresent()) {
               try (InputStream stream = resource.get().method_14482()) {
                  wave = VorbisReader.read(new Link(location.method_12836(), location.method_12832()), stream);
               }
            }
         } catch (Exception var9) {
            var9.printStackTrace();
         }

         if (wave != null && (wave.bitsPerSample != 16 || wave.data.length == 0 || wave.numChannels < 1)) {
            wave = null;
         }

         cache.put(location, wave);
         return wave;
      }
   }

   private static void mixFilmAudio(float[] left, float[] right, Wave film, long windowStart, int length, int sampleRate) {
      int channels = film.numChannels;
      int srcSamples = film.data.length / (2 * channels);
      double step = (double)film.sampleRate / (double)sampleRate;

      for (int i = 0; i < length; i++) {
         double srcPos = (double)(windowStart + (long)i) * step;
         int s0 = (int)srcPos;
         if (s0 >= srcSamples) {
            break;
         }

         float frac = (float)(srcPos - (double)s0);
         int s1 = Math.min(s0 + 1, srcSamples - 1);
         if (channels == 1) {
            float value = lerpSample(film.data, s0 * 2, s1 * 2, frac);
            left[i] += value;
            right[i] += value;
         } else {
            int b0 = s0 * channels * 2;
            int b1 = s1 * channels * 2;
            left[i] += lerpSample(film.data, b0, b1, frac);
            right[i] += lerpSample(film.data, b0 + 2, b1 + 2, frac);
         }
      }
   }

   private static float lerpSample(byte[] data, int offset0, int offset1, float frac) {
      float a = (float)((short)(data[offset0] & 255 | data[offset0 + 1] << 8));
      float b = (float)((short)(data[offset1] & 255 | data[offset1 + 1] << 8));
      return (a + (b - a) * frac) / 32768.0F;
   }

   private static void pack(float[] left, float[] right, byte[] packed, int length) {
      for (int i = 0; i < length; i++) {
         short l = (short)((int)(MathUtils.clamp(left[i], -0.999F, 0.999F) * 32767.0F));
         short r = (short)((int)(MathUtils.clamp(right[i], -0.999F, 0.999F) * 32767.0F));
         int offset = i * 4;
         packed[offset] = (byte)(l & 255);
         packed[offset + 1] = (byte)(l >> 8 & 0xFF);
         packed[offset + 2] = (byte)(r & 255);
         packed[offset + 3] = (byte)(r >> 8 & 0xFF);
      }
   }

   @Environment(EnvType.CLIENT)
   private static class SoundCursor {
      private final MinecraftSoundCapture.CapturedSound sound;
      private final Wave wave;
      private final List<MinecraftSoundCapture.ListenerFrame> frames;
      private final int channels;
      private final int srcSamples;
      private final boolean positioned;
      private final boolean stereo;
      private final long start;
      private final long end;
      private final int sampleRate;
      private final double framesPerSample;
      private final float smoothing;
      private long position;
      private double srcPos;
      private double step;
      private final float[] gains = new float[2];
      private float gainL;
      private float gainR;
      private int lastFrame = -1;
      private boolean done;

      public SoundCursor(
         MinecraftSoundCapture.CapturedSound sound,
         Wave wave,
         List<MinecraftSoundCapture.ListenerFrame> frames,
         int sampleRate,
         double frameRate,
         long totalSamples
      ) {
         this.sound = sound;
         this.wave = wave;
         this.frames = frames;
         this.channels = wave.numChannels;
         this.srcSamples = wave.data.length / (2 * this.channels);
         this.positioned = this.channels == 1 && !sound.relative;
         this.stereo = this.channels >= 2;
         this.sampleRate = sampleRate;
         this.framesPerSample = frameRate / (double)sampleRate;
         this.smoothing = (float)(1.0 - Math.exp(-1.0 / (0.005 * (double)sampleRate)));
         this.step = (double)(sound.pitch * (float)wave.sampleRate) / (double)sampleRate;
         this.start = Math.round((double)sound.frame / frameRate * (double)sampleRate);
         this.position = this.start;
         long end = totalSamples;
         if (sound.loop) {
            if (sound.endFrame >= 0) {
               end = Math.min(totalSamples, Math.round((double)sound.endFrame / frameRate * (double)sampleRate));
            }
         } else {
            end = Math.min(totalSamples, this.start + (long)Math.floor((double)this.srcSamples / this.step));
         }

         this.end = end;
         this.done = this.srcSamples <= 0 || this.start >= end;
      }

      public void mix(float[] left, float[] right, long windowStart, int length) {
         if (!this.done && this.position < windowStart + (long)length) {
            for (long i = this.position; i < windowStart + (long)length; i++) {
               if (i >= this.end || !this.sound.loop && this.srcPos >= (double)this.srcSamples) {
                  this.done = true;
                  break;
               }

               this.updateGains(i);
               this.gainL = this.gainL + (this.gains[0] - this.gainL) * this.smoothing;
               this.gainR = this.gainR + (this.gains[1] - this.gainR) * this.smoothing;
               int s0 = (int)this.srcPos;
               float frac = (float)(this.srcPos - (double)s0);
               int s1 = s0 + 1;
               if (s1 >= this.srcSamples) {
                  s1 = this.sound.loop ? 0 : s0;
               }

               int index = (int)(i - windowStart);
               if (this.stereo) {
                  int b0 = s0 * this.channels * 2;
                  int b1 = s1 * this.channels * 2;
                  left[index] += MinecraftSoundMixer.lerpSample(this.wave.data, b0, b1, frac) * this.gainL;
                  right[index] += MinecraftSoundMixer.lerpSample(this.wave.data, b0 + 2, b1 + 2, frac) * this.gainR;
               } else {
                  float value = MinecraftSoundMixer.lerpSample(this.wave.data, s0 * 2, s1 * 2, frac);
                  left[index] += value * this.gainL;
                  right[index] += value * this.gainR;
               }

               this.srcPos = this.srcPos + this.step;

               while (this.sound.loop && this.srcPos >= (double)this.srcSamples) {
                  this.srcPos = this.srcPos - (double)this.srcSamples;
               }

               this.position = i + 1L;
            }
         }
      }

      private void updateGains(long sample) {
         int frameIndex = (int)((double)sample * this.framesPerSample);
         if (frameIndex != this.lastFrame) {
            MinecraftSoundCapture.LoopFrame state = this.sound.loop ? this.sound.getTrackFrame(frameIndex) : null;
            if (state != null) {
               this.step = (double)(state.pitch * (float)this.wave.sampleRate) / (double)this.sampleRate;
            }

            this.computeGains(state, frameIndex);
            if (this.lastFrame == -1) {
               this.gainL = this.gains[0];
               this.gainR = this.gains[1];
            }

            this.lastFrame = frameIndex;
         }
      }

      private void computeGains(MinecraftSoundCapture.LoopFrame state, int frameIndex) {
         float volume = state != null ? state.volume : this.sound.volume;
         if (this.stereo) {
            this.gains[0] = this.gains[1] = volume;
         } else if (this.positioned && !this.frames.isEmpty()) {
            MinecraftSoundCapture.ListenerFrame listener = this.frames.get(MathUtils.clamp(frameIndex, 0, this.frames.size() - 1));
            double x = state != null ? state.x : this.sound.x;
            double y = state != null ? state.y : this.sound.y;
            double z = state != null ? state.z : this.sound.z;
            double dx = x - listener.x;
            double dy = y - listener.y;
            double dz = z - listener.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            float gain = volume;
            if (this.sound.attenuate && this.sound.range > 0.0F) {
               gain = volume * MathUtils.clamp(1.0F - (float)(distance / (double)this.sound.range), 0.0F, 1.0F);
            }

            if (gain <= 0.0F) {
               this.gains[0] = this.gains[1] = 0.0F;
            } else if (distance < 0.001) {
               this.gains[0] = this.gains[1] = gain * MinecraftSoundMixer.CENTER_GAIN;
            } else {
               double pan = MathUtils.clamp((dx * listener.rightX + dy * listener.rightY + dz * listener.rightZ) / distance, -1.0, 1.0);
               double angle = (pan + 1.0) * Math.PI / 4.0;
               this.gains[0] = gain * (float)Math.cos(angle);
               this.gains[1] = gain * (float)Math.sin(angle);
            }
         } else {
            this.gains[0] = this.gains[1] = volume * MinecraftSoundMixer.CENTER_GAIN;
         }
      }
   }
}
