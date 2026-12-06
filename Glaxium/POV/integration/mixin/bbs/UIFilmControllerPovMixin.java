package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.hand.editor.PovHandGizmo;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.replay.ReplayPovAccess;
import java.util.List;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.misc.TrackerFrame;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.PreviewHud;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.ui.utils.GizmoInteraction;
import mchorse.bbs_mod.ui.utils.context.UIChoiceMenu;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Pair;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIFilmController.class},
   remap = false
)
public class UIFilmControllerPovMixin {
   @Shadow
   public UIFilmPanel panel;
   @Shadow
   private GizmoInteraction gizmo;

   @ModifyConstant(
      method = {"setPov"},
      constant = {@Constant(
         intValue = 6
      )}
   )
   private int bbsPov$includePovInModeCount(int var1) {
      return 7;
   }

   @ModifyVariable(
      method = {"handleFirstThirdPerson"},
      at = {@At("HEAD")},
      argsOnly = true,
      index = 3
   )
   private int bbsPov$useFirstPersonCamera(int var1) {
      return var1 == 6 ? 3 : var1;
   }

   @Inject(
      method = {"handleFirstThirdPerson"},
      at = {@At("TAIL")}
   )
   private void bbsPov$applyHardcoreLookInPovMode(Camera var1, float var2, int var3, CallbackInfo var4) {
      UIFilmController var6 = (UIFilmController)this;
      IEntity var5;
      if (var6.getPovMode() == 6 && (var5 = var6.getCurrentEntity()) != null) {
         Replay var9 = this.panel.replayEditor.getReplay();
         ReplayPovAccess var8;
         boolean var10 = var9 instanceof ReplayPovAccess && (var8 = (ReplayPovAccess)var9).bbsPov$getHardcoreLook().get();
         boolean var7 = var6.panel.getRunner() != null && var6.panel.getRunner().isRunning();
         if (var10) {
            float var12 = var7 ? var2 : 0.0F;
            this.bbsPov$applyHardcoreCamera(var1, var6, var5, var12);
         } else {
            float var18 = var7 ? var2 : 0.0F;
            float var13 = (float)this.panel.getCursor() + var18;
            double var14 = var5.getEyeHeight();
            double var16 = PovCameraClips.getSmoothPovEyeHeight(var9, var5, var5.getForm(), var13);
            if (Math.abs(var16 - var14) > 1.0E-5) {
               var1.position.y += var16 - var14;
            }
         }
      }
   }

   private void bbsPov$applyHardcoreCamera(Camera var1, UIFilmController var2, IEntity var3, float var4) {
      Form var6 = var3.getForm();
      if (var6 != null) {
         FormRenderer var7 = FormUtilsClient.getRenderer(var6);
         if (var7 instanceof ModelFormRenderer var8) {
            var8.ensureAnimator(var4);
         }

         String var20 = "head";
         if (var7 != null) {
            MatrixCache var9 = var7.collectMatrices(var3, var4);
            if (!var9.has(var20)) {
               for (String var11 : var9.keySet()) {
                  if (var11.equalsIgnoreCase("head") || var11.toLowerCase().endsWith("/head") || var11.toLowerCase().endsWith(".head")) {
                     var20 = var11;
                     break;
                  }
               }
            }

            if (!var9.has(var20)) {
               for (String var12 : var7.getBones()) {
                  if (var12.equalsIgnoreCase("head") || var12.toLowerCase().endsWith("head")) {
                     var20 = var12;
                     break;
                  }
               }
            }
         }

         TrackerFrame var5;
         if ((var5 = TrackerFrame.resolve(var2.getEntities(), var3, var20, var1.position.x, var1.position.y, var1.position.z, var4)) != null) {
            double var21 = 1.0;
            if (var6.transform != null && var6.transform.get() != null) {
               var21 = Math.max(0.001, (double)var6.transform.get().scale.y);
            }

            float var24 = (float)this.panel.getCursor() + var4;
            Replay var25 = this.panel.replayEditor.getReplay();
            double var13 = PovCameraClips.getSmoothPovEyeHeight(var25, var3, var6, var24);
            double var15 = (var13 - 1.5) / var21;
            Point var17 = new Point(0.0, var15, 0.0);
            Vector3d var18 = var5.position(var17);
            Angle var19 = var5.angles(new Point(0.0, 0.0, 0.0));
            var1.position.set(var18.x, var18.y, var18.z);
            var1.rotation.set((float)Math.toRadians((double)var19.pitch), (float)Math.toRadians((double)var19.yaw), (float)Math.toRadians((double)var19.roll));
         }
      }
   }

   @Redirect(
      method = {"renderFrame"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/film/Recorder;renderCameraPreview(Lmchorse/bbs_mod/camera/data/Position;Lnet/minecraft/class_4184;Lnet/minecraft/class_4587;)V"
      )}
   )
   private void bbsPov$hideRecordingCameraPreview(Position var1, class_4184 var2, class_4587 var3) {
      UIFilmController var4 = (UIFilmController)this;
      if (var4.getPovMode() != 6) {
         Recorder.renderCameraPreview(var1, var2, var3);
      }
   }

   @Inject(
      method = {"getOrbitModeIcon(I)Lmchorse/bbs_mod/ui/utils/icons/Icon;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$getPovIcon(int var1, CallbackInfoReturnable<Icon> var2) {
      if (var1 == 6) {
         var2.setReturnValue(Icons.VISIBLE);
      }
   }

   @Inject(
      method = {"getOrbitModeLabel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$getPovLabel(int var0, CallbackInfoReturnable<IKey> var1) {
      if (var0 == 6) {
         var1.setReturnValue(IKey.constant("POV"));
      }
   }

   @Inject(
      method = {"getGizmoProjection"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$useHandGizmoProjection(CallbackInfoReturnable<Matrix4f> var1) {
      UIFilmController var4 = (UIFilmController)this;
      Matrix4f var5 = PovHandPicking.getProjection();
      if (var4.getPovMode() == 6) {
         UIFilmPanel var3 = this.panel;
         UIFilmPanelPovAccess var2;
         if (this.panel instanceof UIFilmPanelPovAccess
            && (var2 = (UIFilmPanelPovAccess)var3).bbsPov$getEditor() != null
            && var2.bbsPov$getEditor().isPoseGizmoSection()
            && var5 != null) {
            var1.setReturnValue(var5);
         }
      }
   }

   @Inject(
      method = {"getBone"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$usePovEditorBone(CallbackInfoReturnable<Pair<String, TransformSpace>> var1) {
      UIFilmController var4 = (UIFilmController)this;
      if (var4.getPovMode() == 6) {
         UIFilmPanel var3 = this.panel;
         UIFilmPanelPovAccess var2;
         if (this.panel instanceof UIFilmPanelPovAccess
            && (var2 = (UIFilmPanelPovAccess)var3).bbsPov$getEditor() != null
            && var2.bbsPov$getEditor().isPoseGizmoSection()) {
            var1.setReturnValue(var2.bbsPov$getEditor().keyframeEditor.getBone());
         }
      }
   }

   @Inject(
      method = {"renderHUD"},
      at = {@At("HEAD")}
   )
   private void bbsPov$refreshVisibleGizmo(UIContext var1, PreviewHud var2, Area var3, CallbackInfo var4) {
      if (((UIFilmController)this).getPovMode() == 6) {
         PovHandGizmo.captureVisual();
      }
   }

   @Inject(
      method = {"canShowGizmo"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$isolateGizmoInPovCamera(CallbackInfoReturnable<Boolean> var1) {
      UIFilmController var2 = (UIFilmController)this;
      if (var2.getPovMode() == 6) {
         var1.setReturnValue(UIBaseMenu.shouldRenderAxes() && !var2.isRecording() && this.bbsPov$getHandGizmoTransform() != null);
      }
   }

   @Inject(
      method = {"setPov"},
      at = {@At("HEAD")}
   )
   private void bbsPov$stopOldGizmoWhenCameraChanges(int var1, CallbackInfo var2) {
      UIFilmController var3 = (UIFilmController)this;
      if (var1 == 6 || var3.getPovMode() == 6) {
         var3.stopGizmoInteraction();
         Gizmo.INSTANCE.stop();
      }
   }

   @Redirect(
      method = {"startGizmo"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/film/replays/UIReplaysEditorUtils;startFilmGizmo(Lmchorse/bbs_mod/ui/film/UIFilmPanel;Lmchorse/bbs_mod/ui/framework/UIContext;IF)Z"
      )}
   )
   private boolean bbsPov$startHandGizmo(UIFilmPanel var1, UIContext var2, int var3, float var4) {
      UIFilmController var5 = (UIFilmController)this;
      UIPropTransform var6 = this.bbsPov$getHandGizmoTransform();
      if (var5.getPovMode() == 6 && var6 != null) {
         GizmoDrag var7 = UIReplaysEditorUtils.buildFilmGizmoDrag(var1, var1.getCamera(), var1.preview.getViewport(), var6, var4);
         return Gizmo.INSTANCE.start(var3, var2.mouseX, var2.mouseY, var6, var7);
      } else {
         return UIReplaysEditorUtils.startFilmGizmo(var1, var2, var3, var4);
      }
   }

   @Redirect(
      method = {"toggleOrbitMode"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/utils/context/UIChoiceMenu;of(Ljava/lang/Iterable;)Lmchorse/bbs_mod/ui/utils/context/UIChoiceMenu;"
      )}
   )
   private UIChoiceMenu<Integer> bbsPov$addPovCameraMode(Iterable<Integer> var1) {
      List var2 = List.of(0, 1, 2, 6);
      return UIChoiceMenu.of(var2);
   }

   @ModifyVariable(
      method = {"setPov"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private int bbsPov$sanitizePovMode(int var1) {
      return var1 != 3 && var1 != 4 && var1 != 5 ? var1 : 6;
   }

   @Inject(
      method = {"subMouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$pickHandBeforeReplayController(UIContext var1, CallbackInfoReturnable<Boolean> var2) {
      UIFilmController var6 = (UIFilmController)this;
      int var5;
      if (var6.getPovMode() == 6
         && this.bbsPov$getHandGizmoTransform() != null
         && var1.mouseButton == 0
         && var6.picker.getStencil().hasPicked()
         && (var5 = var6.picker.getStencil().getIndex()) >= 1
         && var5 <= 19
         && var6.startGizmo(var1, var5)) {
         var2.setReturnValue(true);
      } else if (var6.getPovMode() == 6 && this.bbsPov$getHandGizmoTransform() != null && this.gizmo.mouseClickedSphere(var1)) {
         var2.setReturnValue(true);
      } else {
         if (var6.getPovMode() == 6 && this.panel.preview.getViewport().isInside(var1)) {
            UIFilmPanel var4 = this.panel;
            UIFilmPanelPovAccess var3;
            if (this.panel instanceof UIFilmPanelPovAccess
               && (var3 = (UIFilmPanelPovAccess)var4).bbsPov$getEditor() != null
               && var3.bbsPov$getEditor().pickViewport(var1, this.panel.preview.getViewport())) {
               var2.setReturnValue(true);
            }
         }
      }
   }

   private UIPropTransform bbsPov$getHandGizmoTransform() {
      UIFilmPanel var2 = this.panel;
      UIFilmPanelPovAccess var1;
      return var2 instanceof UIFilmPanelPovAccess
            && (var1 = (UIFilmPanelPovAccess)var2).bbsPov$getEditor() != null
            && var1.bbsPov$getEditor().isPoseGizmoSection()
         ? PovHandGizmo.getTransform()
         : null;
   }
}
