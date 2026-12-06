package mchorse.bbs_mod.cubic.physics;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.data.types.MapType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ModelPhysicsIO {
   private static final String KEY_BONES = "bones";
   private static final String KEY_END = "end";
   private static final String KEY_TARGET_BONE = "target_bone";
   private static final String KEY_GRAVITY = "gravity";
   private static final String KEY_DAMPING = "damping";
   private static final String KEY_STIFFNESS = "stiffness";
   private static final String KEY_ITERATIONS = "iterations";
   private static final String KEY_RELATIVE_GRAVITY = "relative_gravity";
   private static final String KEY_RELATIVE_GRAVITY_ROTATE_X = "relative_gravity_rotate_x";
   private static final String KEY_RELATIVE_GRAVITY_ROTATE_Y = "relative_gravity_rotate_y";
   private static final String KEY_RELATIVE_GRAVITY_ROTATE_Z = "relative_gravity_rotate_z";
   private static final String KEY_COLLISIONS = "collisions";
   private static final String KEY_RADIUS = "radius";
   private static final String KEY_WEIGHT = "weight";
   private static final String KEY_WIND = "wind";
   private static final String KEY_WIND_STRENGTH = "strength";
   private static final String KEY_WIND_X = "x";
   private static final String KEY_WIND_Y = "y";
   private static final String KEY_WIND_Z = "z";
   private static final String KEY_WIND_TURBULENCE = "turbulence";
   private static final String KEY_WIND_TURBULENCE_SPEED = "turbulence_speed";
   private static final String KEY_WIND_TURBULENCE_SCALE = "turbulence_scale";
   private static final String KEY_WIND_LOCAL = "local";
   private static final float DEFAULT_GRAVITY = 1.0F;
   private static final float DEFAULT_DAMPING = 0.15F;
   private static final float DEFAULT_STIFFNESS = 0.0F;
   private static final int DEFAULT_ITERATIONS = 4;
   private static final boolean DEFAULT_RELATIVE_GRAVITY = false;
   private static final float DEFAULT_RELATIVE_GRAVITY_ROTATE_X = 0.0F;
   private static final float DEFAULT_RELATIVE_GRAVITY_ROTATE_Y = 0.0F;
   private static final float DEFAULT_RELATIVE_GRAVITY_ROTATE_Z = 0.0F;
   private static final boolean DEFAULT_COLLISIONS = false;
   private static final float DEFAULT_RADIUS = 0.1F;
   private static final float DEFAULT_WEIGHT = 1.0F;
   private static final float DEFAULT_WIND_STRENGTH = ModelPhysicsConfig.Wind.NONE.strength();
   private static final float DEFAULT_WIND_X = ModelPhysicsConfig.Wind.NONE.x();
   private static final float DEFAULT_WIND_Y = ModelPhysicsConfig.Wind.NONE.y();
   private static final float DEFAULT_WIND_Z = ModelPhysicsConfig.Wind.NONE.z();
   private static final float DEFAULT_WIND_TURBULENCE = ModelPhysicsConfig.Wind.NONE.turbulence();
   private static final float DEFAULT_WIND_TURBULENCE_SPEED = ModelPhysicsConfig.Wind.NONE.turbulenceSpeed();
   private static final float DEFAULT_WIND_TURBULENCE_SCALE = ModelPhysicsConfig.Wind.NONE.turbulenceScale();
   private static final boolean DEFAULT_WIND_LOCAL = ModelPhysicsConfig.Wind.NONE.local();

   private ModelPhysicsIO() {
   }

   public static ModelPhysicsConfig fromData(MapType map) {
      if (map != null && map.has("bones", 0)) {
         MapType bones = map.getMap("bones");
         Map<String, ModelPhysicsConfig.Bone> out = new HashMap<>();

         for (String root : bones.keys()) {
            if (bones.has(root, 0)) {
               MapType entry = bones.getMap(root);
               String end = entry.getString("end");
               String targetBone = entry.getString("target_bone", "");
               if (root != null && !root.isEmpty() && end != null && !end.isEmpty()) {
                  float gravity = entry.getFloat("gravity", 1.0F);
                  float damping = entry.getFloat("damping", 0.15F);
                  float stiffness = entry.getFloat("stiffness", 0.0F);
                  int iterations = entry.getInt("iterations", 4);
                  boolean relativeGravity = entry.getBool("relative_gravity", false);
                  float relativeGravityRotateX = entry.getFloat("relative_gravity_rotate_x", 0.0F);
                  float relativeGravityRotateY = entry.getFloat("relative_gravity_rotate_y", 0.0F);
                  float relativeGravityRotateZ = entry.getFloat("relative_gravity_rotate_z", 0.0F);
                  boolean collisions = entry.getBool("collisions", false);
                  float radius = entry.getFloat("radius", 0.1F);
                  float weight = entry.getFloat("weight", 1.0F);
                  out.put(
                     root,
                     new ModelPhysicsConfig.Bone(
                        end,
                        targetBone,
                        gravity,
                        damping,
                        stiffness,
                        iterations,
                        relativeGravity,
                        relativeGravityRotateX,
                        relativeGravityRotateY,
                        relativeGravityRotateZ,
                        collisions,
                        radius,
                        weight
                     )
                  );
               }
            }
         }

         ModelPhysicsConfig.Wind wind = readWind(map);
         return out.isEmpty() && wind.isDefault() ? null : new ModelPhysicsConfig(out, wind);
      } else {
         return null;
      }
   }

   private static ModelPhysicsConfig.Wind readWind(MapType map) {
      if (!map.has("wind", 0)) {
         return ModelPhysicsConfig.Wind.NONE;
      } else {
         MapType wind = map.getMap("wind");
         float strength = wind.getFloat("strength", DEFAULT_WIND_STRENGTH);
         float x = wind.getFloat("x", DEFAULT_WIND_X);
         float y = wind.getFloat("y", DEFAULT_WIND_Y);
         float z = wind.getFloat("z", DEFAULT_WIND_Z);
         float turbulence = wind.getFloat("turbulence", DEFAULT_WIND_TURBULENCE);
         float turbulenceSpeed = wind.getFloat("turbulence_speed", DEFAULT_WIND_TURBULENCE_SPEED);
         float turbulenceScale = wind.getFloat("turbulence_scale", DEFAULT_WIND_TURBULENCE_SCALE);
         boolean local = wind.getBool("local", DEFAULT_WIND_LOCAL);
         return new ModelPhysicsConfig.Wind(strength, x, y, z, turbulence, turbulenceSpeed, turbulenceScale, local);
      }
   }

   public static MapType toData(ModelPhysicsConfig config) {
      MapType root = new MapType();
      MapType bones = new MapType();
      if (config != null && config.bones() != null) {
         for (Entry<String, ModelPhysicsConfig.Bone> entry : config.bones().entrySet()) {
            String rootId = entry.getKey();
            ModelPhysicsConfig.Bone bone = entry.getValue();
            if (rootId != null && !rootId.isEmpty() && bone != null && bone.end() != null && !bone.end().isEmpty()) {
               MapType map = new MapType();
               map.putString("end", bone.end());
               if (bone.targetBone() != null && !bone.targetBone().isEmpty()) {
                  map.putString("target_bone", bone.targetBone());
               }

               map.putFloat("gravity", bone.gravity());
               map.putFloat("damping", bone.damping());
               if (bone.stiffness() != 0.0F) {
                  map.putFloat("stiffness", bone.stiffness());
               }

               map.putInt("iterations", bone.iterations());
               if (bone.relativeGravity()) {
                  map.putBool("relative_gravity", true);
               }

               if (bone.relativeGravityRotateX() != 0.0F) {
                  map.putFloat("relative_gravity_rotate_x", bone.relativeGravityRotateX());
               }

               if (bone.relativeGravityRotateY() != 0.0F) {
                  map.putFloat("relative_gravity_rotate_y", bone.relativeGravityRotateY());
               }

               if (bone.relativeGravityRotateZ() != 0.0F) {
                  map.putFloat("relative_gravity_rotate_z", bone.relativeGravityRotateZ());
               }

               if (bone.collisions()) {
                  map.putBool("collisions", true);
               }

               if (bone.radius() != 0.1F) {
                  map.putFloat("radius", bone.radius());
               }

               if (bone.weight() != 1.0F) {
                  map.putFloat("weight", bone.weight());
               }

               bones.put(rootId, map);
            }
         }
      }

      root.put("bones", bones);
      writeWind(root, config == null ? null : config.wind());
      return root;
   }

   private static void writeWind(MapType root, ModelPhysicsConfig.Wind wind) {
      if (wind != null && !wind.isDefault()) {
         MapType windMap = new MapType();
         if (wind.strength() != DEFAULT_WIND_STRENGTH) {
            windMap.putFloat("strength", wind.strength());
         }

         if (wind.x() != DEFAULT_WIND_X) {
            windMap.putFloat("x", wind.x());
         }

         if (wind.y() != DEFAULT_WIND_Y) {
            windMap.putFloat("y", wind.y());
         }

         if (wind.z() != DEFAULT_WIND_Z) {
            windMap.putFloat("z", wind.z());
         }

         if (wind.turbulence() != DEFAULT_WIND_TURBULENCE) {
            windMap.putFloat("turbulence", wind.turbulence());
         }

         if (wind.turbulenceSpeed() != DEFAULT_WIND_TURBULENCE_SPEED) {
            windMap.putFloat("turbulence_speed", wind.turbulenceSpeed());
         }

         if (wind.turbulenceScale() != DEFAULT_WIND_TURBULENCE_SCALE) {
            windMap.putFloat("turbulence_scale", wind.turbulenceScale());
         }

         if (wind.local() != DEFAULT_WIND_LOCAL) {
            windMap.putBool("local", wind.local());
         }

         if (!windMap.isEmpty()) {
            root.put("wind", windMap);
         }
      }
   }
}
