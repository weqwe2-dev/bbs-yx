package mchorse.bbs_mod.cubic.ik;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.model.bobj.BOBJModel;
import mchorse.bbs_mod.cubic.render.CubicRenderer;
import mchorse.bbs_mod.cubic.render.ModelRotationBlender;
import mchorse.bbs_mod.utils.joml.Matrices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
final class ClassicLimbSolver {
   private static final float EPS = 1.0E-6F;
   private static final float REACH_LIMIT = 1.0F;

   private ClassicLimbSolver() {
   }

   static boolean eligible(List<String> workIds) {
      return workIds != null && workIds.size() == 3;
   }

   static boolean apply(
      IModel model,
      List<String> workIds,
      Map<String, CubicRenderer.PivotFrame> frames,
      Vector3f target,
      Quaternionf tipTarget,
      Vector3f polePoint,
      float poleAngle,
      float softness,
      float weight,
      boolean stretch,
      boolean squash
   ) {
      IKRig rig = IKRig.of(model);
      if (eligible(workIds) && rig != null) {
         List<Vector3f> positions = new ArrayList<>(workIds.size());
         Quaternionf rootParentRotation = null;

         for (String id : workIds) {
            CubicRenderer.PivotFrame frame = frames.get(id);
            if (frame == null) {
               return false;
            }

            positions.add(new Vector3f(frame.position()));
            if (rootParentRotation == null) {
               rootParentRotation = new Quaternionf(frame.parentRotation());
            }
         }

         float total = positions.get(0).distance((Vector3fc)positions.get(1)) + positions.get(1).distance((Vector3fc)positions.get(2));
         if (total <= 1.0E-6F) {
            return false;
         } else {
            float tipLength = positions.get(1).distance((Vector3fc)positions.get(2));
            Vector3f root = new Vector3f((Vector3fc)positions.get(0));
            Vector3f goal = clampReach(root, target, total, softness);
            Vector3f hinge = liveBendNormal(positions);
            if (hinge == null) {
               hinge = restBendNormal(model, workIds, rootParentRotation);
            }

            if (hinge == null) {
               Vector3f limb = new Vector3f((Vector3fc)positions.get(2)).sub((Vector3fc)positions.get(0));
               hinge = normalize(limb) ? sideAxis(limb) : null;
            }

            solveTwoBone(positions, root, goal);
            Vector3f bendSeed = orientBend(positions, hinge, polePoint, poleAngle);
            Vector3f stretchGap = null;
            if (stretch || squash) {
               Vector3f tip = reachedTip(positions, tipLength);
               Vector3f gap = new Vector3f(target).sub(tip);
               Vector3f radial = new Vector3f(tip).sub((Vector3fc)positions.get(0));
               boolean shortfall = radial.lengthSquared() < 1.0E-12F || gap.dot(radial) >= 0.0F;
               if (gap.lengthSquared() > 1.0E-12F && (shortfall ? stretch : squash)) {
                  stretchGap = gap.mul(weight);
               }
            }

            rig.buildChainOrientations(workIds, positions, rootParentRotation, weight, tipTarget, stretchGap, bendSeed);
            return true;
         }
      } else {
         return false;
      }
   }

   private static Vector3f clampReach(Vector3f root, Vector3f target, float total, float softness) {
      Vector3f goal = new Vector3f(target);
      float dist = root.distance(target);
      if (dist < 1.0E-6F) {
         return goal;
      } else {
         Vector3f dir = new Vector3f(target).sub(root).div(dist);
         if (softness > 1.0E-6F) {
            float soft = Math.min(softness, 1.0F) * total;
            float da = total - soft;
            if (dist > da) {
               float eff = total - soft * (float)Math.exp((double)(-(dist - da) / soft));
               goal.set(root).fma(Math.min(eff, total * 1.0F), dir);
            }
         } else if (dist > total * 1.0F) {
            goal.set(root).fma(total * 1.0F, dir);
         }

         return goal;
      }
   }

   private static void solveTwoBone(List<Vector3f> p, Vector3f root, Vector3f goal) {
      float l1 = root.distance((Vector3fc)p.get(1));
      float l2 = p.get(1).distance((Vector3fc)p.get(2));
      Vector3f dir = new Vector3f(goal).sub(root);
      float dist = dir.length();
      if (!(dist < 1.0E-6F)) {
         dir.div(dist);
         float cosA = (l1 * l1 + dist * dist - l2 * l2) / (2.0F * l1 * dist);
         cosA = Math.max(-1.0F, Math.min(1.0F, cosA));
         float sinA = (float)Math.sqrt((double)Math.max(0.0F, 1.0F - cosA * cosA));
         Vector3f bend = perpendicular(root, p.get(1), goal);
         if (bend == null) {
            bend = new Vector3f();
            anyPerpendicular(dir, bend);
         }

         p.get(1).set(root).fma(l1 * cosA, dir).fma(l1 * sinA, bend);
         p.get(2).set(goal);
      }
   }

   private static Vector3f reachedTip(List<Vector3f> p, float tipLength) {
      Vector3f dir = new Vector3f((Vector3fc)p.get(2)).sub((Vector3fc)p.get(1));
      return normalize(dir) ? new Vector3f((Vector3fc)p.get(1)).fma(tipLength, dir) : new Vector3f((Vector3fc)p.get(2));
   }

   private static Vector3f orientBend(List<Vector3f> p, Vector3f hinge, Vector3f polePoint, float poleAngle) {
      Vector3f root = p.get(0);
      Vector3f axis = new Vector3f((Vector3fc)p.get(2)).sub(root);
      if (!normalize(axis)) {
         return null;
      } else {
         Vector3f desired = new Vector3f();
         if (polePoint != null) {
            desired.set(polePoint).sub(root);
            if (!project(desired, axis)) {
               return null;
            }
         } else {
            if (hinge == null) {
               return null;
            }

            desired.set(axis).cross(hinge);
            if (!project(desired, axis)) {
               return null;
            }
         }

         if (poleAngle != 0.0F) {
            new Quaternionf().fromAxisAngleRad(axis.x, axis.y, axis.z, poleAngle).transform(desired);
         }

         Vector3f current = new Vector3f((Vector3fc)p.get(1)).sub(root);
         if (project(current, axis)) {
            float theta = signedAngle(current, desired, axis);
            if (Math.abs(theta) >= 1.0E-6F) {
               Quaternionf q = new Quaternionf().fromAxisAngleRad(axis.x, axis.y, axis.z, theta);
               Vector3f rel = new Vector3f((Vector3fc)p.get(1)).sub(root);
               q.transform(rel);
               p.get(1).set(root).add(rel);
            }
         }

         Vector3f normal = new Vector3f(desired).cross(axis);
         return normalize(normal) ? normal : null;
      }
   }

   private static Vector3f liveBendNormal(List<Vector3f> p) {
      Vector3f a = p.get(0);
      Vector3f normal = new Vector3f((Vector3fc)p.get(1)).sub(a).cross(new Vector3f((Vector3fc)p.get(2)).sub(a));
      return normalize(normal) ? normal : null;
   }

   private static Vector3f restBendNormal(IModel model, List<String> chainIds, Quaternionf rootParentRotation) {
      Vector3f a = restDirection(model, chainIds, 0);
      Vector3f b = restDirection(model, chainIds, 1);
      if (a != null && b != null) {
         Vector3f normal = new Vector3f(a).cross(b);
         return normal.lengthSquared() < 1.0E-12F ? null : rootParentRotation.transform(normal.normalize());
      } else {
         return null;
      }
   }

   private static Vector3f sideAxis(Vector3f axis) {
      Vector3f side = new Vector3f(axis).cross(0.0F, 0.0F, 1.0F);
      if (normalize(side)) {
         return side;
      } else {
         side = new Vector3f(axis).cross(0.0F, 1.0F, 0.0F);
         return normalize(side) ? side : null;
      }
   }

   static void buildChainOrientations(
      Model model,
      List<String> chainIds,
      List<Vector3f> solved,
      Quaternionf rootParentRotation,
      float weight,
      Quaternionf tipTarget,
      Vector3f stretchGap,
      Vector3f bendSeed
   ) {
      int bones = chainIds.size() - 1;
      Vector3f[] restDir = new Vector3f[bones];
      Vector3f[] segWorld = new Vector3f[bones];

      for (int i = 0; i < bones; i++) {
         Vector3f seg = new Vector3f((Vector3fc)solved.get(i + 1)).sub((Vector3fc)solved.get(i));
         restDir[i] = restDirection(model, chainIds, i);
         if (restDir[i] == null || seg.lengthSquared() < 1.0E-12F) {
            return;
         }

         segWorld[i] = seg.normalize();
      }

      int reach = stretchGap == null ? -1 : lastGeometryIndex(model, chainIds);
      float reachTotal = 0.0F;

      for (int i = 0; i < reach; i++) {
         reachTotal += solved.get(i).distance((Vector3fc)solved.get(i + 1));
      }

      boolean doStretch = stretchGap != null && reach >= 1 && reachTotal > 1.0E-6F;
      boolean rootStretch = stretchGap != null && reach == 0;
      Vector3f[] restNormal = transportNormals(restDir, null);
      Vector3f[] solvedNormal = transportNormals(segWorld, bendSeed);
      Quaternionf parentWorld = new Quaternionf(rootParentRotation);

      for (int i = 0; i < bones; i++) {
         ModelGroup bone = model.getGroup(chainIds.get(i));
         if (bone == null) {
            return;
         }

         Quaternionf invParent = new Quaternionf(parentWorld).conjugate();
         Vector3f segLocal = invParent.transform(new Vector3f(segWorld[i]));
         Vector3f normalLocal = invParent.transform(new Vector3f(solvedNormal[i]));
         Quaternionf localRot = Matrices.orientMirroredX(restDir[i], restNormal[i], segLocal, normalLocal);
         Quaternionf oriented = weight >= 0.999999F ? new Quaternionf(localRot) : bone.evaluatedRotation().slerp(localRot, weight);
         bone.orient = oriented;
         if (doStretch && i >= 1 && i <= reach) {
            bone.offset = stretchOffset(stretchGap, solved.get(i - 1).distance((Vector3fc)solved.get(i)), reachTotal, parentWorld);
         } else if (rootStretch && i == 0) {
            bone.offset = stretchOffset(stretchGap, 1.0F, 1.0F, parentWorld);
         }

         parentWorld.mul(oriented);
      }

      ModelGroup tip = model.getGroup(chainIds.get(chainIds.size() - 1));
      if (tip != null) {
         if (doStretch && bones <= reach) {
            tip.offset = stretchOffset(stretchGap, solved.get(bones - 1).distance((Vector3fc)solved.get(bones)), reachTotal, parentWorld);
         }

         if (tipTarget != null) {
            Quaternionf tipLocal = new Quaternionf(parentWorld).conjugate().mul(tipTarget);
            tip.orient = weight >= 0.999999F ? tipLocal : tip.evaluatedRotation().slerp(tipLocal, weight);
         }
      }
   }

   static void buildChainOrientationsBobj(
      BOBJModel model,
      List<String> chainIds,
      List<Vector3f> solved,
      Quaternionf rootParentRotation,
      float weight,
      Quaternionf tipTarget,
      Vector3f stretchGap,
      Vector3f bendSeed
   ) {
      int bones = chainIds.size() - 1;
      Map<String, BOBJBone> bonesMap = model.getArmature().bones;
      BOBJBone[] chainBones = new BOBJBone[bones];
      Vector3f[] restDir = new Vector3f[bones];
      Quaternionf[] relRot = new Quaternionf[bones];
      Vector3f[] segWorld = new Vector3f[bones];

      for (int i = 0; i < bones; i++) {
         BOBJBone bone = bonesMap.get(chainIds.get(i));
         Vector3f seg = new Vector3f((Vector3fc)solved.get(i + 1)).sub((Vector3fc)solved.get(i));
         restDir[i] = restDirection(model, chainIds, i);
         if (bone == null || restDir[i] == null || seg.lengthSquared() < 1.0E-12F) {
            return;
         }

         chainBones[i] = bone;
         relRot[i] = bone.relBoneMat.getNormalizedRotation(new Quaternionf());
         segWorld[i] = seg.normalize();
      }

      Quaternionf[] restFrame = new Quaternionf[bones];
      restFrame[0] = new Quaternionf(rootParentRotation);

      for (int i = 1; i < bones; i++) {
         restFrame[i] = new Quaternionf(restFrame[i - 1]).mul(relRot[i]);
      }

      Vector3f[] restDirWorld = new Vector3f[bones];

      for (int i = 0; i < bones; i++) {
         restDirWorld[i] = restFrame[i].transform(new Vector3f(restDir[i]));
      }

      Vector3f[] restNormalWorld = transportNormals(restDirWorld, null);
      Vector3f[] solvedNormalWorld = transportNormals(segWorld, bendSeed);
      Quaternionf originRot = new Quaternionf(rootParentRotation);

      for (int i = 0; i < bones; i++) {
         Quaternionf invOrigin = new Quaternionf(originRot).conjugate();
         Vector3f segLocal = invOrigin.transform(new Vector3f(segWorld[i]));
         Vector3f normalLocal = invOrigin.transform(new Vector3f(solvedNormalWorld[i]));
         Vector3f restNormalLocal = new Quaternionf(restFrame[i]).conjugate().transform(new Vector3f(restNormalWorld[i]));
         Quaternionf localRot = Matrices.orientMirroredX(restDir[i], restNormalLocal, segLocal, normalLocal);
         Quaternionf oriented = weight >= 0.999999F ? new Quaternionf(localRot) : chainBones[i].evaluatedRotation().slerp(localRot, weight);
         chainBones[i].orient = oriented;
         if (i + 1 < bones) {
            originRot.mul(oriented).mul(relRot[i + 1]);
         }
      }

      if (tipTarget != null) {
         BOBJBone tip = bonesMap.get(chainIds.get(chainIds.size() - 1));
         if (tip != null) {
            Quaternionf tipRelRot = tip.relBoneMat.getNormalizedRotation(new Quaternionf());
            Quaternionf tipParent = new Quaternionf(originRot).mul(chainBones[bones - 1].orient).mul(tipRelRot);
            Quaternionf tipLocal = tipParent.conjugate().mul(tipTarget);
            tip.orient = weight >= 0.999999F ? new Quaternionf(tipLocal) : tip.evaluatedRotation().slerp(tipLocal, weight);
         }
      }

      if (stretchGap != null) {
         stretchBobj(model, bonesMap, chainIds, solved, stretchGap);
      }
   }

   private static Vector3f[] transportNormals(Vector3f[] dirs, Vector3f seedHint) {
      int m = dirs.length;
      Vector3f[] normals = new Vector3f[m];
      Vector3f seed = m >= 2 ? new Vector3f(dirs[0]).cross(dirs[1]) : new Vector3f();
      if (seed.lengthSquared() < 1.0E-10F) {
         Vector3f hint = seedHint == null ? null : perpendicularTo(seedHint, dirs[0]);
         normals[0] = hint != null ? hint : stablePerpendicular(dirs[0]);
      } else {
         normals[0] = seed.normalize();
      }

      for (int i = 1; i < m; i++) {
         Vector3f n = new Quaternionf().rotationTo(dirs[i - 1], dirs[i]).transform(new Vector3f(normals[i - 1]));
         normals[i] = n.normalize();
      }

      return normals;
   }

   private static Vector3f stretchOffset(Vector3f gap, float segLength, float total, Quaternionf parentWorld) {
      Vector3f share = new Vector3f(gap).mul(segLength / total);
      return new Quaternionf(parentWorld).conjugate().transform(share);
   }

   private static int lastGeometryIndex(Model model, List<String> chainIds) {
      for (int i = chainIds.size() - 1; i >= 0; i--) {
         ModelGroup bone = model.getGroup(chainIds.get(i));
         if (bone != null && (!bone.cubes.isEmpty() || !bone.meshes.isEmpty())) {
            return i;
         }
      }

      return chainIds.size() - 1;
   }

   private static void stretchBobj(BOBJModel model, Map<String, BOBJBone> bonesMap, List<String> chainIds, List<Vector3f> solved, Vector3f gap) {
      int joints = chainIds.size();
      int reach = lastInfluenceIndex(model, bonesMap, chainIds);
      float reachTotal = 0.0F;

      for (int i = 0; i < reach; i++) {
         reachTotal += solved.get(i).distance((Vector3fc)solved.get(i + 1));
      }

      if (reach == 0) {
         BOBJBone root = bonesMap.get(chainIds.get(0));
         if (root != null) {
            root.offset = new Vector3f(gap);
         }
      } else if (!(reachTotal <= 1.0E-6F)) {
         float arclen = 0.0F;

         for (int i = 1; i < joints; i++) {
            arclen += solved.get(i - 1).distance((Vector3fc)solved.get(i));
            BOBJBone bone = bonesMap.get(chainIds.get(i));
            if (bone != null) {
               bone.offset = new Vector3f(gap).mul(Math.min(arclen / reachTotal, 1.0F));
            }
         }
      }
   }

   private static int lastInfluenceIndex(BOBJModel model, Map<String, BOBJBone> bonesMap, List<String> chainIds) {
      for (int i = chainIds.size() - 1; i >= 0; i--) {
         BOBJBone bone = bonesMap.get(chainIds.get(i));
         if (bone != null && model.boneDeformsMesh(bone.index)) {
            return i;
         }
      }

      return chainIds.size() - 1;
   }

   private static Vector3f restDirection(IModel model, List<String> chainIds, int i) {
      IKRig rig = IKRig.of(model);
      return rig == null ? null : rig.restDirection(chainIds, i);
   }

   static Vector3f cubicRestDirection(Model model, List<String> chainIds, int i) {
      ModelGroup bone = model.getGroup(chainIds.get(i));
      ModelGroup child = model.getGroup(chainIds.get(i + 1));
      return bone != null && child != null ? normalizeRest(new Vector3f(child.initial.translate).sub(bone.initial.translate)) : null;
   }

   static Vector3f bobjRestDirection(BOBJModel model, List<String> chainIds, int i) {
      BOBJBone bone = model.getArmature().bones.get(chainIds.get(i));
      BOBJBone child = model.getArmature().bones.get(chainIds.get(i + 1));
      return bone == null ? null : normalizeRest(ModelRotationBlender.getBobjRestDirection(model, bone, child, chainIds, i));
   }

   private static Vector3f normalizeRest(Vector3f restDir) {
      if (restDir.lengthSquared() < 1.0E-12F) {
         restDir.set(0.0F, -1.0F, 0.0F);
      }

      restDir.normalize();
      return restDir;
   }

   private static Vector3f stablePerpendicular(Vector3f dir) {
      Vector3f perp = new Vector3f(dir).cross(0.0F, 0.0F, 1.0F);
      if (perp.lengthSquared() < 1.0E-12F) {
         perp.set(dir).cross(0.0F, 1.0F, 0.0F);
      }

      return perp.normalize();
   }

   private static Vector3f perpendicularTo(Vector3f v, Vector3f axis) {
      Vector3f out = new Vector3f(v);
      float dot = out.dot(axis);
      out.x = out.x - axis.x * dot;
      out.y = out.y - axis.y * dot;
      out.z = out.z - axis.z * dot;
      return out.lengthSquared() < 1.0E-12F ? null : out.normalize();
   }

   private static Vector3f perpendicular(Vector3f a, Vector3f b, Vector3f c) {
      Vector3f axis = new Vector3f(c).sub(a);
      if (!normalize(axis)) {
         return null;
      } else {
         Vector3f out = new Vector3f(b).sub(a);
         return project(out, axis) ? out : null;
      }
   }

   private static void anyPerpendicular(Vector3f axis, Vector3f out) {
      Vector3f ref = Math.abs(axis.x) < 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
      out.set(axis).cross(ref);
      if (!normalize(out)) {
         out.set(0.0F, 1.0F, 0.0F);
      }
   }

   private static float signedAngle(Vector3f from, Vector3f to, Vector3f axis) {
      Vector3f cross = new Vector3f(from).cross(to);
      float sin = axis.dot(cross);
      float cos = from.dot(to);
      return (float)Math.atan2((double)sin, (double)cos);
   }

   private static boolean project(Vector3f v, Vector3f axis) {
      float dot = v.dot(axis);
      v.x = v.x - axis.x * dot;
      v.y = v.y - axis.y * dot;
      v.z = v.z - axis.z * dot;
      return normalize(v);
   }

   private static boolean normalize(Vector3f v) {
      float lenSq = v.lengthSquared();
      if (lenSq <= 1.0E-12F) {
         return false;
      } else {
         v.mul(1.0F / (float)Math.sqrt((double)lenSq));
         return true;
      }
   }
}
