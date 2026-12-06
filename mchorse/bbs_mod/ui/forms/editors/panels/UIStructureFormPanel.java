package mchorse.bbs_mod.ui.forms.editors.panels;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.forms.structure.StructureManager;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIStringOverlayPanel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_7924;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIStructureFormPanel extends UIFormPanel<StructureForm> {
   public UIButton structure = new UIButton(L10n.lang("bbs.ui.forms.editors.structure.pick_structure"), b -> this.openStructurePicker());
   public UIIcon openFolder = new UIIcon(Icons.FOLDER, b -> {
      File folder = StructureManager.getAssetsFolder();
      folder.mkdirs();
      UIUtils.openFolder(folder);
   });
   public UIButton biome;
   public UITrackpad originX;
   public UITrackpad originY;
   public UITrackpad originZ;

   public UIStructureFormPanel(UIForm editor) {
      super(editor);
      this.openFolder.tooltip(L10n.lang("bbs.ui.forms.editors.structure.open_folder"));
      this.biome = new UIButton(L10n.lang("bbs.ui.forms.editors.structure.pick_biome"), b -> this.openBiomePicker());
      this.originX = this.createOriginTrackpad(16728153, UIKeys.GENERAL_X);
      this.originY = this.createOriginTrackpad(5888320, UIKeys.GENERAL_Y);
      this.originZ = this.createOriginTrackpad(4223999, UIKeys.GENERAL_Z);
      this.options.add(new IUIElement[]{UI.row(this.structure, this.openFolder), this.biome});
      this.options.add(new IUIElement[]{UI.label(L10n.lang("bbs.ui.forms.editors.structure.origin")), UI.row(this.originX, this.originY, this.originZ)});
   }

   private UITrackpad createOriginTrackpad(int color, IKey axis) {
      UITrackpad trackpad = new UITrackpad(v -> this.updateOrigin());
      trackpad.block().onlyNumbers();
      trackpad.tooltip(IKey.constant("%s (%s)").format(L10n.lang("bbs.ui.forms.editors.structure.origin"), axis));
      trackpad.textbox.setColor(color);
      return trackpad;
   }

   private void updateOrigin() {
      this.form.origin.set(new Vector3f((float)this.originX.getValue(), (float)this.originY.getValue(), (float)this.originZ.getValue()));
   }

   private void openStructurePicker() {
      StructureManager.invalidate();
      UIStringOverlayPanel panel = new UIStringOverlayPanel(
         L10n.lang("bbs.ui.forms.editors.structure.pick_structure"), StructureManager.getStructureIds(), str -> this.form.structure.set(str == null ? "" : str)
      );
      panel.set(this.form.structure.get());
      UIOverlay.addOverlay(this.getContext(), panel, 240, 280);
   }

   private void openBiomePicker() {
      List<String> ids = new ArrayList<>();
      class_638 world = class_310.method_1551().field_1687;
      if (world != null) {
         for (class_2960 id : world.method_30349().method_30530(class_7924.field_41236).method_10235()) {
            ids.add(id.toString());
         }
      }

      UIStringOverlayPanel panel = new UIStringOverlayPanel(L10n.lang("bbs.ui.forms.editors.structure.pick_biome"), false, ids, str -> this.form.biome.set(str));
      panel.set(this.form.biome.get());
      UIOverlay.addOverlay(this.getContext(), panel, 240, 280);
   }

   public void startEdit(StructureForm form) {
      super.startEdit(form);
      Vector3f origin = form.origin.get();
      this.originX.setValue((double)origin.x);
      this.originY.setValue((double)origin.y);
      this.originZ.setValue((double)origin.z);
   }
}
