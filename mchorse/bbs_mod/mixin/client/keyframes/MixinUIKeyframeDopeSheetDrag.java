package mchorse.bbs_mod.mixin.client.keyframes;

import mchorse.bbs_mod.keyframes.batch.KeyframeBatchController;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.KeyframeType;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIKeyframeDopeSheet.class},
   remap = false
)
public abstract class MixinUIKeyframeDopeSheetDrag {
   @Inject(
      method = {"dragKeyframes"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsMs$preciseGroupDrag(UIContext var1, Pair<Keyframe, KeyframeType> var2, int var3, int var4, float var5, Object var6, CallbackInfo var7) {
      if (KeyframeBatchController.handleDragKeyframes((UIKeyframeDopeSheet)this, var1, var2, var3, var4, var5, var6)) {
         var7.cancel();
      }
   }
}
