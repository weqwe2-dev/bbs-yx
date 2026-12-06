package mchorse.bbs_mod.ui.framework.elements.input.drag;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TransformOp {
   TRANSLATE,
   SCALE,
   ROTATE;
}
