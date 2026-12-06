package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.ui.forms.editors.utils.UIFormRenderer;
import mchorse.bbs_mod.ui.framework.UIContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@Environment(EnvType.CLIENT)
public final class FormPreviewEvents {
   public static final Event<FormPreviewEvents.Overlay> OVERLAY = EventFactory.createArrayBacked(
      FormPreviewEvents.Overlay.class, listeners -> (renderer, context) -> {
            for (FormPreviewEvents.Overlay listener : listeners) {
               listener.render(renderer, context);
            }
         }
   );

   private FormPreviewEvents() {
   }

   @Environment(EnvType.CLIENT)
   public interface Overlay {
      void render(UIFormRenderer var1, UIContext var2);
   }
}
