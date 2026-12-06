package mchorse.bbs_mod.ui.utils.context;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum MenuVerb {
   BACK(Icons.ARROW_LEFT, UIKeys.GENERAL_BACK, MenuVerb.Slot.NAVIGATE),
   ADD(Icons.ADD, UIKeys.GENERAL_ADD, MenuVerb.Slot.CREATE),
   REMOVE(Icons.REMOVE, UIKeys.GENERAL_REMOVE, MenuVerb.Slot.DESTROY),
   COPY(Icons.COPY, UIKeys.GENERAL_COPY, MenuVerb.Slot.CLIPBOARD),
   PASTE(Icons.PASTE, UIKeys.GENERAL_PASTE, MenuVerb.Slot.CLIPBOARD),
   RESET(Icons.REFRESH, UIKeys.GENERAL_RESET, MenuVerb.Slot.DESTROY),
   SAVE(Icons.SAVED, UIKeys.GENERAL_SAVE, MenuVerb.Slot.COMMON),
   PRESETS(Icons.MORE, UIKeys.GENERAL_PRESETS, MenuVerb.Slot.COMMON);

   public final Icon icon;
   public final IKey label;
   public final MenuVerb.Slot slot;

   private MenuVerb(Icon icon, IKey label, MenuVerb.Slot slot) {
      this.icon = icon;
      this.label = label;
      this.slot = slot;
   }

   @Environment(EnvType.CLIENT)
   public static enum Slot {
      NAVIGATE,
      CREATE,
      DESTROY,
      CLIPBOARD,
      COMMON;

      public boolean isDestructive() {
         return this == DESTROY;
      }
   }
}
