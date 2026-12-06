package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.render.PovHandMatrices;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.forms.UIModelForm;
import mchorse.bbs_mod.ui.framework.elements.utils.UIModelRenderer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIModelRenderer.class},
   remap = false
)
public class UIModelRendererPovMixin {
   @Inject(
      method = {"setupPosition"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$setupPosition(CallbackInfo var1) {
      if (UIPovHandEditor.isActive()) {
         UIModelRenderer var2 = (UIModelRenderer)this;
         var2.camera.position.set(0.0, 0.0, 0.0);
         var1.cancel();
      }
   }

   @Inject(
      method = {"getSceneAxes"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getPovSceneAxes(CallbackInfoReturnable<Matrix3f> var1) {
      UIForm var2;
      UIPovHandEditor var3;
      if (UIPovHandEditor.isActive()
         && (var3 = UIPovHandEditor.getActive()) != null
         && var3.getFormEditor() != null
         && (var2 = var3.getFormEditor().editor) instanceof UIModelForm) {
         UIModelForm var4 = (UIModelForm)var2;
         if (var4.modelPanel != null && var4.modelPanel.poseEditor != null) {
            if (var4.form == var3.getRootForm()) {
               String var6 = var4.modelPanel.poseEditor.groups.list.getCurrentFirst();
               Matrix3f var5;
               if (var6 != null && !var6.isEmpty() && (var5 = PovHandMatrices.getGlobalBasis(var6)) != null) {
                  var1.setReturnValue(new Matrix3f(var5));
               }
            } else {
               BodyPart var7 = UIPovHandEditor.findBodyPart(var4.form);
               if (var7 != null) {
                  Matrix4f var8 = UIPovHandEditor.getBodyPartBase(var7);
                  var1.setReturnValue(var8.get3x3(new Matrix3f()));
               }
            }
         }
      }
   }
}
