package mchorse.bbs_mod.ui.forms;

import mchorse.bbs_mod.ui.framework.elements.events.UIEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIToggleEditorEvent extends UIEvent<UIFormPalette> {
   public final boolean editing;

   public UIToggleEditorEvent(UIFormPalette element, boolean editing) {
      super(element);
      this.editing = editing;
   }
}
