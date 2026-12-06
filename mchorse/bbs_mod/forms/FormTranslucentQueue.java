package mchorse.bbs_mod.forms;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.cubic.render.vao.BOBJModelVAO;
import mchorse.bbs_mod.cubic.render.vao.IModelVAO;
import mchorse.bbs_mod.cubic.render.vao.ModelVAORenderer;
import mchorse.bbs_mod.forms.renderers.utils.FormOverlay;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1921;
import net.minecraft.class_284;
import net.minecraft.class_291;
import net.minecraft.class_310;
import net.minecraft.class_5944;
import net.minecraft.class_757;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class FormTranslucentQueue {
   public static final int PASS_SINGLE = 0;
   public static final int PASS_OPAQUE = 1;
   public static final int PASS_TRANSLUCENT = 2;
   private static final List<FormTranslucentQueue.DrawCommand> commands = new ArrayList<>();
   private static boolean active;
   private static Vector3f sortOrigin;
   private static FormTranslucentQueue.GroupCommand group;

   public static void setSortOrigin(Vector3f origin) {
      sortOrigin = origin;
   }

   public static Vector3f getSortOrigin() {
      return sortOrigin;
   }

   public static boolean isGroupOpen() {
      return group != null;
   }

   public static void beginGroup(Vector3f cameraSpaceOrigin, boolean cull) {
      group = new FormTranslucentQueue.GroupCommand(cameraSpaceOrigin, cull);
      sortOrigin = new Vector3f(cameraSpaceOrigin);
   }

   public static void endGroup() {
      FormTranslucentQueue.GroupCommand finished = group;
      group = null;
      sortOrigin = null;
      if (finished != null && !finished.children.isEmpty()) {
         add(finished);
      }
   }

   public static boolean isActive() {
      return active && !BBSRendering.isIrisShadowPass();
   }

   public static boolean needsSplit(class_5944 shader, StencilMap stencilMap, Texture texture, float alpha) {
      return alpha >= 1.0F && texture != null && texture.hasTranslucency() && isActive() && stencilMap == null && shader.method_34582("PassMode") != null;
   }

   public static boolean needsWholeDefer(class_5944 shader, StencilMap stencilMap, float alpha) {
      return alpha < 1.0F && isActive() && stencilMap == null && shader.method_34582("PassMode") != null;
   }

   public static void setPassMode(class_5944 shader, int mode) {
      class_284 uniform = shader.method_34582("PassMode");
      if (uniform != null) {
         uniform.method_35649(mode);
      }
   }

   public static void add(FormTranslucentQueue.DrawCommand command) {
      if (group != null && command != group) {
         group.children.add(command);
      } else if (active) {
         commands.add(command);
      } else {
         command.draw();
         command.release();
      }
   }

   public static void begin() {
      release();
      active = BBSSettings.translucencyQueue.get();
   }

   public static boolean suspend() {
      boolean wasActive = active;
      active = false;
      return wasActive;
   }

   public static void restore(boolean wasActive) {
      active = wasActive;
   }

   public static void flush() {
      active = false;
      if (!commands.isEmpty()) {
         if (class_310.method_29611()) {
            class_310.method_1551().method_1522().method_1235(false);
         }

         commands.sort((a, b) -> Float.compare(b.distanceSq, a.distanceSq));
         class_757 gameRenderer = class_310.method_1551().field_1773;
         gameRenderer.method_22974().method_3316();
         gameRenderer.method_22975().method_23209();
         RenderSystem.enableDepthTest();
         RenderSystem.depthFunc(515);

         for (FormTranslucentQueue.DrawCommand command : commands) {
            resetBlend();
            RenderSystem.depthMask(command.depthWrite);
            if (command.cull) {
               RenderSystem.enableCull();
            } else {
               RenderSystem.disableCull();
            }

            try {
               command.draw();
            } catch (Exception var7) {
            } finally {
               command.release();
            }
         }

         commands.clear();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
         gameRenderer.method_22974().method_3315();
         gameRenderer.method_22975().method_23213();
      }
   }

   private static void resetBlend() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
   }

   private static void release() {
      for (FormTranslucentQueue.DrawCommand command : commands) {
         command.release();
      }

      commands.clear();
      if (group != null) {
         group.release();
         group = null;
      }

      sortOrigin = null;
   }

   public static Vector3f quadPlaneNormal(Matrix4f modelView, Matrix4f modelMatrix) {
      Matrix4f full = new Matrix4f(modelView).mul(modelMatrix);
      return new Vector3f(full.m00(), full.m01(), full.m02()).cross(full.m10(), full.m11(), full.m12());
   }

   @Environment(EnvType.CLIENT)
   public static class BOBJCommand extends FormTranslucentQueue.DrawCommand {
      private final BOBJModelVAO vao;
      private final Supplier<class_5944> shader;
      private final int passMode;
      private final Matrix4f[] armatureSnapshot;
      private final boolean[] visibilitySnapshot;
      private final int uploadCount;
      private final Texture texture;
      private final Matrix4f modelView;
      private final Matrix3f normalMat;
      private final float r;
      private final float g;
      private final float b;
      private final float a;
      private final int light;
      private final int overlay;

      public BOBJCommand(
         BOBJModelVAO vao,
         Matrix4f[] armatureSnapshot,
         int uploadCount,
         Texture texture,
         Matrix4f modelView,
         Matrix3f normalMat,
         float r,
         float g,
         float b,
         float a,
         int light,
         int overlay,
         boolean cull
      ) {
         this(vao, BBSShaders::getModel, 2, true, armatureSnapshot, uploadCount, texture, modelView, normalMat, r, g, b, a, light, overlay, cull);
      }

      public BOBJCommand(
         BOBJModelVAO vao,
         Supplier<class_5944> shader,
         int passMode,
         boolean depthWrite,
         Matrix4f[] armatureSnapshot,
         int uploadCount,
         Texture texture,
         Matrix4f modelView,
         Matrix3f normalMat,
         float r,
         float g,
         float b,
         float a,
         int light,
         int overlay,
         boolean cull
      ) {
         super(modelView.getTranslation(new Vector3f()), cull, depthWrite);
         this.vao = vao;
         this.shader = shader;
         this.passMode = passMode;
         this.armatureSnapshot = armatureSnapshot;
         this.visibilitySnapshot = vao.snapshotVisibility();
         this.uploadCount = uploadCount;
         this.texture = texture;
         this.modelView = modelView;
         this.normalMat = normalMat;
         this.r = r;
         this.g = g;
         this.b = b;
         this.a = a;
         this.light = light;
         this.overlay = overlay;
      }

      @Override
      public void draw() {
         class_5944 shader = this.shader.get();
         if (this.texture != null) {
            BBSModClient.getTextures().bindTexture(this.texture);
         }

         if (this.vao.getUploadCount() != this.uploadCount) {
            this.vao.updateMesh(null, this.armatureSnapshot, this.visibilitySnapshot);
         }

         int previousOverlay = this.bindOverlay();
         FormTranslucentQueue.setPassMode(shader, this.passMode);
         this.vao.render(shader, this.modelView, this.normalMat, this.r, this.g, this.b, this.a, null, this.light, this.overlay);
         FormTranslucentQueue.setPassMode(shader, 0);
         this.unbindOverlay(previousOverlay);
      }
   }

   @Environment(EnvType.CLIENT)
   public abstract static class DrawCommand {
      public final float distanceSq;
      public final boolean cull;
      public final boolean depthWrite;
      private Color overlayColor;

      protected DrawCommand(Vector3f cameraSpaceOrigin, boolean cull, boolean depthWrite) {
         this(cameraSpaceOrigin, null, cull, depthWrite);
      }

      protected DrawCommand(Vector3f cameraSpaceOrigin, Vector3f cameraSpacePlaneNormal, boolean cull, boolean depthWrite) {
         float sortKey = cameraSpaceOrigin.lengthSquared();
         if (cameraSpacePlaneNormal != null) {
            float normalLengthSq = cameraSpacePlaneNormal.lengthSquared();
            if (normalLengthSq > 1.0E-12F) {
               float dot = cameraSpacePlaneNormal.dot(cameraSpaceOrigin);
               sortKey = dot * dot / normalLengthSq;
            }
         }

         this.distanceSq = sortKey;
         this.cull = cull;
         this.depthWrite = depthWrite;
      }

      public FormTranslucentQueue.DrawCommand overlayColor(Color overlay) {
         this.overlayColor = overlay == null ? null : overlay.copy();
         return this;
      }

      protected int bindOverlay() {
         return this.overlayColor != null ? FormOverlay.bind(this.overlayColor) : 0;
      }

      protected void unbindOverlay(int previous) {
         if (this.overlayColor != null) {
            FormOverlay.unbind(previous);
         }
      }

      public abstract void draw();

      public void release() {
      }
   }

   @Environment(EnvType.CLIENT)
   public static class GroupCommand extends FormTranslucentQueue.DrawCommand {
      private final List<FormTranslucentQueue.DrawCommand> children = new ArrayList<>();

      public GroupCommand(Vector3f cameraSpaceOrigin, boolean cull) {
         super(cameraSpaceOrigin, cull, true);
      }

      @Override
      public void draw() {
         for (FormTranslucentQueue.DrawCommand child : this.children) {
            FormTranslucentQueue.resetBlend();
            child.draw();
         }
      }

      @Override
      public void release() {
         for (FormTranslucentQueue.DrawCommand child : this.children) {
            child.release();
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class ModelVAOCommand extends FormTranslucentQueue.DrawCommand {
      private final IModelVAO vao;
      private final Supplier<class_5944> shader;
      private final int passMode;
      private final Texture texture;
      private final Matrix4f modelView;
      private final Matrix3f normalMat;
      private final float r;
      private final float g;
      private final float b;
      private final float a;
      private final int light;
      private final int overlay;

      public ModelVAOCommand(
         IModelVAO vao, Texture texture, Matrix4f modelView, Matrix3f normalMat, float r, float g, float b, float a, int light, int overlay, boolean cull
      ) {
         this(vao, BBSShaders::getModel, 2, true, texture, modelView, normalMat, r, g, b, a, light, overlay, cull);
      }

      public ModelVAOCommand(
         IModelVAO vao,
         Supplier<class_5944> shader,
         int passMode,
         boolean depthWrite,
         Texture texture,
         Matrix4f modelView,
         Matrix3f normalMat,
         float r,
         float g,
         float b,
         float a,
         int light,
         int overlay,
         boolean cull
      ) {
         super(modelView.getTranslation(new Vector3f()), cull, depthWrite);
         this.vao = vao;
         this.shader = shader;
         this.passMode = passMode;
         this.texture = texture;
         this.modelView = modelView;
         this.normalMat = normalMat;
         this.r = r;
         this.g = g;
         this.b = b;
         this.a = a;
         this.light = light;
         this.overlay = overlay;
      }

      @Override
      public void draw() {
         class_5944 shader = this.shader.get();
         if (this.texture != null) {
            BBSModClient.getTextures().bindTexture(this.texture);
         }

         int previousOverlay = this.bindOverlay();
         FormTranslucentQueue.setPassMode(shader, this.passMode);
         ModelVAORenderer.render(shader, this.vao, this.modelView, this.normalMat, this.r, this.g, this.b, this.a, this.light, this.overlay);
         FormTranslucentQueue.setPassMode(shader, 0);
         this.unbindOverlay(previousOverlay);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class RenderLayerCommand extends FormTranslucentQueue.DrawCommand {
      private final class_1921 layer;
      private final class_291 buffer;
      private final Matrix4f modelView;

      public RenderLayerCommand(class_1921 layer, class_291 buffer, Matrix4f modelView, Vector3f cameraSpaceOrigin) {
         super(cameraSpaceOrigin, true, true);
         this.layer = layer;
         this.buffer = buffer;
         this.modelView = modelView;
      }

      @Override
      public void draw() {
         this.layer.method_23516();
         RenderSystem.depthMask(this.depthWrite);
         int previousOverlay = this.bindOverlay();
         this.buffer.method_1353();
         this.buffer.method_34427(this.modelView, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
         class_291.method_1354();
         this.unbindOverlay(previousOverlay);
         this.layer.method_23518();
      }

      @Override
      public void release() {
         this.buffer.close();
      }
   }

   @Environment(EnvType.CLIENT)
   public static class VertexBufferCommand extends FormTranslucentQueue.DrawCommand {
      private final class_291 buffer;
      private final boolean owned;
      private final Supplier<class_5944> shader;
      private final int passMode;
      private final Texture texture;
      private final Matrix4f modelView;
      private final Matrix3f normalMat;
      private final Runnable preDraw;
      private final Runnable postDraw;

      public VertexBufferCommand(
         class_291 buffer,
         Supplier<class_5944> shader,
         Texture texture,
         Matrix4f modelView,
         Matrix3f normalMat,
         Vector3f cameraSpaceOrigin,
         Vector3f cameraSpacePlaneNormal,
         boolean cull,
         Runnable preDraw,
         Runnable postDraw
      ) {
         this(buffer, shader, 2, false, texture, modelView, normalMat, cameraSpaceOrigin, cameraSpacePlaneNormal, cull, preDraw, postDraw);
      }

      public VertexBufferCommand(
         class_291 buffer,
         Supplier<class_5944> shader,
         int passMode,
         boolean depthWrite,
         Texture texture,
         Matrix4f modelView,
         Matrix3f normalMat,
         Vector3f cameraSpaceOrigin,
         Vector3f cameraSpacePlaneNormal,
         boolean cull,
         Runnable preDraw,
         Runnable postDraw
      ) {
         this(buffer, true, shader, passMode, depthWrite, texture, modelView, normalMat, cameraSpaceOrigin, cameraSpacePlaneNormal, cull, preDraw, postDraw);
      }

      public VertexBufferCommand(
         class_291 buffer,
         boolean owned,
         Supplier<class_5944> shader,
         int passMode,
         boolean depthWrite,
         Texture texture,
         Matrix4f modelView,
         Matrix3f normalMat,
         Vector3f cameraSpaceOrigin,
         Vector3f cameraSpacePlaneNormal,
         boolean cull,
         Runnable preDraw,
         Runnable postDraw
      ) {
         super(cameraSpaceOrigin, cameraSpacePlaneNormal, cull, depthWrite);
         this.buffer = buffer;
         this.owned = owned;
         this.shader = shader;
         this.passMode = passMode;
         this.texture = texture;
         this.modelView = modelView;
         this.normalMat = normalMat;
         this.preDraw = preDraw;
         this.postDraw = postDraw;
      }

      @Override
      public void draw() {
         class_5944 program = this.shader.get();
         if (this.texture != null) {
            BBSModClient.getTextures().bindTexture(this.texture);
         }

         if (this.preDraw != null) {
            this.preDraw.run();
         }

         if (this.normalMat != null) {
            class_284 normalUniform = program.method_34582("NormalMat");
            if (normalUniform != null) {
               normalUniform.method_39978(this.normalMat);
            }
         }

         int previousOverlay = this.bindOverlay();
         FormTranslucentQueue.setPassMode(program, this.passMode);
         this.buffer.method_1353();
         this.buffer.method_34427(this.modelView, RenderSystem.getProjectionMatrix(), program);
         class_291.method_1354();
         FormTranslucentQueue.setPassMode(program, 0);
         this.unbindOverlay(previousOverlay);
         if (this.postDraw != null) {
            this.postDraw.run();
         }
      }

      @Override
      public void release() {
         if (this.owned) {
            this.buffer.close();
         }
      }
   }
}
