package Glaxium.POV.render;

import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_638;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4587.class_4665;

public final class PovBlockOutlineRenderer {
   private static final double FIRST_PERSON_REACH = 4.5;
   private static final double THIRD_PERSON_REACH = 8.5;

   private PovBlockOutlineRenderer() {
   }

   public static void init() {
      WorldRenderEvents.AFTER_ENTITIES.register(PovBlockOutlineRenderer::render);
   }

   private static void render(WorldRenderContext var0) {
      float var3 = var0.tickCounter() != null ? var0.tickCounter().method_60637(false) : 0.0F;
      if (shouldRenderOutline(var3)) {
         class_4184 var5 = var0.camera();
         class_638 var6 = var0.world();
         class_310 var7 = class_310.method_1551();
         if (var5 != null && var6 != null && var7 != null) {
            class_243 var8 = var5.method_19326();
            class_243 var9 = class_243.method_1030(var5.method_19329(), var5.method_19330());
            double var10 = 5.0;
            Object var12 = var7.field_1719 != null ? var7.field_1719 : var7.field_1724;
            class_3965 var13 = var6.method_17742(
               new class_3959(var8, var8.method_1019(var9.method_1021(var10)), class_3960.field_17559, class_242.field_1348, (class_1297)var12)
            );
            class_2338 var1;
            class_2680 var2;
            if (var13 != null
               && var13.method_17783() == class_240.field_1332
               && !(var2 = var6.method_8320(var1 = var13.method_17777())).method_26215()
               && var6.method_8621().method_11952(var1)) {
               class_4587 var14 = var0.matrixStack();
               class_4588 var15 = var0.consumers().getBuffer(class_1921.method_23594());
               class_265 var16 = var2.method_26172(var6, var1, class_3726.method_16195((class_1297)var12));
               drawUnifiedShapeOutline(
                  var14,
                  var15,
                  var16,
                  (double)var1.method_10263() - var8.field_1352,
                  (double)var1.method_10264() - var8.field_1351,
                  (double)var1.method_10260() - var8.field_1350,
                  0.0F,
                  0.0F,
                  0.0F,
                  0.4F
               );
            }
         }
      }
   }

   private static void drawUnifiedShapeOutline(
      class_4587 var0, class_4588 var1, class_265 var2, double var3, double var5, double var7, float var9, float var10, float var11, float var12
   ) {
      class_4665 var13 = var0.method_23760();
      var2.method_1104(
         (var12x, var14, var16, var18, var20, var22) -> {
            float var24 = (float)(var18 - var12x);
            float var25 = (float)(var20 - var14);
            float var26 = (float)(var22 - var16);
            float var27 = class_3532.method_15355(var24 * var24 + var25 * var25 + var26 * var26);
            float var28;
            float var29;
            float var30;
            var1.method_22918(var13.method_23761(), (float)(var12x + var3), (float)(var14 + var5), (float)(var16 + var7))
               .method_22915(var9, var10, var11, var12)
               .method_60831(var13, var28 = var24 / var27, var29 = var25 / var27, var30 = var26 / var27);
            var1.method_22918(var13.method_23761(), (float)(var18 + var3), (float)(var20 + var5), (float)(var22 + var7))
               .method_22915(var9, var10, var11, var12)
               .method_60831(var13, var28, var29, var30);
         }
      );
   }

   private static boolean shouldRenderOutline(float var0) {
      UIFilmPanel var2 = PovReplaySettings.getFilmPanel();
      if (var2 != null && var2.getController() != null) {
         int var4 = var2.getController().getPovMode();
         if (var4 == 6) {
            return true;
         }

         Film var5 = var2.getData();
         PovCameraClip var6 = PovCameraClips.resolve(
            var5, var2.getRunner() != null && var2.getRunner().isRunning() ? (float)var2.getRunner().ticks + var0 : (float)var2.getCursor()
         );
         if (var6 != null && var6.headLook.get() && var6.blockOutline.get()) {
            return true;
         }
      }

      PovPlaybackContext.Frame var1;
      if ((var1 = PovPlaybackContext.getActive(var0)) != null) {
         return var1.clip() == null ? true : var1.clip().headLook.get() && var1.clip().blockOutline.get();
      } else {
         return false;
      }
   }
}
