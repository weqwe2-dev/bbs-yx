package mchorse.bbs_mod.ui.framework.elements.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.OrbitCamera;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.graphics.InverseView;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_8251;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Intersectiond;
import org.joml.Matrix3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class UIModelRenderer extends UIElement {
   private static Vector3d vec = new Vector3d();
   private static Matrix3d mat = new Matrix3d();
   private static final float PITCH_LIMIT = 1.5607964F;
   private static final float MIN_DISTANCE = 0.5F;
   private static final float MAX_DISTANCE = 256.0F;
   private static final float ZOOM_STEP = 0.1F;
   private static final float ZOOM_STEP_FAST = 0.22F;
   protected IEntity entity = new StubEntity();
   protected int timer;
   protected int dragging;
   public Camera camera = new Camera();
   public Vector3f pos = new Vector3f();
   public boolean grid = true;
   private final Vector2f targetRotation = new Vector2f();
   private final Vector3f targetPos = new Vector3f();
   private float distance;
   private float targetDistance;
   private Vector3d cachedPlaneIntersection = new Vector3d();
   private Vector3f cachedPos = new Vector3f();
   private Camera cachedCamera = new Camera();
   private Vector3d plane = new Vector3d();
   private float lastX;
   private float lastY;
   private long tick;
   private Matrix4f transform = new Matrix4f();

   public UIModelRenderer() {
      this.reset();
   }

   public void setTransform(Matrix4f transform) {
      this.transform = transform;
   }

   public Matrix3f getSceneAxes() {
      return MatrixStackUtils.stripScale(this.transform).get3x3(new Matrix3f());
   }

   public Matrix4f toSceneMatrix(Matrix4f matrix) {
      return new Matrix4f(this.transform).mul(matrix);
   }

   public void setRotation(float yaw, float pitch) {
      this.targetRotation.set(MathUtils.clamp(MathUtils.toRad(pitch), -1.5607964F, 1.5607964F), MathUtils.toRad(yaw));
      this.camera.rotation.x = this.targetRotation.x;
      this.camera.rotation.y = this.targetRotation.y;
   }

   public void setPosition(float x, float y, float z) {
      this.pos.set(x, y, z);
      this.targetPos.set(x, y, z);
   }

   public void focus(float x, float y, float z) {
      this.targetPos.set(x, y, z);
   }

   public void setDistance(float distance) {
      this.distance = MathUtils.clamp(distance, 0.5F, 256.0F);
      this.targetDistance = this.distance;
   }

   public IEntity getEntity() {
      return this.entity;
   }

   public void reset() {
      this.setDistance(2.25F);
      this.setPosition(0.0F, 1.0F, 0.0F);
      this.setRotation(0.0F, 0.0F);
   }

   public boolean isDragging() {
      return this.dragging != 0;
   }

   public boolean isDraggingPosition() {
      return this.dragging == 2;
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (!this.isDragging() && this.area.isInside(context) && (context.mouseButton == 0 || context.mouseButton == 2)) {
         this.dragging = !Window.isShiftPressed() && context.mouseButton != 2 ? 1 : 2;
         this.lastX = (float)context.mouseX;
         this.lastY = (float)context.mouseY;
         this.cachedPos.set(this.targetPos);
         this.cachedCamera.copy(this.camera);
         this.plane.set(0.0, 0.0, 1.0);
         this.rotateVector(this.plane);
         this.cachedPlaneIntersection = this.calculateOnPlane(context);
      }

      return false;
   }

   @Override
   public boolean subMouseScrolled(UIContext context) {
      if (this.area.isInside(context) && !this.isDragging() && context.mouseWheel != 0.0) {
         float step = Window.isCtrlPressed() ? 0.22F : 0.1F;
         float factor = (float)Math.pow((double)(1.0F - step), context.mouseWheel);
         this.targetDistance = MathUtils.clamp(this.targetDistance * factor, 0.5F, 256.0F);
         return true;
      } else {
         return super.subMouseScrolled(context);
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      this.dragging = 0;
      return super.subMouseReleased(context);
   }

   @Override
   public void render(UIContext context) {
      this.updateLogic(context);
      context.batcher.clip(this.area, context);
      this.renderModel(context);
      context.batcher.unclip(context);
      super.render(context);
   }

   private void applySmoothing() {
      float smoothness = BBSSettings.editorCameraSmoothness.get();
      if (smoothness <= 0.0F) {
         this.camera.rotation.x = this.targetRotation.x;
         this.camera.rotation.y = this.targetRotation.y;
         this.pos.set(this.targetPos);
         this.distance = this.targetDistance;
      } else {
         float dt = class_310.method_1551().method_60646().method_60636();
         float factor = MathUtils.clamp(1.0F - (float)Math.pow((double)Math.min(smoothness, 0.99F), (double)dt), 0.0F, 1.0F);
         this.camera.rotation.x = Lerps.lerp(this.camera.rotation.x, this.targetRotation.x, factor);
         this.camera.rotation.y = Lerps.lerp(this.camera.rotation.y, this.targetRotation.y, factor);
         this.pos.lerp(this.targetPos, factor);
         this.distance = Lerps.lerp(this.distance, this.targetDistance, factor);
      }
   }

   private void updateLogic(UIContext context) {
      this.applySmoothing();
      long tick = context.getTick();
      long i = tick - this.tick;
      if (i > 10L) {
         i = 10L;
      }

      while (i > 0L) {
         this.update();
         i--;
      }

      this.tick = tick;
   }

   protected void update() {
      this.timer++;
      this.entity.setAge(this.timer);
   }

   private void renderModel(UIContext context) {
      RenderSystem.depthFunc(515);
      this.setupPosition();
      int[] previousViewport = UIUtils.currentViewport();
      this.setupViewport(context);
      class_4587 stack = context.render.batcher.getContext().method_51448();
      MatrixStackUtils.cacheMatrices();
      RenderSystem.setProjectionMatrix(this.camera.projection, class_8251.field_43361);
      InverseView.set(new Matrix3f(this.camera.view).invert());
      stack.method_22903();
      MatrixStackUtils.multiply(stack, this.camera.view);
      stack.method_22904(-this.camera.position.x, -this.camera.position.y, -this.camera.position.z);
      MatrixStackUtils.multiply(stack, this.transform);
      Vector3f a = new Vector3f(0.0F, 0.85F, -1.0F).normalize();
      Vector3f b = new Vector3f(0.0F, 0.85F, 1.0F).normalize();
      Matrix3f lightMatrix = new Matrix3f(this.camera.view);
      lightMatrix.transform(a);
      lightMatrix.transform(b);
      RenderSystem.setupLevelDiffuseLighting(a, b);
      if (this.grid) {
         this.renderGrid(context);
      }

      this.renderUserModel(context);
      this.renderUserModelOverlay(context);
      class_308.method_24210();
      stack.method_22909();
      UIUtils.restoreViewport(previousViewport);
      MatrixStackUtils.restoreMatrices();
      RenderSystem.depthFunc(519);
      this.processInputs(context);
   }

   protected void processInputs(UIContext context) {
      int mouseX = context.mouseX;
      int mouseY = context.mouseY;
      if (this.isDragging()) {
         if (this.isDraggingPosition()) {
            if (this.lastX != (float)context.mouseX || this.lastY != (float)context.mouseY) {
               Vector3d newPoint = this.calculateOnPlane(context);
               this.targetPos.set(this.cachedPos);
               this.targetPos.sub((float)newPoint.x, (float)newPoint.y, (float)newPoint.z);
               this.targetPos.add((float)this.cachedPlaneIntersection.x, (float)this.cachedPlaneIntersection.y, (float)this.cachedPlaneIntersection.z);
               this.lastX = (float)mouseX;
               this.lastY = (float)mouseY;
            }
         } else {
            float angle = OrbitCamera.dragAngleSpeed() * 4.0F;
            this.targetRotation.y = this.targetRotation.y + ((float)mouseX - this.lastX) * angle;
            this.targetRotation.x = MathUtils.clamp(this.targetRotation.x + ((float)mouseY - this.lastY) * angle, -1.5607964F, 1.5607964F);
            this.lastX = (float)mouseX;
            this.lastY = (float)mouseY;
         }
      }
   }

   public void setupPosition() {
      this.camera.position.set(this.pos);
      vec.set(0.0, 0.0, (double)(-this.distance));
      this.rotateVector(vec);
      this.camera.position.x = this.camera.position.x + vec.x;
      this.camera.position.y = this.camera.position.y + vec.y;
      this.camera.position.z = this.camera.position.z + vec.z;
   }

   private Vector3d calculateOnPlane(UIContext context) {
      Vector3d vector = new Vector3d();
      Vector3d origin = new Vector3d(this.cachedCamera.position).sub(this.cachedPos);
      Vector3d destination = new Vector3d(
            this.cachedCamera.getMouseDirection(context.mouseX, context.mouseY, this.area.x, this.area.y, this.area.w, this.area.h)
         )
         .mul((double)this.distance * 2.0)
         .add(origin);
      Intersectiond.intersectLineSegmentPlane(
         origin.x, origin.y, origin.z, destination.x, destination.y, destination.z, this.plane.x, this.plane.y, this.plane.z, 0.0, vector
      );
      return vector;
   }

   private void rotateVector(Vector3d vec) {
      mat.identity().rotateX((double)this.camera.rotation.x);
      mat.transform(vec);
      mat.identity().rotateY((double)((float) Math.PI - this.camera.rotation.y));
      mat.transform(vec);
   }

   protected void setupViewport(UIContext context) {
      GL11.glClear(256);
      int[] viewport = UIUtils.viewportArea(this.area);
      this.camera.updatePerspectiveProjection(viewport[2], viewport[3]);
      this.camera.updateView();
   }

   protected abstract void renderUserModel(UIContext var1);

   protected void renderUserModelOverlay(UIContext context) {
   }

   protected void renderGrid(UIContext context) {
      Matrix4f matrix4f = context.batcher.getContext().method_51448().method_23760().method_23761();
      RenderSystem.setShader(class_757::method_34540);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);

      for (int x = 0; x <= 10; x++) {
         if (x == 0) {
            builder.method_22918(matrix4f, (float)(x - 5), 0.0F, -5.0F).method_22915(0.0F, 0.0F, 1.0F, 1.0F);
            builder.method_22918(matrix4f, (float)(x - 5), 0.0F, 5.0F).method_22915(0.0F, 0.0F, 1.0F, 1.0F);
         } else {
            builder.method_22918(matrix4f, (float)(x - 5), 0.0F, -5.0F).method_22915(0.25F, 0.25F, 0.25F, 1.0F);
            builder.method_22918(matrix4f, (float)(x - 5), 0.0F, 5.0F).method_22915(0.25F, 0.25F, 0.25F, 1.0F);
         }
      }

      for (int xx = 0; xx <= 10; xx++) {
         if (xx == 0) {
            builder.method_22918(matrix4f, -5.0F, 0.0F, (float)(xx - 5)).method_22915(1.0F, 0.0F, 0.0F, 1.0F);
            builder.method_22918(matrix4f, 5.0F, 0.0F, (float)(xx - 5)).method_22915(1.0F, 0.0F, 0.0F, 1.0F);
         } else {
            builder.method_22918(matrix4f, -5.0F, 0.0F, (float)(xx - 5)).method_22915(0.25F, 0.25F, 0.25F, 1.0F);
            builder.method_22918(matrix4f, 5.0F, 0.0F, (float)(xx - 5)).method_22915(0.25F, 0.25F, 0.25F, 1.0F);
         }
      }

      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }
   }
}
