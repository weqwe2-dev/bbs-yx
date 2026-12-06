package mchorse.bbs_mod.ui.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IFileDropListener {
   void acceptFilePaths(String[] var1);
}
