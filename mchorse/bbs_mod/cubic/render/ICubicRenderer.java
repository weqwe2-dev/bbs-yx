package mchorse.bbs_mod.cubic.render;

import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_4587;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public interface ICubicRenderer {
   static void offsetGroup(class_4587 stack, ModelGroup group) {
      Vector3f offset = group.offset;
      if (offset != null) {
         stack.method_46416(offset.x, offset.y, offset.z);
      }
   }

   static void translateGroup(class_4587 stack, ModelGroup group) {
      Vector3f translate = group.current.translate;
      Vector3f pivot = group.initial.translate;
      stack.method_46416(-(translate.x - pivot.x) / 16.0F, (translate.y - pivot.y) / 16.0F, (translate.z - pivot.z) / 16.0F);
   }

   static void moveToGroupPivot(class_4587 stack, ModelGroup group) {
      Vector3f pivot = group.initial.translate;
      stack.method_46416(pivot.x / 16.0F, pivot.y / 16.0F, pivot.z / 16.0F);
   }

   static void rotateGroup(class_4587 stack, ModelGroup group) {
      if (group.orient != null) {
         stack.method_22907(group.orient);
      } else if (group.current.rotationMode == Transform.RotationMode.QUATERNION) {
         stack.method_22907(group.current.quat);
      } else {
         Vector3f rotate = group.current.rotate;
         if (rotate.x != 0.0F || rotate.y != 0.0F || rotate.z != 0.0F) {
            stack.method_22907(Matrices.toLocalRotationZYXDegrees(rotate));
         }
      }
   }

   static void scaleGroup(class_4587 stack, ModelGroup group) {
      Vector3f scale = group.current.scale;
      MatrixStackUtils.scaleStack(stack, scale.x, scale.y, scale.z);
   }

   static void moveBackFromGroupPivot(class_4587 stack, ModelGroup group) {
      Vector3f pivot = group.initial.translate;
      stack.method_46416(-pivot.x / 16.0F, -pivot.y / 16.0F, -pivot.z / 16.0F);
   }

   default void applyGroupTransformations(class_4587 stack, ModelGroup group) {
      offsetGroup(stack, group);
      translateGroup(stack, group);
      moveToGroupPivot(stack, group);
      rotateGroup(stack, group);
      scaleGroup(stack, group);
      moveBackFromGroupPivot(stack, group);
   }

   boolean renderGroup(class_287 var1, class_4587 var2, ModelGroup var3, Model var4);
}
