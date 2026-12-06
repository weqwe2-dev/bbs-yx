package mchorse.bbs_mod.ui.framework.elements.events;

import mchorse.bbs_mod.ui.framework.elements.UIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIRemovedEvent extends UIEvent {
   public UIRemovedEvent(UIElement element) {
      super(element);
   }
}
