package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.integration.access.bbs.UIReplaysListPanelPovAccess;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplayList;
import mchorse.bbs_mod.ui.film.replays.UIReplaysListPanel;
import mchorse.bbs_mod.ui.forms.editors.UIForms;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIReplaysListPanel.class},
   remap = false
)
public abstract class UIReplaysListPanelPovMixin extends UIElement implements UIReplaysListPanelPovAccess {
   @Shadow
   @Final
   public UIElement content;
   @Shadow
   @Final
   public UIElement bar;
   @Shadow
   @Final
   public UIReplayList replays;
   @Shadow
   private UIFilmPanel filmPanel;
   @Shadow
   private Replay bodyPartsReplay;
   @Shadow
   @Final
   public UIForms bodyParts;
   @Shadow
   @Final
   private UISection bodyPartsSection;
   @Unique
   private UIForms bbsPov$povBodyParts;
   @Unique
   private UISection bbsPov$povBodyPartsSection;
   @Unique
   private boolean bbsPov$povActive;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsPov$init(UIFilmPanel var1, Consumer<List<Replay>> var2, Consumer<Form> var3, Consumer<String> var4, CallbackInfo var5) {
      this.bbsPov$povBodyParts = new UIForms(var1x -> {
         if (!var1x.isEmpty()) {
            String var4x = var1x.get(0).getPath();
            UIFilmPanel var5x = this.filmPanel;
            UIFilmPanelPovAccess var2x;
            UIPovEditor var3x;
            if (var5x instanceof UIFilmPanelPovAccess && (var3x = (var2x = (UIFilmPanelPovAccess)var5x).bbsPov$getEditor()) != null) {
               var3x.selectBodyPart(var4x);
            }
         }
      });
      this.bbsPov$povBodyPartsSection = new UISection(IKey.constant("POV Body parts"));
      this.bbsPov$povBodyPartsSection.fields.add(this.bbsPov$povBodyParts);
      this.bbsPov$povBodyPartsSection.setExpanded(false);
      byte var6 = 3;
      this.bbsPov$povBodyPartsSection.relative(this.content).x(var6).y(1.0F, -var6).w(1.0F, -var6 * 2).anchorY(1.0F);
      this.bbsPov$povBodyPartsSection.setVisible(false);
      this.content.addAfter(this.bodyPartsSection, this.bbsPov$povBodyPartsSection);
   }

   @Inject(
      method = {"setBodyPartsReplay"},
      at = {@At("TAIL")}
   )
   private void bbsPov$updatePovBodyParts(Replay var1, String var2, CallbackInfoReturnable<String> var3) {
      if (this.bbsPov$povBodyParts != null) {
         if (var1 != null) {
            ReplayKeyframes var7 = var1.keyframes;
            if (var1.keyframes instanceof ReplayKeyframesPovAccess) {
               ReplayKeyframesPovAccess var8 = (ReplayKeyframesPovAccess)var7;
               RecordedHandData var9 = var8.bbsPov$getHand();
               Form var6 = var9 != null && var9.baseForm.get() != null ? var9.baseForm.get() : var1.form.get();
               if (var6 == null) {
                  this.bbsPov$povBodyParts.clear();
                  return;
               }

               this.bbsPov$povBodyParts.setForm(var6);
               UIFilmPanel var11 = this.filmPanel;
               UIFilmPanelPovAccess var4;
               UIPovEditor var5;
               if (var11 instanceof UIFilmPanelPovAccess
                  && (var5 = (var4 = (UIFilmPanelPovAccess)var11).bbsPov$getEditor()) != null
                  && var5.getSelectedBodyPart() != null) {
                  this.bbsPov$povBodyParts.setCurrentPath(var5.getSelectedBodyPart());
               }

               return;
            }
         }

         this.bbsPov$povBodyParts.clear();
      }
   }

   @Inject(
      method = {"resize"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$resize(CallbackInfo var1) {
      var1.cancel();
      boolean var2 = this.bodyPartsReplay != null;
      boolean var3 = this.bbsPov$povActive;
      int var4 = Math.min(160, this.getFlex().getH() / 2);
      int var5 = this.bodyParts.getList().size() * this.bodyParts.scroll.scrollItemSize;
      this.bodyParts.h(Math.max(1, Math.min(var5, var4)));
      if (this.bbsPov$povBodyParts != null) {
         int var6 = this.bbsPov$povBodyParts.getList().size() * this.bbsPov$povBodyParts.scroll.scrollItemSize;
         this.bbsPov$povBodyParts.h(Math.max(1, Math.min(var6, var4)));
      }

      this.bodyPartsSection.setVisible(var2 && !var3);
      if (this.bbsPov$povBodyPartsSection != null) {
         this.bbsPov$povBodyPartsSection.setVisible(var2 && var3);
      }

      UISection var7 = var3 ? this.bbsPov$povBodyPartsSection : this.bodyPartsSection;
      this.replays.hTo(var2 && var7 != null ? var7.area : this.content.area, var2 ? 0.0F : 1.0F);
      super.resize();
   }

   @Override
   public void bbsPov$setPovMode(boolean var1) {
      this.bbsPov$povActive = var1;
      this.resize();
      if (this.content != null) {
         this.content.resize();
      }
   }

   @Override
   public UIForms bbsPov$getPovBodyParts() {
      return this.bbsPov$povBodyParts;
   }
}
