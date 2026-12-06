package mchorse.bbs_mod.ui.utils;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.DragStrategy;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformGesture;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformOp;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_757;
import net.minecraft.class_8251;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Gizmo {
   public static final int STENCIL_X = 1;
   public static final int STENCIL_Y = 2;
   public static final int STENCIL_Z = 3;
   public static final int STENCIL_XZ = 4;
   public static final int STENCIL_XY = 5;
   public static final int STENCIL_ZY = 6;
   public static final int STENCIL_SCALE_X = 7;
   public static final int STENCIL_SCALE_Y = 8;
   public static final int STENCIL_SCALE_Z = 9;
   public static final int STENCIL_SCALE_XZ = 10;
   public static final int STENCIL_SCALE_XY = 11;
   public static final int STENCIL_SCALE_ZY = 12;
   public static final int STENCIL_ROTATE_X = 13;
   public static final int STENCIL_ROTATE_Y = 14;
   public static final int STENCIL_ROTATE_Z = 15;
   public static final int STENCIL_TRACKBALL = 16;
   public static final int STENCIL_VIEW = 17;
   public static final int STENCIL_SCREEN = 18;
   public static final int STENCIL_SCALE_ALL = 19;
   public static final int STENCIL_MAX = 19;
   private static final float INNER_SCALE = 0.6F;
   private static final float AXIS_SIZE = 0.25F;
   private static final float AXIS_OFFSET = 0.008F;
   private static final float SCALE_CUBE_HALF = 0.032F;
   private static final float SCREEN_CUBE_HALF = 0.03F;
   public static final Gizmo INSTANCE = new Gizmo();
   private int index;
   private int mouseX;
   private int mouseY;
   private TransformGesture currentGesture;
   private final Matrix4f lastRenderMatrix = new Matrix4f();
   private boolean hasLastRenderMatrix;
   private final Matrix4f bakedRotationMatrix = new Matrix4f();
   private DragStrategy bakedGesture;
   private final Matrix4f lastCameraView = new Matrix4f();
   private boolean hasLastCameraView;
   private final GizmoRings rings = new GizmoRings();
   private float lastSphereLocalRadius;
   private final Matrix4f lastSphereMatrix = new Matrix4f();
   private boolean hasLastSphereMatrix;
   private final StencilFormFramebuffer sphereHighlight = new StencilFormFramebuffer();
   private boolean sphereHovered;
   private float viewportHeight;
   private Gizmo.HandleMask mask = Gizmo.HandleMask.ALL;
   private final Matrix4f lastMaskMatrix = new Matrix4f();
   private final Matrix4f lastMaskProjection = new Matrix4f();
   private int lastMaskX;
   private int lastMaskY;
   private int lastMaskW;
   private int lastMaskH;
   private boolean maskValid;

   private Gizmo() {
   }

   public boolean computeWorldOrigin(Camera camera, Vector3d out) {
      if (!this.hasLastRenderMatrix) {
         return false;
      } else {
         Matrix4f undoView = new Matrix4f(camera.view).invert().mul(this.lastRenderMatrix);
         Vector3f cameraRelative = undoView.getTranslation(new Vector3f());
         out.set(camera.position.x + (double)cameraRelative.x, camera.position.y + (double)cameraRelative.y, camera.position.z + (double)cameraRelative.z);
         return true;
      }
   }

   public boolean computeWorldAxes(Camera camera, Matrix3f out) {
      if (!this.hasLastRenderMatrix) {
         return false;
      } else {
         Matrix4f undoView = new Matrix4f(camera.view).invert().mul(this.lastRenderMatrix);
         out.set(undoView.get3x3(new Matrix3f()));
         Vector3f col = new Vector3f();

         for (int i = 0; i < 3; i++) {
            out.getColumn(i, col);
            float lenSq = col.lengthSquared();
            if (lenSq < 1.0E-12F) {
               return false;
            }

            col.div((float)Math.sqrt((double)lenSq));
            out.setColumn(i, col);
         }

         return true;
      }
   }

   public String getDragReadout() {
      return this.currentGesture == null ? null : this.currentGesture.getReadout();
   }

   public void setSphereHovered(boolean hovered) {
      this.sphereHovered = hovered;
   }

   public void setViewportHeight(float viewportHeight) {
      this.viewportHeight = viewportHeight;
   }

   public boolean isSphereInteractive() {
      return !BBSSettings.gizmos.get() || !Gizmo.Element.SPHERE.isVisible() || !this.mask.allows(Gizmo.Op.TRACKBALL)
         ? false
         : this.currentGesture == null || !this.currentGesture.isEditing() || this.currentGesture.isSphereRotate();
   }

   public boolean isSphereDragging() {
      return this.currentGesture != null && this.currentGesture.isEditing() && this.currentGesture.isSphereRotate();
   }

   public float getSphereWorldRadius() {
      return this.hasLastRenderMatrix ? this.lastSphereLocalRadius : 0.0F;
   }

   public boolean computeScreenCenter(Matrix4f projection, float areaX, float areaY, float areaW, float areaH, Vector2f out) {
      if (!this.hasLastRenderMatrix) {
         return false;
      } else {
         Matrix4f mvp = new Matrix4f(projection).mul(this.lastRenderMatrix);
         Vector4f clip = mvp.transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));
         if (clip.w <= 0.0F) {
            return false;
         } else {
            float ndcX = clip.x / clip.w;
            float ndcY = clip.y / clip.w;
            out.x = areaX + (ndcX * 0.5F + 0.5F) * areaW;
            out.y = areaY + (1.0F - (ndcY * 0.5F + 0.5F)) * areaH;
            return true;
         }
      }
   }

   public float computeScreenRadius(Matrix4f projection, float areaX, float areaY, float areaW, float areaH) {
      if (this.hasLastRenderMatrix && !(this.lastSphereLocalRadius <= 0.0F)) {
         Vector2f center = new Vector2f();
         if (!this.computeScreenCenter(projection, areaX, areaY, areaW, areaH, center)) {
            return 0.0F;
         } else {
            Matrix4f mvp = new Matrix4f(projection).mul(this.lastRenderMatrix);
            float r = this.lastSphereLocalRadius;
            float[] xs = new float[]{r, 0.0F, 0.0F};
            float[] ys = new float[]{0.0F, r, 0.0F};
            float[] zs = new float[]{0.0F, 0.0F, r};
            float maxSq = 0.0F;

            for (int i = 0; i < 3; i++) {
               Vector4f clip = mvp.transform(new Vector4f(xs[i], ys[i], zs[i], 1.0F));
               if (!(clip.w <= 0.0F)) {
                  float ndcX = clip.x / clip.w;
                  float ndcY = clip.y / clip.w;
                  float px = areaX + (ndcX * 0.5F + 0.5F) * areaW;
                  float py = areaY + (1.0F - (ndcY * 0.5F + 0.5F)) * areaH;
                  float dx = px - center.x;
                  float dy = py - center.y;
                  float d = dx * dx + dy * dy;
                  if (d > maxSq) {
                     maxSq = d;
                  }
               }
            }

            return (float)Math.sqrt((double)maxSq);
         }
      } else {
         return 0.0F;
      }
   }

   public void renderSphereHighlight(UIContext context, Matrix4f projection, Area area) {
      if (this.sphereHovered && this.hasLastSphereMatrix && this.isSphereInteractive() && UIBaseMenu.shouldRenderAxes() && projection != null && area != null) {
         Vector2f center = new Vector2f();
         if (this.computeScreenCenter(projection, (float)area.x, (float)area.y, (float)area.w, (float)area.h, center)) {
            float radius = this.computeScreenRadius(projection, (float)area.x, (float)area.y, (float)area.w, (float)area.h);
            if (!(radius <= 0.0F)) {
               int margin = 4;
               int rectX = Math.max(area.x, (int)Math.floor((double)(center.x - radius)) - margin);
               int rectY = Math.max(area.y, (int)Math.floor((double)(center.y - radius)) - margin);
               int rectEndX = Math.min(area.ex(), (int)Math.ceil((double)(center.x + radius)) + margin);
               int rectEndY = Math.min(area.ey(), (int)Math.ceil((double)(center.y + radius)) + margin);
               int rw = rectEndX - rectX;
               int rh = rectEndY - rectY;
               if (rw > 0 && rh > 0) {
                  class_310 mc = class_310.method_1551();
                  float pixelScale = (float)mc.method_22683().method_4489() / (float)Math.max(1, context.menu.width);
                  int pw = Math.max(1, Math.min(512, Math.round((float)rw * pixelScale)));
                  int ph = Math.max(1, Math.min(512, Math.round((float)rh * pixelScale)));
                  float scaleX = (float)pw / (float)rw;
                  float scaleY = (float)ph / (float)rh;
                  this.sphereHighlight.setup(Link.bbs("gizmo_sphere_highlight"));
                  Texture texture = this.sphereHighlight.getFramebuffer().getMainTexture();
                  if (texture.width < pw || texture.height < ph) {
                     this.sphereHighlight.resize(Math.max(texture.width, pw), Math.max(texture.height, ph));
                  }

                  boolean moved = !this.maskValid
                     || this.lastMaskX != rectX
                     || this.lastMaskY != rectY
                     || this.lastMaskW != pw
                     || this.lastMaskH != ph
                     || !this.lastMaskMatrix.equals(this.lastSphereMatrix)
                     || !this.lastMaskProjection.equals(projection);
                  if (moved) {
                     context.batcher.flush();
                     boolean scissor = GL11.glIsEnabled(3089);
                     if (scissor) {
                        GlStateManager._disableScissorTest();
                     }

                     int[] previousViewport = UIUtils.currentViewport();
                     this.sphereHighlight.getFramebuffer().bind();
                     this.sphereHighlight.getFramebuffer().clear();
                     GL11.glViewport(
                        Math.round((float)(-(rectX - area.x)) * scaleX),
                        Math.round((float)(-(area.ey() - rectY - rh)) * scaleY),
                        Math.round((float)area.w * scaleX),
                        Math.round((float)area.h * scaleY)
                     );
                     RenderSystem.disableDepthTest();
                     RenderSystem.setShaderColor(0.0627451F, 0.0F, 0.0F, 1.0F);
                     this.rings.drawSphere(this.lastSphereMatrix, projection);
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                     RenderSystem.enableDepthTest();
                     this.sphereHighlight.unbind();
                     mc.method_1522().method_1235(false);
                     UIUtils.restoreViewport(previousViewport);
                     if (scissor) {
                        GlStateManager._enableScissorTest();
                     }

                     this.lastMaskMatrix.set(this.lastSphereMatrix);
                     this.lastMaskProjection.set(projection);
                     this.lastMaskX = rectX;
                     this.lastMaskY = rectY;
                     this.lastMaskW = pw;
                     this.lastMaskH = ph;
                     this.maskValid = true;
                  }

                  class_5944 previewProgram = BBSShaders.getPickerPreviewProgram();
                  class_284 target = previewProgram.method_34582("Target");
                  if (target != null) {
                     target.method_35649(16);
                  }

                  class_284 highlight = previewProgram.method_34582("HighlightColor");
                  if (highlight != null) {
                     int color = BBSSettings.stencilHighlightColor.get();
                     highlight.method_35657(Colors.getR(color), Colors.getG(color), Colors.getB(color), Colors.getA(color));
                  }

                  RenderSystem.enableBlend();
                  context.batcher
                     .texturedBox(
                        BBSShaders::getPickerPreviewProgram,
                        texture.id,
                        -1,
                        (float)rectX,
                        (float)rectY,
                        (float)rw,
                        (float)rh,
                        0.0F,
                        (float)ph,
                        (float)pw,
                        0.0F,
                        texture.width,
                        texture.height
                     );
               }
            }
         }
      }
   }

   public boolean start(int index, int mouseX, int mouseY, UIPropTransform transform) {
      return this.start(index, mouseX, mouseY, transform, null);
   }

   public boolean start(int index, int mouseX, int mouseY, UIPropTransform transform, GizmoDrag drag) {
      if (!BBSSettings.gizmos.get()) {
         return false;
      } else {
         Gizmo.Handle handle = Gizmo.Handle.byIndex(index);
         if (handle != null && this.mask.allows(handle)) {
            this.index = index;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            this.currentGesture = transform == null ? null : transform.getGesture();
            if (this.currentGesture != null) {
               TransformGesture gesture = this.currentGesture;
               switch (handle.op) {
                  case MOVE:
                  case SCALE:
                  case ROTATE:
                     gesture.enableMode(handle.op.transformOp, handle.axis, handle.axis2, drag);
                     break;
                  case SCALE_ALL:
                     gesture.enableUniformScale(drag);
                     break;
                  case VIEW:
                     gesture.enableViewRotate(drag);
                     break;
                  case TRACKBALL:
                     if (Gizmo.Element.SPHERE.isVisible()) {
                        gesture.enableSphereRotate(drag);
                     }
                     break;
                  case SCREEN:
                     gesture.enableScreenTranslate(drag);
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public void trackGesture(TransformGesture gesture) {
      this.currentGesture = gesture;
   }

   public TransformGesture getTrackedGesture() {
      return this.currentGesture;
   }

   public void clearTrackedGesture(TransformGesture gesture) {
      if (this.currentGesture == gesture) {
         this.currentGesture = null;
         this.bakedGesture = null;
         if (this.index < 1 || this.index > 19) {
            this.index = -1;
         }
      }
   }

   public void stop() {
      this.index = -1;
      if (this.currentGesture != null) {
         this.currentGesture.accept();
      }

      this.currentGesture = null;
   }

   public void render(class_4587 stack) {
      this.render(stack, Gizmo.HandleMask.ALL);
   }

   public void render(class_4587 stack, Gizmo.HandleMask mask) {
      if (!BBSRendering.isIrisShadowPass()) {
         this.mask = mask == null ? Gizmo.HandleMask.ALL : mask;
         stack.method_22903();
         this.removePlacementScale(stack);
         this.captureRenderMatrix(stack);
         this.drawGizmo(stack);
         stack.method_22909();
      }
   }

   public void captureVisual(class_4587 stack) {
      this.captureVisual(stack, Gizmo.HandleMask.ALL);
   }

   public void captureVisual(class_4587 stack, Gizmo.HandleMask mask) {
      if (!BBSRendering.isIrisShadowPass()) {
         this.mask = mask == null ? Gizmo.HandleMask.ALL : mask;
         stack.method_22903();
         this.removePlacementScale(stack);
         this.captureRenderMatrix(stack);
         stack.method_22909();
      }
   }

   public void renderInterface(UIContext context, Matrix4f projection, Area area) {
      if (!BBSRendering.isIrisShadowPass() && this.hasLastRenderMatrix && context != null && projection != null && area != null) {
         this.setViewportHeight((float)area.h);
         context.batcher.flush();
         MatrixStackUtils.cacheMatrices();
         RenderSystem.setProjectionMatrix(projection, class_8251.field_43361);
         int[] previousViewport = UIUtils.currentViewport();
         UIUtils.viewportArea(area);
         class_4587 stack = new class_4587();
         MatrixStackUtils.multiply(stack, this.lastRenderMatrix);
         RenderSystem.disableDepthTest();
         this.drawGizmo(stack);
         RenderSystem.enableDepthTest();
         UIUtils.restoreViewport(previousViewport);
         MatrixStackUtils.restoreMatrices();
         RenderSystem.depthFunc(519);
      }
   }

   private void drawGizmo(class_4587 stack) {
      this.applyBakedRotation(stack);
      float distanceScale = this.getDistanceScale(stack);
      stack.method_22903();
      stack.method_22905(distanceScale, distanceScale, distanceScale);
      if (BBSSettings.gizmos.get()) {
         this.lastSphereLocalRadius = 0.22F * BBSSettings.axesScale.get() * distanceScale;
         this.lastSphereMatrix.set(modelView(stack));
         this.hasLastSphereMatrix = true;
         this.drawOccludedGizmo(stack);
      } else {
         Draw.coolerAxes(stack, 0.25F, 0.008F);
      }

      stack.method_22909();
      this.drawInfiniteLine(stack);
   }

   private void drawOccludedGizmo(class_4587 stack) {
      float opacity = BBSSettings.gizmoOpacity.get();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      GL11.glDepthRange(1.0, 1.0);
      RenderSystem.depthFunc(519);
      RenderSystem.colorMask(false, false, false, false);
      this.drawAxes(stack);
      GL11.glDepthRange(0.0, 1.0);
      RenderSystem.colorMask(true, true, true, true);
      RenderSystem.depthFunc(515);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacity);
      this.drawAxes(stack);
      RenderSystem.depthMask(false);
      RenderSystem.depthFunc(519);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacity);
      GizmoPie.draw(stack, this.currentGesture, this.ringDragGesture());
      RenderSystem.depthMask(true);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.depthFunc(515);
   }

   private float getDistanceScale(class_4587 stack) {
      return GizmoSize.getScale(modelView(stack), RenderSystem.getProjectionMatrix(), this.viewportHeight);
   }

   private void drawInfiniteLine(class_4587 stack) {
      int debugIndex = this.currentGesture != null && this.currentGesture.isEditing() ? this.currentGesture.getDebugLineStencilIndex() : this.index;
      if (debugIndex >= 1 && debugIndex <= 6) {
         stack.method_22903();
         this.orientGuide(stack);
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         float size = 10000.0F;
         float t = 0.005F;
         if (debugIndex == 1 || debugIndex == 4 || debugIndex == 5) {
            Draw.fillBox(builder, stack, -size, -t, -t, size, t, t, 16728153);
         }

         if (debugIndex == 2 || debugIndex == 5 || debugIndex == 6) {
            Draw.fillBox(builder, stack, -t, -size, -t, t, size, t, 5888320);
         }

         if (debugIndex == 3 || debugIndex == 4 || debugIndex == 6) {
            Draw.fillBox(builder, stack, -t, -t, -size, t, t, size, 4223999);
         }

         RenderSystem.setShader(class_757::method_34540);
         RenderSystem.depthFunc(519);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }

         RenderSystem.depthFunc(515);
         stack.method_22909();
      }
   }

   private void orientGuide(class_4587 stack) {
      TransformGesture gesture = this.currentGesture;
      GizmoDrag drag = gesture == null ? null : gesture.drag();
      if (drag != null && this.hasLastCameraView) {
         Matrix4f matrix = stack.method_23760().method_23761();
         Vector3f translation = matrix.getTranslation(new Vector3f());
         Matrix3f basis = this.lastCameraView.get3x3(new Matrix3f()).mul(drag.frameBasis(gesture.space()));
         matrix.set(new Matrix4f(basis).setTranslation(translation));
      }
   }

   private static Matrix4f modelView(class_4587 stack) {
      return new Matrix4f(RenderSystem.getModelViewMatrix()).mul(stack.method_23760().method_23761());
   }

   private Gizmo.Handle activeDragHandle() {
      TransformGesture gesture = this.currentGesture;
      if (BBSSettings.hideInactiveHandles.get() && gesture != null && gesture.isEditing()) {
         TransformOp op = gesture.getOp();
         Axis axis = gesture.getAxis();
         if (op == TransformOp.ROTATE) {
            if (gesture.isSphereRotate()) {
               return Gizmo.Handle.TRACKBALL;
            } else if (gesture.isViewRotate()) {
               return Gizmo.Handle.VIEW;
            } else if (axis == Axis.X) {
               return Gizmo.Handle.ROTATE_X;
            } else if (axis == Axis.Y) {
               return Gizmo.Handle.ROTATE_Y;
            } else {
               return axis == Axis.Z ? Gizmo.Handle.ROTATE_Z : null;
            }
         } else if (op == TransformOp.TRANSLATE && gesture.isScreenTranslate()) {
            return Gizmo.Handle.SCREEN;
         } else if (op == TransformOp.SCALE && gesture.isScaleAll()) {
            return Gizmo.Handle.SCALE_ALL;
         } else {
            Gizmo.Op handleOp = op == TransformOp.SCALE ? Gizmo.Op.SCALE : Gizmo.Op.MOVE;
            Axis axis2 = gesture.getAxis2();

            for (Gizmo.Handle handle : Gizmo.Handle.values()) {
               if (handle.op == handleOp) {
                  boolean matches = axis2 == null
                     ? handle.axis == axis && handle.axis2 == null
                     : handle.axis == axis && handle.axis2 == axis2 || handle.axis == axis2 && handle.axis2 == axis;
                  if (matches) {
                     return handle;
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private float innerScale() {
      return Gizmo.Element.ROTATE.isVisible() && this.mask.allows(Gizmo.Op.ROTATE) ? 0.6F : 1.0F;
   }

   private static float dimmed(float channel, boolean constrained) {
      return constrained ? channel * 0.25F + 0.3F : channel;
   }

   public void renderStencil(class_4587 stack) {
      this.renderStencil(stack, Gizmo.HandleMask.ALL);
   }

   public void renderStencil(class_4587 stack, Gizmo.HandleMask mask) {
      if (!BBSRendering.isIrisShadowPass()) {
         if (BBSSettings.gizmos.get()) {
            this.mask = mask == null ? Gizmo.HandleMask.ALL : mask;
            stack.method_22903();
            this.removePlacementScale(stack);
            this.captureRenderMatrix(stack);
            this.drawStencilAxes(stack);
            stack.method_22909();
         }
      }
   }

   private void drawStencilAxes(class_4587 stack) {
      this.applyBakedRotation(stack);
      float distanceScale = this.getDistanceScale(stack);
      stack.method_22903();
      stack.method_22905(distanceScale, distanceScale, distanceScale);
      this.drawStencilHandles(stack);
      stack.method_22909();
   }

   public void renderStencilInterface(UIContext context, Matrix4f projection, Area area) {
      if (!BBSRendering.isIrisShadowPass() && this.hasLastRenderMatrix && context != null && projection != null && area != null && BBSSettings.gizmos.get()) {
         this.setViewportHeight((float)area.h);
         MatrixStackUtils.cacheMatrices();
         RenderSystem.setProjectionMatrix(projection, class_8251.field_43361);
         int[] previousViewport = UIUtils.currentViewport();
         UIUtils.viewportArea(area);
         class_4587 stack = new class_4587();
         MatrixStackUtils.multiply(stack, this.lastRenderMatrix);
         this.drawStencilAxes(stack);
         UIUtils.restoreViewport(previousViewport);
         MatrixStackUtils.restoreMatrices();
      }
   }

   private void removePlacementScale(class_4587 stack) {
      Matrix4f matrix = stack.method_23760().method_23761();
      Vector3f translation = matrix.getTranslation(new Vector3f());
      Matrix3f basis = GizmoDrag.basisOf(matrix);
      matrix.set(new Matrix4f(basis).setTranslation(translation));
      stack.method_23760().method_23762().set(basis);
   }

   private void captureRenderMatrix(class_4587 stack) {
      this.lastRenderMatrix.set(modelView(stack));
      this.hasLastRenderMatrix = true;
   }

   public void forgetPlacement() {
      this.hasLastRenderMatrix = false;
      this.hasLastSphereMatrix = false;
      this.hasLastCameraView = false;
      this.lastSphereLocalRadius = 0.0F;
   }

   public void reorientForSpace(class_4587 stack, TransformSpace space, Matrix4f cameraView, Matrix3f globalAxes) {
      this.hasLastCameraView = cameraView != null;
      if (cameraView != null) {
         this.lastCameraView.set(cameraView);
      }

      if (space != null && space != TransformSpace.LOCAL && space != TransformSpace.PARENT && cameraView != null) {
         Matrix4f matrix = stack.method_23760().method_23761();
         Vector3f translation = matrix.getTranslation(new Vector3f());
         Matrix3f basis = GizmoDrag.stackBasisForSpace(space, cameraView, globalAxes);
         Matrix3f ambient = new Matrix4f(RenderSystem.getModelViewMatrix()).get3x3(new Matrix3f());
         matrix.set(new Matrix4f(ambient.invert().mul(basis)).setTranslation(translation));
      }
   }

   private void applyBakedRotation(class_4587 stack) {
      DragStrategy gesture = this.ringDragGesture();
      if (gesture == null) {
         this.bakedGesture = null;
      } else {
         if (this.bakedGesture != gesture) {
            this.bakedRotationMatrix.set(stack.method_23760().method_23761());
            this.bakedGesture = gesture;
         }

         stack.method_23760().method_23761().set(this.bakedRotationMatrix);
      }
   }

   private DragStrategy ringDragGesture() {
      TransformGesture gesture = this.currentGesture;
      return gesture != null && gesture.isEditing() && gesture.getOp() == TransformOp.ROTATE && !gesture.isSphereRotate() && !gesture.isViewRotate()
         ? gesture.getStrategy()
         : null;
   }

   private void collectRings(Gizmo.Layout layout, Gizmo.RingSink sink) {
      Gizmo.Handle active = layout.active;
      if (layout.showRings) {
         float scale = BBSSettings.axesScale.get();
         float radius = 0.22F * scale;
         float ringThickness = 0.02F * scale * BBSSettings.axesThickness.get();
         if (layout.mask.allowsRotateAxis(Axis.Z) && (active == null || active == Gizmo.Handle.ROTATE_Z)) {
            sink.ring(Gizmo.Handle.ROTATE_Z, Axis.Z, radius, ringThickness, 4223999);
         }

         if (layout.mask.allowsRotateAxis(Axis.X) && (active == null || active == Gizmo.Handle.ROTATE_X)) {
            sink.ring(Gizmo.Handle.ROTATE_X, Axis.X, radius, ringThickness, 16728153);
         }

         if (layout.mask.allowsRotateAxis(Axis.Y) && (active == null || active == Gizmo.Handle.ROTATE_Y)) {
            sink.ring(Gizmo.Handle.ROTATE_Y, Axis.Y, radius, ringThickness, 5888320);
         }
      }

      if (layout.showViewRing) {
         sink.viewRing(Gizmo.Handle.VIEW, -3355444);
      }
   }

   private void collectHandles(Gizmo.Layout layout, Gizmo.HandleSink sink) {
      Gizmo.Handle active = layout.active;
      boolean showMove = layout.showMove;
      boolean showScale = layout.showScale;
      float axisSize = layout.axisSize;
      float axisOffset = layout.axisOffset;
      float scale = layout.scale;
      float thickness = layout.thickness;
      float planeSize = layout.planeSize;
      Gizmo.Handle barX = showMove ? Gizmo.Handle.MOVE_X : Gizmo.Handle.SCALE_X;
      Gizmo.Handle barY = showMove ? Gizmo.Handle.MOVE_Y : Gizmo.Handle.SCALE_Y;
      Gizmo.Handle barZ = showMove ? Gizmo.Handle.MOVE_Z : Gizmo.Handle.SCALE_Z;
      Gizmo.Handle planeXZ = showMove ? Gizmo.Handle.MOVE_XZ : Gizmo.Handle.SCALE_XZ;
      Gizmo.Handle planeXY = showMove ? Gizmo.Handle.MOVE_XY : Gizmo.Handle.SCALE_XY;
      Gizmo.Handle planeZY = showMove ? Gizmo.Handle.MOVE_ZY : Gizmo.Handle.SCALE_ZY;
      if (active == null || active == barX) {
         sink.box(barX, 0.0F, -axisOffset, -axisOffset, axisSize, axisOffset, axisOffset, 16728153);
      }

      if (active == null || active == barY) {
         sink.box(barY, -axisOffset, 0.0F, -axisOffset, axisOffset, axisSize, axisOffset, 5888320);
      }

      if (active == null || active == barZ) {
         sink.box(barZ, -axisOffset, -axisOffset, 0.0F, axisOffset, axisOffset, axisSize, 4223999);
      }

      sink.centreMask(axisOffset);
      if (showMove && layout.mask.allows(Gizmo.Op.SCREEN) && (active == null || active == Gizmo.Handle.SCREEN)) {
         float screenHalf = 0.03F * scale * thickness;
         sink.box(Gizmo.Handle.SCREEN, -screenHalf, -screenHalf, -screenHalf, screenHalf, screenHalf, screenHalf, -1);
      }

      if (showScale && !showMove && layout.mask.allows(Gizmo.Op.SCALE_ALL) && (active == null || active == Gizmo.Handle.SCALE_ALL)) {
         float scaleAllHalf = 0.03F * scale * thickness;
         sink.box(Gizmo.Handle.SCALE_ALL, -scaleAllHalf, -scaleAllHalf, -scaleAllHalf, scaleAllHalf, scaleAllHalf, scaleAllHalf, -1);
      }

      float planeStart = axisSize * 0.2F;
      float planeEnd = planeStart + axisSize * 0.2F * planeSize;
      float planeThickness = axisOffset * 0.5F;
      if (active == null || active == planeXZ) {
         sink.box(planeXZ, planeStart, -planeThickness, planeStart, planeEnd, planeThickness, planeEnd, -2539303);
      }

      if (active == null || active == planeXY) {
         sink.box(planeXY, planeStart, planeStart, -planeThickness, planeEnd, planeEnd, planeThickness, -12540199);
      }

      if (active == null || active == planeZY) {
         sink.box(planeZY, -planeThickness, planeStart, planeStart, planeThickness, planeEnd, planeEnd, -2500288);
      }

      if (showScale) {
         float cubeHalf = 0.032F * scale * thickness;
         if (active == null || active == Gizmo.Handle.SCALE_X) {
            sink.box(Gizmo.Handle.SCALE_X, axisSize - cubeHalf, -cubeHalf, -cubeHalf, axisSize + cubeHalf, cubeHalf, cubeHalf, 16728153);
         }

         if (active == null || active == Gizmo.Handle.SCALE_Y) {
            sink.box(Gizmo.Handle.SCALE_Y, -cubeHalf, axisSize - cubeHalf, -cubeHalf, cubeHalf, axisSize + cubeHalf, cubeHalf, 5888320);
         }

         if (active == null || active == Gizmo.Handle.SCALE_Z) {
            sink.box(Gizmo.Handle.SCALE_Z, -cubeHalf, -cubeHalf, axisSize - cubeHalf, cubeHalf, cubeHalf, axisSize + cubeHalf, 4223999);
         }
      }
   }

   private void drawAxes(class_4587 stack) {
      Gizmo.Layout layout = new Gizmo.Layout();
      Gizmo.Handle active = layout.active;
      float axisOffset = layout.axisOffset;
      boolean building = false;
      class_287 builder = null;
      if (layout.showRotate) {
         final boolean constrained = this.currentGesture != null && this.currentGesture.rotationConstrained();
         this.collectRings(
            layout,
            new Gizmo.RingSink() {
               @Override
               public void ring(Gizmo.Handle handle, Axis axis, float radius, float ringThickness, int color) {
                  Gizmo.this.rings
                     .drawOccluded(
                        stack,
                        axis,
                        radius,
                        ringThickness,
                        Gizmo.dimmed(Colors.getR(color), constrained),
                        Gizmo.dimmed(Colors.getG(color), constrained),
                        Gizmo.dimmed(Colors.getB(color), constrained)
                     );
               }

               @Override
               public void viewRing(Gizmo.Handle handle, int color) {
                  float alpha = Colors.getA(color) * BBSSettings.gizmoOpacity.get() * (constrained ? 0.35F : 1.0F);
                  Gizmo.this.rings.drawBillboard(stack, Colors.getR(color), Colors.getG(color), Colors.getB(color), alpha);
               }
            }
         );
      }

      if (layout.showsBoxes()) {
         builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         building = true;
         this.collectHandles(layout, (handle, x1, y1, z1, x2, y2, z2, color) -> Draw.fillBox(builder, stack, x1, y1, z1, x2, y2, z2, color));
      }

      if (active == null) {
         float centreHalf = !layout.showsBoxes() && !layout.showRotate ? 0.03F * layout.scale * layout.thickness : axisOffset;
         if (!building) {
            builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
            building = true;
         }

         Draw.fillBox(builder, stack, -centreHalf, -centreHalf, -centreHalf, centreHalf, centreHalf, centreHalf, -1);
      }

      if (building) {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, BBSSettings.gizmoOpacity.get());
         RenderSystem.setShader(class_757::method_34540);
         class_286.method_43433(builder.method_60800());
      }
   }

   private void drawStencilHandles(class_4587 stack) {
      Gizmo.Layout layout = new Gizmo.Layout();
      RenderSystem.disableDepthTest();
      if (layout.showRotate) {
         this.collectRings(layout, new Gizmo.RingSink() {
            @Override
            public void ring(Gizmo.Handle handle, Axis axis, float radius, float ringThickness, int color) {
               Gizmo.this.rings.drawOccluded(stack, axis, radius, ringThickness, (float)handle.index / 255.0F, 0.0F, 0.0F);
            }

            @Override
            public void viewRing(Gizmo.Handle handle, int color) {
               Gizmo.this.rings.drawBillboard(stack, (float)handle.index / 255.0F, 0.0F, 0.0F, 1.0F);
            }
         });
      }

      if (layout.showsBoxes()) {
         final class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         this.collectHandles(layout, new Gizmo.HandleSink() {
            @Override
            public void box(Gizmo.Handle handle, float x1, float y1, float z1, float x2, float y2, float z2, int color) {
               Draw.fillBox(builder, stack, x1, y1, z1, x2, y2, z2, (float)handle.index / 255.0F, 0.0F, 0.0F);
            }

            @Override
            public void centreMask(float half) {
               Draw.fillBox(builder, stack, -half, -half, -half, half, half, half, 0.0F, 0.0F, 0.0F);
            }
         });
         RenderSystem.setShader(class_757::method_34540);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }
      }

      RenderSystem.enableDepthTest();
   }

   @Environment(EnvType.CLIENT)
   public static enum Element {
      TRANSLATE(() -> BBSSettings.gizmoShowTranslate),
      SCALE(() -> BBSSettings.gizmoShowScale),
      ROTATE(() -> BBSSettings.gizmoShowRotate),
      VIEW_ROTATE(() -> BBSSettings.gizmoShowViewRotate),
      SPHERE(() -> BBSSettings.gizmoShowSphere);

      private final Supplier<ValueBoolean> setting;

      private Element(Supplier<ValueBoolean> setting) {
         this.setting = setting;
      }

      public boolean isVisible() {
         ValueBoolean value = this.setting.get();
         return value == null || value.get();
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Handle {
      MOVE_X(1, Gizmo.Op.MOVE, Axis.X, null),
      MOVE_Y(2, Gizmo.Op.MOVE, Axis.Y, null),
      MOVE_Z(3, Gizmo.Op.MOVE, Axis.Z, null),
      MOVE_XZ(4, Gizmo.Op.MOVE, Axis.X, Axis.Z),
      MOVE_XY(5, Gizmo.Op.MOVE, Axis.X, Axis.Y),
      MOVE_ZY(6, Gizmo.Op.MOVE, Axis.Z, Axis.Y),
      SCALE_X(7, Gizmo.Op.SCALE, Axis.X, null),
      SCALE_Y(8, Gizmo.Op.SCALE, Axis.Y, null),
      SCALE_Z(9, Gizmo.Op.SCALE, Axis.Z, null),
      SCALE_XZ(10, Gizmo.Op.SCALE, Axis.X, Axis.Z),
      SCALE_XY(11, Gizmo.Op.SCALE, Axis.X, Axis.Y),
      SCALE_ZY(12, Gizmo.Op.SCALE, Axis.Z, Axis.Y),
      ROTATE_X(13, Gizmo.Op.ROTATE, Axis.X, null),
      ROTATE_Y(14, Gizmo.Op.ROTATE, Axis.Y, null),
      ROTATE_Z(15, Gizmo.Op.ROTATE, Axis.Z, null),
      TRACKBALL(16, Gizmo.Op.TRACKBALL, null, null),
      VIEW(17, Gizmo.Op.VIEW, null, null),
      SCREEN(18, Gizmo.Op.SCREEN, null, null),
      SCALE_ALL(19, Gizmo.Op.SCALE_ALL, null, null);

      public final int index;
      public final Gizmo.Op op;
      public final Axis axis;
      public final Axis axis2;

      private Handle(int index, Gizmo.Op op, Axis axis, Axis axis2) {
         this.index = index;
         this.op = op;
         this.axis = axis;
         this.axis2 = axis2;
      }

      public static Gizmo.Handle byIndex(int index) {
         for (Gizmo.Handle handle : values()) {
            if (handle.index == index) {
               return handle;
            }
         }

         return null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class HandleMask {
      public static final Gizmo.HandleMask ALL = new Gizmo.HandleMask(EnumSet.allOf(Gizmo.Op.class), EnumSet.allOf(Axis.class));
      private final EnumSet<Gizmo.Op> ops;
      private final EnumSet<Axis> rotateAxes;

      public static Gizmo.HandleMask of(EnumSet<Gizmo.Op> ops, EnumSet<Axis> rotateAxes) {
         return new Gizmo.HandleMask(ops, rotateAxes);
      }

      private HandleMask(EnumSet<Gizmo.Op> ops, EnumSet<Axis> rotateAxes) {
         this.ops = EnumSet.copyOf(ops);
         this.rotateAxes = EnumSet.copyOf(rotateAxes);
      }

      public boolean allows(Gizmo.Op op) {
         return this.ops.contains(op);
      }

      public boolean allowsRotateAxis(Axis axis) {
         return this.rotateAxes.contains(axis);
      }

      public boolean allows(Gizmo.Handle handle) {
         return handle != null && this.allows(handle.op) ? handle.op != Gizmo.Op.ROTATE || this.allowsRotateAxis(handle.axis) : false;
      }
   }

   @Environment(EnvType.CLIENT)
   private interface HandleSink {
      void box(Gizmo.Handle var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8);

      default void centreMask(float half) {
      }
   }

   @Environment(EnvType.CLIENT)
   private final class Layout {
      final Gizmo.Handle active = Gizmo.this.activeDragHandle();
      final Gizmo.HandleMask mask;
      final boolean showRings;
      final boolean showViewRing;
      final boolean showMove;
      final boolean showScale;
      final boolean showRotate;
      final float scale;
      final float thickness;
      final float planeSize;
      final float axisSize;
      final float axisOffset;

      private Layout() {
         this.mask = Gizmo.this.mask;
         this.showRings = Gizmo.Element.ROTATE.isVisible() && this.mask.allows(Gizmo.Op.ROTATE) && (this.active == null || this.active.op == Gizmo.Op.ROTATE);
         this.showViewRing = Gizmo.Element.VIEW_ROTATE.isVisible()
            && this.mask.allows(Gizmo.Op.VIEW)
            && (this.active == null || this.active.op == Gizmo.Op.VIEW);
         this.showMove = Gizmo.Element.TRANSLATE.isVisible()
            && this.mask.allows(Gizmo.Op.MOVE)
            && (this.active == null || this.active.op == Gizmo.Op.MOVE || this.active.op == Gizmo.Op.SCREEN);
         this.showScale = Gizmo.Element.SCALE.isVisible()
            && this.mask.allows(Gizmo.Op.SCALE)
            && (this.active == null || this.active.op == Gizmo.Op.SCALE || this.active.op == Gizmo.Op.SCALE_ALL);
         this.showRotate = this.showRings || this.showViewRing;
         this.scale = BBSSettings.axesScale.get();
         this.thickness = BBSSettings.axesThickness.get();
         this.planeSize = BBSSettings.gizmoPlaneSize.get();
         this.axisSize = 0.25F * this.scale * Gizmo.this.innerScale();
         this.axisOffset = 0.008F * this.scale * this.thickness;
      }

      boolean showsBoxes() {
         return this.showMove || this.showScale;
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Op {
      MOVE(TransformOp.TRANSLATE),
      SCALE(TransformOp.SCALE),
      SCALE_ALL(TransformOp.SCALE),
      ROTATE(TransformOp.ROTATE),
      VIEW(TransformOp.ROTATE),
      TRACKBALL(TransformOp.ROTATE),
      SCREEN(TransformOp.TRANSLATE);

      public final TransformOp transformOp;

      private Op(TransformOp transformOp) {
         this.transformOp = transformOp;
      }
   }

   @Environment(EnvType.CLIENT)
   private interface RingSink {
      void ring(Gizmo.Handle var1, Axis var2, float var3, float var4, int var5);

      void viewRing(Gizmo.Handle var1, int var2);
   }
}
