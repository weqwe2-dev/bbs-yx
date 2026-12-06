package mchorse.bbs_mod.mixin.client.coop;

import mchorse.bbs_mod.coop.ui.CoOpDopeSheetHighlightRenderer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIKeyframeDopeSheet.class},
   remap = false
)
public abstract class MixinUIKeyframeDopeSheetCoOp {
   @Inject(
      method = {"render(Lmchorse/bbs_mod/ui/framework/UIContext;)V"},
      at = {@At("TAIL")}
   )
   private void bbsCoOp$renderHighlights(UIContext var1, CallbackInfo var2) {
      CoOpDopeSheetHighlightRenderer.renderHighlights((UIKeyframeDopeSheet)this, var1);
   }
}
