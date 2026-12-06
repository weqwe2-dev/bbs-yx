package mchorse.bbs_mod.api.client.events;

import java.util.function.BiPredicate;
import mchorse.bbs_mod.api.client.editor.TrackCategories;
import mchorse.bbs_mod.api.client.editor.TrackCategory;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterTrackCategoriesEvent {
   public void register(TrackCategory category, BiPredicate<TrackId, Boolean> matches) {
      TrackCategories.register(category, matches);
   }
}
