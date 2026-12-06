package mchorse.bbs_mod.cubic.physics;

import java.util.List;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.model.bobj.BOBJModel;
import mchorse.bbs_mod.cubic.render.ModelRotationBlender;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
interface PhysicsRig {
   float EPS = 1.0E-6F;

   float restLength(String var1, String var2);

   Vector3f restDirectionLocal(String var1, String var2);

   Vector3f tipRestDirectionLocal(List<String> var1);

   static PhysicsRig of(IModel model) {
      if (model instanceof Model cubic) {
         return new PhysicsRig.CubicRig(cubic);
      } else {
         return model instanceof BOBJModel bobj ? new PhysicsRig.BobjRig(bobj) : null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class BobjRig implements PhysicsRig {
      private final BOBJModel model;

      private BobjRig(BOBJModel model) {
         this.model = model;
      }

      @Override
      public float restLength(String boneId, String childId) {
         BOBJBone bone = this.model.getArmature().bones.get(boneId);
         if (bone == null) {
            return -1.0F;
         } else if (childId != null) {
            BOBJBone child = this.model.getArmature().bones.get(childId);
            if (child == null) {
               return -1.0F;
            } else {
               float len = child.relBoneMat.getTranslation(new Vector3f()).length();
               return len <= 1.0E-6F ? 1.0E-6F : len;
            }
         } else {
            float len = 0.25F;

            for (BOBJBone child : this.model.getArmature().orderedBones) {
               if (child != null && child.parentBone == bone) {
                  len = child.relBoneMat.getTranslation(new Vector3f()).length();
                  break;
               }
            }

            return len <= 1.0E-6F ? 1.0E-6F : len;
         }
      }

      @Override
      public Vector3f restDirectionLocal(String boneId, String childId) {
         BOBJBone bone = this.model.getArmature().bones.get(boneId);
         if (bone == null) {
            return null;
         } else {
            BOBJBone child = childId == null ? null : this.model.getArmature().bones.get(childId);
            if (child != null) {
               Vector3f out = child.relBoneMat.getTranslation(new Vector3f());
               if (out.lengthSquared() > 1.0E-12F) {
                  return out;
               }
            }

            for (BOBJBone candidate : this.model.getArmature().orderedBones) {
               if (candidate != null && candidate.parentBone == bone) {
                  Vector3f out = candidate.relBoneMat.getTranslation(new Vector3f());
                  if (out.lengthSquared() > 1.0E-12F) {
                     return out;
                  }
               }
            }

            if (bone.parentBone != null) {
               Vector3f out = bone.relBoneMat.getTranslation(new Vector3f());
               if (out.lengthSquared() > 1.0E-12F) {
                  return out;
               }
            }

            return new Vector3f(0.0F, -1.0F, 0.0F);
         }
      }

      @Override
      public Vector3f tipRestDirectionLocal(List<String> ids) {
         BOBJBone bone = this.model.getArmature().bones.get(ids.get(ids.size() - 1));
         return bone == null ? null : ModelRotationBlender.getBobjRestDirection(this.model, bone, null, ids, ids.size() - 1);
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class CubicRig implements PhysicsRig {
      private final Model model;

      private CubicRig(Model model) {
         this.model = model;
      }

      @Override
      public float restLength(String boneId, String childId) {
         ModelGroup bone = this.model.getGroup(boneId);
         if (bone == null) {
            return -1.0F;
         } else if (childId != null) {
            ModelGroup child = this.model.getGroup(childId);
            return child == null ? -1.0F : length(bone, child);
         } else {
            float len = 0.25F;
            if (bone.children != null && !bone.children.isEmpty()) {
               len = length(bone, bone.children.get(0));
            }

            return len <= 1.0E-6F ? 1.0E-6F : len;
         }
      }

      private static float length(ModelGroup a, ModelGroup b) {
         float dx = (b.initial.translate.x - a.initial.translate.x) / 16.0F;
         float dy = (b.initial.translate.y - a.initial.translate.y) / 16.0F;
         float dz = (b.initial.translate.z - a.initial.translate.z) / 16.0F;
         float len = (float)Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
         return len <= 1.0E-6F ? 1.0E-6F : len;
      }

      @Override
      public Vector3f restDirectionLocal(String boneId, String childId) {
         ModelGroup bone = this.model.getGroup(boneId);
         if (bone == null) {
            return null;
         } else {
            ModelGroup child = childId == null ? null : this.model.getGroup(childId);
            if (child != null) {
               return new Vector3f(child.initial.translate).sub(bone.initial.translate).mul(0.0625F);
            } else if (bone.children != null && !bone.children.isEmpty()) {
               ModelGroup firstChild = bone.children.get(0);
               return new Vector3f(firstChild.initial.translate).sub(bone.initial.translate).mul(0.0625F);
            } else {
               return new Vector3f(0.0F, -1.0F, 0.0F);
            }
         }
      }

      @Override
      public Vector3f tipRestDirectionLocal(List<String> ids) {
         String last = ids.get(ids.size() - 1);
         ModelGroup bone = this.model.getGroup(last);
         if (bone == null) {
            return null;
         } else if (ids.size() >= 2) {
            ModelGroup parent = this.model.getGroup(ids.get(ids.size() - 2));
            return parent == null ? null : new Vector3f(bone.initial.translate).sub(parent.initial.translate).mul(0.0625F);
         } else {
            return bone.children != null && !bone.children.isEmpty()
               ? new Vector3f(bone.children.get(0).initial.translate).sub(bone.initial.translate).mul(0.0625F)
               : new Vector3f(0.0F, -1.0F, 0.0F);
         }
      }
   }
}
