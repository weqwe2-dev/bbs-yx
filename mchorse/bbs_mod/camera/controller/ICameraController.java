package mchorse.bbs_mod.camera.controller;

import mchorse.bbs_mod.camera.Camera;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ICameraController {
   void setup(Camera var1, float var2);

   default int getPriority() {
      return 0;
   }

   default void update() {
   }
}
