package mchorse.bbs_mod.cubic.model;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelSetupQueue {
   private static final long BUDGET_NANOS = 4000000L;
   private static final Queue<Runnable> QUEUE = new ConcurrentLinkedQueue<>();

   public static void add(Runnable task) {
      QUEUE.add(task);
   }

   public static void drain() {
      if (!QUEUE.isEmpty()) {
         long start = System.nanoTime();

         Runnable task;
         while ((task = QUEUE.poll()) != null) {
            try {
               task.run();
            } catch (Exception var4) {
               var4.printStackTrace();
            }

            if (System.nanoTime() - start >= 4000000L) {
               break;
            }
         }
      }
   }
}
