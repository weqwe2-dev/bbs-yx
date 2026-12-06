package mchorse.bbs_mod.mixin.client.keyframes;

import mchorse.bbs_mod.keyframes.batch.KeyframeBatchController;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIKeyframes.class},
   remap = false
)
public abstract class MixinUIKeyframesBatch {
   @Inject(
      method = {"subMouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsMs$batchMouseClicked(UIContext var1, CallbackInfoReturnable<Boolean> var2) {
      if (KeyframeBatchController.onMouseClicked((UIKeyframes)this, var1)) {
         var2.setReturnValue(true);
      }
   }

   @Inject(
      method = {"handleMouse"},
      at = {@At("HEAD")}
   )
   private void bbsMs$batchHandleMouse(UIContext var1, CallbackInfo var2) {
      KeyframeBatchController.onMouseMovedOrDragged((UIKeyframes)this, var1);
   }

   @Inject(
      method = {"subMouseReleased"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsMs$batchMouseReleased(UIContext var1, CallbackInfoReturnable<Boolean> var2) {
      if (KeyframeBatchController.onMouseReleased((UIKeyframes)this, var1)) {
         var2.setReturnValue(true);
      }
   }

   @Inject(
      method = {"subKeyPressed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsMs$batchKeyPressed(UIContext var1, CallbackInfoReturnable<Boolean> var2) {
      if (KeyframeBatchController.onKeyPressed((UIKeyframes)this, var1)) {
         var2.setReturnValue(true);
      }
   }
}
