package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.ITickable;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.MobForm;
import mchorse.bbs_mod.forms.renderers.mob.MobPickerVertexConsumer;
import mchorse.bbs_mod.forms.renderers.mob.MobPoseApplier;
import mchorse.bbs_mod.forms.renderers.mob.MobRenderContext;
import mchorse.bbs_mod.forms.renderers.mob.MobRig;
import mchorse.bbs_mod.forms.renderers.mob.MobRigMatrices;
import mchorse.bbs_mod.forms.renderers.mob.MobRigs;
import mchorse.bbs_mod.forms.renderers.mob.MobStandIn;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.joml.Vectors;
import mchorse.bbs_mod.utils.pose.Pose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_630;
import net.minecraft.class_7833;
import net.minecraft.class_922;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class MobFormRenderer extends FormRenderer<MobForm> implements ITickable {
   private final MatrixCache bones = new MatrixCache();
   private final MobStandIn standIn = new MobStandIn();
   private class_1297 entity;

   public static MobRig getRig(MobForm form) {
      return FormUtilsClient.getRenderer(form) instanceof MobFormRenderer renderer ? renderer.getRig() : null;
   }

   public MobFormRenderer(MobForm form) {
      super(form);
   }

   private Pose getCombinedPose() {
      this.form.syncOverlayTracks();
      return MobPoseApplier.merge(this.form.pose.get(), this.form.poseOverlay.get(), this.form.additionalOverlays);
   }

   @Override
   public List<String> getBones() {
      MobRig rig = this.getRig();
      return rig == null ? super.getBones() : rig.getGroupKeysInHierarchyOrder();
   }

   @Override
   public IBoneHierarchy getBoneHierarchy() {
      return this.getRig();
   }

   public MobRig getRig() {
      this.ensureEntity();
      return this.entity != null && class_310.method_1551().method_1561().method_3953(this.entity) instanceof class_922 renderer
         ? MobRigs.of(renderer.method_4038())
         : null;
   }

   @Override
   protected void updateStencilMap(FormRenderingContext context) {
      MobRig rig = this.getRig();
      context.stencilMap.addPicking(this.form, "");
      if (rig != null) {
         for (class_630 part : rig.ordered()) {
            context.stencilMap.addPicking(this.form, rig.name(part));
         }
      }
   }

   private boolean hasBoundBodyParts() {
      for (BodyPart part : this.form.parts.getAllTyped()) {
         if (!part.bone.get().isEmpty()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void renderBodyParts(FormRenderingContext context) {
      for (BodyPart part : this.form.parts.getAllTyped()) {
         Matrix4f matrix = part.filterBoneMatrix(this.bones.get(part.bone.get()).matrix());
         if (matrix == null) {
            this.renderBodyPart(part, context);
         } else {
            context.stack.method_22903();
            if (context.world != null) {
               context.world.method_22903();
            }

            MatrixStackUtils.multiply(context.stack, matrix);
            if (context.world != null) {
               MatrixStackUtils.multiply(context.world, matrix);
            }

            this.renderBodyPart(part, context);
            context.stack.method_22909();
            if (context.world != null) {
               context.world.method_22909();
            }
         }
      }

      this.bones.clear();
   }

   @Override
   public void collectMatrices(IEntity entity, class_4587 stack, MatrixCache matrices, String prefix, float transition) {
      this.ensureEntity();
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
      MatrixCache collected = new MatrixCache();
      MobRigMatrices.evaluate(this.entity, this.getRig(), this.getCombinedPose(), null, transition, collected);

      for (Entry<String, MatrixCacheEntry> entry : collected.entrySet()) {
         Matrix4f matrix = new Matrix4f();
         Matrix4f o = new Matrix4f();
         stack.method_22903();
         MatrixStackUtils.multiply(stack, entry.getValue().matrix());
         matrix.set(stack.method_23760().method_23761());
         stack.method_22909();
         stack.method_22903();
         MatrixStackUtils.multiply(stack, entry.getValue().origin());
         o.set(stack.method_23760().method_23761());
         stack.method_22909();
         matrices.put(StringUtils.combinePaths(prefix, entry.getKey()), matrix, o);
      }

      for (BodyPart part : this.form.parts.getAllTyped()) {
         Form form = part.getForm();
         if (form != null) {
            Matrix4f matrix = part.filterBoneMatrix(collected.get(part.bone.get()).matrix());
            stack.method_22903();
            if (matrix != null) {
               MatrixStackUtils.multiply(stack, matrix);
            }

            MatrixStackUtils.applyTransform(stack, part.transform.get());
            FormUtilsClient.getRenderer(form).collectMatrices(entity, stack, matrices, StringUtils.combinePaths(prefix, part.getId()), transition);
            stack.method_22909();
         }
      }

      stack.method_22909();
   }

   private void bindTexture() {
      Link link = this.form.texture.get();
      if (link != null) {
         BBSModClient.getTextures().bindTexture(link);
      }
   }

   private void ensureEntity() {
      this.entity = this.standIn.ensure(this.form.mobID.get(), this.form.mobNBT.get(), this.form.slim.get(), this.form.isPlayer());
   }

   @Override
   protected void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      this.ensureEntity();
      if (this.entity != null) {
         class_4587 stack = context.batcher.getContext().method_51448();
         stack.method_22903();
         Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         float scale = this.form.uiScale.get();
         float width = this.entity.method_17681();
         float height = this.entity.method_17682();
         scale *= Math.min(1.8F / Math.max(width, height), 1.0F);
         this.applyTransforms(uiMatrix, context.getTransition());
         MatrixStackUtils.multiply(stack, uiMatrix);
         stack.method_22905(scale, scale, scale);
         if (!this.form.mobID.get().equals("minecraft:ender_dragon")) {
            stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
         }

         stack.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
         stack.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
         MobFormRenderer.BooleanHolder first = new MobFormRenderer.BooleanHolder();
         CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
            if (!first.bool) {
               this.bindTexture();
               first.bool = true;
            }
         });
         MobRenderContext mob = MobRenderContext.push(this.getRig(), this.getCombinedPose(), null);
         consumers.setUI(true);

         try {
            class_310.method_1551().method_1561().method_3954(this.entity, 0.0, 0.0, 0.0, 0.0F, context.getTransition(), stack, consumers, 240);
            consumers.method_22993();
         } finally {
            mob.pop();
         }

         consumers.setUI(false);
         CustomVertexConsumerProvider.clearRunnables();
         stack.method_22909();
         RenderSystem.depthFunc(519);
      }
   }

   @Override
   protected void render3D(FormRenderingContext context) {
      this.ensureEntity();
      if (this.entity != null) {
         Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix());
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         int light = context.light;
         MobFormRenderer.BooleanHolder first = new MobFormRenderer.BooleanHolder();
         if (context.isPicking()) {
            CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
               if (!first.bool) {
                  this.bindTexture();
                  first.bool = true;
               }

               this.setupTarget(context, BBSShaders.getPickerModelsProgram());
               RenderSystem.setShader(BBSShaders::getPickerModelsProgram);
            });
            consumers.setSubstitute(MobPickerVertexConsumer::new);
            light = 0;
         } else {
            CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
               if (!first.bool) {
                  this.bindTexture();
                  first.bool = true;
               }
            });
         }

         context.stack.method_22903();
         if (context.world != null) {
            context.world.method_22903();
         }

         if (this.form.mobID.get().equals("minecraft:ender_dragon")) {
            context.stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            if (context.world != null) {
               context.world.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            }
         }

         if (this.entity instanceof class_1309 entity) {
            int u = context.overlay & 65535;
            int v = context.overlay >> 16 & 65535;
            entity.field_6235 = v != 10 ? 100 : 0;
         }

         if (!context.isPicking()) {
            Vector3f origin = context.stack.method_23760().method_23761().getTranslation(new Vector3f());
            FormTranslucentQueue.setSortOrigin(new Matrix4f(RenderSystem.getModelViewMatrix()).transformPosition(origin));
         }

         this.bones.clear();
         if (this.hasBoundBodyParts()) {
            MobRigMatrices.evaluate(this.entity, this.getRig(), this.getCombinedPose(), null, context.getTransition(), this.bones);
         }

         MobRenderContext mob = MobRenderContext.push(this.getRig(), this.getCombinedPose(), null).picking(context.stencilMap);

         try {
            class_310.method_1551().method_1561().method_3954(this.entity, 0.0, 0.0, 0.0, 0.0F, context.getTransition(), context.stack, consumers, light);
         } finally {
            mob.pop();
            consumers.setSubstitute(null);
         }

         consumers.method_22993();
         FormTranslucentQueue.setSortOrigin(null);
         CustomVertexConsumerProvider.clearRunnables();
         context.stack.method_22909();
         if (context.world != null) {
            context.world.method_22909();
         }

         if (context.ui) {
            RenderSystem.depthFunc(519);
         } else {
            RenderSystem.enableDepthTest();
            RenderSystem.getModelViewMatrix().set(modelView);
         }
      }
   }

   @Override
   public void tick(IEntity entity) {
      this.ensureEntity();
      this.standIn.tick(entity);
   }

   @Environment(EnvType.CLIENT)
   private static class BooleanHolder {
      public boolean bool;
   }
}
