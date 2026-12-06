package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.BillboardForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.utils.UICropOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.UITexturePicker;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import mchorse.bbs_mod.utils.Direction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBillboardFormPanel extends UIFormPanel<BillboardForm> {
   public UIButton pick = new UIButton(
      UIKeys.FORMS_EDITORS_BILLBOARD_PICK_TEXTURE, b -> UITexturePicker.open(this.getContext(), this.form.texture.get(), l -> this.form.texture.set(l))
   );

   public UIBillboardFormPanel(UIForm editor) {
      super(editor);
      UIValues.resettable(this.pick, () -> this.form.texture, null);
      UIButton openCrop = new UIButton(
         UIKeys.FORMS_EDITORS_BILLBOARD_EDIT_CROP,
         b -> UIOverlay.addOverlay(this.getContext(), new UICropOverlayPanel(this.form.texture.get(), this.form.crop.get()), 0.5F, 0.5F)
      );
      this.options
         .add(
            new IUIElement[]{
               this.pick,
               UIValues.color(() -> this.form.color).direction(Direction.LEFT).withAlpha(),
               UIValues.toggle(UIKeys.FORMS_EDITORS_BILLBOARD_TITLE, () -> this.form.billboard),
               UIValues.toggle(UIKeys.TEXTURES_LINEAR, () -> this.form.linear),
               UIValues.toggle(UIKeys.TEXTURES_MIPMAP, () -> this.form.mipmap)
            }
         );
      this.options
         .add(
            new IUIElement[]{
               UI.label(UIKeys.FORMS_EDITORS_BILLBOARD_CROP).marginTop(3),
               openCrop,
               UIValues.toggle(UIKeys.FORMS_EDITORS_BILLBOARD_RESIZE_CROP, () -> this.form.resizeCrop)
            }
         );
      this.options
         .add(
            new IUIElement[]{
               UI.label(UIKeys.FORMS_EDITORS_BILLBOARD_UV_SHIFT).marginTop(3),
               UI.row(
                  UIValues.trackpad(() -> this.form.offsetX).tooltip(UIKeys.FORMS_EDITORS_BILLBOARD_OFFSET_X),
                  UIValues.trackpad(() -> this.form.offsetY).tooltip(UIKeys.FORMS_EDITORS_BILLBOARD_OFFSET_Y)
               ),
               UIValues.trackpad(() -> this.form.rotation).tooltip(UIKeys.FORMS_EDITORS_BILLBOARD_ROTATION),
               UIValues.toggle(UIKeys.FORMS_EDITORS_BILLBOARD_SHADING, () -> this.form.shading)
            }
         );
   }
}
