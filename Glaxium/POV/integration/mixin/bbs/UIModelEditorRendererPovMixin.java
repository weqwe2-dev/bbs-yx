package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.integration.access.bbs.IGizmoDragFirstPerson;
import mchorse.bbs_mod.ui.model_editor.ModelSlotTarget;
import mchorse.bbs_mod.ui.model_editor.UIModelEditorRenderer;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIModelEditorRenderer.class},
   remap = false
)
public abstract class UIModelEditorRendererPovMixin {
   @Shadow
   private Matrix4f boneMatrix(ModelSlotTarget var1) {
      return null;
   }

   @Inject(
      method = {"buildGizmoDrag"},
      at = {@At("RETURN")}
   )
   private void bbsPov$attachFirstPersonPivot(ModelSlotTarget var1, CallbackInfoReturnable<GizmoDrag> var2) {
      GizmoDrag var4 = (GizmoDrag)var2.getReturnValue();
      Matrix4f var3;
      if (var4 != null && var1 != null && var1.kind() != null && var1.kind().firstPerson && (var3 = this.boneMatrix(var1)) != null) {
         ((IGizmoDragFirstPerson)var4).bbsPov$setRotationPivot(var3.getTranslation(new Vector3f()));
      }
   }
}
