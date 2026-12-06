package mchorse.bbs_mod.cubic.render.vao;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.bobj.BOBJLoader;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class BOBJModelSimpleVAO extends BOBJModelVAO {
   public BOBJModelSimpleVAO.Joint armLeft = new BOBJModelSimpleVAO.Joint(this.armature.bones.get("left_arm"), this.armature.bones.get("low_left_arm"));
   public BOBJModelSimpleVAO.Joint armRight = new BOBJModelSimpleVAO.Joint(this.armature.bones.get("right_arm"), this.armature.bones.get("low_right_arm"));
   public BOBJModelSimpleVAO.Joint legLeft = new BOBJModelSimpleVAO.Joint(this.armature.bones.get("left_leg"), this.armature.bones.get("low_left_leg"));
   public BOBJModelSimpleVAO.Joint legRight = new BOBJModelSimpleVAO.Joint(this.armature.bones.get("right_leg"), this.armature.bones.get("low_leg_right"));
   public BOBJModelSimpleVAO.Joint body = new BOBJModelSimpleVAO.Joint(this.armature.bones.get("body"), this.armature.bones.get("low_body"));

   public BOBJModelSimpleVAO(BOBJLoader.CompiledData data) {
      super(data);
   }

   @Override
   protected void processData(float[] newVertices, float[] newNormals, Matrix4f[] matrices) {
      if (!this.armLeft.isFilled()) {
         float rmn1 = 0.34375F;
         float rmx1 = 0.46875F;
         float rmn2 = 0.84375F;
         float rmx2 = 0.96875F;
         float rmn3 = 0.59375F;
         float rmx3 = 0.71875F;
         int i = 0;

         for (int c = this.data.posData.length / 3; i < c; i++) {
            double v = (double)this.data.texData[i * 2 + 1];
            BOBJModelSimpleVAO.JointType type = BOBJModelSimpleVAO.JointType.NONE;

            for (int j = 0; j < 4; j++) {
               int boneIndex = this.data.boneIndexData[i * 4 + j];
               if (boneIndex != -1) {
                  BOBJBone bone = this.armature.orderedBones.get(boneIndex);
                  if (bone.name.contains("leg")) {
                     type = BOBJModelSimpleVAO.JointType.LEG;
                  } else if (bone.name.contains("arm")) {
                     type = BOBJModelSimpleVAO.JointType.ARM;
                  } else if (bone.name.contains("body")) {
                     type = BOBJModelSimpleVAO.JointType.BODY;
                  }

                  if (type != BOBJModelSimpleVAO.JointType.NONE) {
                     break;
                  }
               }
            }

            if ((v >= (double)rmn1 && v <= (double)rmx1 || v >= (double)rmn2 && v <= (double)rmx2 || v >= (double)rmn3 && v <= (double)rmx3)
               && type != BOBJModelSimpleVAO.JointType.NONE) {
               float z = this.data.posData[i * 3 + 2];
               BOBJModelSimpleVAO.Joint joint;
               if (type == BOBJModelSimpleVAO.JointType.BODY) {
                  joint = this.body;
               } else if (v > 0.75) {
                  joint = type == BOBJModelSimpleVAO.JointType.LEG ? this.legLeft : this.armLeft;
               } else {
                  joint = type == BOBJModelSimpleVAO.JointType.LEG ? this.legRight : this.armRight;
               }

               List<Integer> list = z < 0.0F ? joint.back : joint.front;
               list.add(i);
            }
         }
      }

      this.armRight.process(this.data, matrices, newVertices, newNormals);
      this.armLeft.process(this.data, matrices, newVertices, newNormals);
      this.legRight.process(this.data, matrices, newVertices, newNormals);
      this.legLeft.process(this.data, matrices, newVertices, newNormals);
      this.body.process(this.data, matrices, newVertices, newNormals);
   }

   @Environment(EnvType.CLIENT)
   public static class Joint {
      public static Vector4f temporary = new Vector4f();
      public List<Integer> front = new ArrayList<>();
      public List<Integer> back = new ArrayList<>();
      public BOBJBone top;
      public BOBJBone joint;

      public Joint(BOBJBone top, BOBJBone joint) {
         this.top = top;
         this.joint = joint;
      }

      public boolean isFilled() {
         return !this.front.isEmpty();
      }

      public void process(BOBJLoader.CompiledData data, Matrix4f[] matrices, float[] posData, float[] normalData) {
         float pi = (float) Math.PI;
         float rotation = this.joint.transform.rotate.x;
         float frontFactor = MathUtils.clamp((rotation + (float) (Math.PI / 2)) / (float) Math.PI, 0.0F, 1.0F);
         float backFactor = 1.0F - frontFactor;
         this.processSide(data, matrices, this.front, posData, normalData, frontFactor);
         this.processSide(data, matrices, this.back, posData, normalData, backFactor);
      }

      protected void processSide(BOBJLoader.CompiledData data, Matrix4f[] matrices, List<Integer> indices, float[] posData, float[] normalData, float factor) {
         int prevIndex = 0;

         for (int i : indices) {
            float x = data.posData[i * 3];
            float y = data.posData[i * 3 + 1] + factor * 4.0F / 16.0F - 0.125F;
            float z = data.posData[i * 3 + 2];
            temporary.set(x, y, z, 1.0F);
            matrices[this.top.index].transform(temporary);
            posData[i * 3] = temporary.x;
            posData[i * 3 + 1] = temporary.y;
            posData[i * 3 + 2] = temporary.z;
            int base = i - i % 3;
            int a = i - base;
            int b = prevIndex - base;
            int c = 0;
            if (b >= 0) {
               if ((a != 0 || b != 2) && (b != 0 || a != 2)) {
                  if (a == 0 && b == 1 || b == 0 && a == 1) {
                     c = 2;
                  }
               } else {
                  c = 1;
               }
            } else {
               c = a == 1 ? 0 : 1;
            }

            c += base;
            normalData[i * 3] = normalData[c * 3];
            normalData[i * 3 + 1] = normalData[c * 3 + 1];
            normalData[i * 3 + 2] = normalData[c * 3 + 2];
            if (b >= 0) {
               normalData[prevIndex * 3] = normalData[c * 3];
               normalData[prevIndex * 3 + 1] = normalData[c * 3 + 1];
               normalData[prevIndex * 3 + 2] = normalData[c * 3 + 2];
            }

            prevIndex = i;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum JointType {
      LEG,
      ARM,
      BODY,
      NONE;
   }
}
