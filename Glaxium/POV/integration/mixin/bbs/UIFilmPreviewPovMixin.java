package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.UIFilmPreview;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {UIFilmPreview.class},
   remap = false
)
public class UIFilmPreviewPovMixin {
   @Shadow
   private UIFilmPanel panel;

   @Redirect(
      method = {"subMouseClicked"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/film/replays/UIReplaysEditor;clickViewport(Lmchorse/bbs_mod/ui/framework/UIContext;Lmchorse/bbs_mod/ui/utils/Area;)Z"
      )}
   )
   private boolean bbsPov$disableReplayEditorPicking(UIReplaysEditor var1, UIContext var2, Area var3) {
      if (this.panel.getController().getPovMode() != 6) {
         return var1.clickViewport(var2, var3);
      } else {
         UIFilmPanel var5 = this.panel;
         UIFilmPanelPovAccess var4;
         return var5 instanceof UIFilmPanelPovAccess
            && (var4 = (UIFilmPanelPovAccess)var5).bbsPov$getEditor() != null
            && var4.bbsPov$getEditor().pickViewport(var2, var3);
      }
   }
}
