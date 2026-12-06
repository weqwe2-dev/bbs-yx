package Glaxium.POV.bodypart;

import Glaxium.POV.hand.editor.PovHandPicking;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.Transform;

public final class PovBodyPartPlayback {
   private static final Map<ModelForm, BaseType> LAST_SYNCED_PARTS = new WeakHashMap<>();
   private static final Map<ModelForm, Map<String, PovBodyPartPlayback.BodyPartFrame>> BODY_PART_FRAMES = new WeakHashMap<>();

   private PovBodyPartPlayback() {
   }

   public static void syncHoverFrame(ModelForm var0) {
      if (!PovHandPicking.isStencilPass()) {
         HashMap var8 = new HashMap();
         captureFrame(var0, "", var8);
         BODY_PART_FRAMES.put(var0, var8);
      } else {
         Map var1 = BODY_PART_FRAMES.get(var0);
         if (var1 != null) {
            for (Entry var3 : var1.entrySet()) {
               Form var4 = FormUtils.getForm(var0, (String)var3.getKey());
               PovBodyPartPlayback.BodyPartFrame var5 = (PovBodyPartPlayback.BodyPartFrame)var3.getValue();
               if (var4 != null) {
                  var4.transform.setRuntimeValue(var5.transform.copy());
                  var4.transformOverlay.setRuntimeValue(var5.transformOverlay.copy());

                  for (int var6 = 0; var6 < Math.min(var4.additionalTransforms.size(), var5.additionalTransforms.size()); var6++) {
                     var4.additionalTransforms.get(var6).setRuntimeValue(var5.additionalTransforms.get(var6).copy());
                  }

                  if (var4 instanceof ModelForm) {
                     ModelForm var9 = (ModelForm)var4;
                     if (var5.pose != null) {
                        var9.pose.setRuntimeValue(var5.pose.copy());
                     }

                     if (var5.poseOverlay != null) {
                        var9.poseOverlay.setRuntimeValue(var5.poseOverlay.copy());
                     }

                     for (int var7 = 0; var7 < Math.min(var9.additionalOverlays.size(), var5.additionalPoses.size()); var7++) {
                        var9.additionalOverlays.get(var7).setRuntimeValue(var5.additionalPoses.get(var7).copy());
                     }
                  }
               }
            }
         }
      }
   }

   private static void captureFrame(Form var0, String var1, Map<String, PovBodyPartPlayback.BodyPartFrame> var2) {
      int var3 = 0;

      for (BodyPart var5 : var0.parts.getAllTyped()) {
         Form var7 = var5.getForm();
         String var6 = var1.isEmpty() ? Integer.toString(var3) : var1 + "/" + var3;
         if (var7 != null) {
            ArrayList var9 = new ArrayList();

            for (ValueTransform var11 : var7.additionalTransforms) {
               var9.add(var11.get().copy());
            }

            Pose var16 = null;
            Pose var17 = null;
            ArrayList var12 = new ArrayList();
            if (var7 instanceof ModelForm var13) {
               var16 = var13.pose.get().copy();
               var17 = var13.poseOverlay.get().copy();

               for (ValuePose var15 : var13.additionalOverlays) {
                  var12.add(var15.get().copy());
               }
            }

            var2.put(var6, new PovBodyPartPlayback.BodyPartFrame(var7.transform.get().copy(), var7.transformOverlay.get().copy(), var9, var16, var17, var12));
            captureFrame(var7, var6, var2);
         }

         var3++;
      }
   }

   public static void sync(ModelForm var0, ModelForm var1) {
      BaseType var2 = var1.parts.toData();
      BaseType var3 = LAST_SYNCED_PARTS.get(var0);
      if (var3 == null || !BaseType.equals(var3, var2)) {
         LAST_SYNCED_PARTS.put(var0, var2);
         var0.parts.fromData(var2);
      }
   }

   public static void render(ModelForm var0, int var1) {
      if (!PovHandPicking.isStencilPass()) {
         render(var0, var1, null);
      } else {
         render(var0, var1, PovHandPicking.getStencilMap());
      }
   }

   public static void render(ModelForm var0, int var1, StencilMap var2) {
      if (var0 != null && !var0.parts.getAllTyped().isEmpty()) {
         if (FormUtilsClient.getRenderer(var0) instanceof PovBodyPartRenderer var4) {
            var4.bbsPov$renderBodyParts(var1, var2);
         }
      }
   }

   private static record BodyPartFrame(
      Transform transform, Transform transformOverlay, List<Transform> additionalTransforms, Pose pose, Pose poseOverlay, List<Pose> additionalPoses
   ) {
   }
}
