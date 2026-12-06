package mchorse.bbs_mod.coop.skin;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Base64;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.coop.CoOpSession;

public class SkinFetcher {
   private static final String MINOTAR_ENDPOINT = "https://minotar.net/skin/";

   public static void fetchAndApply(String var0, Consumer<File> var1) {
      if (var0 != null && !var0.trim().isEmpty()) {
         String var2 = var0.trim();
         new Thread(() -> {
            File var2x = downloadSkin(var2);
            if (var2x != null && var2x.exists()) {
               byte[] var3 = readFileBytes(var2x);
               if (var3 != null && var3.length > 0) {
                  String var4 = Base64.getEncoder().encodeToString(var3);
                  CoOpSession.getInstance().broadcastSkin(var2, "https://minotar.net/skin/" + var2, var4);
               }
            }

            if (var1 != null) {
               var1.accept(var2x);
            }
         }, "BBS-CoOp-SkinFetcher").start();
      } else {
         if (var1 != null) {
            var1.accept(null);
         }
      }
   }

   public static File downloadSkin(String var0) {
      String var1 = "https://minotar.net/skin/" + var0;

      try {
         URI var2 = URI.create(var1);
         URL var3 = var2.toURL();
         HttpURLConnection var4 = (HttpURLConnection)var3.openConnection();
         var4.setRequestMethod("GET");
         var4.setConnectTimeout(5000);
         var4.setReadTimeout(5000);
         var4.setRequestProperty("User-Agent", "BBS-MS-SkinFetcher/2.7.1");
         int var5 = var4.getResponseCode();
         if (var5 != 200) {
            return null;
         } else {
            File var6 = getSkinDirectory();
            if (!var6.exists()) {
               var6.mkdirs();
            }

            File var7 = new File(var6, var0.toLowerCase() + ".png");

            try (
               InputStream var8 = var4.getInputStream();
               FileOutputStream var9 = new FileOutputStream(var7);
            ) {
               byte[] var10 = new byte[4096];

               int var11;
               while ((var11 = var8.read(var10)) != -1) {
                  var9.write(var10, 0, var11);
               }
            }

            return var7;
         }
      } catch (Exception var16) {
         return null;
      }
   }

   public static File saveFromBase64(String var0, String var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         try {
            byte[] var2 = Base64.getDecoder().decode(var1);
            File var3 = getSkinDirectory();
            if (!var3.exists()) {
               var3.mkdirs();
            }

            File var4 = new File(var3, var0.toLowerCase() + ".png");

            try (FileOutputStream var5 = new FileOutputStream(var4)) {
               var5.write(var2);
            }

            return var4;
         } catch (Exception var10) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static File getSkinDirectory() {
      try {
         File var0 = BBSMod.getAssetsPath("textures/skins");
         if (var0 != null) {
            return var0;
         }
      } catch (Throwable var1) {
      }

      return new File("config/bbs/assets/textures/skins");
   }

   private static byte[] readFileBytes(File var0) {
      try {
         byte[] var5;
         try (
            FileInputStream var1 = new FileInputStream(var0);
            ByteArrayOutputStream var2 = new ByteArrayOutputStream();
         ) {
            byte[] var3 = new byte[4096];

            int var4;
            while ((var4 = var1.read(var3)) != -1) {
               var2.write(var3, 0, var4);
            }

            var5 = var2.toByteArray();
         }

         return var5;
      } catch (Exception var10) {
         return null;
      }
   }
}
