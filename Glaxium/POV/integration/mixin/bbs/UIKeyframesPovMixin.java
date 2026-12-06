package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.bbs.UiScrollSupport;
import java.util.function.Consumer;
import mchorse.bbs_mod.keyframes.presets.ui.UIAnimationPresetsOverlayPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.IUIKeyframeGraph;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIKeyframes.class},
   remap = false
)
public abstract class UIKeyframesPovMixin {
   @Shadow
   private Consumer<Keyframe> callback;
   @Shadow
   private IUIKeyframeGraph currentGraph;
   @Shadow
   @Final
   private UIKeyframeDopeSheet dopeSheet;
   @Shadow
   private boolean scaling;
   @Shadow
   private boolean stacking;
   @Unique
   private boolean bbsPov$hadSelection;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsMs$initTimelinePresetButton(CallbackInfo var1) {
      UIAnimationPresetsOverlayPanel.attachToKeyframes((UIKeyframes)this);
   }

   @Inject(
      method = {"subMouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$prioritizeDopeSheetScrollbar(UIContext var1, CallbackInfoReturnable<Boolean> var2) {
      if (UIAnimationPresetsOverlayPanel.tryClickPresetButton((UIKeyframes)this, var1)) {
         var2.setReturnValue(true);
      } else {
         if (UiScrollSupport.tryClickDopeSheetScrollbar((UIKeyframes)this, this.dopeSheet, this.scaling, this.stacking, var1)) {
            var2.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void bbsPov$autoCloseEditorOnDeselect(UIContext var1, CallbackInfo var2) {
      if (this.currentGraph != null) {
         boolean var3 = this.currentGraph.getSelected() != null;
         if (!var3 && this.bbsPov$hadSelection && this.callback != null) {
            this.callback.accept(null);
         }

         this.bbsPov$hadSelection = var3;
      }
   }
}
