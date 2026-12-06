package mchorse.bbs_mod.mixin.client.coop;

import mchorse.bbs_mod.coop.ui.CoOpCursorRenderer;
import mchorse.bbs_mod.coop.ui.UICoOpOverlayPanel;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIFilmPanel.class},
   remap = false
)
public abstract class MixinUIFilmPanelCoOp {
   @Inject(
      method = {"<init>(Lmchorse/bbs_mod/ui/dashboard/UIDashboard;)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void bbsCoOp$addCoOpButton(UIDashboard var1, CallbackInfo var2) {
      UIFilmPanel var3 = (UIFilmPanel)this;
      UIIcon var4 = new UIIcon(Icons.USER, var1x -> UICoOpOverlayPanel.open(var3.getContext()));
      var4.tooltip(IKey.constant("BBS Co-Op Filmmaking Studio"));
      var3.actions().common(var4);
   }

   @Inject(
      method = {"render(Lmchorse/bbs_mod/ui/framework/UIContext;)V"},
      at = {@At("TAIL")}
   )
   private void bbsCoOp$renderAndSyncCursors(UIContext var1, CallbackInfo var2) {
      CoOpCursorRenderer.renderAndSync((UIFilmPanel)this, var1);
   }
}
