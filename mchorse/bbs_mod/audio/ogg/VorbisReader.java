package mchorse.bbs_mod.audio.ogg;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import mchorse.bbs_mod.audio.Wave;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.IOUtils;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class VorbisReader {
   public static Wave read(Link link, InputStream stream) throws IOException {
      STBVorbisInfo info = STBVorbisInfo.malloc();

      Wave var24;
      try {
         MemoryStack stack = MemoryStack.stackPush();

         try {
            ByteBuffer buffer = IOUtils.readByteBuffer(stream, 8192);
            IntBuffer error = stack.mallocInt(1);
            long decoder = STBVorbis.stb_vorbis_open_memory(buffer, error, null);
            if (decoder == 0L) {
               throw new RuntimeException("Failed to read " + link.toString() + " Vorbis audio... Error code: " + error.get());
            }

            STBVorbis.stb_vorbis_get_info(decoder, info);
            int channels = info.channels();
            int sampleRate = info.sample_rate();
            int samplesLength = STBVorbis.stb_vorbis_stream_length_in_samples(decoder);
            int size = samplesLength * channels;
            ShortBuffer samples = MemoryUtil.memAllocShort(size);
            STBVorbis.stb_vorbis_get_samples_short_interleaved(decoder, channels, samples);
            STBVorbis.stb_vorbis_close(decoder);
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(size * 2);
            int i = 0;

            for (int c = samples.limit(); i < c; i++) {
               byteBuffer.putShort(samples.get());
            }

            byteBuffer.flip();
            byte[] finalBytes = new byte[byteBuffer.limit()];
            int ix = 0;

            for (int c = byteBuffer.limit(); ix < c; ix++) {
               finalBytes[ix] = byteBuffer.get();
            }

            Wave wave = new Wave(1, channels, sampleRate, 16, finalBytes);
            MemoryUtil.memFree(buffer);
            MemoryUtil.memFree(samples);
            MemoryUtil.memFree(byteBuffer);
            var24 = wave;
         } catch (Throwable var19) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var18) {
                  var19.addSuppressed(var18);
               }
            }

            throw var19;
         }

         if (stack != null) {
            stack.close();
         }
      } catch (Throwable var20) {
         if (info != null) {
            try {
               info.close();
            } catch (Throwable var17) {
               var20.addSuppressed(var17);
            }
         }

         throw var20;
      }

      if (info != null) {
         info.close();
      }

      return var24;
   }
}
