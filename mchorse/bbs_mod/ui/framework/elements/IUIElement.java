package mchorse.bbs_mod.ui.framework.elements;

import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUIElement {
   default void resize() {
   }

   default boolean isEnabled() {
      return false;
   }

   default boolean isVisible() {
      return true;
   }

   default IUIElement mouseClicked(UIContext context) {
      return null;
   }

   default IUIElement mouseScrolled(UIContext context) {
      return null;
   }

   default IUIElement mouseReleased(UIContext context) {
      return null;
   }

   default IUIElement keyPressed(UIContext context) {
      return null;
   }

   default IUIElement textInput(UIContext context) {
      return null;
   }

   default boolean canBeRendered(Area viewport) {
      return false;
   }

   default void render(UIContext context) {
   }
}
