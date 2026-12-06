package Glaxium.POV.playback;

import Glaxium.POV.integration.access.bbs.BBSModClientAccess;
import Glaxium.POV.integration.access.bbs.FilmsPovAccess;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.Films;
import net.minecraft.class_304;
import net.minecraft.class_310;

public final class PovPlaybackInput {
   private PovPlaybackInput() {
   }

   public static boolean isWorldPlaybackRunning() {
      Films var0 = BBSModClient.getFilms();
      if (var0 == null) {
         return false;
      } else {
         List var1 = ((FilmsPovAccess)var0).bbsPov$getControllers();
         if (var1 != null) {
            for (BaseFilmController var3 : var1) {
               if (!var3.hasFinished()) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static boolean isLocked() {
      Films var0 = BBSModClient.getFilms();
      return var0 != null && var0.getRecorder() == null ? PovPlaybackContext.getActive() != null : false;
   }

   public static boolean isAllowed(int var0, int var1) {
      try {
         class_304 var2 = BBSModClientAccess.bbsPov$getKeyPlayFilm();
         if (var2 != null && var2.method_1417(var0, var1)) {
            return true;
         }

         class_304 var3 = BBSModClientAccess.bbsPov$getKeyRecordVideo();
         if (var3 != null && var3.method_1417(var0, var1)) {
            return true;
         }

         class_310 var4 = class_310.method_1551();
         if (var4 != null && var4.field_1690 != null && var4.field_1690.field_1824 != null && var4.field_1690.field_1824.method_1417(var0, var1)) {
            return true;
         }
      } catch (Throwable var5) {
      }

      return var0 == 345 || var0 == 293 || var0 == 294;
   }
}
