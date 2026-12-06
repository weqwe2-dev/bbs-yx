package mchorse.bbs_mod.ui.utils;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.joml.Matrix4fc;

@Environment(EnvType.CLIENT)
public final class GizmoSize {
   private static final float PIXELS_PER_UNIT = 80.0F;

   private GizmoSize() {
   }

   public static float getScale(Matrix4fc modelView, Matrix4fc projection, float viewportHeight) {
      if (BBSSettings.gizmoKeepScreenSize != null && !BBSSettings.gizmoKeepScreenSize.get()) {
         return 1.0F;
      } else {
         if (!(viewportHeight > 0.0F) || !Float.isFinite(viewportHeight)) {
            viewportHeight = (float)class_310.method_1551().method_22683().method_4506() / BBSModClient.getGUIScale();
         }

         return projectedScale(modelView, projection, viewportHeight, 80.0F);
      }
   }

   public static float projectedScale(Matrix4fc modelView, Matrix4fc projection, float viewportHeight, float pixels) {
      float x = modelView.m30();
      float y = modelView.m31();
      float z = modelView.m32();
      float clipY = projection.m01() * x + projection.m11() * y + projection.m21() * z + projection.m31();
      float clipW = projection.m03() * x + projection.m13() * y + projection.m23() * z + projection.m33();
      float derivative = Math.abs(projection.m11() * clipW - clipY * projection.m13());
      float scale = 2.0F * pixels * clipW * clipW / (viewportHeight * derivative);
      return Float.isFinite(scale) ? Math.max(scale, 1.0E-4F) : 1.0E-4F;
   }
}
