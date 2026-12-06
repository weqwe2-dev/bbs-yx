package mchorse.bbs_mod.data.migration;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.core.StableIds;
import mchorse.bbs_mod.utils.StringUtils;
import org.slf4j.Logger;

public class FormStableIds {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String TRACKS = "tracks";

   public static Map<String, String> ensureReplay(MapType replay) {
      Map<String, String> mapping = ensure(replay.has("form") ? replay.getMap("form") : null);
      if (replay.has("properties")) {
         rewriteFormPaths(replay.getMap("properties"), mapping);
      }

      if (replay.has("axes_preview_bone")) {
         replay.putString("axes_preview_bone", rewriteTrackKey(replay.getString("axes_preview_bone"), mapping));
      }

      return mapping;
   }

   public static Map<String, String> ensure(MapType form) {
      Map<String, String> mapping = new LinkedHashMap<>();
      if (form == null) {
         return mapping;
      } else {
         ListType parts = getParts(form);
         List<String> taken = new ArrayList<>();

         for (BaseType type : parts) {
            if (type.isMap() && StableIds.isStableId(type.asMap().getString("id"))) {
               taken.add(type.asMap().getString("id"));
            }
         }

         Set<String> assigned = new HashSet<>();

         for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i).isMap()) {
               MapType part = parts.get(i).asMap();
               String id = part.getString("id");
               if (!StableIds.isStableId(id) || assigned.contains(id)) {
                  id = StableIds.fromLegacyIndex(i, taken);
                  taken.add(id);
                  part.putString("id", id);
               }

               assigned.add(id);
               mapping.put(String.valueOf(i), id);
               if (part.has("form")) {
                  Map<String, String> nested = ensure(part.getMap("form"));

                  for (Entry<String, String> entry : nested.entrySet()) {
                     mapping.put(i + "/" + entry.getKey(), id + "/" + entry.getValue());
                  }
               }
            }
         }

         if (form.has("states")) {
            for (BaseType stateType : form.getList("states")) {
               if (stateType.isMap() && stateType.asMap().has("properties")) {
                  rewriteFormPaths(stateType.asMap().getMap("properties"), mapping);
               }
            }
         }

         return mapping;
      }
   }

   static ListType getParts(MapType form) {
      if (form.has("bodyParts") && form.getMap("bodyParts").has("parts")) {
         return form.getMap("bodyParts").getList("parts");
      } else {
         return form.has("parts") ? form.getList("parts") : new ListType();
      }
   }

   public static void rewriteFormPaths(MapType properties, Map<String, String> mapping) {
      if (!isTrackList(properties)) {
         rewriteTrackKeys(properties, mapping);
      } else {
         for (BaseType entryType : properties.getList("tracks")) {
            if (entryType.isMap()) {
               MapType entry = entryType.asMap();
               String form = entry.getString("form");
               if (form != null && !form.isEmpty()) {
                  entry.putString("form", rewriteTrackKey(form, mapping));
               }
            }
         }
      }
   }

   public static boolean isTrackList(MapType properties) {
      return properties.has("tracks") && properties.get("tracks").isList();
   }

   public static void rewriteTrackKeys(MapType tracks, Map<String, String> mapping) {
      Map<String, String> renames = new LinkedHashMap<>();

      for (String key : tracks.keys()) {
         String rewritten = rewriteTrackKey(key, mapping);
         if (!rewritten.equals(key)) {
            renames.put(key, rewritten);
         }
      }

      for (Entry<String, String> entry : renames.entrySet()) {
         if (tracks.has(entry.getValue())) {
            LOGGER.warn("Cannot migrate track \"{}\" to \"{}\": both exist; keeping both", entry.getKey(), entry.getValue());
         } else {
            BaseType value = tracks.get(entry.getKey());
            tracks.remove(entry.getKey());
            tracks.put(entry.getValue(), value);
         }
      }
   }

   public static String rewriteTrackKey(String key, Map<String, String> mapping) {
      String[] segments = key.split("/");
      int indices = 0;

      while (indices < segments.length && StringUtils.isInteger(segments[indices])) {
         indices++;
      }

      if (indices == 0) {
         return key;
      } else {
         String indexPath = String.join("/", Arrays.copyOfRange(segments, 0, indices));
         String idPath = mapping.get(indexPath);
         if (idPath == null) {
            LOGGER.warn("Track key \"" + key + "\" points at body part [" + indexPath + "] which does not exist; leaving the orphan as is");
            return key;
         } else {
            String tail = String.join("/", Arrays.copyOfRange(segments, indices, segments.length));
            return tail.isEmpty() ? idPath : idPath + "/" + tail;
         }
      }
   }
}
