package mchorse.bbs_mod.audio;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.audio.wav.WaveWriter;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class AudioRenderer {
   private static final float WAVEFORM_PAST_BRIGHTNESS = 0.45F;
   private static final int WAVEFORM_PLAYHEAD_COLOR = -11012822;

   public static void renderPreviewCombined(Batcher2D batcher, List<AudioClip> clips, float tick, int x, int y, int w, int h, int sw, int sh) {
      int dimColor = waveformDimColor();
      drawWaveformPanelChrome(batcher, x, y, w, h);
      int innerX = x + 2;
      int innerY = y + 2;
      int innerW = w - 4;
      int half = w / 2;
      int centerX = x + half;
      int pps = resolveWaveformPixelsPerSecond(clips);
      float duration = (float)w / (float)pps;
      float windowTicks = duration * 20.0F;
      float visibleStart = tick - windowTicks / 2.0F;
      float visibleEnd = tick + windowTicks / 2.0F;
      batcher.clip(innerX, innerY, innerW, h - 4, sw, sh);

      for (AudioClip clip : clips) {
         SoundBuffer audio = BBSModClient.getSounds().get(clip.audio.get(), true);
         if (audio != null && audio.getWaveform() != null) {
            Waveform wave = audio.getWaveform();
            int clipDurTicks = Math.min((int)(wave.getDuration() * 20.0F), clip.duration.get());
            float clipStart = (float)clip.tick.get().intValue();
            float clipEnd = clipStart + (float)clipDurTicks;
            float s1 = Math.max(visibleStart, clipStart);
            float s2 = Math.min(visibleEnd, clipEnd);
            if (!(s1 >= s2)) {
               float rel1 = (float)half + (s1 - tick) * (float)w / (duration * 20.0F);
               float rel2 = (float)half + (s2 - tick) * (float)w / (duration * 20.0F);
               int drawX1 = x + (int)rel1;
               int drawX2 = x + (int)Math.ceil((double)rel2);
               drawX1 = Math.max(innerX, drawX1);
               drawX2 = Math.min(innerX + innerW, Math.max(drawX1 + 1, drawX2));
               float a1 = TimeUtils.toSeconds(s1 - (float)clip.tick.get().intValue() + (float)clip.offset.get().intValue());
               float a2 = TimeUtils.toSeconds(s2 - (float)clip.tick.get().intValue() + (float)clip.offset.get().intValue());
               float aCenter = TimeUtils.toSeconds(tick - (float)clip.tick.get().intValue() + (float)clip.offset.get().intValue());
               float maxA = wave.getDuration();
               a1 = Math.max(0.0F, Math.min(maxA, a1));
               a2 = Math.max(0.0F, Math.min(maxA, a2));
               aCenter = Math.max(0.0F, Math.min(maxA, aCenter));
               if (!(a2 <= a1)) {
                  if (drawX2 <= centerX) {
                     wave.render(batcher, dimColor, drawX1, y, drawX2 - drawX1, h, a1, a2);
                  } else if (drawX1 >= centerX) {
                     wave.render(batcher, -1, drawX1, y, drawX2 - drawX1, h, a1, a2);
                  } else {
                     wave.render(batcher, dimColor, drawX1, y, centerX - drawX1, h, a1, aCenter);
                     wave.render(batcher, -1, centerX, y, drawX2 - centerX, h, aCenter, a2);
                  }
               }
            }
         }
      }

      batcher.unclip(sw, sh);
      drawWaveformPlayhead(batcher, x, y, w, h);
      AudioRenderer.ActiveAudioAtTick active = findActiveAudioAtTick(clips, tick);
      if (BBSSettings.audioWaveformFilename.get() && active != null && active.buffer != null) {
         batcher.textCard(active.buffer.getId().toString(), (float)(x + 8), (float)(y + h / 2 - 4), 16777215, -1728053248);
      }

      if (BBSSettings.audioWaveformTime.get()) {
         float playback = active != null
            ? TimeUtils.toSeconds(tick - (float)active.clip.tick.get().intValue() + (float)active.clip.offset.get().intValue())
            : TimeUtils.toSeconds(tick);
         drawWaveformTimeLabel(batcher, tick, playback, x, y, w, h);
      }
   }

   private static int waveformDimColor() {
      return Colors.COLOR.set(0.45F, 0.45F, 0.45F, 1.0F).getARGBColor();
   }

   private static int resolveWaveformPixelsPerSecond(List<AudioClip> clips) {
      for (AudioClip clip : clips) {
         SoundBuffer audio = BBSModClient.getSounds().get(clip.audio.get(), true);
         if (audio != null && audio.getWaveform() != null) {
            int pps = audio.getWaveform().getPixelsPerSecond();
            if (pps > 0) {
               return pps;
            }
         }
      }

      return BBSSettings.audioWaveformDensity.get();
   }

   private static void drawWaveformPlayhead(Batcher2D batcher, int x, int y, int w, int h) {
      int half = w / 2;
      batcher.box((float)(x + half), (float)(y + 1), (float)(x + half + 1), (float)(y + h - 1), -11012822);
   }

   private static String formatWaveformTickLabel(float tick, float playbackSeconds) {
      int milliseconds = (int)(tick % 20.0F == 0.0F ? 0.0 : (double)(tick % 20.0F) * 5.0);
      return tick + "t (" + (int)playbackSeconds + "." + StringUtils.leftPad(String.valueOf(milliseconds), 2, "0") + "s)";
   }

   private static void drawWaveformTimeLabel(Batcher2D batcher, float tick, float playbackSeconds, int x, int y, int w, int h) {
      FontRenderer fontRenderer = batcher.getFont();
      String tickLabel = formatWaveformTickLabel(tick, playbackSeconds);
      batcher.textCard(tickLabel, (float)(x + w - 8 - fontRenderer.getWidth(tickLabel)), (float)(y + h / 2 - 4), 16777215, -1728053248);
   }

   private static AudioRenderer.ActiveAudioAtTick findActiveAudioAtTick(List<AudioClip> clips, float tick) {
      int t = (int)tick;

      for (AudioClip clip : clips) {
         if (clip.isInside(t)) {
            SoundBuffer buffer = BBSModClient.getSounds().get(clip.audio.get(), true);
            return new AudioRenderer.ActiveAudioAtTick(clip, buffer);
         }
      }

      return null;
   }

   private static void drawWaveformPanelChrome(Batcher2D batcher, int x, int y, int w, int h) {
      batcher.gradientVBox((float)(x + 2), (float)(y + 2), (float)(x + w - 2), (float)(y + h), 0, -2013265920);
      batcher.box((float)(x + 1), (float)y, (float)(x + 2), (float)(y + h), -1426063361);
      batcher.box((float)(x + w - 2), (float)y, (float)(x + w - 1), (float)(y + h), -1426063361);
      batcher.box((float)x, (float)(y + h - 1), (float)(x + w), (float)(y + h), -1);
   }

   public static void renderAll(Batcher2D batcher, List<AudioClip> clips, float tick, int x, int y, int w, int h, int sw, int sh) {
      for (AudioClip clip : clips) {
         SoundBuffer audio = BBSModClient.getSounds().get(clip.audio.get(), true);
         if (audio != null && audio.getWaveform() != null && clip.isInside((int)tick)) {
            renderWaveform(batcher, audio, clip, tick, x, y, w, h, sw, sh);
            y += h + 8;
         }
      }
   }

   public static void renderWaveform(Batcher2D batcher, SoundBuffer audio, AudioClip clip, float tick, int x, int y, int w, int h, int sw, int sh) {
      int half = w / 2;
      drawWaveformPanelChrome(batcher, x, y, w, h);
      batcher.clip(x + 2, y + 2, w - 4, h - 4, sw, sh);
      Waveform wave = audio.getWaveform();
      float duration = (float)w / (float)wave.getPixelsPerSecond();
      float playback = TimeUtils.toSeconds(tick - (float)clip.tick.get().intValue() + (float)clip.offset.get().intValue());
      int offset = (int)(playback * (float)wave.getPixelsPerSecond());
      int waveW = wave.getWidth();
      int runningOffset = waveW - offset;
      if (runningOffset > 0) {
         wave.render(batcher, -1, x + half, y, half, h, playback, playback + duration / 2.0F);
      }

      if (offset > 0) {
         wave.render(batcher, waveformDimColor(), x, y, half, h, playback - duration / 2.0F, playback);
      }

      batcher.unclip(sw, sh);
      drawWaveformPlayhead(batcher, x, y, w, h);
      if (BBSSettings.audioWaveformFilename.get()) {
         batcher.textCard(audio.getId().toString(), (float)(x + 8), (float)(y + h / 2 - 4), 16777215, -1728053248);
      }

      if (BBSSettings.audioWaveformTime.get()) {
         drawWaveformTimeLabel(batcher, tick, playback, x, y, w, h);
      }
   }

   public static boolean renderAudio(File file, List<AudioClip> clips, int totalDuration, int sampleRate, float from, float to) {
      float total = (float)totalDuration / 20.0F;
      Map<AudioClip, Wave> map = new HashMap<>();

      for (AudioClip clip : clips) {
         if (clip.enabled.get()) {
            try {
               Wave wave = AudioReader.read(BBSMod.getProvider(), clip.audio.get());
               map.put(clip, wave);
            } catch (Exception var18) {
               var18.printStackTrace();
            }
         }
      }

      if (map.isEmpty()) {
         return false;
      } else {
         int byteRate = sampleRate * 2;
         int totalBytes = (int)Math.ceil((double)(total * (float)byteRate));
         byte[] bytes = new byte[totalBytes + totalBytes % 2];
         Wave finalWave = new Wave(1, 1, sampleRate, 16, bytes);
         ByteBuffer buffer = MemoryUtil.memAlloc(2);

         for (AudioClip clipx : clips) {
            try {
               Wave wave = map.get(clipx);
               if (wave != null) {
                  finalWave.add(
                     buffer,
                     wave,
                     TimeUtils.toSeconds((float)clipx.tick.get().intValue()),
                     TimeUtils.toSeconds((float)clipx.offset.get().intValue()),
                     TimeUtils.toSeconds((float)clipx.duration.get().intValue()),
                     clipx.volume.get()
                  );
               }
            } catch (Exception var17) {
               var17.printStackTrace();
            }
         }

         MemoryUtil.memFree(buffer);

         try {
            if (from != to && from >= 0.0F && to >= 0.0F) {
               finalWave = finalWave.excerptMono(from, to);
            }

            WaveWriter.write(file, finalWave);
            return true;
         } catch (IOException var16) {
            var16.printStackTrace();
            return false;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static record ActiveAudioAtTick(AudioClip clip, SoundBuffer buffer) {
   }
}
