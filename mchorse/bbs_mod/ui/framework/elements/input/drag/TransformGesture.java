package mchorse.bbs_mod.ui.framework.elements.input.drag;

import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.ik.ModelIKRuntime;
import mchorse.bbs_mod.cubic.physics.ModelPhysicsRuntime;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.ui.utils.keys.KeyAction;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Timer;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class TransformGesture implements DragContext {
   private static final double[] CURSOR_X = new double[1];
   private static final double[] CURSOR_Y = new double[1];
   private static final Vector3f ZERO_RING_VEC = new Vector3f();
   private final TransformGesture.Host host;
   private boolean editing;
   private Axis axis = Axis.X;
   private Axis axis2;
   private final Transform cache = new Transform();
   private final Timer checker = new Timer(30L);
   private GizmoDrag drag;
   private boolean hotkeyMode;
   private Axis axisWalkAxis;
   private boolean axisWalkPlane;
   private int axisWalkStep;
   private TransformSpace editSpace;
   private DragStrategy strategy;
   private final TransformNumericInput numeric = new TransformNumericInput();
   private final FineCursor fineCursor = new FineCursor();
   private final UIElement overlay = new TransformGesture.AcceptRejectOverlay();

   public TransformGesture(TransformGesture.Host host) {
      this.host = host;
   }

   public void enableMode(TransformOp op) {
      GizmoDrag drag = this.host.freshHotkeyDrag();
      boolean ray = drag != null;
      HotkeyTarget target = this.nextHotkeyTarget(op, ray);
      if (target == HotkeyTarget.VIEW) {
         this.enableViewRotate(drag, true);
      } else if (target == HotkeyTarget.SPHERE) {
         this.enableSphereRotate(drag, true);
      } else if (target == HotkeyTarget.SCREEN) {
         this.enableScreenTranslate(drag, true);
      } else if (target == HotkeyTarget.ALL) {
         this.enableUniformScale(drag, true);
      } else {
         this.startEdit(op, target.axis, null, DragStrategyFactory.Variant.AXIS, drag, true);
      }
   }

   private HotkeyTarget currentHotkeyTarget(TransformOp op) {
      if (!this.editing || this.getOp() != op) {
         return null;
      } else if (this.isViewRotate()) {
         return HotkeyTarget.VIEW;
      } else if (this.isSphereRotate()) {
         return HotkeyTarget.SPHERE;
      } else if (this.isScreenTranslate()) {
         return HotkeyTarget.SCREEN;
      } else if (this.isScaleAll()) {
         return HotkeyTarget.ALL;
      } else if (this.axis == Axis.Y) {
         return HotkeyTarget.Y;
      } else {
         return this.axis == Axis.Z ? HotkeyTarget.Z : HotkeyTarget.X;
      }
   }

   private HotkeyTarget nextHotkeyTarget(TransformOp op, boolean ray) {
      return HotkeyTarget.next(op, ray, this.currentHotkeyTarget(op));
   }

   public void enableMode(TransformOp op, Axis axis) {
      this.enableMode(op, axis, null, null);
   }

   public void enableMode(TransformOp op, Axis axis, Axis axis2) {
      this.enableMode(op, axis, axis2, null);
   }

   public void enableMode(TransformOp op, Axis axis, Axis axis2, GizmoDrag drag) {
      this.startEdit(op, axis == null ? Axis.X : axis, axis2, DragStrategyFactory.Variant.AXIS, drag, axis == null);
   }

   public void enableSphereRotate(GizmoDrag drag) {
      this.enableSphereRotate(drag, false);
   }

   public void enableSphereRotate(GizmoDrag drag, boolean hotkeyMode) {
      if (BBSSettings.rotate3dSphereMode.get() == 1) {
         this.enableArcball(drag, hotkeyMode);
      } else {
         this.enableTrackball(drag, hotkeyMode);
      }
   }

   public void enableTrackball(GizmoDrag drag) {
      this.enableTrackball(drag, false);
   }

   public void enableTrackball(GizmoDrag drag, boolean hotkeyMode) {
      this.startEdit(TransformOp.ROTATE, null, null, DragStrategyFactory.Variant.TRACKBALL, drag, hotkeyMode);
   }

   public void enableArcball(GizmoDrag drag) {
      this.enableArcball(drag, false);
   }

   public void enableArcball(GizmoDrag drag, boolean hotkeyMode) {
      this.startEdit(TransformOp.ROTATE, null, null, DragStrategyFactory.Variant.ARCBALL, drag, hotkeyMode);
   }

   public void enableViewRotate(GizmoDrag drag) {
      this.enableViewRotate(drag, false);
   }

   public void enableViewRotate(GizmoDrag drag, boolean hotkeyMode) {
      this.startEdit(TransformOp.ROTATE, null, null, DragStrategyFactory.Variant.VIEW, drag, hotkeyMode);
   }

   public void enableUniformScale(GizmoDrag drag) {
      this.enableUniformScale(drag, false);
   }

   public void enableUniformScale(GizmoDrag drag, boolean hotkeyMode) {
      this.startEdit(TransformOp.SCALE, Axis.X, null, DragStrategyFactory.Variant.UNIFORM_SCALE, drag, hotkeyMode);
   }

   public void enableScreenTranslate(GizmoDrag drag) {
      this.enableScreenTranslate(drag, false);
   }

   public void enableScreenTranslate(GizmoDrag drag, boolean hotkeyMode) {
      this.startEdit(TransformOp.TRANSLATE, Axis.X, Axis.Y, DragStrategyFactory.Variant.SCREEN, drag, hotkeyMode);
   }

   private void startEdit(TransformOp op, Axis axis, Axis axis2, DragStrategyFactory.Variant variant, GizmoDrag drag, boolean hotkeyMode) {
      UIContext context = this.host.getContext();
      if (context != null && this.host.getTransform() != null) {
         this.numeric.clear();
         if (this.editing) {
            this.restore();
         } else {
            ModelPhysicsRuntime.checkpoint();
         }

         this.editing = true;
         this.axis = axis;
         this.axis2 = axis2;
         this.hotkeyMode = hotkeyMode;
         this.drag = drag;
         this.editSpace = null;
         this.axisWalkAxis = null;
         this.axisWalkPlane = false;
         this.axisWalkStep = 0;
         ModelIKRuntime.logGesture(true);
         this.cache.copy(this.host.getTransform());
         Gizmo.INSTANCE.trackGesture(this);
         this.strategy = DragStrategyFactory.create(this, op, axis, axis2, variant);
         this.strategy.begin(context.mouseX, context.mouseY);
         if (!this.overlay.hasParent()) {
            context.menu.overlay.add(this.overlay);
         }
      }
   }

   public void setAxis(Axis axis) {
      boolean plane = Window.isShiftPressed();
      boolean same = this.editing && axis == this.axisWalkAxis && plane == this.axisWalkPlane;
      int step = same ? this.axisWalkStep + 1 : 0;
      List<TransformSpace> spaces = AxisSpaceCycle.spaces(this.getOp(), this.host.pickedSpace());
      if (step >= spaces.size()) {
         if (this.releaseConstraint()) {
            return;
         }

         step = 0;
      }

      this.axisWalkAxis = axis;
      this.axisWalkPlane = plane;
      this.axisWalkStep = step;
      this.editSpace = spaces.get(step);
      if (plane) {
         switch (axis) {
            case X:
               this.axis = Axis.Y;
               this.axis2 = Axis.Z;
               break;
            case Y:
               this.axis = Axis.Z;
               this.axis2 = Axis.X;
               break;
            case Z:
               this.axis = Axis.X;
               this.axis2 = Axis.Y;
         }
      } else {
         this.axis = axis;
         this.axis2 = null;
      }

      if (this.editing) {
         this.rebuildConstrainedGesture();
      }
   }

   private void rebuildConstrainedGesture() {
      TransformOp op = this.getOp();
      this.restore();
      UIContext context = this.host.getContext();
      if (context != null && op != null) {
         this.strategy = DragStrategyFactory.create(this, op, this.axis, this.axis2, DragStrategyFactory.Variant.AXIS);
         this.strategy.begin(context.mouseX, context.mouseY);
      }

      if (this.numeric.isActive()) {
         this.applyNumericInput();
      }
   }

   private boolean releaseConstraint() {
      TransformOp op = this.getOp();
      if (op == null) {
         return false;
      } else if (op == TransformOp.SCALE) {
         this.enableUniformScale(this.drag, this.hotkeyMode);
         return true;
      } else if (this.drag == null) {
         return false;
      } else {
         if (op == TransformOp.TRANSLATE) {
            this.enableScreenTranslate(this.drag, this.hotkeyMode);
         } else {
            this.enableViewRotate(this.drag, this.hotkeyMode);
         }

         return true;
      }
   }

   public void clearWalk() {
      this.editSpace = null;
      this.axisWalkAxis = null;
      this.axisWalkStep = 0;
   }

   private void restore() {
      this.host.setT(null, (double)this.cache.translate.x, (double)this.cache.translate.y, (double)this.cache.translate.z);
      this.host.setS(null, (double)this.cache.scale.x, (double)this.cache.scale.y, (double)this.cache.scale.z);
      if (this.cache.rotationMode == Transform.RotationMode.QUATERNION) {
         this.host.setRQuat(new Quaternionf(this.cache.quat));
      } else {
         this.host
            .setR(
               null, (double)MathUtils.toDeg(this.cache.rotate.x), (double)MathUtils.toDeg(this.cache.rotate.y), (double)MathUtils.toDeg(this.cache.rotate.z)
            );
      }
   }

   private void disable() {
      ModelIKRuntime.logGesture(false);
      ModelPhysicsRuntime.dropCheckpoint();
      this.editing = false;
      this.axis2 = null;
      this.hotkeyMode = false;
      this.editSpace = null;
      this.axisWalkAxis = null;
      this.axisWalkStep = 0;
      this.strategy = null;
      this.drag = null;
      this.fineCursor.forget();
      this.numeric.clear();
      this.host.gestureStopped();
      Gizmo.INSTANCE.clearTrackedGesture(this);
      if (this.overlay.hasParent()) {
         this.overlay.removeFromParent();
      }
   }

   public void stopEditing() {
      this.disable();
   }

   public void accept() {
      this.disable();
      this.host.refreshFields();
      this.host.endGesture();
   }

   public void reject() {
      if (this.host.getTransform() == null) {
         this.disable();
      } else {
         this.restore();
         ModelPhysicsRuntime.rewindToCheckpoint();
         this.disable();
         this.host.refreshFields();
      }
   }

   public boolean scroll(UIContext context) {
      return this.editing && this.host.getTransform() != null && this.strategy != null && this.strategy.scroll(context);
   }

   public boolean keyPressed(UIContext context) {
      if (!this.editing) {
         return false;
      } else if (context.isPressed(257)) {
         this.accept();
         return true;
      } else if (context.isPressed(256)) {
         this.reject();
         return true;
      } else {
         return this.handleNumericInputKey(context);
      }
   }

   private boolean acceptsNumericInput() {
      return this.editing && this.hotkeyMode && this.host.getTransform() != null && this.strategy != null && this.strategy.acceptsNumeric();
   }

   private boolean handleNumericInputKey(UIContext context) {
      if (!this.acceptsNumericInput()) {
         return false;
      } else {
         KeyAction action = context.getKeyAction();
         if (action != KeyAction.PRESSED && action != KeyAction.REPEAT) {
            return false;
         } else {
            int key = context.getKeyCode();
            if (this.numeric.isActive() && this.strategy.handleNumericAxisKey(key)) {
               this.applyNumericInput();
               return true;
            } else {
               switch (this.numeric.feedKey(key)) {
                  case EMPTIED:
                     this.stopNumericInput(context);
                     return true;
                  case CHANGED:
                     this.applyNumericInput();
                     return true;
                  case CONSUMED:
                     return true;
                  default:
                     return false;
               }
            }
         }
      }
   }

   private void stopNumericInput(UIContext context) {
      this.numeric.clear();
      this.restore();
      this.fineCursor.reset(context.mouseX, context.mouseY);
      if (this.strategy != null) {
         this.strategy.begin(context.mouseX, context.mouseY);
      }

      this.host.refreshFields();
   }

   private void applyNumericInput() {
      if (this.host.getTransform() != null && this.strategy != null) {
         this.strategy.applyNumeric(this.numeric.value());
         this.host.refreshFields();
      }
   }

   private void updateDrag(UIContext context) {
      GLFW.glfwGetCursorPos(Window.getWindow(), CURSOR_X, CURSOR_Y);
      class_310 mc = class_310.method_1551();
      int w = mc.method_22683().method_4480();
      double rawX = CURSOR_X[0];
      double fx = Math.ceil((double)w / (double)context.menu.width);
      int border = 5;
      int borderPadding = border + 1;
      this.fineCursor.update(context.mouseX, context.mouseY);
      if (!(rawX <= (double)border) && !(rawX >= (double)(w - border))) {
         if (this.strategy != null) {
            if (this.strategy.usesFineCursor()) {
               this.strategy.update(this.fineCursor.x(context.mouseX), this.fineCursor.y(context.mouseY));
            } else {
               this.strategy.update(context.mouseX, context.mouseY);
            }

            this.strategy.logDrag();
         }

         this.host.refreshFields();
      } else {
         int wrapX;
         if (rawX <= (double)border) {
            Window.moveCursor(w - borderPadding, (int)mc.field_1729.method_1604());
            wrapX = context.menu.width - (int)((double)borderPadding / fx);
         } else {
            Window.moveCursor(borderPadding, (int)mc.field_1729.method_1604());
            wrapX = (int)((double)borderPadding / fx);
         }

         this.checker.mark();
         this.fineCursor.reset(wrapX, context.mouseY);
         if (this.strategy != null) {
            this.strategy.begin(wrapX, context.mouseY);
         }
      }
   }

   public void pump(UIContext context) {
      if (this.editing && !this.numeric.isActive() && this.checker.isTime()) {
         this.updateDrag(context);
      }
   }

   public void pumpIfHidden(UIContext context) {
      if (!this.host.isVisible()) {
         this.pump(context);
      }
   }

   public boolean isEditing() {
      return this.editing;
   }

   public Axis getAxis() {
      return this.axis;
   }

   public Axis getAxis2() {
      return this.axis2;
   }

   public TransformOp getOp() {
      return this.strategy == null ? null : this.strategy.op();
   }

   public DragStrategy getStrategy() {
      return this.strategy;
   }

   public boolean isHotkeyMode() {
      return this.hotkeyMode;
   }

   public boolean isSphereRotate() {
      return this.strategy != null && this.strategy.isSphere();
   }

   public boolean isViewRotate() {
      return this.strategy != null && this.strategy.isView();
   }

   public boolean isScreenTranslate() {
      return this.strategy != null && this.strategy.isScreenTranslate();
   }

   public boolean isScaleAll() {
      return this.strategy != null && this.strategy.isScaleAll();
   }

   public Vector3f getInitialDragRingVec() {
      Vector3f vec = this.strategy == null ? null : this.strategy.initialRingVec();
      return vec == null ? ZERO_RING_VEC : vec;
   }

   public float getAccumulatedRotateDeg() {
      return this.strategy == null ? 0.0F : this.strategy.accumulatedRotateDeg();
   }

   public String getReadout() {
      if (this.editing && this.host.getTransform() != null && this.strategy != null) {
         String readout = this.strategy.readout();
         String prefix = readout == null ? null : this.host.readoutPrefix();
         return prefix == null ? readout : prefix + readout;
      } else {
         return null;
      }
   }

   public int getDebugLineStencilIndex() {
      if (this.editing && !this.isScreenTranslate() && !this.isScaleAll()) {
         if (this.axis2 != null) {
            if (this.axis == Axis.X && this.axis2 == Axis.Z || this.axis == Axis.Z && this.axis2 == Axis.X) {
               return 4;
            }

            if (this.axis == Axis.X && this.axis2 == Axis.Y || this.axis == Axis.Y && this.axis2 == Axis.X) {
               return 5;
            }

            if (this.axis == Axis.Z && this.axis2 == Axis.Y || this.axis == Axis.Y && this.axis2 == Axis.Z) {
               return 6;
            }
         }

         if (this.axis == Axis.X) {
            return 1;
         } else if (this.axis == Axis.Y) {
            return 2;
         } else {
            return this.axis == Axis.Z ? 3 : -1;
         }
      } else {
         return -1;
      }
   }

   public boolean isNumericActive() {
      return this.numeric.isActive();
   }

   public String numericDisplay() {
      return this.numeric.display();
   }

   @Override
   public Transform transform() {
      return this.host.getTransform();
   }

   @Override
   public Transform cache() {
      return this.cache;
   }

   @Override
   public GizmoDrag drag() {
      return this.drag;
   }

   @Override
   public void setDrag(GizmoDrag drag) {
      this.drag = drag;
   }

   @Override
   public GizmoDrag freshHotkeyDrag() {
      return this.host.freshHotkeyDrag();
   }

   @Override
   public TransformSpace space() {
      return this.editing && this.editSpace != null ? this.editSpace : this.host.pickedSpace();
   }

   @Override
   public boolean isModel() {
      return this.host.isModel();
   }

   @Override
   public boolean rotationConstrained() {
      return this.host.isRotationConstrained();
   }

   @Override
   public boolean rotationChannelOnly() {
      return this.host.isRotationChannelOnly();
   }

   @Override
   public String targetName() {
      return this.host.targetName();
   }

   @Override
   public boolean shouldSnap(TransformOp op) {
      return this.editing && this.getOp() == op && Window.isCtrlPressed() && !this.numeric.isActive();
   }

   @Override
   public float additiveFactor(TransformOp op) {
      return this.host.additiveFactor(op);
   }

   @Override
   public Vector3f localTranslateVector(double factor, Axis axis) {
      return this.host.localTranslateVector(factor, axis);
   }

   @Override
   public float sphereWorldRadius() {
      return Gizmo.INSTANCE.getSphereWorldRadius();
   }

   @Override
   public void refreshFields() {
      this.host.refreshFields();
   }

   @Override
   public void writeTranslate(float x, float y, float z) {
      this.host.setT(null, (double)x, (double)y, (double)z);
   }

   @Override
   public void writeScale(float x, float y, float z) {
      this.host.setS(null, (double)x, (double)y, (double)z);
   }

   @Override
   public void writeRotateDeg(float xDeg, float yDeg, float zDeg) {
      this.host.setR(null, (double)xDeg, (double)yDeg, (double)zDeg);
   }

   @Override
   public void writeRotationQuat(Quaternionf quat) {
      this.host.setRQuat(quat);
   }

   @Environment(EnvType.CLIENT)
   private class AcceptRejectOverlay extends UIElement {
      @Override
      protected boolean subMouseClicked(UIContext context) {
         if (TransformGesture.this.editing) {
            if (context.mouseButton == 0) {
               TransformGesture.this.accept();
               return true;
            }

            if (context.mouseButton == 1) {
               TransformGesture.this.reject();
               return true;
            }
         }

         return super.subMouseClicked(context);
      }

      @Override
      protected boolean subMouseScrolled(UIContext context) {
         if (TransformGesture.this.scroll(context)) {
            return true;
         } else {
            UITrackpad.updateAmplifier(context);
            return true;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public interface Host {
      Transform getTransform();

      UIContext getContext();

      boolean isVisible();

      TransformSpace pickedSpace();

      boolean isModel();

      boolean isRotationConstrained();

      boolean isRotationChannelOnly();

      float additiveFactor(TransformOp var1);

      Vector3f localTranslateVector(double var1, Axis var3);

      GizmoDrag freshHotkeyDrag();

      void refreshFields();

      void setT(Axis var1, double var2, double var4, double var6);

      void setS(Axis var1, double var2, double var4, double var6);

      void setR(Axis var1, double var2, double var4, double var6);

      void setRQuat(Quaternionf var1);

      void endGesture();

      void gestureStopped();

      default String targetName() {
         return this.getClass().getSimpleName();
      }

      default String readoutPrefix() {
         return null;
      }
   }
}
