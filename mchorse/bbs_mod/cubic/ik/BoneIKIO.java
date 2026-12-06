package mchorse.bbs_mod.cubic.ik;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.forms.forms.utils.ValueBones;
import mchorse.bbs_mod.settings.values.base.BaseValue;

public final class BoneIKIO {
   private static final boolean DEFAULT_ENABLED = true;
   private static final boolean DEFAULT_POLE = true;

   private BoneIKIO() {
   }

   public static void read(MapType root, ValueBones bones, boolean reset) {
      if (reset) {
         for (BaseValue value : bones.getAll()) {
            if (value instanceof FormBone) {
               FormBone bone = (FormBone)value;
               if (bone.hasChain() || !bone.ik.get().isDefault()) {
                  clearChain(bone);
               }

               if (!bone.joint.get().isFree()) {
                  bone.joint.set(new JointDoF());
               }
            }
         }
      }

      if (root != null && !root.isEmpty()) {
         boolean wrapped = root.has("chains", 0);
         MapType chainsMap = wrapped ? root.getMap("chains") : root;
         boolean defaultClassic = !wrapped;

         for (String tip : chainsMap.keys()) {
            if (!tip.isEmpty() && chainsMap.has(tip, 0)) {
               MapType entry = chainsMap.getMap(tip);
               String target = entry.getString("target");
               if (!target.isEmpty()) {
                  FormBone bonex = bones.getOrCreate(tip);
                  bonex.ikTarget.set(target);
                  bonex.ikPoleTarget.set(entry.getString("pole_target"));
                  bonex.ikChainLength.set(Integer.valueOf(Math.max(0, entry.getInt("chain_length", 0))));
                  bonex.ikTipRotation.set(Boolean.valueOf(entry.getBool("tip_rotation", false)));
                  bonex.ikStretch.set(Boolean.valueOf(entry.getBool("stretch", false)));
                  bonex.ikSquash.set(Boolean.valueOf(entry.getBool("squash", false)));
                  bonex.ikClassic.set(Boolean.valueOf(entry.getBool("classic", defaultClassic)));
                  IKControl control = new IKControl();
                  control.enabled = entry.getBool("enabled", true);
                  control.pole = entry.getBool("pole", true);
                  control.poleAngle = (float)entry.getDouble("pole_angle", 0.0);
                  control.softness = clamp01((float)entry.getDouble("softness", 0.05F));
                  control.weight = clamp01((float)entry.getDouble("weight", 1.0));
                  bonex.ik.set(control);
               }
            }
         }

         if (root.has("bones", 0)) {
            MapType bonesMap = root.getMap("bones");

            for (String name : bonesMap.keys()) {
               if (!name.isEmpty() && bonesMap.has(name, 0)) {
                  JointDoF joint = new JointDoF();
                  joint.fromData(bonesMap.getMap(name));
                  if (!joint.isFree()) {
                     bones.getOrCreate(name).joint.set(joint);
                  }
               }
            }
         }
      }
   }

   public static MapType write(ValueBones bones) {
      MapType root = new MapType();
      MapType chains = new MapType();
      MapType joints = new MapType();

      for (BaseValue value : bones.getAll()) {
         if (value instanceof FormBone) {
            FormBone bone = (FormBone)value;
            if (!bone.getId().isEmpty()) {
               if (bone.hasChain()) {
                  MapType entry = new MapType();
                  IKControl control = bone.ik.get();
                  entry.putString("target", bone.ikTarget.get());
                  entry.putBool("enabled", control.enabled);
                  if (bone.ikChainLength.get() != 0) {
                     entry.putInt("chain_length", bone.ikChainLength.get());
                  }

                  if (!control.pole) {
                     entry.putBool("pole", control.pole);
                  }

                  if (!bone.ikPoleTarget.get().isEmpty()) {
                     entry.putString("pole_target", bone.ikPoleTarget.get());
                  }

                  if (control.poleAngle != 0.0F) {
                     entry.putDouble("pole_angle", (double)control.poleAngle);
                  }

                  if (control.softness != 0.05F) {
                     entry.putDouble("softness", (double)control.softness);
                  }

                  if (control.weight != 1.0F) {
                     entry.putDouble("weight", (double)control.weight);
                  }

                  if (bone.ikTipRotation.get()) {
                     entry.putBool("tip_rotation", true);
                  }

                  if (bone.ikStretch.get()) {
                     entry.putBool("stretch", true);
                  }

                  if (bone.ikSquash.get()) {
                     entry.putBool("squash", true);
                  }

                  if (bone.ikClassic.get()) {
                     entry.putBool("classic", true);
                  }

                  chains.put(bone.getId(), entry);
               }

               JointDoF joint = bone.joint.get();
               if (!joint.isFree()) {
                  MapType map = new MapType();
                  joint.toData(map);
                  joints.put(bone.getId(), map);
               }
            }
         }
      }

      if (chains.isEmpty() && joints.isEmpty()) {
         return root;
      } else {
         root.put("chains", chains);
         if (!joints.isEmpty()) {
            root.put("bones", joints);
         }

         return root;
      }
   }

   public static void clearChain(FormBone bone) {
      bone.ikTarget.set("");
      bone.ikPoleTarget.set("");
      bone.ikChainLength.set(Integer.valueOf(0));
      bone.ikTipRotation.set(Boolean.valueOf(false));
      bone.ikStretch.set(Boolean.valueOf(false));
      bone.ikSquash.set(Boolean.valueOf(false));
      bone.ikClassic.set(Boolean.valueOf(false));
      bone.ik.set(new IKControl());
   }

   private static float clamp01(float value) {
      return value < 0.0F ? 0.0F : Math.min(value, 1.0F);
   }
}
