package Glaxium.POV.actions.screeneffect.editor;

import Glaxium.POV.bodypart.PovBodyPartFolderSheet;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public final class ScreenEffectFolderSheet extends PovBodyPartFolderSheet {
   public ScreenEffectFolderSheet(String var1, IKey var2, int var3) {
      super(var1, var2, new KeyframeChannel<>(var1, KeyframeFactories.BOOLEAN));
      this.color = var3;
   }

   public ScreenEffectFolderSheet(String var1, IKey var2, KeyframeChannel<?> var3) {
      super(var1, var2, var3 != null ? var3 : new KeyframeChannel<>(var1, KeyframeFactories.BOOLEAN));
   }
}
