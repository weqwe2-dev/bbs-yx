package Glaxium.POV.actions.toast.editor;

import Glaxium.POV.actions.toast.ToastPresets;
import Glaxium.POV.actions.toast.ToastTypeEntry;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import net.minecraft.class_1799;
import net.minecraft.class_332;

public class UIToastOverlayPanel extends UIOverlayPanel {
   public UISearchList<ToastTypeEntry> list;
   public Consumer<ToastTypeEntry> callback;

   public UIToastOverlayPanel(IKey var1, Consumer<ToastTypeEntry> var2) {
      super(var1);
      this.callback = var2;
      UIToastOverlayPanel.UIToastList var3 = new UIToastOverlayPanel.UIToastList(var1x -> {
         if (this.callback != null && var1x != null && !var1x.isEmpty()) {
            this.callback.accept(var1x.get(0));
            this.close();
         }
      });
      var3.add(ToastPresets.getAll());
      this.list = new UISearchList<>(var3);
      this.list.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -6);
      this.content.add(this.list);
   }

   public static class UIToastList extends UIList<ToastTypeEntry> {
      public UIToastList(Consumer<List<ToastTypeEntry>> var1) {
         super(var1);
         this.scroll.scrollItemSize = 26;
      }

      public void renderListElement(UIContext var1, ToastTypeEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var8 = this.scroll.scrollItemSize;
         RowStyle.row(var1.batcher, var4, var5, this.area.w, var8, this.rowColor(var2), this.isHeader(var2), var6, var7);
         this.renderElementPart(var1, var2, var3, var4, var5, var6, var7);
      }

      protected void renderElementPart(UIContext var1, ToastTypeEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var8 = this.scroll.scrollItemSize;
         int var9 = var4 + 4;
         int var10 = var5 + (var8 - 16) / 2;
         var1.batcher.box((float)(var9 - 1), (float)(var10 - 1), (float)(var9 + 17), (float)(var10 + 17), -872415232);
         class_332 var11 = var1.batcher.getContext();
         if (var11 != null && var2 != null) {
            class_1799 var12 = var2.createIconStack();
            RenderSystem.enableBlend();
            var11.method_51427(var12, var9, var10);
         }

         int var15 = var4 + 26;
         if (var2 != null) {
            String var13 = var2.title;
            String var14 = var2.description + " (" + var2.category + ")";
            var1.batcher.text(var13, (float)var15, (float)(var5 + 3), var2.getTitleColor(), false);
            var1.batcher.text(var14, (float)var15, (float)(var5 + 13), -5592406, false);
         }
      }

      protected String elementToString(UIContext var1, int var2, ToastTypeEntry var3) {
         return var3 == null ? "" : var3.title + " " + var3.description + " " + var3.category;
      }
   }
}
