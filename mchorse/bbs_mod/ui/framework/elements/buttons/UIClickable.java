package mchorse.bbs_mod.ui.framework.elements.buttons;

import java.util.function.Consumer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.UIUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIClickable<T> extends UIElement {
   public Consumer<T> callback;
   protected boolean hover;
   protected boolean pressed;

   public UIClickable(Consumer<T> callback) {
      this.callback = callback;
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.isAllowed(context.mouseButton) && this.area.isInside(context)) {
         this.pressed = true;
         UIUtils.playClick();
         this.click(context.mouseButton);
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   protected boolean isAllowed(int mouseButton) {
      return mouseButton == 0;
   }

   protected void click(int mouseButton) {
      if (this.callback != null) {
         this.callback.accept(this.get());
      }
   }

   @Override
   protected void clickItselfWithoutContext(int mouseButton) {
      if (this.isAllowed(mouseButton)) {
         this.pressed = true;
         UIUtils.playClick();
         this.click(mouseButton);
      }
   }

   protected abstract T get();

   @Override
   public boolean subMouseReleased(UIContext context) {
      this.pressed = false;
      return super.subMouseReleased(context);
   }

   @Override
   public void render(UIContext context) {
      this.hover = this.area.isInside(context);
      if (this.isEnabled() && (this.hover || this.pressed)) {
         context.requestCursor(221188);
      }

      this.renderSkin(context);
      super.render(context);
   }

   protected abstract void renderSkin(UIContext var1);
}
