package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.events.FormPoseEvents;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.client.renderer.ItemPredicateDonor;
import mchorse.bbs_mod.client.renderer.ThirdPersonItemUse;
import mchorse.bbs_mod.client.renderer.entity.ActorEntityRenderer;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.cubic.animation.Animator;
import mchorse.bbs_mod.cubic.animation.IAnimator;
import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import mchorse.bbs_mod.cubic.animation.ProceduralAnimator;
import mchorse.bbs_mod.cubic.constraints.ModelConstraintsRuntime;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.ik.ModelIKDebug;
import mchorse.bbs_mod.cubic.ik.ModelIKRuntime;
import mchorse.bbs_mod.cubic.jem.CemAnimator;
import mchorse.bbs_mod.cubic.jem.CemVanillaStage;
import mchorse.bbs_mod.cubic.model.ArmorSlot;
import mchorse.bbs_mod.cubic.model.ArmorType;
import mchorse.bbs_mod.cubic.model.bobj.BOBJModel;
import mchorse.bbs_mod.cubic.physics.ModelPhysicsDebug;
import mchorse.bbs_mod.cubic.physics.ModelPhysicsRuntime;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.ITickable;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.utils.FormColorBlend;
import mchorse.bbs_mod.forms.renderers.utils.FormPbr;
import mchorse.bbs_mod.forms.renderers.utils.FramebufferDebug;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.math.Operation;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.pose.PoseBones;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.joml.Vectors;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5944;
import net.minecraft.class_742;
import net.minecraft.class_757;
import net.minecraft.class_765;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ModelFormRenderer extends FormRenderer<ModelForm> implements ITickable {
   private static Matrix4f uiMatrix = new Matrix4f();
   private MatrixCache bones = new MatrixCache();
   private ActionsConfig lastConfigs;
   private IAnimator animator;
   private ModelInstance lastModel;
   private boolean renderingArm;
   private IEntity entity = new StubEntity();
   private boolean rest;

   public ModelForm getForm() {
      return this.form;
   }

   @Override
   protected void applyTransforms(class_4587 stack, boolean origin, float transition) {
      super.applyTransforms(stack, origin, transition);
      ModelInstance model = this.getModel();
      if (model != null) {
         Vector3f scale = model.getScale();
         stack.method_22905(scale.x, scale.y, scale.z);
      }
   }

   @Override
   protected void applyTransforms(Matrix4f matrix, float transition) {
      super.applyTransforms(matrix, transition);
      ModelInstance model = this.getModel();
      if (model != null) {
         Vector3f scale = model.getScale();
         matrix.scale(scale.x, scale.y, scale.z);
      }
   }

   public static Matrix4f getUIMatrix(UIContext context, int x1, int y1, int x2, int y2) {
      float scale = (float)(y2 - y1) / 2.5F;
      int x = x1 + (x2 - x1) / 2;
      float y = (float)y1 + (float)(y2 - y1) * 0.85F;
      float angle = MathUtils.toRad((float)(context.mouseX - (x1 + x2) / 2)) + (float) Math.PI;
      if (BBSSettings.freezeModels.get()) {
         angle = (float) -Math.PI * 7.0F / 8.0F;
      }

      uiMatrix.identity();
      uiMatrix.translate((float)x, y, 40.0F);
      uiMatrix.scale(scale, -scale, scale);
      uiMatrix.rotateX((float) (Math.PI / 8));
      uiMatrix.rotateY(angle);
      return uiMatrix;
   }

   public static ModelInstance getModel(ModelForm form) {
      return BBSModClient.getModels().getModel(form.model.get());
   }

   public ModelFormRenderer(ModelForm form) {
      super(form);
   }

   public IAnimator getAnimator() {
      return this.animator;
   }

   public ModelInstance getModel() {
      return getModel(this.form);
   }

   @Override
   public IBoneHierarchy getBoneHierarchy() {
      ModelInstance model = this.getModel();
      return model == null ? null : model.model;
   }

   public Pose getPose() {
      this.form.syncOverlayTracks();
      BBSProfiler.count(BBSProfiler.Section.POSE_COPY);
      Pose pose = this.form.pose.get().copy();
      Pose overlay = this.form.poseOverlay.get();
      this.applyPose(pose, overlay);

      for (ValuePose newPose : this.form.additionalOverlays) {
         this.applyPose(pose, newPose.get());
      }

      return pose;
   }

   private void applyPose(Pose targetPose, Pose pose) {
      for (Entry<String, PoseTransform> entry : pose.transforms.entrySet()) {
         PoseTransform poseTransform = targetPose.getOrCreate(entry.getKey());
         PoseTransform value = entry.getValue();
         poseTransform.visible = poseTransform.visible & value.visible;
         if (!Operation.equals((double)value.fix, 0.0)) {
            poseTransform.translate.lerp(value.translate, value.fix);
            poseTransform.scale.lerp(value.scale, value.fix);
            poseTransform.lerpRotation(value, value.fix);
         } else {
            poseTransform.translate.add(value.translate);
            poseTransform.scale.add(value.scale).sub(1.0F, 1.0F, 1.0F);
            poseTransform.addRotation(value);
         }
      }
   }

   public void resetAnimator() {
      this.animator = null;
      this.lastModel = null;
   }

   public void setRest(boolean rest) {
      this.rest = rest;
   }

   private void evaluateChannels(IEntity entity, ModelInstance model, float transition) {
      if (this.rest) {
         model.model.resetPose();
         model.clearChannels();
      } else {
         boolean cacheable = this.form != null && model.model != null && RenderFrame.isEnabled();
         if (cacheable && model.matchesChannels(this.form, entity, transition, RenderFrame.getEpoch(), this.form.getPoseVersion())) {
            BBSProfiler.count(BBSProfiler.Section.CHANNELS_SKIPPED);
            model.model.restoreChannels();
         } else {
            BBSProfiler.count(BBSProfiler.Section.EVALUATE_CHANNELS);
            model.model.resetPose();
            if (this.animator instanceof CemAnimator cem) {
               cem.status.read(this.form);
            }

            this.animator.applyActions(entity, model, transition);
            model.model.applyPose(model.getDefaultPose());
            model.model.applyPose(this.getPose());
            if (cacheable) {
               model.model.snapshotChannels();
               model.stampChannels(this.form, entity, transition, RenderFrame.getEpoch(), this.form.getPoseVersion());
            } else {
               model.clearChannels();
            }
         }
      }
   }

   public void ensureAnimator(float transition) {
      ModelInstance model = this.getModel();
      ActionsConfig actionsConfig = this.form.actions.get();
      if (model != null && this.lastModel != model) {
         this.animator = createAnimator(model);
         this.animator.setup(model, actionsConfig, false);
         this.lastConfigs = new ActionsConfig();
         this.lastConfigs.copy(actionsConfig);
         this.lastModel = model;
      } else {
         if (this.animator != null && !Objects.equals(actionsConfig, this.lastConfigs)) {
            this.animator.setup(model, actionsConfig, true);
            this.lastConfigs = new ActionsConfig();
            this.lastConfigs.copy(actionsConfig);
         }
      }
   }

   private static IAnimator createAnimator(ModelInstance model) {
      if (model.cemAnimation != null) {
         if (model.config.cemAnimation.get()) {
            return new CemAnimator(model.cemAnimation, new CemVanillaStage(model.cemAnimation.jem));
         }

         for (ModelGroup group : model.model.getAllGroups()) {
            group.visible = true;
         }
      }

      return (IAnimator)(model.isProcedural() ? new ProceduralAnimator() : new Animator());
   }

   @Override
   public List<String> getBones() {
      ModelInstance model = this.getModel();
      if (model == null) {
         return Collections.emptyList();
      } else {
         List<String> bones = new ArrayList<>(model.model.getGroupKeysInHierarchyOrder());
         bones.removeIf(bone -> PoseBones.isHidden(model.getDisabledBones(), bone));
         return bones;
      }
   }

   @Override
   public void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      context.batcher.flush();
      this.ensureAnimator(context.getTransition());
      ModelInstance model = this.getModel();
      if (this.animator != null && model != null) {
         class_4587 stack = context.batcher.getContext().method_51448();
         stack.method_22903();
         Matrix4f uiMatrix = getUIMatrix(context, x1, y1, x2, y2);
         this.applyTransforms(uiMatrix, context.getTransition());
         Link link = this.form.texture.get();
         Link texture = link == null ? model.getTexture() : link;
         Color contextColor = Color.white();
         Color formColor = this.form.color.get();
         float scale = this.form.uiScale.get() * model.getUiScale();
         this.evaluateChannels(null, model, context.getTransition());
         MatrixStackUtils.multiply(stack, uiMatrix);
         stack.method_22905(scale, scale, scale);
         BBSModClient.getTextures().bindTexture(FormPbr.resolveAlbedo(this.form, "", texture, BBSModClient.getTextures().getTexture(texture)));
         RenderSystem.depthFunc(515);
         Supplier<class_5944> mainShader = !BBSRendering.isIrisWorldShadersEnabled() && model.isVAORendered() ? BBSShaders::getModel : class_757::method_34507;
         this.renderModel(
            this.entity,
            mainShader,
            stack,
            model,
            class_765.method_23687(15, 15),
            class_4608.field_21444,
            contextColor,
            formColor,
            true,
            null,
            context.getTransition(),
            null
         );
         stack.method_22903();
         stack.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
         stack.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
         this.renderBodyParts(
            new FormRenderingContext()
               .set(FormRenderType.ENTITY, this.entity, stack, class_765.method_23687(15, 15), class_4608.field_21444, context.getTransition())
               .inUI()
         );
         stack.method_22909();
         stack.method_22909();
         RenderSystem.depthFunc(519);
      }
   }

   private void renderModel(
      IEntity target,
      Supplier<class_5944> program,
      class_4587 stack,
      ModelInstance model,
      int light,
      int overlay,
      Color contextColor,
      Color formColor,
      boolean ui,
      StencilMap stencilMap,
      float transition,
      class_4587 world
   ) {
      Color finalColor = contextColor.copy();
      FormColorBlend.blend(finalColor, formColor);
      if (!model.isCulling()) {
         RenderSystem.disableCull();
      }

      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_757 gameRenderer = class_310.method_1551().field_1773;
      gameRenderer.method_22974().method_3316();
      gameRenderer.method_22975().method_23209();
      class_4587 newStack = new class_4587();
      MatrixStackUtils.multiply(newStack, stack.method_23760().method_23761());
      newStack.method_23760().method_23762().set(stack.method_23760().method_23762());
      if (ui) {
         newStack.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
         newStack.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
      }

      Matrix4f baseTransform = !ui && world != null ? new Matrix4f(world.method_23760().method_23761()) : null;
      this.applyIK(model, baseTransform);
      this.applyPhysics(target, model, transition, baseTransform);
      this.applyConstraints(model);
      Link defaultTexture = this.form.texture.get();
      if (defaultTexture == null) {
         defaultTexture = model.getTexture();
      }

      Link resolvedDefault = defaultTexture;
      boolean ignoreMaterials = model.materials.size() <= 1;
      Link materialFallback = ignoreMaterials ? resolvedDefault : model.getTexture();
      model.render(newStack, program, finalColor, light, overlay, stencilMap, this.form.shapeKeys.get(), material -> {
         if (ignoreMaterials) {
            return resolvedDefault;
         } else {
            Link override = this.form.materialTextureOverrides.get(material);
            if (override != null) {
               return override;
            } else {
               Link picked = this.form.materialTextures.getLink(material);
               return picked != null ? picked : model.getMaterialTexture(material, materialFallback);
            }
         }
      });
      if (stencilMap == null && !this.renderingArm && this.form != null) {
         ModelIKDebug.render(newStack, model.model, this.form, "");
      }

      if (stencilMap == null && !this.renderingArm && this.form != null) {
         ModelPhysicsDebug.render(newStack, model.model, this.form, target.getAge(), "");
      }

      gameRenderer.method_22974().method_3315();
      gameRenderer.method_22975().method_23213();
      RenderSystem.disableBlend();
      if (!model.isCulling()) {
         RenderSystem.enableCull();
      }

      boolean hasEquipment = !model.getItemsMain().isEmpty() || !model.getItemsOff().isEmpty() || !model.getArmorSlots().isEmpty();
      boolean hasBodyParts = this.form != null && !this.form.parts.getAllTyped().isEmpty();
      if (hasBodyParts || stencilMap == null && hasEquipment) {
         this.captureMatrices(model);
      }

      if (stencilMap == null && hasEquipment) {
         this.renderItems(target, model, stack, class_1304.field_6173, class_811.field_4320, model.getItemsMain(), finalColor, overlay, light);
         this.renderItems(target, model, stack, class_1304.field_6171, class_811.field_4323, model.getItemsOff(), finalColor, overlay, light);

         for (Entry<ArmorType, ArmorSlot> entry : model.getArmorSlots().entrySet()) {
            this.renderArmor(target, stack, entry.getKey(), entry.getValue(), finalColor, overlay, light);
         }
      }
   }

   public ModelInstance evaluateChannels(IEntity entity, float transition) {
      this.ensureAnimator(transition);
      ModelInstance model = this.getModel();
      if (this.animator != null && model != null && model.model != null) {
         model.clearChannels();
         this.evaluateChannels(entity, model, transition);
         return model;
      } else {
         return null;
      }
   }

   public void solveIK(ModelInstance model, Matrix4f entityWorld, float transition) {
      Matrix4f base = null;
      if (entityWorld != null) {
         base = new Matrix4f(entityWorld);
         this.applyTransforms(base, transition);
         base.rotateY((float) Math.PI);
      }

      this.applyIK(model, base);
   }

   private void applyIK(ModelInstance model, Matrix4f baseTransform) {
      model.form = this.form;
      boolean hasOverrides = baseTransform != null && this.form != null && (!this.form.ikTargetOverrides.isEmpty() || !this.form.poleTargetOverrides.isEmpty());
      if (!hasOverrides) {
         ModelIKRuntime.apply(model, null, null);
      } else {
         Matrix4f inv = new Matrix4f(baseTransform).invert();
         Map<String, Vector3f> local = toModelSpace(this.form.ikTargetOverrides, inv);
         Map<String, Vector3f> poleLocal = toModelSpace(this.form.poleTargetOverrides, inv);
         if (local.isEmpty() && poleLocal.isEmpty()) {
            ModelIKRuntime.apply(model, null, null);
         } else {
            ModelIKRuntime.apply(model, local.isEmpty() ? null : local, poleLocal.isEmpty() ? null : poleLocal);
         }
      }
   }

   private static Map<String, Vector3f> toModelSpace(Map<String, Vector3f> world, Matrix4f inv) {
      Map<String, Vector3f> local = new HashMap<>(world.size() * 2);

      for (Entry<String, Vector3f> entry : world.entrySet()) {
         String key = entry.getKey();
         Vector3f worldPos = entry.getValue();
         if (key != null && !key.isEmpty() && worldPos != null) {
            Vector3f pos = new Vector3f(worldPos);
            inv.transformPosition(pos);
            local.put(key, pos);
         }
      }

      return local;
   }

   private void applyPhysics(IEntity target, ModelInstance model, float transition, Matrix4f baseTransform) {
      ((FormPoseEvents.ModelPose)FormPoseEvents.MODEL_POSE.invoker()).apply(this.form, target, model, transition, baseTransform, FormPoseEvents.Pass.RENDER);
      model.lastBaseTransform = baseTransform;
      model.form = this.form;
      ModelPhysicsRuntime.apply(target, model, transition, baseTransform);
   }

   private void applyConstraints(ModelInstance model) {
      ModelConstraintsRuntime.apply(model);
   }

   private void renderArmor(IEntity target, class_4587 stack, ArmorType type, ArmorSlot armorSlot, Color color, int overlay, int light) {
      Matrix4f matrix = this.bones.get(armorSlot.group).matrix();
      if (matrix != null) {
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         stack.method_22903();
         MatrixStackUtils.multiply(stack, matrix);
         MatrixStackUtils.applyTransform(stack, armorSlot.transform);
         stack.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
         CustomVertexConsumerProvider.hijackVertexFormat(l -> RenderSystem.enableBlend());
         Vector3f armorOrigin = stack.method_23760().method_23761().getTranslation(new Vector3f());
         FormTranslucentQueue.setSortOrigin(new Matrix4f(RenderSystem.getModelViewMatrix()).transformPosition(armorOrigin));
         ActorEntityRenderer.armorRenderer.renderArmorSlot(stack, consumers, target, type.slot, type, light);
         consumers.method_22993();
         FormTranslucentQueue.setSortOrigin(null);
         CustomVertexConsumerProvider.clearRunnables();
         stack.method_22909();
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
      }
   }

   private void renderItems(
      IEntity target, ModelInstance model, class_4587 stack, class_1304 slot, class_811 mode, List<ArmorSlot> items, Color color, int overlay, int light
   ) {
      class_1799 itemStack = target.getEquipmentStack(slot);
      if (itemStack == null || !itemStack.method_7960()) {
         ItemUsePose.Use use = ThirdPersonItemUse.get(target, slot == class_1304.field_6173);
         class_1309 holder = use == null ? liveHolder(target) : ItemPredicateDonor.get(itemStack, use);

         for (ArmorSlot armorSlot : items) {
            Matrix4f matrix = this.bones.get(armorSlot.group).matrix();
            if (matrix != null) {
               CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
               stack.method_22903();
               MatrixStackUtils.multiply(stack, matrix);
               stack.method_22907(class_7833.field_40714.rotationDegrees(90.0F));
               stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
               stack.method_46416(0.0F, 0.125F, 0.0F);
               MatrixStackUtils.applyTransform(stack, armorSlot.transform);
               CustomVertexConsumerProvider.hijackVertexFormat(l -> RenderSystem.enableBlend());
               Vector3f itemOrigin = stack.method_23760().method_23761().getTranslation(new Vector3f());
               FormTranslucentQueue.setSortOrigin(new Matrix4f(RenderSystem.getModelViewMatrix()).transformPosition(itemOrigin));
               consumers.setSubstitute(BBSRendering.getColorConsumer(color));
               if (model.model instanceof BOBJModel) {
                  stack.method_22903();
                  stack.method_22905(0.0F, 0.0F, 0.0F);
                  class_310.method_1551()
                     .method_1480()
                     .method_23177(
                        null, new class_1799(class_1802.field_8780), mode, mode == class_811.field_4323, stack, consumers, target.getWorld(), light, overlay, 0
                     );
                  consumers.method_22993();
                  stack.method_22909();
               }

               class_310.method_1551()
                  .method_1480()
                  .method_23177(holder, itemStack, mode, mode == class_811.field_4323, stack, consumers, target.getWorld(), light, overlay, 0);
               consumers.method_22993();
               consumers.setSubstitute(null);
               FormTranslucentQueue.setSortOrigin(null);
               CustomVertexConsumerProvider.clearRunnables();
               stack.method_22909();
               RenderSystem.enableDepthTest();
            }
         }
      }
   }

   private static class_1309 liveHolder(IEntity target) {
      if (target instanceof MCEntity mc && mc.getMcEntity() instanceof class_1309 living) {
         return living;
      }

      return null;
   }

   @Override
   public boolean renderArm(class_4587 matrices, int light, class_742 player, class_1268 hand) {
      return this.renderFirstPersonHand(matrices, light, hand) ? true : super.renderArm(matrices, light, player, hand);
   }

   public static void applyFirstPersonArm(class_4587 stack, boolean mainHand) {
      float f = mainHand ? 1.0F : -1.0F;
      stack.method_46416(f * 0.64F, -0.6F, -0.72F);
      stack.method_22907(class_7833.field_40716.rotationDegrees(f * 45.0F));
      stack.method_46416(f * -1.0F, 3.6F, 3.5F);
      stack.method_22907(class_7833.field_40718.rotationDegrees(f * 120.0F));
      stack.method_22907(class_7833.field_40714.rotationDegrees(200.0F));
      stack.method_22907(class_7833.field_40716.rotationDegrees(f * -135.0F));
      stack.method_46416(f * 5.6F, 0.0F, 0.0F);
   }

   public boolean renderFirstPersonHand(class_4587 matrices, int light, class_1268 hand) {
      ModelInstance model = this.getModel();
      if (this.animator != null && model != null) {
         ArmorSlot slot = hand == class_1268.field_5808 ? model.getFpMain() : model.getFpOffhand();
         if (slot == null) {
            return false;
         } else {
            Link link = this.form.texture.get();
            Link texture = link == null ? model.getTexture() : link;
            Color contextColor = Color.white();
            Color formColor = this.form.color.get();

            for (ModelGroup group : model.getModel().getAllGroups()) {
               ModelGroup g = group;

               boolean visible;
               for (visible = false; g != null; g = g.parent) {
                  if (g.id.equals(slot.group)) {
                     visible = true;
                     break;
                  }
               }

               group.visible = visible;
            }

            model.model.resetPose();
            model.clearChannels();
            matrices.method_22903();
            matrices.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            MatrixStackUtils.applyTransform(matrices, slot.transform);
            BBSModClient.getTextures().bindTexture(FormPbr.resolveAlbedo(this.form, "", texture, BBSModClient.getTextures().getTexture(texture)));
            Supplier<class_5944> mainShader = !BBSRendering.isIrisWorldShadersEnabled() && model.isVAORendered()
               ? BBSShaders::getModel
               : class_757::method_34507;
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            this.renderingArm = true;
            ItemUsePose.setSuppressed(true);

            try {
               this.renderModel(this.entity, mainShader, matrices, model, light, class_4608.field_21444, contextColor, formColor, false, null, 0.0F, null);
            } finally {
               this.renderingArm = false;
               ItemUsePose.setSuppressed(false);
            }

            for (ModelGroup group : model.getModel().getAllGroups()) {
               group.visible = true;
            }

            matrices.method_22909();
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void render3D(FormRenderingContext context) {
      this.ensureAnimator(context.getTransition());
      ModelInstance model = this.getModel();
      if (this.animator != null && model != null) {
         Link link = this.form.texture.get();
         Link texture = link == null ? model.getTexture() : link;
         Color contextColor = new Color().set(context.color, true);
         Color formColor = this.form.color.get();
         if (context.isPicking()) {
            contextColor.mul(formColor);
            formColor = Color.white();
         }

         this.evaluateChannels(context.entity, model, context.getTransition());
         context.stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
         if (context.world != null) {
            context.world.method_22907(class_7833.field_40716.rotation((float) Math.PI));
         }

         Texture textureObject = BBSModClient.getTextures().getTexture(texture);
         BBSModClient.getTextures().bindTexture(FormPbr.resolveAlbedo(this.form, "", texture, textureObject));
         boolean irisWorld = BBSRendering.isIrisShadersEnabled() && BBSRendering.isRenderingWorld();
         int renderLayer = this.form.renderLayer.get();
         boolean cutout = renderLayer == 0
            ? irisWorld && textureObject != null && textureObject.hasTranslucency() && contextColor.a >= 1.0F && formColor.a >= 1.0F
            : renderLayer == 2 && irisWorld;
         boolean noBlend = cutout || renderLayer == 1 || renderLayer == 2 && !irisWorld;
         boolean suspendQueue = irisWorld || renderLayer == 1 || renderLayer == 2;
         Supplier<class_5944> mainShader = cutout
            ? class_757::method_34503
            : (!BBSRendering.isIrisWorldShadersEnabled() && model.isVAORendered() ? BBSShaders::getModel : class_757::method_34507);
         Supplier<class_5944> shader = this.getShader(context, mainShader, BBSShaders::getPickerModelsProgram);
         if (FramebufferDebug.inside()) {
            FramebufferDebug.log(
               "model",
               "shader="
                  + FramebufferDebug.shader(shader.get())
                  + " irisWorld="
                  + irisWorld
                  + " shadingThisDraw="
                  + BBSRendering.isIrisWorldShadersEnabled()
                  + " vao="
                  + model.isVAORendered()
                  + " cutout="
                  + cutout
                  + " noBlend="
                  + noBlend
                  + " suspendQueue="
                  + suspendQueue
                  + " picking="
                  + context.isPicking()
                  + " renderLayer="
                  + renderLayer
                  + " texture="
                  + (textureObject == null ? "null" : textureObject.id + "/translucent=" + textureObject.hasTranslucency())
                  + " alpha="
                  + contextColor.a
                  + "/"
                  + formColor.a
                  + " | "
                  + FramebufferDebug.bindings()
            );
         }

         boolean wasActive = false;
         if (suspendQueue) {
            wasActive = FormTranslucentQueue.suspend();
         }

         if (noBlend) {
            RenderSystem.disableBlend();
         }

         try {
            this.renderModel(
               context.entity,
               shader,
               context.stack,
               model,
               context.light,
               context.overlay,
               contextColor,
               formColor,
               false,
               context.stencilMap,
               context.getTransition(),
               context.world
            );
         } finally {
            if (FramebufferDebug.inside()) {
               FramebufferDebug.log("model", "after draw | " + FramebufferDebug.bindings());
               FramebufferDebug.log("model", "after draw | " + FramebufferDebug.glState());
               FramebufferDebug.log("model", "after draw | " + FramebufferDebug.samplers());
            }

            if (noBlend) {
               RenderSystem.enableBlend();
            }

            if (suspendQueue) {
               FormTranslucentQueue.restore(wasActive);
            }
         }
      }
   }

   @Override
   protected void updateStencilMap(FormRenderingContext context) {
      ModelInstance model = this.getModel();
      if (model != null && model.model != null && context.stencilMap != null) {
         model.fillStencilMap(context.stencilMap, this.form);
         if (this.form != null) {
            ModelIKDebug.renderStencil(context.stack, model.model, this.form, context.stencilMap, this.form);
         }

         if (this.form != null) {
            ModelPhysicsDebug.renderStencil(context.stack, model.model, this.form, context.stencilMap, this.form);
         }
      }
   }

   private void captureMatrices(ModelInstance model) {
      model.captureMatrices(this.bones);
   }

   @Override
   public void renderBodyParts(FormRenderingContext context) {
      context.stack.method_22903();
      if (context.world != null) {
         context.world.method_22903();
      }

      for (BodyPart part : this.form.parts.getAllTyped()) {
         Matrix4f matrix = part.filterBoneMatrix(this.bones.get(part.bone.get()).matrix());
         context.stack.method_22903();
         if (context.world != null) {
            context.world.method_22903();
         }

         if (matrix != null) {
            MatrixStackUtils.multiply(context.stack, matrix);
            if (context.world != null) {
               MatrixStackUtils.multiply(context.world, matrix);
            }
         } else {
            context.stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            if (context.world != null) {
               context.world.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            }
         }

         this.renderBodyPart(part, context);
         context.stack.method_22909();
         if (context.world != null) {
            context.world.method_22909();
         }
      }

      this.bones.clear();
      context.stack.method_22909();
      if (context.world != null) {
         context.world.method_22909();
      }
   }

   @Override
   public void collectMatrices(IEntity entity, class_4587 stack, MatrixCache matrices, String prefix, float transition) {
      ((FormPoseEvents.ParentFrame)FormPoseEvents.PARENT_FRAME.invoker()).capture(this.form, entity, stack.method_23760().method_23761(), prefix, transition);
      ModelInstance model = this.getModel();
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
      if (this.animator != null && model != null) {
         this.evaluateChannels(entity, model, transition);
         model.form = this.form;
         ModelIKRuntime.apply(model, null, null);
         ((FormPoseEvents.ModelPose)FormPoseEvents.MODEL_POSE.invoker()).apply(this.form, entity, model, transition, null, FormPoseEvents.Pass.MATRICES);
         stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
         this.captureMatrices(model);
      }

      for (Entry<String, MatrixCacheEntry> entry : this.bones.entrySet()) {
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
         matrices.put(StringUtils.combinePaths(prefix, entry.getKey()), matrix, o, entry.getValue().evaluatedRotation());
      }

      for (BodyPart part : this.form.parts.getAllTyped()) {
         Form form = part.getForm();
         if (form != null) {
            Matrix4f matrix = part.filterBoneMatrix(this.bones.get(part.bone.get()).matrix());
            stack.method_22903();
            if (matrix != null) {
               MatrixStackUtils.multiply(stack, matrix);
            } else {
               stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            }

            MatrixStackUtils.applyTransform(stack, part.transform.get());
            FormUtilsClient.getRenderer(form)
               .collectMatrices(part.getRenderEntity(entity), stack, matrices, StringUtils.combinePaths(prefix, part.getId()), transition);
            stack.method_22909();
         }
      }

      stack.method_22909();
      this.bones.clear();
   }

   @Override
   public Vector3f getShadowDisplacement(IEntity entity, float transition) {
      ModelInstance model = this.getModel();
      if (model == null) {
         return super.getShadowDisplacement(entity, transition);
      } else {
         String anchor = model.getAnchor();
         if (anchor != null && !anchor.isEmpty()) {
            Vector3f current = this.sampleBoneOrigin(entity, transition, anchor, false);
            Vector3f rest = this.sampleBoneOrigin(entity, transition, anchor, true);
            return current != null && rest != null ? current.sub(rest) : super.getShadowDisplacement(entity, transition);
         } else {
            return super.getShadowDisplacement(entity, transition);
         }
      }
   }

   private Vector3f sampleBoneOrigin(IEntity entity, float transition, String bone, boolean rest) {
      ModelInstance model = this.getModel();
      if (model == null) {
         return null;
      } else {
         class_4587 stack = new class_4587();
         stack.method_22903();
         if (rest) {
            Vector3f scale = model.getScale();
            stack.method_22905(scale.x, scale.y, scale.z);
         } else {
            this.applyTransforms(stack, false, transition);
         }

         if (!rest && this.animator != null) {
            this.evaluateChannels(entity, model, transition);
         } else {
            model.model.resetPose();
            model.clearChannels();
         }

         stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
         this.captureMatrices(model);
         Vector3f result = null;
         MatrixCacheEntry entry = this.bones.get(bone);
         if (entry != null) {
            stack.method_22903();
            MatrixStackUtils.multiply(stack, entry.origin());
            result = stack.method_23760().method_23761().getTranslation(new Vector3f());
            stack.method_22909();
         }

         this.bones.clear();
         stack.method_22909();
         return result;
      }
   }

   @Override
   public void tick(IEntity entity) {
      this.ensureAnimator(0.0F);
      if (this.animator != null) {
         this.animator.update(entity);
      }
   }
}
