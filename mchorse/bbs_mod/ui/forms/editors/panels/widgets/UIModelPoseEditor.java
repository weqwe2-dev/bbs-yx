package mchorse.bbs_mod.ui.forms.editors.panels.widgets;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.utils.pose.UIPoseEditor;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIModelPoseEditor extends UIPoseEditor {
   private ValuePose valuePose;

   public void setValuePose(ValuePose valuePose) {
      this.valuePose = valuePose;
   }

   @Override
   protected UIPropTransform createTransformEditor() {
      return super.createTransformEditor().callbacks(() -> this.valuePose);
   }

   @Override
   protected void pastePose(MapType data) {
      this.valuePose.preNotify(1);
      super.pastePose(data);
      this.valuePose.postNotify(1);
   }

   @Override
   protected void flipPose() {
      this.valuePose.preNotify(1);
      super.flipPose();
      this.valuePose.postNotify(1);
   }

   @Override
   protected void setFix(PoseTransform transform, float value) {
      this.valuePose.preNotify(1);
      super.setFix(transform, value);
      this.valuePose.postNotify(1);
   }

   @Override
   protected void setBoneVisible(PoseTransform transform, boolean value) {
      this.valuePose.preNotify(1);
      super.setBoneVisible(transform, value);
      this.valuePose.postNotify(1);
   }

   @Override
   protected void setColor(PoseTransform transform, int value) {
      this.valuePose.preNotify();
      super.setColor(transform, value);
      this.valuePose.postNotify();
   }

   @Override
   protected void setLighting(PoseTransform transform, float value) {
      this.valuePose.preNotify(1);
      super.setLighting(transform, value);
      this.valuePose.postNotify(1);
   }

   @Override
   protected void setOverlay(PoseTransform transform, int value) {
      this.valuePose.preNotify();
      super.setOverlay(transform, value);
      this.valuePose.postNotify();
   }
}
