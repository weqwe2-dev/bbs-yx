package mchorse.bbs_mod.forms.renderers.mob;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_630;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class MobPoseApplier {
   public static Pose merge(Pose pose, Pose overlay) {
      return merge(pose, overlay, List.of());
   }

   public static Pose merge(Pose pose, Pose overlay, List<ValuePose> additional) {
      Pose merged = pose.copy();
      applyOverlay(merged, overlay);

      for (ValuePose value : additional) {
         applyOverlay(merged, value.get());
      }

      return merged;
   }

   private static void applyOverlay(Pose merged, Pose overlay) {
      if (overlay != null) {
         for (Entry<String, PoseTransform> entry : overlay.transforms.entrySet()) {
            PoseTransform poseTransform = merged.getOrCreate(entry.getKey());
            PoseTransform value = entry.getValue();
            poseTransform.visible = poseTransform.visible & value.visible;
            if (value.fix != 0.0F) {
               poseTransform.translate.lerp(value.translate, value.fix);
               poseTransform.scale.lerp(value.scale, value.fix);
               poseTransform.lerpRotation(value, value.fix);
            } else {
               poseTransform.translate.add(value.translate);
               poseTransform.scale.add(value.scale).sub(1.0F, 1.0F, 1.0F);
               poseTransform.addRotation(value);
            }
         }
      }
   }

   public static void apply(MobRig rig, Pose pose, Map<class_630, Transform> saved) {
      if (rig != null && pose != null) {
         for (class_630 part : rig.ordered()) {
            PoseTransform poseTransform = rig.resolve(pose, rig.name(part));
            if (poseTransform != null) {
               MobPoseApplier.SavedTransform transform = new MobPoseApplier.SavedTransform();
               transform.hidden = part.field_38456;
               part.field_38456 = part.field_38456 | !poseTransform.visible;
               transform.translate.set(part.field_3657, part.field_3656, part.field_3655);
               transform.rotate.set(part.field_3654, part.field_3675, part.field_3674);
               transform.scale.set(part.field_37938, part.field_37939, part.field_37940);
               Vector3f rotation = poseTransform.getEulerRotation(new Vector3f());
               part.field_3657 = part.field_3657 + poseTransform.translate.x;
               part.field_3656 = part.field_3656 + poseTransform.translate.y;
               part.field_3655 = part.field_3655 + poseTransform.translate.z;
               part.field_3654 = part.field_3654 + rotation.x;
               part.field_3675 = part.field_3675 + rotation.y;
               part.field_3674 = part.field_3674 + rotation.z;
               part.field_37938 = part.field_37938 + (poseTransform.scale.x - 1.0F);
               part.field_37939 = part.field_37939 + (poseTransform.scale.y - 1.0F);
               part.field_37940 = part.field_37940 + (poseTransform.scale.z - 1.0F);
               saved.putIfAbsent(part, transform);
            }
         }
      }
   }

   public static void restore(Map<class_630, Transform> saved) {
      for (Entry<class_630, Transform> entry : saved.entrySet()) {
         class_630 part = entry.getKey();
         Transform transform = entry.getValue();
         if (transform instanceof MobPoseApplier.SavedTransform original) {
            part.field_38456 = original.hidden;
         }

         part.field_3657 = transform.translate.x;
         part.field_3656 = transform.translate.y;
         part.field_3655 = transform.translate.z;
         part.field_3654 = transform.rotate.x;
         part.field_3675 = transform.rotate.y;
         part.field_3674 = transform.rotate.z;
         part.field_37938 = transform.scale.x;
         part.field_37939 = transform.scale.y;
         part.field_37940 = transform.scale.z;
      }

      saved.clear();
   }

   @Environment(EnvType.CLIENT)
   private static class SavedTransform extends Transform {
      public boolean hidden;
   }
}
