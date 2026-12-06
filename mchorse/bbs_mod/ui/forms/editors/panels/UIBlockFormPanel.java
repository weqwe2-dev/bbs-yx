package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.BlockForm;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIBlockStateEditor;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBlockFormPanel extends UIFormPanel<BlockForm> {
   public UIBlockStateEditor stateEditor = new UIBlockStateEditor(blockState -> this.form.blockState.set(blockState));

   public UIBlockFormPanel(UIForm editor) {
      super(editor);
      this.options.add(new IUIElement[]{UIValues.color(() -> this.form.color).withAlpha(), this.stateEditor});
   }

   public void startEdit(BlockForm form) {
      super.startEdit(form);
      this.stateEditor.setBlockState(this.form.blockState.get());
   }
}
