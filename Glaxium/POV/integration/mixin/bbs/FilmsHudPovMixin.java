package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.integration.access.bbs.RecorderPovAccess;
import Glaxium.POV.recording.PovRecordingSession;
import Glaxium.POV.render.PovOverlayRenderer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.coop.ui.UIInviteToastOverlay;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Films;
import mchorse.bbs_mod.film.FirstPersonFilmController;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.clips.Clip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Films.class},
   remap = false
)
public abstract class FilmsHudPovMixin {
   @Shadow
   private Recorder recorder;
   @Shadow
   private List<BaseFilmController> controllers;
   @Unique
   private final Map<BaseFilmController, Integer> bbsPov$lastPlaybackTicks = new HashMap<>();

   @Inject(
      method = {"update"},
      at = {@At("HEAD")}
   )
   private void bbsPov$dispatchThirdPersonPlaybackChat(CallbackInfo var1) {
      if (this.controllers != null && !this.controllers.isEmpty()) {
         for (BaseFilmController var3 : this.controllers) {
            if (var3 instanceof FirstPersonFilmController var7) {
               Film var8 = var7.film;
               int var5;
               int var6;
               if (var8 != null && !var8.hasFirstPerson() && (var6 = var7.getTick()) > (var5 = this.bbsPov$lastPlaybackTicks.getOrDefault(var3, -1))) {
                  for (int var9 = Math.max(0, var5 + 1); var9 <= var6; var9++) {
                     PovRecordingSession.dispatchExternalChatMessages(var8, -1, var9);
                  }

                  this.bbsPov$lastPlaybackTicks.put(var3, var6);
               }
            }
         }
      } else {
         this.bbsPov$lastPlaybackTicks.clear();
      }
   }

   @Inject(
      method = {"startRecording(Lmchorse/bbs_mod/film/Film;IIZ)V"},
      at = {@At("TAIL")}
   )
   private void bbsPov$tagOutsideRecording(Film var1, int var2, int var3, boolean var4, CallbackInfo var5) {
      if (this.recorder instanceof RecorderPovAccess var7) {
         var7.bbsPov$setOutside(var4);
      }
   }

   @Redirect(
      method = {"playFilm(Lmchorse/bbs_mod/film/Film;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/film/Film;hasFirstPerson()Z"
      )}
   )
   private static boolean bbsPov$allowCameraTimelineForPovClips(Film var0) {
      return var0.hasFirstPerson()
         || PovCameraClips.hasAny(var0) && var0.camera.getClips(Clip.class).stream().allMatch(var0x -> var0x instanceof PovCameraClip);
   }

   @Inject(
      method = {"renderHud"},
      at = {@At("RETURN")}
   )
   private void bbsPov$renderPlaybackHud(Batcher2D var1, float var2, CallbackInfo var3) {
      PovOverlayRenderer.renderPlayback(var1, var2);
      UIInviteToastOverlay.renderHud(var1);
   }
}
