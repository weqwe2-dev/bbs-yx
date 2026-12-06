package mchorse.bbs_mod.api;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;

public final class FormPropertyAliases {
   private static final Map<String, String> ALIASES = new HashMap<>();

   public static void register(String legacy, String canonical) {
      if (legacy != null
         && !legacy.isBlank()
         && canonical != null
         && canonical.indexOf(58) > 0
         && !canonical.endsWith(":")
         && !legacy.contains("/")
         && !canonical.contains("/")
         && !legacy.equals(canonical)
         && !ALIASES.containsKey(canonical)
         && !ALIASES.containsValue(legacy)) {
         String previous = ALIASES.putIfAbsent(legacy, canonical);
         if (previous != null && !previous.equals(canonical)) {
            throw new IllegalArgumentException("Conflicting property alias: " + legacy);
         }
      } else {
         throw new IllegalArgumentException("Expected a direct alias to a namespaced form property");
      }
   }

   public static String resolve(String property) {
      return ALIASES.getOrDefault(property, property);
   }

   public static TrackId resolve(TrackId track) {
      if (track != null && track.kind() == TrackKind.PROPERTY) {
         String subject = resolve(track.subject());
         return subject.equals(track.subject()) ? track : TrackId.property(track.formPath(), subject);
      } else {
         return track;
      }
   }

   private FormPropertyAliases() {
   }
}
