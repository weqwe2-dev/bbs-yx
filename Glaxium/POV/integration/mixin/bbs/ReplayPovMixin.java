package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.ReplayPovAccess;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.actions.types.item.UseItemActionClip;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Replay.class},
   remap = false
)
public class ReplayPovMixin implements ReplayPovAccess {
   @Unique
   private ValueBoolean bbsPov$overlayEnabled;
   @Unique
   private ValueBoolean bbsPov$hardcoreLook;
   @Unique
   private ValueBoolean bbsPov$cameraShake;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsPov$addReplaySettings(String var1, CallbackInfo var2) {
      Replay var3 = (Replay)this;
      this.bbsPov$overlayEnabled = new ValueBoolean("bbs_pov_enabled", false);
      this.bbsPov$hardcoreLook = new ValueBoolean("bbs_pov_hardcore_look", false);
      this.bbsPov$cameraShake = new ValueBoolean("bbs_pov_camera_shake", true);
      var3.add(this.bbsPov$overlayEnabled);
      var3.add(this.bbsPov$hardcoreLook);
      var3.add(this.bbsPov$cameraShake);
      if (var3.keyframes instanceof ReplayKeyframesPovAccess var6) {
         RecordedHudData var7 = var6.bbsPov$getHud();
         if (var7 != null) {
            var7.initializeReplayPreset(var3.keyframes);
         }

         RecordedHandData var5;
         if ((var5 = var6.bbsPov$getHand()) != null) {
            var5.initializeReplayPreset();
         }
      }
   }

   @Redirect(
      method = {"applyClientActions"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/actions/types/ActionClip;applyClient(Lmchorse/bbs_mod/forms/entities/IEntity;Lmchorse/bbs_mod/film/Film;Lmchorse/bbs_mod/film/replays/Replay;I)V"
      )}
   )
   private void bbsPov$filterRejectedUseAction(ActionClip var1, IEntity var2, Film var3, Replay var4, int var5) {
      PovPlaybackContext.Frame var9 = PovPlaybackContext.getActive();
      if (var1 instanceof UseItemActionClip && var9 != null && var9.replay() == var4) {
         ReplayKeyframes var8 = var4.keyframes;
         ReplayKeyframesPovAccess var6;
         RecordedHandData var7;
         if (var4.keyframes instanceof ReplayKeyframesPovAccess
            && (var7 = (var6 = (ReplayKeyframesPovAccess)var8).bbsPov$getHand()) != null
            && var7.activeHand.interpolate((float)var5, 0) == 0) {
            return;
         }
      }

      var1.applyClient(var2, var3, var4, var5);
   }

   @Override
   public ValueBoolean bbsPov$getOverlayEnabled() {
      return this.bbsPov$overlayEnabled;
   }

   @Override
   public ValueBoolean bbsPov$getHardcoreLook() {
      return this.bbsPov$hardcoreLook;
   }

   @Override
   public ValueBoolean bbsPov$getCameraShake() {
      return this.bbsPov$cameraShake;
   }
}
