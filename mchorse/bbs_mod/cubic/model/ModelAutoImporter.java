package mchorse.bbs_mod.cubic.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import mchorse.bbs_mod.BBSModClient;
import net.minecraft.class_310;

public final class ModelAutoImporter {
   private static boolean running = false;
   private static ModelAutoImporter.ImportReport lastReport = new ModelAutoImporter.ImportReport(0, 0, 0);

   private ModelAutoImporter() {
   }

   public static synchronized ModelAutoImporter.ImportReport scanAndImport() {
      if (running) {
         return lastReport;
      } else {
         running = true;
         ensureBuiltinModels();
         ModelAutoImporter.ImportTally var0 = new ModelAutoImporter.ImportTally();

         try {
            File[] var1 = getImportDirectories();

            for (File var5 : var1) {
               if (var5.exists() && var5.isDirectory()) {
                  processDirectory(var5, var0);
               }
            }

            if (var0.importedFiles > 0) {
               try {
                  if (BBSModClient.getModels() != null) {
                     BBSModClient.getModels().reload();
                  }
               } catch (Throwable var10) {
               }
            }
         } catch (Throwable var11) {
         } finally {
            running = false;
            lastReport = new ModelAutoImporter.ImportReport(var0.importedFiles, var0.skippedFiles, var0.failedFiles);
         }

         return lastReport;
      }
   }

   public static synchronized ModelAutoImporter.ImportReport getLastReport() {
      return lastReport;
   }

   public static File getPrimaryImportDirectory() {
      File var0 = getImportDirectories()[0];
      if (!var0.exists()) {
         var0.mkdirs();
      }

      return var0;
   }

   private static File[] getImportDirectories() {
      File var0 = class_310.method_1551() != null ? class_310.method_1551().field_1697 : new File(".");
      return new File[]{new File(var0, "config/bbs/assets/models"), new File(var0, "config/bbs/models")};
   }

   private static void processDirectory(File var0, ModelAutoImporter.ImportTally var1) {
      File[] var2 = var0.listFiles();
      if (var2 != null) {
         for (File var6 : var2) {
            if (var6.isFile()) {
               String var7 = var6.getName().toLowerCase();
               if (var7.endsWith(".bbmodel") || var7.endsWith(".bbs.json") || var7.endsWith(".zip")) {
                  importSingleModelFile(var0, var6, var1);
               }
            }
         }
      }
   }

   private static void importSingleModelFile(File var0, File var1, ModelAutoImporter.ImportTally var2) {
      String var3 = var1.getName();
      String var4;
      if (var3.toLowerCase().endsWith(".bbs.json")) {
         var4 = var3.substring(0, var3.length() - 9);
      } else {
         int var5 = var3.lastIndexOf(46);
         var4 = var5 > 0 ? var3.substring(0, var5) : var3;
      }

      var4 = var4.trim();
      if (var4.isEmpty()) {
         var2.skippedFiles++;
      } else {
         File var11 = new File(var0, var4);
         if (!var11.exists() && !var11.mkdirs()) {
            var2.failedFiles++;
         } else {
            try {
               if (var3.toLowerCase().endsWith(".zip")) {
                  if (extractZip(var1, var11)) {
                     Files.deleteIfExists(var1.toPath());
                     var2.importedFiles++;
                  } else {
                     var2.failedFiles++;
                  }
               } else {
                  Path var6 = new File(var11, var3).toPath();
                  Files.move(var1.toPath(), var6, StandardCopyOption.REPLACE_EXISTING);
                  File var7 = new File(var0, var4 + ".png");
                  if (var7.exists() && var7.isFile()) {
                     Path var8 = new File(var11, var7.getName()).toPath();
                     Files.move(var7.toPath(), var8, StandardCopyOption.REPLACE_EXISTING);
                  }

                  var2.importedFiles++;
               }
            } catch (Throwable var9) {
               var2.failedFiles++;
            }
         }
      }
   }

   private static boolean extractZip(File var0, File var1) {
      try {
         boolean var16;
         try (ZipInputStream var2 = new ZipInputStream(new FileInputStream(var0))) {
            Path var3 = var1.toPath().toAbsolutePath().normalize();
            byte[] var5 = new byte[8192];

            ZipEntry var4;
            while ((var4 = var2.getNextEntry()) != null) {
               Path var6 = var3.resolve(var4.getName()).normalize();
               if (var6.startsWith(var3)) {
                  if (var4.isDirectory()) {
                     Files.createDirectories(var6);
                  } else {
                     Path var7 = var6.getParent();
                     if (var7 != null) {
                        Files.createDirectories(var7);
                     }

                     int var9;
                     try (FileOutputStream var8 = new FileOutputStream(var6.toFile())) {
                        while ((var9 = var2.read(var5)) > 0) {
                           var8.write(var5, 0, var9);
                        }
                     }
                  }

                  var2.closeEntry();
               }
            }

            var16 = true;
         }

         return var16;
      } catch (Throwable var15) {
         return false;
      }
   }

   public static void ensureBuiltinModels() {
      File[] var0 = getImportDirectories();

      for (File var4 : var0) {
         repairPlayerModel(
            var4,
            "player/steve_bends",
            "model.bbs.json",
            "steve.bbs.json",
            "/assets/bbs/assets/models/player/steve_bends/model.bbs.json",
            "/assets/bbs/assets/models/player/steve_bends/config.json",
            "/assets/bbs/assets/models/player/steve_bends/steve.png",
            "steve.png"
         );
         repairPlayerModel(
            var4,
            "player/alex_bends",
            "model.bbs.json",
            "alex.bbs.json",
            "/assets/bbs/assets/models/player/alex_bends/model.bbs.json",
            "/assets/bbs/assets/models/player/alex_bends/config.json",
            "/assets/bbs/assets/models/player/alex_bends/alex.png",
            "alex.png"
         );
         repairPlayerModel(
            var4,
            "player/steve_bends_3d",
            "model.bbs.json",
            "steve.bbs.json",
            "/assets/bbs/assets/models/player/steve_bends_3d/model.bbs.json",
            "/assets/bbs/assets/models/player/steve_bends_3d/config.json",
            "/assets/bbs/assets/models/player/steve_bends_3d/steve.png",
            "steve.png"
         );
         repairPlayerModel(
            var4,
            "player/steve_3d_bends",
            "model.bbs.json",
            "steve.bbs.json",
            "/assets/bbs/assets/models/player/steve_bends_3d/model.bbs.json",
            "/assets/bbs/assets/models/player/steve_bends_3d/config.json",
            "/assets/bbs/assets/models/player/steve_bends_3d/steve.png",
            "steve.png"
         );
         repairPlayerModel(
            var4,
            "player/alex_bends_3d",
            "model.bbs.json",
            "alex.bbs.json",
            "/assets/bbs/assets/models/player/alex_bends_3d/model.bbs.json",
            "/assets/bbs/assets/models/player/alex_bends_3d/config.json",
            "/assets/bbs/assets/models/player/alex_bends_3d/alex.png",
            "alex.png"
         );
         repairPlayerModel(
            var4,
            "player/alex_3d_bends",
            "model.bbs.json",
            "alex.bbs.json",
            "/assets/bbs/assets/models/player/alex_bends_3d/model.bbs.json",
            "/assets/bbs/assets/models/player/alex_bends_3d/config.json",
            "/assets/bbs/assets/models/player/alex_bends_3d/alex.png",
            "alex.png"
         );
         repairEmoticonModel(
            var4,
            "emoticons/steve",
            "default.bobj",
            "/assets/bbs/assets/models/emoticons/steve/default.bobj",
            "/assets/bbs/assets/models/emoticons/steve/config.json"
         );
         repairEmoticonModel(
            var4, "emoticons/alex", "slim.bobj", "/assets/bbs/assets/models/emoticons/alex/slim.bobj", "/assets/bbs/assets/models/emoticons/alex/config.json"
         );
      }
   }

   private static void repairPlayerModel(File var0, String var1, String var2, String var3, String var4, String var5, String var6, String var7) {
      File var8 = new File(var0, var1);
      if (var8.exists()) {
         File var9 = new File(var8, var3);
         if (var9.exists()) {
            var9.delete();
         }

         File var10 = new File(var8, "steve.bbs.json");
         if (var10.exists() && !"steve.bbs.json".equals(var2)) {
            var10.delete();
         }
      } else {
         var8.mkdirs();
      }

      File var12 = new File(var8, var2);
      if (!var12.exists() || var12.length() < 1000L) {
         extractResource(var4, var12);
      }

      File var13 = new File(var8, "config.json");
      if (!var13.exists()) {
         extractResource(var5, var13);
      }

      File var11 = new File(var8, var7);
      if (!var11.exists()) {
         extractResource(var6, var11);
      }
   }

   private static void repairEmoticonModel(File var0, String var1, String var2, String var3, String var4) {
      File var5 = new File(var0, var1);
      if (!var5.exists()) {
         var5.mkdirs();
      }

      File var6 = new File(var5, var2);
      if (!var6.exists() || var6.length() < 1000L) {
         extractResource(var3, var6);
      }

      File var7 = new File(var5, "config.json");
      if (!var7.exists()) {
         extractResource(var4, var7);
      }
   }

   private static void extractResource(String var0, File var1) {
      try {
         try (InputStream var2 = ModelAutoImporter.class.getResourceAsStream(var0)) {
            if (var2 != null) {
               var1.getParentFile().mkdirs();
               Files.copy(var2, var1.toPath(), StandardCopyOption.REPLACE_EXISTING);
               return;
            }
         }
      } catch (Throwable var7) {
      }
   }

   public static final class ImportReport {
      public final int importedFiles;
      public final int skippedFiles;
      public final int failedFiles;

      private ImportReport(int var1, int var2, int var3) {
         this.importedFiles = var1;
         this.skippedFiles = var2;
         this.failedFiles = var3;
      }
   }

   private static final class ImportTally {
      private int importedFiles;
      private int skippedFiles;
      private int failedFiles;
   }
}
