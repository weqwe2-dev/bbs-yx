package mchorse.bbs_mod.ui.onboarding.welcome;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.ui.UIValueFactory;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.input.UIColor;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAppearancePage extends UIWelcomePage {
   private static final int SWATCH_H = 40;
   private final UIColor primary = UIValueFactory.colorUI(BBSSettings.primaryColor, null);
   private final UIColor secondary = UIValueFactory.colorUI(BBSSettings.secondaryColor, null);

   public UIAppearancePage() {
      super(UIKeys.ONBOARDING_APPEARANCE_TITLE, UIKeys.ONBOARDING_APPEARANCE_SLOGAN);
      UIElement colors = new UIElement();
      UIElement swatches = new UIElement();
      colors.row(8).height(16);
      colors.add(this.primary, this.secondary);
      swatches.row(6).height(40);
      swatches.add(
         this.swatch(UIKeys.ONBOARDING_APPEARANCE_SWATCH_DARK, 1514274, 16724546),
         this.swatch(UIKeys.ONBOARDING_APPEARANCE_SWATCH_LIGHT, 15987699, 14690106),
         this.swatch(UIKeys.ONBOARDING_APPEARANCE_SWATCH_WARM, 2301208, 15769648),
         this.swatch(UIKeys.ONBOARDING_APPEARANCE_SWATCH_COOL, 1514274, 5020927)
      );
      this.body.column(12).vertical().stretch();
      this.body.add(colors, swatches);
   }

   private UIAppearancePage.UISwatch swatch(IKey label, int secondary, int primary) {
      return new UIAppearancePage.UISwatch(label, secondary, primary, s -> this.apply(s.secondary, s.primary));
   }

   private void apply(int secondary, int primary) {
      BBSSettings.secondaryColor.set(Integer.valueOf(secondary));
      BBSSettings.primaryColor.set(Integer.valueOf(primary));
      this.secondary.setColor(secondary);
      this.primary.setColor(primary);
   }

   @Environment(EnvType.CLIENT)
   private static class UISwatch extends UIClickable<UIAppearancePage.UISwatch> {
      public final IKey label;
      public final int secondary;
      public final int primary;

      public UISwatch(IKey label, int secondary, int primary, Consumer<UIAppearancePage.UISwatch> callback) {
         super(callback);
         this.label = label;
         this.secondary = secondary;
         this.primary = primary;
      }

      protected UIAppearancePage.UISwatch get() {
         return this;
      }

      @Override
      protected void renderSkin(UIContext context) {
         FontRenderer font = context.batcher.getFont();
         Area area = this.area;
         int tileH = area.h - font.getHeight() - 4;
         boolean current = (BBSSettings.secondaryColor.get() & 16777215) == this.secondary && (BBSSettings.primaryColor.get() & 16777215) == this.primary;
         context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + tileH), 0xFF000000 | this.secondary);
         context.batcher
            .box((float)(area.mx() - 4), (float)(area.y + tileH / 2 - 4), (float)(area.mx() + 4), (float)(area.y + tileH / 2 + 4), 0xFF000000 | this.primary);
         if (current) {
            context.batcher.outline((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + tileH), 0xFF000000 | this.primary, 2);
         } else if (this.hover) {
            context.batcher.outline((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + tileH), Colors.setA(-1, 0.5F), 1);
         }

         String label = font.limitToWidth(this.label.get(), area.w);
         context.batcher.text(label, (float)(area.mx() - font.getWidth(label) / 2), (float)(area.y + tileH + 4), this.hover ? -1 : UIWelcomePage.DIMMED, false);
      }
   }
}
