package mchorse.bbs_mod.ui.utils.presets;

import java.util.function.Supplier;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.utils.presets.PresetManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UICopyPasteController {
   public final PresetManager manager;
   public final String copyPrefix;
   private Supplier<MapType> supplier;
   private UICopyPasteController.IPaste consumer;
   private Supplier<Boolean> canCopy;
   private Supplier<Boolean> canPaste;
   private IKey copyLabel = UIKeys.GENERAL_COPY;
   private IKey pasteLabel = UIKeys.GENERAL_PASTE;

   public UICopyPasteController(PresetManager manager, String copyPrefix) {
      this.manager = manager;
      this.copyPrefix = copyPrefix;
   }

   public UICopyPasteController labels(IKey copy, IKey paste) {
      this.copyLabel = copy;
      this.pasteLabel = paste;
      return this;
   }

   public UICopyPasteController supplier(Supplier<MapType> supplier) {
      this.supplier = supplier;
      return this;
   }

   public UICopyPasteController consumer(UICopyPasteController.IPaste consumer) {
      this.consumer = consumer;
      return this;
   }

   public UICopyPasteController canCopy(Supplier<Boolean> canCopy) {
      this.canCopy = canCopy;
      return this;
   }

   public UICopyPasteController canPaste(Supplier<Boolean> canPaste) {
      this.canPaste = canPaste;
      return this;
   }

   public UICopyPasteController.IPaste getConsumer() {
      return this.consumer;
   }

   public Supplier<MapType> getSupplier() {
      return this.supplier;
   }

   public boolean copy() {
      MapType type = this.supplier.get();
      if (type != null) {
         Window.setClipboard(type, this.copyPrefix);
      }

      return type != null;
   }

   public boolean paste(int mouseX, int mouseY) {
      MapType type = Window.getClipboardMap(this.copyPrefix);
      if (type != null) {
         this.consumer.paste(type, mouseX, mouseY);
      }

      return type != null;
   }

   public void openPresets(UIContext context, int mouseX, int mouseY) {
      UIOverlay.addOverlay(context, new UIPresetsOverlayPanel(this, mouseX, mouseY), 240, 0.5F);
   }

   public boolean canCopy() {
      return this.canCopy == null || this.canCopy.get();
   }

   public boolean canPaste() {
      return !this.canPreviewPresets() ? false : Window.getClipboardMap(this.copyPrefix) != null;
   }

   public boolean canPreviewPresets() {
      return this.canPaste == null || this.canPaste.get();
   }

   public void install(ContextMenuManager menu, UIContext context) {
      this.install(menu, context, 0, 0);
   }

   public void install(ContextMenuManager menu, UIContext context, int mouseX, int mouseY) {
      this.installClipboard(menu, mouseX, mouseY);
      menu.icon(MenuVerb.PRESETS, () -> this.openPresets(context, mouseX, mouseY)).enabled(this.canPreviewPresets());
   }

   public void installClipboard(ContextMenuManager menu, int mouseX, int mouseY) {
      menu.icon(MenuVerb.COPY, this::copy).label(this.copyLabel).enabled(this.canCopy());
      menu.icon(MenuVerb.PASTE, () -> this.paste(mouseX, mouseY)).label(this.pasteLabel).enabled(this.canPaste());
   }

   @Environment(EnvType.CLIENT)
   public interface IPaste {
      void paste(MapType var1, int var2, int var3);
   }
}
