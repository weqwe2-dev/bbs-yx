package Glaxium.POV.hand.render;

import Glaxium.POV.hand.PovItemPose;
import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.RigBone;
import mchorse.bbs_mod.cubic.model.ArmorSlot;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_4587;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class PovHandMatrices {
   private static final Map<String, PovHandMatrices.Entry> BONES = new HashMap<>();
   private static final Map<String, PovHandMatrices.ItemEntry> ITEMS = new HashMap<>();
   private static final Map<String, Matrix4f> BODY_PART_BASES = new HashMap<>();
   private static Pose capturedHandPose;

   private PovHandMatrices() {
   }

   public static void clear() {
      BONES.clear();
      ITEMS.clear();
      BODY_PART_BASES.clear();
      capturedHandPose = null;
   }

   public static void captureItem(String var0, Matrix4f var1, Matrix4f var2) {
      if (var0 != null && var1 != null && var2 != null) {
         ITEMS.put(var0, new PovHandMatrices.ItemEntry(new Matrix4f(var2), new Matrix4f(var1)));
      }
   }

   public static void capture(ModelInstance var0, ArmorSlot var1, Matrix4f var2, MatrixCache var3, Pose var4) {
      if (var0 != null && var1 != null && var1.group != null && var2 != null && var3 != null) {
         IModel var5 = var0.getModel();
         if (var5 != null) {
            Pose var6 = var4 == null ? new Pose() : var4.copy();
            capturedHandPose = var6.copy();

            for (String var8 : var5.getGroupKeysInHierarchyOrder()) {
               RigBone var10 = var5.getBone(var8);
               MatrixCacheEntry var9;
               if (belongsTo(var10, var1.group) && (var9 = var3.get(var8)) != null && var9.matrix() != null && var9.origin() != null) {
                  BONES.put(
                     var8,
                     new PovHandMatrices.Entry(
                        new Matrix4f(var2).mul(var9.matrix()),
                        new Matrix4f(var2).mul(var9.origin()),
                        var0,
                        new Matrix4f(var2),
                        var6.copy(),
                        var9.evaluatedRotation() == null ? null : new Vector3f(var9.evaluatedRotation())
                     )
                  );
               }
            }
         }
      }
   }

   public static void captureBodyPart(String var0, ModelFormRenderer var1, IEntity var2, class_4587 var3, Transform var4) {
      ModelInstance var5 = var1 == null ? null : var1.getModel();
      if (var5 != null && var5.getModel() != null && var3 != null && var0 != null && !var0.isBlank()) {
         Matrix4f var7 = new Matrix4f(var3.method_23760().method_23761());
         BODY_PART_BASES.put(var0, var7);
         class_4587 var8 = new class_4587();
         var8.method_23760().method_23761().set(var7);
         if (var4 != null) {
            MatrixStackUtils.applyTransform(var8, var4);
         }

         MatrixCache var9 = new MatrixCache();
         var1.collectMatrices(var2, var8, var9, "", 0.0F);
         MatrixCacheEntry var10 = var9.get("");
         if (var10 != null && var10.matrix() != null) {
            PovHandMatrices.ItemEntry var11 = new PovHandMatrices.ItemEntry(new Matrix4f(var10.matrix()), var7);
            ITEMS.put(var0, var11);
         }

         MatrixCache var20 = new MatrixCache();
         var5.captureMatrices(var20);
         Pose var12 = var1.getPose();
         Pose var13 = var12 == null ? new Pose() : var12.copy();

         for (String var15 : var20.keySet()) {
            MatrixCacheEntry var16 = var9.get(var15);
            MatrixCacheEntry var17 = var20.get(var15);
            if (var16.matrix() != null && var16.origin() != null && var17.matrix() != null) {
               Matrix4f var18 = new Matrix4f(var16.matrix()).mul(new Matrix4f(var17.matrix()).invert());
               PovHandMatrices.Entry var19 = new PovHandMatrices.Entry(
                  new Matrix4f(var16.matrix()),
                  new Matrix4f(var16.origin()),
                  var5,
                  var18,
                  var13.copy(),
                  var16.evaluatedRotation() == null ? null : new Vector3f(var16.evaluatedRotation())
               );
               BONES.put(var0 + "/" + var15, var19);
            }
         }
      }
   }

   private static boolean belongsTo(RigBone var0, String var1) {
      for (RigBone var2 = var0; var2 != null; var2 = var2.getParentBone()) {
         if (var1.equals(var2.getBoneName())) {
            return true;
         }
      }

      return false;
   }

   public static Matrix4f getFull(String var0) {
      PovHandMatrices.Entry var1 = BONES.get(var0);
      PovHandMatrices.ItemEntry var2 = ITEMS.get(var0);
      return var1 != null ? new Matrix4f(var1.full) : (var2 == null ? null : new Matrix4f(var2.full));
   }

   public static Matrix4f getOrigin(String var0) {
      PovHandMatrices.Entry var1 = BONES.get(var0);
      PovHandMatrices.ItemEntry var2 = ITEMS.get(var0);
      return var1 != null ? new Matrix4f(var1.origin) : (var2 == null ? null : new Matrix4f(var2.origin));
   }

   public static Pose getCapturedPose() {
      return capturedHandPose == null ? null : capturedHandPose.copy();
   }

   public static Matrix4f getForSpace(String var0, TransformSpace var1) {
      PovHandMatrices.Entry var2 = BONES.get(var0);
      if (var2 == null) {
         return getItemForSpace(var0, var1);
      } else if (var1 == TransformSpace.PARENT) {
         return new Matrix4f(var2.origin);
      } else {
         Matrix4f var3 = new Matrix4f(var2.full);
         if (var1 == TransformSpace.GLOBAL) {
            replaceBasis(var3, var2.renderBase);
         } else if (var1 == TransformSpace.VIEW || var1 == TransformSpace.WORLD) {
            Vector3f var4 = var3.getTranslation(new Vector3f());
            var3.identity().setTranslation(var4);
         }

         return MatrixStackUtils.stripScale(var3);
      }
   }

   private static Matrix4f getItemForSpace(String var0, TransformSpace var1) {
      PovHandMatrices.ItemEntry var2 = ITEMS.get(var0);
      if (var2 == null) {
         return null;
      } else {
         Matrix4f var3 = var1 == TransformSpace.PARENT
            ? (BODY_PART_BASES.containsKey(var0) ? new Matrix4f((Matrix4fc)BODY_PART_BASES.get(var0)) : new Matrix4f(var2.origin))
            : new Matrix4f(var2.full);
         if (var1 == TransformSpace.GLOBAL) {
            Matrix4f var4 = BODY_PART_BASES.get(var0);
            if (var4 != null) {
               replaceBasis(var3, var4);
            } else {
               Vector3f var5 = var3.getTranslation(new Vector3f());
               var3.identity().setTranslation(var5);
            }
         } else if (var1 == TransformSpace.VIEW || var1 == TransformSpace.WORLD) {
            Vector3f var6 = var3.getTranslation(new Vector3f());
            var3.identity().setTranslation(var6);
         }

         return MatrixStackUtils.stripScale(var3);
      }
   }

   public static Matrix3f getBasisForSpace(String var0, TransformSpace var1) {
      Matrix4f var2 = getForSpace(var0, var1);
      return var2 == null ? null : basis(var2);
   }

   public static Matrix3f getGlobalBasis(String var0) {
      PovHandMatrices.Entry var1 = BONES.get(var0);
      if (var1 == null && ITEMS.containsKey(var0)) {
         Matrix4f var2 = BODY_PART_BASES.get(var0);
         return var2 != null ? basis(var2) : new Matrix3f();
      } else {
         return var1 == null ? null : basis(var1.renderBase);
      }
   }

   public static Vector3f getAdditiveRotationBase(String var0, Transform var1) {
      PovHandMatrices.Entry var3 = BONES.get(var0);
      if (var3 != null
         && var3.evaluatedRotation != null
         && var1 instanceof PoseTransform var2
         && var2.rotationMode != Transform.RotationMode.QUATERNION
         && var2.fix == 0.0F) {
         return new Vector3f(var3.evaluatedRotation).sub(var2.rotate);
      }

      return null;
   }

   private static void replaceBasis(Matrix4f var0, Matrix4f var1) {
      Vector3f var2 = var0.getTranslation(new Vector3f());
      Matrix3f var3 = basis(var1);
      var0.set(var3).setTranslation(var2);
   }

   private static Matrix3f basis(Matrix4f var0) {
      return MatrixStackUtils.stripScale(new Matrix4f(var0)).get3x3(new Matrix3f());
   }

   public static synchronized Matrix4f evaluateFull(String var0, Transform var1, Transform var2) {
      PovHandMatrices.Entry var4 = BONES.get(var0);
      PovHandMatrices.ItemEntry var5 = ITEMS.get(var0);
      Matrix4f var6 = BODY_PART_BASES.get(var0);
      if (var6 != null && var2 != null && var4 == null) {
         class_4587 var22 = new class_4587();
         MatrixStackUtils.multiply(var22, var6);
         MatrixStackUtils.applyTransform(var22, var2);
         return MatrixStackUtils.stripScale(new Matrix4f(var22.method_23760().method_23761()));
      } else if (var4 == null && var5 != null && var2 != null) {
         return MatrixStackUtils.stripScale(new Matrix4f(var5.origin).mul(PovItemPose.createMatrix(var2)));
      } else {
         ModelInstance var7 = var4 == null ? null : var4.instance;
         Matrix4f var8 = var4 == null ? null : var4.renderBase;
         Pose var3 = var4 == null ? null : var4.pose;
         if (var0 != null && var1 != null && var2 != null && var7 != null && var7.getModel() != null && var8 != null && var3 != null) {
            IModel var10 = var7.getModel();
            String var11 = var0.contains("/") ? var0.substring(var0.lastIndexOf(47) + 1) : var0;
            Pose var12 = var3.copy();
            PoseTransform var13 = var12.transforms.computeIfAbsent(var11, var0x -> new PoseTransform());
            var13.translate.add(var2.translate.x - var1.translate.x, var2.translate.y - var1.translate.y, var2.translate.z - var1.translate.z);
            Transform var14 = new Transform();
            var14.setModeQuaternion();
            var14.quat.set(var1.createRotation()).invert().mul(var2.createRotation());
            var13.addRotation(var14);
            var13.scale.mul(ratio(var2.scale.x, var1.scale.x), ratio(var2.scale.y, var1.scale.y), ratio(var2.scale.z, var1.scale.z));

            Matrix4f var18;
            try {
               var10.resetPose();
               var10.applyPose(var12);
               MatrixCache var15 = new MatrixCache();
               var7.captureMatrices(var15);
               MatrixCacheEntry var16 = var15.get(var11);
               if (var16 != null && var16.matrix() != null) {
                  return MatrixStackUtils.stripScale(new Matrix4f(var8).mul(var16.matrix()));
               }

               Matrix4f var17 = getFull(var0);
               var18 = var17;
            } finally {
               var10.resetPose();
               var10.applyPose(var3);
            }

            return var18;
         } else {
            return getFull(var0);
         }
      }
   }

   private static float ratio(float var0, float var1) {
      return Math.abs(var1) < 1.0E-6F ? 1.0F : var0 / var1;
   }

   private static record Entry(Matrix4f full, Matrix4f origin, ModelInstance instance, Matrix4f renderBase, Pose pose, Vector3f evaluatedRotation) {
   }

   private static record ItemEntry(Matrix4f full, Matrix4f origin) {
   }
}
