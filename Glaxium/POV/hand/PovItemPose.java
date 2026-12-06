package Glaxium.POV.hand;

import java.util.List;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1306;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public final class PovItemPose {
   public static final String MAIN_HAND = "Main Hand Item";
   public static final String OFF_HAND = "Off Hand Item";
   public static final List<String> BONES = List.of("Main Hand Item", "Off Hand Item");

   private PovItemPose() {
   }

   public static String bone(boolean var0, class_1306 var1) {
      return var0 == (var1 == class_1306.field_6182) ? "Main Hand Item" : "Off Hand Item";
   }

   public static PoseTransform transform(Pose var0, String var1) {
      PoseTransform var2 = var0 == null ? null : var0.transforms.get(var1);
      return var2 == null ? new PoseTransform() : var2;
   }

   public static void apply(class_4587 var0, PoseTransform var1) {
      var0.method_46416(-var1.translate.x / 16.0F, var1.translate.y / 16.0F, var1.translate.z / 16.0F);
      var0.method_22907(var1.createRotation());
      var0.method_22905(var1.scale.x, var1.scale.y, var1.scale.z);
   }

   public static Matrix4f createMatrix(Transform var0) {
      return new Matrix4f()
         .translate(-var0.translate.x / 16.0F, var0.translate.y / 16.0F, var0.translate.z / 16.0F)
         .rotate(var0.createRotation())
         .scale(var0.scale);
   }
}
