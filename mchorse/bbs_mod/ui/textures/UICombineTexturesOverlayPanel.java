package mchorse.bbs_mod.ui.textures;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIMessageBarOverlayPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UICombineTexturesOverlayPanel extends UIMessageBarOverlayPanel {
   public UITextbox name;
   public UITrackpad frametime;
   public UIButton combine;
   private final UICombineTexturesOverlayPanel.Callback callback;

   public UICombineTexturesOverlayPanel(IKey message, String name, UICombineTexturesOverlayPanel.Callback callback) {
      super(UIKeys.TEXTURES_BROWSER_COMBINE_TITLE, message);
      this.callback = callback;
      this.name = new UITextbox(100, null).filename();
      this.name.placeholder(UIKeys.TEXTURES_BROWSER_COMBINE_NAME);
      this.name.setText(name);
      this.name.relative(this.bar).y(-5).w(1.0F).h(20).anchorY(1.0F);
      this.frametime = new UITrackpad();
      this.frametime.limit(1.0, 32000.0, true).setValue(2.0);
      this.frametime.tooltip(UIKeys.TEXTURES_BROWSER_COMBINE_FRAMETIME);
      this.combine = new UIButton(UIKeys.TEXTURES_BROWSER_COMBINE_CONFIRM, b -> this.confirm());
      this.combine.w(80);
      this.bar.remove((UIElement)this.confirm);
      this.bar.add(this.frametime, this.combine);
      this.content.add(this.name);
   }

   @Override
   public int getContentHeight() {
      int height = super.getContentHeight();
      return height < 0 ? height : height + this.name.area.h - this.name.getFlex().y.offset;
   }

   @Override
   protected void onAdd(UIElement parent) {
      super.onAdd(parent);
      this.name.textbox.moveCursorToEnd();
      parent.getContext().focus(this.name);
   }

   @Override
   public void confirm() {
      String name = this.name.getText().trim();
      if (!name.isEmpty() && this.callback != null) {
         this.callback.combine(name, (int)this.frametime.getValue());
      }

      super.confirm();
   }

   @Environment(EnvType.CLIENT)
   public interface Callback {
      void combine(String var1, int var2);
   }
}
