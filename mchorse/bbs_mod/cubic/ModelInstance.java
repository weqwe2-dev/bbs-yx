package mchorse.bbs_mod.cubic;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.cubic.data.animation.Animations;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.data.model.ModelMesh;
import mchorse.bbs_mod.cubic.jem.CemAnimation;
import mchorse.bbs_mod.cubic.model.ArmorSlot;
import mchorse.bbs_mod.cubic.model.ArmorType;
import mchorse.bbs_mod.cubic.model.ModelSetupQueue;
import mchorse.bbs_mod.cubic.model.View;
import mchorse.bbs_mod.cubic.model.bobj.BOBJModel;
import mchorse.bbs_mod.cubic.model.config.ModelConfig;
import mchorse.bbs_mod.cubic.render.CubicCubeRenderer;
import mchorse.bbs_mod.cubic.render.CubicMatrixRenderer;
import mchorse.bbs_mod.cubic.render.CubicRenderer;
import mchorse.bbs_mod.cubic.render.CubicVAOBuilderRenderer;
import mchorse.bbs_mod.cubic.render.CubicVAORenderer;
import mchorse.bbs_mod.cubic.render.WeldGeometryCache;
import mchorse.bbs_mod.cubic.render.vao.BOBJModelVAO;
import mchorse.bbs_mod.cubic.render.vao.ModelVAO;
import mchorse.bbs_mod.cubic.render.vao.ModelVAORenderer;
import mchorse.bbs_mod.cubic.weld.ModelWeld;
import mchorse.bbs_mod.cubic.weld.WeldBinding;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.utils.FormMaterialLevels;
import mchorse.bbs_mod.forms.renderers.utils.FormOverlay;
import mchorse.bbs_mod.forms.renderers.utils.FormPbr;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.obj.shapes.ShapeKeys;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.Transform;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_284;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_291;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5944;
import net.minecraft.class_7833;
import net.minecraft.class_9801;
import net.minecraft.class_291.class_8555;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ModelInstance implements IModelInstance {
   public final String id;
   public IModel model;
   public Animations animations;
   public CemAnimation cemAnimation;
   private Object channelsForm;
   private Object channelsEntity;
   private float channelsTransition;
   private long channelsEpoch;
   private int channelsPoseVersion;
   private boolean channelsValid;
   public Link baseTexture;
   public final List<String> warnings = new ArrayList<>();
   private Link modelFile;
   public Map<String, Link> materialTextures = new HashMap<>();
   public List<String> materials = new ArrayList<>();
   public final ModelConfig config;
   private List<WeldBinding> weldBindings;
   private Set<ModelGroup> weldedGroups;
   private final WeldGeometryCache weldCache = new WeldGeometryCache();
   private static final class_4587 ROOT = new class_4587();
   private boolean partialVaos;
   private Map<ModelGroup, Map<String, ModelVAO>> vaos = new HashMap<>();
   public transient Matrix4f lastBaseTransform;
   public transient Form form;

   public boolean matchesChannels(Object form, Object entity, float transition, long epoch, int poseVersion) {
      return this.channelsValid
         && this.channelsForm == form
         && this.channelsEntity == entity
         && Float.compare(this.channelsTransition, transition) == 0
         && this.channelsEpoch == epoch
         && this.channelsPoseVersion == poseVersion;
   }

   public void stampChannels(Object form, Object entity, float transition, long epoch, int poseVersion) {
      this.channelsForm = form;
      this.channelsEntity = entity;
      this.channelsTransition = transition;
      this.channelsEpoch = epoch;
      this.channelsPoseVersion = poseVersion;
      this.channelsValid = true;
   }

   public void clearChannels() {
      this.channelsValid = false;
      this.channelsForm = null;
      this.channelsEntity = null;
   }

   public ModelInstance(String id, IModel model, Animations animations, Link texture) {
      this.id = id;
      this.model = model;
      this.animations = animations;
      this.baseTexture = texture;
      this.config = new ModelConfig(id);
   }

   @Override
   public IModel getModel() {
      return this.model;
   }

   public Link getModelFile() {
      return this.modelFile;
   }

   public void setModelFile(Link modelFile) {
      this.modelFile = modelFile;
   }

   public boolean isEditable() {
      return this.modelFile != null;
   }

   @Override
   public Map<String, String> getProceduralBones() {
      return this.config.proceduralBones.get();
   }

   @Override
   public Pose getSneakingPose() {
      return this.config.getSneakingPose();
   }

   public Pose getDefaultPose() {
      return this.config.getDefaultPose();
   }

   @Override
   public Animations getAnimations() {
      return this.animations;
   }

   public Map<ModelGroup, Map<String, ModelVAO>> getVaos() {
      return this.vaos;
   }

   public List<WeldBinding> getWeldBindings() {
      if (this.weldBindings == null) {
         this.weldBindings = new ArrayList<>();
         this.weldedGroups = new HashSet<>();
         if (this.model instanceof Model model) {
            for (ModelWeld weld : this.config.getWelds()) {
               WeldBinding binding = WeldBinding.resolve(model, weld);
               if (binding != null) {
                  this.weldBindings.add(binding);
                  this.weldedGroups.add(binding.sourceGroup);
                  this.weldedGroups.add(binding.targetGroup);
               }
            }
         }
      }

      return this.weldBindings;
   }

   public void invalidateWelds() {
      this.weldBindings = null;
      this.weldedGroups = null;
      this.weldCache.invalidate();
      this.config.rebuild();
   }

   public Link getMaterialTexture(String material, Link fallback) {
      Link link = this.materialTextures.get(material);
      return link != null ? link : fallback;
   }

   public String getAnchor() {
      String anchor = this.model.getAnchor();
      String anchorGroup = this.config.anchor.get();
      return anchorGroup.isEmpty() && !anchor.isEmpty() ? anchor : anchorGroup;
   }

   public void applyConfig(MapType data) {
      if (data != null) {
         this.config.fromData(data);
      }
   }

   public Link getTexture() {
      Link texture = this.config.getTexture();
      return texture != null ? texture : this.baseTexture;
   }

   public Vector3f getScale() {
      return this.config.scale.get();
   }

   public float getUiScale() {
      return this.config.uiScale.get();
   }

   public boolean isProcedural() {
      return this.config.procedural.get();
   }

   public boolean isCulling() {
      return this.config.culling.get();
   }

   public String getPoseGroup() {
      String group = this.config.poseGroup.get();
      return group.isEmpty() ? this.id : group;
   }

   public View getView() {
      return this.config.getView();
   }

   public Set<String> getDisabledBones() {
      return this.config.disabledBones.get();
   }

   public Map<String, String> getFlippedParts() {
      return this.config.getFlippedParts();
   }

   public Map<ArmorType, ArmorSlot> getArmorSlots() {
      return this.config.getArmorSlots();
   }

   public List<ArmorSlot> getItemsMain() {
      return this.config.getItemsMain();
   }

   public List<ArmorSlot> getItemsOff() {
      return this.config.getItemsOff();
   }

   public ArmorSlot getFpMain() {
      return this.config.getFpMain();
   }

   public ArmorSlot getFpOffhand() {
      return this.config.getFpOffhand();
   }

   public void setup() {
      if (this.model instanceof BOBJModel bobjModel) {
         ModelSetupQueue.add(bobjModel::setup);
      }

      if (this.model instanceof Model cubicModel) {
         boolean bake = !this.config.onCpu.get();
         this.partialVaos = bake && this.hasShapeKeyedGroups(cubicModel);
         if (bake) {
            ModelSetupQueue.add(() -> CubicRenderer.processRenderModel(new CubicVAOBuilderRenderer(this.vaos), null, new class_4587(), cubicModel));
         }
      }
   }

   public void rebakeGroups(Collection<ModelGroup> groups) {
      if (!this.vaos.isEmpty() && this.model instanceof Model cubicModel) {
         ArrayList var4 = new ArrayList<>(groups);
         ModelSetupQueue.add(() -> {
            CubicVAOBuilderRenderer builder = new CubicVAOBuilderRenderer(this.vaos);
            class_4587 stack = new class_4587();

            for (ModelGroup group : var4) {
               Map<String, ModelVAO> groupVaos = this.vaos.remove(group);
               if (groupVaos != null) {
                  for (ModelVAO vao : groupVaos.values()) {
                     vao.delete();
                  }
               }

               builder.renderGroup(null, stack, group, cubicModel);
            }
         });
      }
   }

   private boolean hasShapeKeyedGroups(Model model) {
      for (ModelGroup group : model.getAllGroups()) {
         for (ModelMesh mesh : group.meshes) {
            if (!mesh.data.isEmpty()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isVAORendered() {
      return this.getWeldBindings().isEmpty() && !this.partialVaos ? !this.vaos.isEmpty() || this.model instanceof BOBJModel : false;
   }

   public void delete() {
      for (Map<String, ModelVAO> groupVaos : this.vaos.values()) {
         for (ModelVAO value : groupVaos.values()) {
            value.delete();
         }
      }

      this.vaos.clear();
      this.weldCache.delete();
   }

   public void fillStencilMap(StencilMap stencilMap, ModelForm form) {
      for (RigBone bone : this.model.getRigBones()) {
         stencilMap.addPicking(form, this.getPickingBone(bone.getBoneName()));
      }
   }

   private String getPickingBone(String bone) {
      return this.config.getPickingOverrides().getOrDefault(bone, bone);
   }

   public void captureMatrices(MatrixCache bones) {
      BBSProfiler.count(BBSProfiler.Section.CAPTURE_MATRICES);
      if (this.model instanceof Model model) {
         class_4587 stack = new class_4587();
         CubicMatrixRenderer renderer = new CubicMatrixRenderer(model);
         CubicRenderer.processRenderModel(renderer, null, stack, model);

         for (ModelGroup group : model.getAllGroups()) {
            Matrix4f matrix = new Matrix4f((Matrix4fc)renderer.matrices.get(group.index));
            Matrix4f origin = new Matrix4f((Matrix4fc)renderer.origins.get(group.index));
            matrix.translate(group.initial.translate.x / 16.0F, group.initial.translate.y / 16.0F, group.initial.translate.z / 16.0F);
            matrix.rotateY((float) Math.PI);
            origin.translate(group.initial.translate.x / 16.0F, group.initial.translate.y / 16.0F, group.initial.translate.z / 16.0F);
            origin.rotateY((float) Math.PI);
            bones.put(group.id, matrix, origin, evaluatedChannelRotation(group.current, group.orient, true));
         }
      } else if (this.model instanceof BOBJModel model) {
         model.getArmature().setupMatrices();

         for (BOBJBone orderedBone : model.getArmature().orderedBones) {
            Matrix4f matrix = new Matrix4f();
            Matrix4f origin = new Matrix4f();
            matrix.rotateY((float) Math.PI).mul(orderedBone.mat);
            origin.rotateY((float) Math.PI).mul(orderedBone.originMat);
            bones.put(orderedBone.name, matrix, origin, evaluatedChannelRotation(orderedBone.transform, orderedBone.orient, false));
         }
      }
   }

   private static Vector3f evaluatedChannelRotation(Transform current, Quaternionf orient, boolean degrees) {
      if (current.rotationMode == Transform.RotationMode.QUATERNION) {
         return null;
      } else {
         Vector3f radians = degrees
            ? new Vector3f(MathUtils.toRad(current.rotate.x), MathUtils.toRad(current.rotate.y), MathUtils.toRad(current.rotate.z))
            : new Vector3f(current.rotate);
         if (orient != null) {
            Quaternionf channels = Matrices.toQuaternionZYXRadians(radians.x, radians.y, radians.z);
            if (Math.abs(channels.dot(orient)) < 0.9999F) {
               return null;
            }
         }

         return radians;
      }
   }

   private void captureWelds(List<WeldBinding> bindings, class_4587 stack, Model model, int light, int overlay, StencilMap stencilMap, ShapeKeys keys) {
      for (WeldBinding binding : bindings) {
         for (WeldBinding.Layer layer : binding.layers) {
            layer.resetCapture();
         }
      }

      CubicCubeRenderer capture = new CubicCubeRenderer(light, overlay, stencilMap, keys);
      capture.setWelds(bindings);
      capture.setCaptureOnly(true);
      CubicRenderer.processRenderModel(capture, null, stack, model);

      for (WeldBinding binding : bindings) {
         for (WeldBinding.Layer layer : binding.layers) {
            layer.computeSeam();
         }
      }
   }

   private void renderHybrid(
      class_4587 stack,
      class_5944 shader,
      Color color,
      int light,
      int overlay,
      StencilMap stencilMap,
      ShapeKeys keys,
      Function<String, Link> textureResolver,
      Model model,
      List<WeldBinding> bindings
   ) {
      Set<ModelGroup> weldedGroups = this.weldedGroups;
      boolean explicitWeld = stencilMap == null && (!BBSRendering.isIrisShadersEnabled() || !BBSRendering.isRenderingWorld());
      class_5944 drawShader = explicitWeld ? BBSShaders.getModel() : shader;
      Color cpuOverlay = this.getCpuOverlay(stencilMap, overlay);
      boolean cacheable = RenderFrame.isEnabled();
      long key = cacheable ? this.weldKey(model, keys, light, overlay, color, cpuOverlay != null, stencilMap) : 0L;
      WeldGeometryCache.Entry entry = cacheable ? this.weldCache.find(key) : null;
      class_287 builder = null;
      Set<ModelGroup> cpuGroups;
      if (entry == null) {
         BBSProfiler.begin(BBSProfiler.Timer.WELDS);
         if (!bindings.isEmpty()) {
            this.captureWelds(bindings, ROOT, model, light, overlay, stencilMap, keys);
         }

         cpuGroups = this.collectCpuGroups(model, bindings, weldedGroups);
         if (!cpuGroups.isEmpty()) {
            CubicVAORenderer bake = new CubicVAORenderer(drawShader, this, light, overlay, stencilMap, keys, textureResolver);
            bake.setCpuOverlayActive(cpuOverlay != null);
            bake.setColor(color.r, color.g, color.b, color.a);
            bake.setWelds(bindings);
            bake.setWeldedGroups(weldedGroups);
            bake.setCpuGroups(cpuGroups);
            bake.setHybridPasses(false, true);
            builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1580);
            CubicRenderer.processRenderModel(bake, builder, ROOT, model);
            bake.finish(builder);
         }

         if (cacheable) {
            entry = this.weldCache.acquire(RenderFrame.getEpoch());
            if (entry != null) {
               entry.key = key;
               entry.valid = true;
               entry.cpuGroups = cpuGroups;
               entry.hasGeometry = builder != null;
               if (builder != null) {
                  class_9801 built = builder.method_60794();
                  entry.hasGeometry = built != null;
                  if (built != null) {
                     entry.vbo.method_1353();
                     entry.vbo.method_1352(built);
                     class_291.method_1354();
                  }

                  builder = null;
               }
            }
         }

         BBSProfiler.end(BBSProfiler.Timer.WELDS);
      } else {
         cpuGroups = entry.cpuGroups;
      }

      CubicVAORenderer renderProcessor = new CubicVAORenderer(drawShader, this, light, overlay, stencilMap, keys, textureResolver);
      renderProcessor.setCpuOverlayActive(cpuOverlay != null);
      renderProcessor.setColor(color.r, color.g, color.b, color.a);
      renderProcessor.setWelds(bindings);
      renderProcessor.setWeldedGroups(weldedGroups);
      renderProcessor.setCpuGroups(cpuGroups);
      renderProcessor.setHybridPasses(true, false);
      RenderSystem.setShader(() -> drawShader);
      int defaultTexture = RenderSystem.getShaderTexture(0);
      Texture defaultTextureObject = BBSModClient.getTextures().getLastBound();
      CubicRenderer.processRenderModel(renderProcessor, null, stack, model);
      boolean hasGeometry = entry != null ? entry.hasGeometry : builder != null;
      if (hasGeometry) {
         RenderSystem.setShaderTexture(0, defaultTexture);
         Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(stack.method_23760().method_23761());
         Matrix3f normalMat = new Matrix3f(stack.method_23760().method_23762());
         class_284 normalUniform = drawShader.method_34582("NormalMat");
         if (normalUniform != null) {
            normalUniform.method_39978(normalMat);
         }

         int previousOverlay = cpuOverlay != null ? FormOverlay.bind(cpuOverlay) : 0;
         this.drawImmediate(builder, entry, drawShader, modelView, normalMat, stencilMap, defaultTextureObject, color.a);
         if (cpuOverlay != null) {
            FormOverlay.unbind(previousOverlay);
         }
      }
   }

   private long weldKey(Model model, ShapeKeys keys, int light, int overlay, Color color, boolean cpuOverlayActive, StencilMap stencilMap) {
      long hash = 1125899906842597L;

      for (String material : this.materials) {
         hash = hash * 31L + (long)(FormMaterialLevels.materialVisible(this.form instanceof ModelForm form ? form : null, material) ? 1 : 0);
      }

      for (ModelGroup group : model.getAllGroups()) {
         hash = hash * 31L + (long)(group.isVisible() ? 1 : 0);
         hash = hash * 31L + (long)group.current.contentHash();
         hash = hash * 31L + (long)(group.orient == null ? 0 : group.orient.hashCode());
         hash = hash * 31L + (long)(group.offset == null ? 0 : group.offset.hashCode());
         hash = hash * 31L + (long)group.color.getARGBColor();
         hash = hash * 31L + (long)group.overlay.getARGBColor();
         hash = hash * 31L + (long)Float.floatToIntBits(group.lighting);
      }

      hash = hash * 31L + (long)light;
      hash = hash * 31L + (long)overlay;
      hash = hash * 31L + (long)Float.floatToIntBits(color.r);
      hash = hash * 31L + (long)Float.floatToIntBits(color.g);
      hash = hash * 31L + (long)Float.floatToIntBits(color.b);
      hash = hash * 31L + (long)Float.floatToIntBits(color.a);
      hash = hash * 31L + (long)(cpuOverlayActive ? 1 : 0);
      hash = hash * 31L + (long)(stencilMap == null ? 0 : (stencilMap.increment ? 2 : 1));
      return hash * 31L + (long)(keys == null ? 0 : keys.shapeKeys.hashCode());
   }

   private void drawImmediate(
      class_287 builder,
      WeldGeometryCache.Entry cached,
      class_5944 shader,
      Matrix4f modelView,
      Matrix3f normalMat,
      StencilMap stencilMap,
      Texture texture,
      float alpha
   ) {
      boolean split = FormTranslucentQueue.needsSplit(shader, stencilMap, texture, alpha);
      boolean whole = !split && FormTranslucentQueue.needsWholeDefer(shader, stencilMap, alpha);
      boolean owned = cached == null;
      class_291 buffer;
      if (owned) {
         class_9801 built = builder.method_60794();
         if (built == null) {
            return;
         }

         buffer = new class_291(class_8555.field_44793);
         buffer.method_1353();
         buffer.method_1352(built);
      } else {
         buffer = cached.vbo;
         buffer.method_1353();
      }

      if (!split && !whole) {
         buffer.method_34427(modelView, RenderSystem.getProjectionMatrix(), shader);
         class_291.method_1354();
         if (owned) {
            buffer.close();
         }
      } else {
         if (split) {
            FormTranslucentQueue.setPassMode(shader, 1);
            buffer.method_34427(modelView, RenderSystem.getProjectionMatrix(), shader);
            FormTranslucentQueue.setPassMode(shader, 0);
         }

         class_291.method_1354();
         if (!owned) {
            cached.lentEpoch = RenderFrame.getEpoch();
         }

         Vector3f origin = modelView.transformPosition(new Vector3f());
         if (split) {
            FormTranslucentQueue.add(
               new FormTranslucentQueue.VertexBufferCommand(
                  buffer, owned, () -> shader, 2, true, texture, modelView, normalMat, origin, null, this.isCulling(), null, null
               )
            );
         } else {
            FormTranslucentQueue.add(
               new FormTranslucentQueue.VertexBufferCommand(
                  buffer, owned, () -> shader, 0, true, texture, modelView, normalMat, origin, null, this.isCulling(), null, null
               )
            );
         }
      }
   }

   private Color getCpuOverlay(StencilMap stencilMap, int overlay) {
      if (stencilMap == null && overlay == class_4608.field_21444) {
         Color combined = FormOverlay.combine(this.form instanceof ModelForm form ? form : null, null, null);
         return combined == null ? null : combined.copy();
      } else {
         return null;
      }
   }

   private Set<ModelGroup> collectCpuGroups(Model model, List<WeldBinding> bindings, Set<ModelGroup> weldedGroups) {
      Set<ModelGroup> groups = null;

      for (ModelGroup group : model.getAllGroups()) {
         if (group.isVisible() && (!group.cubes.isEmpty() || !group.meshes.isEmpty())) {
            Map<String, ModelVAO> groupVaos = this.vaos.get(group);
            if (weldedGroups.contains(group) && WeldBinding.hasActiveSeam(bindings, group) || groupVaos == null || groupVaos.isEmpty()) {
               if (groups == null) {
                  groups = new HashSet<>();
               }

               groups.add(group);
            }
         }
      }

      return groups == null ? Set.of() : groups;
   }

   public void render(
      class_4587 stack,
      Supplier<class_5944> program,
      Color color,
      int light,
      int overlay,
      StencilMap stencilMap,
      ShapeKeys keys,
      Function<String, Link> textureResolver
   ) {
      class_5944 shader = program.get();
      if (this.model instanceof Model model) {
         List<WeldBinding> bindings = this.getWeldBindings();
         if (bindings.isEmpty() && (!this.partialVaos || this.vaos.isEmpty())) {
            if (this.isVAORendered()) {
               CubicVAORenderer renderProcessor = new CubicVAORenderer(shader, this, light, overlay, stencilMap, keys, textureResolver);
               renderProcessor.setColor(color.r, color.g, color.b, color.a);
               CubicRenderer.processRenderModel(renderProcessor, null, stack, model);
            } else {
               CubicCubeRenderer renderProcessor = new CubicCubeRenderer(light, overlay, stencilMap, keys);
               renderProcessor.setMaterialVisibility(
                  material -> FormMaterialLevels.materialVisible(this.form instanceof ModelForm form ? form : null, material)
               );
               Color cpuOverlay = this.getCpuOverlay(stencilMap, overlay);
               renderProcessor.setCpuOverlayActive(cpuOverlay != null);
               renderProcessor.setColor(color.r, color.g, color.b, color.a);
               RenderSystem.setShader(() -> shader);
               class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1580);
               CubicRenderer.processRenderModel(renderProcessor, builder, stack, model);
               int previousOverlay = cpuOverlay != null ? FormOverlay.bind(cpuOverlay) : 0;
               this.drawImmediate(
                  builder, null, shader, new Matrix4f(RenderSystem.getModelViewMatrix()), null, stencilMap, BBSModClient.getTextures().getLastBound(), color.a
               );
               if (cpuOverlay != null) {
                  FormOverlay.unbind(previousOverlay);
               }
            }
         } else {
            this.renderHybrid(stack, shader, color, light, overlay, stencilMap, keys, textureResolver, model, bindings);
         }
      } else if (this.model instanceof BOBJModel modelx) {
         List<BOBJModelVAO> vaos = modelx.getVaos();
         if (!vaos.isEmpty()) {
            stack.method_22903();
            stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
            modelx.getArmature().setupMatrices();
            long armatureKey = RenderFrame.isEnabled() ? BOBJModelVAO.armatureKey(modelx.getArmature()) : Long.MIN_VALUE;
            ModelForm modelForm = this.form instanceof ModelForm form ? form : null;
            boolean hurtFlash = overlay != class_4608.field_21444;

            for (BOBJModelVAO vao : vaos) {
               if (FormMaterialLevels.materialVisible(modelForm, vao.data.mesh.name)) {
                  Texture texture = null;
                  if (textureResolver != null) {
                     Link link = textureResolver.apply(vao.data.mesh.name);
                     if (link != null) {
                        Texture var34 = BBSModClient.getTextures().getTexture(link);
                        texture = FormPbr.resolveAlbedo(modelForm, vao.data.mesh.name, link, var34);
                        BBSModClient.getTextures().bindTexture(texture);
                     }
                  }

                  if (texture == null) {
                     texture = BBSModClient.getTextures().getLastBound();
                  }

                  vao.updateMesh(stencilMap, armatureKey);
                  Color overlayColor = stencilMap == null && !hurtFlash ? FormOverlay.combine(modelForm, vao.data.mesh.name, null) : null;
                  int meshOverlay = overlayColor != null ? 0 : overlay;
                  int previousOverlay = overlayColor != null ? FormOverlay.bind(overlayColor) : 0;
                  if (FormTranslucentQueue.needsSplit(shader, stencilMap, texture, color.a)) {
                     Matrix4f modelView = ModelVAORenderer.captureModelView(stack);
                     Matrix3f normalMat = new Matrix3f(stack.method_23760().method_23762());
                     FormTranslucentQueue.setPassMode(shader, 1);
                     vao.render(shader, modelView, normalMat, color.r, color.g, color.b, color.a, stencilMap, light, meshOverlay);
                     FormTranslucentQueue.setPassMode(shader, 0);
                     FormTranslucentQueue.add(
                        new FormTranslucentQueue.BOBJCommand(
                              vao,
                              vao.snapshotArmature(),
                              vao.getUploadCount(),
                              texture,
                              modelView,
                              normalMat,
                              color.r,
                              color.g,
                              color.b,
                              color.a,
                              light,
                              meshOverlay,
                              this.isCulling()
                           )
                           .overlayColor(overlayColor)
                     );
                  } else if (FormTranslucentQueue.needsWholeDefer(shader, stencilMap, color.a)) {
                     Matrix4f modelView = ModelVAORenderer.captureModelView(stack);
                     Matrix3f normalMat = new Matrix3f(stack.method_23760().method_23762());
                     FormTranslucentQueue.add(
                        new FormTranslucentQueue.BOBJCommand(
                              vao,
                              () -> shader,
                              0,
                              true,
                              vao.snapshotArmature(),
                              vao.getUploadCount(),
                              texture,
                              modelView,
                              normalMat,
                              color.r,
                              color.g,
                              color.b,
                              color.a,
                              light,
                              meshOverlay,
                              this.isCulling()
                           )
                           .overlayColor(overlayColor)
                     );
                  } else {
                     vao.render(shader, stack, color.r, color.g, color.b, color.a, stencilMap, light, meshOverlay);
                  }

                  if (overlayColor != null) {
                     FormOverlay.unbind(previousOverlay);
                  }
               }
            }

            stack.method_22909();
         }
      }
   }
}
