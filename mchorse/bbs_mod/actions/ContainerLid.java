package mchorse.bbs_mod.actions;

import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2611;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public class ContainerLid {
   private static final int VIEWER_COUNT = 1;

   public static boolean isLidded(class_1937 world, class_2338 pos) {
      class_2586 entity = world.method_8321(pos);
      return entity instanceof class_2595 || entity instanceof class_2611;
   }

   public static void setOpen(class_1937 world, class_2338 pos, boolean open) {
      class_2586 entity = world.method_8321(pos);
      if (entity instanceof class_2595) {
         class_2680 state = world.method_8320(pos);
         setChestHalfOpen(world, pos, state, open);
         if (chestType(state) != class_2745.field_12569) {
            class_2338 other = pos.method_10093(class_2281.method_9758(state));
            class_2680 otherState = world.method_8320(other);
            if (otherState.method_27852(state.method_26204())) {
               setChestHalfOpen(world, other, otherState, open);
            }
         }
      } else if (entity instanceof class_2611) {
         class_2680 state = world.method_8320(pos);
         world.method_8427(pos, state.method_26204(), 1, open ? 1 : 0);
         playSound(
            world,
            (double)pos.method_10263() + 0.5,
            (double)pos.method_10264() + 0.5,
            (double)pos.method_10260() + 0.5,
            open ? class_3417.field_14952 : class_3417.field_15206
         );
      }
   }

   private static void setChestHalfOpen(class_1937 world, class_2338 pos, class_2680 state, boolean open) {
      world.method_8427(pos, state.method_26204(), 1, open ? 1 : 0);
      playChestSound(world, pos, state, open ? class_3417.field_14982 : class_3417.field_14823);
   }

   private static void playChestSound(class_1937 world, class_2338 pos, class_2680 state, class_3414 sound) {
      class_2745 type = chestType(state);
      if (type != class_2745.field_12574) {
         double x = (double)pos.method_10263() + 0.5;
         double y = (double)pos.method_10264() + 0.5;
         double z = (double)pos.method_10260() + 0.5;
         if (type == class_2745.field_12571) {
            class_2350 direction = class_2281.method_9758(state);
            x += (double)direction.method_10148() * 0.5;
            z += (double)direction.method_10165() * 0.5;
         }

         playSound(world, x, y, z, sound);
      }
   }

   private static void playSound(class_1937 world, double x, double y, double z, class_3414 sound) {
      world.method_43128(null, x, y, z, sound, class_3419.field_15245, 0.5F, world.method_8409().method_43057() * 0.1F + 0.9F);
   }

   private static class_2745 chestType(class_2680 state) {
      return state.method_28498(class_2281.field_10770) ? (class_2745)state.method_11654(class_2281.field_10770) : class_2745.field_12569;
   }
}
