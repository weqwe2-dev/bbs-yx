package mchorse.bbs_mod.cubic.model.bobj;

import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.cubic.CubicModelAnimator;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.animation.AnimationPart;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3d;

@Environment(EnvType.CLIENT)
public class BOBJModelAnimator {
   private static Vector3d p = new Vector3d();
   private static Vector3d s = new Vector3d();
   private static Vector3d r = new Vector3d();

   public static void animate(BOBJModel model, Animation animation, float frame, float blend, boolean skipInitial) {
      for (BOBJBone orderedBone : model.getArmature().orderedBones) {
         animateGroup(orderedBone, animation, frame, blend, skipInitial);
      }
   }

   public static void postAnimate(BOBJModel model, Animation animation, float frame) {
      for (BOBJBone orderedBone : model.getArmature().orderedBones) {
         AnimationPart part = animation.parts.get(orderedBone.name);
         if (part != null) {
            Vector3d position = CubicModelAnimator.interpolateList(p, part.x, part.y, part.z, frame, 0.0);
            Vector3d scale = CubicModelAnimator.interpolateList(s, part.sx, part.sy, part.sz, frame, 1.0);
            Vector3d rotation = CubicModelAnimator.interpolateList(r, part.rx, part.ry, part.rz, frame, 0.0);
            scale.sub(1.0, 1.0, 1.0);
            Transform current = orderedBone.transform;
            current.translate.x = current.translate.x + (float)position.x;
            current.translate.y = current.translate.y + (float)position.y;
            current.translate.z = current.translate.z + (float)position.z;
            current.scale.x = current.scale.x + (float)scale.x;
            current.scale.y = current.scale.y + (float)scale.y;
            current.scale.z = current.scale.z + (float)scale.z;
            current.rotate.x = current.rotate.x + (float)rotation.x;
            current.rotate.y = current.rotate.y + (float)rotation.y;
            current.rotate.z = current.rotate.z + (float)rotation.z;
            orderedBone.composeOrient(Matrices.toQuaternionZYXRadians((float)rotation.x, (float)rotation.y, (float)rotation.z));
         }
      }
   }

   private static void animateGroup(BOBJBone group, Animation animation, float frame, float blend, boolean skipInitial) {
      boolean applied = false;
      AnimationPart part = animation.parts.get(group.name);
      if (part != null) {
         applyGroupAnimation(group, part, frame, blend);
         applied = true;
      }

      if (!applied && !skipInitial) {
         Transform initial = Transform.DEFAULT;
         Transform current = group.transform;
         current.translate.lerp(initial.translate, blend);
         current.scale.lerp(initial.scale, blend);
         current.rotate.lerp(initial.rotate, blend);
      }
   }

   private static void applyGroupAnimation(BOBJBone group, AnimationPart animation, float frame, float blend) {
      Vector3d position = CubicModelAnimator.interpolateList(p, animation.x, animation.y, animation.z, frame, 0.0);
      Vector3d scale = CubicModelAnimator.interpolateList(s, animation.sx, animation.sy, animation.sz, frame, 1.0);
      Vector3d rotation = CubicModelAnimator.interpolateList(r, animation.rx, animation.ry, animation.rz, frame, 0.0);
      scale.sub(1.0, 1.0, 1.0);
      Transform initial = Transform.DEFAULT;
      Transform current = group.transform;
      current.translate.x = Lerps.lerp(current.translate.x, (float)position.x + initial.translate.x, blend);
      current.translate.y = Lerps.lerp(current.translate.y, (float)position.y + initial.translate.y, blend);
      current.translate.z = Lerps.lerp(current.translate.z, (float)position.z + initial.translate.z, blend);
      current.scale.x = Lerps.lerp(current.scale.x, (float)scale.x + initial.scale.x, blend);
      current.scale.y = Lerps.lerp(current.scale.y, (float)scale.y + initial.scale.y, blend);
      current.scale.z = Lerps.lerp(current.scale.z, (float)scale.z + initial.scale.z, blend);
      current.rotate.x = Lerps.lerp(current.rotate.x, (float)rotation.x + initial.rotate.x, blend);
      current.rotate.y = Lerps.lerp(current.rotate.y, (float)rotation.y + initial.rotate.y, blend);
      current.rotate.z = Lerps.lerp(current.rotate.z, (float)rotation.z + initial.rotate.z, blend);
   }
}
