package mchorse.bbs_mod.ui.utils.resizers;

import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IResizer {
   default void preApply(Area area) {
   }

   default void apply(Area area) {
   }

   default void postApply(Area area) {
   }

   default void add(UIElement parent, UIElement child) {
   }

   default void remove(UIElement parent, UIElement child) {
   }

   default int getX() {
      return 0;
   }

   default int getY() {
      return 0;
   }

   default int getW() {
      return 0;
   }

   default int getH() {
      return 0;
   }
}
