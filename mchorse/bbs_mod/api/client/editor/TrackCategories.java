package mchorse.bbs_mod.api.client.editor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.utils.keys.KeyCombo;
import mchorse.bbs_mod.ui.utils.keys.KeybindManager;
import mchorse.bbs_mod.ui.utils.keys.KeybindSettings;
import mchorse.bbs_mod.utils.StringUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TrackCategories {
   private static final List<TrackCategory> categories = new ArrayList<>(
      List.of(TrackCategory.REPLAY, TrackCategory.FORM, TrackCategory.POSE, TrackCategory.IK, TrackCategory.PHYSICS)
   );
   private static final List<TrackCategories.Entry> addons = new ArrayList<>();
   private static final List<KeyCombo> shortcuts = new ArrayList<>();
   private static boolean frozen;

   private TrackCategories() {
   }

   public static void register(TrackCategory category, BiPredicate<TrackId, Boolean> matches) {
      if (frozen) {
         throw new IllegalStateException("Register categories during RegisterTrackCategoriesEvent");
      } else if (categories.stream().anyMatch(value -> value.id.equals(category.id))) {
         throw new IllegalArgumentException("Duplicate track category: " + category.id);
      } else {
         categories.add(category);
         addons.add(new TrackCategories.Entry(category, matches));
      }
   }

   public static List<TrackCategory> values() {
      return List.copyOf(categories);
   }

   public static TrackCategory categoryOf(TrackId track, boolean owned) {
      if (track != null) {
         for (TrackCategories.Entry entry : addons) {
            if (entry.matches.test(track, owned)) {
               return entry.category;
            }
         }
      }

      String id = track == null ? "" : track.toKey();
      TrackKind kind = track == null ? null : track.kind();
      if (kind != null) {
         switch (kind) {
            case IK_CONTROLS:
            case IK_TARGET:
            case POLE_TARGET:
               return TrackCategory.IK;
            case PHYSICS_CONTROLS:
            case PHYSICS_TARGET:
            case WIND_CONTROLS:
               return TrackCategory.PHYSICS;
            case BONE:
            case BONE_CONSTRAINT:
               return TrackCategory.POSE;
            case MATERIAL_TEXTURE:
            case MATERIAL_PROP:
               return TrackCategory.FORM;
         }
      }

      if (!owned) {
         return TrackCategory.REPLAY;
      } else {
         return FormUtils.isPoseProperty(StringUtils.fileName(id)) ? TrackCategory.POSE : TrackCategory.FORM;
      }
   }

   public static void finishRegistration() {
      if (!frozen) {
         frozen = true;
         shortcuts.addAll(List.of(Keys.REPLAYS_TAB_1, Keys.REPLAYS_TAB_2, Keys.REPLAYS_TAB_3, Keys.REPLAYS_TAB_4, Keys.REPLAYS_TAB_5));

         for (int i = shortcuts.size(); i < categories.size(); i++) {
            int[] keys = i < 9 ? new int[]{49 + i} : (i == 9 ? new int[]{48} : new int[0]);
            KeyCombo combo = new KeyCombo("tab_" + (i + 1), L10n.lang("bbs.ui.film.replays.tab_number").format(i + 1), keys).categoryKey("replays_editor");
            shortcuts.add(combo);
            KeybindSettings.register(combo);
         }
      }
   }

   public static void registerShortcuts(KeybindManager manager, Supplier<List<TrackCategory>> visible, Consumer<TrackCategory> select) {
      for (int i = 0; i < shortcuts.size(); i++) {
         int index = i;
         manager.register(shortcuts.get(i), () -> {
            List<TrackCategory> current = visible.get();
            if (index < current.size()) {
               select.accept(current.get(index));
            }
         }).category(UIKeys.FILM_REPLAY_TITLE).active(() -> index < visible.get().size());
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Entry(TrackCategory category, BiPredicate<TrackId, Boolean> matches) {
   }
}
