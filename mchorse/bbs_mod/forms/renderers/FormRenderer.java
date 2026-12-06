package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import mchorse.bbs_mod.api.client.events.FormPoseEvents;
import mchorse.bbs_mod.api.client.render.RenderAttachment;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.keys.KeyCodes;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.pose.Transform;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_284;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_742;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public abstract class FormRenderer<T extends Form> {
   protected T form;
   private Map<RenderAttachment<?>, Object> attachments;

   public <V> V getAttachment(RenderAttachment<V> key) {
      return (V)(this.attachments == null ? null : this.attachments.get(key));
   }

   public <V> void setAttachment(RenderAttachment<V> key, V value) {
      if (value == null) {
         if (this.attachments != null) {
            this.attachments.remove(key);
         }
      } else {
         if (this.attachments == null) {
            this.attachments = new IdentityHashMap<>();
         }

         this.attachments.put(key, value);
      }
   }

   public FormRenderer(T form) {
      this.form = form;
   }

   public T getForm() {
      return this.form;
   }

   public List<String> getBones() {
      return Collections.emptyList();
   }

   public IBoneHierarchy getBoneHierarchy() {
      return null;
   }

   public final void renderUI(UIContext context, int x1, int y1, int x2, int y2) {
      this.renderInUI(context, x1, y1, x2, y2);
      FontRenderer font = context.batcher.getFont();
      String name = this.form.name.get();
      if (!name.isEmpty()) {
         name = font.limitToWidth(name, x2 - x1 - 3);
         int w = font.getWidth(name);
         context.batcher.textCard(name, (float)((x2 + x1 - w) / 2), (float)(y1 + 6), -1, -2013230849);
      }

      int keybind = this.form.hotkey.get();
      if (keybind > 0) {
         name = KeyCodes.getName(keybind);
         name = font.limitToWidth(name, x2 - x1 - 3);
         int w = font.getWidth(name);
         context.batcher.textCard(name, (float)((x2 + x1 - w) / 2), (float)(y2 - 6 - font.getHeight()), -1, -2013265920);
      }
   }

   public final void renderPreview(UIContext context, int x1, int y1, int x2, int y2) {
      Vector3f lightA = new Vector3f(0.0F, 1.0F, -0.2F).normalize();
      Vector3f lightB = new Vector3f(-0.85F, 0.85F, 1.0F).normalize();
      RenderSystem.setupLevelDiffuseLighting(lightA, lightB);
      this.renderInUI(context, x1, y1, x2, y2);
   }

   protected abstract void renderInUI(UIContext var1, int var2, int var3, int var4, int var5);

   public boolean renderArm(class_4587 matrices, int light, class_742 player, class_1268 hand) {
      return false;
   }

   public final void render(FormRenderingContext context) {
      if (this.form.shaderShadow.get() || !BBSRendering.isIrisShadowPass()) {
         BBSProfiler.count(BBSProfiler.Section.FORM_RENDER);
         this.form.applyStates(context.transition);
         int light = context.light;
         boolean visible = this.form.visible.get();
         boolean isPicking = context.isPicking();
         if (visible && (!isPicking || this.form.pickable.get())) {
            context.stack.method_22903();
            if (context.world != null) {
               context.world.method_22903();
            }

            this.applyTransforms(context.stack, false, context.getTransition());
            if (context.world != null) {
               this.applyTransforms(context.world, false, context.getTransition());
            }

            float lf = 1.0F - MathUtils.clamp(this.form.lighting.get(), 0.0F, 1.0F);
            int u = context.light & 65535;
            int v = context.light >> 16 & 65535;
            u = (int)Lerps.lerp((float)u, 240.0F, lf);
            context.light = u | v << 16;
            this.render3D(context);
            if (isPicking) {
               this.updateStencilMap(context);
            }

            this.renderBodyParts(context);
            context.stack.method_22909();
            if (context.world != null) {
               context.world.method_22909();
            }

            context.light = light;
            this.form.unapplyStates();
         } else {
            this.form.unapplyStates();
         }
      }
   }

   protected void applyTransforms(class_4587 stack, boolean origin, float transition) {
      Transform transform = this.createEvaluatedTransform(transition);
      if (origin) {
         stack.method_46416(transform.translate.x, transform.translate.y, transform.translate.z);
      } else {
         MatrixStackUtils.applyTransform(stack, transform);
      }
   }

   protected void applyTransforms(Matrix4f matrix, float transition) {
      matrix.mul(this.createEvaluatedTransform(transition).createMatrix());
   }

   public Transform createEvaluatedTransform(float transition) {
      Transform transform = this.createTransform();
      ((FormPoseEvents.TransformPose)FormPoseEvents.TRANSFORM.invoker()).apply(this.form, transform, transition);
      return transform;
   }

   public Transform createTransform() {
      this.form.syncOverlayTracks();
      Transform transform = new Transform();
      transform.copy(this.form.transform.get());
      this.applyTransform(transform, this.form.transformOverlay.get());

      for (ValueTransform t : this.form.additionalTransforms) {
         this.applyTransform(transform, t.get());
      }

      return transform;
   }

   private void applyTransform(Transform transform, Transform overlay) {
      transform.translate.add(overlay.translate);
      transform.scale.add(overlay.scale).sub(1.0F, 1.0F, 1.0F);
      transform.addRotation(overlay);
   }

   public Vector3f getShadowDisplacement(IEntity entity, float transition) {
      class_4587 stack = new class_4587();
      stack.method_22903();
      this.applyTransforms(stack, false, transition);
      Vector3f displacement = stack.method_23760().method_23761().getTranslation(new Vector3f());
      stack.method_22909();
      return displacement;
   }

   protected Supplier<class_5944> getShader(FormRenderingContext context, Supplier<class_5944> normal, Supplier<class_5944> picking) {
      if (context.isPicking()) {
         this.setupTarget(context, picking.get());
         return picking;
      } else {
         return normal;
      }
   }

   protected void setupTarget(FormRenderingContext context, class_5944 program) {
      class_284 target = program.method_34582("Target");
      if (target != null) {
         int pickingIndex = context.getPickingIndex();
         target.method_35649(pickingIndex);
      }
   }

   protected void updateStencilMap(FormRenderingContext context) {
      context.stencilMap.addPicking(this.form);
   }

   protected void render3D(FormRenderingContext context) {
   }

   public void renderBodyParts(FormRenderingContext context) {
      for (BodyPart part : this.form.parts.getAllTyped()) {
         this.renderBodyPart(part, context);
      }
   }

   protected void renderBodyPart(BodyPart part, FormRenderingContext context) {
      IEntity oldEntity = context.entity;
      context.entity = part.getRenderEntity(oldEntity);
      if (part.getForm() != null) {
         context.stack.method_22903();
         if (context.world != null) {
            context.world.method_22903();
         }

         MatrixStackUtils.applyTransform(context.stack, part.transform.get());
         if (context.world != null) {
            MatrixStackUtils.applyTransform(context.world, part.transform.get());
         }

         FormUtilsClient.render(part.getForm(), context);
         context.stack.method_22909();
         if (context.world != null) {
            context.world.method_22909();
         }
      }

      context.entity = oldEntity;
   }

   public MatrixCache collectMatrices(IEntity entity, float transition) {
      BBSProfiler.count(BBSProfiler.Section.COLLECT_MATRICES);
      MatrixCache map = new MatrixCache();
      class_4587 stack = new class_4587();
      this.collectMatrices(entity, stack, map, "", transition);
      return map;
   }

   public void collectMatrices(IEntity entity, class_4587 stack, MatrixCache matrices, String prefix, float transition) {
      ((FormPoseEvents.ParentFrame)FormPoseEvents.PARENT_FRAME.invoker()).capture(this.form, entity, stack.method_23760().method_23761(), prefix, transition);
      Matrix4f mm = new Matrix4f();
      Matrix4f oo = new Matrix4f();
      stack.method_22903();
      this.applyTransforms(stack, true, transition);
      oo.set(stack.method_23760().method_23761());
      stack.method_22909();
      stack.method_22903();
      this.applyTransforms(stack, false, transition);
      mm.set(stack.method_23760().method_23761());
      matrices.put(prefix, mm, oo);

      for (BodyPart part : this.form.parts.getAllTyped()) {
         Form form = part.getForm();
         if (form != null) {
            stack.method_22903();
            MatrixStackUtils.applyTransform(stack, part.transform.get());
            FormUtilsClient.getRenderer(form).collectMatrices(entity, stack, matrices, StringUtils.combinePaths(prefix, part.getId()), transition);
            stack.method_22909();
         }
      }

      stack.method_22909();
   }
}
