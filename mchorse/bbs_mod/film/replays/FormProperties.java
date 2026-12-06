package mchorse.bbs_mod.film.replays;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import mchorse.bbs_mod.api.FormPropertyAliases;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.replays.tracks.TrackBehaviour;
import mchorse.bbs_mod.film.replays.tracks.TrackBehaviours;
import mchorse.bbs_mod.film.replays.tracks.TrackContext;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.IPosedForm;
import mchorse.bbs_mod.settings.values.base.BaseKeyframeFactoryValue;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;

public class FormProperties extends ValueGroup {
   public static final String POSE_PROPERTY = "pose";
   private static final String TRACKS = "tracks";
   public final Map<TrackId, KeyframeChannel> tracks = new LinkedHashMap<>();
   private final List<MapType> foreignTracks = new ArrayList<>();

   public FormProperties(String id) {
      super(id);
   }

   public void shift(float tick) {
      for (KeyframeChannel<?> value : this.tracks.values()) {
         for (Keyframe<?> keyframe : value.getKeyframes()) {
            keyframe.setTick(keyframe.getTick() + tick);
         }
      }
   }

   public KeyframeChannel get(TrackId track) {
      return track == null ? null : this.tracks.get(track);
   }

   public boolean has(TrackId track) {
      return track != null && this.tracks.containsKey(track);
   }

   public KeyframeChannel getOrCreate(Form root, TrackId track) {
      if (track == null) {
         return null;
      } else {
         KeyframeChannel channel = this.tracks.get(track);
         if (channel != null) {
            return channel;
         } else if (track.is(TrackKind.PROPERTY)) {
            BaseValue property = FormUtils.getProperty(root, track.toKey());
            return property == null ? null : this.create(property);
         } else {
            return this.register(track, TrackBehaviours.factory(track));
         }
      }
   }

   public KeyframeChannel getOrCreate(TrackId track) {
      return this.getOrCreate(null, track);
   }

   public KeyframeChannel getOrCreate(Form root, String key) {
      return this.getOrCreate(root, TrackId.parse(key));
   }

   public KeyframeChannel create(BaseValue property) {
      if (property.isVisible() && property instanceof BaseKeyframeFactoryValue<?> keyframeFactoryValue) {
         TrackId track = TrackId.parse(FormUtils.getPropertyPath(property));
         return track == null ? null : this.register(track, keyframeFactoryValue.getFactory());
      } else {
         return null;
      }
   }

   public KeyframeChannel register(TrackId track, IKeyframeFactory factory) {
      if (track != null && factory != null) {
         KeyframeChannel channel = this.tracks.get(track);
         if (channel == null) {
            channel = new KeyframeChannel(track.toKey(), factory);
            this.put(track, channel);
         }

         return channel;
      } else {
         return null;
      }
   }

   public void put(TrackId track, KeyframeChannel channel) {
      if (track != null && channel != null) {
         KeyframeChannel previous = this.tracks.put(track, channel);
         if (previous != null) {
            this.remove(previous);
         }

         this.add(channel);
      }
   }

   public void remove(TrackId track) {
      KeyframeChannel channel = this.tracks.remove(track);
      if (channel != null) {
         this.remove(channel);
      }
   }

   public void applyProperties(Form form, float tick) {
      this.applyProperties(form, tick, 1.0F);
   }

   public void applyProperties(Form form, float tick, float blend) {
      this.apply(TrackContext.of(form), tick, blend);
   }

   public void apply(TrackContext context, float tick, float blend) {
      if (context.root() != null) {
         float clampedBlend = MathUtils.clamp(blend, 0.0F, 1.0F);
         Map<TrackId, KeyframeChannel> boneTracks = new LinkedHashMap<>();

         for (Entry<TrackId, KeyframeChannel> entry : this.tracks.entrySet()) {
            if (entry.getKey().is(TrackKind.BONE)) {
               boneTracks.put(entry.getKey(), entry.getValue());
            } else {
               apply(context, entry.getKey(), entry.getValue(), tick, clampedBlend);
            }
         }

         Set<String> processedForms = new HashSet<>();

         for (TrackId track : boneTracks.keySet()) {
            String formPath = track.formPath();
            if (processedForms.add(formPath)
               && !this.has(TrackId.property(formPath, "pose"))
               && FormUtils.getForm(context.root(), formPath) instanceof IPosedForm posedForm) {
               posedForm.getPose().setRuntimeValue(null);
            }
         }

         for (Entry<TrackId, KeyframeChannel> entryx : boneTracks.entrySet()) {
            apply(context, entryx.getKey(), entryx.getValue(), tick, clampedBlend);
         }
      }
   }

   private static void apply(TrackContext context, TrackId track, KeyframeChannel channel, float tick, float blend) {
      TrackBehaviour behaviour = TrackBehaviours.of(track);
      if (behaviour != null) {
         behaviour.apply(context, track, channel, tick, blend);
      }
   }

   public void resetProperties(Form form) {
      if (form != null) {
         for (TrackId track : this.tracks.keySet()) {
            TrackBehaviour behaviour = TrackBehaviours.of(track);
            if (behaviour != null) {
               behaviour.reset(form, track);
            }
         }
      }
   }

   public void cleanUp() {
      Iterator<Entry<TrackId, KeyframeChannel>> it = this.tracks.entrySet().iterator();

      while (it.hasNext()) {
         KeyframeChannel next = it.next().getValue();
         if (next.isEmpty()) {
            it.remove();
            this.remove(next);
         }
      }
   }

   @Override
   public BaseType toData() {
      ListType list = new ListType();

      for (Entry<TrackId, KeyframeChannel> entry : this.tracks.entrySet()) {
         KeyframeChannel channel = entry.getValue();
         if (!channel.isEmpty()) {
            TrackId track = entry.getKey();
            MapType data = new MapType();
            data.putString("kind", track.kind().key);
            if (!track.formPath().isEmpty()) {
               data.putString("form", track.formPath());
            }

            if (!track.subject().isEmpty()) {
               data.putString("subject", track.subject());
            }

            if (!track.property().isEmpty()) {
               data.putString("prop", track.property());
            }

            data.put("channel", channel.toData());
            list.add(data);
         }
      }

      for (MapType foreign : this.foreignTracks) {
         list.add(foreign.copy());
      }

      MapType map = new MapType();
      map.put("tracks", list);
      return map;
   }

   @Override
   public void fromData(BaseType data) {
      this.removeAll();
      this.tracks.clear();
      this.foreignTracks.clear();
      if (data.isMap()) {
         MapType map = data.asMap();
         if (map.has("tracks") && map.get("tracks").isList()) {
            this.readTracks(map.getList("tracks"));
         } else {
            this.readLegacy(map);
         }
      }
   }

   private void readTracks(ListType list) {
      for (int i = 0; i < list.size(); i++) {
         if (list.get(i).isMap()) {
            MapType data = list.get(i).asMap();
            TrackKind kind = TrackKind.byKey(data.getString("kind"));
            if (kind == null) {
               this.foreignTracks.add((MapType)data.copy());
            } else {
               TrackId original = new TrackId(kind, data.getString("form"), data.getString("subject"), data.getString("prop"));
               TrackId track = FormPropertyAliases.resolve(original);
               if (track.equals(original) || !hasCanonicalTrack(list, track)) {
                  KeyframeChannel channel = new KeyframeChannel(track.toKey(), null);
                  channel.fromData(data.getMap("channel"));
                  if (channel.getFactory() == null) {
                     MapType foreign = (MapType)data.copy();
                     if (!track.equals(original)) {
                        foreign.putString("subject", track.subject());
                     }

                     this.foreignTracks.add(foreign);
                  } else {
                     this.put(track, channel);
                  }
               }
            }
         }
      }
   }

   private static boolean hasCanonicalTrack(ListType list, TrackId track) {
      for (int i = 0; i < list.size(); i++) {
         if (list.get(i).isMap()) {
            MapType data = list.get(i).asMap();
            if (track.kind().key.equals(data.getString("kind"))
               && track.formPath().equals(data.getString("form"))
               && track.subject().equals(data.getString("subject"))
               && track.property().equals(data.getString("prop"))) {
               return true;
            }
         }
      }

      return false;
   }

   private static MapType toForeignTrack(TrackId track, MapType channel) {
      MapType data = new MapType();
      data.putString("kind", track.kind().key);
      if (!track.formPath().isEmpty()) {
         data.putString("form", track.formPath());
      }

      if (!track.subject().isEmpty()) {
         data.putString("subject", track.subject());
      }

      if (!track.property().isEmpty()) {
         data.putString("prop", track.property());
      }

      data.put("channel", channel.copy());
      return data;
   }

   private void readLegacy(MapType map) {
      for (String key : map.keys()) {
         MapType mapType = map.getMap(key);
         if (!mapType.isEmpty()) {
            TrackId original = TrackId.parse(key);
            TrackId track = FormPropertyAliases.resolve(original);
            if ((track == null || track.equals(original) || !map.has(track.toKey())) && track != null) {
               KeyframeChannel channel = new KeyframeChannel(track.toKey(), null);
               channel.fromData(mapType);
               if (key.endsWith("lighting") && channel.getFactory() == KeyframeFactories.BOOLEAN) {
                  KeyframeChannel newChannel = new KeyframeChannel<>(track.toKey(), KeyframeFactories.FLOAT);

                  for (Object keyframe : channel.getKeyframes()) {
                     Keyframe kf = (Keyframe)keyframe;
                     Boolean v = (Boolean)kf.getValue();
                     newChannel.insert(kf.getTick(), v ? 1.0F : 0.0F);
                  }

                  channel = newChannel;
               }

               if (channel.getFactory() == KeyframeFactories.TRANSFORM && track.is(TrackKind.BONE)) {
                  KeyframeChannel newChannel = new KeyframeChannel<>(track.toKey(), KeyframeFactories.POSE_TRANSFORM);

                  for (Object o : channel.getKeyframes()) {
                     Keyframe kf = (Keyframe)o;
                     Object value = kf.getValue();
                     PoseTransform newValue = new PoseTransform();
                     if (value instanceof Transform) {
                        newValue.copy((Transform)value);
                     }

                     Keyframe newKf = new Keyframe<>(kf.getId(), KeyframeFactories.POSE_TRANSFORM, kf.getTick(), newValue);
                     newKf.getInterpolation().copy(kf.getInterpolation());
                     newChannel.add(newKf);
                  }

                  newChannel.sort();
                  channel = newChannel;
               }

               if (channel.getFactory() == null) {
                  this.foreignTracks.add(toForeignTrack(track, mapType));
               } else {
                  this.put(track, channel);
               }
            }
         }
      }
   }
}
