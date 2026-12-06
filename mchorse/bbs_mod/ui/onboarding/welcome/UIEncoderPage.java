package mchorse.bbs_mod.ui.onboarding.welcome;

import java.io.File;
import java.util.Optional;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.framework.elements.utils.UIText;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIFileDialogs;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.FFMpegUtils;
import mchorse.bbs_mod.utils.OS;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIEncoderPage extends UIWelcomePage {
   private static final String DOWNLOAD_LINK = "https://ffmpeg.org/download.html";
   private static final int STATUS_H = 20;
   private static final int BUTTON_W = 120;
   private static final int BUTTON_GAP = 4;
   private final UIText path;
   private final UIButton pick;
   private final UIButton download;
   private volatile UIEncoderPage.State state;
   private volatile String version;
   private UIEncoderPage.State laidOut;

   public UIEncoderPage() {
      super(UIKeys.ONBOARDING_ENCODER_TITLE, UIKeys.ONBOARDING_ENCODER_SLOGAN);
      UIElement status = new UIElement();
      status.h(20);
      status.add(new UIRenderable(context -> this.renderStatus(context, status.area)));
      this.path = new UIText().color(MUTED, false).lineHeight(12).textAnchorX(0.5F);
      this.updatePath();
      UIElement buttons = new UIElement();
      this.pick = new UIButton(UIKeys.ONBOARDING_ENCODER_PICK, b -> this.pick());
      this.download = new UIButton(UIKeys.ONBOARDING_ENCODER_DOWNLOAD, b -> UIUtils.openWebLink("https://ffmpeg.org/download.html"));
      this.pick.relative(buttons).y(0).w(120);
      this.download.relative(buttons).x(0.5F, 2).y(0).w(120);
      this.download.setVisible(false);
      buttons.h(16);
      buttons.add(this.pick, this.download);
      this.body.column(8).vertical().stretch();
      this.body.add(status, this.path, new UIElement().h(4), buttons);
   }

   @Override
   public void onShown() {
      if (this.state == null) {
         this.check();
      }
   }

   @Override
   public void render(UIContext context) {
      if (this.laidOut != this.state) {
         boolean missing = this.state == UIEncoderPage.State.MISSING;
         this.laidOut = this.state;
         this.download.setVisible(missing);
         if (missing) {
            this.pick.x(0.5F, -2).anchorX(1.0F);
         } else {
            this.pick.x(0.5F).anchorX(0.5F);
         }

         this.body.resize();
      }

      super.render(context);
   }

   private void updatePath() {
      this.path.text(IKey.constant(BBSSettings.videoEncoderPath.get()));
      this.body.resize();
   }

   private void check() {
      this.state = UIEncoderPage.State.CHECKING;
      Thread thread = new Thread(() -> {
         Optional<String> version = FFMpegUtils.version();
         this.version = version.orElse(null);
         this.state = version.isPresent() ? UIEncoderPage.State.FOUND : UIEncoderPage.State.MISSING;
      }, "BBS ffmpeg check");
      thread.setDaemon(true);
      thread.start();
   }

   private void pick() {
      String[] patterns = OS.CURRENT == OS.WINDOWS ? new String[]{"*.exe"} : null;
      File current = new File(BBSSettings.videoEncoderPath.get());
      UIFileDialogs.pickFile(UIKeys.GENERAL_DIALOG_ENCODER, current.isFile() ? current : null, patterns, UIKeys.GENERAL_DIALOG_ENCODER, file -> {
         if (file != null) {
            BBSSettings.videoEncoderPath.set(file.getAbsolutePath());
            this.updatePath();
            this.check();
         }
      });
   }

   private void renderStatus(UIContext context, Area area) {
      FontRenderer font = context.batcher.getFont();
      UIEncoderPage.State state = this.state == null ? UIEncoderPage.State.CHECKING : this.state;
      Icon icon;
      int color;
      String label;
      switch (state) {
         case FOUND:
            icon = Icons.CHECKMARK;
            color = -10888896;
            label = UIKeys.ONBOARDING_ENCODER_FOUND.format(this.version).get();
            break;
         case MISSING:
            icon = Icons.EXCLAMATION;
            color = -49063;
            label = UIKeys.ONBOARDING_ENCODER_MISSING.get();
            break;
         default:
            icon = Icons.REFRESH;
            color = DIMMED;
            label = UIKeys.ONBOARDING_ENCODER_CHECKING.get();
      }

      label = font.limitToWidth(label, area.w - 24);
      int x = area.mx() - (font.getWidth(label) + 20) / 2;
      context.batcher.icon(icon, color, (float)x, (float)area.my(), 0.0F, 0.5F);
      context.batcher.text(label, (float)(x + 20), (float)(area.my() - font.getHeight() / 2), -1, false);
   }

   @Environment(EnvType.CLIENT)
   private static enum State {
      CHECKING,
      FOUND,
      MISSING;
   }
}
