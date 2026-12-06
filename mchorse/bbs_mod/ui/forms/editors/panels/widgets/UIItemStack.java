package mchorse.bbs_mod.ui.forms.editors.panels.widgets;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import net.minecraft.class_9279;
import net.minecraft.class_9334;

@Environment(EnvType.CLIENT)
public class UIItemStack extends UIElement {
   private static final int HEIGHT = 20;
   private Consumer<class_1799> callback;
   private class_1799 stack = class_1799.field_8037;
   private boolean opened;
   private Icon placeholder;

   public UIItemStack(Consumer<class_1799> callback) {
      this.callback = callback;
      this.context(menu -> {
         menu.action(Icons.CLOSE, UIKeys.ITEM_STACK_CONTEXT_RESET, () -> {
            if (this.callback != null) {
               this.callback.accept(class_1799.field_8037);
            }

            this.setStack(class_1799.field_8037);
         });
         if (!this.stack.method_7960()) {
            menu.action(Icons.PLAYER, UIKeys.ITEM_STACK_CONTEXT_GIVE, () -> giveToPlayer(this.stack));
         }
      });
      this.h(20);
   }

   public void setStack(class_1799 stack) {
      this.stack = stack == null ? class_1799.field_8037 : stack.method_7972();
   }

   public UIItemStack placeholder(Icon icon) {
      this.placeholder = icon;
      return this;
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context) && context.mouseButton == 0) {
         this.opened = true;
         UIUnifiedPickOverlayPanel panel = UIUnifiedPickOverlayPanel.forItem(i -> {
            if (this.callback != null) {
               this.callback.accept(i);
            }

            this.setStack(i);
         }, this.stack);
         panel.onClose(a -> this.opened = false);
         UIOverlay.addOverlay(this.getContext(), panel, 0.5F, 0.75F);
         UIUtils.playClick();
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   public void render(UIContext context) {
      boolean hover = this.area.isInside(context);
      boolean empty = this.stack == null || this.stack.method_7960();
      int slot = this.area.h;
      if (hover) {
         this.area.render(context.batcher, 1140850688);
      }

      int border = this.opened ? 0xFF000000 | BBSSettings.primaryColor.get() : -5592406;
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)(this.area.x + slot), (float)this.area.ey(), border);
      context.batcher.box((float)(this.area.x + 1), (float)(this.area.y + 1), (float)(this.area.x + slot - 1), (float)(this.area.ey() - 1), -2013265920);
      if (!empty) {
         class_4587 matrices = context.batcher.getContext().method_51448();
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         matrices.method_22903();
         consumers.setUI(true);
         context.batcher.getContext().method_51427(this.stack, this.area.x + (slot - 16) / 2, this.area.my() - 8);
         consumers.setUI(false);
         matrices.method_22909();
      } else if (this.placeholder != null) {
         context.batcher.icon(this.placeholder, -1, (float)(this.area.x + (slot - 16) / 2), (float)(this.area.my() - 8));
      }

      FontRenderer font = context.batcher.getFont();
      int tx = this.area.x + slot + 5;
      int ty = this.area.y + (this.area.h - font.getHeight()) / 2;
      int maxW = this.area.ex() - tx - 4;
      if (empty) {
         context.batcher.textShadow(font.limitToWidth(UIKeys.FORMS_EDITORS_ITEM_EMPTY.get(), maxW), (float)tx, (float)ty, -7829368);
      } else {
         int color = hover ? 14540287 : -1;
         String name = this.stack.method_7964().getString();
         if (this.stack.method_7947() > 1) {
            String suffix = " ×" + this.stack.method_7947();
            name = font.limitToWidth(name, maxW - font.getWidth(suffix));
            context.batcher.textShadow(name, (float)tx, (float)ty, color);
            context.batcher.textShadow(suffix, (float)(tx + font.getWidth(name)), (float)ty, -5592406);
         } else {
            context.batcher.textShadow(font.limitToWidth(name, maxW), (float)tx, (float)ty, color);
         }
      }

      super.render(context);
   }

   static void giveToPlayer(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null && mc.field_1724.field_3944 != null) {
            class_2960 id = class_7923.field_41178.method_10221(stack.method_7909());
            StringBuilder command = new StringBuilder("give @s ").append(id);
            class_9279 customData = (class_9279)stack.method_57824(class_9334.field_49628);
            if (customData != null && !customData.method_57458()) {
               command.append("[minecraft:custom_data=").append(customData.method_57463()).append(']');
            }

            command.append(' ').append(stack.method_7947());
            mc.field_1724.field_3944.method_45730(command.toString());
         }
      }
   }
}
