package mchorse.bbs_mod.ui.film.utils;

import java.util.function.Consumer;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITextboxHelp extends UITextbox {
   public UIIcon help;
   public String link = "";

   public UITextboxHelp(int maxLength, Consumer<String> callback) {
      super(maxLength, callback);
      this.setup();
   }

   public UITextboxHelp(Consumer<String> callback) {
      super(callback);
      this.setup();
   }

   protected void setup() {
      this.help = new UIIcon(Icons.HELP, b -> UIUtils.openWebLink(this.link));
      this.help.relative(this).x(1.0F, -1).y(1).wh(18, 18).anchorX(1.0F);
      this.help.hoverColor(-7829368).iconColor(-3355444);
      this.add(this.help);
   }

   public UITextboxHelp link(String link) {
      this.link = link;
      return this;
   }
}
