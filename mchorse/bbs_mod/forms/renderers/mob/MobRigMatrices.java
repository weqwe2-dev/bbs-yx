package mchorse.bbs_mod.forms.renderers.mob;

import java.util.IdentityHashMap;
import java.util.Map;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.mixin.client.LivingEntityRendererInvoker;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_630;
import net.minecraft.class_922;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class MobRigMatrices {
   public static void put(MatrixCache cache, Matrix4f baseInverse, String bone, class_630 part, Matrix4f parent) {
      Matrix4f origin = new Matrix4f(baseInverse).mul(parent);
      origin.translate(part.field_3657 / 16.0F, part.field_3656 / 16.0F, part.field_3655 / 16.0F);
      Matrix4f matrix = new Matrix4f(origin);
      if (part.field_3654 != 0.0F || part.field_3675 != 0.0F || part.field_3674 != 0.0F) {
         matrix.rotate(new Quaternionf().rotationZYX(part.field_3674, part.field_3675, part.field_3654));
      }

      if (part.field_37938 != 1.0F || part.field_37939 != 1.0F || part.field_37940 != 1.0F) {
         matrix.scale(part.field_37938, part.field_37939, part.field_37940);
      }

      matrix.scale(-1.0F, -1.0F, 1.0F);
      origin.scale(-1.0F, -1.0F, 1.0F);
      cache.put(bone, matrix, origin);
   }

   public static void evaluate(class_1297 entity, MobRig rig, Pose pose, Pose poseOverlay, float transition, MatrixCache cache) {
      class_922 renderer = VanillaPose.renderer(entity);
      if (rig != null && renderer != null) {
         class_1309 living = (class_1309)entity;
         LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker)renderer;
         Map<class_630, Transform> saved = new IdentityHashMap<>();
         float bodyYaw = class_3532.method_17821(transition, living.field_6220, living.field_6283);
         float animationProgress = invoker.bbs$getAnimationCounter(living, transition);

         try {
            VanillaPose.animate(renderer, living, transition);
            MobPoseApplier.apply(rig, MobPoseApplier.merge(pose, poseOverlay), saved);
            class_4587 stack = new class_4587();
            float entityScale = living.method_55693();
            stack.method_22905(entityScale, entityScale, entityScale);
            invoker.bbs$setupTransforms(living, stack, animationProgress, bodyYaw, transition, entityScale);
            stack.method_22905(-1.0F, -1.0F, 1.0F);
            invoker.bbs$scale(living, stack, transition);
            stack.method_46416(0.0F, -1.501F, 0.0F);
            Matrix4f baseInverse = new Matrix4f();

            for (String root : rig.getRootGroupKeys()) {
               walk(cache, baseInverse, rig, stack, rig.part(root));
            }
         } finally {
            MobPoseApplier.restore(saved);
         }
      }
   }

   private static void walk(MatrixCache cache, Matrix4f baseInverse, MobRig rig, class_4587 stack, class_630 part) {
      if (part != null && part.field_3665) {
         Map<String, class_630> children = IBBSModelPart.of(part).bbs$children();
         if (!part.method_32087() || !children.isEmpty()) {
            String bone = rig.name(part);
            if (bone != null) {
               put(cache, baseInverse, bone, part, stack.method_23760().method_23761());
            }

            stack.method_22903();
            part.method_22703(stack);

            for (class_630 child : children.values()) {
               walk(cache, baseInverse, rig, stack, child);
            }

            stack.method_22909();
         }
      }
   }
}
