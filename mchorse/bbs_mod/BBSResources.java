package mchorse.bbs_mod;

import java.io.File;
import mchorse.bbs_mod.utils.watchdog.WatchDog;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class BBSResources {
   private static WatchDog watchDog;
   private static int assetsVersion;

   public static void init() {
      setupWatchdog();
      BBSModClient.getFormCategories().setup();
   }

   public static void setupWatchdog() {
      File assetsFolder = BBSMod.getAssetsFolder();
      watchDog = new WatchDog(assetsFolder, false, runnable -> class_310.method_1551().execute(runnable));
      watchDog.getProxy().register(BBSModClient.getTextures());
      watchDog.getProxy().register(BBSModClient.getModels());
      watchDog.getProxy().register(BBSModClient.getSounds());
      watchDog.getProxy().register(BBSModClient.getFonts());
      watchDog.getProxy().register(BBSModClient.getFormCategories());
      watchDog.getProxy().register((path, event) -> assetsVersion++);
      watchDog.start();
   }

   public static int getAssetsVersion() {
      return assetsVersion;
   }

   public static void markAssetsChanged() {
      assetsVersion++;
   }

   public static void stopWatchdog() {
      if (watchDog != null) {
         watchDog.stop();
         watchDog = null;
      }
   }

   public static void tick() {
      if (watchDog != null) {
         watchDog.getProxy().tick();
      }
   }
}
