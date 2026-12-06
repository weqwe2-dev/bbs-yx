package mchorse.bbs_mod.ui.film.utils.shader;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.ui.film.clips.UICurveClip;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.utils.iris.IrisShaderMenu;
import mchorse.bbs_mod.utils.iris.ShaderMenu;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public final class ShaderCurvePicker {
   private ShaderCurvePicker() {
   }

   public static boolean open(UIContext context, List<String> existing, Consumer<String> callback) {
      if (!FabricLoader.getInstance().isModLoaded("iris")) {
         return false;
      } else {
         ShaderMenu menu;
         Map<String, String> languageMap;
         try {
            menu = IrisShaderMenu.buildShaderMenu();
            if (menu == null) {
               return false;
            }

            languageMap = IrisShaderMenu.getShadersRawLanguageMap(BBSModClient.getLanguageKey());
         } catch (LinkageError var9) {
            return false;
         }

         List<String> addedChannels = new ArrayList<>(existing);
         Consumer<String> onAddOptionId = id -> {
            String channel = "curve." + id;
            callback.accept(channel);
            addedChannels.add(channel);
         };
         Runnable openLegacy = () -> UICurveClip.offerCurveKeyList(context, addedChannels, callback);
         UIShaderOptionPicker picker = new UIShaderOptionPicker(menu, languageMap, collectAddedOptionIds(existing), onAddOptionId, openLegacy);
         UIOverlay.addOverlay(context, picker, picker.preferredWidth(), picker.preferredHeight());
         return true;
      }
   }

   private static Set<String> collectAddedOptionIds(List<String> existing) {
      Set<String> added = new HashSet<>();

      for (String id : existing) {
         if (id.startsWith("curve.")) {
            added.add(id.substring("curve.".length()));
         }
      }

      return added;
   }
}
