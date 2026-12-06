package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Keyframe.class},
   remap = false
)
public abstract class KeyframePovMixin {
   @Inject(
      method = {"setTick(FZ)V"},
      at = {@At("HEAD")}
   )
   private void bbsPov$moveGroupedSlotKeyframes(float var1, boolean var2, CallbackInfo var3) {
      Keyframe var7 = (Keyframe)this;
      GuiPovActionClip var4;
      KeyframeChannel var5;
      BaseValue var6;
      if (Math.abs(var7.getTick() - var1) >= 1.0E-4F
         && (var6 = var7.getParent()) instanceof KeyframeChannel
         && (var6 = (var5 = (KeyframeChannel)var6).getParent()) instanceof GuiPovActionClip
         && (var4 = (GuiPovActionClip)var6).isSlotAnchor(var5)) {
         var4.moveSlotKeyframes(var5, var7.getTick(), var1);
      }
   }
}
