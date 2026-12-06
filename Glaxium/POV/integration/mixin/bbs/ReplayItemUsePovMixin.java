package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayItemUse;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {ReplayItemUse.class},
   remap = false
)
public abstract class ReplayItemUsePovMixin {
   @Inject(
      method = {"compute"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$useRecordedHandState(Replay var0, float var1, boolean var2, class_1309 var3, CallbackInfoReturnable<ItemUsePose.Use> var4) {
      PovPlaybackContext.Frame var7 = PovPlaybackContext.getActive();
      boolean var8 = var7 != null && var7.replay() == var0;
      boolean var6 = PovReplaySettings.getSelectedReplay() == var0;
      if (var8 || var6) {
         if (var0.keyframes instanceof ReplayKeyframesPovAccess var11) {
            RecordedHandData var12 = var11.bbsPov$getHand();
            if (var12 == null) {
               var4.setReturnValue(null);
            } else {
               int var13 = var12.activeHand.interpolate((float)Math.floor((double)var1), 0);
               int var5 = var2 ? 1 : 2;
               if (var13 != var5) {
                  var4.setReturnValue(null);
               }
            }
         }
      }
   }
}
