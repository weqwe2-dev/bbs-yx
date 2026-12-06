package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import mchorse.bbs_mod.api.client.events.StructureRenderEvents;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.forms.renderers.utils.FormColorBlend;
import mchorse.bbs_mod.forms.renderers.utils.FormOverlay;
import mchorse.bbs_mod.forms.structure.BakedStructure;
import mchorse.bbs_mod.forms.structure.StructureManager;
import mchorse.bbs_mod.forms.structure.StructureRenderData;
import mchorse.bbs_mod.forms.structure.StructureRenderWorld;
import mchorse.bbs_mod.forms.structure.StructureWorld;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.OverlayBlend;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1921;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_824;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class StructureFormRenderer extends FormRenderer<StructureForm> {
   private static final Color COLOR = new Color();
   private static final Color OVERLAY = new Color();
   private String lastStructure;
   private String lastBiome;
   private int lastGeneration = -1;
   private StructureRenderData data;
   private StructureRenderWorld world;
   private BakedStructure baked;
   private List<class_2586> blockEntities;
   private final Set<class_2338> erroredBlockEntities = new HashSet<>();
   private class_1937 structureWorld;
   private final Vector3f offset = new Vector3f();
   private Vector3f partOffset;
   private static int blockEntityDepth;

   protected StructureFormRenderer(StructureForm form, StructureRenderData data, String biome, Vector3f offset) {
      super(form);
      this.data = Objects.requireNonNull(data);
      this.world = new StructureRenderWorld(data, biome);
      this.partOffset = new Vector3f(offset);
   }

   public StructureFormRenderer(StructureForm form) {
      super(form);
   }

   private void ensureData() {
      if (this.partOffset == null) {
         int generation = StructureManager.getGeneration();
         String structure = this.form.structure.get();
         String biome = this.form.biome.get();
         if (generation != this.lastGeneration || !Objects.equals(structure, this.lastStructure)) {
            this.lastGeneration = generation;
            this.lastStructure = structure;
            this.reset();
         }

         if (this.data == null) {
            this.data = StructureManager.get(structure);
            if (this.data == null) {
               return;
            }
         }

         if (this.world == null || !Objects.equals(biome, this.lastBiome)) {
            this.lastBiome = biome;
            this.world = new StructureRenderWorld(this.data, biome);
         }
      }
   }

   private Vector3f getOffset() {
      if (this.partOffset != null) {
         return this.partOffset;
      } else {
         class_2382 size = this.data.size;
         Vector3f origin = this.form.origin.get();
         return this.offset.set((float)(-size.method_10263()) / 2.0F - origin.x, -origin.y, (float)(-size.method_10260()) / 2.0F - origin.z);
      }
   }

   private static void setupOverlay(class_1921 layer, Color overlay) {
      if (layer == BakedStructure.OVERLAY_LAYER) {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ONE, class_4534.ONE_MINUS_SRC_ALPHA);
         RenderSystem.enableCull();
         FormOverlay.bind(OVERLAY.set(overlay.r, overlay.g, overlay.b, 1.0F));
      } else {
         FormOverlay.bind(overlay);
      }
   }

   private void reset() {
      this.data = null;
      this.world = null;
      this.baked = null;
      this.blockEntities = null;
      this.structureWorld = null;
      this.erroredBlockEntities.clear();
   }

   private void ensureBaked() {
      if (this.baked == null || !this.baked.isValidFor(this.world)) {
         this.baked = BakedStructure.bake(this.data, this.world);
      }
   }

   private void renderBlockEntities(class_4587 matrices, CustomVertexConsumerProvider consumers, int light, int overlay) {
      if (blockEntityDepth < 2) {
         blockEntityDepth++;

         try {
            this.doRenderBlockEntities(matrices, consumers, light, overlay);
         } finally {
            blockEntityDepth--;
         }
      }
   }

   private void doRenderBlockEntities(class_4587 matrices, CustomVertexConsumerProvider consumers, int light, int overlay) {
      if (this.blockEntities == null) {
         class_1937 client = class_310.method_1551().field_1687;
         if (client == null) {
            return;
         }

         this.blockEntities = new ArrayList<>();
         this.erroredBlockEntities.clear();
         Map<class_2338, class_2586> byPos = new HashMap<>();

         for (Entry<class_2338, class_2487> e : this.data.getBlockEntities().entrySet()) {
            try {
               class_2586 blockEntity = class_2586.method_11005(e.getKey(), this.data.getBlockState(e.getKey()), e.getValue(), client.method_30349());
               if (blockEntity != null) {
                  this.blockEntities.add(blockEntity);
                  byPos.put(e.getKey(), blockEntity);
               }
            } catch (Exception var12) {
               var12.printStackTrace();
            }
         }

         this.structureWorld = StructureWorld.create(this.data, byPos);
      }

      if (!this.blockEntities.isEmpty()) {
         class_824 dispatcher = class_310.method_1551().method_31975();

         for (class_2586 blockEntity : this.blockEntities) {
            class_2338 pos = blockEntity.method_11016();
            if (!this.erroredBlockEntities.contains(pos)) {
               blockEntity.method_31662((class_1937)(this.structureWorld != null ? this.structureWorld : class_310.method_1551().field_1687));
               class_4587 local = new class_4587();
               local.method_23760().method_23761().set(matrices.method_23760().method_23761());
               local.method_23760().method_23762().set(matrices.method_23760().method_23762());
               local.method_46416((float)pos.method_10263(), (float)pos.method_10264(), (float)pos.method_10260());

               try {
                  dispatcher.method_23077(blockEntity, local, consumers, light, overlay);
               } catch (Exception var11) {
                  this.erroredBlockEntities.add(pos);
                  var11.printStackTrace();
               }
            }
         }
      }
   }

   @Override
   public void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      this.ensureData();
      if (this.world == null) {
         this.renderPlaceholderBlock(context, x1, y1, x2, y2);
      } else {
         context.batcher.getContext().method_51452();
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         class_4587 matrices = context.batcher.getContext().method_51448();
         Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);
         Color overlay = this.form.overlayColor.get();
         boolean overlayActive = OverlayBlend.isActive(overlay);
         int previousOverlayTexture = 0;
         if (overlayActive) {
            previousOverlayTexture = FormOverlay.bind(overlay);
            CustomVertexConsumerProvider.hijackVertexFormat(layer -> setupOverlay(layer, overlay));
         }

         matrices.method_22903();

         try {
            MatrixStackUtils.multiply(matrices, uiMatrix);
            class_2382 size = this.data.size;
            float max = (float)Math.max(size.method_10263(), Math.max(size.method_10264(), size.method_10260()));
            float scale = (max > 0.0F ? 1.0F / max : 1.0F) * this.form.uiScale.get();
            Vector3f offset = this.getOffset();
            matrices.method_22905(scale, scale, scale);
            matrices.method_46416(offset.x, offset.y, offset.z);
            matrices.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
            matrices.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
            this.ensureBaked();
            Color set = Color.white();
            FormColorBlend.blend(set, this.form.color.get());
            consumers.setUI(true);
            this.baked.render(matrices.method_23760(), consumers, 15728880, set.getARGBColor());
            if (overlayActive && !BakedStructure.usesEntityLayers()) {
               this.baked.renderOverlay(matrices.method_23760(), consumers, 15728880, overlay.a * set.a);
            }

            consumers.setSubstitute(BBSRendering.getColorConsumer(set));
            this.renderBlockEntities(matrices, consumers, 15728880, class_4608.field_21444);
            consumers.method_22993();
         } finally {
            consumers.setSubstitute(null);
            consumers.setUI(false);
            CustomVertexConsumerProvider.clearRunnables();
            if (overlayActive) {
               FormOverlay.unbind(previousOverlayTexture);
            }

            matrices.method_22909();
         }
      }
   }

   private void renderPlaceholderBlock(UIContext context, int x1, int y1, int x2, int y2) {
      context.batcher.getContext().method_51452();
      CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
      class_4587 matrices = context.batcher.getContext().method_51448();
      Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);
      matrices.method_22903();

      try {
         MatrixStackUtils.multiply(matrices, uiMatrix);
         matrices.method_22905(this.form.uiScale.get(), this.form.uiScale.get(), this.form.uiScale.get());
         matrices.method_46416(-0.5F, 0.0F, -0.5F);
         matrices.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
         matrices.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
         consumers.setUI(true);
         class_310.method_1551().method_1541().method_3353(class_2246.field_10465.method_9564(), matrices, consumers, 240, class_4608.field_21444);
         consumers.method_22993();
      } finally {
         consumers.setUI(false);
         matrices.method_22909();
      }
   }

   @Override
   protected void render3D(FormRenderingContext context) {
      this.ensureData();
      if (this.partOffset != null
         || this.data == null
         || !((StructureRenderEvents.Render)StructureRenderEvents.RENDER.invoker()).render(this, this.form, this.data, context)) {
         if (this.world != null) {
            CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
            Vector3f offset = this.getOffset();
            Color overlay = this.form.overlayColor.get();
            boolean overlayActive = !context.isPicking() && OverlayBlend.isActive(overlay);
            int previousOverlayTexture = overlayActive ? FormOverlay.bind(overlay) : 0;
            context.stack.method_22903();
            if (context.world != null) {
               context.world.method_22903();
            }

            try {
               context.stack.method_46416(offset.x, offset.y, offset.z);
               if (context.world != null) {
                  context.world.method_46416(offset.x, offset.y, offset.z);
               }

               COLOR.set(context.color);
               FormColorBlend.blend(COLOR, this.form.color.get());
               this.ensureBaked();
               if (context.isPicking()) {
                  CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
                     this.setupTarget(context, BBSShaders.getPickerModelsProgram());
                     RenderSystem.setShader(BBSShaders::getPickerModelsProgram);
                  });
                  this.baked.render(context.stack.method_23760(), consumers, context.light, -1);
               } else {
                  boolean faded = COLOR.a < 1.0F;
                  CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
                     if (faded) {
                        RenderSystem.enableBlend();
                     }

                     if (overlayActive) {
                        setupOverlay(layer, overlay);
                     }
                  });
                  this.baked.render(context.stack.method_23760(), consumers, context.light, COLOR.getARGBColor());
                  if (overlayActive && !BakedStructure.usesEntityLayers()) {
                     this.baked.renderOverlay(context.stack.method_23760(), consumers, context.light, overlay.a * COLOR.a);
                  }

                  consumers.setSubstitute(BBSRendering.getColorConsumer(COLOR));
                  this.renderBlockEntities(context.stack, consumers, context.light, context.overlay);
               }

               consumers.method_22993();
            } finally {
               consumers.setSubstitute(null);
               CustomVertexConsumerProvider.clearRunnables();
               if (overlayActive) {
                  FormOverlay.unbind(previousOverlayTexture);
               }

               context.stack.method_22909();
               if (context.world != null) {
                  context.world.method_22909();
               }

               RenderSystem.enableDepthTest();
            }
         }
      }
   }
}
