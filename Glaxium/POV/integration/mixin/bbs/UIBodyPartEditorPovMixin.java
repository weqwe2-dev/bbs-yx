package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.editor.HandBoneUtils;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.ui.forms.editors.UIBodyPartEditor;
import mchorse.bbs_mod.utils.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIBodyPartEditor.class},
   remap = false
)
public class UIBodyPartEditorPovMixin {
   @Inject(
      method = {"pickBone"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$restrictViewportPickBone(Pair<Form, String> var1, CallbackInfoReturnable<Boolean> var2) {
      ModelForm var4;
      ModelInstance var5;
      Form var6;
      UIPovHandEditor var7;
      if (UIPovHandEditor.isActive()
         && var1 != null
         && (var7 = UIPovHandEditor.getActive()) != null
         && var1.a == var7.getRootForm()
         && (var6 = var7.getRootForm()) instanceof ModelForm
         && (var5 = ModelFormRenderer.getModel(var4 = (ModelForm)var6)) != null
         && !HandBoneUtils.collect(var5).contains((String)var1.b)) {
         var2.setReturnValue(false);
      }
   }
}
