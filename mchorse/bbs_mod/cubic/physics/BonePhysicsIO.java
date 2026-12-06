package mchorse.bbs_mod.cubic.physics;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.forms.forms.utils.ValueBones;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueWindControl;

public final class BonePhysicsIO {
   private BonePhysicsIO() {
   }

   public static void read(MapType root, ValueBones bones, ValueWindControl wind, boolean reset) {
      if (reset) {
         for (BaseValue value : bones.getAll()) {
            if (value instanceof FormBone) {
               FormBone bone = (FormBone)value;
               if (bone.hasPhysicsChain() || !bone.physics.get().isDefault()) {
                  clearChain(bone);
               }
            }
         }

         if (wind != null) {
            wind.set(new WindControl());
         }
      }

      if (root != null && !root.isEmpty()) {
         if (root.has("bones", 0)) {
            MapType bonesMap = root.getMap("bones");

            for (String rootBone : bonesMap.keys()) {
               if (!rootBone.isEmpty() && bonesMap.has(rootBone, 0)) {
                  MapType entry = bonesMap.getMap(rootBone);
                  String end = entry.getString("end");
                  if (!end.isEmpty()) {
                     FormBone bone = bones.getOrCreate(rootBone);
                     bone.physicsEnd.set(end);
                     bone.physicsTargetBone.set(entry.getString("target_bone", ""));
                     bone.physicsIterations.set(Integer.valueOf(Math.max(1, entry.getInt("iterations", 4))));
                     bone.physicsCollisions.set(Boolean.valueOf(entry.getBool("collisions", false)));
                     bone.physicsRadius.set(Float.valueOf(Math.max(0.0F, entry.getFloat("radius", 0.1F))));
                     bone.physicsRelativeGravity.set(Boolean.valueOf(entry.getBool("relative_gravity", false)));
                     bone.physicsGravityRotateX.set(Float.valueOf(entry.getFloat("relative_gravity_rotate_x", 0.0F)));
                     bone.physicsGravityRotateY.set(Float.valueOf(entry.getFloat("relative_gravity_rotate_y", 0.0F)));
                     bone.physicsGravityRotateZ.set(Float.valueOf(entry.getFloat("relative_gravity_rotate_z", 0.0F)));
                     PhysicsControl control = new PhysicsControl();
                     control.gravity = entry.getFloat("gravity", 1.0F);
                     control.damping = entry.getFloat("damping", 0.15F);
                     control.stiffness = clamp01(entry.getFloat("stiffness", 0.0F));
                     control.weight = clamp01(entry.getFloat("weight", 1.0F));
                     control.enabled = entry.getBool("enabled", true);
                     bone.physics.set(control);
                  }
               }
            }
         }

         if (wind != null && root.has("wind", 0)) {
            MapType windMap = root.getMap("wind");
            WindControl control = new WindControl();
            control.strength = Math.max(0.0F, windMap.getFloat("strength", 0.0F));
            control.x = windMap.getFloat("x", 1.0F);
            control.y = windMap.getFloat("y", 0.0F);
            control.z = windMap.getFloat("z", 0.0F);
            control.turbulence = clamp01(windMap.getFloat("turbulence", 0.5F));
            control.turbulenceSpeed = Math.max(0.0F, windMap.getFloat("turbulence_speed", 1.0F));
            control.turbulenceScale = Math.max(0.0F, windMap.getFloat("turbulence_scale", 1.0F));
            control.local = windMap.getBool("local", false);
            wind.set(control);
         }
      }
   }

   public static MapType write(ValueBones bones, ValueWindControl wind) {
      MapType root = new MapType();
      MapType bonesMap = new MapType();

      for (BaseValue value : bones.getAll()) {
         if (value instanceof FormBone) {
            FormBone bone = (FormBone)value;
            if (!bone.getId().isEmpty() && bone.hasPhysicsChain()) {
               MapType entry = new MapType();
               PhysicsControl control = bone.physics.get();
               entry.putString("end", bone.physicsEnd.get());
               if (!bone.physicsTargetBone.get().isEmpty()) {
                  entry.putString("target_bone", bone.physicsTargetBone.get());
               }

               entry.putFloat("gravity", control.gravity);
               entry.putFloat("damping", control.damping);
               if (control.stiffness != 0.0F) {
                  entry.putFloat("stiffness", control.stiffness);
               }

               entry.putInt("iterations", bone.physicsIterations.get());
               if (bone.physicsRelativeGravity.get()) {
                  entry.putBool("relative_gravity", true);
               }

               if (bone.physicsGravityRotateX.get() != 0.0F) {
                  entry.putFloat("relative_gravity_rotate_x", bone.physicsGravityRotateX.get());
               }

               if (bone.physicsGravityRotateY.get() != 0.0F) {
                  entry.putFloat("relative_gravity_rotate_y", bone.physicsGravityRotateY.get());
               }

               if (bone.physicsGravityRotateZ.get() != 0.0F) {
                  entry.putFloat("relative_gravity_rotate_z", bone.physicsGravityRotateZ.get());
               }

               if (bone.physicsCollisions.get()) {
                  entry.putBool("collisions", true);
               }

               if (bone.physicsRadius.get() != 0.1F) {
                  entry.putFloat("radius", bone.physicsRadius.get());
               }

               if (control.weight != 1.0F) {
                  entry.putFloat("weight", control.weight);
               }

               if (!control.enabled) {
                  entry.putBool("enabled", false);
               }

               bonesMap.put(bone.getId(), entry);
            }
         }
      }

      WindControl controlx = wind == null ? null : wind.get();
      boolean hasWind = controlx != null && !controlx.isDefault();
      if (bonesMap.isEmpty() && !hasWind) {
         return root;
      } else {
         root.put("bones", bonesMap);
         if (hasWind) {
            MapType windMap = new MapType();
            windMap.putFloat("strength", controlx.strength);
            windMap.putFloat("x", controlx.x);
            windMap.putFloat("y", controlx.y);
            windMap.putFloat("z", controlx.z);
            windMap.putFloat("turbulence", controlx.turbulence);
            windMap.putFloat("turbulence_speed", controlx.turbulenceSpeed);
            windMap.putFloat("turbulence_scale", controlx.turbulenceScale);
            windMap.putBool("local", controlx.local);
            root.put("wind", windMap);
         }

         return root;
      }
   }

   public static void clearChain(FormBone bone) {
      bone.physicsEnd.set("");
      bone.physicsTargetBone.set("");
      bone.physicsIterations.set(Integer.valueOf(4));
      bone.physicsCollisions.set(Boolean.valueOf(false));
      bone.physicsRadius.set(Float.valueOf(0.1F));
      bone.physicsRelativeGravity.set(Boolean.valueOf(false));
      bone.physicsGravityRotateX.set(Float.valueOf(0.0F));
      bone.physicsGravityRotateY.set(Float.valueOf(0.0F));
      bone.physicsGravityRotateZ.set(Float.valueOf(0.0F));
      bone.physics.set(new PhysicsControl());
   }

   private static float clamp01(float value) {
      return value < 0.0F ? 0.0F : Math.min(value, 1.0F);
   }
}
