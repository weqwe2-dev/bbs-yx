package mchorse.bbs_mod.ui.framework.elements.input.drag;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3f;
import org.joml.Vector2f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class RingRotateDrag extends DragStrategy {
   private final Vector3f axisDir = new Vector3f();
   private final Vector3f initialRingVec = new Vector3f();
   private final Vector2f screenCenter = new Vector2f();
   private float lastScreenAngle;
   private float rotateSign = 1.0F;
   private float accumulatedDeg;
   private final Vector3f startRotateDeg = new Vector3f();
   private boolean quatMode;
   private TransformSpace space = TransformSpace.LOCAL;
   private final Vector3f axisLocalParent = new Vector3f();
   private boolean channelPath;

   public RingRotateDrag(DragContext ctx, Axis axis) {
      super(ctx, TransformOp.ROTATE, axis, null);
   }

   @Override
   public Vector3f initialRingVec() {
      return this.initialRingVec;
   }

   @Override
   public Vector3f ringAxisDir() {
      return this.hasStart ? new Vector3f(this.axisDir) : null;
   }

   @Override
   public float accumulatedRotateDeg() {
      return this.accumulatedDeg;
   }

   @Override
   public void begin(int mouseX, int mouseY) {
      GizmoDrag drag = this.ctx.drag();
      if (drag == null || this.ctx.transform() == null || this.refuseConstrainedRotation()) {
         this.hasStart = false;
      } else if (this.hasStart) {
         this.lastScreenAngle = RotationDragMath.screenAngle(this.screenCenter, mouseX, mouseY);
      } else {
         this.space = this.ctx.space();
         this.quatMode = this.ctx.transform().rotationMode == Transform.RotationMode.QUATERNION;
         this.channelPath = false;
         Vector3f axisDir = drag.frameBasis(this.space).getColumn(this.axis.ordinal(), new Vector3f());
         if (!(axisDir.lengthSquared() < 1.0E-8F)) {
            axisDir.normalize();
            this.axisDir.set(axisDir);
            if (drag.projectToScreen(drag.gizmoOrigin, this.screenCenter)) {
               this.lastScreenAngle = RotationDragMath.screenAngle(this.screenCenter, mouseX, mouseY);
               Vector3f intoScreen = new Vector3f(
                  (float)(drag.gizmoOrigin.x - drag.cameraOrigin.x),
                  (float)(drag.gizmoOrigin.y - drag.cameraOrigin.y),
                  (float)(drag.gizmoOrigin.z - drag.cameraOrigin.z)
               );
               this.rotateSign = Math.signum(axisDir.dot(intoScreen));
               if (this.rotateSign == 0.0F) {
                  this.rotateSign = 1.0F;
               }

               this.initialRingVec.set(this.computeStartRingVec(mouseX, mouseY, axisDir));
               this.accumulatedDeg = 0.0F;
               Vector3f source = RotationDragMath.cacheSourceEuler(this.ctx);
               this.startRotateDeg.set(MathUtils.toDeg(source.x), MathUtils.toDeg(source.y), MathUtils.toDeg(source.z));
               boolean channelOnly = this.ctx.rotationChannelOnly() && !this.quatMode;
               if (!this.channelPath) {
                  Matrix3f parentInverse = channelOnly ? null : RotationDragMath.parentInverse(this.ctx, drag);
                  if (parentInverse != null) {
                     parentInverse.transform(this.axisDir, this.axisLocalParent);
                  }

                  if (parentInverse != null && !(this.axisLocalParent.lengthSquared() < 1.0E-8F)) {
                     this.axisLocalParent.normalize();
                  } else {
                     if (!channelOnly && (this.space != TransformSpace.LOCAL && this.space != TransformSpace.PARENT || this.quatMode)) {
                        return;
                     }

                     this.channelPath = true;
                     Vector3f channelAxis = drag.rotateAxes.getColumn(this.axis.ordinal(), new Vector3f());
                     if (channelAxis.lengthSquared() >= 1.0E-8F) {
                        channelAxis.normalize();
                        this.axisDir.set(channelAxis);
                        this.rotateSign = Math.signum(channelAxis.dot(intoScreen));
                        if (this.rotateSign == 0.0F) {
                           this.rotateSign = 1.0F;
                        }

                        this.initialRingVec.set(this.computeStartRingVec(mouseX, mouseY, channelAxis));
                     }
                  }
               }

               this.hasStart = true;
            }
         }
      }
   }

   @Override
   public void update(int mouseX, int mouseY) {
      if (this.hasStart && this.ctx.transform() != null) {
         float current = RotationDragMath.screenAngle(this.screenCenter, mouseX, mouseY);
         float delta = RotationDragMath.wrapSeamRad(current - this.lastScreenAngle);
         this.lastScreenAngle = current;
         this.accumulatedDeg = this.accumulatedDeg + MathUtils.toDeg(delta) * this.rotateSign;
         if (!this.channelPath) {
            float sweepDeg = (float)this.snapValue((double)this.accumulatedDeg);
            Matrix3f deltaLocal = new Matrix3f().rotation(MathUtils.toRad(sweepDeg), this.axisLocalParent);
            RotationDragMath.applyLocalDelta(this.ctx, deltaLocal, this.ctx.cache().rotate);
         } else {
            float rx = this.startRotateDeg.x;
            float ry = this.startRotateDeg.y;
            float rz = this.startRotateDeg.z;
            switch (this.axis) {
               case X:
                  rx = (float)this.snapValue((double)(rx + this.accumulatedDeg));
                  break;
               case Y:
                  ry = (float)this.snapValue((double)(ry + this.accumulatedDeg));
                  break;
               case Z:
                  rz = (float)this.snapValue((double)(rz + this.accumulatedDeg));
            }

            if (this.quatMode) {
               this.ctx.writeRotationQuat(Matrices.toQuaternionZYXDegrees(rx, ry, rz));
            } else {
               this.ctx.writeRotateDeg(rx, ry, rz);
            }
         }
      }
   }

   private double snapValue(double value) {
      return !this.ctx.shouldSnap(TransformOp.ROTATE) ? value : snap(value, BBSSettings.snapRotate.get());
   }

   private Vector3f computeStartRingVec(int mouseX, int mouseY, Vector3f axisDir) {
      GizmoDrag drag = this.ctx.drag();
      Vector3f ring = new Vector3f();
      Vector3d hit = new Vector3d();
      if (drag.intersectPlane(mouseX, mouseY, axisDir, hit)) {
         ring.set((float)(hit.x - drag.gizmoOrigin.x), (float)(hit.y - drag.gizmoOrigin.y), (float)(hit.z - drag.gizmoOrigin.z));
         float along = ring.dot(axisDir);
         ring.sub(new Vector3f(axisDir).mul(along));
      }

      if (ring.lengthSquared() < 1.0E-8F) {
         Vector3f fallback = Math.abs(axisDir.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
         axisDir.cross(fallback, ring);
      }

      return ring.normalize();
   }

   @Override
   public void applyNumeric(double value) {
      if (!this.refuseConstrainedRotation()) {
         if (!this.channelPath) {
            this.numericAxisRotation(value, this.axisLocalParent);
         } else {
            this.numericRotate(value);
         }
      }
   }

   @Override
   public String readout() {
      return String.format("%.1f°", this.accumulatedDeg);
   }
}
