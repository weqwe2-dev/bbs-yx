package Glaxium.POV.playback;

import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.integration.access.bbs.FilmsPovAccess;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Films;
import mchorse.bbs_mod.film.FirstPersonFilmController;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.utils.VideoRecorder;

public final class PovPlaybackContext {
   private static FirstPersonFilmController exportController;
   private static int exportBaseFrame;
   private static float exportBaseCursor;
   private static boolean exportClockActive;

   private PovPlaybackContext() {
   }

   public static PovPlaybackContext.Frame getActive() {
      return getActive(0.0F);
   }

   public static PovPlaybackContext.Frame getActive(float var0) {
      Films var1 = BBSModClient.getFilms();
      if (var1 == null) {
         return null;
      } else {
         List var2 = ((FilmsPovAccess)var1).bbsPov$getControllers();
         if (var2 == null) {
            return null;
         } else {
            for (int var3 = var2.size() - 1; var3 >= 0; var3--) {
               BaseFilmController var4 = (BaseFilmController)var2.get(var3);
               if (var4 instanceof FirstPersonFilmController) {
                  FirstPersonFilmController var5 = (FirstPersonFilmController)var4;
                  Film var6 = var5.film;
                  Replay var7 = var6.getFirstPersonReplay();
                  if (var7 != null && !var5.hasFinished()) {
                     int var8 = var5.getTick();
                     float var9 = var5.paused ? 0.0F : Math.max(0.0F, Math.min(1.0F, var0));
                     float var10 = getFilmCursor(var5, (float)var8 + var9);
                     int var11 = (int)Math.floor((double)var10);
                     float var12 = var10 - (float)var11;
                     PovCameraClip var13 = PovCameraClips.resolve(var6, var10);
                     if (var13 == null) {
                        var13 = new PovCameraClip();
                        var13.selector.set(Integer.valueOf(PovCameraClips.indexOfReplay(var6, var7)));
                     } else {
                        Replay var14 = PovCameraClips.resolveReplay(var6, var13);
                        if (var14 != null) {
                           var7 = var14;
                        }
                     }

                     if (var13 != null && var7 != null) {
                        return new PovPlaybackContext.Frame(var5, var6, var7, var13, var11, (float)var7.getTick(var11) + var12);
                     }
                  }
               }
            }

            exportClockActive = false;
            exportController = null;
            return null;
         }
      }
   }

   private static float getFilmCursor(FirstPersonFilmController var0, float var1) {
      VideoRecorder var2 = BBSModClient.getVideoRecorder();
      if (var2 != null && var2.isRecording()) {
         int var3 = var2.getCounter();
         if (!exportClockActive || exportController != var0 || var3 < exportBaseFrame) {
            exportClockActive = true;
            exportController = var0;
            exportBaseFrame = var3;
            exportBaseCursor = var1;
         }

         int var4 = Math.max(1, BBSRendering.getVideoFrameRate());
         return exportBaseCursor + (float)(var3 - exportBaseFrame) * (20.0F / (float)var4);
      } else {
         exportClockActive = false;
         exportController = null;
         return var1;
      }
   }

   public static record Frame(FirstPersonFilmController controller, Film film, Replay replay, PovCameraClip clip, int filmTick, float replayTick) {
   }
}
