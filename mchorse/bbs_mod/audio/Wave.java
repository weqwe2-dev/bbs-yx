package mchorse.bbs_mod.audio;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.audio.wav.WaveCue;
import mchorse.bbs_mod.audio.wav.WaveList;
import mchorse.bbs_mod.utils.MathUtils;
import org.lwjgl.system.MemoryUtil;

public class Wave {
   public int audioFormat;
   public int numChannels;
   public int sampleRate;
   public int byteRate;
   public int blockAlign;
   public int bitsPerSample;
   public byte[] data;
   public List<WaveList> lists = new ArrayList<>();
   public List<WaveCue> cues = new ArrayList<>();

   public Wave(int audioFormat, int numChannels, int sampleRate, int bitsPerSample, byte[] data) {
      int bytesPerSample = bitsPerSample / 8;
      int byteRate = sampleRate * numChannels * bytesPerSample;
      int blockAlign = numChannels * bytesPerSample;
      this.audioFormat = audioFormat;
      this.numChannels = numChannels;
      this.sampleRate = sampleRate;
      this.byteRate = byteRate;
      this.blockAlign = blockAlign;
      this.bitsPerSample = bitsPerSample;
      this.data = data;
   }

   public Wave(int audioFormat, int numChannels, int sampleRate, int byteRate, int blockAlign, int bitsPerSample, byte[] data) {
      this.audioFormat = audioFormat;
      this.numChannels = numChannels;
      this.sampleRate = sampleRate;
      this.byteRate = byteRate;
      this.blockAlign = blockAlign;
      this.bitsPerSample = bitsPerSample;
      this.data = data;
   }

   public int getBytesPerSample() {
      return this.bitsPerSample / 8;
   }

   public float getDuration() {
      return (float)this.data.length / (float)this.numChannels / (float)this.getBytesPerSample() / (float)this.sampleRate;
   }

   public int getALFormat() {
      int bytes = this.getBytesPerSample();
      if (bytes == 1) {
         if (this.numChannels == 2) {
            return 4354;
         }

         if (this.numChannels == 1) {
            return 4352;
         }
      } else if (bytes == 2) {
         if (this.numChannels == 2) {
            return 4355;
         }

         if (this.numChannels == 1) {
            return 4353;
         }
      }

      throw new IllegalStateException("Current WAV file has unusual configuration... channels: " + this.numChannels + ", BPS: " + bytes);
   }

   public int getScanRegion(float pixelsPerSecond) {
      return (int)((float)this.sampleRate / pixelsPerSecond) * this.getBytesPerSample() * this.numChannels;
   }

   public Wave convertTo16() {
      int bytes = 2;
      int c = this.data.length / this.numChannels / this.getBytesPerSample();
      int byteRate = this.sampleRate * this.numChannels * 2;
      byte[] data = new byte[c * this.numChannels * 2];
      boolean isFloat = this.getBytesPerSample() == 4;
      Wave wave = new Wave(this.audioFormat, this.numChannels, this.sampleRate, byteRate, 2 * this.numChannels, 16, data);
      ByteBuffer sample = MemoryUtil.memAlloc(4);
      ByteBuffer dataBuffer = MemoryUtil.memAlloc(data.length);

      for (int i = 0; i < c * this.numChannels; i++) {
         sample.clear();

         for (int j = 0; j < this.getBytesPerSample(); j++) {
            sample.put(this.data[i * this.getBytesPerSample() + j]);
         }

         if (isFloat) {
            sample.flip();
            float floatValue = sample.getFloat();
            floatValue = Math.max(-1.0F, Math.min(1.0F, floatValue));
            dataBuffer.putShort((short)((int)(floatValue * 32767.0F)));
         } else {
            sample.put((byte)0);
            sample.flip();
            int intValue = sample.getInt();
            if (this.bitsPerSample == 24) {
               double scaledValue = (double)intValue / 8388608.0 * 32767.0;
               dataBuffer.putShort((short)((int)Math.max(-32768L, Math.min(32767L, (long)scaledValue))));
            } else if (this.bitsPerSample == 32) {
               double scaledValue = (double)intValue / 2.1474836E9F * 32767.0;
               dataBuffer.putShort((short)((int)Math.max(-32768L, Math.min(32767L, (long)scaledValue))));
            } else {
               double maxOriginalValue = Math.pow(2.0, (double)(this.bitsPerSample - 1)) - 1.0;
               double scaledValue = (double)intValue / maxOriginalValue * 32767.0;
               dataBuffer.putShort((short)((int)Math.max(-32768L, Math.min(32767L, (long)scaledValue))));
            }
         }
      }

      dataBuffer.flip();
      dataBuffer.get(data);
      MemoryUtil.memFree(sample);
      MemoryUtil.memFree(dataBuffer);
      wave.lists = this.lists;
      wave.cues = this.cues;
      return wave;
   }

   public float[] getCues() {
      float[] cues = new float[this.cues.size()];
      int i = 0;

      for (WaveCue cue : this.cues) {
         cues[i] = (float)cue.position / (float)this.sampleRate;
         i++;
      }

      return cues;
   }

   public void add(ByteBuffer buffer, Wave wave, float offset, float shift, float duration) {
      this.add(buffer, wave, offset, shift, duration, 1.0F);
   }

   public void add(ByteBuffer buffer, Wave wave, float offset, float shift, float duration, float gain) {
      int waveStart = this.truncate((int)(shift * (float)wave.byteRate));
      int start = this.truncate((int)(offset * (float)this.byteRate));
      int end = this.truncate((int)((offset + duration) * (float)this.byteRate));
      end = this.truncate(Math.min(end, this.data.length));
      float ratio = (float)wave.sampleRate / (float)this.sampleRate;
      boolean useLinearInterpolation = Math.abs(ratio - 1.0F) > 0.01F;
      int targetStep = this.numChannels * this.getBytesPerSample();
      int sourceStep = wave.numChannels * wave.getBytesPerSample();

      for (int i = 0; start + i < end; i += targetStep) {
         float sampleIndex = (float)(i / targetStep) * ratio;
         float exactPos = (float)waveStart + sampleIndex * (float)sourceStep;
         int a = this.truncate((int)exactPos);
         int b = start + i;
         int requiredSourceBytes = useLinearInterpolation ? sourceStep * 2 : sourceStep;
         if (a + requiredSourceBytes - 1 >= wave.data.length || b + targetStep - 1 >= this.data.length) {
            break;
         }

         int waveShort;
         if (useLinearInterpolation) {
            waveShort = this.getLinearInterpolatedSample(wave, exactPos);
         } else if (wave.numChannels == 2 && this.numChannels == 1) {
            buffer.position(0);
            buffer.put(wave.data[a]);
            buffer.put(wave.data[a + 1]);
            short leftSample = buffer.getShort(0);
            buffer.position(0);
            buffer.put(wave.data[a + 2]);
            buffer.put(wave.data[a + 3]);
            short rightSample = buffer.getShort(0);
            waveShort = (leftSample + rightSample) / 2;
         } else {
            buffer.position(0);
            buffer.put(wave.data[a]);
            buffer.put(wave.data[a + 1]);
            waveShort = buffer.getShort(0);
         }

         buffer.position(0);
         buffer.put(this.data[b]);
         buffer.put(this.data[b + 1]);
         int bytesShort = buffer.getShort(0);
         float waveFloat = (float)waveShort / 32767.0F * gain;
         float bytesFloat = (float)bytesShort / 32767.0F;
         float sum = waveFloat + bytesFloat;
         float mixedFloat;
         if (!(sum > 1.0F) && !(sum < -1.0F)) {
            mixedFloat = sum;
         } else {
            float absSum = Math.abs(sum);
            float normalizationFactor = 1.0F / absSum;
            mixedFloat = sum * normalizationFactor * 0.95F;
         }

         int finalShort = (int)(mixedFloat * 32767.0F);
         buffer.putShort(0, (short)MathUtils.clamp(finalShort, -32768, 32767));
         this.data[b + 1] = buffer.get(1);
         this.data[b] = buffer.get(0);
      }
   }

   private int getLinearInterpolatedSample(Wave wave, float exactPos) {
      int bytesPerSample = wave.getBytesPerSample();
      int sourceStep = wave.numChannels * bytesPerSample;
      int baseIndex = this.truncate((int)exactPos);
      float fraction = (exactPos - (float)baseIndex) / (float)sourceStep;
      int requiredBytes = sourceStep * 2;
      if (baseIndex + requiredBytes - 1 < wave.data.length && baseIndex >= 0) {
         ByteBuffer buffer = MemoryUtil.memAlloc(4);
         buffer.position(0);
         short sample1;
         if (wave.numChannels == 2 && this.numChannels == 1) {
            buffer.put(wave.data[baseIndex]);
            buffer.put(wave.data[baseIndex + 1]);
            short leftSample1 = buffer.getShort(0);
            buffer.position(0);
            buffer.put(wave.data[baseIndex + 2]);
            buffer.put(wave.data[baseIndex + 3]);
            short rightSample1 = buffer.getShort(0);
            sample1 = (short)((leftSample1 + rightSample1) / 2);
         } else {
            buffer.put(wave.data[baseIndex]);
            buffer.put(wave.data[baseIndex + 1]);
            sample1 = buffer.getShort(0);
         }

         buffer.position(0);
         int nextSampleIndex = baseIndex + sourceStep;
         short sample2;
         if (wave.numChannels == 2 && this.numChannels == 1) {
            buffer.put(wave.data[nextSampleIndex]);
            buffer.put(wave.data[nextSampleIndex + 1]);
            short leftSample2 = buffer.getShort(0);
            buffer.position(0);
            buffer.put(wave.data[nextSampleIndex + 2]);
            buffer.put(wave.data[nextSampleIndex + 3]);
            short rightSample2 = buffer.getShort(0);
            sample2 = (short)((leftSample2 + rightSample2) / 2);
         } else {
            buffer.put(wave.data[nextSampleIndex]);
            buffer.put(wave.data[nextSampleIndex + 1]);
            sample2 = buffer.getShort(0);
         }

         MemoryUtil.memFree(buffer);
         float interpolated = (float)sample1 + (float)(sample2 - sample1) * fraction;
         return (int)MathUtils.clamp(interpolated, -32768.0F, 32767.0F);
      } else {
         return 0;
      }
   }

   private int truncate(int offset) {
      return offset - offset % 2;
   }

   public Wave excerptMono(float fromSeconds, float toSeconds) {
      float duration = this.getDuration();
      float from = MathUtils.clamp(fromSeconds, 0.0F, duration);
      float to = MathUtils.clamp(toSeconds, 0.0F, duration);
      if (to < from) {
         float tmp = from;
         from = to;
         to = tmp;
      }

      int bps = this.getBytesPerSample();
      if (!(to <= from) && this.data != null && this.data.length != 0 && bps > 0) {
         int fromSample = (int)Math.floor((double)(from * (float)this.sampleRate));
         int toSample = (int)Math.ceil((double)(to * (float)this.sampleRate));
         int startByte = fromSample * bps;
         int endByte = toSample * bps;
         startByte = MathUtils.clamp(startByte, 0, this.data.length);
         endByte = MathUtils.clamp(endByte, 0, this.data.length);
         startByte -= startByte % bps;
         endByte -= endByte % bps;
         if (endByte <= startByte) {
            Wave empty = new Wave(this.audioFormat, 1, this.sampleRate, this.byteRate, this.blockAlign, this.bitsPerSample, new byte[0]);
            empty.lists = this.lists;
            empty.cues = this.cues;
            return empty;
         } else {
            byte[] out = new byte[endByte - startByte];
            Wave copy = new Wave(this.audioFormat, 1, this.sampleRate, this.sampleRate * bps, bps, this.bitsPerSample, out);
            System.arraycopy(this.data, startByte, out, 0, out.length);
            copy.lists = this.lists;
            copy.cues = this.cues;
            return copy;
         }
      } else {
         Wave empty = new Wave(this.audioFormat, 1, this.sampleRate, this.byteRate, this.blockAlign, this.bitsPerSample, new byte[0]);
         empty.lists = this.lists;
         empty.cues = this.cues;
         return empty;
      }
   }
}
