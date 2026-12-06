package mchorse.bbs_mod.audio;

import java.io.File;
import java.io.InputStream;
import java.lang.ProcessBuilder.Redirect;
import mchorse.bbs_mod.audio.ogg.VorbisReader;
import mchorse.bbs_mod.audio.wav.WaveReader;
import mchorse.bbs_mod.resources.AssetProvider;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.FFMpegUtils;

public class AudioReader {
   public static boolean isVideo(String pathLower) {
      return pathLower.endsWith(".mp4")
         || pathLower.endsWith(".mov")
         || pathLower.endsWith(".mkv")
         || pathLower.endsWith(".webm")
         || pathLower.endsWith(".avi")
         || pathLower.endsWith(".m4v");
   }

   public static Wave read(AssetProvider provider, Link link) throws Exception {
      String pathLower = link.path.toLowerCase();
      if (isVideo(pathLower)) {
         return readVideoAudio(provider, link);
      } else if (!pathLower.endsWith(".wav") && !pathLower.endsWith(".ogg")) {
         return null;
      } else {
         try (InputStream asset = provider.getAsset(link)) {
            if (pathLower.endsWith(".wav")) {
               return new WaveReader().read(asset);
            }

            if (pathLower.endsWith(".ogg")) {
               return VorbisReader.read(link, asset);
            }
         }

         throw new IllegalStateException("Given link " + link + " isn't a Wave or a Vorbis file!");
      }
   }

   private static Wave readVideoAudio(AssetProvider provider, Link link) throws Exception {
      File file = provider.getFile(link);
      if (file != null && file.isFile()) {
         ProcessBuilder builder = new ProcessBuilder(
            FFMpegUtils.getFFMPEG(),
            "-i",
            file.getAbsolutePath(),
            "-vn",
            "-sn",
            "-dn",
            "-ac",
            "2",
            "-ar",
            "44100",
            "-acodec",
            "pcm_s16le",
            "-f",
            "s16le",
            "pipe:1"
         );
         builder.redirectError(Redirect.DISCARD);
         Process process = builder.start();

         byte[] data;
         try (InputStream stream = process.getInputStream()) {
            data = stream.readAllBytes();
         } finally {
            process.destroy();
         }

         return data.length == 0 ? null : new Wave(1, 2, 44100, 16, data);
      } else {
         return null;
      }
   }
}
