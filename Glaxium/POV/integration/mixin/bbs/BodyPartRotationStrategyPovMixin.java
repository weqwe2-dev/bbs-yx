package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.bodypart.PovBodyPartGizmoDrag;
import mchorse.bbs_mod.ui.framework.elements.input.drag.ArcballDrag;
import mchorse.bbs_mod.ui.framework.elements.input.drag.DragContext;
import mchorse.bbs_mod.ui.framework.elements.input.drag.DragStrategy;
import mchorse.bbs_mod.ui.framework.elements.input.drag.DragStrategyFactory;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformOp;
import mchorse.bbs_mod.utils.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {DragStrategyFactory.class},
   remap = false
)
public class BodyPartRotationStrategyPovMixin {
   @Inject(
      method = {"create"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$freeBodyPartRotation(
      DragContext var0, TransformOp var1, Axis var2, Axis var3, DragStrategyFactory.Variant var4, CallbackInfoReturnable<DragStrategy> var5
   ) {
      if (var0.drag() instanceof PovBodyPartGizmoDrag && var1 == TransformOp.ROTATE && var4 == DragStrategyFactory.Variant.TRACKBALL) {
         var5.setReturnValue(new ArcballDrag(var0));
      }
   }
}
