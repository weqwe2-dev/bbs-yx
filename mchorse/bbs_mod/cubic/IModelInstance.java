package mchorse.bbs_mod.cubic;

import java.util.Map;
import mchorse.bbs_mod.cubic.data.animation.Animations;
import mchorse.bbs_mod.utils.pose.Pose;

public interface IModelInstance {
   IModel getModel();

   Pose getSneakingPose();

   Animations getAnimations();

   default Map<String, String> getProceduralBones() {
      return Map.of();
   }
}
