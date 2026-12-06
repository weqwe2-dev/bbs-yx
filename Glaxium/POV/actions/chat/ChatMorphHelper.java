package Glaxium.POV.actions.chat;

import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.recording.PovRecordingSession;
import Glaxium.POV.replay.PovReplaySettings;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import net.minecraft.class_1657;

public final class ChatMorphHelper {
   private ChatMorphHelper() {
   }

   public static String getPlayerMorphName(class_1657 var0) {
      if (var0 == null) {
         return null;
      } else {
         try {
            Morph var1 = Morph.getMorph(var0);
            if (var1 != null && var1.getForm() != null) {
               Form var2 = var1.getForm();
               if (var2.name.get() != null && !var2.name.get().trim().isEmpty()) {
                  return var2.name.get().trim();
               }

               if (var2 instanceof ModelForm var3) {
                  String var4 = var3.model.get();
                  if (var4 != null && !var4.trim().isEmpty()) {
                     return var4.trim();
                  }
               }

               if (var2.getId() != null && !var2.getId().trim().isEmpty()) {
                  return var2.getId().trim();
               }
            }
         } catch (Throwable var5) {
         }

         return null;
      }
   }

   public static String getReplayName(Replay var0) {
      if (var0 == null) {
         return null;
      } else if (var0.label.get() != null && !var0.label.get().trim().isEmpty()) {
         return var0.label.get().trim();
      } else if (var0.nameTag.get() != null && !var0.nameTag.get().trim().isEmpty()) {
         return var0.nameTag.get().trim();
      } else {
         if (var0.form.get() != null) {
            Form var1 = var0.form.get();
            if (var1.name.get() != null && !var1.name.get().trim().isEmpty()) {
               return var1.name.get().trim();
            }

            if (var1 instanceof ModelForm var2) {
               String var3 = var2.model.get();
               if (var3 != null && !var3.trim().isEmpty()) {
                  return var3.trim();
               }
            }

            if (var1.getId() != null && !var1.getId().trim().isEmpty()) {
               return var1.getId().trim();
            }
         }

         return null;
      }
   }

   public static String getActiveReplayName() {
      try {
         PovRecordingSession var2 = PovRecordingSession.getCurrent();
         String var0;
         Replay var1;
         if (var2 != null && (var1 = var2.getReplay()) != null && (var0 = getReplayName(var1)) != null && !var0.isEmpty()) {
            return var0;
         }

         PovPlaybackContext.Frame var3 = PovPlaybackContext.getActive();
         if (var3 != null && var3.replay() != null && (var0 = getReplayName(var3.replay())) != null && !var0.isEmpty()) {
            return var0;
         }

         UIFilmPanel var4 = PovReplaySettings.getFilmPanel();
         if (var4 != null && var4.replayEditor != null) {
            Replay var5 = var4.replayEditor.getReplay();
            return getReplayName(var5);
         }
      } catch (Throwable var6) {
      }

      return null;
   }

   public static List<String> getAllFilmReplayNames() {
      ArrayList var0 = new ArrayList();

      try {
         Film var3 = null;
         PovRecordingSession var4 = PovRecordingSession.getCurrent();
         if (var4 != null) {
            var3 = var4.getFilm();
         }

         PovPlaybackContext.Frame var2;
         if (var3 == null && (var2 = PovPlaybackContext.getActive()) != null) {
            var3 = var2.film();
         }

         UIFilmPanel var1;
         if (var3 == null && (var1 = PovReplaySettings.getFilmPanel()) != null) {
            var3 = var1.getData();
         }

         if (var3 != null && var3.replays != null) {
            for (Replay var6 : var3.replays.getList()) {
               String var7 = getReplayName(var6);
               if (var7 != null && !var7.isEmpty() && !var0.contains(var7)) {
                  var0.add(var7);
               }
            }
         }
      } catch (Throwable var8) {
      }

      return var0;
   }
}
