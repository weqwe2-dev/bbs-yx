package mchorse.bbs_mod.ui.film;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.utils.clips.Clip;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUIClipsDelegate extends ICursor {
   Film getFilm();

   Camera getCamera();

   Clip getClip();

   default String getClipDisplayName(Clip clip) {
      return clip != null ? clip.title.get() : "";
   }

   void pickClip(Clip var1);

   void setFlight(boolean var1);

   boolean isFlying();

   @Override
   boolean isRunning();

   void togglePlayback();

   default void stopPlaybackOnScrub() {
      if (BBSSettings.editorStopPlaybackOnScrub.get() && this.isRunning()) {
         this.togglePlayback();
      }
   }

   boolean canUseKeybinds();

   void fillData();

   void embedView(UIElement var1);

   void markLastUndoNoMerging();

   void editMultiple(ValueInt var1, int var2);

   <T extends BaseValue> void editMultiple(T var1, Consumer<T> var2);
}
