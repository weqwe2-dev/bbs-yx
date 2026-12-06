package mchorse.bbs_mod.camera.controller;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.utils.clips.Clips;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PlayCameraController extends CameraWorkCameraController {
   private int ticks;
   private int duration;

   public PlayCameraController(Clips clips) {
      this.setWork(clips);
      this.duration = clips.calculateDuration();
   }

   @Override
   public void setup(Camera camera, float transition) {
      this.apply(camera, this.ticks, transition);
   }

   @Override
   public void update() {
      super.update();
      this.ticks++;
      if (this.ticks >= this.duration) {
         BBSModClient.getCameraController().remove(this);
      }
   }
}
