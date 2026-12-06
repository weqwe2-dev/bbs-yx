package mchorse.bbs_mod.mixin.client.emotecraft;

import java.util.List;
import mchorse.bbs_mod.coop.ui.UICoOpOverlayPanel;
import mchorse.bbs_mod.emotecraft.EmoteLibrary;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.dashboard.panels.landing.UILandingRow;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.onboarding.welcome.UINextStepsPage;
import mchorse.bbs_mod.ui.onboarding.welcome.UIWelcomeOverlayPanel;
import mchorse.bbs_mod.ui.supporters.UISupportersOverlayPanel;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UINextStepsPage.class},
   remap = false
)
public class MixinUINextStepsPage {
   @Inject(
      method = {"<init>(Lmchorse/bbs_mod/ui/onboarding/welcome/UIWelcomeOverlayPanel;)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void onInitTail(UIWelcomeOverlayPanel var1, CallbackInfo var2) {
      UIElement var3 = ((IWelcomePageAccessor)this).bbsMsGetBody();
      if (var3 != null) {
         List var4 = var3.getChildren();

         for (int var5 = 0; !var4.isEmpty() && var4.get(0) instanceof UILandingRow && var5 < 3; var5++) {
            var3.remove((IUIElement)var4.get(0));
         }

         IUIElement var6 = var4.isEmpty() ? null : (IUIElement)var4.get(0);
         UIElement var7 = (UIElement)this;
         UILandingRow var8 = new UILandingRow(Icons.USER, IKey.constant("Co-Op Studio & Friends"), var1x -> UICoOpOverlayPanel.open(var7.getContext()))
            .accent();
         var8.tooltip(IKey.constant("Multiplayer Filmmaking, Crew & Friends"), Direction.RIGHT);
         UILandingRow var9 = new UILandingRow(
            Icons.YOUTUBE, IKey.constant("AtroChaos (YouTube)"), var0 -> UIUtils.openWebLink("https://www.youtube.com/@AtroChaosMC")
         );
         var9.tooltip(IKey.constant("Watch BBS MS & Emotecraft showcase videos"), Direction.RIGHT);
         UILandingRow var10 = new UILandingRow(Icons.HEART, IKey.constant("Supporters & Credits"), var1x -> UISupportersOverlayPanel.open(var7.getContext()))
            .accent();
         var10.tooltip(IKey.constant("View BBS MS creator & supporter cards"), Direction.RIGHT);
         UILandingRow var11 = new UILandingRow(
            Icons.FOLDER, IKey.constant("Open Emotes Folder"), var0 -> UIUtils.openFolder(EmoteLibrary.getPrimaryEmotesDir())
         );
         var11.tooltip(IKey.constant("Browse local .emotecraft animations"), Direction.RIGHT);
         UILandingRow[] var12 = new UILandingRow[]{var8, var9, var10, var11};
         if (var6 != null) {
            for (UILandingRow var16 : var12) {
               var3.addBefore(var6, var16);
            }
         } else {
            var3.add(var12);
         }
      }
   }
}
