package mchorse.bbs_mod.ui.framework.elements.events;

import mchorse.bbs_mod.ui.framework.elements.input.UINumericInput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITrackpadDragStartEvent extends UIEvent<UINumericInput<?>> {
   public UITrackpadDragStartEvent(UINumericInput<?> element) {
      super(element);
   }
}
