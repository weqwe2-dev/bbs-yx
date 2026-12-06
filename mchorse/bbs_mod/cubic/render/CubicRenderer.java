package mchorse.bbs_mod.cubic.render;

import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.utils.joml.Matrices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class CubicRenderer {
   private static final float EPS = 1.0E-6F;

   public static boolean processRenderModel(ICubicRenderer renderProcessor, class_287 builder, class_4587 stack, Model model) {
      for (ModelGroup group : model.topGroups) {
         if (processRenderRecursively(renderProcessor, builder, stack, model, group)) {
            return true;
         }
      }

      return false;
   }

   private static boolean processRenderRecursively(ICubicRenderer renderProcessor, class_287 builder, class_4587 stack, Model model, ModelGroup group) {
      stack.method_22903();
      renderProcessor.applyGroupTransformations(stack, group);
      if (group.isVisible() && renderProcessor.renderGroup(builder, stack, group, model)) {
         stack.method_22909();
         return true;
      } else {
         for (ModelGroup childGroup : group.children) {
            if (processRenderRecursively(renderProcessor, builder, stack, model, childGroup)) {
               stack.method_22909();
               return true;
            }
         }

         stack.method_22909();
         return false;
      }
   }

   public static void collectPivotFrames(Model model, Set<String> wanted, Map<String, CubicRenderer.PivotFrame> out) {
      collectPivotFrames(model, wanted, out, null, false);
   }

   public static void collectPivotFrames(Model model, Set<String> wanted, Map<String, CubicRenderer.PivotFrame> out, Matrix4f baseTransform) {
      collectPivotFrames(model, wanted, out, baseTransform, false);
   }

   public static void collectPivotFrames(
      Model model, Set<String> wanted, Map<String, CubicRenderer.PivotFrame> out, Matrix4f baseTransform, boolean applyStretch
   ) {
      if (model != null && wanted != null && !wanted.isEmpty() && out != null) {
         class_4587 stack = new class_4587();
         if (baseTransform != null) {
            Vector3f t = baseTransform.getTranslation(new Vector3f());
            Quaternionf r = baseTransform.getUnnormalizedRotation(new Quaternionf());
            Matrix4f rigid = new Matrix4f().rotation(r).setTranslation(t);
            stack.method_23760().method_23761().set(rigid);
         }

         for (ModelGroup group : model.topGroups) {
            collectPivotFramesRec(stack, group, wanted, out, applyStretch);
         }
      }
   }

   private static void collectPivotFramesRec(
      class_4587 stack, ModelGroup group, Set<String> wanted, Map<String, CubicRenderer.PivotFrame> out, boolean applyStretch
   ) {
      stack.method_22903();
      if (applyStretch) {
         ICubicRenderer.offsetGroup(stack, group);
      }

      ICubicRenderer.translateGroup(stack, group);
      ICubicRenderer.moveToGroupPivot(stack, group);
      boolean store = wanted.contains(group.id);
      Vector3f pos;
      Quaternionf parentRot;
      Vector3f scale;
      if (store) {
         Matrix4f mat = stack.method_23760().method_23761();
         pos = mat.getTranslation(new Vector3f());
         parentRot = mat.getUnnormalizedRotation(new Quaternionf());
         scale = mat.getScale(new Vector3f());
      } else {
         pos = null;
         parentRot = null;
         scale = null;
      }

      ICubicRenderer.rotateGroup(stack, group);
      if (store) {
         Matrix4f mat = stack.method_23760().method_23761();
         Quaternionf worldRot = mat.getUnnormalizedRotation(new Quaternionf());
         out.put(group.id, new CubicRenderer.PivotFrame(pos, parentRot, worldRot, scale));
      }

      ICubicRenderer.scaleGroup(stack, group);
      ICubicRenderer.moveBackFromGroupPivot(stack, group);

      for (ModelGroup child : group.children) {
         collectPivotFramesRec(stack, child, wanted, out, applyStretch);
      }

      stack.method_22909();
   }

   public static void applyRotations(Model model, Quaternionf rootParentRotation, List<String> ids, Vector3f[] positions, float weight) {
      if (model != null && rootParentRotation != null && ids != null && positions != null && !ids.isEmpty() && positions.length >= 2) {
         Quaternionf parentWorld = new Quaternionf(rootParentRotation);
         int boneCount = ids.size();
         boolean hasTip = positions.length >= boneCount + 1;
         int rotCount = boneCount - 1 + (hasTip ? 1 : 0);

         for (int i = 0; i < rotCount; i++) {
            ModelGroup bone = model.getGroup(ids.get(i));
            ModelGroup child = i + 1 < boneCount ? model.getGroup(ids.get(i + 1)) : null;
            if (bone == null) {
               return;
            }

            Vector3f restDirLocal;
            if (child != null) {
               restDirLocal = new Vector3f(child.initial.translate).sub(bone.initial.translate).mul(0.0625F);
            } else if (boneCount >= 2) {
               ModelGroup parent = model.getGroup(ids.get(i - 1));
               if (parent == null) {
                  return;
               }

               restDirLocal = new Vector3f(bone.initial.translate).sub(parent.initial.translate).mul(0.0625F);
            } else if (bone.children != null && !bone.children.isEmpty()) {
               ModelGroup firstChild = bone.children.get(0);
               restDirLocal = new Vector3f(firstChild.initial.translate).sub(bone.initial.translate).mul(0.0625F);
            } else {
               restDirLocal = new Vector3f(0.0F, -1.0F, 0.0F);
            }

            Vector3f desiredDirWorld = new Vector3f(positions[i + 1]).sub(positions[i]);
            if (!(restDirLocal.lengthSquared() < 1.0E-12F) && !(desiredDirWorld.lengthSquared() < 1.0E-12F)) {
               restDirLocal.normalize();
               desiredDirWorld.normalize();
               Quaternionf invParent = new Quaternionf(parentWorld).invert();
               Vector3f desiredDirLocal = new Vector3f(desiredDirWorld);
               invParent.transform(desiredDirLocal);
               if (!(desiredDirLocal.lengthSquared() < 1.0E-12F)) {
                  desiredDirLocal.normalize();
                  Quaternionf base = bone.evaluatedRotation();
                  Quaternionf localRot = Matrices.fromToMirroredX(restDirLocal, desiredDirLocal);
                  localRot.mul(Matrices.twistAbout(base, restDirLocal));
                  Quaternionf applied = weight >= 0.999999F ? localRot : new Quaternionf(base).slerp(localRot, weight);
                  bone.orient = applied;
                  parentWorld.mul(applied);
               }
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static record PivotFrame(Vector3f position, Quaternionf parentRotation, Quaternionf worldRotation, Vector3f scale) {
   }
}
