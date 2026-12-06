package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.editor.HandBoneHierarchy;
import Glaxium.POV.hand.editor.HandBoneUtils;
import java.util.Collection;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.ui.utils.bones.UIBonePickerContextMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   value = {UIBonePickerContextMenu.class},
   remap = false
)
public class UIBonePickerContextMenuPovMixin {
   @ModifyVariable(
      method = {"bones"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private IBoneHierarchy bbsPov$filterModel(IBoneHierarchy var1) {
      ModelForm var2;
      ModelInstance var3;
      Form var4;
      UIPovHandEditor var5;
      if (UIPovHandEditor.isActive()
         && var1 != null
         && (var5 = UIPovHandEditor.getActive()) != null
         && (var4 = var5.getRootForm()) instanceof ModelForm
         && (var3 = ModelFormRenderer.getModel(var2 = (ModelForm)var4)) != null
         && var3.getModel() == var1) {
         HandBoneUtils.HandBones var6 = HandBoneUtils.collect(var3);
         return new HandBoneHierarchy(var1, var6);
      } else {
         return var1;
      }
   }

   @ModifyVariable(
      method = {"bones"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private Collection<String> bbsPov$filterHandBones(Collection<String> var1, IBoneHierarchy var2) {
      return UIPovHandEditor.isActive() ? null : var1;
   }
}
