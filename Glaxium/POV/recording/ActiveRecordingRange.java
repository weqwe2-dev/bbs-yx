package Glaxium.POV.recording;

public final class ActiveRecordingRange {
   private static final ThreadLocal<int[]> RANGE = new ThreadLocal<>();

   private ActiveRecordingRange() {
   }

   public static void set(int var0, int var1) {
      if (var0 >= 0 && var1 >= var0) {
         RANGE.set(new int[]{var0, var1});
      } else {
         RANGE.remove();
      }
   }

   public static int[] get() {
      return RANGE.get();
   }

   public static boolean isActive() {
      return RANGE.get() != null;
   }

   public static void clear() {
      RANGE.remove();
   }
}
