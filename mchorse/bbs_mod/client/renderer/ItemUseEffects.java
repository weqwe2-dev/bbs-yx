package mchorse.bbs_mod.client.renderer;

import java.util.Map;
import java.util.WeakHashMap;
import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayItemUse;
import mchorse.bbs_mod.forms.entities.IEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1839;
import net.minecraft.class_1937;
import net.minecraft.class_2392;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_5819;
import net.minecraft.class_638;
import net.minecraft.class_9334;

@Environment(EnvType.CLIENT)
public class ItemUseEffects {
   private static final Map<IEntity, int[]> LAST = new WeakHashMap<>();

   public static void tick(Replay replay, IEntity entity, int tick) {
      emit(replay, entity, tick, true);
      emit(replay, entity, tick, false);
   }

   public static void clear() {
      LAST.clear();
   }

   private static void emit(Replay replay, IEntity entity, int tick, boolean mainHand) {
      int[] last = LAST.computeIfAbsent(entity, e -> new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE});
      int index = mainHand ? 0 : 1;
      int previous = last[index];
      last[index] = tick;
      if (tick == previous + 1) {
         class_1309 user = ItemUsePose.livingOf(entity);
         ItemUsePose.Use use = ReplayItemUse.compute(replay, (float)tick, mainHand, user);
         if (use == null) {
            ItemUsePose.Use before = ReplayItemUse.compute(replay, (float)(tick - 1), mainHand, user);
            if (before != null && before.action() == class_1839.field_8950) {
               spawn(entity, before.stack(), class_1839.field_8950, 16);
               burp(entity, before.stack());
            }
         } else if (use.action() == class_1839.field_8950 || use.action() == class_1839.field_8946) {
            int max = Math.round(use.window());
            int left = Math.round(use.window() - use.elapsed());
            boolean due = max - left > (int)((float)max * 0.21875F);
            if (due && left % 4 == 0) {
               spawn(entity, use.stack(), use.action(), 5);
            }
         }
      }
   }

   private static void spawn(IEntity entity, class_1799 stack, class_1839 action, int count) {
      class_1937 world = entity.getWorld();
      if (world != null && !stack.method_7960()) {
         class_5819 random = world.field_9229;
         double x = entity.getX();
         double y = entity.getY() + entity.getEyeHeight();
         double z = entity.getZ();
         if (action == class_1839.field_8946) {
            playSound(world, x, y, z, stack.method_21832(), 0.5F, random.method_43057() * 0.1F + 0.9F);
         } else {
            float pitch = -entity.getPitch() * (float) (Math.PI / 180.0);
            float yaw = -entity.getYaw() * (float) (Math.PI / 180.0);

            for (int i = 0; i < count; i++) {
               class_243 velocity = new class_243(((double)random.method_43057() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                  .method_1037(pitch)
                  .method_1024(yaw);
               class_243 position = new class_243(((double)random.method_43057() - 0.5) * 0.3, (double)(-random.method_43057()) * 0.6 - 0.3, 0.6)
                  .method_1037(pitch)
                  .method_1024(yaw)
                  .method_1031(x, y, z);
               world.method_8406(
                  new class_2392(class_2398.field_11218, stack),
                  position.field_1352,
                  position.field_1351,
                  position.field_1350,
                  velocity.field_1352,
                  velocity.field_1351 + 0.05,
                  velocity.field_1350
               );
            }

            playSound(
               world, x, y, z, stack.method_21833(), 0.5F + 0.5F * (float)random.method_43048(2), (random.method_43057() - random.method_43057()) * 0.2F + 1.0F
            );
         }
      }
   }

   private static void playSound(class_1937 world, double x, double y, double z, class_3414 sound, float volume, float pitch) {
      if (sound != null && world instanceof class_638 clientWorld) {
         clientWorld.method_8486(x, y, z, sound, class_3419.field_15248, volume, pitch, false);
      }
   }

   private static void burp(IEntity entity, class_1799 stack) {
      class_1937 world = entity.getWorld();
      if (world != null && stack.method_57824(class_9334.field_50075) != null) {
         playSound(world, entity.getX(), entity.getY(), entity.getZ(), class_3417.field_19149, 0.5F, world.field_9229.method_43057() * 0.1F + 0.9F);
      }
   }
}
