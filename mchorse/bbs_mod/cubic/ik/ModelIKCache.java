package mchorse.bbs_mod.cubic.ik;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ModelIKCache {
   private static IModel lastModel;
   private static ModelForm lastForm;
   private static long lastEpoch;
   private static ModelIKCache.Compiled lastCompiled;

   private ModelIKCache() {
   }

   public static ModelIKCache.Compiled compile(IModel model, ModelForm form) {
      if (model != null && form != null) {
         if (RenderFrame.isEnabled() && lastModel == model && lastForm == form && lastEpoch == RenderFrame.getEpoch()) {
            return lastCompiled;
         } else {
            ModelIKCache.Compiled compiled = compileFresh(model, form);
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

   private static ModelIKCache.Compiled compileFresh(IModel model, ModelForm form) {
      List<ModelIKCache.CompiledChain> chains = null;
      Map<String, JointDoF> joints = null;

      for (BaseValue value : form.bones.getAll()) {
         if (value instanceof FormBone) {
            FormBone bone = (FormBone)value;
            JointDoF joint = bone.joint.get();
            if (!joint.isFree()) {
               if (joints == null) {
                  joints = new HashMap<>();
               }

               joints.put(bone.getId(), joint);
            }

            if (bone.hasChain()) {
               String tip = bone.getId();
               String target = bone.ikTarget.get();
               if (model.getAllGroupKeys().contains(tip) && model.getAllGroupKeys().contains(target)) {
                  List<String> chainIds = buildChainIds(model, tip, bone.ikChainLength.get());
                  if (chainIds.size() >= 2 && !chainIds.contains(target)) {
                     String poleTarget = bone.ikPoleTarget.get();
                     if (!poleTarget.isEmpty() && (!model.getAllGroupKeys().contains(poleTarget) || chainIds.contains(poleTarget))) {
                        poleTarget = "";
                     }

                     if (chains == null) {
                        chains = new ArrayList<>();
                     }

                     chains.add(
                        new ModelIKCache.CompiledChain(
                           tip, target, poleTarget, bone.ikTipRotation.get(), bone.ikStretch.get(), bone.ikSquash.get(), bone.ikClassic.get(), chainIds
                        )
                     );
                  }
               }
            }
         }
      }

      return chains == null && joints == null
         ? null
         : new ModelIKCache.Compiled(chains == null ? Collections.emptyList() : chains, joints == null ? Collections.emptyMap() : joints);
   }

   public static List<String> chainIdsFor(IModel model, String tip, int chainLength) {
      return buildChainIds(model, tip, chainLength);
   }

   private static List<String> buildChainIds(IModel model, String tip, int chainLength) {
      List<String> list = new ArrayList<>();
      String group = tip;

      while (group != null && !group.isEmpty()) {
         list.add(group);
         if (chainLength > 0 && list.size() >= chainLength) {
            break;
         }

         String parent = model.getParentGroupKey(group);
         if (parent == null || parent.equals(group)) {
            break;
         }

         group = parent;
      }

      Collections.reverse(list);
      return list;
   }

   @Environment(EnvType.CLIENT)
   public static record Compiled(List<ModelIKCache.CompiledChain> chains, Map<String, JointDoF> bones) {
   }

   @Environment(EnvType.CLIENT)
   public static record CompiledChain(
      String tip, String target, String poleTarget, boolean tipRotation, boolean stretch, boolean squash, boolean classic, List<String> chainRootToEffector
   ) {
   }
}
