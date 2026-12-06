package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@Environment(EnvType.CLIENT)
public class FormRenderEvents {
   public static final Event<FormRenderEvents.Render> BEFORE = EventFactory.createArrayBacked(FormRenderEvents.Render.class, listeners -> (form, context) -> {
         for (FormRenderEvents.Render listener : listeners) {
            listener.onFormRender(form, context);
         }
      });
   public static final Event<FormRenderEvents.Render> AFTER = EventFactory.createArrayBacked(FormRenderEvents.Render.class, listeners -> (form, context) -> {
         for (FormRenderEvents.Render listener : listeners) {
            listener.onFormRender(form, context);
         }
      });

   @Environment(EnvType.CLIENT)
   public interface Render {
      void onFormRender(Form var1, FormRenderingContext var2);
   }
}
