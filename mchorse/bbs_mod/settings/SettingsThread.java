package mchorse.bbs_mod.settings;

import java.util.HashSet;
import java.util.Set;
import mchorse.bbs_mod.utils.Timer;

public class SettingsThread implements Runnable {
   private static SettingsThread instance;
   public Set<Settings> settings = new HashSet<>();
   public Timer timer = new Timer(2000L);

   public static synchronized void add(Settings settings) {
      if (instance == null) {
         instance = new SettingsThread();
         instance.addConfig(settings);
         new Thread(instance).start();
      } else {
         instance.addConfig(settings);
      }
   }

   public void addConfig(Settings settings) {
      this.settings.add(settings);
      this.timer.mark();
   }

   @Override
   public void run() {
      while (!this.timer.checkReset()) {
         try {
            Thread.sleep(100L);
         } catch (InterruptedException var3) {
            var3.printStackTrace();
         }
      }

      for (Settings settings : this.settings) {
         settings.save();
      }

      instance = null;
   }
}
