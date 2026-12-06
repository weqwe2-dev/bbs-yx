package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.bodypart.PovBodyPartGizmoDrag;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.render.PovHandMatrices;
import java.util.function.Supplier;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.ui.forms.editors.UIBodyPartEditor;
import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.forms.editors.UIForms;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.forms.UIModelForm;
import mchorse.bbs_mod.ui.forms.editors.utils.UIPickableFormRenderer;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIFormEditor.class},
   remap = false
)
public abstract class UIFormEditorPovMixin {
   @Shadow
   public UIForm editor;
   @Shadow
   public UIPickableFormRenderer renderer;
   @Shadow
   public UIBodyPartEditor bodyPartEditor;
   @Shadow
   public UIForms formsList;

   @Shadow
   public abstract boolean isBodyPartGizmoMode();

   @Shadow
   public abstract TransformSpace getGizmoSpace();

   @Inject(
      method = {"buildGizmoDrag"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$buildPovHandGizmoDrag(UIPropTransform var1, float var2, CallbackInfoReturnable<GizmoDrag> var3) {
      if (UIPovHandEditor.isActive() && var1 != null && var1.getTransform() != null) {
         UIPovHandEditor var5 = UIPovHandEditor.getActive();
         if (var5 != null) {
            UIForms.FormEntry var4;
            if (this.isBodyPartGizmoMode() && this.formsList != null && (var4 = this.formsList.getCurrentFirst()) != null && var4.part != null) {
               int var34 = UIPovHandEditor.findBodyPartIndex(var4.part.getForm());
               String var36 = FormUtils.getPath(var4.part.getForm());
               String var38 = var36 != null && !var36.isEmpty() ? var36 : String.valueOf(var34 >= 0 ? var34 : 0);
               String var40 = var34 >= 0 ? String.valueOf(var34) : "";
               String var42 = var4.part.getId() != null ? var4.part.getId() : "";
               Transform var44 = var1.getTransform();
               Transform var46 = var44.copy();
               Matrix4f var48 = PovHandMatrices.getFull(var38);
               if (var48 == null && !var40.isEmpty()) {
                  var48 = PovHandMatrices.getFull(var40);
               }

               if (var48 == null && !var42.isEmpty()) {
                  var48 = PovHandMatrices.getFull(var42);
               }

               Matrix4f var50 = UIPovHandEditor.getBodyPartParent(var4.part);
               Matrix4f var52 = UIPovHandEditor.getBodyPartBase(var4.part);
               Matrix4f var54 = PovHandMatrices.evaluateFull(var38, var46, var44);
               if (var54 == null && !var40.isEmpty()) {
                  var54 = PovHandMatrices.evaluateFull(var40, var46, var44);
               }

               if (var54 == null && !var42.isEmpty()) {
                  var54 = PovHandMatrices.evaluateFull(var42, var46, var44);
               }

               if (var54 == null) {
                  var54 = var52;
               }

               if (var54 != null) {
                  var48 = var54;
               }

               Camera var56 = this.renderer.camera;
               Area var58 = var5.getGapArea();
               Vector3d var60 = var48 == null ? new Vector3d(0.0, 0.0, -1.0) : new Vector3d(var48.getTranslation(new Vector3f()));
               GizmoDrag var61 = new PovBodyPartGizmoDrag().setup(var56, var58, var60);
               bbsPov$configureBodyPartDrag(var61, var60);
               Matrix4f var62 = var48 == null ? new Matrix4f().translation(0.0F, 0.0F, -1.0F) : new Matrix4f(var48);
               Supplier var63 = () -> {
                  Matrix4f var7x = PovHandMatrices.evaluateFull(var38, var46, var44);
                  if (var7x == null && !var40.isEmpty()) {
                     var7x = PovHandMatrices.evaluateFull(var40, var46, var44);
                  }

                  if (var7x == null && !var42.isEmpty()) {
                     var7x = PovHandMatrices.evaluateFull(var42, var46, var44);
                  }

                  if (var7x == null) {
                     Matrix4f var8x = new Matrix4f(var50);
                     if (var44 != null) {
                        Matrix4f var9x = new Matrix4f();
                        var44.setupMatrix(var9x);
                        var8x.mul(var9x);
                     }

                     var7x = var8x;
                  }

                  return var7x == null ? new Matrix4f(var62) : var7x;
               };
               TransformSpace var64 = var1.getSpace();
               Matrix3f var65 = PovHandMatrices.getBasisForSpace(var38, var64);
               if (var65 == null && !var40.isEmpty()) {
                  var65 = PovHandMatrices.getBasisForSpace(var40, var64);
               }

               if (var65 == null && !var42.isEmpty()) {
                  var65 = PovHandMatrices.getBasisForSpace(var42, var64);
               }

               Matrix3f var33;
               if ((var33 = PovHandMatrices.getGlobalBasis(var38)) == null && !var40.isEmpty()) {
                  var33 = PovHandMatrices.getGlobalBasis(var40);
               }

               if (var33 == null && !var42.isEmpty()) {
                  var33 = PovHandMatrices.getGlobalBasis(var42);
               }

               if (var65 != null) {
                  var61.gizmoWorldAxes.set(var65);
               }

               if (var33 != null) {
                  var61.setGlobalAxes(var33);
               }

               var61.setRotateAxes(GizmoDrag.computeRotateAxes(var44, var63));
               var61.setJacobian(GizmoDrag.computeTranslateJacobian(var44, () -> ((Matrix4f)var63.get()).getTranslation(new Vector3f())));
               Matrix4f var66 = PovHandMatrices.getForSpace(var38, TransformSpace.LOCAL);
               if (var66 == null && !var40.isEmpty()) {
                  var66 = PovHandMatrices.getForSpace(var40, TransformSpace.LOCAL);
               }

               if (var66 == null && !var42.isEmpty()) {
                  var66 = PovHandMatrices.getForSpace(var42, TransformSpace.LOCAL);
               }

               if (var66 == null) {
                  var66 = var52;
               }

               Matrix4f var32;
               if ((var32 = PovHandMatrices.getForSpace(var38, TransformSpace.PARENT)) == null && !var40.isEmpty()) {
                  var32 = PovHandMatrices.getForSpace(var40, TransformSpace.PARENT);
               }

               if (var32 == null && !var42.isEmpty()) {
                  var32 = PovHandMatrices.getForSpace(var42, TransformSpace.PARENT);
               }

               if (var32 == null) {
                  var32 = var50;
               }

               var61.setFrameAxes(var66, var32);
               var3.setReturnValue(var61);
            } else {
               if (this.editor instanceof UIModelForm var7 && var7.modelPanel != null && var7.modelPanel.poseEditor != null) {
                  String var8 = var7.modelPanel.poseEditor.groups.list.getCurrentFirst();
                  if (var8 == null || var8.isEmpty()) {
                     return;
                  }

                  if (var7.form == var5.getRootForm()) {
                     Matrix4f var9 = PovHandMatrices.getFull(var8);
                     Transform var10 = var1.getTransform();
                     Transform var11 = var10.copy();
                     Matrix4f var12 = PovHandMatrices.evaluateFull(var8, var11, var10);
                     if (var12 != null) {
                        var9 = var12;
                     }

                     Camera var13 = this.renderer.camera;
                     Area var14 = var5.getGapArea();
                     Vector3d var15 = var9 == null ? new Vector3d(0.0, 0.0, -1.0) : new Vector3d(var9.getTranslation(new Vector3f()));
                     GizmoDrag var16 = new PovBodyPartGizmoDrag().setup(var13, var14, var15);
                     bbsPov$configureBodyPartDrag(var16, var15);
                     Matrix4f var17 = var9 == null ? new Matrix4f().translation(0.0F, 0.0F, -1.0F) : new Matrix4f(var9);
                     Supplier var18 = () -> {
                        Matrix4f var4x = PovHandMatrices.evaluateFull(var8, var11, var10);
                        return var4x == null ? new Matrix4f(var17) : var4x;
                     };
                     TransformSpace var19 = var7.getGizmoSpace();
                     Matrix3f var20 = PovHandMatrices.getBasisForSpace(var8, var19);
                     Matrix3f var21 = PovHandMatrices.getGlobalBasis(var8);
                     if (var20 != null) {
                        var16.gizmoWorldAxes.set(var20);
                     }

                     if (var21 != null) {
                        var16.setGlobalAxes(var21);
                     }

                     var16.setRotateAxes(GizmoDrag.computeRotateAxes(var10, var18));
                     var16.setJacobian(GizmoDrag.computeTranslateJacobian(var10, () -> ((Matrix4f)var18.get()).getTranslation(new Vector3f())));
                     var16.setFrameAxes(PovHandMatrices.getForSpace(var8, TransformSpace.LOCAL), PovHandMatrices.getForSpace(var8, TransformSpace.PARENT));
                     var3.setReturnValue(var16);
                  } else if (var7.form != null) {
                     ModelForm var39 = var7.form;
                     BodyPart var41 = UIPovHandEditor.findBodyPart(var7.form);
                     if (var41 == null) {
                        return;
                     }

                     int var43 = UIPovHandEditor.findBodyPartIndex(var7.form);
                     String var45 = FormUtils.getPath(var7.form);
                     String var47 = (
                           var45 != null && !var45.isEmpty() ? var45 : String.valueOf(var43 >= 0 ? var43 : (var41.getId() != null ? var41.getId() : ""))
                        )
                        + "/"
                        + var8;
                     String var49 = (var43 >= 0 ? String.valueOf(var43) : "") + "/" + var8;
                     String var51 = (var41.getId() != null ? var41.getId() : "") + "/" + var8;
                     Matrix4f var53 = PovHandMatrices.getFull(var47);
                     if (var53 == null && !var49.equals(var47)) {
                        var53 = PovHandMatrices.getFull(var49);
                     }

                     if (var53 == null && !var51.equals(var47)) {
                        var53 = PovHandMatrices.getFull(var51);
                     }

                     Transform var55 = var1.getTransform();
                     Transform var57 = var55.copy();
                     Matrix4f var59 = UIPovHandEditor.getBodyPartBase(var41);
                     Matrix4f var22 = PovHandMatrices.evaluateFull(var47, var57, var55);
                     if (var22 == null && !var49.equals(var47)) {
                        var22 = PovHandMatrices.evaluateFull(var49, var57, var55);
                     }

                     if (var22 == null && !var51.equals(var47)) {
                        var22 = PovHandMatrices.evaluateFull(var51, var57, var55);
                     }

                     if (var22 == null) {
                        var22 = UIPovHandEditor.evaluateBodyPartBoneMatrix(var39, var8, var57, var55, var59);
                     }

                     if (var22 != null) {
                        var53 = var22;
                     }

                     Camera var23 = this.renderer.camera;
                     Area var24 = var5.getGapArea();
                     Vector3d var25 = var53 == null ? new Vector3d(0.0, 0.0, -1.0) : new Vector3d(var53.getTranslation(new Vector3f()));
                     GizmoDrag var26 = new PovBodyPartGizmoDrag().setup(var23, var24, var25);
                     bbsPov$configureBodyPartDrag(var26, var25);
                     Matrix4f var27 = var53 == null ? new Matrix4f().translation(0.0F, 0.0F, -1.0F) : new Matrix4f(var53);
                     Supplier var28 = () -> {
                        Matrix4f var9x = PovHandMatrices.evaluateFull(var47, var57, var55);
                        if (var9x == null && !var49.equals(var47)) {
                           var9x = PovHandMatrices.evaluateFull(var49, var57, var55);
                        }

                        if (var9x == null && !var51.equals(var47)) {
                           var9x = PovHandMatrices.evaluateFull(var51, var57, var55);
                        }

                        if (var9x == null) {
                           var9x = UIPovHandEditor.evaluateBodyPartBoneMatrix(var39, var8, var57, var55, var59);
                        }

                        return var9x == null ? new Matrix4f(var27) : var9x;
                     };
                     TransformSpace var29 = var7.getGizmoSpace();
                     Matrix3f var30 = PovHandMatrices.getBasisForSpace(var47, var29);
                     if (var30 == null && !var49.equals(var47)) {
                        var30 = PovHandMatrices.getBasisForSpace(var49, var29);
                     }

                     if (var30 == null && !var51.equals(var47)) {
                        var30 = PovHandMatrices.getBasisForSpace(var51, var29);
                     }

                     Matrix3f var37;
                     if ((var37 = PovHandMatrices.getGlobalBasis(var47)) == null && !var49.equals(var47)) {
                        var37 = PovHandMatrices.getGlobalBasis(var49);
                     }

                     if (var37 == null && !var51.equals(var47)) {
                        var37 = PovHandMatrices.getGlobalBasis(var51);
                     }

                     if (var30 != null) {
                        var26.gizmoWorldAxes.set(var30);
                     }

                     if (var37 != null) {
                        var26.setGlobalAxes(var37);
                     }

                     var26.setRotateAxes(GizmoDrag.computeRotateAxes(var55, var28));
                     var26.setJacobian(GizmoDrag.computeTranslateJacobian(var55, () -> ((Matrix4f)var28.get()).getTranslation(new Vector3f())));
                     Matrix4f var31 = PovHandMatrices.getForSpace(var47, TransformSpace.LOCAL);
                     if (var31 == null && !var49.equals(var47)) {
                        var31 = PovHandMatrices.getForSpace(var49, TransformSpace.LOCAL);
                     }

                     if (var31 == null && !var51.equals(var47)) {
                        var31 = PovHandMatrices.getForSpace(var51, TransformSpace.LOCAL);
                     }

                     if (var31 == null) {
                        var31 = UIPovHandEditor.getBodyPartBoneMatrix(var39, var8, true, var59);
                     }

                     Matrix4f var35;
                     if ((var35 = PovHandMatrices.getForSpace(var47, TransformSpace.PARENT)) == null && !var49.equals(var47)) {
                        var35 = PovHandMatrices.getForSpace(var49, TransformSpace.PARENT);
                     }

                     if (var35 == null && !var51.equals(var47)) {
                        var35 = PovHandMatrices.getForSpace(var51, TransformSpace.PARENT);
                     }

                     if (var35 == null) {
                        var35 = UIPovHandEditor.getBodyPartBoneMatrix(var39, var8, false, var59);
                     }

                     var26.setFrameAxes(var31, var35);
                     var3.setReturnValue(var26);
                  }
               }
            }
         }
      }
   }

   @Unique
   private static void bbsPov$configureBodyPartDrag(GizmoDrag var0, Vector3d var1) {
      var0.view.identity();
      var0.cameraOrigin.set(0.0, 0.0, 0.0);
      var0.gizmoOrigin.set(var1);
   }

   @Inject(
      method = {"getOrigin"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getBodyPartGizmoOrigin(float var1, CallbackInfoReturnable<Matrix4f> var2) {
      UIForms.FormEntry var3;
      if (UIPovHandEditor.isActive()
         && this.isBodyPartGizmoMode()
         && this.formsList != null
         && (var3 = this.formsList.getCurrentFirst()) != null
         && var3.part != null) {
         Matrix4f var4 = UIPovHandEditor.getBodyPartBase(var3.part);
         var2.setReturnValue(new Matrix4f(var4));
      }
   }

   @Inject(
      method = {"getOriginMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getBodyPartGizmoOriginMatrix(float var1, CallbackInfoReturnable<Matrix4f> var2) {
      UIForms.FormEntry var3;
      if (UIPovHandEditor.isActive()
         && this.isBodyPartGizmoMode()
         && this.formsList != null
         && (var3 = this.formsList.getCurrentFirst()) != null
         && var3.part != null) {
         Matrix4f var4 = UIPovHandEditor.getBodyPartBase(var3.part);
         var2.setReturnValue(new Matrix4f(var4));
      }
   }

   @Inject(
      method = {"getParentOriginMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getBodyPartGizmoParentOriginMatrix(float var1, CallbackInfoReturnable<Matrix4f> var2) {
      UIForms.FormEntry var3;
      if (UIPovHandEditor.isActive()
         && this.isBodyPartGizmoMode()
         && this.formsList != null
         && (var3 = this.formsList.getCurrentFirst()) != null
         && var3.part != null) {
         Matrix4f var4 = UIPovHandEditor.getBodyPartParent(var3.part);
         var2.setReturnValue(new Matrix4f(var4));
      }
   }
}
