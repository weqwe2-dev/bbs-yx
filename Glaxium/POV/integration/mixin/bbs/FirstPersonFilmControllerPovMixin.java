package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.FirstPersonFilmController;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {FirstPersonFilmController.class},
   remap = false
)
public class FirstPersonFilmControllerPovMixin {
   @Inject(
      method = {"renderEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideHeadLookSourceActor(WorldRenderContext var1, Replay var2, IEntity var3, CallbackInfo var4) {
      FirstPersonFilmController var5 = (FirstPersonFilmController)this;
      Film var6 = var5.film;
      if (var2 == var6.getFirstPersonReplay()) {
         float var7 = var5.paused ? 0.0F : Math.max(0.0F, Math.min(1.0F, var1.tickCounter().method_60637(false)));
         float var8 = (float)var5.getTick() + var7;
         PovCameraClip var9 = PovCameraClips.resolve(var6, var8);
         if (var9 != null && var9.headLook.get() && var9.isFirstPerson() && var2 == PovCameraClips.resolveReplay(var6, var9)) {
            var4.cancel();
         }
      }
   }
}
