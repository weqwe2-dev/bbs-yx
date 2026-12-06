package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.bodypart.PovBodyPartGizmoDrag;
import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import java.util.function.Supplier;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIReplaysEditorUtils.class},
   remap = false
)
public class UIReplaysEditorUtilsPovMixin {
   @Inject(
      method = {"buildFilmGizmoDrag"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$buildHandGizmoDrag(
      UIFilmPanel var0, Camera var1, Area var2, UIPropTransform var3, float var4, CallbackInfoReturnable<GizmoDrag> var5
   ) {
      if (var0 instanceof UIFilmPanelPovAccess var7) {
         UIPovEditor var8 = var7.bbsPov$getEditor();
         if (var8 != null && var8.isPoseGizmoSection() && var3 != null && var3.getTransform() != null) {
            UIKeyframeEditor var9 = var8.keyframeEditor;
            String var10 = var9 == null ? null : var8.getGizmoBone();
            Matrix4f var11 = var10 == null ? null : PovHandMatrices.getFull(var10);
            Transform var12 = var3.getTransform();
            Transform var13 = var12.copy();
            Matrix4f var6 = var10 == null ? null : PovHandMatrices.evaluateFull(var10, var13, var12);
            if (var6 != null) {
               var11 = var6;
            } else if (var10 == null) {
               Matrix4f var15 = new Matrix4f();
               var15.translate(0.0F, 0.0F, -1.0F);
               var12.setupMatrix(var15);
               var11 = var15;
            }

            Matrix4f var23 = PovHandPicking.getProjection();
            Vector3d var16 = var11 == null ? new Vector3d(0.0, 0.0, -1.0) : new Vector3d(var11.getTranslation(new Vector3f()));
            GizmoDrag var17 = new PovBodyPartGizmoDrag().setup(var1, var2, var16);
            if (var23 != null) {
               var17.projection.set(var23);
            }

            var17.view.identity();
            var17.cameraOrigin.set(0.0, 0.0, 0.0);
            var17.gizmoOrigin.set(var16);
            Supplier var18 = () -> {
               if (var10 != null) {
                  Matrix4f var4x = PovHandMatrices.evaluateFull(var10, var13, var12);
                  return var4x == null ? new Matrix4f().translation(0.0F, 0.0F, -1.0F) : var4x;
               } else {
                  Matrix4f var3x = new Matrix4f();
                  var3x.translate(0.0F, 0.0F, -1.0F);
                  var12.setupMatrix(var3x);
                  return var3x;
               }
            };
            TransformSpace var19 = var9 != null ? var9.getBoneSpace() : TransformSpace.LOCAL;
            Matrix3f var20 = null;
            Object var21 = null;
            if (var10 != null) {
               var20 = PovHandMatrices.getBasisForSpace(var10, var19);
               var21 = PovHandMatrices.getGlobalBasis(var10);
            } else {
               var20 = new Matrix3f();
               if (var19 == TransformSpace.LOCAL) {
                  ((Matrix4f)var18.get()).get3x3(var20);
               } else {
                  var20.identity();
               }

               var21 = new Matrix3f().identity();
            }

            if (var20 != null) {
               var17.gizmoWorldAxes.set(var20);
            }

            if (var21 != null) {
               var17.setGlobalAxes((Matrix3f)var21);
            }

            var17.setRotateAxes(GizmoDrag.computeRotateAxes(var12, var18));
            var17.setJacobian(GizmoDrag.computeTranslateJacobian(var12, () -> ((Matrix4f)var18.get()).getTranslation(new Vector3f())));
            Vector3f var22 = var10 != null ? PovHandMatrices.getAdditiveRotationBase(var10, var13) : null;
            var17.setAdditiveRotationBase(var22);
            if (var10 != null) {
               var17.setFrameAxes(PovHandMatrices.getForSpace(var10, TransformSpace.LOCAL), PovHandMatrices.getForSpace(var10, TransformSpace.PARENT));
            } else {
               var17.setFrameAxes((Matrix4f)var18.get(), new Matrix4f().identity().translation(0.0F, 0.0F, -1.0F));
            }

            var5.setReturnValue(var17);
         }
      }
   }
}
