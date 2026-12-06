package mchorse.bbs_mod.ui.framework.elements.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ITextColoring {
   default void setColor(int color) {
      this.setColor(color, true);
   }

   void setColor(int var1, boolean var2);
}
