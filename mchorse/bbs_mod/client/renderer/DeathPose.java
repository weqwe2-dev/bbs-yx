package mchorse.bbs_mod.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

@Environment(EnvType.CLIENT)
public class DeathPose {
   public static float angle(int deathTime, float tickDelta) {
      if (deathTime <= 0) {
         return 0.0F;
      } else {
         float progress = ((float)deathTime + tickDelta - 1.0F) / 20.0F * 1.6F;
         return Math.min(class_3532.method_15355(progress), 1.0F) * 90.0F;
      }
   }

   public static void apply(class_4587 matrices, int deathTime, float tickDelta) {
      float angle = angle(deathTime, tickDelta);
      if (angle != 0.0F) {
         matrices.method_22907(class_7833.field_40718.rotationDegrees(angle));
      }
   }
}
