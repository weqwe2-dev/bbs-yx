package mchorse.bbs_mod.audio.wav;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import mchorse.bbs_mod.audio.Wave;

public class WaveWriter {
   public static void write(File file, Wave wave) throws IOException {
      write(new FileOutputStream(file), wave);
   }

   public static void writeHeader(OutputStream stream, int numChannels, int sampleRate, int bitsPerSample, int dataLength) throws IOException {
      int bytesPerSample = bitsPerSample / 8;
      writeString(stream, "RIFF");
      writeInt(stream, 36 + dataLength);
      writeString(stream, "WAVE");
      writeString(stream, "fmt ");
      writeInt(stream, 16);
      writeShort(stream, 1);
      writeShort(stream, numChannels);
      writeInt(stream, sampleRate);
      writeInt(stream, sampleRate * numChannels * bytesPerSample);
      writeShort(stream, numChannels * bytesPerSample);
      writeShort(stream, bitsPerSample);
      writeString(stream, "data");
      writeInt(stream, dataLength);
   }

   public static void write(OutputStream stream, Wave wave) throws IOException {
      writeString(stream, "RIFF");
      writeInt(stream, 36 + wave.data.length);
      writeString(stream, "WAVE");
      writeString(stream, "fmt ");
      writeInt(stream, 16);
      writeShort(stream, wave.audioFormat);
      writeShort(stream, wave.numChannels);
      writeInt(stream, wave.sampleRate);
      writeInt(stream, wave.byteRate);
      writeShort(stream, wave.blockAlign);
      writeShort(stream, wave.bitsPerSample);
      writeString(stream, "data");
      writeInt(stream, wave.data.length);
      stream.write(wave.data);
      stream.close();
   }

   private static void writeString(OutputStream stream, String string) throws IOException {
      byte[] bytes = new byte[string.length()];

      for (int i = 0; i < bytes.length; i++) {
         bytes[i] = (byte)string.charAt(i);
      }

      stream.write(bytes);
   }

   private static void writeInt(OutputStream stream, int integer) throws IOException {
      byte[] bytes = new byte[]{(byte)(integer & 0xFF), (byte)(integer >> 8 & 0xFF), (byte)(integer >> 16 & 0xFF), (byte)(integer >> 24 & 0xFF)};
      stream.write(bytes);
   }

   private static void writeShort(OutputStream stream, int integer) throws IOException {
      byte[] bytes = new byte[]{(byte)(integer & 0xFF), (byte)(integer >> 8 & 0xFF)};
      stream.write(bytes);
   }
}
