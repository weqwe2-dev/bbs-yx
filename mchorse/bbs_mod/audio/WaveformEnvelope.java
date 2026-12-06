package mchorse.bbs_mod.audio;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class WaveformEnvelope {
   private static final int BLOCK = 64;
   private final Wave wave;
   private final int frames;
   private final int leaves;
   private final float[] peaks;
   private final double[] sums;

   WaveformEnvelope(Wave wave) {
      if (wave.getBytesPerSample() == 2 && wave.numChannels > 0 && wave.sampleRate > 0) {
         this.wave = wave;
         this.frames = wave.data.length / (2 * wave.numChannels);
         this.leaves = Math.max(1, (this.frames + 64 - 1) / 64);
         this.peaks = new float[this.leaves * 2];
         this.sums = new double[this.leaves * 2];

         for (int frame = 0; frame < this.frames; frame++) {
            int node = this.leaves + frame / 64;

            for (int channel = 0; channel < wave.numChannels; channel++) {
               float value = this.amplitude(frame, channel);
               this.peaks[node] = Math.max(this.peaks[node], value);
               this.sums[node] = this.sums[node] + (double)value;
            }
         }

         for (int node = this.leaves - 1; node > 0; node--) {
            this.peaks[node] = Math.max(this.peaks[node * 2], this.peaks[node * 2 + 1]);
            this.sums[node] = this.sums[node * 2] + this.sums[node * 2 + 1];
         }
      } else {
         throw new IllegalArgumentException("Waveform requires 16-bit PCM with a valid sample rate and channels");
      }
   }

   private float amplitude(int frame, int channel) {
      int offset = (frame * this.wave.numChannels + channel) * 2;
      int sample = (short)(this.wave.data[offset] & 255 | this.wave.data[offset + 1] << 8);
      return (float)Math.abs(sample) / 32768.0F;
   }

   void sample(double from, double to, WaveformEnvelope.Range out) {
      out.maximum = out.average = 0.0F;
      out.sum = 0.0;
      if (to > from && !(to <= 0.0) && !(from >= (double)this.frames / (double)this.wave.sampleRate)) {
         int start = (int)Math.max(0.0, Math.floor(from * (double)this.wave.sampleRate));
         int end = (int)Math.min((double)this.frames, Math.ceil(to * (double)this.wave.sampleRate));
         int count = end - start;

         while (start < end && start % 64 != 0) {
            this.addFrame(start++, out);
         }

         while (end > start && end % 64 != 0) {
            this.addFrame(--end, out);
         }

         int left = this.leaves + start / 64;

         for (int right = this.leaves + end / 64; left < right; right /= 2) {
            if ((left & 1) != 0) {
               this.addNode(left++, out);
            }

            if ((right & 1) != 0) {
               this.addNode(--right, out);
            }

            left /= 2;
         }

         out.average = count > 0 ? (float)(out.sum / ((double)count * (double)this.wave.numChannels)) : 0.0F;
      }
   }

   private void addFrame(int frame, WaveformEnvelope.Range out) {
      for (int channel = 0; channel < this.wave.numChannels; channel++) {
         float value = this.amplitude(frame, channel);
         out.maximum = Math.max(out.maximum, value);
         out.sum += (double)value;
      }
   }

   private void addNode(int node, WaveformEnvelope.Range out) {
      out.maximum = Math.max(out.maximum, this.peaks[node]);
      out.sum = out.sum + this.sums[node];
   }

   @Environment(EnvType.CLIENT)
   static final class Range {
      float maximum;
      float average;
      private double sum;
   }
}
