package Glaxium.POV.actions.screeneffect.editor;

import Glaxium.POV.actions.screeneffect.ScreenEffectPresetEntry;
import Glaxium.POV.actions.screeneffect.ScreenEffectPresets;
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

public class UIScreenEffectOverlayPanel extends UIOverlayPanel {
   public UISearchList<ScreenEffectPresetEntry> searchList;

   public UIScreenEffectOverlayPanel(IKey var1, Consumer<ScreenEffectPresetEntry> var2) {
      super(var1);
      UIScreenEffectOverlayPanel.UIScreenEffectList var3 = new UIScreenEffectOverlayPanel.UIScreenEffectList(var2x -> {
         if (var2 != null && var2x != null && !var2x.isEmpty()) {
            var2.accept(var2x.get(0));
            this.close();
         }
      });
      var3.add(ScreenEffectPresets.getAll());
      this.searchList = new UISearchList<>(var3);
      this.searchList.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -6);
      this.content.add(this.searchList);
   }

   public static class UIScreenEffectList extends UIList<ScreenEffectPresetEntry> {
      public UIScreenEffectList(Consumer<List<ScreenEffectPresetEntry>> var1) {
         super(var1);
         this.scroll.scrollItemSize = 26;
      }

      public void renderListElement(UIContext var1, ScreenEffectPresetEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var8 = this.scroll.scrollItemSize;
         RowStyle.row(var1.batcher, var4, var5, this.area.w, var8, this.rowColor(var2), this.isHeader(var2), var6, var7);
         this.renderElementPart(var1, var2, var3, var4, var5, var6, var7);
      }

      protected void renderElementPart(UIContext var1, ScreenEffectPresetEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         class_332 var8 = var1.batcher.getContext();
         if (var8 != null) {
            class_1799 var9 = var2.createIconStack();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(true);
            var8.method_51427(var9, var4 + 4, var5 + 5);
            RenderSystem.disableDepthTest();
         }

         int var10 = var4 + 24;
         var1.batcher.text(var2.name, (float)var10, (float)(var5 + 3), -1, false);
         var1.batcher.text(var2.description, (float)var10, (float)(var5 + 13), -5592406, false);
      }
   }
}
