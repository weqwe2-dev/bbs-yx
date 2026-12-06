package mchorse.bbs_mod.mixin.client.emotecraft;

import mchorse.bbs_mod.cubic.model.ModelAutoImporter;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.forms.editors.panels.UIModelFormPanel;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIModelFormPanel.class},
   remap = false
)
public abstract class MixinUIModelFormPanel {
   @Shadow
   public UIButton pickModel;
   @Unique
   private UIButton bbsMsImportModelsButton;
   @Unique
   private UIIcon bbsMsOpenFolderButton;

   @Inject(
      method = {"<init>(Lmchorse/bbs_mod/ui/forms/editors/forms/UIForm;)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void bbsMsAddModelImportControls(CallbackInfo var1) {
      if (this.pickModel != null && this.pickModel.getParent() != null && this.bbsMsImportModelsButton == null) {
         this.bbsMsImportModelsButton = new UIButton(IKey.constant("Import Models"), var1x -> this.bbsMsImportModels());
         this.bbsMsImportModelsButton.tooltip(IKey.constant("Scan and auto-import .bbmodel, .bbs.json, and .zip models"), Direction.LEFT);
         this.bbsMsOpenFolderButton = new UIIcon(Icons.FOLDER, var0 -> UIUtils.openFolder(ModelAutoImporter.getPrimaryImportDirectory()));
         this.bbsMsOpenFolderButton.wh(20, 20).tooltip(IKey.constant("Open Model Import Folder"), Direction.LEFT);
         UIElement var2 = UI.row(this.bbsMsImportModelsButton, this.bbsMsOpenFolderButton);
         var2.marginTop(4);
         UIElement var3 = this.pickModel.getParent();
         var3.addAfter(this.pickModel, var2);
      }
   }

   @Unique
   private void bbsMsImportModels() {
      ModelAutoImporter.ImportReport var1 = ModelAutoImporter.scanAndImport();
      String var2 = var1.importedFiles > 0
         ? "Imported " + var1.importedFiles + " model" + (var1.importedFiles == 1 ? "" : "s")
         : (var1.failedFiles > 0 ? "Import failed" : "No new models");
      this.bbsMsImportModelsButton.label = IKey.constant(var2);
   }
}
