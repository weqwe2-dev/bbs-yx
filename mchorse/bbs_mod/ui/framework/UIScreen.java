package mchorse.bbs_mod.ui.framework;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.PixelArt;
import mchorse.bbs_mod.importers.IImportPathProvider;
import mchorse.bbs_mod.importers.ImporterContext;
import mchorse.bbs_mod.importers.Importers;
import mchorse.bbs_mod.importers.types.IImporter;
import mchorse.bbs_mod.mixin.client.RenderTickCounterAccessor;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.utils.IFileDropListener;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.utils.FFMpegUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_9779;

@Environment(EnvType.CLIENT)
public class UIScreen extends class_437 implements IFileDropListener {
   private UIBaseMenu menu;
   private UIRenderingContext context;

   public static void open(UIBaseMenu menu) {
      class_310.method_1551().method_1507(new UIScreen(class_2561.method_43473(), menu));
   }

   public static UIBaseMenu getCurrentMenu() {
      return class_310.method_1551().field_1755 instanceof UIScreen uiScreen ? uiScreen.menu : null;
   }

   public UIScreen(class_2561 title, UIBaseMenu menu) {
      super(title);
      class_310 mc = class_310.method_1551();
      this.field_22787 = mc;
      this.menu = menu;
      this.context = new UIRenderingContext(new class_332(mc, mc.method_22940().method_23000()));
      this.menu.context.setup(this.context);
   }

   public void update() {
      this.menu.update();
   }

   public void renderInWorld(WorldRenderContext context) {
      this.menu.renderInWorld(context);
   }

   public void method_29638(List<Path> paths) {
      super.method_29638(paths);
      String[] filePaths = new String[paths.size()];
      int i = 0;

      for (Path path : paths) {
         filePaths[i] = path.toAbsolutePath().toString();
         i++;
      }

      this.acceptFilePaths(filePaths);
   }

   public void method_25432() {
      BBSModClient.setCustomGUIScale(false);
      class_310.method_1551().method_15993();
      super.method_25432();
      this.menu.onClose(null);
      if (this.menu.canHideHUD()) {
         class_310.method_1551().field_1690.field_1842 = false;
      }
   }

   public void method_49589() {
      BBSModClient.setCustomGUIScale(true);
      class_310.method_1551().method_15993();
      super.method_49589();
      this.menu.onOpen(null);
      if (this.menu.canHideHUD()) {
         class_310.method_1551().field_1690.field_1842 = true;
      }
   }

   public boolean method_25421() {
      return this.menu.canPause();
   }

   protected void method_25426() {
      super.method_25426();
      this.menu.resize(this.field_22789, this.field_22790);
   }

   public void method_25410(class_310 client, int width, int height) {
      super.method_25410(client, width, height);
      this.menu.resize(width, height);
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      try {
         return this.menu.mouseClicked((int)mouseX, (int)mouseY, button);
      } catch (Error | RuntimeException var7) {
         return this.report("mouse click", var7);
      }
   }

   private boolean report(String action, Throwable e) {
      System.err.println("[BBS UI] Unhandled exception on " + action + " in " + this.menu.getClass().getSimpleName());
      e.printStackTrace();
      if (e instanceof RuntimeException runtime) {
         throw runtime;
      } else {
         throw (Error)e;
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      return this.menu.mouseScrolled((int)mouseX, (int)mouseY, horizontalAmount, verticalAmount);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      try {
         return this.menu.mouseReleased((int)mouseX, (int)mouseY, button);
      } catch (Error | RuntimeException var7) {
         return this.report("mouse release", var7);
      }
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      try {
         return this.menu.handleKey(keyCode, scanCode, BBSRendering.lastAction, modifiers);
      } catch (Error | RuntimeException var5) {
         return this.report("key press", var5);
      }
   }

   public boolean method_16803(int keyCode, int scanCode, int modifiers) {
      return this.menu.handleKey(keyCode, scanCode, 0, modifiers);
   }

   public boolean method_25400(char chr, int modifiers) {
      this.menu.handleTextInput(chr);
      return true;
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      PixelArt.setDrawingUI(true);

      try {
         super.method_25394(context, mouseX, mouseY, delta);
         class_9779 tick = this.field_22787.method_60646();
         this.menu.context.setTransition(tick instanceof RenderTickCounterAccessor accessor ? accessor.bbs$getTickDelta() : tick.method_60637(false));
         this.menu.renderMenu(this.context, mouseX, mouseY);
         this.menu.context.render.executeRunnables();
      } finally {
         PixelArt.setDrawingUI(false);
      }
   }

   @Override
   public void acceptFilePaths(String[] paths) {
      if (this.menu != null) {
         if (!FFMpegUtils.checkFFMPEG()) {
            this.menu.context.notifyError(UIKeys.IMPORTER_FFMPEG_NOTIFICATION);
            return;
         }

         File directory = null;
         boolean open = true;

         for (IImportPathProvider provider : this.menu.getRoot().getChildren(IImportPathProvider.class)) {
            directory = provider.getImporterPath();
            if (directory != null) {
               open = false;
               break;
            }
         }

         List<File> files = new ArrayList<>();

         for (String path : paths) {
            File file = new File(path);
            if (file.exists()) {
               files.add(file);
            }
         }

         ImporterContext context = new ImporterContext(files, directory);

         for (IImporter importer : Importers.getImporters()) {
            if (importer.canImport(context)) {
               importer.importFiles(context);
               if (open) {
                  UIUtils.openFolder(context.getDestination(importer));
               }

               this.menu.context.notifySuccess(UIKeys.IMPORTER_SUCCESS_NOTIFICATION.format(importer.getName()));
               return;
            }
         }
      }
   }
}
