package mchorse.bbs_mod.audio;

import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class Waveform {
   private WaveformEnvelope envelope;
   private List<ColorCode> colorCodes;
   private float[] cues;
   private int pixelsPerSecond;
   private int height;
   private float duration;

   public void generate(Wave data, List<ColorCode> colorCodes, int pixelsPerSecond, int height) {
      this.populate(data, pixelsPerSecond, height);
      this.render(colorCodes, data.getCues());
   }

   public void render(List<ColorCode> colorCodes, float[] cues) {
      this.colorCodes = colorCodes;
      this.cues = cues;
   }

   public void populate(Wave data, int pixelsPerSecond, int height) {
      this.envelope = new WaveformEnvelope(data);
      this.pixelsPerSecond = Math.max(1, pixelsPerSecond);
      this.height = height;
      this.duration = data.getDuration();
   }

   public void delete() {
      this.envelope = null;
      this.colorCodes = null;
      this.cues = null;
   }

   public boolean isCreated() {
      return this.envelope != null;
   }

   public int getPixelsPerSecond() {
      return this.pixelsPerSecond;
   }

   public int getWidth() {
      return (int)Math.ceil((double)(this.duration * (float)this.pixelsPerSecond));
   }

   public int getHeight() {
      return this.height;
   }

   public float getDuration() {
      return this.duration;
   }

   public void render(Batcher2D batcher, int color, int x, int y, int w, int h, float startTime, float endTime) {
      if (this.envelope != null && w > 0 && h > 0 && endTime > startTime) {
         double secondsPerPixel = ((double)endTime - (double)startTime) / (double)w;
         int first = (int)Math.max(0L, -((long)x));
         int last = (int)Math.min((long)w, (long)class_310.method_1551().method_22683().method_4480() - (long)x);
         float center = (float)y + (float)h / 2.0F;
         WaveformEnvelope.Range range = new WaveformEnvelope.Range();
         boolean wasBatching = batcher.isBatching();
         batcher.clip(x, y, w, h, 0, 0);
         batcher.beginBatch();

         for (int i = first; i < last; i++) {
            double from = (double)startTime + (double)i * secondsPerPixel;
            double to = from + secondsPerPixel;
            if (!(to <= 0.0) && !(from >= (double)this.duration)) {
               this.envelope.sample(from, to, range);
               int columnColor = color;
               if (this.colorCodes != null) {
                  for (ColorCode code : this.colorCodes) {
                     if (code.isInside((float)Math.max(0.0, from))) {
                        columnColor = tint(code.color | 0xFF000000, color);
                        batcher.gradientVBox(
                           (float)(x + i), (float)y, (float)(x + i + 1), (float)(y + h), Colors.mulA(columnColor, 0.125F), Colors.mulA(columnColor, 0.375F)
                        );
                        break;
                     }
                  }
               }

               if (this.cues != null) {
                  for (float cue : this.cues) {
                     if ((double)cue >= from && (double)cue < to) {
                        batcher.box((float)(x + i), (float)y, (float)(x + i + 1), (float)(y + h), tint(-1157592833, color));
                        break;
                     }
                  }
               }

               float peak = range.maximum * (float)h / 2.0F;
               float average = range.average * (float)h / 2.0F;
               batcher.box((float)(x + i), center - peak, (float)(x + i + 1), center + peak, columnColor);
               batcher.box((float)(x + i), center - average, (float)(x + i + 1), center + average, Colors.mulRGB(columnColor, 0.8F));
            }
         }

         batcher.unclip(0, 0);
         if (!wasBatching) {
            batcher.endBatch();
         }
      }
   }

   private static int tint(int a, int b) {
      int result = 0;

      for (int shift = 0; shift <= 24; shift += 8) {
         result |= (a >>> shift & 0xFF) * (b >>> shift & 0xFF) / 255 << shift;
      }

      return result;
   }
}
