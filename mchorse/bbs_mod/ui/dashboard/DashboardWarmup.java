package mchorse.bbs_mod.ui.dashboard;

import mchorse.bbs_mod.BBSModClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_3928;
import net.minecraft.class_434;
import net.minecraft.class_435;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public class DashboardWarmup {
   private static final long BUDGET = 20000000L;
   private static final int DELAY = 40;
   private static final int EVERY = 5;
   private static int ticks;
   private static boolean done;

   public static void reset() {
      ticks = 0;
      done = false;
   }

   public static boolean shouldKeepLoading(class_310 mc) {
      return !done && mc.field_1687 != null && mc.field_1724 != null && mc.method_1560() != null;
   }

   public static void tick(class_310 mc) {
      if (!done && mc.field_1687 != null && mc.field_1724 != null && mc.method_1560() != null) {
         if (isLoading(mc.field_1755)) {
            long deadline = System.nanoTime() + 20000000L;

            do {
               done = !buildStep();
            } while (!done && System.nanoTime() < deadline);
         } else if (mc.field_1755 == null && !mc.method_1493()) {
            ticks++;
            if (ticks >= 40 && (ticks - 40) % 5 == 0) {
               done = !buildStep();
            }
         }
      }
   }

   private static boolean buildStep() {
      return BBSModClient.getUnfinishedDashboard().buildNextStep();
   }

   private static boolean isLoading(class_437 screen) {
      return screen instanceof class_434 || screen instanceof class_3928 || screen instanceof class_435;
   }
}
