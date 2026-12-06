package mchorse.bbs_mod.cubic.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.render.vao.ModelVAO;
import mchorse.bbs_mod.cubic.render.vao.ModelVAORenderer;
import mchorse.bbs_mod.cubic.weld.WeldBinding;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.utils.FormMaterialLevels;
import mchorse.bbs_mod.forms.renderers.utils.FormOverlay;
import mchorse.bbs_mod.forms.renderers.utils.FormPbr;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.obj.shapes.ShapeKeys;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5944;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class CubicVAORenderer extends CubicCubeRenderer {
   private class_5944 program;
   private ModelInstance model;
   private Function<String, Link> textureResolver;
   private Set<ModelGroup> weldedGroups;
   private Set<ModelGroup> cpuGroups;
   private boolean drawVaoGroups = true;
   private boolean emitCpuGroups = true;

   public CubicVAORenderer(
      class_5944 program, ModelInstance model, int light, int overlay, StencilMap stencilMap, ShapeKeys shapeKeys, Function<String, Link> textureResolver
   ) {
      super(light, overlay, stencilMap, shapeKeys);
      this.program = program;
      this.model = model;
      this.textureResolver = textureResolver;
      this.setMaterialVisibility(material -> FormMaterialLevels.materialVisible(model.form instanceof ModelForm form ? form : null, material));
   }

   public void setWeldedGroups(Set<ModelGroup> weldedGroups) {
      this.weldedGroups = weldedGroups;
   }

   public void setCpuGroups(Set<ModelGroup> cpuGroups) {
      this.cpuGroups = cpuGroups;
   }

   public void setHybridPasses(boolean drawVaoGroups, boolean emitCpuGroups) {
      this.drawVaoGroups = drawVaoGroups;
      this.emitCpuGroups = emitCpuGroups;
   }

   public boolean isCpuGroup(ModelGroup group) {
      if (this.cpuGroups != null) {
         return this.cpuGroups.contains(group);
      } else {
         Map<String, ModelVAO> groupVaos = this.model.getVaos().get(group);
         boolean welded = this.weldedGroups.contains(group) && WeldBinding.hasActiveSeam(this.welds, group);
         return welded || groupVaos == null || groupVaos.isEmpty();
      }
   }

   @Override
   public boolean renderGroup(class_287 builder, class_4587 stack, ModelGroup group, Model model) {
      Map<String, ModelVAO> groupVaos = this.model.getVaos().get(group);
      if (this.weldedGroups != null) {
         if (this.isCpuGroup(group)) {
            return this.emitCpuGroups && super.renderGroup(builder, stack, group, model);
         }

         if (!this.drawVaoGroups) {
            return false;
         }
      }

      if (groupVaos != null && !groupVaos.isEmpty() && group.isVisible()) {
         float groupR = this.r * group.color.r;
         float groupG = this.g * group.color.g;
         float groupB = this.b * group.color.b;
         float groupA = this.a * group.color.a;
         int groupLight = this.light;
         if (this.stencilMap != null) {
            groupLight = this.stencilMap.increment ? group.index : 0;
         } else {
            int u = (int)Lerps.lerp((float)(groupLight & 65535), 240.0F, MathUtils.clamp(group.lighting, 0.0F, 1.0F));
            int v = groupLight >> 16 & 65535;
            groupLight = u | v << 16;
         }

         ModelForm modelForm = this.model.form instanceof ModelForm form ? form : null;
         boolean plain = this.stencilMap == null;
         boolean hurtFlash = this.overlay != class_4608.field_21444;

         for (Entry<String, ModelVAO> entry : groupVaos.entrySet()) {
            String material = entry.getKey();
            if (this.materialVisibility.test(material)) {
               Texture texture = null;
               if (this.textureResolver != null) {
                  Link link = this.textureResolver.apply(material);
                  if (link != null) {
                     Texture var37 = BBSModClient.getTextures().getTexture(link);
                     texture = FormPbr.resolveAlbedo(modelForm, material, link, var37);
                     BBSModClient.getTextures().bindTexture(texture);
                  }
               }

               if (texture == null) {
                  texture = BBSModClient.getTextures().getLastBound();
               }

               float r = groupR;
               float g = groupG;
               float b = groupB;
               float a = groupA;
               int light = groupLight;
               Color overlayColor = null;
               int culling = 0;
               if (plain) {
                  if (modelForm != null) {
                     Color materialColor = FormMaterialLevels.materialColor(modelForm, material);
                     if (materialColor != null) {
                        r = groupR * materialColor.r;
                        g = groupG * materialColor.g;
                        b = groupB * materialColor.b;
                        a = groupA * materialColor.a;
                     }

                     float glow = FormMaterialLevels.materialGlow(modelForm, material);
                     if (glow > 0.0F) {
                        int u = (int)Lerps.lerp((float)(groupLight & 65535), 240.0F, glow);
                        light = u | (groupLight >> 16 & 65535) << 16;
                     }

                     culling = FormMaterialLevels.materialCulling(modelForm, material);
                  }

                  if (!hurtFlash) {
                     overlayColor = FormOverlay.combine(modelForm, material, group);
                  }
               }

               int overlay = overlayColor != null ? 0 : this.overlay;
               int previousOverlayTexture = overlayColor != null ? FormOverlay.bind(overlayColor) : 0;
               boolean modelCulling = this.model.isCulling();
               boolean cullOverride = culling != 0 && culling == 1 != modelCulling;
               if (cullOverride) {
                  if (culling == 1) {
                     RenderSystem.enableCull();
                  } else {
                     RenderSystem.disableCull();
                  }
               }

               if (FormTranslucentQueue.needsSplit(this.program, this.stencilMap, texture, a)) {
                  Matrix4f modelView = ModelVAORenderer.captureModelView(stack);
                  Matrix3f normalMat = new Matrix3f(stack.method_23760().method_23762());
                  FormTranslucentQueue.setPassMode(this.program, 1);
                  ModelVAORenderer.render(this.program, entry.getValue(), modelView, normalMat, r, g, b, a, light, overlay);
                  FormTranslucentQueue.setPassMode(this.program, 0);
                  FormTranslucentQueue.add(
                     new FormTranslucentQueue.ModelVAOCommand(
                           entry.getValue(), texture, modelView, normalMat, r, g, b, a, light, overlay, this.model.isCulling()
                        )
                        .overlayColor(overlayColor)
                  );
               } else if (FormTranslucentQueue.needsWholeDefer(this.program, this.stencilMap, a)) {
                  Matrix4f modelView = ModelVAORenderer.captureModelView(stack);
                  Matrix3f normalMat = new Matrix3f(stack.method_23760().method_23762());
                  class_5944 program = this.program;
                  FormTranslucentQueue.add(
                     new FormTranslucentQueue.ModelVAOCommand(
                           entry.getValue(), () -> program, 0, true, texture, modelView, normalMat, r, g, b, a, light, overlay, this.model.isCulling()
                        )
                        .overlayColor(overlayColor)
                  );
               } else {
                  ModelVAORenderer.render(this.program, entry.getValue(), stack, r, g, b, a, light, overlay);
               }

               if (cullOverride) {
                  if (culling == 1) {
                     RenderSystem.disableCull();
                  } else {
                     RenderSystem.enableCull();
                  }
               }

               if (overlayColor != null) {
                  FormOverlay.unbind(previousOverlayTexture);
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
