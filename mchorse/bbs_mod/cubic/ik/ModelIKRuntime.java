package mchorse.bbs_mod.cubic.ik;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ModelIKRuntime {
   private ModelIKRuntime() {
   }

   public static void apply(ModelInstance instance, Map<String, Vector3f> controllerTargets, Map<String, Vector3f> poleTargets) {
      if (instance != null && instance.model != null && instance.form instanceof ModelForm form) {
         IModel model = instance.model;
         ModelIKCache.Compiled compiled = ModelIKCache.compile(model, form);
         if (compiled != null) {
            List<ModelIKCache.CompiledChain> chains = compiled.chains();
            if (chains != null && !chains.isEmpty()) {
               Map<String, IKControl> controls = new HashMap<>();

               for (ModelIKCache.CompiledChain chain : chains) {
                  FormBone bone = form.bones.getBone(chain.tip());
                  controls.put(chain.tip(), bone == null ? IKControl.DEFAULT : bone.ik.get());
               }

               ModelIKApplier.apply(model, chains, compiled.bones(), controllerTargets, poleTargets, form.ikTargetWeights, form.poleTargetWeights, controls);
            }
         }
      }
   }

   public static boolean isCyclicTarget(IModel model, String tip, int chainLength, String target) {
      return model != null && tip != null && !tip.isEmpty() && target != null && !target.isEmpty()
         ? ModelIKCache.chainIdsFor(model, tip, chainLength).contains(target)
         : false;
   }

   public static boolean isClassicShape(IModel model, String tip, int chainLength, boolean tipRotation) {
      if (model != null && tip != null && !tip.isEmpty()) {
         List<String> ids = ModelIKCache.chainIdsFor(model, tip, chainLength);
         int size = ids.size();
         if (tipRotation && ModelIKApplier.autoTailId(model, ids) != null) {
            size--;
         }

         return size == 3;
      } else {
         return false;
      }
   }

   public static List<String> chainBones(IModel model, String tip, int chainLength) {
      return model != null && tip != null && !tip.isEmpty() ? ModelIKCache.chainIdsFor(model, tip, chainLength) : Collections.emptyList();
   }

   public static void logGesture(boolean active) {
      ModelIKApplier.setLogging(active);
   }

   public static boolean isRotationConstrained(IModel model, ModelForm form, String bone) {
      if (model != null && form != null && bone != null && !bone.isEmpty()) {
         ModelIKCache.Compiled compiled = ModelIKCache.compile(model, form);
         if (compiled != null && compiled.chains() != null) {
            for (ModelIKCache.CompiledChain chain : compiled.chains()) {
               if (chain != null && chain.chainRootToEffector() != null) {
                  FormBone tipBone = form.bones.getBone(chain.tip());
                  IKControl control = tipBone == null ? IKControl.DEFAULT : tipBone.ik.get();
                  if (control.enabled
                     && !(control.weight <= 0.0F)
                     && chain.chainRootToEffector().contains(bone)
                     && (!bone.equals(chain.tip()) || chain.tipRotation())) {
                     return true;
                  }
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static Map<String, List<String>> getChains(IModel model, ModelForm form) {
      ModelIKCache.Compiled compiled = ModelIKCache.compile(model, form);
      if (compiled != null && compiled.chains() != null && !compiled.chains().isEmpty()) {
         Map<String, List<String>> chains = new LinkedHashMap<>();

         for (ModelIKCache.CompiledChain chain : compiled.chains()) {
            chains.put(chain.tip(), List.copyOf(chain.chainRootToEffector()));
         }

         return chains;
      } else {
         return Collections.emptyMap();
      }
   }

   public static List<String> getControllers(ModelInstance instance) {
      return targetsOf(instance, false);
   }

   public static List<String> getPoleControllers(ModelInstance instance) {
      return targetsOf(instance, true);
   }

   private static List<String> targetsOf(ModelInstance instance, boolean pole) {
      if (instance != null && instance.model != null && instance.form instanceof ModelForm form) {
         ModelIKCache.Compiled compiled = ModelIKCache.compile(instance.model, form);
         if (compiled != null && compiled.chains() != null && !compiled.chains().isEmpty()) {
            Set<String> unique = new LinkedHashSet<>();

            for (ModelIKCache.CompiledChain chain : compiled.chains()) {
               String target = pole ? chain.poleTarget() : chain.target();
               if (target != null && !target.isEmpty()) {
                  unique.add(target);
               }
            }

            return (List<String>)(unique.isEmpty() ? Collections.emptyList() : new ArrayList<>(unique));
         } else {
            return Collections.emptyList();
         }
      } else {
         return Collections.emptyList();
      }
   }
}
