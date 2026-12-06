package mchorse.bbs_mod.cubic;

import java.util.Collection;
import java.util.Set;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.utils.pose.Pose;

public interface IModel extends IBoneHierarchy {
   Pose createPose();

   void resetPose();

   void applyPose(Pose var1);

   void snapshotChannels();

   void restoreChannels();

   Set<String> getShapeKeys();

   String getAnchor();

   Collection<String> getAllGroupKeys();

   RigBone getBone(String var1);

   default boolean isFacingFlipped() {
      return false;
   }

   Collection<? extends RigBone> getRigBones();

   Collection<ModelGroup> getAllGroups();

   Collection<BOBJBone> getAllBOBJBones();

   void apply(IEntity var1, Animation var2, float var3, float var4, float var5, boolean var6);

   void postApply(IEntity var1, Animation var2, float var3, float var4);
}
