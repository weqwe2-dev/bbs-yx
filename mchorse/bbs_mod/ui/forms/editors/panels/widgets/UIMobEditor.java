package mchorse.bbs_mod.ui.forms.editors.panels.widgets;

import java.util.function.BiConsumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1299;
import net.minecraft.class_1799;
import net.minecraft.class_1826;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_7923;

@Environment(EnvType.CLIENT)
public class UIMobEditor extends UIElement {
   private static final int HEIGHT = 20;
   private final BiConsumer<String, String> callback;
   private String mobID = "";
   private String mobNBT = "";
   private boolean opened;
   private Runnable onClose;

   public UIMobEditor(BiConsumer<String, String> callback) {
      this.callback = callback;
      this.h(20);
   }

   public UIMobEditor onClose(Runnable onClose) {
      this.onClose = onClose;
      return this;
   }

   public void set(String mobID, String mobNBT) {
      this.mobID = mobID == null ? "" : mobID;
      this.mobNBT = mobNBT == null ? "" : mobNBT;
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context) && context.mouseButton == 0) {
         this.opened = true;
         UIUnifiedPickOverlayPanel panel = UIUnifiedPickOverlayPanel.forMob(this::accept, this.mobID, this.mobNBT);
         panel.onClose(a -> {
            this.opened = false;
            if (this.onClose != null) {
               this.onClose.run();
            }
         });
         UIOverlay.addOverlay(this.getContext(), panel, 0.5F, 0.75F);
         UIUtils.playClick();
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   private void accept(String mobID, String mobNBT) {
      this.set(mobID, mobNBT);
      if (this.callback != null) {
         this.callback.accept(this.mobID, this.mobNBT);
      }
   }

   private class_1799 getSpawnEgg() {
      try {
         class_1299<?> type = (class_1299<?>)class_7923.field_41177.method_10223(class_2960.method_60654(this.mobID));
         class_1826 egg = class_1826.method_8019(type);
         return egg == null ? class_1799.field_8037 : new class_1799(egg);
      } catch (Exception var3) {
         return class_1799.field_8037;
      }
   }

   @Override
   public void render(UIContext context) {
      boolean hover = this.area.isInside(context);
      int slot = this.area.h;
      if (hover) {
         this.area.render(context.batcher, 1140850688);
      }

      int border = this.opened ? 0xFF000000 | BBSSettings.primaryColor.get() : -5592406;
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)(this.area.x + slot), (float)this.area.ey(), border);
      context.batcher.box((float)(this.area.x + 1), (float)(this.area.y + 1), (float)(this.area.x + slot - 1), (float)(this.area.ey() - 1), -2013265920);
      class_1799 stack = this.getSpawnEgg();
      if (!stack.method_7960()) {
         class_4587 matrices = context.batcher.getContext().method_51448();
         CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
         matrices.method_22903();
         consumers.setUI(true);
         context.batcher.getContext().method_51427(stack, this.area.x + (slot - 16) / 2, this.area.my() - 8);
         consumers.setUI(false);
         matrices.method_22909();
      } else {
         context.batcher.icon(Icons.MORPH, -1, (float)(this.area.x + (slot - 16) / 2), (float)(this.area.my() - 8));
      }

      FontRenderer font = context.batcher.getFont();
      int tx = this.area.x + slot + 5;
      int ty = this.area.y + (this.area.h - font.getHeight()) / 2;
      int maxW = this.area.ex() - tx - 4;
      String label = UIUnifiedPickOverlayPanel.mobLabel(this.mobID);
      int color = hover ? 14540287 : -1;
      context.batcher.textShadow(font.limitToWidth(label, maxW), (float)tx, (float)ty, color);
      super.render(context);
   }
}
