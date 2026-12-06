package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.editor.UIPovHandEditor;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.ui.film.controller.FilmEditorController;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {FilmEditorController.class},
   remap = false
)
public class FilmEditorControllerPovMixin {
   @Inject(
      method = {"renderEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideHeadLookSourceActor(WorldRenderContext var1, Replay var2, IEntity var3, CallbackInfo var4) {
      FilmEditorController var5 = (FilmEditorController)this;
      UIFilmController var6 = var5.controller;
      if (UIPovHandEditor.isActive() && var2 == var6.panel.replayEditor.getReplay()) {
         var4.cancel();
      } else {
         int var7 = var6.getPovMode();
         if (var7 != 6 && var7 != 1 && var7 != 2) {
            Film var8 = var5.film;
            float var9 = var6.panel.getRunner() != null && var6.panel.getRunner().isRunning()
               ? (float)var6.panel.getRunner().ticks + var1.tickCounter().method_60637(false)
               : (float)var6.panel.getCursor();
            PovCameraClip var10 = PovCameraClips.resolve(var8, var9);
            if (var10 != null && var10.headLook.get() && var10.isFirstPerson() && var2 == PovCameraClips.resolveReplay(var8, var10)) {
               var4.cancel();
            }
         }
      }
   }

   @Redirect(
      method = {"renderEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/film/controller/UIFilmController;getPovMode()I"
      )}
   )
   private int bbsPov$treatPovAsFirstPerson(UIFilmController var1) {
      int var2 = var1.getPovMode();
      return var2 == 6 ? 3 : var2;
   }
}
