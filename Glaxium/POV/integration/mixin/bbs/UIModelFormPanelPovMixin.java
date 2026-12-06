package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovHandEditor;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.ui.forms.editors.panels.UIModelFormPanel;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIModelPoseEditor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIModelFormPanel.class},
   remap = false
)
public class UIModelFormPanelPovMixin {
   @Shadow
   public UIModelPoseEditor poseEditor;

   @Inject(
      method = {"startEdit(Lmchorse/bbs_mod/forms/forms/ModelForm;)V"},
      at = {@At("TAIL")}
   )
   private void bbsPov$filterPoseEditor(ModelForm var1, CallbackInfo var2) {
      if (UIPovHandEditor.isActive()) {
         UIPovHandEditor var4 = UIPovHandEditor.getActive();
         boolean var3 = var4 != null && var1 == var4.getRootForm();
         if (var3) {
            if (((UIModelFormPanel)this).shapeKeysSection != null) {
               ((UIModelFormPanel)this).shapeKeysSection.removeFromParent();
               ((UIModelFormPanel)this).options.resize();
            }

            UIPovHandEditor.filterModelPoseEditor(this.poseEditor, var1);
         } else {
            ModelInstance var6 = ModelFormRenderer.getModel(var1);
            if (var6 != null && var6.getModel() != null) {
               this.poseEditor.fillGroups(var6.getModel(), var6.getFlippedParts(), false, null);
            }
         }
      }
   }
}
