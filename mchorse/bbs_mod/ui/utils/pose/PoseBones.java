package mchorse.bbs_mod.ui.utils.pose;

import java.util.Collection;
import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PoseBones {
   private PoseBones() {
   }

   public static boolean isHidden(Collection<String> disabledBones, String bone) {
      return disabledBones != null && !disabledBones.isEmpty() && !BBSSettings.poseShowDisabledBones.get() && disabledBones.contains(bone);
   }
}
