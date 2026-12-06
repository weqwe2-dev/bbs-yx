package mchorse.bbs_mod.api.client.events;

import java.util.function.Function;
import mchorse.bbs_mod.ui.film.UIFilmPreview;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterPreviewOverlaysEvent {
   public void register(Function<UIFilmPreview, UIElement> factory) {
      UIFilmPreview.registerOverlay(factory);
   }
}
