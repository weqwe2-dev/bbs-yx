package mchorse.bbs_mod.ui.film.controller;

import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.joml.Matrices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_239.class_240;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ActorCamera {
   private static final float DISTANCE = 5.0F;
   private static final float WALL_MARGIN = 0.1F;

   public static void firstPerson(Camera camera, IEntity actor, float transition) {
      Vector3d position = eyePosition(actor, transition);
      Vector3f rotation = lookRotation(actor, transition);
      camera.position.set(position);
      camera.rotation.set(rotation.x, rotation.y + (float) Math.PI, 0.0F);
   }

   public static void thirdPerson(Camera camera, IEntity actor, float transition, boolean back) {
      Vector3d position = eyePosition(actor, transition);
      Vector3f rotation = lookRotation(actor, transition);
      Vector3f rotate = Matrices.rotation(rotation.x * (float)(back ? 1 : -1), (back ? 0.0F : (float) Math.PI) - rotation.y);
      class_1937 world = class_310.method_1551().field_1687;
      float distance = 5.0F;
      class_239 result = RayTracing.rayTraceEntity(world, RayTracing.fromVector3d(position), RayTracing.fromVector3f(rotate), (double)distance);
      if (result.method_17783() == class_240.field_1332) {
         distance = (float)position.distance(result.method_17784().field_1352, result.method_17784().field_1351, result.method_17784().field_1350) - 0.1F;
      }

      rotate.mul(distance);
      position.add(rotate);
      camera.position.set(position);
      camera.rotation.set(rotation.x * (float)(back ? -1 : 1), rotation.y + (back ? 0.0F : (float) Math.PI), 0.0F);
   }

   private static Vector3d eyePosition(IEntity actor, float transition) {
      Vector3d position = new Vector3d(actor.getPrevX(), actor.getPrevY(), actor.getPrevZ());
      position.lerp(new Vector3d(actor.getX(), actor.getY(), actor.getZ()), (double)transition);
      position.y = position.y + actor.getEyeHeight();
      return position;
   }

   private static Vector3f lookRotation(IEntity actor, float transition) {
      Vector3f rotation = new Vector3f(actor.getPrevPitch(), actor.getPrevHeadYaw(), 0.0F);
      rotation.lerp(new Vector3f(actor.getPitch(), actor.getHeadYaw(), 0.0F), transition);
      rotation.x = MathUtils.toRad(rotation.x);
      rotation.y = MathUtils.toRad(rotation.y);
      return rotation;
   }
}
