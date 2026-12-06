package mchorse.bbs_mod.cubic.constraints;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.RigBone;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ModelConstraintsRuntime {
   private static ModelInstance lastInstance;
   private static Object lastForm;
   private static long lastEpoch;
   private static Map<String, BoneConstraint> lastBones;

   private ModelConstraintsRuntime() {
   }

   public static void apply(ModelInstance instance) {
      if (instance != null && instance.model != null) {
         Map<String, BoneConstraint> bones = getBones(instance);
         if (!bones.isEmpty()) {
            applyToBones(instance.model, bones);
         }
      }
   }

   public static Map<String, BoneConstraint> getBones(ModelInstance instance) {
      if (instance == null || !(instance.form instanceof ModelForm form)) {
         return Collections.emptyMap();
      } else if (RenderFrame.isEnabled() && lastInstance == instance && lastForm == form && lastEpoch == RenderFrame.getEpoch()) {
         return lastBones;
      } else {
         Map<String, BoneConstraint> bones = collectBones(form);
         lastInstance = instance;
         lastForm = form;
         lastEpoch = RenderFrame.getEpoch();
         lastBones = bones;
         return bones;
      }
   }

   private static Map<String, BoneConstraint> collectBones(ModelForm form) {
      Map<String, BoneConstraint> bones = null;

      for (BaseValue value : form.bones.getAll()) {
         if (value instanceof FormBone) {
            FormBone bone = (FormBone)value;
            BoneConstraint constraint = bone.constraints.get();
            if (constraint.isActive()) {
               if (bones == null) {
                  bones = new HashMap<>();
               }

               bones.put(bone.getId(), constraint);
            }
         }
      }

      return bones == null ? Collections.emptyMap() : bones;
   }

   private static void applyToBones(IModel model, Map<String, BoneConstraint> bones) {
      for (RigBone bone : model.getRigBones()) {
         if (bone != null) {
            BoneConstraint c = bones.get(bone.getBoneName());
            if (c != null && c.isActive()) {
               Vector3f euler = bone.toCompatibleEuler(new Vector3f());
               clamp(euler, c, bone.fromDegrees());
               bone.setOrient(bone.orientFromEuler(euler));
            }
         }
      }
   }

   private static void clamp(Vector3f euler, BoneConstraint c, float scale) {
      if (c.limitX) {
         euler.x = clampAxis(euler.x, c.minX * scale, c.maxX * scale);
      }

      if (c.limitY) {
         euler.y = clampAxis(euler.y, c.minY * scale, c.maxY * scale);
      }

      if (c.limitZ) {
         euler.z = clampAxis(euler.z, c.minZ * scale, c.maxZ * scale);
      }
   }

   private static float clampAxis(float value, float min, float max) {
      if (min > max) {
         float t = min;
         min = max;
         max = t;
      }

      return MathUtils.clamp(value, min, max);
   }
}
