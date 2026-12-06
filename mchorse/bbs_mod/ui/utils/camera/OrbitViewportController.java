package mchorse.bbs_mod.ui.utils.camera;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.OrbitCamera;
import mchorse.bbs_mod.camera.controller.ICameraController;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.keys.KeyAction;
import mchorse.bbs_mod.ui.utils.keys.KeyCombo;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.joml.Intersectiond;
import org.joml.Matrix3f;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3i;

@Environment(EnvType.CLIENT)
public abstract class OrbitViewportController implements ICameraController {
   public static final float PITCH_LIMIT = 1.5607964F;
   public static final float MIN_DISTANCE = 0.5F;
   public static final float MAX_DISTANCE = 256.0F;
   private static final int DRAG_THRESHOLD = 3;
   public boolean enabled;
   private boolean orbiting;
   private int orbitButton = -1;
   private final Vector2i last = new Vector2i();
   private final Vector2i pressOrigin = new Vector2i();
   private boolean dragged;
   protected final Vector2f targetRotation = new Vector2f();
   protected final Vector3f targetPivot = new Vector3f();
   protected float targetDistance;
   protected final Vector2f rotation = new Vector2f();
   protected final Vector3f pivot = new Vector3f();
   protected float distance;
   protected boolean positioned;
   private boolean ortho;
   private boolean autoOrtho;
   protected final Vector3d anchorPosition = new Vector3d();
   protected float anchorYaw;
   private final OrbitViewportController.PanState panState = new OrbitViewportController.PanState();
   protected final Vector3i velocityPosition = new Vector3i();

   public OrbitViewportController() {
      this.reset();
   }

   protected abstract UIContext getContext();

   protected abstract Area getViewport();

   protected abstract Camera getViewportCamera();

   protected abstract float getSpeed();

   protected abstract Vector3f getSubjectPivot(float var1);

   protected abstract boolean hasSubject();

   protected boolean canMove() {
      return true;
   }

   protected boolean canZoom() {
      return true;
   }

   protected boolean canStart(UIContext context) {
      return context.mouseButton == 0 || context.mouseButton == 2;
   }

   protected void updateAnchor(float transition) {
   }

   public void start(UIContext context) {
      if (this.canStart(context)) {
         this.orbitButton = context.mouseButton;
         this.orbiting = true;
         this.dragged = false;
         this.last.set(context.mouseX, context.mouseY);
         this.pressOrigin.set(context.mouseX, context.mouseY);
         if (this.isPanning()) {
            this.cachePanState(context);
         }
      }
   }

   public boolean wasDragged() {
      return this.dragged;
   }

   public void stop() {
      this.orbiting = false;
      this.orbitButton = -1;
   }

   public boolean keyPressed(UIContext context, Area area) {
      if (this.enabled && !context.isFocused()) {
         if (area.isInside(context) || !this.velocityPosition.equals(0, 0, 0) && context.getKeyAction() == KeyAction.RELEASED) {
            if (!this.canMove()) {
               return false;
            } else {
               int x = this.getFactor(context, Keys.FLIGHT_LEFT, Keys.FLIGHT_RIGHT, this.velocityPosition.x);
               int y = this.getFactor(context, Keys.FLIGHT_UP, Keys.FLIGHT_DOWN, this.velocityPosition.y);
               int z = this.getFactor(context, Keys.FLIGHT_FORWARD, Keys.FLIGHT_BACKWARD, this.velocityPosition.z);
               boolean changed = x != this.velocityPosition.x || y != this.velocityPosition.y || z != this.velocityPosition.z;
               this.velocityPosition.set(x, y, z);
               return changed;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected int getFactor(UIContext context, KeyCombo positive, KeyCombo negative, int x) {
      if (context.isPressed(positive.getMainKey())) {
         return 1;
      } else if (context.isPressed(negative.getMainKey())) {
         return -1;
      } else {
         return (!context.isReleased(positive.getMainKey()) || x <= 0) && (!context.isReleased(negative.getMainKey()) || x >= 0) ? x : 0;
      }
   }

   public void handleOrbiting(UIContext context) {
      if (this.orbiting) {
         int x = context.mouseX;
         int y = context.mouseY;
         int dx = x - this.last.x;
         int dy = y - this.last.y;
         if (!this.dragged && (Math.abs(x - this.pressOrigin.x) > 3 || Math.abs(y - this.pressOrigin.y) > 3)) {
            this.dragged = true;
         }

         if (this.orbitButton == 2) {
            this.pan(context);
         } else {
            this.rotate(dx, dy);
         }

         this.last.set(x, y);
      }
   }

   public boolean zoom(double mouseWheel) {
      if (this.enabled && this.canZoom() && mouseWheel != 0.0) {
         float step = Window.isCtrlPressed() ? 0.22F : 0.1F;
         float factor = (float)Math.pow((double)(1.0F - step), mouseWheel);
         this.targetDistance = MathUtils.clamp(this.targetDistance * factor, 0.5F, 256.0F);
         return true;
      } else {
         return false;
      }
   }

   public boolean update(UIContext context) {
      if (!this.enabled) {
         return false;
      } else {
         this.applySmoothing();
         if (context.isFocused()) {
            return false;
         } else if (!this.canMove()) {
            this.velocityPosition.set(0, 0, 0);
            return false;
         } else if (this.velocityPosition.lengthSquared() > 0L) {
            Vector3f delta = this.rotateVector(
                  (float)(-this.velocityPosition.x),
                  (float)this.velocityPosition.y,
                  (float)(-this.velocityPosition.z),
                  this.targetRotation.y,
                  this.targetRotation.x
               )
               .mul(this.getSpeed());
            this.targetPivot.add(delta);
            return true;
         } else {
            return false;
         }
      }
   }

   private void applySmoothing() {
      float smoothness = BBSSettings.editorCameraSmoothness.get();
      if (smoothness <= 0.0F) {
         this.rotation.set(this.targetRotation);
         this.pivot.set(this.targetPivot);
         this.distance = this.targetDistance;
      } else {
         float dt = class_310.method_1551().method_60646().method_60636();
         float factor = MathUtils.clamp(1.0F - (float)Math.pow((double)Math.min(smoothness, 0.99F), (double)dt), 0.0F, 1.0F);
         this.rotation.lerp(this.targetRotation, factor);
         this.pivot.lerp(this.targetPivot, factor);
         this.distance = Lerps.lerp(this.distance, this.targetDistance, factor);
      }
   }

   protected Vector3f rotateVector(float x, float y, float z, float yaw, float pitch) {
      return this.rotateVector(x, y, z, yaw, pitch, BBSSettings.editorHorizontalFlight.get());
   }

   protected Vector3f rotateVector(float x, float y, float z, float yaw, float pitch, boolean horizontal) {
      Matrix3f rotation = new Matrix3f();
      Vector3f rotate = new Vector3f(x, y, z);
      rotation.rotateY(yaw);
      if (!horizontal) {
         rotation.rotateX(pitch);
      }

      rotation.transform(rotate);
      return rotate;
   }

   private boolean isPanning() {
      return this.orbitButton == 2;
   }

   protected void syncRayMatrices(Camera camera) {
   }

   private void cachePanState(UIContext context) {
      this.panState.pivot.set(this.toWorld(new Vector3f(this.pivot)));
      this.panState.camera.copy(this.getViewportCamera());
      this.syncRayMatrices(this.panState.camera);
      this.panState.plane.set(this.panState.camera.getLookDirection()).normalize();
      this.panState.intersection.set(this.calculateOnPlane(context));
   }

   private void pan(UIContext context) {
      Vector3d point = this.calculateOnPlane(context);
      Vector3f pivot = new Vector3f(this.panState.pivot);
      pivot.sub((float)point.x, (float)point.y, (float)point.z);
      pivot.add((float)this.panState.intersection.x, (float)this.panState.intersection.y, (float)this.panState.intersection.z);
      this.targetPivot.set(this.toLocal(pivot));
   }

   private Vector3d calculateOnPlane(UIContext context) {
      Area viewport = this.getViewport();
      Vector3d vector = new Vector3d();
      Vector3f originOffset = new Vector3f();
      Vector3f direction = this.panState.camera.getMouseRay(context.mouseX, context.mouseY, viewport.x, viewport.y, viewport.w, viewport.h, originOffset);
      Vector3d origin = new Vector3d(this.panState.camera.position)
         .add((double)originOffset.x, (double)originOffset.y, (double)originOffset.z)
         .sub((double)this.panState.pivot.x, (double)this.panState.pivot.y, (double)this.panState.pivot.z);
      Vector3d destination = new Vector3d(direction).mul((double)(Math.max(this.distance, 0.5F) * 2.0F)).add(origin);
      Intersectiond.intersectLineSegmentPlane(
         origin.x,
         origin.y,
         origin.z,
         destination.x,
         destination.y,
         destination.z,
         this.panState.plane.x,
         this.panState.plane.y,
         this.panState.plane.z,
         0.0,
         vector
      );
      return vector;
   }

   public void rotate(int dx, int dy) {
      if (dx != 0 || dy != 0) {
         float orbitSpeed = OrbitCamera.dragAngleSpeed() * 4.0F;
         this.targetRotation.x = MathUtils.clamp(this.targetRotation.x - (float)dy * orbitSpeed, -1.5607964F, 1.5607964F);
         this.targetRotation.y -= (float)dx * orbitSpeed;
         if (this.autoOrtho) {
            this.ortho = false;
            this.autoOrtho = false;
         }
      }
   }

   public void snapToAxis(int x, int y, int z) {
      float pitch;
      float yaw;
      if (y != 0) {
         pitch = y > 0 ? -1.5607964F : 1.5607964F;
         yaw = this.targetRotation.y;
      } else {
         float twoPi = (float) (Math.PI * 2);
         pitch = 0.0F;
         yaw = (float)Math.atan2((double)x, (double)z);
         yaw += (float)Math.round((this.targetRotation.y - yaw) / twoPi) * twoPi;
      }

      this.targetRotation.set(pitch, yaw);
      if (!this.ortho && BBSSettings.editorOrbitAxisOrtho.get()) {
         this.ortho = true;
         this.autoOrtho = true;
      }
   }

   public boolean isOrtho() {
      return this.ortho;
   }

   public void toggleOrtho() {
      this.ortho = !this.ortho;
      this.autoOrtho = false;
   }

   public float getAnchorYaw() {
      return this.anchorYaw;
   }

   protected Vector3f toWorld(Vector3f pivot) {
      return pivot.rotateY(this.anchorYaw).add((float)this.anchorPosition.x, (float)this.anchorPosition.y, (float)this.anchorPosition.z);
   }

   protected Vector3f toLocal(Vector3f pivot) {
      return pivot.sub((float)this.anchorPosition.x, (float)this.anchorPosition.y, (float)this.anchorPosition.z).rotateY(-this.anchorYaw);
   }

   protected void rebaseAnchor(Runnable write) {
      this.toWorld(this.pivot);
      this.toWorld(this.targetPivot);
      this.rotation.y = this.rotation.y + this.anchorYaw;
      this.targetRotation.y = this.targetRotation.y + this.anchorYaw;
      write.run();
      this.toLocal(this.pivot);
      this.toLocal(this.targetPivot);
      this.rotation.y = this.rotation.y - this.anchorYaw;
      this.targetRotation.y = this.targetRotation.y - this.anchorYaw;
   }

   @Override
   public void setup(Camera camera, float transition) {
      BBSRendering.setOrthoDistance(this.ortho ? this.distance : -1.0F);
      this.updateAnchor(transition);
      if (!this.positioned) {
         Vector3f subject = this.getSubjectPivot(transition);
         if (subject != null) {
            this.toLocal(subject);
            this.pivot.set(subject);
            this.targetPivot.set(subject);
            this.positioned = true;
         } else if (!this.hasSubject()) {
            this.seedPivotFromCamera(camera);
            this.positioned = true;
         }
      }

      Vector3f offset = this.getOffset();
      camera.position.set(this.toWorld(new Vector3f(this.pivot)));
      camera.position.add(offset);
      camera.rotation.set(-this.rotation.x, -(this.rotation.y + this.anchorYaw), 0.0F);
   }

   @Override
   public int getPriority() {
      return 20;
   }

   public Vector3d getOrbitCenter(float transition) {
      return new Vector3d(this.toWorld(new Vector3f(this.pivot)));
   }

   public void teleportPivotToSubject() {
      Vector3f subject = this.getSubjectPivot(this.getCurrentTransition());
      if (subject != null) {
         this.targetPivot.set(this.toLocal(subject));
         this.positioned = true;
      }
   }

   private Vector3f getOffset() {
      return this.rotateVector(0.0F, 0.0F, 1.0F, this.rotation.y + this.anchorYaw, this.rotation.x, false).mul(this.distance);
   }

   public void follow(Camera camera, float transition) {
      this.updateAnchor(transition);
      this.seedPivotFromCamera(camera);
      this.positioned = true;
   }

   private void seedPivotFromCamera(Camera camera) {
      this.targetRotation.set(-camera.rotation.x, -camera.rotation.y - this.anchorYaw);
      this.rotation.set(this.targetRotation);
      Vector3f pivot = new Vector3f((float)camera.position.x, (float)camera.position.y, (float)camera.position.z);
      pivot.sub(this.getOffset());
      this.pivot.set(this.toLocal(pivot));
      this.targetPivot.set(this.pivot);
   }

   protected float getCurrentTransition() {
      UIContext context = this.getContext();
      return context == null ? 0.0F : context.getTransition();
   }

   public void reset() {
      this.pivot.set(0.0F, 0.0F, 0.0F);
      this.targetPivot.set(0.0F, 0.0F, 0.0F);
      this.rotation.set(0.0F, (float) Math.PI);
      this.targetRotation.set(0.0F, (float) Math.PI);
      this.distance = 4.0F;
      this.targetDistance = 4.0F;
      this.positioned = false;
      this.orbiting = false;
      this.orbitButton = -1;
      this.velocityPosition.set(0, 0, 0);
      this.anchorPosition.set(0.0, 0.0, 0.0);
      this.anchorYaw = 0.0F;
   }

   @Environment(EnvType.CLIENT)
   private static class PanState {
      private final Vector3f pivot = new Vector3f();
      private final Camera camera = new Camera();
      private final Vector3d plane = new Vector3d();
      private final Vector3d intersection = new Vector3d();
   }
}
