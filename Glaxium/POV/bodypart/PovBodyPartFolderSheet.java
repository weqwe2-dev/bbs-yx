package Glaxium.POV.bodypart;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public class PovBodyPartFolderSheet extends UIKeyframeSheet {
   public PovBodyPartFolderSheet(String var1, IKey var2, KeyframeChannel<?> var3) {
      super(var1, var2, 0, var3, null);
      this.section = new UIKeyframeSheet.Section(var1, var2, null, 0);
   }
}
