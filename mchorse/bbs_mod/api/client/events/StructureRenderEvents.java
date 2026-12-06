package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.forms.renderers.StructureFormRenderer;
import mchorse.bbs_mod.forms.structure.StructureRenderData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@Environment(EnvType.CLIENT)
public final class StructureRenderEvents {
   public static final Event<StructureRenderEvents.Render> RENDER = EventFactory.createArrayBacked(
      StructureRenderEvents.Render.class, listeners -> (renderer, form, data, context) -> {
            for (StructureRenderEvents.Render listener : listeners) {
               if (listener.render(renderer, form, data, context)) {
                  return true;
               }
            }

            return false;
         }
   );

   private StructureRenderEvents() {
   }

   @Environment(EnvType.CLIENT)
   public interface Render {
      boolean render(StructureFormRenderer var1, StructureForm var2, StructureRenderData var3, FormRenderingContext var4);
   }
}
