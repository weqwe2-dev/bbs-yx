package mchorse.bbs_mod.ui.framework.elements.utils;

import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IViewportStack {
   void reset();

   Area getViewport();

   void pushViewport(Area var1);

   void popViewport();

   int getShiftX();

   int getShiftY();

   int globalX(int var1);

   int globalY(int var1);

   int localX(int var1);

   int localY(int var1);

   void shiftX(int var1);

   void shiftY(int var1);
}
