package mchorse.bbs_mod.ui.utils;

import java.util.Collection;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.ContentType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIDataUtils {
   public static void requestNames(ContentType type, Consumer<Collection<String>> consumer) {
      type.getRepository().requestKeys(consumer);
   }
}
