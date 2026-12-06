package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.render.PovHandMatrices;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.utils.pose.UIPoseEditor;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIForm.class},
   remap = false
)
public abstract class UIModelFormPovMixin {
   @Shadow
   public Form form;

   @Shadow
   public abstract UIPoseEditor getPoseEditor();

   @Shadow
   public abstract TransformSpace getGizmoSpace();

   @Inject(
      method = {"getOrigin(FLjava/lang/String;Lmchorse/bbs_mod/ui/framework/elements/input/drag/TransformSpace;)Lorg/joml/Matrix4f;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getHandOrigin(float var1, String var2, TransformSpace var3, CallbackInfoReturnable<Matrix4f> var4) {
      if (UIPovHandEditor.isActive()) {
         UIPovHandEditor var5 = UIPovHandEditor.getActive();
         if (var5 != null) {
            Form var6 = this.form;
            Form var7 = var5.getRootForm();
            boolean var8 = var3 != null && var3.placesOnOwnFrame();
            if (var6 == var7) {
               UIPoseEditor var20 = this.getPoseEditor();
               String var21 = var20 != null ? var20.groups.list.getCurrentFirst() : null;
               if (var21 != null && !var21.isEmpty()) {
                  Matrix4f var22 = var8 ? PovHandMatrices.getFull(var21) : PovHandMatrices.getOrigin(var21);
                  if (var22 != null) {
                     var4.setReturnValue(new Matrix4f(var22));
                  }
               }
            } else {
               BodyPart var9 = UIPovHandEditor.findBodyPart(var6);
               if (var9 != null) {
                  UIPoseEditor var10 = this.getPoseEditor();
                  String var11 = var10 != null ? var10.groups.list.getCurrentFirst() : null;
                  int var12 = UIPovHandEditor.findBodyPartIndex(var6);
                  String var13 = FormUtils.getPath(var6);
                  String var14 = (var13 != null && !var13.isEmpty() ? var13 : String.valueOf(var12 >= 0 ? var12 : (var9.getId() != null ? var9.getId() : "")))
                     + (var11 != null && !var11.isEmpty() ? "/" + var11 : "");
                  String var15 = (var12 >= 0 ? String.valueOf(var12) : "") + (var11 != null && !var11.isEmpty() ? "/" + var11 : "");
                  String var16 = (var9.getId() != null ? var9.getId() : "") + (var11 != null && !var11.isEmpty() ? "/" + var11 : "");
                  Matrix4f var17 = PovHandMatrices.getForSpace(var14, var3);
                  if (var17 == null) {
                     var17 = PovHandMatrices.getForSpace(var15, var3);
                  }

                  if (var17 == null) {
                     var17 = PovHandMatrices.getForSpace(var16, var3);
                  }

                  if (var17 == null) {
                     var17 = var8 ? PovHandMatrices.getFull(var14) : PovHandMatrices.getOrigin(var14);
                     if (var17 == null) {
                        var17 = var8 ? PovHandMatrices.getFull(var15) : PovHandMatrices.getOrigin(var15);
                     }

                     if (var17 == null) {
                        var17 = var8 ? PovHandMatrices.getFull(var16) : PovHandMatrices.getOrigin(var16);
                     }
                  }

                  label122:
                  if (var17 == null) {
                     Matrix4f var18 = UIPovHandEditor.getBodyPartBase(var9);
                     if (var6 instanceof ModelForm var19 && var11 != null && !var11.isEmpty()) {
                        var17 = UIPovHandEditor.getBodyPartBoneMatrix(var19, var11, var8, var18);
                        break label122;
                     }

                     var17 = var8 ? var18 : UIPovHandEditor.getBodyPartParent(var9);
                  }

                  if (var17 != null) {
                     var4.setReturnValue(new Matrix4f(var17));
                  }
               }
            }
         }
      }
   }
}
