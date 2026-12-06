package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.PovAddon;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.editor.PovHandGizmo;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.FilmControllerContext;
import mchorse.bbs_mod.film.FilmEntityRenderer;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.controller.FilmStencilPicker;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.StencilFormFramebuffer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_761;
import net.minecraft.class_8251;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {FilmStencilPicker.class},
   remap = false
)
public class FilmStencilPickerPovMixin {
   @Shadow
   @Final
   private UIFilmController controller;
   @Shadow
   @Final
   private StencilFormFramebuffer stencil;
   @Shadow
   @Final
   private StencilMap stencilMap;

   @Inject(
      method = {"renderStencil"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$renderHandPicker(WorldRenderContext var1, UIContext var2, boolean var3, CallbackInfo var4) {
      if (this.controller.getPovMode() == 6) {
         var4.cancel();
         UIFilmPanel var7 = this.controller.panel;
         Area var8 = var7.preview.getViewport();
         UIFilmPanelPovAccess var5;
         boolean var6 = var7 instanceof UIFilmPanelPovAccess
            && (var5 = (UIFilmPanelPovAccess)var7).bbsPov$getEditor() != null
            && var5.bbsPov$getEditor().isPoseGizmoSection();
         if (var6 && var8.isInside(var2) && var8.w > 0 && var8.h > 0) {
            class_310 var10 = class_310.method_1551();
            class_746 var11 = var10.field_1724;
            if (var11 == null) {
               this.stencil.clearPicking();
               PovHandPicking.abortStencil();
            } else {
               this.stencil.setup(Link.bbs("stencil_film"));
               Texture var12 = this.stencil.getFramebuffer().getMainTexture();
               int var13 = BBSRendering.getVideoWidth();
               int var14 = BBSRendering.getVideoHeight();
               if (var12.width != var13 || var12.height != var14) {
                  this.stencil.resizeGUI(var13, var14);
                  var12 = this.stencil.getFramebuffer().getMainTexture();
               }

               this.stencilMap.setup();
               this.stencil.apply();
               PovHandPicking.beginStencil(this.stencilMap);
               class_4587 var15 = var1.matrixStack();
               var15.method_22903();
               var15.method_34426();
               RenderSystem.getModelViewStack().pushMatrix();
               RenderSystem.getModelViewStack().identity();
               RenderSystem.applyModelViewMatrix();

               try {
                  Matrix4f var16 = PovHandPicking.getProjection();
                  if (var16 == null) {
                     var16 = var10.field_1773.method_22973(70.0);
                     if (var13 > 0 && var14 > 0) {
                        var16.m00(var16.m11() / ((float)var13 / (float)var14));
                     }

                     PovHandPicking.captureProjection(var16);
                  }

                  RenderSystem.setProjectionMatrix(var16, class_8251.field_43361);
                  float var17 = var1.tickCounter() != null ? var1.tickCounter().method_60637(false) : 0.0F;
                  boolean var18 = PovHandPlayback.begin(var17);
                  if (var18) {
                     PovHandPlayback.useCapturedPose(PovHandMatrices.getCapturedPose());
                     class_4598 var19 = var10.method_22940().method_23000();
                     class_2338 var20 = class_2338.method_49637(var7.getCamera().position.x, var7.getCamera().position.y, var7.getCamera().position.z);
                     int var21 = var10.field_1687 == null ? 15728880 : class_761.method_23794(var10.field_1687, var20);
                     RenderSystem.enableDepthTest();
                     RenderSystem.depthMask(true);
                     RenderSystem.depthFunc(515);
                     PovHandPlayback.render(var10.field_1773.field_4012, var17, var15, var19, var11, var21);
                     var19.method_22993();
                     PovHandGizmo.renderStencil(this.stencilMap);
                  }

                  int var27 = (int)((float)(var2.mouseX - var8.x) / (float)var8.w * (float)var12.width);
                  int var28 = (int)((1.0F - (float)(var2.mouseY - var8.y) / (float)var8.h) * (float)var12.height);
                  int var29 = Math.round((float)(BBSSettings.gizmoHoverTolerance.get() * var12.width) / (float)var8.w);
                  this.stencil.pick(var27, var28, var29, 19);
                  this.stencil.unbind(this.stencilMap);
                  PovHandPicking.finishStencil(this.stencil.getPicked());
               } catch (Throwable var25) {
                  PovAddon.LOGGER.error("POV hand stencil render failed", var25);
                  this.stencil.unbind(this.stencilMap);
                  PovHandPicking.abortStencil();
               } finally {
                  PovHandPlayback.end();
                  RenderSystem.getModelViewStack().popMatrix();
                  RenderSystem.applyModelViewMatrix();
                  var15.method_22909();
                  var10.method_1522().method_1235(true);
               }
            }
         } else {
            this.stencil.clearPicking();
            PovHandPicking.abortStencil();
         }
      }
   }

   @Redirect(
      method = {"renderStencil"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/film/FilmEntityRenderer;renderEntity(Lmchorse/bbs_mod/film/FilmControllerContext;)V"
      )}
   )
   private void bbsPov$hideHeadLookSourceFromPicker(FilmControllerContext var1) {
      UIFilmPanel var3 = this.controller.panel;
      if (!UIPovHandEditor.isActive() || var1.replay != var3.replayEditor.getReplay()) {
         int var4 = this.controller.getPovMode();
         if (var4 != 1 && var4 != 2) {
            Film var5 = var3.getData();
            PovCameraClip var6 = PovCameraClips.resolve(
               var5, var3.getRunner() != null && var3.getRunner().isRunning() ? (float)var3.getRunner().ticks + var1.transition : (float)var3.getCursor()
            );
            if (var6 == null || !var6.headLook.get() || var1.replay != PovCameraClips.resolveReplay(var5, var6)) {
               FilmEntityRenderer.renderEntity(var1);
            }
         } else {
            FilmEntityRenderer.renderEntity(var1);
         }
      }
   }
}
