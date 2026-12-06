package mchorse.bbs_mod.ui.framework.elements.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum EventPropagation {
   PASS,
   BLOCK,
   BLOCK_INSIDE;
}
