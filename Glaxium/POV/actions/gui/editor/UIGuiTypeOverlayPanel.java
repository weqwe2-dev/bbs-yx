package Glaxium.POV.actions.gui.editor;

import Glaxium.POV.actions.gui.GuiTypeEntry;
import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;

public class UIGuiTypeOverlayPanel extends UIOverlayPanel {
   public final UISearchList<GuiTypeEntry> list;
   private final Consumer<GuiTypeEntry> callback;

   public UIGuiTypeOverlayPanel(Consumer<GuiTypeEntry> var1, String var2) {
      super(IKey.constant("GUI Type"));
      this.callback = var1;
      UIGuiTypeList var3 = new UIGuiTypeList(var1x -> {
         if (var1x != null && !var1x.isEmpty() && this.callback != null) {
            this.callback.accept(var1x.get(0));
            this.close();
         }
      });
      this.list = new UISearchList<>(var3);
      this.list.label(IKey.constant("Search..."));
      this.list.list.background();
      this.list.list.add(GuiTypeEntry.getAll());
      GuiTypeEntry var4 = GuiTypeEntry.findById(var2);
      if (var4 != null) {
         this.list.list.setCurrentScroll(var4);
      }

      this.list.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -12);
      this.content.add(this.list);
   }

   @Override
   protected void onAdd(UIElement var1) {
      super.onAdd(var1);
      if (this.getContext() != null && this.list != null && this.list.search != null) {
         this.getContext().focus(this.list.search);
      }
   }
}
