package mchorse.bbs_mod.ui.textures;

import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIMessageBarOverlayPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UINewTextureOverlayPanel extends UIMessageBarOverlayPanel {
   public UITextbox name;
   public UITrackpad width;
   public UITrackpad height;
   public UIButton create;
   private final UINewTextureOverlayPanel.Callback callback;

   public UINewTextureOverlayPanel(UINewTextureOverlayPanel.Callback callback) {
      super(UIKeys.TEXTURES_BROWSER_NEW_TEXTURE_TITLE, UIKeys.TEXTURES_BROWSER_NEW_TEXTURE_DESCRIPTION);
      this.callback = callback;
      this.name = new UITextbox(100, null).filename();
      this.name.placeholder(UIKeys.TEXTURES_BROWSER_NEW_TEXTURE_NAME);
      this.name.relative(this.bar).y(-5).w(1.0F).h(20).anchorY(1.0F);
      this.width = new UITrackpad();
      this.width.limit(1.0, 4096.0, true).setValue(64.0);
      this.width.tooltip(UIKeys.SNOWSTORM_APPEARANCE_WIDTH);
      this.height = new UITrackpad();
      this.height.limit(1.0, 4096.0, true).setValue(64.0);
      this.height.tooltip(UIKeys.SNOWSTORM_APPEARANCE_HEIGHT);
      this.create = new UIButton(UIKeys.GENERAL_ADD, b -> this.confirm());
      this.create.w(80);
      this.bar.remove((UIElement)this.confirm);
      this.bar.add(this.width, this.height, this.create);
      this.content.add(this.name);
   }

   @Override
   public int getContentHeight() {
      int height = super.getContentHeight();
      return height < 0 ? height : height + this.name.area.h - this.name.getFlex().y.offset;
   }

   @Override
   public void confirm() {
      String name = this.name.getText().trim();
      if (!name.isEmpty() && this.callback != null) {
         this.callback.create(name, (int)this.width.getValue(), (int)this.height.getValue());
      }

      super.confirm();
   }

   @Environment(EnvType.CLIENT)
   public interface Callback {
      void create(String var1, int var2, int var3);
   }
}
