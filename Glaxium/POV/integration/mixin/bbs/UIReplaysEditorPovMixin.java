package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIReplaysEditor.class},
   remap = false
)
public class UIReplaysEditorPovMixin {
   @Shadow
   private UIFilmPanel filmPanel;

   @Inject(
      method = {"selectBodyPart"},
      at = {@At("HEAD")}
   )
   private void bbsPov$onSelectBodyPart(String var1, CallbackInfo var2) {
      UIFilmPanel var5 = this.filmPanel;
      UIPovEditor var3;
      UIFilmPanelPovAccess var4;
      if (var5 instanceof UIFilmPanelPovAccess && (var4 = (UIFilmPanelPovAccess)var5).bbsPov$isPovActive() && (var3 = var4.bbsPov$getEditor()) != null) {
         var3.selectBodyPart(var1);
      }
   }

   @Inject(
      method = {"pickFormBone"},
      at = {@At("HEAD")}
   )
   private void bbsPov$selectOwnerReplayOnPick(Form var1, String var2, boolean var3, CallbackInfo var4) {
      if (var1 != null && this.filmPanel != null && this.filmPanel.getData() != null) {
         UIReplaysEditor var5 = (UIReplaysEditor)this;
         Form var6 = FormUtils.getRoot(var1);
         Film var7 = this.filmPanel.getData();

         for (Replay var9 : var7.replays.getList()) {
            if (var9 != null && var9.form.get() != null) {
               Form var10 = FormUtils.getRoot(var9.form.get());
               if (var9.form.get() == var6 || var10 == var6) {
                  if (var5.getReplay() != var9) {
                     var5.setReplay(var9);
                  }
                  break;
               }
            }
         }
      }
   }

   @Inject(
      method = {"updateChannelsList"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$preventReplayEditorUpdateInPov(CallbackInfo var1) {
      UIFilmPanel var3 = this.filmPanel;
      UIFilmPanelPovAccess var2;
      if (var3 instanceof UIFilmPanelPovAccess && (var2 = (UIFilmPanelPovAccess)var3).bbsPov$isPovActive()) {
         var1.cancel();
      }
   }

   @Inject(
      method = {"collectCuratedSheets"},
      at = {@At("RETURN")}
   )
   private void bbsPov$hideHotbarSlotsInReplayEditor(List<UIKeyframeSheet> var1, CallbackInfo var2) {
      var1.removeIf(var0 -> bbsPov$isPovOwnedReplaySheet(var0.id));
   }

   private static boolean bbsPov$isPovOwnedReplaySheet(String var0) {
      if (!"item_off_hand".equals(var0) && !"selected_slot".equals(var0)) {
         for (int var1 = 0; var1 < 9; var1++) {
            if (ReplayKeyframes.hotbarChannelId(var1).equals(var0)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }
}
