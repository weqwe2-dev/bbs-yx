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
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_4587;

@Environment(EnvType.CLIENT)
public class UIBlockStateEditor extends UIElement {
   private static final int HEIGHT = 20;
   private final Consumer<class_2680> callback;
   private class_2680 blockState;
   private boolean opened;

   public UIBlockStateEditor(Consumer<class_2680> callback) {
      this.callback = callback;
      this.blockState = class_2246.field_10124.method_9564();
      this.context(menu -> {
         class_1792 item = this.blockState.method_26204().method_8389();
         if (item != class_1802.field_8162) {
            menu.action(Icons.PLAYER, UIKeys.ITEM_STACK_CONTEXT_GIVE, () -> UIItemStack.giveToPlayer(new class_1799(item)));
         }
      });
      this.h(20);
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context) && context.mouseButton == 0) {
         this.opened = true;
         UIUnifiedPickOverlayPanel panel = UIUnifiedPickOverlayPanel.forBlock(state -> this.acceptBlockState(state), this.blockState);
         panel.onClose(a -> this.opened = false);
         UIOverlay.addOverlay(this.getContext(), panel, 0.5F, 0.75F);
         UIUtils.playClick();
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   public void setBlockState(class_2680 blockState) {
      this.blockState = blockState == null ? class_2246.field_10124.method_9564() : blockState;
   }

   private void acceptBlockState(class_2680 blockState) {
      this.blockState = blockState == null ? class_2246.field_10124.method_9564() : blockState;
      if (this.callback != null) {
         this.callback.accept(this.blockState);
      }
   }

   @Override
   public void render(UIContext context) {
      boolean hover = this.area.isInside(context);
      boolean empty = this.blockState == null || this.blockState.method_26215();
      int slot = this.area.h;
      if (hover) {
         this.area.render(context.batcher, 1140850688);
      }

      int border = this.opened ? 0xFF000000 | BBSSettings.primaryColor.get() : -5592406;
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)(this.area.x + slot), (float)this.area.ey(), border);
      context.batcher.box((float)(this.area.x + 1), (float)(this.area.y + 1), (float)(this.area.x + slot - 1), (float)(this.area.ey() - 1), -2013265920);
      class_1799 stack = empty ? class_1799.field_8037 : new class_1799(this.blockState.method_26204().method_8389());
      if (!stack.method_7960()) {
         class_4587 matrices = context.batcher.getContext().method_51448();
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         matrices.method_22903();
         consumers.setUI(true);
         context.batcher.getContext().method_51427(stack, this.area.x + (slot - 16) / 2, this.area.my() - 8);
         consumers.setUI(false);
         matrices.method_22909();
      }

      FontRenderer font = context.batcher.getFont();
      int tx = this.area.x + slot + 5;
      int ty = this.area.y + (this.area.h - font.getHeight()) / 2;
      int maxW = this.area.ex() - tx - 4;
      String label = empty ? UIKeys.FORMS_EDITORS_BLOCK_EMPTY.get() : this.blockState.method_26204().method_9518().getString();
      int color = empty ? -7829368 : (hover ? 14540287 : -1);
      context.batcher.textShadow(font.limitToWidth(label, maxW), (float)tx, (float)ty, color);
      super.render(context);
   }
}
