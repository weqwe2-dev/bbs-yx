package mchorse.bbs_mod.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VideoMuxer {
   public static File mux(File video, File audio, String movieName) {
      File folder = video.getParentFile();
      String tempName = movieName + ".tmp";

      try {
         List<String> args = new ArrayList<>();
         args.add(FFMpegUtils.getFFMPEG());

         for (String arg : BBSSettings.videoArgumentsMux.get().split(" ")) {
            if (!arg.isEmpty()) {
               arg = arg.replace("%VIDEO%", video.getName());
               arg = arg.replace("%AUDIO_TRACK%", audio.getName());
               arg = arg.replace("%NAME%", tempName);
               args.add(arg);
            }
         }

         System.out.println("Muxing audio with following arguments: " + args);
         ProcessBuilder builder = new ProcessBuilder(args);
         File log = new File(folder, movieName + ".mux.log");
         if (!BBSSettings.videoEncoderLog.get()) {
            log = BBSMod.getSettingsPath("video.log");
         }

         builder.directory(folder);
         builder.redirectErrorStream(true);
         builder.redirectOutput(log);
         Process process = builder.start();
         process.getOutputStream().close();
         if (!process.waitFor(10L, TimeUnit.MINUTES)) {
            process.destroy();
            deleteTemp(folder, tempName);
            return null;
         } else {
            File merged = findTemp(folder, tempName);
            if (process.exitValue() == 0 && merged != null) {
               String extension = merged.getName().substring(tempName.length());
               File result = new File(folder, movieName + extension);
               if (video.exists() && !video.delete()) {
                  return merged;
               } else {
                  return merged.renameTo(result) ? result : merged;
               }
            } else {
               deleteTemp(folder, tempName);
               return null;
            }
         }
      } catch (Exception var12) {
         var12.printStackTrace();
         return null;
      }
   }

   private static File findTemp(File folder, String tempName) {
      File[] files = folder.listFiles();
      if (files == null) {
         return null;
      } else {
         String prefix = tempName + ".";

         for (File file : files) {
            if (file.isFile() && file.getName().startsWith(prefix)) {
               return file;
            }
         }

         return null;
      }
   }

   private static void deleteTemp(File folder, String tempName) {
      File temp = findTemp(folder, tempName);
      if (temp != null) {
         temp.delete();
      }
   }
}
