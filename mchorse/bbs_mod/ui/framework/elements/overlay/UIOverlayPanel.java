package mchorse.bbs_mod.ui.framework.elements.overlay;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.events.UIOverlayCloseEvent;
import mchorse.bbs_mod.ui.framework.elements.utils.EventPropagation;
import mchorse.bbs_mod.ui.framework.elements.utils.UIDraggable;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class UIOverlayPanel extends UIElement {
   private static final int GRIP = 10;
   private static final int MIN_WIDTH = 160;
   private static final int MIN_HEIGHT = 60;
   public UILabel title;
   public UIElement icons;
   public UIIcon close;
   public UIElement content;
   private boolean moving;
   private int lastX;
   private int lastY;
   private int initialOffsetX;
   private int initialOffsetY;
   private boolean sizeless;
   private UIDraggable grip;
   private boolean resized;

   public UIOverlayPanel(IKey title) {
      this.title = UI.label(title);
      this.close = new UIIcon(Icons.CLOSE, b -> this.close());
      this.content = new UIElement();
      this.icons = new UIElement();
      this.title.labelAnchor(0.0F, 0.5F).relative(this).xy(6, 0).w(0.6F).h(20);
      this.icons.relative(this).x(1.0F, -20).y(0).w(20).h(1.0F).column(0).stretch();
      this.content.relative(this).xy(0, 20).w(1.0F, -20).h(1.0F, -20);
      this.icons.add(this.close);
      this.add(new IUIElement[]{this.title, this.icons, this.content});
      this.mouseEventPropagataion(EventPropagation.BLOCK_INSIDE);
   }

   public void sizeless() {
      this.sizeless = true;
   }

   public boolean isResizable() {
      return true;
   }

   public boolean wasResized() {
      return this.resized;
   }

   public void setupResize() {
      if (this.grip == null && this.isResizable()) {
         this.grip = new UIDraggable(this::dragSize);
         this.grip.rendering(this::renderGrip);
         this.grip.cursors(221191, 221191);
         this.grip.reference(() -> new Vector2i(this.area.ex(), this.area.ey()));
         this.grip.relative(this).x(1.0F, -10).y(1.0F, -10).wh(10, 10);
         this.add(this.grip);
      }
   }

   private void dragSize(UIContext context) {
      UIElement parent = this.getParent();
      float anchorX = this.flex.x.anchor;
      float anchorY = this.flex.y.anchor;
      int maxWidth = Math.max(parent.area.w, 160);
      int maxHeight = Math.max(parent.area.h, 60);
      if (anchorX < 1.0F) {
         int origin = this.area.x + (int)((float)this.area.w * anchorX);
         int width = (int)((float)(context.mouseX - origin) / (1.0F - anchorX));
         this.flex.w.max = 0;
         this.flex.w.set(0.0F, MathUtils.clamp(width, 160, maxWidth));
      }

      if (anchorY < 1.0F) {
         int origin = this.area.y + (int)((float)this.area.h * anchorY);
         int height = (int)((float)(context.mouseY - origin) / (1.0F - anchorY));
         this.flex.h.max = 0;
         this.flex.h.set(0.0F, MathUtils.clamp(height, 60, maxHeight));
      }

      this.resized = true;
      parent.resize();
   }

   private void renderGrip(UIContext context) {
      int color = this.grip.area.isInside(context) ? -3355444 : -7829368;
      int x = this.grip.area.x + 1;
      int y = this.grip.area.y + 1;

      for (int row = 0; row < 3; row++) {
         for (int column = 2 - row; column < 3; column++) {
            context.batcher.box((float)(x + column * 3), (float)(y + row * 3), (float)(x + column * 3 + 2), (float)(y + row * 3 + 2), color);
         }
      }
   }

   public void setInitialOffset(int x, int y) {
      this.initialOffsetX = x;
      this.initialOffsetY = y;
   }

   public void onClose(Consumer<UIOverlayCloseEvent> callback) {
      this.events.register(UIOverlayCloseEvent.class, callback);
   }

   public void close() {
      UIElement parent = this.getParent();
      if (parent instanceof UIOverlay) {
         ((UIOverlay)parent).closeItself();
      }
   }

   public void confirm() {
   }

   public int getPreferredWidth() {
      return -1;
   }

   public int getContentHeight() {
      return -1;
   }

   @Override
   public void resize() {
      super.resize();
      int height = this.getContentHeight();
      if (this.sizeless && height > 0 && height != this.area.h) {
         this.flex.h.max = 0;
         this.flex.h.set(0.0F, height);
         super.resize();
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.title.area.isInside(context)) {
         if (Window.isCtrlPressed()) {
            this.flex.x.offset = this.initialOffsetX;
            this.flex.y.offset = this.initialOffsetY;
            this.getParent().resize();
            return true;
         } else {
            this.moving = true;
            this.lastX = context.mouseX;
            this.lastY = context.mouseY;
            return true;
         }
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      this.moving = super.subMouseReleased(context);
      return false;
   }

   @Override
   public boolean subKeyPressed(UIContext context) {
      if (!context.isFocused() && context.isPressed(Keys.CLOSE)) {
         this.close();
         return true;
      } else if (!context.isPressed(Keys.CONFIRM) && !context.isPressed(257) && !context.isPressed(335)) {
         return super.subKeyPressed(context);
      } else {
         this.confirm();
         return true;
      }
   }

   @Override
   public void render(UIContext context) {
      if (this.moving && (context.mouseX != this.lastX || context.mouseY != this.lastY)) {
         int dx = context.mouseX - this.lastX;
         int dy = context.mouseY - this.lastY;
         int lastX = this.area.x;
         int lastY = this.area.y;
         this.flex.x.offset += dx;
         this.flex.y.offset += dy;
         this.getParent().resize();
         if (lastX == this.area.x) {
            this.flex.x.offset -= dx;
         }

         if (lastY == this.area.y) {
            this.flex.y.offset -= dy;
         }

         this.lastX = context.mouseX;
         this.lastY = context.mouseY;
      }

      this.renderBackground(context);
      super.render(context);
   }

   protected void renderBackground(UIContext context) {
      context.batcher
         .dropShadow(
            this.area.x, this.area.y, this.area.ex(), this.area.ey(), 10, BBSSettings.panelShadowOpaqueColor(), BBSSettings.panelShadowTransparentColor()
         );
      this.area.render(context.batcher, BBSSettings.raisedSurface());
      this.icons.area.render(context.batcher, BBSSettings.chromeSurface());
      if (this.close.area.isInside(context)) {
         this.close.area.render(context.batcher, -49063);
      }

      if (this.title.area.isInside(context)) {
         context.batcher.icon(Icons.ALL_DIRECTIONS, -7829368, (float)this.area.mx(), (float)this.title.area.my(), 0.5F, 0.5F);
      }
   }

   public void onClose() {
      this.events.emit(new UIOverlayCloseEvent(this));
   }
}
