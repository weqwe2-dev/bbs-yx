package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.ItemForm;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIItemStack;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_811;

@Environment(EnvType.CLIENT)
public class UIItemFormPanel extends UIFormPanel<ItemForm> {
   public UIButton modelTransform = new UIButton(IKey.EMPTY, b -> this.getContext().replaceContextMenu(menu -> {
         for (class_811 value : class_811.values()) {
            if (this.form.modelTransform.get() == value) {
               menu.action(Icons.LINE, IKey.constant(value.method_15434()), true, () -> {
               });
            } else {
               menu.action(Icons.LINE, IKey.constant(value.method_15434()), () -> this.setModelTransform(value));
            }
         }
      }));
   public UIItemStack itemStackEditor = new UIItemStack(itemStack -> this.form.stack.set(itemStack.method_7972()));

   public UIItemFormPanel(UIForm editor) {
      super(editor);
      this.options
         .add(
            new IUIElement[]{
               UIValues.color(() -> this.form.color).withAlpha(), UI.labelRow(UIKeys.FORMS_EDITORS_ITEM_TRANSFORMS, this.modelTransform), this.itemStackEditor
            }
         );
   }

   private void setModelTransform(class_811 value) {
      this.form.modelTransform.set(value);
      this.modelTransform.label = IKey.constant(value.method_15434());
   }

   public void startEdit(ItemForm form) {
      super.startEdit(form);
      this.modelTransform.label = IKey.constant(form.modelTransform.get().method_15434());
      this.itemStackEditor.setStack(form.stack.get());
   }
}
