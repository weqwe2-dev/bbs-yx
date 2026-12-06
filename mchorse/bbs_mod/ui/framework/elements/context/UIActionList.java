package mchorse.bbs_mod.ui.framework.elements.context;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.utils.context.ContextAction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIActionList extends UIList<ContextAction> {
   public UIActionList(Consumer<List<ContextAction>> callback) {
      super(callback);
   }

   @Override
   protected boolean canScaleRows() {
      return false;
   }

   public void renderListElement(UIContext context, ContextAction element, int i, int x, int y, boolean hover, boolean selected) {
      int h = this.scroll.scrollItemSize;
      element.render(context, context.batcher.getFont(), x, y, this.area.w, h, hover, selected);
   }

   protected String elementToString(UIContext context, int i, ContextAction element) {
      return element.label.get();
   }
}
