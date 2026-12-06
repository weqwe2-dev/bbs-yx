package Glaxium.POV.hand.editor;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.render.PovViewportMetrics;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIModelKeyframeFactory extends UIKeyframeFactory<String> {
   private final UIButton pickModel;
   private String currentModel;

   public UIModelKeyframeFactory(Keyframe<String> var1, UIKeyframes var2) {
      super(var1, var2);
      this.currentModel = (String)var1.getValue();
      if (this.currentModel == null) {
         this.currentModel = "";
      }

      this.pickModel = new UIButton(IKey.constant(this.getButtonLabel()), this::onPickModelClicked);
      this.scroll.add(this.pickModel);
   }

   private String getButtonLabel() {
      return this.currentModel != null && !this.currentModel.isBlank() ? "Model: " + this.currentModel : "Pick Model";
   }

   private void updateButtonLabel() {
      this.pickModel.label = IKey.constant(this.getButtonLabel());
   }

   private void onPickModelClicked(UIButton var1) {
      ModelForm var3 = new ModelForm();
      if (this.currentModel != null && !this.currentModel.isBlank()) {
         var3.model.set(this.currentModel);
      }

      Object var4 = null;
      UIFilmPanel var5 = PovViewportMetrics.resolveFilmPanel();
      if (var5 != null) {
         var4 = var5;
      } else if (this.getRoot() != null) {
         var4 = this.getParentContainer();
      }

      if (var4 == null) {
         var4 = this.getParent();
      }

      if (var4 == null) {
         var4 = this;
      }

      UIFormPalette var2;
      if ((var2 = UIFormPalette.open((UIElement)var4, false, var3, var2x -> {
         if (var2x != null) {
            if (FormUtils.getRoot(var2x) instanceof ModelForm var4x) {
               String var5x = var4x.model.get();
               if (var5x != null && !var5x.isBlank()) {
                  this.setModel(var5x);
                  UIFilmPanelPovAccess var6;
                  UIPovEditor var7;
                  if (var5 instanceof UIFilmPanelPovAccess && (var7 = (var6 = (UIFilmPanelPovAccess)var5).bbsPov$getEditor()) != null) {
                     var7.refreshSheets(false);
                  }
               }
            }
         }
      })) != null) {
         var2.updatable();
      }
   }

   private void setModel(String var1) {
      this.currentModel = var1 == null ? "" : var1;
      this.setValue(this.currentModel);
      this.updateButtonLabel();
   }

   @Override
   public void update() {
      super.update();
      String var1 = this.keyframe.getValue();
      if (var1 != null && !var1.equals(this.currentModel)) {
         this.currentModel = var1;
         this.updateButtonLabel();
      }
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      super.render(var1);
   }
}
