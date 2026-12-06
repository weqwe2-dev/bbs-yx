package mchorse.bbs_mod.mixin.client.emotecraft;

import mchorse.bbs_mod.coop.ui.UICoOpOverlayPanel;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.dashboard.panels.UIDashboardPanels;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.supporters.UISupportersOverlayPanel;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIDashboard.class},
   remap = false
)
public class MixinUIDashboard {
   @Shadow
   private UIDashboardPanels panels;
   @Unique
   private UIIcon bbsMsSupportersIcon;
   @Unique
   private UIIcon bbsMsCoOpIcon;

   @Inject(
      method = {"<init>()V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void onInitTail(CallbackInfo var1) {
      if (this.panels != null) {
         UIDashboard var2 = (UIDashboard)this;
         if (this.bbsMsCoOpIcon == null) {
            this.bbsMsCoOpIcon = new UIIcon(Icons.USER, var1x -> UICoOpOverlayPanel.open(var2.context)).iconColor(-854536).hoverColor(-6736897);
            this.panels.pin(this.bbsMsCoOpIcon, IKey.constant("BBS Co-Op Filmmaking Studio"));
         }

         if (this.bbsMsSupportersIcon == null) {
            this.bbsMsSupportersIcon = new UIIcon(Icons.HEART, var1x -> UISupportersOverlayPanel.open(var2.context)).iconColor(-854536).hoverColor(-38015);
            this.panels.pin(this.bbsMsSupportersIcon, IKey.constant("BBS MS Supporters & Credits"));
         }
      }
   }
}
