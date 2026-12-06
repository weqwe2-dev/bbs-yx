package mchorse.bbs_mod.ui.framework.elements;

import mchorse.bbs_mod.ui.framework.UIContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IFocusedUIElement {
   boolean isFocused();

   void focus(UIContext var1);

   void unfocus(UIContext var1);

   void selectAll(UIContext var1);

   void unselect(UIContext var1);
}
