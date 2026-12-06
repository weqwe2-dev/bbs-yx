package Glaxium.POV.hud.editor;

import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIItemStack;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.minecraft.class_1799;

public class UIHotbarItemKeyframeFactory extends UIKeyframeFactory<class_1799> {
   private final UIItemStack itemPicker;
   private final UITrackpad count;
   private class_1799 current;

   public UIHotbarItemKeyframeFactory(Keyframe<class_1799> var1, UIKeyframes var2) {
      super(var1, var2);
      class_1799 var3 = (class_1799)var1.getValue();
      this.current = var3 == null ? class_1799.field_8037 : var3.method_7972();
      this.itemPicker = new UIItemStack(this::onItemPicked);
      this.itemPicker.setStack(this.current);
      this.count = new UITrackpad(this::onCountChanged);
      this.count.limit(1.0, 64.0, true);
      this.count.setValue((double)Math.max(1, this.current.method_7947()));
      UIKeyframeSheet var4 = null;
      if (var2 != null && var2.getGraph() != null) {
         var4 = var2.getGraph().getSheet(var1);
      }

      if (var4 == null && var2 != null && var2.getDopeSheet() != null) {
         var4 = var2.getDopeSheet().getSheet(var1);
      }

      String var5 = var4 != null && var4.id != null ? var4.id : (var1.getParent() != null ? var1.getParent().getId() : "");
      boolean var6 = "suffocation_block".equals(var5) || var5 != null && var5.endsWith("_block");
      this.scroll.add(this.itemPicker);
      if (!var6) {
         this.scroll.add(this.count.marginTop(4));
      }
   }

   private void onItemPicked(class_1799 var1) {
      this.current = var1 != null && !var1.method_7960() ? var1.method_7972() : class_1799.field_8037;
      UIKeyframeSheet var3 = null;
      if (this.editor != null && this.editor.getGraph() != null) {
         var3 = this.editor.getGraph().getSheet(this.keyframe);
      }

      if (var3 == null && this.editor != null && this.editor.getDopeSheet() != null) {
         var3 = this.editor.getDopeSheet().getSheet(this.keyframe);
      }

      String var4 = var3 != null && var3.id != null ? var3.id : (this.keyframe.getParent() != null ? this.keyframe.getParent().getId() : "");
      boolean var2 = "suffocation_block".equals(var4) || var4 != null && var4.endsWith("_block");
      if (!this.current.method_7960() && !var2) {
         this.current.method_7939(clampCount(this.count.getValue()));
      }

      this.itemPicker.setStack(this.current);
      this.setValue(this.current);
   }

   private void onCountChanged(double var1) {
      if (!this.current.method_7960()) {
         this.current.method_7939(clampCount(var1));
         this.itemPicker.setStack(this.current);
         this.setValue(this.current);
      }
   }

   private static int clampCount(double var0) {
      return Math.max(1, Math.min(64, (int)var0));
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      super.render(var1);
   }
}
