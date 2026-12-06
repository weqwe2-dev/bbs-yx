package mchorse.bbs_mod.cubic.ik.solver;

import mchorse.bbs_mod.utils.joml.Matrices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class IKTree {
   public final IKJoint[] joints;
   public final int[] parentIndex;
   public final Quaternionf[] startParentRotation;
   public final IKTree.Effector[] effectors;
   private final boolean[][] moves;

   public IKTree(int jointCount, int effectorCount) {
      this.joints = new IKJoint[jointCount];
      this.parentIndex = new int[jointCount];
      this.startParentRotation = new Quaternionf[jointCount];
      this.effectors = new IKTree.Effector[effectorCount];
      this.moves = new boolean[effectorCount][jointCount];

      for (int i = 0; i < jointCount; i++) {
         this.joints[i] = new IKJoint();
         this.parentIndex[i] = -1;
         this.startParentRotation[i] = new Quaternionf();
      }
   }

   public IKTree.Effector effector(int e, int joint) {
      IKTree.Effector effector = new IKTree.Effector(joint);
      this.effectors[e] = effector;

      for (int j = joint; j >= 0; j = this.parentIndex[j]) {
         this.moves[e][j] = true;
      }

      return effector;
   }

   public boolean moves(int e, int joint) {
      return this.moves[e][joint];
   }

   public float reach(int e) {
      IKTree.Effector effector = this.effectors[e];
      float total = effector.startPosition.distance(this.joints[effector.joint].startPosition);
      int j = effector.joint;

      while (this.parentIndex[j] >= 0) {
         int parent = this.parentIndex[j];
         total += this.joints[j].startPosition.distance(this.joints[parent].startPosition);
         j = parent;
      }

      return total;
   }

   public int rootOf(int e) {
      int j = this.effectors[e].joint;

      while (this.parentIndex[j] >= 0) {
         j = this.parentIndex[j];
      }

      return j;
   }

   public void forward() {
      for (int i = 0; i < this.joints.length; i++) {
         IKJoint joint = this.joints[i];
         int parent = this.parentIndex[i];
         if (parent < 0) {
            joint.position.set(joint.startPosition);
            joint.parentRotation.set(this.startParentRotation[i]);
         } else {
            IKJoint ancestor = this.joints[parent];
            Quaternionf delta = delta(ancestor);
            joint.parentRotation.set(delta).mul(this.startParentRotation[i]);
            Vector3f segment = new Vector3f(joint.startPosition).sub(ancestor.startPosition);
            delta.transform(segment);
            joint.position.set(ancestor.position).add(segment);
         }

         joint.worldRotation.set(joint.parentRotation).mul(Matrices.toLocalRotationZYXRadians(joint.angles));
      }

      for (IKTree.Effector effector : this.effectors) {
         IKJoint last = this.joints[effector.joint];
         Vector3f segment = new Vector3f(effector.startPosition).sub(last.startPosition);
         delta(last).transform(segment);
         effector.position.set(last.position).add(segment);
      }
   }

   private static Quaternionf delta(IKJoint joint) {
      return new Quaternionf(joint.worldRotation).mul(new Quaternionf(joint.startWorldRotation).conjugate());
   }

   public Vector3f channelAxis(int jointIndex, int axis, Vector3f dest) {
      IKJoint joint = this.joints[jointIndex];
      if (axis == 0) {
         return joint.worldRotation.transform(dest.set(1.0F, 0.0F, 0.0F));
      } else {
         return axis == 1
            ? new Quaternionf(joint.parentRotation).rotateZ(joint.angles.z).transform(dest.set(0.0F, 1.0F, 0.0F))
            : joint.parentRotation.transform(dest.set(0.0F, 0.0F, 1.0F));
      }
   }

   public void rotateJointWorld(int index, Quaternionf delta) {
      IKJoint joint = this.joints[index];
      Quaternionf world = new Quaternionf(delta).mul(joint.worldRotation);
      Quaternionf local = new Quaternionf(joint.parentRotation).conjugate().mul(world);
      Matrices.toCompatibleEulerZYXRadians(local, joint.angles, joint.angles);
      joint.clampLimits();
      this.forward();
   }

   @Environment(EnvType.CLIENT)
   public static final class Effector {
      public final int joint;
      public final Vector3f startPosition = new Vector3f();
      public final Vector3f position = new Vector3f();
      public final Vector3f goal = new Vector3f();
      public float weight = 1.0F;
      public Quaternionf orientGoal;
      public float orientWeight = 1.0F;

      public Effector(int joint) {
         this.joint = joint;
      }
   }
}
