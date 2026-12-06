package Glaxium.POV.integration.mixin.bbs;

import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelinePanel;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIKeyframeEditor.class},
   remap = false
)
public abstract class UIKeyframeEditorPovMixin extends UITimelinePanel {
   @Shadow
   public UIKeyframeFactory<?> editor;

   @Inject(
      method = {"pickKeyframe"},
      at = {@At("TAIL")}
   )
   private void bbsPov$dynamicallyAdjustViewWidth(Keyframe var1, CallbackInfo var2) {
      UIKeyframeEditor var3 = (UIKeyframeEditor)this;
      if (var3.view != null) {
         if (this.target == null) {
            if (this.editor != null) {
               var3.view.w(1.0F, -140);
            } else {
               var3.view.w(1.0F);
            }

            var3.resize();
         } else {
            var3.view.w(1.0F);
            var3.resize();
         }
      }
   }

   @Inject(
      method = {"getBone"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getParentPoseBone(CallbackInfoReturnable<Pair<String, TransformSpace>> var1) {
      if (this.editor instanceof UIPoseKeyframeFactory var3) {
         Keyframe var4 = var3.getKeyframe();
         if (var4 != null && var4.getParent() != null) {
            String var5 = var4.getParent().getId();
            if ("pov_hand_pose".equals(var5) || "pov_hand_item_pose".equals(var5)) {
               String var6 = var3.poseEditor.groups.list.getCurrentFirst();
               if (var6 != null && !var6.isBlank()) {
                  var1.setReturnValue(new Pair<>(var6, var3.poseEditor.transform.getSpace()));
               }
            }
         }
      }
   }
}
