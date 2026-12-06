package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import mchorse.bbs_mod.actions.SuperFakePlayer;
import mchorse.bbs_mod.actions.types.item.UseItemActionClip;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UseItemActionClip.class},
   remap = false
)
public abstract class UseItemActionClipPovMixin {
   @Inject(
      method = {"applyAction"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$filterRejectedUse(class_1309 var1, SuperFakePlayer var2, Film var3, Replay var4, int var5, CallbackInfo var6) {
      if (var4.keyframes instanceof ReplayKeyframesPovAccess var9) {
         RecordedHandData var10 = var9.bbsPov$getHand();
         boolean var11 = ((UseItemActionClip)this).hand.get();
         int var12 = var11 ? 1 : 2;
         int var7 = var10 == null ? 0 : var10.activeHand.interpolate((float)var5, 0);
         if (var7 != var12) {
            var6.cancel();
         }
      }
   }
}
