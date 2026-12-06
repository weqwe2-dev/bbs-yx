package mchorse.bbs_mod.mixin.client.emotecraft;

import mchorse.bbs_mod.emotecraft.ui.IEmoteBrowserHost;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIActionsConfigKeyframeFactory;
import mchorse.bbs_mod.ui.utils.pose.UIActionsConfigEditor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({UIActionsConfigKeyframeFactory.class})
public abstract class MixinUIActionsConfigKeyframeFactory {
   @Shadow
   public UIActionsConfigEditor actionsEditor;

   @Inject(
      method = {"rebuild(Z)V"},
      at = {@At("TAIL")}
   )
   private void onRebuildTail(boolean var1, CallbackInfo var2) {
      if (this.actionsEditor instanceof IEmoteBrowserHost var3) {
         var3.bbsMsEnsureBrowserMounted();
      }
   }
}
