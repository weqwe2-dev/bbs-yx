package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.BlockForm;
import mchorse.bbs_mod.forms.renderers.utils.FluidVertexConsumer;
import mchorse.bbs_mod.forms.renderers.utils.FormColorBlend;
import mchorse.bbs_mod.forms.renderers.utils.FormOverlay;
import mchorse.bbs_mod.forms.renderers.utils.SingleBlockRenderView;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.OverlayBlend;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1059;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2464;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_4722;
import net.minecraft.class_811;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BlockFormRenderer extends FormRenderer<BlockForm> {
   public static final class_1921 OVERLAY_TRANSLUCENT_LAYER = class_1921.method_24294(class_1059.field_5275, false);
   public static final Color color = new Color();
   private final SingleBlockRenderView fluidView = new SingleBlockRenderView();
   private class_2586 blockEntity;
   private class_2680 blockEntityState;

   public BlockFormRenderer(BlockForm form) {
      super(form);
   }

   private static class_4597 overlayProvider(class_4597 consumers) {
      return layer -> consumers.getBuffer(layer != class_4722.method_24076() && layer != class_4722.method_29382() ? layer : OVERLAY_TRANSLUCENT_LAYER);
   }

   private static void setupOverlay(class_1921 layer, Color overlay) {
      if (layer == OVERLAY_TRANSLUCENT_LAYER) {
         RenderSystem.enableCull();
      }

      FormOverlay.bind(overlay);
   }

   @Override
   public void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      context.batcher.getContext().method_51452();
      CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
      class_4587 matrices = context.batcher.getContext().method_51448();
      Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);
      matrices.method_22903();
      MatrixStackUtils.multiply(matrices, uiMatrix);
      matrices.method_22905(this.form.uiScale.get(), this.form.uiScale.get(), this.form.uiScale.get());
      matrices.method_46416(-0.5F, 0.0F, -0.5F);
      matrices.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
      matrices.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
      Color set = Color.white();
      FormColorBlend.blend(set, this.form.color.get());
      Color overlay = this.form.overlayColor.get();
      boolean overlayActive = OverlayBlend.isActive(overlay);
      int previousOverlayTexture = 0;
      if (overlayActive) {
         previousOverlayTexture = FormOverlay.bind(overlay);
         CustomVertexConsumerProvider.hijackVertexFormat(layer -> setupOverlay(layer, overlay));
      }

      consumers.setSubstitute(BBSRendering.getColorConsumer(set));
      consumers.setUI(true);
      this.renderBlock(matrices, (class_4597)(overlayActive ? overlayProvider(consumers) : consumers), 240, class_4608.field_21444, false);
      consumers.method_22993();
      consumers.setUI(false);
      consumers.setSubstitute(null);
      if (overlayActive) {
         CustomVertexConsumerProvider.clearRunnables();
         FormOverlay.unbind(previousOverlayTexture);
      }

      matrices.method_22909();
   }

   @Override
   protected void render3D(FormRenderingContext context) {
      CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
      int light = context.light;
      context.stack.method_22903();
      if (context.world != null) {
         context.world.method_22903();
      }

      context.stack.method_46416(-0.5F, 0.0F, -0.5F);
      if (context.world != null) {
         context.world.method_46416(-0.5F, 0.0F, -0.5F);
      }

      Color overlay = this.form.overlayColor.get();
      boolean overlayActive = !context.isPicking() && OverlayBlend.isActive(overlay);
      int previousOverlayTexture = overlayActive ? FormOverlay.bind(overlay) : 0;
      if (context.isPicking()) {
         CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
            this.setupTarget(context, BBSShaders.getPickerModelsProgram());
            RenderSystem.setShader(BBSShaders::getPickerModelsProgram);
         });
         light = 0;
      } else {
         CustomVertexConsumerProvider.hijackVertexFormat(l -> {
            RenderSystem.enableBlend();
            if (overlayActive) {
               setupOverlay(l, overlay);
            }
         });
      }

      color.set(context.color);
      FormColorBlend.blend(color, this.form.color.get());
      if (!context.isPicking()) {
         Vector3f origin = context.stack.method_23760().method_23761().getTranslation(new Vector3f());
         FormTranslucentQueue.setSortOrigin(new Matrix4f(RenderSystem.getModelViewMatrix()).transformPosition(origin));
      }

      consumers.setSubstitute(BBSRendering.getColorConsumer(color));
      consumers.setOverlay(overlayActive ? overlay : null);
      this.renderBlock(context.stack, (class_4597)(overlayActive ? overlayProvider(consumers) : consumers), light, context.overlay, context.isPicking());
      consumers.method_22993();
      consumers.setSubstitute(null);
      consumers.setOverlay(null);
      FormTranslucentQueue.setSortOrigin(null);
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

   private void renderBlock(class_4587 matrices, class_4597 consumers, int light, int overlay, boolean picking) {
      class_310 mc = class_310.method_1551();
      class_2680 state = this.form.blockState.get();
      class_2464 type = state.method_26217();
      class_3610 fluidState = state.method_26227();
      if (!fluidState.method_15769()) {
         class_1921 layer = class_4696.method_23683(fluidState.method_15759(), false);
         FluidVertexConsumer consumer = new FluidVertexConsumer(consumers.getBuffer(layer), matrices.method_23760(), overlay);
         mc.method_1541().method_3352(class_2338.field_10980, this.fluidView.set(state, light), consumer, state, fluidState);
      }

      if (type != class_2464.field_11455) {
         mc.method_1541().method_3353(state, matrices, consumers, light, overlay);
      }

      if (!picking) {
         if (type == class_2464.field_11456 || !this.renderBlockEntity(mc, state, matrices, consumers, light, overlay)) {
            if (type == class_2464.field_11455 && fluidState.method_15769()) {
               class_1799 stack = new class_1799(state.method_26204());
               if (!stack.method_7960()) {
                  matrices.method_22903();
                  matrices.method_46416(0.5F, 0.5F, 0.5F);
                  mc.method_1480().method_23178(stack, class_811.field_4315, light, overlay, matrices, consumers, mc.field_1687, 0);
                  matrices.method_22909();
               }
            }
         }
      }
   }

   private boolean renderBlockEntity(class_310 mc, class_2680 state, class_4587 matrices, class_4597 consumers, int light, int overlay) {
      if (!(state.method_26204() instanceof class_2343 provider)) {
         return false;
      } else {
         if (this.blockEntity == null || this.blockEntityState != state) {
            this.blockEntity = provider.method_10123(class_2338.field_10980, state);
            this.blockEntityState = state;
         }

         if (this.blockEntity == null) {
            return false;
         } else {
            if (this.blockEntity.method_10997() != mc.field_1687) {
               this.blockEntity.method_31662(mc.field_1687);
            }

            return mc.method_31975().method_23077(this.blockEntity, matrices, consumers, light, overlay);
         }
      }
   }
}
