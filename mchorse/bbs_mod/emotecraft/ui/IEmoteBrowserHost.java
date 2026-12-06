package mchorse.bbs_mod.emotecraft.ui;

import mchorse.bbs_mod.cubic.ModelInstance;

public interface IEmoteBrowserHost {
   void bbsMsEnsureBrowserMounted();

   default void bbsMsOnEmotesReloaded() {
   }

   default void bbsMsOnModelLoaded(ModelInstance var1) {
   }
}
