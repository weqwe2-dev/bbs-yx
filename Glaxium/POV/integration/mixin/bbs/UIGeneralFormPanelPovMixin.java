package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.replay.PovReplaySettings;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.overlays.UIKeyframeSheetFilterOverlayPanel;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.panels.UIFormPanel;
import mchorse.bbs_mod.ui.forms.editors.panels.UIGeneralFormPanel;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIGeneralFormPanel.class},
   remap = false
)
public abstract class UIGeneralFormPanelPovMixin extends UIFormPanel {
   @Shadow
   public UIPropTransform transform;
   @Shadow
   public UIToggle hitbox;
   @Shadow
   public UITrackpad hp;

   public UIGeneralFormPanelPovMixin(UIForm var1) {
      super(var1);
   }

   @Inject(
      method = {"startEdit"},
      at = {@At("TAIL")}
   )
   private void bbsPov$hideSectionsInPov(Form var1, CallbackInfo var2) {
      boolean var6 = UIPovHandEditor.isActive();
      UIPovEditor var3;
      UIFilmPanelPovAccess var4;
      UIFilmPanel var5;
      if (!var6
         && (var5 = PovReplaySettings.getFilmPanel()) instanceof UIFilmPanelPovAccess
         && (var4 = (UIFilmPanelPovAccess)var5).bbsPov$isPovActive()
         && (var3 = var4.bbsPov$getEditor()) != null
         && var3.getSection() == UIPovEditor.Section.HAND
         && var1 == var3.getHandEditorForm()) {
         var6 = true;
      }

      if (this.options != null) {
         UISection var8 = this.transform != null ? this.transform.getParent(UISection.class) : null;
         UISection var9 = this.hitbox != null ? this.hitbox.getParent(UISection.class) : null;
         UISection var7 = this.hp != null ? this.hp.getParent(UISection.class) : null;
         if (var8 != null) {
            var8.setVisible(!var6);
         }

         if (var9 != null) {
            var9.setVisible(!var6);
         }

         if (var7 != null) {
            var7.setVisible(!var6);
         }

         this.options.resize();
      }
   }

   @Inject(
      method = {"openTrackFilter"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$openTrackFilter(CallbackInfo var1) {
      if (this.form != null) {
         boolean var2 = UIPovHandEditor.isActive();
         UIFilmPanel var3 = PovReplaySettings.getFilmPanel();
         UIPovEditor var4 = null;
         if (var3 instanceof UIFilmPanelPovAccess var5) {
            var4 = var5.bbsPov$getEditor();
         }

         if (var2 || var4 != null && var4.isPoseGizmoSection()) {
            var1.cancel();
            this.openFormTrackFilter(this.form, var4);
         }
      }
   }

   private void openFormTrackFilter(Form var1, UIPovEditor var2) {
      Set var3 = var1.disabledTracks.get();
      LinkedHashSet var4 = new LinkedHashSet();
      HashMap var5 = new HashMap();

      for (TrackDescriptor var7 : TrackCatalog.of(var1)) {
         var4.add(var7.filterKey());
         var5.put(var7.filterKey(), var7.color());
      }

      UIKeyframeSheetFilterOverlayPanel var8 = new UIKeyframeSheetFilterOverlayPanel(var3, var4, var5);
      UIOverlay.addOverlay(this.getContext(), var8, 240, 0.9F);
      var8.onClose(var3x -> {
         var1.disabledTracks.set(var3);
         if (var2 != null) {
            var2.refreshSheets(false);
         }
      });
   }
}
