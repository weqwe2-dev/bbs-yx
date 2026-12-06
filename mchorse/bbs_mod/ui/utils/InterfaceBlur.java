package mchorse.bbs_mod.ui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_276;
import net.minecraft.class_283;
import net.minecraft.class_284;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class InterfaceBlur {
   private static final String DOWN = "bbs_kawase_down";
   private static final String UP = "bbs_kawase_up";
   private static final int MAX_LEVELS = 5;
   private static final int MIN_SIZE = 16;
   private static final float[] OFFSETS = new float[]{0.5F, 1.0F, 1.5F, 2.0F, 2.5F, 3.0F};
   private static final float MAX_CLEAN_OFFSET = 1.5F;
   private static final float MIN_OFFSET = 0.25F;
   private static final float[][] SIGMA = new float[][]{
      {0.96F, 1.44F, 2.01F, 2.61F, 3.14F, 3.71F},
      {2.14F, 3.23F, 4.5F, 5.85F, 7.04F, 8.35F},
      {4.39F, 6.61F, 9.33F, 11.98F, 14.34F, 17.02F},
      {8.83F, 13.31F, 18.95F, 24.1F, 28.75F, 34.08F},
      {17.68F, 26.65F, 38.17F, 48.27F, 57.48F, 68.07F}
   };
   private static class_276[] chain;
   private static class_283[] down;
   private static class_283[] up;
   private static int levels;
   private static int width;
   private static int height;
   private static boolean broken;
   private static boolean applied;

   public static void beginFrame() {
      applied = false;
   }

   public static void apply() {
      if (!applied && !broken && BBSSettings.interfaceBlur.get()) {
         applied = true;
         render(BBSSettings.interfaceBlurRadius.get());
      }
   }

   public static void applyUnder() {
      apply();
      applied = false;
   }

   private static void render(int radius) {
      class_310 mc = class_310.method_1551();
      class_276 main = mc.method_1522();
      if ((chain == null || chain[0] != main || main.field_1482 != width || main.field_1481 != height) && !rebuild(mc, main)) {
         main.method_1235(true);
      } else {
         float target = (float)Math.sqrt((double)(radius * (radius + 1)) / 3.0);
         int n = pickLevels(target);
         float offset = pickOffset(n, target);
         int depthFunction = GL11.glGetInteger(2932);
         boolean depthTest = GL11.glIsEnabled(2929);
         boolean depthMask = GL11.glGetBoolean(2930);
         int mainFilter = main.field_1483;

         try {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableBlend();
            main.method_58226(9729);

            for (int i = 0; i < n; i++) {
               run(down[i], offset);
               if (i == 0) {
                  main.method_58226(mainFilter);
               }
            }

            for (int ix = n - 1; ix >= 0; ix--) {
               run(up[ix], offset);
            }
         } finally {
            if (main.field_1483 != mainFilter) {
               main.method_58226(mainFilter);
            }

            main.method_1235(true);
            RenderSystem.depthMask(depthMask);
            RenderSystem.depthFunc(depthFunction);
            if (depthTest) {
               RenderSystem.enableDepthTest();
            } else {
               RenderSystem.disableDepthTest();
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.activeTexture(33984);
         }
      }
   }

   private static void run(class_283 pass, float offset) {
      class_284 uniform = pass.method_1295().method_1271("Offset");
      if (uniform != null) {
         uniform.method_1251(offset);
      }

      pass.method_1293(0.0F);
   }

   private static int pickLevels(float target) {
      for (int n = 1; n < levels; n++) {
         if (sigma(n, 1.5F) >= target) {
            return n;
         }
      }

      return levels;
   }

   private static float pickOffset(int n, float target) {
      float[] row = SIGMA[n - 1];
      int last = OFFSETS.length - 1;
      int i = 0;

      while (i < last - 1 && row[i + 1] < target) {
         i++;
      }

      float t = (target - row[i]) / (row[i + 1] - row[i]);
      float offset = OFFSETS[i] + t * (OFFSETS[i + 1] - OFFSETS[i]);
      return Math.max(0.25F, Math.min(OFFSETS[last], offset));
   }

   private static float sigma(int n, float offset) {
      float[] row = SIGMA[n - 1];

      for (int i = 0; i < OFFSETS.length - 1; i++) {
         if (offset <= OFFSETS[i + 1]) {
            float t = (offset - OFFSETS[i]) / (OFFSETS[i + 1] - OFFSETS[i]);
            return row[i] + t * (row[i + 1] - row[i]);
         }
      }

      return row[row.length - 1];
   }

   private static boolean rebuild(class_310 mc, class_276 main) {
      close();

      try {
         int w = main.field_1482;
         int h = main.field_1481;

         int count;
         for (count = 0; count < 5 && w / 2 >= 16 && h / 2 >= 16; count++) {
            w /= 2;
            h /= 2;
         }

         if (count == 0) {
            return false;
         } else {
            chain = new class_276[count + 1];
            down = new class_283[count];
            up = new class_283[count];
            chain[0] = main;
            w = main.field_1482;
            h = main.field_1481;

            for (int i = 1; i <= count; i++) {
               w /= 2;
               h /= 2;
               class_276 target = new class_6367(w, h, false, class_310.field_1703);
               target.method_58226(9729);
               chain[i] = target;
            }

            for (int i = 0; i < count; i++) {
               down[i] = pass(mc, "bbs_kawase_down", chain[i], chain[i + 1]);
               up[i] = pass(mc, "bbs_kawase_up", chain[i + 1], chain[i]);
            }

            levels = count;
            width = main.field_1482;
            height = main.field_1481;
            return true;
         }
      } catch (Exception var7) {
         var7.printStackTrace();
         close();
         broken = true;
         return false;
      }
   }

   private static class_283 pass(class_310 mc, String program, class_276 input, class_276 output) throws Exception {
      class_283 pass = new class_283(mc.method_1478(), program, input, output, true);
      pass.method_1291(new Matrix4f().setOrtho(0.0F, (float)output.field_1482, 0.0F, (float)output.field_1481, 0.1F, 1000.0F));
      return pass;
   }

   private static void close() {
      if (down != null) {
         for (int i = 0; i < down.length; i++) {
            if (down[i] != null) {
               down[i].close();
            }

            if (up[i] != null) {
               up[i].close();
            }
         }
      }

      if (chain != null) {
         for (int i = 1; i < chain.length; i++) {
            if (chain[i] != null) {
               chain[i].method_1238();
            }
         }
      }

      chain = null;
      down = null;
      up = null;
      levels = 0;
   }
}
