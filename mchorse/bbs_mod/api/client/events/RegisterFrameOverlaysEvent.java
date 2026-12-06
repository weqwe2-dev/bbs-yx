package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.ui.film.FrameOverlays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterFrameOverlaysEvent {
   public void register(FrameOverlays.IFrameOverlayRenderer renderer) {
      FrameOverlays.register(renderer);
   }
}
