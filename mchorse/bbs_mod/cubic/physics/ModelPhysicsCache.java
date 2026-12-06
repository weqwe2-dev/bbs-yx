package mchorse.bbs_mod.cubic.physics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.api.client.events.FormPoseEvents;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.joml.Matrices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
final class ModelPhysicsCache {
   private static IModel lastModel;
   private static ModelForm lastForm;
   private static long lastEpoch;
   private static ModelPhysicsCache.Compiled lastCompiled;

   private ModelPhysicsCache() {
   }

   public static ModelPhysicsCache.Compiled compile(IModel model, ModelForm form) {
      if (model != null && form != null) {
         if (RenderFrame.isEnabled() && lastModel == model && lastForm == form && lastEpoch == RenderFrame.getEpoch()) {
            return lastCompiled;
         } else {
            ModelPhysicsCache.Compiled compiled = compileFresh(model, form);
            lastModel = model;
            lastForm = form;
            lastEpoch = RenderFrame.getEpoch();
            lastCompiled = compiled;
            return compiled;
         }
      } else {
         return null;
      }
   }

   private static ModelPhysicsCache.Compiled compileFresh(IModel model, ModelForm form) {
      List<ModelPhysicsCache.CompiledChain> out = null;

      for (BaseValue value : form.bones.getAll()) {
         if (value instanceof FormBone) {
            FormBone bone = (FormBone)value;
            if (bone.hasPhysicsChain() && !((FormPoseEvents.ChainClaim)FormPoseEvents.CLAIM_CHAIN.invoker()).claims(form, model, bone)) {
               String rootId = bone.getId();
               String endId = bone.physicsEnd.get();
               if (model.getAllGroupKeys().contains(rootId) && model.getAllGroupKeys().contains(endId)) {
                  List<String> ids = buildChainIds(model, endId, rootId);
                  if (!ids.isEmpty()) {
                     float[] lengths = computeRestLengths(model, ids);
                     if (lengths != null) {
                        if (out == null) {
                           out = new ArrayList<>();
                        }

                        out.add(new ModelPhysicsCache.CompiledChain(rootId + ":" + endId, rootId, bone.physicsTargetBone.get(), ids, lengths, bone));
                     }
                  }
               }
            }
         }
      }

      if (out == null) {
         return null;
      } else {
         out.sort((a, b) -> a.id().compareTo(b.id()));
         return new ModelPhysicsCache.Compiled(out);
      }
   }

   private static List<String> buildChainIds(IModel model, String endId, String rootId) {
      List<String> list = new ArrayList<>();
      String group = endId;

      while (group != null && !group.isEmpty()) {
         list.add(group);
         if (group.equals(rootId)) {
            Collections.reverse(list);
            return list;
         }

         String parent = model.getParentGroupKey(group);
         if (parent == null || parent.equals(group)) {
            break;
         }

         group = parent;
      }

      return Collections.emptyList();
   }

   private static float[] computeRestLengths(IModel model, List<String> ids) {
      PhysicsRig rig = PhysicsRig.of(model);
      if (rig == null) {
         return null;
      } else {
         int n = ids.size();
         float[] lengths = new float[n];
         if (n == 1) {
            float len = rig.restLength(ids.get(0), null);
            if (len < 0.0F) {
               return null;
            } else {
               lengths[0] = len;
               return lengths;
            }
         } else {
            for (int i = 0; i < n - 1; i++) {
               float len = rig.restLength(ids.get(i), ids.get(i + 1));
               if (len < 0.0F) {
                  return null;
               }

               lengths[i] = len;
            }

            lengths[n - 1] = lengths[n - 2];
            return lengths;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static record Compiled(List<ModelPhysicsCache.CompiledChain> chains) {
   }

   @Environment(EnvType.CLIENT)
   public static final class CompiledChain {
      private final String id;
      private final String attach;
      private final String targetBone;
      private final List<String> chainRootToEnd;
      private final float[] restLengths;
      private final int iterations;
      private final boolean relativeGravity;
      private final boolean hasGravityRotation;
      private final Quaternionf gravityRotation;
      private final boolean collisions;
      private final float radius;

      public CompiledChain(String id, String attach, String targetBone, List<String> chainRootToEnd, float[] restLengths, FormBone bone) {
         this.id = id;
         this.attach = attach;
         this.targetBone = targetBone;
         this.chainRootToEnd = chainRootToEnd;
         this.restLengths = restLengths;
         this.iterations = bone.physicsIterations.get();
         this.relativeGravity = bone.physicsRelativeGravity.get();
         this.hasGravityRotation = bone.physicsGravityRotateX.get() != 0.0F
            || bone.physicsGravityRotateY.get() != 0.0F
            || bone.physicsGravityRotateZ.get() != 0.0F;
         this.gravityRotation = this.hasGravityRotation
            ? Matrices.toQuaternionZYXDegrees(bone.physicsGravityRotateX.get(), bone.physicsGravityRotateY.get(), bone.physicsGravityRotateZ.get())
            : new Quaternionf();
         this.collisions = bone.physicsCollisions.get();
         this.radius = bone.physicsRadius.get();
      }

      public String id() {
         return this.id;
      }

      public String attach() {
         return this.attach;
      }

      public String targetBone() {
         return this.targetBone;
      }

      public List<String> chainRootToEnd() {
         return this.chainRootToEnd;
      }

      public float[] restLengths() {
         return this.restLengths;
      }

      public int iterations() {
         return this.iterations;
      }

      public boolean relativeGravity() {
         return this.relativeGravity;
      }

      public boolean hasGravityRotation() {
         return this.hasGravityRotation;
      }

      public void applyGravityRotation(Vector3f direction) {
         if (this.hasGravityRotation) {
            this.gravityRotation.transform(direction);
         }
      }

      public boolean collisions() {
         return this.collisions;
      }

      public float radius() {
         return this.radius;
      }
   }
}
