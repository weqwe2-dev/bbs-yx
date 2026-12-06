package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.PovItemPose;
import Glaxium.POV.hand.editor.HandBoneUtils;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.replay.PovReplaySettings;
import java.util.LinkedHashSet;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.pose.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIPoseKeyframeFactory.class},
   remap = false
)
public class UIPoseKeyframeFactoryPovMixin {
   @Shadow
   public UIPoseKeyframeFactory.UIPoseFactoryEditor poseEditor;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsPov$filterHandBones(Keyframe<Pose> var1, UIKeyframes var2, CallbackInfo var3) {
      UIKeyframeSheet var6 = var2.getGraph().getSheet(var1);
      if (var6 != null && var6.channel != null && "pov_hand_item_pose".equals(var6.channel.getId())) {
         this.poseEditor.setPose((Pose)var1.getValue(), "");
         this.poseEditor.fillGroups(PovItemPose.BONES, false);
      } else {
         if (var6 != null) {
            Form var5 = var6.form;
            if (var6.form instanceof ModelForm) {
               ModelForm var7 = (ModelForm)var5;
               if (var6.id != null && var6.id.contains("/")) {
                  return;
               }

               String var8 = var6.channel != null && var6.channel.getId() != null ? var6.channel.getId() : "";
               boolean var9 = false;
               if (UIPovHandEditor.isActive()) {
                  var9 = true;
               } else if (var8.startsWith("pov_hand_")) {
                  var9 = true;
               } else {
                  UIPovEditor var10;
                  if (PovReplaySettings.getFilmPanel() instanceof UIFilmPanelPovAccess var12
                     && var12.bbsPov$getEditor() != null
                     && (var7 == (var10 = var12.bbsPov$getEditor()).getHandEditorForm() || var2 == var10.keyframeEditor.view && var10.isHandSection())) {
                     var9 = true;
                  }
               }

               if (!var9) {
                  return;
               }

               if (!(FormUtilsClient.getRenderer(var7) instanceof ModelFormRenderer var18)) {
                  return;
               }

               ModelInstance var19 = var18.getModel();
               HandBoneUtils.HandBones var13 = HandBoneUtils.collect(var19);
               if (var19 != null && !var13.depths().isEmpty()) {
                  LinkedHashSet var14 = new LinkedHashSet();

                  for (String var16 : var19.getModel().getGroupKeysInHierarchyOrder()) {
                     if (!var13.contains(var16)) {
                        var14.add(var16);
                     }
                  }

                  this.poseEditor.fillGroups(var19.getModel(), var19.getFlippedParts(), false, var14);
                  return;
               }

               return;
            }
         }
      }
   }
}
