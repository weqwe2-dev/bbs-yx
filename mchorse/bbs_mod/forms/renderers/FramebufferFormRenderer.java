package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.IntBuffer;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.FormRenderLast;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.FramebufferForm;
import mchorse.bbs_mod.forms.renderers.utils.FramebufferDebug;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.graphics.Framebuffer;
import mchorse.bbs_mod.graphics.FramebufferPool;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.Quad;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.joml.Vectors;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_291;
import net.minecraft.class_293;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_5944;
import net.minecraft.class_757;
import net.minecraft.class_765;
import net.minecraft.class_7833;
import net.minecraft.class_8251;
import net.minecraft.class_9801;
import net.minecraft.class_291.class_8555;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class FramebufferFormRenderer extends FormRenderer<FramebufferForm> {
   private static final Quad quad = new Quad();
   private static final Quad uvQuad = new Quad();
   private IEntity entity = new StubEntity();
   private static int renderDepth;

   public FramebufferFormRenderer(FramebufferForm form) {
      super(form);
   }

   @Override
   protected void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      if (this.form.parts.getAll().isEmpty()) {
         int size = 32;
         context.batcher.scaledIcon(Icons.PLAYER, -1, (float)(x1 + x2 - size) / 2.0F, (float)(y1 + y2 - size) / 2.0F, (float)size);
      } else {
         class_4587 stack = context.batcher.getContext().method_51448();
         Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);
         RenderSystem.depthFunc(515);
         stack.method_22903();
         this.applyTransforms(uiMatrix, context.getTransition());
         MatrixStackUtils.multiply(stack, uiMatrix);
         stack.method_22907(class_7833.field_40715.rotationDegrees(180.0F));
         stack.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
         stack.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
         this.renderBodyParts(
            new FormRenderingContext()
               .set(FormRenderType.ENTITY, this.entity, stack, class_765.method_23687(15, 15), class_4608.field_21444, context.getTransition())
               .inUI()
         );
         stack.method_22909();
         RenderSystem.depthFunc(519);
      }
   }

   @Override
   public void renderBodyParts(FormRenderingContext context) {
      FramebufferPool pool = BBSModClient.getFramebuffers().getFormFramebuffers();
      Framebuffer framebuffer = pool.get(MathUtils.clamp(this.form.width.get(), 2, 4096), MathUtils.clamp(this.form.height.get(), 2, 4096));
      boolean outermost = renderDepth == 0;
      BBSProfiler.count(BBSProfiler.Section.FRAMEBUFFER_RENDERS);
      if (outermost) {
         BBSProfiler.begin(BBSProfiler.Timer.FRAMEBUFFER_FORMS);
      }

      renderDepth++;
      FramebufferDebug.beginRender(this.form, context, framebuffer);

      try {
         this.renderFramebuffer(context, framebuffer);
      } finally {
         renderDepth--;
         FramebufferDebug.endRender();
         pool.release(framebuffer);
         if (outermost) {
            BBSProfiler.end(BBSProfiler.Timer.FRAMEBUFFER_FORMS);
         }
      }
   }

   @Override
   protected void renderBodyPart(BodyPart part, FormRenderingContext context) {
      if (!FramebufferDebug.inside()) {
         super.renderBodyPart(part, context);
      } else {
         String name = part.getForm() == null ? "null" : part.getForm().getClass().getSimpleName();
         FramebufferDebug.log("part", "begin " + name + " id=" + part.getId() + " | " + FramebufferDebug.bindings());
         super.renderBodyPart(part, context);
         FramebufferDebug.log("part", "end " + name + " | " + FramebufferDebug.bindings());
         FramebufferDebug.log("part", "end " + name + " | " + FramebufferDebug.glState());
         FramebufferDebug.readViewport("part end " + name);
      }
   }

   private void renderFramebuffer(FormRenderingContext context, Framebuffer framebuffer) {
      MemoryStack stack = MemoryStack.stackPush();

      int x;
      int y;
      int width;
      int height;
      try {
         IntBuffer viewport = stack.mallocInt(4);
         GL30.glGetIntegerv(2978, viewport);
         x = viewport.get(0);
         y = viewport.get(1);
         width = viewport.get(2);
         height = viewport.get(3);
      } catch (Throwable var28) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var26) {
               var28.addSuppressed(var26);
            }
         }

         throw var28;
      }

      if (stack != null) {
         stack.close();
      }

      int prevDraw = GL30.glGetInteger(36006);
      int prevRead = GL30.glGetInteger(36010);
      boolean scissorEnabled = GL11.glIsEnabled(3089);
      int[] scissorBox = new int[4];
      float[] clearColor = new float[4];
      GL11.glGetIntegerv(3088, scissorBox);
      GL11.glGetFloatv(3106, clearColor);
      Vector3f light0 = RenderSystem.shaderLightDirections[0];
      Vector3f light1 = RenderSystem.shaderLightDirections[1];
      Matrix4f projectionMatrix = new Matrix4f(RenderSystem.getProjectionMatrix());
      class_8251 vertexSorter = RenderSystem.getVertexSorting();
      int cullFace = GL11.glGetInteger(2885);
      FramebufferDebug.state("entry", context);
      GL30.glCullFace(1028);
      RenderSystem.setShaderLights(new Vector3f(0.0F, 0.0F, 1.0F), new Vector3f(0.0F, 0.0F, -1.0F));
      RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(-1.0F, 1.0F, 1.0F, -1.0F, -500.0F, 500.0F), class_8251.field_43361);
      RenderSystem.getModelViewStack().pushMatrix();
      RenderSystem.getModelViewStack().identity();
      RenderSystem.applyModelViewMatrix();
      framebuffer.apply();
      RenderSystem.disableScissor();
      RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      FramebufferDebug.clearState("clear");
      framebuffer.clear();
      context.stack.method_22903();
      context.stack.method_23760().method_23761().identity();
      context.stack.method_23760().method_23762().identity();
      boolean queueWasActive = FormTranslucentQueue.suspend();
      boolean renderLastWasActive = FormRenderLast.suspend();
      int light = context.light;
      context.light = 15728880;
      GL14.glBlendFuncSeparate(770, 771, 1, 0);
      GL11.glEnable(3042);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableBlend();

      try {
         BBSRendering.renderOffscreen(() -> super.renderBodyParts(context));
      } finally {
         RenderSystem.clearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3]);
         context.light = light;
         FormTranslucentQueue.restore(queueWasActive);
         FormRenderLast.restore(renderLastWasActive);
      }

      FramebufferDebug.readBuffer("after parts", framebuffer);
      FramebufferDebug.state("after parts", context);
      context.stack.method_22909();
      GL30.glBindFramebuffer(36009, prevDraw);
      GL30.glBindFramebuffer(36008, prevRead);
      RenderSystem.viewport(x, y, width, height);
      if (scissorEnabled) {
         RenderSystem.enableScissor(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
      } else {
         RenderSystem.disableScissor();
      }

      RenderSystem.setShaderLights(light0, light1);
      RenderSystem.getModelViewStack().popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(projectionMatrix, vertexSorter);
      GL11.glCullFace(cullFace);
      boolean shading = !context.isPicking();
      class_293 format = shading ? class_290.field_1580 : class_290.field_1575;
      Supplier<class_5944> shader = shading ? class_757::method_34508 : class_757::method_34543;
      if (FramebufferDebug.logging) {
         FramebufferDebug.log(
            "quad",
            "shader="
               + FramebufferDebug.shader(shader.get())
               + " shading="
               + shading
               + " texId="
               + framebuffer.getMainTexture().id
               + " restoredTo draw="
               + prevDraw
               + " read="
               + prevRead
               + " viewport=["
               + x
               + ","
               + y
               + ","
               + width
               + ","
               + height
               + "]"
         );
      }

      FramebufferDebug.state("before quad", context);
      this.renderModel(
         framebuffer.getMainTexture(),
         format,
         shader,
         context.stack,
         context.overlay,
         context.light,
         context.color,
         context.getTransition(),
         !context.isPicking()
      );
      FramebufferDebug.state("after quad", context);
   }

   private void renderModel(
      Texture texture,
      class_293 format,
      Supplier<class_5944> shader,
      class_4587 matrices,
      int overlay,
      int light,
      int overlayColor,
      float transition,
      boolean defer
   ) {
      float w = (float)texture.width;
      float h = (float)texture.height;
      Vector4f crop = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
      float uvTLx = crop.x / w;
      float uvTLy = crop.y / h;
      float uvBRx = 1.0F - crop.z / w;
      float uvBRy = 1.0F - crop.w / h;
      uvQuad.p1.set(uvTLx, uvTLy, 0.0F);
      uvQuad.p2.set(uvBRx, uvTLy, 0.0F);
      uvQuad.p3.set(uvTLx, uvBRy, 0.0F);
      uvQuad.p4.set(uvBRx, uvBRy, 0.0F);
      float scale = this.form.scale.get() * 2.0F;
      float ratioX = (w > h ? h / w : 1.0F) * scale;
      float ratioY = (h > w ? w / h : 1.0F) * scale;
      float TLx = (uvTLx - 0.5F) * ratioY;
      float TLy = -(uvTLy - 0.5F) * ratioX;
      float BRx = (uvBRx - 0.5F) * ratioY;
      float BRy = -(uvBRy - 0.5F) * ratioX;
      quad.p1.set(TLx, TLy, 0.0F);
      quad.p2.set(BRx, TLy, 0.0F);
      quad.p3.set(TLx, BRy, 0.0F);
      quad.p4.set(BRx, BRy, 0.0F);
      FramebufferDebug.quad("quad corners", matrices, quad);
      this.renderQuad(format, texture, shader, matrices, overlay, light, overlayColor, transition, defer);
   }

   private void renderQuad(
      class_293 format,
      Texture texture,
      Supplier<class_5944> shader,
      class_4587 matrices,
      int overlay,
      int light,
      int overlayColor,
      float transition,
      boolean defer
   ) {
      Color color = Color.white();
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_4665 entry = matrices.method_23760();
      color.mul(overlayColor);
      class_757 gameRenderer = class_310.method_1551().field_1773;
      gameRenderer.method_22974().method_3316();
      gameRenderer.method_22975().method_23209();
      BBSModClient.getTextures().bindTexture(texture);
      RenderSystem.setShader(shader);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, format);
      this.fill(format, builder, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, entry, 1.0F);
      this.fill(format, builder, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, entry, 1.0F);
      this.fill(format, builder, matrix, quad.p1.x, quad.p1.y, color, uvQuad.p1.x, uvQuad.p1.y, overlay, light, entry, 1.0F);
      this.fill(format, builder, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, entry, 1.0F);
      this.fill(format, builder, matrix, quad.p4.x, quad.p4.y, color, uvQuad.p4.x, uvQuad.p4.y, overlay, light, entry, 1.0F);
      this.fill(format, builder, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, entry, 1.0F);
      this.fill(format, builder, matrix, quad.p1.x, quad.p1.y, color, uvQuad.p1.x, uvQuad.p1.y, overlay, light, entry, -1.0F);
      this.fill(format, builder, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, entry, -1.0F);
      this.fill(format, builder, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, entry, -1.0F);
      this.fill(format, builder, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, entry, -1.0F);
      this.fill(format, builder, matrix, quad.p4.x, quad.p4.y, color, uvQuad.p4.x, uvQuad.p4.y, overlay, light, entry, -1.0F);
      this.fill(format, builder, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, entry, -1.0F);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableBlend();
      class_9801 built = builder.method_60794();
      if (built != null) {
         if (defer && FormTranslucentQueue.isActive()) {
            class_5944 finalShader = RenderSystem.getShader();
            class_291 buffer = new class_291(class_8555.field_44793);
            buffer.method_1353();
            buffer.method_1352(built);
            class_291.method_1354();
            Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix());
            Vector3f origin = modelView.transformPosition(matrix.getTranslation(new Vector3f()));
            Vector3f planeNormal = FormTranslucentQueue.quadPlaneNormal(modelView, matrix);
            class_5944 cutout = class_757.method_34503();
            if (cutout != null) {
               RenderSystem.depthMask(true);
               buffer.method_1353();
               buffer.method_34427(modelView, RenderSystem.getProjectionMatrix(), cutout);
               class_291.method_1354();
            }

            FormTranslucentQueue.add(
               new FormTranslucentQueue.VertexBufferCommand(buffer, () -> finalShader, texture, modelView, null, origin, planeNormal, true, null, null)
            );
         } else {
            class_286.method_43433(built);
         }
      }

      gameRenderer.method_22974().method_3315();
      gameRenderer.method_22975().method_23213();
   }

   private class_4588 fill(
      class_293 format,
      class_4588 consumer,
      Matrix4f matrix,
      float x,
      float y,
      Color color,
      float u,
      float v,
      int overlay,
      int light,
      class_4665 entry,
      float nz
   ) {
      return format == class_290.field_1575
         ? consumer.method_22918(matrix, x, y, 0.0F).method_22913(u, v).method_22915(color.r, color.g, color.b, color.a)
         : consumer.method_22918(matrix, x, y, 0.0F)
            .method_22915(color.r, color.g, color.b, color.a)
            .method_22913(u, v)
            .method_22922(overlay)
            .method_60803(light)
            .method_60831(entry, 0.0F, 0.0F, nz);
   }

   @Override
   public void collectMatrices(IEntity entity, class_4587 stack, MatrixCache matrices, String prefix, float transition) {
      stack.method_22903();
      this.applyTransforms(stack, true, transition);
      Matrix4f origin = new Matrix4f(stack.method_23760().method_23761());
      stack.method_22909();
      stack.method_22903();
      this.applyTransforms(stack, false, transition);
      matrices.put(prefix, new Matrix4f(stack.method_23760().method_23761()), origin);
      float width = (float)MathUtils.clamp(this.form.width.get(), 2, 4096);
      float height = (float)MathUtils.clamp(this.form.height.get(), 2, 4096);
      float scale = this.form.scale.get();
      Matrix4f parent = new Matrix4f(stack.method_23760().method_23761());
      class_4587 childStack = new class_4587();
      MatrixCache children = new MatrixCache();
      float scaleX = scale * (height > width ? width / height : 1.0F);
      float scaleY = scale * (width > height ? height / width : 1.0F);

      for (BodyPart part : this.form.parts.getAllTyped()) {
         Form form = part.getForm();
         if (form != null) {
            childStack.method_22903();
            MatrixStackUtils.applyTransform(childStack, part.transform.get());
            FormUtilsClient.getRenderer(form).collectMatrices(entity, childStack, children, StringUtils.combinePaths(prefix, part.getId()), transition);
            childStack.method_22909();
         }
      }

      stack.method_22909();

      for (Entry<String, MatrixCacheEntry> entry : children.entrySet()) {
         MatrixCacheEntry child = entry.getValue();
         matrices.put(entry.getKey(), this.projectOrigin(parent, child.matrix(), scaleX, scaleY), this.projectOrigin(parent, child.origin(), scaleX, scaleY));
      }
   }

   private Matrix4f projectOrigin(Matrix4f parent, Matrix4f child, float scaleX, float scaleY) {
      if (child == null) {
         return null;
      } else {
         Matrix4f projected = new Matrix4f(child).setTranslation(child.m30() * scaleX, child.m31() * scaleY, 0.0F);
         return new Matrix4f(parent).mul(projected);
      }
   }
}
