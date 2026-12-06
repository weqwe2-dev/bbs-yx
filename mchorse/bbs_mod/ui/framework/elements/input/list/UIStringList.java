package mchorse.bbs_mod.ui.framework.elements.input.list;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.NaturalOrderComparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIStringList extends UIList<String> {
   public static final int DEFAULT_HEIGHT = 14;

   public UIStringList(Consumer<List<String>> callback) {
      super(callback);
      this.scroll.scrollItemSize = 14;
   }

   @Override
   protected boolean sortElements() {
      this.list.sort((a, b) -> NaturalOrderComparator.compare(true, a, b));
      return true;
   }

   protected String elementToString(UIContext context, int i, String element) {
      return element;
   }
}
