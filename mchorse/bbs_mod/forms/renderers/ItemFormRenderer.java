package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.ItemForm;
import mchorse.bbs_mod.forms.renderers.utils.FormColorBlend;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ItemFormRenderer extends FormRenderer<ItemForm> {
   public ItemFormRenderer(ItemForm form) {
      super(form);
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
      matrices.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
      matrices.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
      Color set = Color.white();
      FormColorBlend.blend(set, this.form.color.get());
      consumers.setSubstitute(BBSRendering.getColorConsumer(set));
      consumers.setUI(true);
      class_310.method_1551()
         .method_1480()
         .method_23178(
            this.form.stack.get(), this.form.modelTransform.get(), 240, class_4608.field_21444, matrices, consumers, class_310.method_1551().field_1687, 0
         );
      consumers.method_22993();
      consumers.setUI(false);
      consumers.setSubstitute(null);
      matrices.method_22909();
   }

   @Override
   protected void render3D(FormRenderingContext context) {
      CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
      int light = context.light;
      context.stack.method_22903();
      if (context.isPicking()) {
         CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
            this.setupTarget(context, BBSShaders.getPickerModelsProgram());
            RenderSystem.setShader(BBSShaders::getPickerModelsProgram);
         });
         light = 0;
      } else {
         CustomVertexConsumerProvider.hijackVertexFormat(l -> RenderSystem.enableBlend());
      }

      BlockFormRenderer.color.set(context.color);
      FormColorBlend.blend(BlockFormRenderer.color, this.form.color.get());
      if (!context.isPicking()) {
         Vector3f origin = context.stack.method_23760().method_23761().getTranslation(new Vector3f());
         FormTranslucentQueue.setSortOrigin(new Matrix4f(RenderSystem.getModelViewMatrix()).transformPosition(origin));
      }

      consumers.setSubstitute(BBSRendering.getColorConsumer(BlockFormRenderer.color));
      class_310.method_1551()
         .method_1480()
         .method_23178(this.form.stack.get(), this.form.modelTransform.get(), light, context.overlay, context.stack, consumers, context.entity.getWorld(), 0);
      consumers.method_22993();
      consumers.setSubstitute(null);
      FormTranslucentQueue.setSortOrigin(null);
      CustomVertexConsumerProvider.clearRunnables();
      context.stack.method_22909();
      RenderSystem.enableDepthTest();
   }
}
