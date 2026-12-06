package mchorse.bbs_mod.forms.renderers.mob;

import java.util.IdentityHashMap;
import java.util.Map;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_630;

@Environment(EnvType.CLIENT)
public class MobRenderContext {
   private static MobRenderContext current;
   private final MobRig rig;
   private final Pose pose;
   private final Pose poseOverlay;
   private final Map<class_630, Transform> saved = new IdentityHashMap<>();
   private StencilMap stencilMap;
   private MobRenderContext previous;

   public static MobRenderContext current() {
      return current;
   }

   public static MobRenderContext push(MobRig rig, Pose pose, Pose poseOverlay) {
      MobRenderContext context = new MobRenderContext(rig, pose, poseOverlay);
      context.previous = current;
      current = context;
      return context;
   }

   private MobRenderContext(MobRig rig, Pose pose, Pose poseOverlay) {
      this.rig = rig;
      this.pose = pose;
      this.poseOverlay = poseOverlay;
   }

   public MobRig rig() {
      return this.rig;
   }

   public MobRenderContext picking(StencilMap stencilMap) {
      this.stencilMap = stencilMap;
      return this;
   }

   public boolean isPicking() {
      return this.stencilMap != null;
   }

   public int partLight(class_630 part) {
      if (this.rig != null && this.stencilMap != null && this.stencilMap.increment) {
         int index = this.rig.index(part);
         return index < 0 ? 0 : index + 1;
      } else {
         return 0;
      }
   }

   public void applyPose() {
      if (this.rig != null && this.pose != null) {
         MobPoseApplier.apply(this.rig, MobPoseApplier.merge(this.pose, this.poseOverlay), this.saved);
      }
   }

   public void restorePose() {
      MobPoseApplier.restore(this.saved);
   }

   public void pop() {
      this.restorePose();
      current = this.previous;
      this.previous = null;
   }
}
