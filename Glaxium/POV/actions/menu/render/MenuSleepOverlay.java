package Glaxium.POV.actions.menu.render;

public final class MenuSleepOverlay {
   public static final int RGB = 1052704;
   public static final float MAX_ALPHA = 220.0F;

   private MenuSleepOverlay() {
   }

   public static float progress(int var0) {
      if (var0 <= 0) {
         return 0.0F;
      } else {
         float var1 = (float)var0;
         float var2 = var1 / 100.0F;
         if (var2 > 1.0F) {
            var2 = 1.0F - (var1 - 100.0F) / 10.0F;
         }

         return Math.max(0.0F, Math.min(1.0F, var2));
      }
   }

   public static int color(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      int var2 = (int)(220.0F * var1);
      return var2 << 24 | 1052704;
   }
}
