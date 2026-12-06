package mchorse.bbs_mod.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;

public class FFMpegUtils {
   private static final Pattern VERSION_NUMBER = Pattern.compile("\\d+(\\.\\d+)*");
   private static final Set<String> SKIP_DIRS = Set.of(
      "Windows", "Program Files", "Program Files (x86)", "$Recycle.Bin", "System Volume Information", "AppData"
   );

   private static File findFFMPEG(String path) {
      File file = new File(path);
      boolean isWin = OS.CURRENT == OS.WINDOWS;
      if (file.isDirectory()) {
         String subpath = isWin ? "ffmpeg.exe" : "ffmpeg";
         File bin = new File(file, subpath);
         if (bin.isFile()) {
            return bin;
         }

         bin = new File(file, "bin" + File.pathSeparator + subpath);
         if (bin.isFile()) {
            return bin;
         }
      } else if (isWin && !file.exists()) {
         File exe = new File(path + ".exe");
         if (exe.exists()) {
            return exe;
         }
      }

      return file;
   }

   public static String getFFMPEG() {
      String encoder = BBSSettings.videoEncoderPath.get();
      File encoderPath = findFFMPEG(BBSSettings.videoEncoderPath.get());
      if (encoderPath.isFile()) {
         encoder = encoderPath.getAbsolutePath();
      }

      return encoder;
   }

   public static boolean checkFFMPEG() {
      return execute(BBSMod.getGameFolder(), "-version");
   }

   public static Optional<String> version() {
      ProcessBuilder builder = new ProcessBuilder(getFFMPEG(), "-version");
      builder.redirectErrorStream(true);

      try {
         Process process = builder.start();
         BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

         String first;
         try {
            first = reader.readLine();

            while (reader.readLine() != null) {
            }
         } catch (Throwable var7) {
            try {
               reader.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         reader.close();
         process.waitFor();
         if (first != null && first.startsWith("ffmpeg version ")) {
            String[] words = first.split(" ");
            String word = words.length > 2 ? words[2] : "?";
            Matcher number = VERSION_NUMBER.matcher(word);
            return Optional.of(number.find() ? number.group() : word);
         }
      } catch (Exception var8) {
      }

      return Optional.empty();
   }

   public static boolean execute(File folder, String... arguments) {
      List<String> args = new ArrayList<>();
      args.add(getFFMPEG());

      for (String arg : arguments) {
         args.add(arg);
      }

      ProcessBuilder builder = new ProcessBuilder(args);
      File log = BBSMod.getSettingsPath("converter.log");
      builder.directory(folder);
      builder.redirectErrorStream(true);
      builder.redirectOutput(log);

      try {
         Process start = builder.start();
         return start.waitFor() == 0;
      } catch (Exception var7) {
         var7.printStackTrace();
         return false;
      }
   }

   public static Optional<Path> findFFMpeg(Path root) {
      FFMpegUtils.Visitor visitor = new FFMpegUtils.Visitor();

      try {
         Files.walkFileTree(root, EnumSet.noneOf(FileVisitOption.class), Integer.MAX_VALUE, visitor);
      } catch (FFMpegUtils.FFMpegFoundException var3) {
         return Optional.of(var3.foundPath);
      } catch (IOException var4) {
         var4.printStackTrace();
      }

      return Optional.empty();
   }

   private static class FFMpegFoundException extends RuntimeException {
      final Path foundPath;

      public FFMpegFoundException(Path foundPath) {
         this.foundPath = foundPath;
      }
   }

   private static class Visitor extends SimpleFileVisitor<Path> {
      public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
         Path name = dir.getFileName();
         return name != null && FFMpegUtils.SKIP_DIRS.contains(name.toString()) ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
      }

      public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
         Path fileName = file.getFileName();
         if (fileName != null && fileName.toString().equalsIgnoreCase("ffmpeg.exe")) {
            Path parent = file.getParent();
            if (parent != null) {
               Path parentName = parent.getFileName();
               if (parentName != null && parentName.toString().equalsIgnoreCase("bin")) {
                  throw new FFMpegUtils.FFMpegFoundException(file.toAbsolutePath());
               }
            }
         }

         return FileVisitResult.CONTINUE;
      }

      public FileVisitResult visitFileFailed(Path file, IOException exc) {
         return FileVisitResult.CONTINUE;
      }
   }
}
