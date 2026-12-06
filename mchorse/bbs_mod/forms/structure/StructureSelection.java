package mchorse.bbs_mod.forms.structure;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class StructureSelection {
   private static class_2338 a;
   private static class_2338 b;

   @Nullable
   public static class_2338 getA() {
      return a;
   }

   @Nullable
   public static class_2338 getB() {
      return b;
   }

   public static boolean isReady() {
      return a != null && b != null;
   }

   public static boolean isEmpty() {
      return a == null && b == null;
   }

   public static void setA(class_2338 pos) {
      a = pos;
   }

   public static void setB(class_2338 pos) {
      b = pos;
   }

   public static void clear() {
      a = null;
      b = null;
   }

   @Nullable
   public static class_2338 getMin() {
      return !isReady()
         ? null
         : new class_2338(
            Math.min(a.method_10263(), b.method_10263()), Math.min(a.method_10264(), b.method_10264()), Math.min(a.method_10260(), b.method_10260())
         );
   }

   @Nullable
   public static class_2338 getMax() {
      return !isReady()
         ? null
         : new class_2338(
            Math.max(a.method_10263(), b.method_10263()), Math.max(a.method_10264(), b.method_10264()), Math.max(a.method_10260(), b.method_10260())
         );
   }

   @Nullable
   public static class_2382 getSize() {
      class_2338 min = getMin();
      return min == null ? null : getMax().method_10059(min).method_10069(1, 1, 1);
   }

   public static long getVolume() {
      class_2382 size = getSize();
      return size == null ? 0L : (long)size.method_10263() * (long)size.method_10264() * (long)size.method_10260();
   }

   @Nullable
   public static class_238 getBox() {
      class_2338 min = getMin();
      if (min == null) {
         return null;
      } else {
         class_2338 max = getMax();
         return new class_238(
            (double)min.method_10263(),
            (double)min.method_10264(),
            (double)min.method_10260(),
            (double)(max.method_10263() + 1),
            (double)(max.method_10264() + 1),
            (double)(max.method_10260() + 1)
         );
      }
   }

   public static boolean push(class_2350 face, int amount) {
      if (isReady() && amount != 0) {
         class_2351 axis = face.method_10166();
         boolean positive = face.method_10171() == class_2352.field_11056;
         int av = a.method_30558(axis);
         int bv = b.method_30558(axis);
         boolean moveA = positive ? av > bv : av < bv;
         int corner = moveA ? av : bv;
         int other = moveA ? bv : av;
         int moved = corner + (positive ? amount : -amount);
         if (positive ? moved < other : moved > other) {
            moved = other;
         }

         if (moved == corner) {
            return false;
         } else {
            if (moveA) {
               a = withAxis(a, axis, moved);
            } else {
               b = withAxis(b, axis, moved);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean move(class_2350 face, int amount) {
      if (isReady() && amount != 0) {
         a = a.method_10079(face, amount);
         b = b.method_10079(face, amount);
         return true;
      } else {
         return false;
      }
   }

   private static class_2338 withAxis(class_2338 pos, class_2351 axis, int value) {
      return switch (axis) {
         case field_11048 -> new class_2338(value, pos.method_10264(), pos.method_10260());
         case field_11052 -> new class_2338(pos.method_10263(), value, pos.method_10260());
         case field_11051 -> new class_2338(pos.method_10263(), pos.method_10264(), value);
         default -> throw new MatchException(null, null);
      };
   }
}
