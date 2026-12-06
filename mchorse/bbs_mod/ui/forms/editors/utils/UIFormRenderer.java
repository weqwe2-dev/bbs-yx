package mchorse.bbs_mod.ui.forms.editors.utils;

import mchorse.bbs_mod.api.client.events.FormPreviewEvents;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.UIModelRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4608;
import net.minecraft.class_765;

@Environment(EnvType.CLIENT)
public class UIFormRenderer extends UIModelRenderer {
   public Form form;

   @Override
   protected void renderUserModelOverlay(UIContext context) {
      ((FormPreviewEvents.Overlay)FormPreviewEvents.OVERLAY.invoker()).render(this, context);
   }

   @Override
   protected void renderUserModel(UIContext context) {
      if (this.form != null) {
         FormRenderingContext formContext = new FormRenderingContext()
            .set(
               FormRenderType.PREVIEW,
               this.entity,
               context.batcher.getContext().method_51448(),
               class_765.method_23687(15, 15),
               class_4608.field_21444,
               context.getTransition()
            )
            .camera(this.camera)
            .modelRenderer(context.getTick());
         FormUtilsClient.render(this.form, formContext);
      }
   }
}
