package mchorse.bbs_mod.ui.framework.elements.context;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.EventPropagation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIContextMenu extends UIElement {
   public UIContextMenu() {
      this.eventPropagataion(EventPropagation.BLOCK_INSIDE);
   }

   public abstract boolean isEmpty();

   public void dismiss() {
      UIContext context = this.getContext();
      if (context == null || context.contextMenu == this) {
         this.removeFromParent();
      }
   }

   @Override
   public void removeFromParent() {
      UIContext context = this.getContext();
      super.removeFromParent();
      if (context != null) {
         context.dismissContextMenu(this);
      }
   }

   public abstract void setMouse(UIContext var1);

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (!this.area.isInside(context)) {
         this.removeFromParent();
      }

      return super.subMouseClicked(context);
   }

   @Override
   public boolean subKeyPressed(UIContext context) {
      if (context.isPressed(256)) {
         this.removeFromParent();
         return true;
      } else {
         return super.subKeyPressed(context);
      }
   }

   @Override
   public void render(UIContext context) {
      this.renderBackground(context);
      super.render(context);
   }

   protected void renderBackground(UIContext context) {
      context.batcher
         .dropShadow(
            this.area.x, this.area.y, this.area.ex(), this.area.ey(), 10, BBSSettings.panelShadowOpaqueColor(), BBSSettings.panelShadowTransparentColor()
         );
      this.area.render(context.batcher, BBSSettings.raisedSurface());
   }
}
