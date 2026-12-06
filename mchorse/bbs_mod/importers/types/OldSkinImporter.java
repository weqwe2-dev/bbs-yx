package mchorse.bbs_mod.importers.types;

import java.io.File;
import java.io.FileInputStream;
import mchorse.bbs_mod.importers.ImporterContext;
import mchorse.bbs_mod.importers.ImporterUtils;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.math.Operation;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.utils.PNGEncoder;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class OldSkinImporter implements IImporter {
   public static void convertSkin(File in, File out) throws Exception {
      try (FileInputStream stream = new FileInputStream(in)) {
         Pixels source = Pixels.fromPNGStream(stream);
         float s = (float)source.width / 64.0F;
         Pixels destination = Pixels.fromSize((int)(64.0F * s), (int)(64.0F * s));
         drawImage(source, destination, 0.0F, 0.0F, 64.0F, 32.0F, 0.0F, 0.0F, 64.0F, 32.0F, s);
         drawImage(source, destination, 24.0F, 48.0F, 20.0F, 52.0F, 4.0F, 16.0F, 8.0F, 20.0F, s);
         drawImage(source, destination, 28.0F, 48.0F, 24.0F, 52.0F, 8.0F, 16.0F, 12.0F, 20.0F, s);
         drawImage(source, destination, 20.0F, 52.0F, 16.0F, 64.0F, 8.0F, 20.0F, 12.0F, 32.0F, s);
         drawImage(source, destination, 24.0F, 52.0F, 20.0F, 64.0F, 4.0F, 20.0F, 8.0F, 32.0F, s);
         drawImage(source, destination, 28.0F, 52.0F, 24.0F, 64.0F, 0.0F, 20.0F, 4.0F, 32.0F, s);
         drawImage(source, destination, 32.0F, 52.0F, 28.0F, 64.0F, 12.0F, 20.0F, 16.0F, 32.0F, s);
         drawImage(source, destination, 40.0F, 48.0F, 36.0F, 52.0F, 44.0F, 16.0F, 48.0F, 20.0F, s);
         drawImage(source, destination, 44.0F, 48.0F, 40.0F, 52.0F, 48.0F, 16.0F, 52.0F, 20.0F, s);
         drawImage(source, destination, 36.0F, 52.0F, 32.0F, 64.0F, 48.0F, 20.0F, 52.0F, 32.0F, s);
         drawImage(source, destination, 40.0F, 52.0F, 36.0F, 64.0F, 44.0F, 20.0F, 48.0F, 32.0F, s);
         drawImage(source, destination, 44.0F, 52.0F, 40.0F, 64.0F, 40.0F, 20.0F, 44.0F, 32.0F, s);
         drawImage(source, destination, 48.0F, 52.0F, 44.0F, 64.0F, 52.0F, 20.0F, 56.0F, 32.0F, s);
         source.delete();
         PNGEncoder.writeToFile(destination, out);
         destination.delete();
      }
   }

   private static void drawImage(
      Pixels source, Pixels destination, float dx1, float dy1, float dx2, float dy2, float sx1, float sy1, float sx2, float sy2, float scale
   ) {
      destination.drawPixels(
         source,
         (int)(dx1 * scale),
         (int)(dy1 * scale),
         (int)(dx2 * scale),
         (int)(dy2 * scale),
         (int)(sx1 * scale),
         (int)(sy1 * scale),
         (int)(sx2 * scale),
         (int)(sy2 * scale)
      );
   }

   @Override
   public IKey getName() {
      return UIKeys.IMPORTER_OLD_SKIN;
   }

   @Override
   public boolean canImport(ImporterContext context) {
      for (File file : context.files) {
         if (!this.isOldSkin(file)) {
            return false;
         }
      }

      return true;
   }

   private boolean isOldSkin(File file) {
      Vector2i vector2i = PNGEncoder.readSize(file);
      return vector2i == null ? false : Operation.equals((double)Math.abs((float)vector2i.x / (float)vector2i.y), 2.0);
   }

   @Override
   public void importFiles(ImporterContext context) {
      for (File file : context.files) {
         try {
            File destination = context.getDestination(this);
            convertSkin(file, new File(destination, ImporterUtils.getName(destination, file.getName())));
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }
}
