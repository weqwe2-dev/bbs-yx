package mchorse.bbs_mod.cubic.ik.solver;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.utils.joml.Matrices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class IKTreeSolver {
   private static final float EPS = 1.0E-6F;
   private static final float MAX_STEP = 0.35F;
   private static final float STALL_STEP = 1.0E-6F;
   private static final float MIN_PROGRESS = 0.001F;
   private static final int MIN_ITERATIONS = 8;
   private static final float ORIENT_FINISH = 0.05F;
   private static final float POLE_BIAS = 0.25F;
   private static final float POLE_BIAS_SETTLE = 0.05F;

   private IKTreeSolver() {
   }

   public static IKTreeSolver.Result solve(IKTree tree, IKTreeSolver.Pole[] poles, IKTreeSolver.Params params) {
      tree.forward();
      boolean single = tree.effectors.length == 1;
      float alignDeg = 0.0F;
      if (single) {
         alignDeg = alignToGoal(tree, 0);
      }

      if (poles != null) {
         for (IKTreeSolver.Pole pole : poles) {
            if (pole != null && pole.polePoint() != null) {
               applyPole(tree, pole);
            }
         }
      }

      boolean broke = false;
      if (single) {
         broke = breakExtension(tree, 0, firstPole(poles));
      }

      float damping = params.dampingRatio() * largestReach(tree);
      float lambdaSq = damping * damping;
      int columns = countColumns(tree);
      int iterations = 0;
      IKTreeSolver.PoleBias[] biases = buildBiases(tree, poles);
      boolean hasOrient = false;

      for (IKTree.Effector effector : tree.effectors) {
         hasOrient |= effector.orientGoal != null;
      }

      if ((hasOrient || biases != null) && columns > 0) {
         int budget = params.maxIterations() / 2;

         while (iterations < budget && (worstError(tree) > params.tolerance() || worstOrientation(tree) > 0.01F || worstBiasExcess(tree, biases) > 0.0F)) {
            iterations++;
            if (!step(tree, lambdaSq, 1.0F, biases)) {
               break;
            }
         }
      }

      float previousError = worstError(tree);

      while (iterations < params.maxIterations() && worstError(tree) > params.tolerance() && columns > 0) {
         iterations++;
         if (!step(tree, lambdaSq, 0.05F, biases)) {
            break;
         }

         float error = worstError(tree);
         if (iterations >= 8 && previousError - error < previousError * 0.001F) {
            break;
         }

         previousError = error;
      }

      float poleTwistDeg = 0.0F;
      if (single && poles != null) {
         for (IKTreeSolver.Pole polex : poles) {
            if (polex != null && polex.polePoint() != null) {
               poleTwistDeg = Math.max(poleTwistDeg, Math.abs(applyPole(tree, polex)));
            }
         }
      }

      if (single) {
         relieveTipTwist(tree, 0);
      }

      float worst = worstError(tree);
      boolean reached = worst <= params.tolerance();
      return new IKTreeSolver.Result(reached, worst, iterations, alignDeg, broke, !reached && iterations >= params.maxIterations(), poleTwistDeg);
   }

   private static void relieveTipTwist(IKTree tree, int e) {
      IKTree.Effector effector = tree.effectors[e];
      if (effector.orientGoal != null) {
         IKJoint last = tree.joints[effector.joint];

         for (int c = 0; c < 3; c++) {
            if (movableWeight(last, c) <= 0.0F) {
               return;
            }
         }

         Vector3f axis = new Vector3f(effector.position).sub(last.position);
         if (!(axis.lengthSquared() < 1.0E-12F)) {
            axis.normalize();
            Quaternionf missing = new Quaternionf(effector.orientGoal).mul(new Quaternionf(last.worldRotation).conjugate());
            Quaternionf twist = Matrices.twistAbout(missing, axis);
            if (!(Math.abs(twist.w) > 0.9999999F)) {
               tree.rotateJointWorld(effector.joint, twist);
            }
         }
      }
   }

   public static Vector3f softGoal(Vector3f rootPosition, float reach, Vector3f target, float softness) {
      Vector3f goal = new Vector3f(target);
      float distance = rootPosition.distance(target);
      if (!(distance < 1.0E-6F) && !(reach < 1.0E-6F)) {
         Vector3f direction = new Vector3f(target).sub(rootPosition).div(distance);
         if (softness > 1.0E-6F) {
            float soft = Math.min(softness, 1.0F) * reach;
            float hardRange = reach - soft;
            if (distance > hardRange) {
               float effective = reach - soft * (float)Math.exp((double)(-(distance - hardRange) / soft));
               goal.set(rootPosition).fma(Math.min(effective, reach), direction);
            }
         } else if (distance > reach) {
            goal.set(rootPosition).fma(reach, direction);
         }

         return goal;
      } else {
         return goal;
      }
   }

   public static float alignToGoal(IKTree tree, int e) {
      int rootIndex = tree.rootOf(e);
      IKJoint root = tree.joints[rootIndex];
      if (!fullyMovable(root)) {
         return 0.0F;
      } else {
         IKTree.Effector effector = tree.effectors[e];
         Vector3f effectorDir = new Vector3f(effector.position).sub(root.position);
         Vector3f goalDir = new Vector3f(effector.goal).sub(root.position);
         if (!(effectorDir.lengthSquared() < 1.0E-12F) && !(goalDir.lengthSquared() < 1.0E-12F)) {
            effectorDir.normalize();
            goalDir.normalize();
            float angle = effectorDir.angle(goalDir);
            float excess = angle - (float) (Math.PI / 2);
            if (excess <= 0.0F) {
               return 0.0F;
            } else {
               Vector3f axis = new Vector3f(effectorDir).cross(goalDir);
               if (axis.lengthSquared() < 1.0E-12F) {
                  axis = stablePerpendicular(effectorDir);
               } else {
                  axis.normalize();
               }

               tree.rotateJointWorld(rootIndex, new Quaternionf().rotationAxis(excess, axis.x, axis.y, axis.z));
               return (float)Math.toDegrees((double)excess);
            }
         } else {
            return 0.0F;
         }
      }
   }

   public static float applyPole(IKTree tree, IKTreeSolver.Pole pole) {
      int e = effectorUnder(tree, pole.rootJoint());
      if (e >= 0 && pole.materialUp() != null) {
         IKJoint root = tree.joints[pole.rootJoint()];
         if (!fullyMovable(root)) {
            return 0.0F;
         } else {
            Vector3f goal = tree.effectors[e].goal;
            Vector3f axis = new Vector3f(goal).sub(root.position);
            if (axis.lengthSquared() < 1.0E-12F) {
               return 0.0F;
            } else {
               axis.normalize();
               Vector3f up = perpendicular(root.worldRotation.transform(new Vector3f(pole.materialUp())), axis);
               Vector3f poleDir = perpendicular(new Vector3f(pole.polePoint()).sub(root.position), axis);
               if (up != null && poleDir != null) {
                  float twist = (float)Math.atan2((double)new Vector3f(up).cross(poleDir).dot(axis), (double)up.dot(poleDir)) + pole.poleAngle();
                  if (Math.abs(twist) < 1.0E-6F) {
                     return 0.0F;
                  } else {
                     tree.rotateJointWorld(pole.rootJoint(), new Quaternionf().rotationAxis(twist, axis.x, axis.y, axis.z));
                     return (float)Math.toDegrees((double)twist);
                  }
               } else {
                  return 0.0F;
               }
            }
         }
      } else {
         return 0.0F;
      }
   }

   public static boolean breakExtension(IKTree tree, int e, IKTreeSolver.Pole pole) {
      IKTree.Effector effector = tree.effectors[e];
      int rootIndex = tree.rootOf(e);
      Vector3f root = tree.joints[rootIndex].position;
      float reach = tree.reach(e);
      float goalDistance = root.distance(effector.goal);
      if (reach < 1.0E-6F) {
         return false;
      } else {
         boolean straight = root.distance(effector.position) >= reach * 0.999F;
         int elbowIndex = childTowards(tree, rootIndex, effector.joint);
         if (elbowIndex < 0) {
            return false;
         } else {
            Vector3f goalDir = new Vector3f(effector.goal).sub(root);
            if (goalDir.lengthSquared() < 1.0E-12F) {
               return false;
            } else {
               goalDir.normalize();
               Vector3f side = pole != null && pole.polePoint() != null ? perpendicular(new Vector3f(pole.polePoint()).sub(root), goalDir) : null;
               if (side != null && fullyMovable(tree.joints[rootIndex]) && fullyMovable(tree.joints[elbowIndex])) {
                  boolean wrongSide = false;
                  if (!straight) {
                     Vector3f elbowPerp = perpendicular(new Vector3f(tree.joints[elbowIndex].position).sub(root), goalDir);
                     wrongSide = elbowPerp != null && elbowPerp.dot(side) < 0.0F;
                  }

                  return !straight && !wrongSide ? false : analyticPrePose(tree, e, rootIndex, elbowIndex, goalDir, goalDistance, side, pole.materialUp());
               } else if (!straight) {
                  return false;
               } else if (goalDistance >= reach * 0.999F) {
                  return false;
               } else {
                  Vector3f desiredTip;
                  if (side != null) {
                     desiredTip = new Vector3f(side).negate();
                  } else {
                     Vector3f chainDir = new Vector3f(effector.position).sub(root).normalize();
                     desiredTip = perpendicular(new Vector3f(effector.goal).sub(effector.position), chainDir);
                     if (desiredTip == null) {
                        desiredTip = stablePerpendicular(goalDir).negate();
                     }
                  }

                  IKJoint elbow = tree.joints[elbowIndex];
                  Vector3f lever = new Vector3f(effector.position).sub(elbow.position);
                  if (lever.lengthSquared() < 1.0E-12F) {
                     return false;
                  } else if (fullyMovable(elbow)) {
                     Vector3f bendAxis = new Vector3f(lever).cross(desiredTip);
                     if (bendAxis.lengthSquared() < 1.0E-12F) {
                        return false;
                     } else {
                        bendAxis.normalize();
                        tree.rotateJointWorld(elbowIndex, new Quaternionf().rotationAxis(0.02F, bendAxis.x, bendAxis.y, bendAxis.z));
                        return true;
                     }
                  } else {
                     Vector3f axis = new Vector3f();
                     Vector3f effect = new Vector3f();
                     int best = -1;
                     float bestScore = 0.0F;

                     for (int c = 0; c < 3; c++) {
                        if (!(movableWeight(elbow, c) <= 0.0F)) {
                           float score = tree.channelAxis(elbowIndex, c, axis).cross(lever, effect).dot(desiredTip);
                           if (Math.abs(score) > Math.abs(bestScore)) {
                              best = c;
                              bestScore = score;
                           }
                        }
                     }

                     if (best >= 0 && !(Math.abs(bestScore) < 1.0E-6F)) {
                        IKJoint.set(elbow.angles, best, IKJoint.get(elbow.angles, best) + Math.signum(bestScore) * 0.02F);
                        elbow.clampLimits();
                        tree.forward();
                        return true;
                     } else {
                        return false;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean analyticPrePose(
      IKTree tree, int e, int rootIndex, int elbowIndex, Vector3f goalDir, float goalDistance, Vector3f side, Vector3f materialUp
   ) {
      IKTree.Effector effector = tree.effectors[e];
      Vector3f root = new Vector3f(tree.joints[rootIndex].position);
      Vector3f elbowOffset = new Vector3f(tree.joints[elbowIndex].position).sub(root);
      float a = elbowOffset.length();
      float b = tree.joints[elbowIndex].position.distance(effector.position);
      if (!(a < 1.0E-6F) && !(b < 1.0E-6F) && !(goalDistance < 1.0E-6F)) {
         float cosBeta = Math.min(1.0F, Math.max(-0.5F, (goalDistance * goalDistance + a * a - b * b) / (2.0F * goalDistance * a)));
         float sinBeta = (float)Math.sqrt((double)Math.max(0.0F, 1.0F - cosBeta * cosBeta));
         Vector3f elbowTarget = new Vector3f(goalDir).mul(cosBeta).fma(sinBeta, side);
         tree.rotateJointWorld(rootIndex, new Quaternionf().rotationTo(elbowOffset.div(a), elbowTarget));
         if (materialUp != null) {
            Vector3f up = perpendicular(tree.joints[rootIndex].worldRotation.transform(new Vector3f(materialUp)), elbowTarget);
            Vector3f sidePerp = perpendicular(new Vector3f(side), elbowTarget);
            if (up != null && sidePerp != null) {
               float roll = (float)Math.atan2((double)new Vector3f(up).cross(sidePerp).dot(elbowTarget), (double)up.dot(sidePerp));
               if (Math.abs(roll) >= 1.0E-6F) {
                  tree.rotateJointWorld(rootIndex, new Quaternionf().rotationAxis(roll, elbowTarget.x, elbowTarget.y, elbowTarget.z));
               }
            }
         }

         Vector3f normal = new Vector3f(goalDir).cross(side).normalize();
         int foldable = 0;

         for (int j = elbowIndex; j >= 0; j = j == tree.effectors[e].joint ? -1 : childTowards(tree, j, tree.effectors[e].joint)) {
            if (fullyMovable(tree.joints[j])) {
               foldable++;
            }
         }

         int remaining = foldable;

         for (int jx = elbowIndex; jx >= 0 && remaining > 0; jx = jx == tree.effectors[e].joint ? -1 : childTowards(tree, jx, tree.effectors[e].joint)) {
            if (fullyMovable(tree.joints[jx])) {
               Vector3f pivot = tree.joints[jx].position;
               Vector3f tipDir = new Vector3f(effector.position).sub(pivot);
               Vector3f tipTarget = new Vector3f(effector.goal).sub(pivot);
               if (tipDir.lengthSquared() > 1.0E-12F && tipTarget.lengthSquared() > 1.0E-12F) {
                  float fold = (float)Math.atan2((double)new Vector3f(tipDir).cross(tipTarget).dot(normal), (double)tipDir.dot(tipTarget)) / (float)remaining;
                  if (Math.abs(fold) >= 1.0E-6F) {
                     tree.rotateJointWorld(jx, new Quaternionf().rotationAxis(fold, normal.x, normal.y, normal.z));
                  }
               }

               remaining--;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static IKTreeSolver.PoleBias[] buildBiases(IKTree tree, IKTreeSolver.Pole[] poles) {
      if (poles == null) {
         return null;
      } else {
         List<IKTreeSolver.PoleBias> biases = null;

         for (IKTreeSolver.Pole pole : poles) {
            if (pole != null && pole.polePoint() != null) {
               int e = effectorUnder(tree, pole.rootJoint());
               if (e >= 0) {
                  IKTree.Effector effector = tree.effectors[e];
                  int rootIndex = pole.rootJoint();
                  int elbowIndex = childTowards(tree, rootIndex, effector.joint);
                  if (elbowIndex >= 0 && (!fullyMovable(tree.joints[rootIndex]) || !fullyMovable(tree.joints[elbowIndex]))) {
                     Vector3f root = tree.joints[rootIndex].position;
                     Vector3f goalDir = new Vector3f(effector.goal).sub(root);
                     float goalDistance = goalDir.length();
                     if (!(goalDistance < 1.0E-6F)) {
                        goalDir.div(goalDistance);
                        Vector3f side = perpendicular(new Vector3f(pole.polePoint()).sub(root), goalDir);
                        if (side != null) {
                           int count = 0;

                           for (int j = effector.joint; j != rootIndex; j = tree.parentIndex[j]) {
                              count++;
                           }

                           int[] path = new int[count];
                           int fill = count;

                           for (int j = effector.joint; j != rootIndex; j = tree.parentIndex[j]) {
                              fill--;
                              path[fill] = j;
                           }

                           float totalArc = effector.startPosition.distance(tree.joints[effector.joint].startPosition);

                           for (int k = 0; k < count; k++) {
                              int above = k == 0 ? rootIndex : path[k - 1];
                              totalArc += tree.joints[path[k]].startPosition.distance(tree.joints[above].startPosition);
                           }

                           float arc = 0.0F;

                           for (int k = 0; k < count; k++) {
                              int above = k == 0 ? rootIndex : path[k - 1];
                              arc += tree.joints[path[k]].startPosition.distance(tree.joints[above].startPosition);
                              float b = totalArc - arc;
                              if (!(arc < 1.0E-6F) && !(b < 1.0E-6F)) {
                                 float cosBeta = Math.min(
                                    1.0F, Math.max(-0.5F, (goalDistance * goalDistance + arc * arc - b * b) / (2.0F * goalDistance * arc))
                                 );
                                 float sinBeta = (float)Math.sqrt((double)Math.max(0.0F, 1.0F - cosBeta * cosBeta));
                                 Vector3f target = new Vector3f(root).fma(arc * cosBeta, goalDir).fma(arc * sinBeta, side);
                                 boolean[] moved = new boolean[tree.joints.length];

                                 for (int j = tree.parentIndex[path[k]]; j >= 0; j = tree.parentIndex[j]) {
                                    moved[j] = true;
                                    if (j == rootIndex) {
                                       break;
                                    }
                                 }

                                 if (biases == null) {
                                    biases = new ArrayList<>();
                                 }

                                 biases.add(new IKTreeSolver.PoleBias(path[k], target, 0.25F * effector.weight, 0.05F * arc, moved));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return biases == null ? null : biases.toArray(new IKTreeSolver.PoleBias[0]);
      }
   }

   private static float worstBiasExcess(IKTree tree, IKTreeSolver.PoleBias[] biases) {
      if (biases == null) {
         return 0.0F;
      } else {
         float worst = 0.0F;

         for (IKTreeSolver.PoleBias bias : biases) {
            worst = Math.max(worst, tree.joints[bias.joint()].position.distance(bias.target()) - bias.settle());
         }

         return worst;
      }
   }

   private static boolean fullyMovable(IKJoint joint) {
      for (int c = 0; c < 3; c++) {
         if (joint.locked[c] || joint.limited[c] || joint.weight(c) <= 0.0F) {
            return false;
         }
      }

      return true;
   }

   private static IKTreeSolver.Pole firstPole(IKTreeSolver.Pole[] poles) {
      return poles != null && poles.length != 0 ? poles[0] : null;
   }

   private static int effectorUnder(IKTree tree, int joint) {
      for (int e = 0; e < tree.effectors.length; e++) {
         if (tree.moves(e, joint)) {
            return e;
         }
      }

      return -1;
   }

   private static int childTowards(IKTree tree, int from, int descendant) {
      int j = descendant;
      int previous = -1;

      while (j >= 0 && j != from) {
         previous = j;
         j = tree.parentIndex[j];
      }

      return j == from ? previous : -1;
   }

   private static float largestReach(IKTree tree) {
      float largest = 0.0F;

      for (int e = 0; e < tree.effectors.length; e++) {
         largest = Math.max(largest, tree.reach(e));
      }

      return largest;
   }

   private static float worstOrientation(IKTree tree) {
      float worst = 0.0F;
      Vector3f rotation = new Vector3f();

      for (IKTree.Effector effector : tree.effectors) {
         if (effector.orientGoal != null) {
            worst = Math.max(worst, orientationError(tree, effector, rotation).length());
         }
      }

      return worst;
   }

   private static float worstError(IKTree tree) {
      float worst = 0.0F;

      for (IKTree.Effector effector : tree.effectors) {
         worst = Math.max(worst, effector.position.distance(effector.goal));
      }

      return worst;
   }

   private static float combinedError(IKTree tree, float orientScale, IKTreeSolver.PoleBias[] biases) {
      float sum = 0.0F;
      Vector3f rotation = new Vector3f();

      for (IKTree.Effector effector : tree.effectors) {
         float distance = effector.position.distance(effector.goal) * effector.weight;
         sum += distance * distance;
         if (orientScale > 0.0F && effector.orientGoal != null) {
            orientationError(tree, effector, rotation);
            float turn = rotation.length() * effector.weight * effector.orientWeight * orientScale;
            sum += turn * turn;
         }
      }

      if (biases != null) {
         for (IKTreeSolver.PoleBias bias : biases) {
            float pull = tree.joints[bias.joint()].position.distance(bias.target()) * bias.weight() * orientScale;
            sum += pull * pull;
         }
      }

      return (float)Math.sqrt((double)sum);
   }

   private static Vector3f orientationError(IKTree tree, IKTree.Effector effector, Vector3f dest) {
      Quaternionf delta = new Quaternionf(effector.orientGoal).mul(new Quaternionf(tree.joints[effector.joint].worldRotation).conjugate());
      if (delta.w < 0.0F) {
         delta.set(-delta.x, -delta.y, -delta.z, -delta.w);
      }

      float sine = (float)Math.sqrt((double)Math.max(0.0F, 1.0F - delta.w * delta.w));
      if (sine < 1.0E-6F) {
         return dest.set(delta.x * 2.0F, delta.y * 2.0F, delta.z * 2.0F);
      } else {
         float angle = 2.0F * (float)Math.acos((double)Math.min(1.0F, delta.w));
         return dest.set(delta.x, delta.y, delta.z).mul(angle / sine);
      }
   }

   private static int countColumns(IKTree tree) {
      int columns = 0;

      for (IKJoint joint : tree.joints) {
         for (int c = 0; c < 3; c++) {
            if (movableWeight(joint, c) > 0.0F) {
               columns++;
            }
         }
      }

      return columns;
   }

   private static float movableWeight(IKJoint joint, int axis) {
      return !joint.locked[axis] && (!joint.limited[axis] || !(joint.limitMin[axis] >= joint.limitMax[axis])) ? joint.weight(axis) : 0.0F;
   }

   private static boolean step(IKTree tree, float lambdaSq, float orientScale, IKTreeSolver.PoleBias[] biases) {
      IKJoint[] joints = tree.joints;
      int n = joints.length;
      int k = tree.effectors.length;
      float errorBefore = combinedError(tree, orientScale, biases);
      int[] rowOffset = new int[k];
      int rows = 0;

      for (int e = 0; e < k; e++) {
         rowOffset[e] = rows;
         rows += orientScale > 0.0F && tree.effectors[e].orientGoal != null ? 6 : 3;
      }

      int[] biasOffset = null;
      if (biases != null) {
         biasOffset = new int[biases.length];

         for (int p = 0; p < biases.length; p++) {
            biasOffset[p] = rows;
            rows += 3;
         }
      }

      float[] b = new float[rows];
      Vector3f rotation = new Vector3f();

      for (int e = 0; e < k; e++) {
         IKTree.Effector effector = tree.effectors[e];
         int at = rowOffset[e];
         b[at] = effector.weight * (effector.goal.x - effector.position.x);
         b[at + 1] = effector.weight * (effector.goal.y - effector.position.y);
         b[at + 2] = effector.weight * (effector.goal.z - effector.position.z);
         if (orientScale > 0.0F && effector.orientGoal != null) {
            orientationError(tree, effector, rotation).mul(effector.weight * effector.orientWeight * orientScale);
            b[at + 3] = rotation.x;
            b[at + 4] = rotation.y;
            b[at + 5] = rotation.z;
         }
      }

      if (biases != null) {
         for (int p = 0; p < biases.length; p++) {
            IKTreeSolver.PoleBias bias = biases[p];
            Vector3f pivot = tree.joints[bias.joint()].position;
            float pull = bias.weight() * orientScale;
            int at = biasOffset[p];
            b[at] = pull * (bias.target().x - pivot.x);
            b[at + 1] = pull * (bias.target().y - pivot.y);
            b[at + 2] = pull * (bias.target().z - pivot.z);
         }
      }

      float[] columns = new float[n * 3 * rows];
      boolean[] frozen = new boolean[n * 3];
      Vector3f axis = new Vector3f();
      Vector3f lever = new Vector3f();

      for (int i = 0; i < n; i++) {
         IKJoint joint = joints[i];

         for (int c = 0; c < 3; c++) {
            float w = movableWeight(joint, c);
            if (w <= 0.0F) {
               frozen[i * 3 + c] = true;
            } else {
               tree.channelAxis(i, c, axis);
               int at = (i * 3 + c) * rows;

               for (int ex = 0; ex < k; ex++) {
                  if (tree.moves(ex, i)) {
                     IKTree.Effector effector = tree.effectors[ex];
                     int offset = at + rowOffset[ex];
                     lever.set(effector.position).sub(joint.position);
                     axis.cross(lever, lever).mul(w * effector.weight);
                     columns[offset] = lever.x;
                     columns[offset + 1] = lever.y;
                     columns[offset + 2] = lever.z;
                     if (orientScale > 0.0F && effector.orientGoal != null) {
                        float scale = w * effector.weight * effector.orientWeight * orientScale;
                        columns[offset + 3] = axis.x * scale;
                        columns[offset + 4] = axis.y * scale;
                        columns[offset + 5] = axis.z * scale;
                     }
                  }
               }

               if (biases != null) {
                  for (int p = 0; p < biases.length; p++) {
                     IKTreeSolver.PoleBias bias = biases[p];
                     if (bias.moved()[i]) {
                        int offset = at + biasOffset[p];
                        lever.set(tree.joints[bias.joint()].position).sub(joint.position);
                        axis.cross(lever, lever).mul(w * bias.weight() * orientScale);
                        columns[offset] = lever.x;
                        columns[offset + 1] = lever.y;
                        columns[offset + 2] = lever.z;
                     }
                  }
               }
            }
         }
      }

      float[] saved = new float[n * 3];

      for (int i = 0; i < n; i++) {
         for (int cx = 0; cx < 3; cx++) {
            saved[i * 3 + cx] = IKJoint.get(joints[i].angles, cx);
         }
      }

      float[] deltas = solveDeltas(tree, columns, frozen, b, lambdaSq);
      if (deltas == null) {
         return false;
      } else {
         float largest = applyDeltas(tree, deltas, 1.0F);
         tree.forward();
         if (combinedError(tree, orientScale, biases) <= errorBefore) {
            return largest > 1.0E-6F;
         } else {
            boolean cut = false;

            for (int i = 0; i < n; i++) {
               for (int cx = 0; cx < 3; cx++) {
                  int at = i * 3 + cx;
                  if (!frozen[at] && deltas[at] != 0.0F && Math.abs(IKJoint.get(joints[i].angles, cx) - (saved[at] + deltas[at])) > 1.0E-7F) {
                     frozen[at] = true;
                     cut = true;
                  }
               }
            }

            restoreAngles(tree, saved);
            if (cut) {
               deltas = solveDeltas(tree, columns, frozen, b, lambdaSq);
               if (deltas != null) {
                  largest = applyDeltas(tree, deltas, 1.0F);
                  tree.forward();
                  if (combinedError(tree, orientScale, biases) <= errorBefore) {
                     return largest > 1.0E-6F;
                  }

                  restoreAngles(tree, saved);
               }
            }

            if (deltas != null) {
               float scale = 0.5F;

               for (int attempt = 0; attempt < 6; attempt++) {
                  largest = applyDeltas(tree, deltas, scale);
                  tree.forward();
                  if (combinedError(tree, orientScale, biases) <= errorBefore) {
                     return largest > 1.0E-6F;
                  }

                  restoreAngles(tree, saved);
                  scale *= 0.5F;
               }
            }

            tree.forward();
            return false;
         }
      }
   }

   private static float[] solveDeltas(IKTree tree, float[] columns, boolean[] frozen, float[] b, float lambdaSq) {
      IKJoint[] joints = tree.joints;
      int n = joints.length;
      int rows = b.length;
      float[] a = new float[rows * rows];

      for (int r = 0; r < rows; r++) {
         a[r * rows + r] = lambdaSq;
      }

      for (int at = 0; at < n * 3; at++) {
         if (!frozen[at]) {
            int base = at * rows;

            for (int r = 0; r < rows; r++) {
               float cr = columns[base + r];
               if (cr != 0.0F) {
                  for (int s = r; s < rows; s++) {
                     a[r * rows + s] = a[r * rows + s] + cr * columns[base + s];
                  }
               }
            }
         }
      }

      float[] y = solveCholesky(a, b, rows);
      if (y == null) {
         return null;
      } else {
         float[] deltas = new float[n * 3];
         float largest = 0.0F;

         for (int i = 0; i < n; i++) {
            IKJoint joint = joints[i];

            for (int c = 0; c < 3; c++) {
               int atx = i * 3 + c;
               if (!frozen[atx]) {
                  float w = movableWeight(joint, c);
                  float delta = 0.0F;
                  int base = atx * rows;

                  for (int rx = 0; rx < rows; rx++) {
                     delta += columns[base + rx] * y[rx];
                  }

                  deltas[atx] = w * delta;
                  largest = Math.max(largest, Math.abs(deltas[atx]));
               }
            }
         }

         if (largest > 0.35F) {
            float scale = 0.35F / largest;

            for (int atx = 0; atx < n * 3; atx++) {
               deltas[atx] *= scale;
            }
         }

         return deltas;
      }
   }

   private static float[] solveCholesky(float[] a, float[] b, int size) {
      for (int i = 0; i < size; i++) {
         for (int j = 0; j <= i; j++) {
            float sum = a[Math.min(i, j) * size + Math.max(i, j)];

            for (int m = 0; m < j; m++) {
               sum -= a[i * size + m] * a[j * size + m];
            }

            if (i == j) {
               if (sum <= 0.0F) {
                  return null;
               }

               a[i * size + i] = (float)Math.sqrt((double)sum);
            } else {
               a[i * size + j] = sum / a[j * size + j];
            }
         }
      }

      float[] y = new float[size];

      for (int i = 0; i < size; i++) {
         float sum = b[i];

         for (int m = 0; m < i; m++) {
            sum -= a[i * size + m] * y[m];
         }

         y[i] = sum / a[i * size + i];
      }

      for (int i = size - 1; i >= 0; i--) {
         float sum = y[i];

         for (int m = i + 1; m < size; m++) {
            sum -= a[m * size + i] * y[m];
         }

         y[i] = sum / a[i * size + i];
      }

      return y;
   }

   private static float applyDeltas(IKTree tree, float[] deltas, float scale) {
      float largest = 0.0F;

      for (int i = 0; i < tree.joints.length; i++) {
         IKJoint joint = tree.joints[i];

         for (int c = 0; c < 3; c++) {
            float delta = deltas[i * 3 + c] * scale;
            if (delta != 0.0F) {
               largest = Math.max(largest, Math.abs(delta));
               IKJoint.set(joint.angles, c, IKJoint.get(joint.angles, c) + delta);
            }
         }

         joint.clampLimits();
      }

      return largest;
   }

   private static void restoreAngles(IKTree tree, float[] saved) {
      for (int i = 0; i < tree.joints.length; i++) {
         IKJoint joint = tree.joints[i];

         for (int c = 0; c < 3; c++) {
            IKJoint.set(joint.angles, c, saved[i * 3 + c]);
         }
      }
   }

   private static Vector3f perpendicular(Vector3f v, Vector3f axis) {
      v.fma(-v.dot(axis), axis);
      return v.lengthSquared() < 1.0E-12F ? null : v.normalize();
   }

   private static Vector3f stablePerpendicular(Vector3f dir) {
      Vector3f perp = new Vector3f(dir).cross(0.0F, 0.0F, 1.0F);
      if (perp.lengthSquared() < 1.0E-12F) {
         perp.set(dir).cross(0.0F, 1.0F, 0.0F);
      }

      return perp.normalize();
   }

   @Environment(EnvType.CLIENT)
   public static record Params(int maxIterations, float tolerance, float dampingRatio) {
      public static final IKTreeSolver.Params DEFAULT = new IKTreeSolver.Params(64, 1.0E-4F, 0.1F);
   }

   @Environment(EnvType.CLIENT)
   public static record Pole(int rootJoint, Vector3f polePoint, float poleAngle, Vector3f materialUp) {
   }

   @Environment(EnvType.CLIENT)
   private static record PoleBias(int joint, Vector3f target, float weight, float settle, boolean[] moved) {
   }

   @Environment(EnvType.CLIENT)
   public static record Result(boolean reached, float error, int iterations, float alignDeg, boolean broke, boolean stalled, float poleTwistDeg) {
   }
}
