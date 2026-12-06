package mchorse.bbs_mod.mixin.client.iris;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.irisshaders.iris.gui.element.widget.StringElementWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({StringElementWidget.class})
public interface StringElementWidgetInvoker {
   @Invoker(
      value = "queue",
      remap = false
   )
   void bbs$queue();
}
