package mchorse.bbs_mod.ui.onboarding.welcome;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.panels.landing.UILandingRow;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UINextStepsPage extends UIWelcomePage {
   private static final int COLUMN_W = 220;

   public UINextStepsPage(UIWelcomeOverlayPanel panel) {
      super(UIKeys.ONBOARDING_NEXT_TITLE, UIKeys.ONBOARDING_NEXT_SLOGAN);
      UILandingRow tutorials = new UILandingRow(
         Icons.PLAY, UIKeys.SUPPORTERS_TUTORIALS, b -> UIUtils.openWebLink("https://www.youtube.com/watch?v=yY5uE3PVd5Y&list=PLM5Z4FJ0AVdw")
      );
      UILandingRow wiki = new UILandingRow(Icons.HELP, UIKeys.SUPPORTERS_WIKI, b -> UIUtils.openWebLink("https://github.com/Wemppy4/bbs-fs/wiki"));
      UILandingRow discord = new UILandingRow(Icons.DISCORD, IKey.constant("Discord"), b -> UIUtils.openWebLink("https://discord.gg/66mVb7Ezjj"));
      UILabel keys = UI.label(UIKeys.ONBOARDING_NEXT_KEYS, 20).color(DIMMED);
      keys.labelAnchor(0.0F, 0.5F);
      UIButton start = new UIButton(UIKeys.ONBOARDING_NEXT_START, b -> panel.close());
      this.narrow(220);
      this.body.column(2).vertical().stretch();
      this.body.add(tutorials, wiki, discord, keys, new UIElement().h(8), start);
   }
}
