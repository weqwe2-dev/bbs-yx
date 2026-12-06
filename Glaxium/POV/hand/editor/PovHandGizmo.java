package Glaxium.POV.hand.editor;

import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.replay.PovReplaySettings;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public final class PovHandGizmo {
   private PovHandGizmo() {
   }

   public static void captureVisual() {
      PovHandGizmo.Context var0 = getContext();
      if (var0 != null) {
         capture(var0, null);
      }
   }

   public static void renderStencil(StencilMap var0) {
      PovHandGizmo.Context var1 = getContext();
      if (var1 != null && var0 != null) {
         capture(var1, var0);
      }
   }

   public static UIPropTransform getTransform() {
      PovHandGizmo.Context var0 = getContext();
      return var0 == null ? null : var0.transform;
   }

   private static PovHandGizmo.Context getContext() {
      UIFilmPanel var1 = PovReplaySettings.getFilmPanel();
      UIFilmPanelPovAccess var0;
      if (var1 != null
         && var1.getController().getPovMode() == 6
         && var1 instanceof UIFilmPanelPovAccess
         && (var0 = (UIFilmPanelPovAccess)var1).bbsPov$getEditor() != null
         && var0.bbsPov$getEditor().isPoseGizmoSection()) {
         UIPropTransform var2 = var0.bbsPov$getEditor().getHandGizmoTransform();
         String var3 = var0.bbsPov$getEditor().getGizmoBone();
         if (var2 != null && var3 != null && !var3.isBlank()) {
            TransformSpace var4 = var0.bbsPov$getEditor().keyframeEditor.getBoneSpace();
            Matrix4f var5 = PovHandMatrices.getForSpace(var3, var4);
            return var5 == null ? null : new PovHandGizmo.Context(var1.getController(), var2, var5, var4);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void capture(PovHandGizmo.Context var0, StencilMap var1) {
      class_4587 var2 = new class_4587();
      MatrixStackUtils.multiply(var2, var0.bone);
      Gizmo.INSTANCE.trackGesture(var0.transform != null ? var0.transform.getGesture() : null);
      Gizmo.INSTANCE.reorientForSpace(var2, var0.space, null, null);
      if (var1 == null) {
         Matrix4fStack var3 = RenderSystem.getModelViewStack();
         var3.pushMatrix();

         try {
            var3.identity();
            RenderSystem.applyModelViewMatrix();
            Gizmo.INSTANCE.captureVisual(var2);
         } finally {
            var3.popMatrix();
            RenderSystem.applyModelViewMatrix();
         }
      } else {
         Gizmo.INSTANCE.renderStencil(var2);
      }
   }

   private static record Context(UIFilmController controller, UIPropTransform transform, Matrix4f bone, TransformSpace space) {
   }
}
