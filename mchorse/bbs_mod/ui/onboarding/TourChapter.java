package mchorse.bbs_mod.ui.onboarding;

import java.util.List;
import mchorse.bbs_mod.l10n.keys.IKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record TourChapter(String id, int priority, List<TourChapter.Step> steps) {
   @Environment(EnvType.CLIENT)
   public static record Step(String anchor, IKey title, IKey text) {
   }
}
