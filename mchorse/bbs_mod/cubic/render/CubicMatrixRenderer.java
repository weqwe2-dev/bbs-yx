package mchorse.bbs_mod.cubic.render;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class CubicMatrixRenderer implements ICubicRenderer {
   public List<Matrix4f> matrices = new ArrayList<>();
   public List<Matrix4f> origins = new ArrayList<>();

   public CubicMatrixRenderer(Model model) {
      for (int i = 0; i < model.getAllGroupKeys().size(); i++) {
         this.matrices.add(new Matrix4f());
         this.origins.add(new Matrix4f());
      }
   }

   @Override
   public void applyGroupTransformations(class_4587 stack, ModelGroup group) {
      ICubicRenderer.offsetGroup(stack, group);
      ICubicRenderer.translateGroup(stack, group);
      this.origins.get(group.index).set(stack.method_23760().method_23761());
      ICubicRenderer.moveToGroupPivot(stack, group);
      ICubicRenderer.rotateGroup(stack, group);
      ICubicRenderer.scaleGroup(stack, group);
      ICubicRenderer.moveBackFromGroupPivot(stack, group);
   }

   @Override
   public boolean renderGroup(class_287 builder, class_4587 stack, ModelGroup group, Model model) {
      this.matrices.get(group.index).set(stack.method_23760().method_23761());
      return false;
   }
}
