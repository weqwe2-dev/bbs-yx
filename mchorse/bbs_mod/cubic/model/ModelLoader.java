package mchorse.bbs_mod.cubic.model;

import java.util.concurrent.LinkedBlockingDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelLoader {
   private final ModelManager manager;
   private final LinkedBlockingDeque<String> queue = new LinkedBlockingDeque<>();
   private Thread thread;

   public ModelLoader(ModelManager manager) {
      this.manager = manager;
   }

   public synchronized void add(String key) {
      if (this.thread == null) {
         this.thread = new Thread(this::work, "BBS model loader");
         this.thread.setDaemon(true);
         this.thread.start();
      }

      this.queue.offerFirst(key);
   }

   private void work() {
      while (true) {
         String model;
         try {
            model = this.queue.takeFirst();
         } catch (InterruptedException var4) {
            return;
         }

         try {
            this.manager.loadModel(model);
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }
}
