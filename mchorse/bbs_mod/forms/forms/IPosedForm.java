package mchorse.bbs_mod.forms.forms;

import mchorse.bbs_mod.settings.values.core.ValuePose;

public interface IPosedForm {
   ValuePose getPose();

   ValuePose getPoseOverlay();

   boolean hasBoneTracks();
}
