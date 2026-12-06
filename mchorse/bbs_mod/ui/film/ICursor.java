package mchorse.bbs_mod.ui.film;

import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ICursor {
   int getCursor();

   void setCursor(int var1);

   default boolean isRunning() {
      return false;
   }

   default float getTimelineCursor(float transition) {
      return this.isRunning() && BBSSettings.editorSnapToTicks.get() ? (float)this.getCursor() : this.getCursor(transition);
   }

   default float getCursor(float transition) {
      return (float)this.getCursor();
   }

   default void setCursor(float tick) {
      this.setCursor(Math.round(tick));
   }

   default float getKeyframeCursor(float transition) {
      return BBSSettings.editorSnapToTicks.get() ? (float)this.getCursor() : this.getCursor(transition);
   }
}
