package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.l10n.L10n;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterL10nEvent {
   public final L10n l10n;

   public RegisterL10nEvent(L10n l10n) {
      this.l10n = l10n;
   }
}
