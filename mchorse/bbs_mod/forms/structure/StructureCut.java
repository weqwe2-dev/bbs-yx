package mchorse.bbs_mod.forms.structure;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.ui.UIKeys;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class StructureCut {
   private static String pendingName;
   private static Consumer<Boolean> pendingCallback;

   public static String nextPath(String filmId) {
      String folder = sanitize(filmId) + "/";
      String prefix = StructureManager.assetId(folder);
      List<String> ids = StructureManager.getStructureIds();
      int last = 0;

      for (String id : ids) {
         if (id.startsWith(prefix)) {
            try {
               last = Math.max(last, Integer.parseInt(id.substring(prefix.length())));
            } catch (NumberFormatException var8) {
            }
         }
      }

      return folder + (last + 1);
   }

   private static String sanitize(String id) {
      String path = id.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replaceAll("[^a-z0-9/._-]", "");
      return path.isEmpty() ? "film" : path;
   }

   public static void request(String name, class_2338 min, class_2338 max, Consumer<Boolean> callback) {
      pendingName = name;
      pendingCallback = callback;
      ClientNetwork.sendCutStructure(name, min, max);
   }

   public static void onCut(boolean ok, String name) {
      class_310 mc = class_310.method_1551();
      Consumer<Boolean> callback = pendingCallback;
      StructureManager.invalidate();
      if (mc.field_1724 != null) {
         mc.field_1724
            .method_7353(
               class_2561.method_43470((ok ? UIKeys.STRUCTURE_CUT_DONE : UIKeys.STRUCTURE_CUT_FAILED).format(StructureManager.assetId(name)).get()), true
            );
      }

      if (ok) {
         StructureSelection.clear();
      }

      pendingCallback = null;
      if (callback != null && name.equals(pendingName)) {
         callback.accept(ok);
      }

      pendingName = null;
   }
}
