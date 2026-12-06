package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.LiveGuiPreviewRenderer;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.MorphPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.render.PovViewportMetrics;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_490;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GuiEntityPreviewRenderer {
   private GuiEntityPreviewRenderer() {
   }

   public static void draw(class_332 var0, float var1, float var2, int var3, float var4, float var5, float var6, class_1309 var7) {
      float var8 = (float)Math.atan((double)((var1 - var5) / 40.0F));
      float var9 = (float)Math.atan((double)((var2 - var6) / 40.0F));
      Quaternionf var10 = new Quaternionf().rotateZ((float) Math.PI);
      Quaternionf var11 = new Quaternionf().rotateX(var9 * 20.0F * (float) (Math.PI / 180.0));
      var10.mul(var11);
      float var12 = var7.field_6283;
      float var13 = var7.method_36454();
      float var14 = var7.method_36455();
      float var15 = var7.field_6259;
      float var16 = var7.field_6241;
      var7.field_6283 = 180.0F + var8 * 20.0F;
      var7.method_36456(180.0F + var8 * 40.0F);
      var7.method_36457(-var9 * 20.0F);
      var7.field_6241 = var7.method_36454();
      var7.field_6259 = var7.method_36454();
      Vector3f var17 = new Vector3f(0.0F, var7.method_17682() / 2.0F + var4, 0.0F);

      try {
         class_490.method_48472(var0, (float)((int)var1), (float)((int)var2), (float)var3, var17, var10, var11, var7);
         var0.method_51452();
      } finally {
         var7.field_6283 = var12;
         var7.method_36456(var13);
         var7.method_36457(var14);
         var7.field_6259 = var15;
         var7.field_6241 = var16;
      }
   }

   public static void drawInventoryPreview(GuiRenderContext var0, boolean var1) {
      if (var0 != null && !var0.skipEntityPreview) {
         Batcher2D var10 = var0.batcher;
         RecordedHandData var11 = var0.handData;
         float var12 = var0.globalTick;
         int var13 = var0.screenWidth;
         int var14 = var0.screenHeight;
         float var15 = var0.scaleX;
         float var16 = var0.scaleY;
         float var17 = var0.originX;
         float var18 = var0.originY;
         float var19 = var0.curScreenX;
         float var20 = var0.curScreenY;
         Object var21 = null;
         UIFilmPanel var22 = PovViewportMetrics.resolveFilmPanel();
         ModelForm var23 = null;
         if (var22 != null && var22.getController() != null && var22.getData() != null) {
            Replay var26 = var22.getController().getPovMode() == 6
               ? var22.replayEditor.getReplay()
               : PovCameraClips.resolveReplay(var22.getData(), (float)var22.getCursor());
            int var9 = PovCameraClips.indexOfReplay(var22.getData(), var26);
            IEntity var25 = var9 < 0 ? null : var22.getController().getEntities().get(var9);
            MCEntity var8;
            class_1297 var24;
            if (var25 instanceof MCEntity && (var24 = (var8 = (MCEntity)var25).getMcEntity()) instanceof class_1309) {
               class_1309 var7 = (class_1309)var24;
               var21 = var7;
            }

            Form var28 = var25 == null ? (var26 == null ? null : var26.form.get()) : var25.getForm();
            Form var6 = var28 == null ? null : FormUtils.getRoot(var28);
            if (var6 instanceof ModelForm) {
               ModelForm var5;
               var23 = var5 = (ModelForm)var6;
            }
         }

         PovPlaybackContext.Frame var4;
         if ((var4 = PovPlaybackContext.getActive()) != null && var4.replay() != null) {
            int var57 = var4.clip().selector.get();
            IEntity var58 = var57 < 0 ? null : var4.controller().getEntities().get(var57);
            class_1297 var52;
            MCEntity var56;
            if (var58 instanceof MCEntity && (var52 = (var56 = (MCEntity)var58).getMcEntity()) instanceof class_1309) {
               class_1309 var55 = (class_1309)var52;
               var21 = var55;
            }

            if (var23 == null) {
               Form var60 = var58 == null ? var4.replay().form.get() : var58.getForm();
               Form var54 = var60 == null ? null : FormUtils.getRoot(var60);
               if (var54 instanceof ModelForm) {
                  ModelForm var53;
                  var23 = var53 = (ModelForm)var54;
               }
            }
         }

         if (var21 == null) {
            var21 = class_310.method_1551().field_1724;
         }

         float var3 = var21 != null ? var21.method_17682() : 1.8F;
         if (var3 <= 0.1F) {
            var3 = 1.8F;
         }

         int var59 = var1 ? (int)Math.min(20.0F, 36.0F / var3) : (int)Math.min(30.0F, 54.0F / var3);
         float var61 = var1 ? 88.0F : 51.0F;
         float var27 = var1 ? 26.0F : 43.0F;
         float var62 = var0.cursorVisible ? var0.cursorGuiX : var61;
         float var2 = var0.cursorVisible ? var0.cursorGuiY : var27;
         if (LiveGuiPreviewRenderer.isRenderingLive()) {
            if (var21 != null) {
               boolean var30 = FormTranslucentQueue.suspend();

               try {
                  var10.flush();
                  RenderSystem.enableDepthTest();
                  RenderSystem.depthFunc(515);
                  RenderSystem.depthMask(true);
                  RenderSystem.colorMask(true, true, true, true);
                  RenderSystem.enableCull();
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  RenderSystem.clear(256, class_310.field_1703);
                  draw(var10.getContext(), var61, var27, var59, 0.0625F, var62, var2, (class_1309)var21);
                  var10.flush();
               } catch (Exception var49) {
               } finally {
                  FormTranslucentQueue.restore(var30);
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
               }
            }
         } else if (var21 != null) {
            boolean var31 = FormTranslucentQueue.suspend();
            Morph var32 = Morph.getMorph((class_1297)var21);
            if (var32 == null) {
               var32 = new Morph((class_1297)var21);
            }

            Form var33 = var32 == null ? null : var32.getForm();
            String var34 = var11 != null && !var11.model.isEmpty() ? var11.model.interpolate(var12, null) : null;
            Link var63 = var11 != null && !var11.texture.isEmpty() ? var11.texture.interpolate(var12, null) : null;
            if (var34 == null && var23 != null) {
               var34 = var23.model.get();
               if (var63 == null) {
                  var63 = var23.texture.get();
               }
            }

            if (var34 == null && var33 instanceof ModelForm var36) {
               var34 = var36.model.get();
               if (var63 == null) {
                  var63 = var36.texture.get();
               }
            }

            if (var34 == null || var34.isBlank()) {
               var34 = "player/steve";
            }

            if (var63 == null && var23 != null && var34.equals(var23.model.get())) {
               var63 = var23.texture.get();
            }

            ModelForm var64 = new ModelForm();
            var64.visible.set(Boolean.valueOf(true));
            var64.model.set(var34);
            var64.texture.set(var63);
            if (var32 != null) {
               var64.update(var32.entity);
               if (FormUtilsClient.getRenderer(var64) instanceof ModelFormRenderer var38) {
                  var38.ensureAnimator(0.0F);
               }

               ((MorphPovAccess)var32).bbsPov$setFormRaw(var64);
            }

            try {
               var10.flush();
               RenderSystem.enableDepthTest();
               RenderSystem.depthFunc(515);
               RenderSystem.depthMask(true);
               RenderSystem.colorMask(true, true, true, true);
               RenderSystem.enableCull();
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.clear(256, class_310.field_1703);
               draw(var10.getContext(), var61, var27, var59, 0.0625F, var62, var2, (class_1309)var21);
               var10.flush();
            } catch (Exception var48) {
            } finally {
               FormTranslucentQueue.restore(var31);
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               if (var32 != null) {
                  ((MorphPovAccess)var32).bbsPov$setFormRaw(var33);
               }
            }
         }
      }
   }
}
