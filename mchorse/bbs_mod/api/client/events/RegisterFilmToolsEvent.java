package mchorse.bbs_mod.api.client.events;

import java.util.function.Function;
import mchorse.bbs_mod.api.client.editor.FilmEditorTool;
import mchorse.bbs_mod.ui.film.controller.UIFilmController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterFilmToolsEvent {
   public void register(Function<UIFilmController, FilmEditorTool> factory) {
      UIFilmController.registerTool(factory);
   }
}
