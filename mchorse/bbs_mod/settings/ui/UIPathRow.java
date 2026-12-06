package mchorse.bbs_mod.settings.ui;

import java.io.File;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIPathRow implements UISettingsLayout.IValueRow {
   protected final ValueString path;

   public UIPathRow(ValueString path) {
      this.path = path;
   }

   @Override
   public List<BaseValue> getValues() {
      return Collections.singletonList(this.path);
   }

   @Override
   public List<UIElement> create(UIElement ui) {
      UITextbox textbox = UIValueFactory.stringUI(this.path, null);
      UIIcon folder = new UIIcon(Icons.FOLDER, b -> this.pick(textbox));
      textbox.tooltip(L10n.lang(UIValueFactory.getValueCommentKey(this.path)));
      folder.tooltip(this.getTooltip());
      folder.wh(Icons.FOLDER.w, 16);
      UIElement row = new UIElement();
      row.row(4).height(16);
      row.add(textbox, folder);
      UILabel label = UIValueFactory.label(this.path);
      label.h(10);
      UIElement column = new UIElement();
      column.column(1).vertical().stretch();
      column.add(label, row);
      column.context(menu -> this.context(menu, column, textbox));
      return Collections.singletonList(UIValueFactory.commetTooltip(column, this.path));
   }

   protected void set(UITextbox textbox, File file) {
      String picked = file.getAbsolutePath();
      this.path.set(picked);
      textbox.setText(picked);
   }

   protected abstract IKey getTooltip();

   protected abstract void pick(UITextbox var1);

   protected abstract void context(ContextMenuManager var1, UIElement var2, UITextbox var3);
}
