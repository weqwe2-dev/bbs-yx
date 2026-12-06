package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.LabelForm;
import mchorse.bbs_mod.forms.renderers.utils.FormColorBlend;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.OverlayBlend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_291;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import net.minecraft.class_291.class_8555;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class LabelFormRenderer extends FormRenderer<LabelForm> {
   public static void fillQuad(
      class_287 builder,
      class_4587 stack,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4,
      float r,
      float g,
      float b,
      float a
   ) {
      Matrix4f matrix4f = stack.method_23760().method_23761();
      builder.method_22918(matrix4f, x1, y1, z1).method_22915(r, g, b, a).method_22913(0.0F, 0.0F);
      builder.method_22918(matrix4f, x2, y2, z2).method_22915(r, g, b, a).method_22913(0.0F, 0.0F);
      builder.method_22918(matrix4f, x3, y3, z3).method_22915(r, g, b, a).method_22913(0.0F, 0.0F);
      builder.method_22918(matrix4f, x1, y1, z1).method_22915(r, g, b, a).method_22913(0.0F, 0.0F);
      builder.method_22918(matrix4f, x3, y3, z3).method_22915(r, g, b, a).method_22913(0.0F, 0.0F);
      builder.method_22918(matrix4f, x4, y4, z4).method_22915(r, g, b, a).method_22913(0.0F, 0.0F);
   }

   public LabelFormRenderer(LabelForm form) {
      super(form);
   }

   private FontRenderer getFont(float scale) {
      FontRenderer font = BBSModClient.getFonts().get(this.form.font.get(), this.form.fontSize.get(), scale);
      return font == null ? Batcher2D.getDefaultTextRenderer() : font;
   }

   private int getLineHeight(FontRenderer font) {
      int lineHeight = this.form.lineHeight.get();
      return lineHeight > 0 ? lineHeight : font.getLineHeight();
   }

   @Override
   public void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      int color = this.form.color.get().getARGBColor();
      String text = StringUtils.processColoredText(this.form.text.get());
      FontRenderer font = this.getFont((float)class_310.method_1551().method_22683().method_4495());
      FontRenderer previous = context.batcher.setFont(font);

      try {
         List<String> wrap = font.wrap(text, x2 - x1 - 4);
         int th = font.getHeight();
         int lineHeight = th + 4;
         int h = th + (wrap.size() - 1) * lineHeight;
         int y = (y2 + y1) / 2 - h / 2;

         for (String s : wrap) {
            context.batcher.textShadow(s, (float)(x1 + 2), (float)y, color);
            y += lineHeight;
         }
      } finally {
         context.batcher.setFont(previous);
      }
   }

   @Override
   public void render3D(FormRenderingContext context) {
      context.stack.method_22903();
      if (this.form.billboard.get()) {
         MatrixStackUtils.billboard(context.stack);
      }

      FontRenderer font = this.getFont(Float.MAX_VALUE);
      CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
      float scale = 0.0625F;
      int light = context.light;
      MatrixStackUtils.scaleStack(context.stack, scale, -scale, scale);
      RenderSystem.disableCull();
      if (context.isPicking()) {
         CustomVertexConsumerProvider.hijackVertexFormat(layer -> {
            this.setupTarget(context, BBSShaders.getPickerModelsProgram());
            RenderSystem.setShader(BBSShaders::getPickerModelsProgram);
         });
         light = 0;
      }

      boolean grouped = !context.isPicking() && FormTranslucentQueue.isActive();
      if (grouped) {
         Vector3f origin = context.stack.method_23760().method_23761().getTranslation(new Vector3f());
         FormTranslucentQueue.beginGroup(new Matrix4f(RenderSystem.getModelViewMatrix()).transformPosition(origin), false);
      }

      if (this.form.max.get() <= 10) {
         this.renderString(context, consumers, font, light);
      } else {
         this.renderLimitedString(context, consumers, font, light);
      }

      if (grouped) {
         FormTranslucentQueue.endGroup();
      }

      CustomVertexConsumerProvider.clearRunnables();
      RenderSystem.enableDepthTest();
      RenderSystem.enableCull();
      context.stack.method_22909();
   }

   private void renderString(FormRenderingContext context, CustomVertexConsumerProvider consumers, FontRenderer font, int light) {
      class_327 renderer = font.getRenderer();
      String content = StringUtils.processColoredText(this.form.text.get());
      float transition = context.getTransition();
      int w = renderer.method_1727(content) - 1;
      int h = font.getHeight();
      int x = (int)((float)(-w) * this.form.anchorX.get());
      int y = (int)((float)(-h) * this.form.anchorY.get());
      Color shadowColor = this.form.shadowColor.get().copy();
      Color color = new Color().set(context.color, true);
      FormColorBlend.blend(color, this.form.color.get());
      OverlayBlend.apply(color, this.form.overlayColor.get());
      shadowColor.mul(context.color);
      if (shadowColor.a > 0.0F) {
         context.stack.method_22903();
         context.stack.method_46416(0.0F, 0.0F, -0.1F);
         renderer.method_27521(
            content,
            (float)x + this.form.shadowX.get(),
            (float)y + this.form.shadowY.get(),
            shadowColor.getARGBColor(),
            false,
            context.stack.method_23760().method_23761(),
            consumers,
            class_6415.field_33993,
            0,
            light
         );
         context.stack.method_22909();
      }

      renderer.method_27521(
         content, (float)x, (float)y, color.getARGBColor(), false, context.stack.method_23760().method_23761(), consumers, class_6415.field_33993, 0, light
      );
      RenderSystem.enableDepthTest();
      consumers.method_22993();
      this.renderShadow(context, x, y, w, h);
   }

   private void renderLimitedString(FormRenderingContext context, CustomVertexConsumerProvider consumers, FontRenderer font, int light) {
      class_327 renderer = font.getRenderer();
      int lineHeight = this.getLineHeight(font);
      float transition = context.getTransition();
      int w = 0;
      int h = font.getHeight();
      String content = StringUtils.processColoredText(this.form.text.get());
      List<String> lines = FontRenderer.wrap(renderer, content, this.form.max.get());
      if (lines.size() <= 1) {
         this.renderString(context, consumers, font, light);
      } else {
         for (int i = 0; i < lines.size(); i++) {
            lines.set(i, lines.get(i).trim());
         }

         for (String line : lines) {
            w = Math.max(renderer.method_1727(line) - 1, w);
            h += lineHeight;
         }

         h -= lineHeight;
         int x = (int)((float)(-w) * this.form.anchorX.get());
         int y = (int)((float)(-h) * this.form.anchorY.get());
         int y2 = y;
         Color shadowColor = this.form.shadowColor.get().copy();
         shadowColor.mul(context.color);
         if (shadowColor.a > 0.0F) {
            context.stack.method_22903();
            context.stack.method_46416(0.0F, 0.0F, -0.1F);

            for (String line : lines) {
               int x2 = x + (this.form.anchorLines.get() ? (int)((float)(w - renderer.method_1727(line)) * this.form.anchorX.get()) : 0);
               renderer.method_27521(
                  line,
                  (float)x2 + this.form.shadowX.get(),
                  (float)y2 + this.form.shadowY.get(),
                  shadowColor.getARGBColor(),
                  false,
                  context.stack.method_23760().method_23761(),
                  consumers,
                  class_6415.field_33993,
                  0,
                  light
               );
               y2 += lineHeight;
            }

            context.stack.method_22909();
            y2 = y;
         }

         Color cColor = new Color().set(context.color, true);
         FormColorBlend.blend(cColor, this.form.color.get());
         OverlayBlend.apply(cColor, this.form.overlayColor.get());
         int color = cColor.getARGBColor();

         for (String line : lines) {
            int x2 = x + (this.form.anchorLines.get() ? (int)((float)(w - renderer.method_1727(line)) * this.form.anchorX.get()) : 0);
            renderer.method_27521(
               line, (float)x2, (float)y2, color, false, context.stack.method_23760().method_23761(), consumers, class_6415.field_33993, 0, light
            );
            y2 += lineHeight;
         }

         consumers.method_22993();
         RenderSystem.enableDepthTest();
         this.renderShadow(context, x, y, w, h);
      }
   }

   private void renderShadow(FormRenderingContext context, int x, int y, int w, int h) {
      float offset = this.form.offset.get();
      Color color = this.form.background.get().copy();
      color.mul(context.color);
      if (!(color.a <= 0.0F)) {
         context.stack.method_22903();
         context.stack.method_46416(0.0F, 0.0F, -0.2F);
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         fillQuad(
            builder,
            context.stack,
            (float)(x + w) + offset,
            (float)y - offset,
            0.0F,
            (float)x - offset,
            (float)y - offset,
            0.0F,
            (float)x - offset,
            (float)(y + h) + offset,
            0.0F,
            (float)(x + w) + offset,
            (float)(y + h) + offset,
            0.0F,
            color.r,
            color.g,
            color.b,
            color.a
         );
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.setShader(class_757::method_34540);
         class_9801 built = builder.method_60794();
         if (built != null) {
            if (FormTranslucentQueue.isGroupOpen()) {
               class_291 buffer = new class_291(class_8555.field_44793);
               buffer.method_1353();
               buffer.method_1352(built);
               class_291.method_1354();
               FormTranslucentQueue.add(
                  new FormTranslucentQueue.VertexBufferCommand(
                     buffer,
                     class_757::method_34540,
                     null,
                     new Matrix4f(RenderSystem.getModelViewMatrix()),
                     null,
                     new Vector3f(FormTranslucentQueue.getSortOrigin()),
                     null,
                     false,
                     null,
                     null
                  )
               );
            } else {
               class_286.method_43433(built);
            }
         }

         context.stack.method_22909();
      }
   }
}
