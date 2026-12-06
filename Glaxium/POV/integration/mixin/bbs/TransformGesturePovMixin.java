package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hud.editor.IUIPropTransform2DLayout;
import Glaxium.POV.integration.access.bbs.IGizmoDragFirstPerson;
import Glaxium.POV.render.PovViewportMetrics;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.drag.DragStrategyFactory;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformGesture;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformOp;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_310;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {TransformGesture.class},
   remap = false
)
public abstract class TransformGesturePovMixin {
   @Shadow
   @Final
   private TransformGesture.Host host;
   @Shadow
   private boolean editing;
   @Shadow
   private Axis axis;
   @Shadow
   private Axis axis2;
   @Shadow
   private boolean hotkeyMode;
   @Shadow
   @Final
   private Transform cache;
   @Unique
   private UIElement bbsPov$axisGuide;
   @Unique
   private int bbsPov$startMouseX;
   @Unique
   private int bbsPov$startMouseY;
   @Unique
   private int bbsPov$lastMouseX;
   @Unique
   private int bbsPov$lastMouseY;
   @Unique
   private double bbsPov$accumulatedRotationDeg;
   @Unique
   private double bbsPov$startTranslateX;
   @Unique
   private double bbsPov$startTranslateY;
   @Unique
   private double bbsPov$startRotateDeg;
   @Unique
   private Vector3f bbsPov$rotationPivot;
   @Unique
   private Vector3f bbsPov$startTranslate;
   @Unique
   private Quaternionf bbsPov$startRotation;

   @Shadow
   public abstract void accept();

   @Shadow
   public abstract void reject();

   @Shadow
   public abstract void enableMode(TransformOp var1, Axis var2, Axis var3);

   @Shadow
   public abstract TransformOp getOp();

   @Shadow
   public abstract Axis getAxis();

   @Shadow
   public abstract Axis getAxis2();

   @Shadow
   public abstract boolean isEditing();

   @Unique
   private boolean bbsPov$isLayout() {
      TransformGesture.Host var2 = this.host;
      IUIPropTransform2DLayout var1;
      return var2 instanceof IUIPropTransform2DLayout && (var1 = (IUIPropTransform2DLayout)var2).bbsPov$is2DLayout();
   }

   @Inject(
      method = {"enableMode(Lmchorse/bbs_mod/ui/framework/elements/input/drag/TransformOp;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$enableTwoDimensionalMode(TransformOp var1, CallbackInfo var2) {
      if (this.bbsPov$isLayout()) {
         if (var1 == TransformOp.TRANSLATE) {
            this.enableMode(TransformOp.TRANSLATE, Axis.X, Axis.Y);
            this.bbsPov$ensureGuide();
            var2.cancel();
         } else if (var1 == TransformOp.ROTATE) {
            this.enableMode(TransformOp.ROTATE, Axis.Z, null);
            this.bbsPov$ensureGuide();
            var2.cancel();
         }
      }
   }

   @Inject(
      method = {"startEdit"},
      at = {@At("TAIL")}
   )
   private void bbsPov$captureStartDrag(
      TransformOp var1, Axis var2, Axis var3, DragStrategyFactory.Variant var4, GizmoDrag var5, boolean var6, CallbackInfo var7
   ) {
      IGizmoDragFirstPerson var8;
      if (var5 instanceof IGizmoDragFirstPerson && (var8 = (IGizmoDragFirstPerson)var5).bbsPov$getRotationPivot() != null) {
         this.bbsPov$rotationPivot = new Vector3f(var8.bbsPov$getRotationPivot());
         if (this.cache != null) {
            this.bbsPov$startTranslate = new Vector3f(this.cache.translate);
            this.bbsPov$startRotation = this.cache.createRotation();
         }
      } else {
         this.bbsPov$rotationPivot = null;
         this.bbsPov$startTranslate = null;
         this.bbsPov$startRotation = null;
      }

      if (this.bbsPov$isLayout()) {
         UIContext var9 = this.host.getContext();
         if (var9 != null) {
            this.bbsPov$startMouseX = var9.mouseX;
            this.bbsPov$startMouseY = var9.mouseY;
            this.bbsPov$lastMouseX = var9.mouseX;
            this.bbsPov$lastMouseY = var9.mouseY;
         }

         this.bbsPov$accumulatedRotationDeg = 0.0;
         if (this.cache != null) {
            this.bbsPov$startTranslateX = (double)this.cache.translate.x;
            this.bbsPov$startTranslateY = (double)this.cache.translate.y;
            this.bbsPov$startRotateDeg = Math.toDegrees((double)this.cache.rotate.z);
         }
      }
   }

   @Inject(
      method = {"updateDrag"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$finishReleasedMouseDrag(UIContext var1, CallbackInfo var2) {
      if (UIPovHandEditor.isActive() && this.editing && !this.hotkeyMode) {
         class_310 var3 = class_310.method_1551();
         if (var3.method_22683() != null && GLFW.glfwGetMouseButton(var3.method_22683().method_4490(), 0) == 0) {
            this.accept();
            var2.cancel();
         }
      }
   }

   @Inject(
      method = {"updateDrag"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$updateTwoDimensionalDrag(UIContext var1, CallbackInfo var2) {
      if (this.bbsPov$isLayout()) {
         if (this.isEditing() && this.getOp() == TransformOp.TRANSLATE) {
            int var29 = var1.mouseX;
            int var4 = var1.mouseY;
            double var30 = (double)(var29 - this.bbsPov$startMouseX);
            double var31 = (double)(var4 - this.bbsPov$startMouseY);
            if (Window.isShiftPressed()) {
               var30 *= 0.1;
               var31 *= 0.1;
            }

            Area var34 = this.bbsPov$getViewport();
            double var35 = this.bbsPov$getFilmGuiWidth();
            double var12 = this.bbsPov$getFilmGuiHeight();
            double var14 = var34 != null && var34.w > 0 ? var35 / (double)var34.w : 1.0;
            double var16 = var34 != null && var34.h > 0 ? var12 / (double)var34.h : 1.0;
            double var18 = var30 * var14 / 2.0;
            double var20 = var31 * var16 / 2.0;
            double var22 = this.bbsPov$startTranslateX;
            double var24 = this.bbsPov$startTranslateY;
            Axis var26 = this.getAxis();
            Axis var37 = this.getAxis2();
            if (var37 != null) {
               var22 += var18;
               var24 -= var20;
            } else if (var26 == Axis.X) {
               var22 += var18;
            } else if (var26 == Axis.Y) {
               var24 -= var20;
            }

            if (Window.isCtrlPressed()) {
               var22 = (double)Math.round(var22);
               var24 = (double)Math.round(var24);
            }

            this.host.setT(null, var22, var24, this.cache != null ? (double)this.cache.translate.z : 0.0);
            this.host.refreshFields();
            var2.cancel();
         } else if (this.isEditing() && this.getOp() == TransformOp.ROTATE) {
            int var5 = var1.mouseX;
            int var6 = var1.mouseY;
            Area var7 = this.bbsPov$getViewport();
            Transform var8 = this.host.getTransform();
            double var3;
            if (var7 != null && var8 != null) {
               int var32 = this.bbsPov$getPivotX(var7, var8);
               int var10 = this.bbsPov$getPivotY(var7, var8);
               double var11 = (double)(this.bbsPov$lastMouseX - var32);
               double var13 = (double)(this.bbsPov$lastMouseY - var10);
               double var15 = (double)(var5 - var32);
               double var17 = (double)(var6 - var10);
               double var19 = var11 * var11 + var13 * var13;
               double var21 = var15 * var15 + var17 * var17;
               if (var19 > 9.0 && var21 > 9.0) {
                  double var36 = Math.atan2(var13, var11);
                  double var25 = Math.atan2(var17, var15);
                  double var27 = Math.atan2(Math.sin(var25 - var36), Math.cos(var25 - var36));
                  var3 = Math.toDegrees(var27);
               } else {
                  double var23 = (double)(var5 - this.bbsPov$lastMouseX);
                  var3 = var23 * 1.0;
               }
            } else {
               double var9 = (double)(var5 - this.bbsPov$lastMouseX);
               var3 = var9 * 1.0;
            }

            this.bbsPov$lastMouseX = var5;
            this.bbsPov$lastMouseY = var6;
            if (Window.isShiftPressed()) {
               var3 *= 0.1;
            }

            this.bbsPov$accumulatedRotationDeg += var3;
            double var33 = this.bbsPov$startRotateDeg + this.bbsPov$accumulatedRotationDeg;
            if (Window.isCtrlPressed()) {
               var33 = (double)Math.round(var33 / 5.0) * 5.0;
            }

            this.host
               .setR(
                  null,
                  this.cache != null ? Math.toDegrees((double)this.cache.rotate.x) : 0.0,
                  this.cache != null ? Math.toDegrees((double)this.cache.rotate.y) : 0.0,
                  var33
               );
            this.host.refreshFields();
            var2.cancel();
         }
      }
   }

   @Inject(
      method = {"setAxis"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$rejectLayoutZ(Axis var1, CallbackInfo var2) {
      if (this.bbsPov$isLayout() && var1 == Axis.Z && this.getOp() != TransformOp.ROTATE) {
         var2.cancel();
      }
   }

   @Inject(
      method = {"setAxis"},
      at = {@At("TAIL")}
   )
   private void bbsPov$showAxisGuide(Axis var1, CallbackInfo var2) {
      if (this.bbsPov$isLayout() && (var1 != Axis.Z || this.getOp() == TransformOp.ROTATE)) {
         this.bbsPov$ensureGuide();
      }
   }

   @Unique
   private void bbsPov$ensureGuide() {
      UIContext var1 = this.host.getContext();
      if (var1 != null) {
         if (this.bbsPov$axisGuide == null) {
            this.bbsPov$axisGuide = new UIElement() {
               @Override
               public void render(UIContext var1) {
                  if (TransformGesturePovMixin.this.isEditing() && TransformGesturePovMixin.this.getOp() == TransformOp.TRANSLATE) {
                     Area var2 = TransformGesturePovMixin.this.bbsPov$getViewport();
                     Transform var3 = TransformGesturePovMixin.this.host.getTransform();
                     if (var2 != null && var3 != null) {
                        int var4 = TransformGesturePovMixin.this.bbsPov$getPivotX(var2, var3);
                        int var5 = TransformGesturePovMixin.this.bbsPov$getPivotY(var2, var3);
                        var1.batcher.box((float)(var4 - 4), (float)var5, (float)(var4 + 5), (float)(var5 + 1), -285212673);
                        var1.batcher.box((float)var4, (float)(var5 - 4), (float)(var4 + 1), (float)(var5 + 5), -285212673);
                        if (TransformGesturePovMixin.this.getAxis2() == null && TransformGesturePovMixin.this.getAxis() == Axis.X) {
                           var1.batcher.box((float)var2.x, (float)var5, (float)var2.ex(), (float)(var5 + 1), -855687104);
                        } else if (TransformGesturePovMixin.this.getAxis2() == null && TransformGesturePovMixin.this.getAxis() == Axis.Y) {
                           var1.batcher.box((float)var4, (float)var2.y, (float)(var4 + 1), (float)var2.ey(), -868155584);
                        }
                     }
                  }

                  super.render(var1);
               }
            };
         }

         if (!this.bbsPov$axisGuide.hasParent()) {
            var1.menu.overlay.add(this.bbsPov$axisGuide);
         }
      }
   }

   @Unique
   private Area bbsPov$getViewport() {
      UIFilmPanel var1 = PovReplaySettings.getFilmPanel();
      return var1 != null && var1.preview != null ? var1.preview.getViewport() : null;
   }

   @Unique
   private int bbsPov$getPivotX(Area var1, Transform var2) {
      double var3 = this.bbsPov$getFilmGuiWidth();
      double var5 = var3 / 2.0 + (double)(var2.translate.x * 2.0F);
      return var1.x + (int)Math.round(var5 * (double)var1.w / var3);
   }

   @Unique
   private int bbsPov$getPivotY(Area var1, Transform var2) {
      double var4 = this.bbsPov$getFilmGuiHeight();
      double var6 = var4 / 2.0 - (double)(var2.translate.y * 2.0F);
      UIFilmPanel var8 = PovReplaySettings.getFilmPanel();
      UIKeyframeSheet var3;
      if (var8 != null
         && var8.replayEditor != null
         && var8.replayEditor.keyframeEditor != null
         && var8.replayEditor.keyframeEditor.view != null
         && var8.replayEditor.keyframeEditor.view.getGraph() != null
         && (var3 = var8.replayEditor.keyframeEditor.view.getGraph().getLastSheet()) != null
         && (var3.id.contains("layout") || var3.id.contains("hotbar"))) {
         var6 = var4 - (double)(var2.translate.y * 2.0F);
      }

      return var1.y + (int)Math.round(var6 * (double)var1.h / var4);
   }

   @Unique
   private double bbsPov$getFilmGuiWidth() {
      return (double)PovViewportMetrics.getFilmScaledWidth();
   }

   @Unique
   private double bbsPov$getFilmGuiHeight() {
      return (double)PovViewportMetrics.getFilmScaledHeight();
   }

   @Inject(
      method = {"updateDrag"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/ui/framework/elements/input/drag/TransformGesture$Host;refreshFields()V",
         shift = Shift.BEFORE
      )}
   )
   private void bbsPov$compensateFirstPersonRotationPivot(UIContext var1, CallbackInfo var2) {
      Transform var3;
      if (this.bbsPov$rotationPivot != null
         && this.getOp() == TransformOp.ROTATE
         && this.host != null
         && this.bbsPov$startTranslate != null
         && this.bbsPov$startRotation != null
         && (var3 = this.host.getTransform()) != null) {
         Quaternionf var4 = var3.createRotation();
         Vector3f var5 = this.bbsPov$startRotation.transform(new Vector3f(this.bbsPov$rotationPivot));
         Vector3f var6 = var4.transform(new Vector3f(this.bbsPov$rotationPivot));
         Vector3f var7 = new Vector3f(var5).sub(var6);
         this.host
            .setT(
               null,
               (double)(this.bbsPov$startTranslate.x + var7.x),
               (double)(this.bbsPov$startTranslate.y + var7.y),
               (double)(this.bbsPov$startTranslate.z + var7.z)
            );
      }
   }

   @Inject(
      method = {"sphereWorldRadius"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$fallbackSphereWorldRadius(CallbackInfoReturnable<Float> var1) {
      if ((Float)var1.getReturnValue() <= 0.0F) {
         var1.setReturnValue(0.5F);
      }
   }

   @Inject(
      method = {"accept", "reject"},
      at = {@At("TAIL")}
   )
   private void bbsPov$cleanupDragState(CallbackInfo var1) {
      this.bbsPov$rotationPivot = null;
      this.bbsPov$startTranslate = null;
      this.bbsPov$startRotation = null;
      if (this.bbsPov$axisGuide != null && this.bbsPov$axisGuide.hasParent()) {
         this.bbsPov$axisGuide.removeFromParent();
      }
   }
}
