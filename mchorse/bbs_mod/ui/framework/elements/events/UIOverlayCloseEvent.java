package mchorse.bbs_mod.ui.framework.elements.events;

import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIOverlayCloseEvent extends UIEvent<UIOverlayPanel> {
   public UIOverlayCloseEvent(UIOverlayPanel element) {
      super(element);
   }
}
