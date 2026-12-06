package mchorse.bbs_mod.utils.clips;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import mchorse.bbs_mod.camera.clips.ClipFactoryData;
import mchorse.bbs_mod.camera.clips.overwrite.KeyframeClip;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.factory.IFactory;
import org.slf4j.Logger;

public class Clips extends ValueGroup {
   private static final Logger LOGGER = LogUtils.getLogger();
   private List<Clip> clips = new ArrayList<>();
   private IFactory<Clip, ClipFactoryData> factory;
   private int cachedDuration = -1;

   public Clips(String id, IFactory<Clip, ClipFactoryData> factory) {
      super(id);
      this.factory = factory;
   }

   public IFactory<Clip, ClipFactoryData> getFactory() {
      return this.factory;
   }

   public int findFreeLayer(Clip clip) {
      int layer = clip.layer.get();

      label22:
      while (true) {
         for (Clip newClip : this.clips) {
            float a1 = (float)clip.tick.get().intValue();
            float a2 = a1 + (float)clip.duration.get().intValue();
            float b1 = (float)newClip.tick.get().intValue();
            float b2 = b1 + (float)newClip.duration.get().intValue();
            if (layer == newClip.layer.get() && MathUtils.isInside((double)a1, (double)a2, (double)b1, (double)b2)) {
               layer++;
               continue label22;
            }
         }

         return layer;
      }
   }

   public void sortLayers() {
      for (Clip clip : this.clips) {
         clip.layer.set(Integer.valueOf(0));
      }

      for (Clip clip : this.clips) {
         for (Clip otherClip : this.clips) {
            if (clip != otherClip) {
               boolean sameLayer = clip.layer.get() == otherClip.layer.get();
               boolean intersects = MathUtils.isInside(
                  (double)clip.tick.get().intValue(),
                  (double)(clip.tick.get() + clip.duration.get()),
                  (double)otherClip.tick.get().intValue(),
                  (double)(otherClip.tick.get() + otherClip.duration.get())
               );
               if (sameLayer && intersects) {
                  otherClip.layer.set(Integer.valueOf(otherClip.layer.get() + 1));
               }
            }
         }
      }
   }

   public int getTopLayer() {
      int layer = 0;

      for (Clip clip : this.clips) {
         layer = Math.max(layer, clip.layer.get());
      }

      return layer;
   }

   public int calculateDuration() {
      if (this.cachedDuration < 0) {
         int max = 0;

         for (Clip clip : this.clips) {
            max = Math.max(max, clip.tick.get() + clip.duration.get());
         }

         this.cachedDuration = max;
      }

      return this.cachedDuration;
   }

   @Override
   public void postNotify(BaseValue value, int flag) {
      this.cachedDuration = -1;
      super.postNotify(value, flag);
   }

   public Clip get(int index) {
      return index >= 0 && index < this.clips.size() ? this.clips.get(index) : null;
   }

   public Clip getClipAt(int tick, int layer) {
      for (Clip clip : this.clips) {
         if (clip.isInside(tick) && clip.layer.get() == layer) {
            return clip;
         }
      }

      return null;
   }

   public <T extends Clip> List<T> getClips(Class<T> clazz) {
      List<T> clips = new ArrayList<>();

      for (Clip clip : this.clips) {
         if (clazz.isAssignableFrom(clip.getClass())) {
            clips.add(clazz.cast(clip));
         }
      }

      return clips;
   }

   public List<Clip> getClips(int tick) {
      return this.getClips(tick, Integer.MAX_VALUE);
   }

   public List<Clip> getClips(int tick, int maxLayer) {
      List<Clip> clipList = new ArrayList<>();

      for (Clip clip : this.clips) {
         boolean isGlobal = clip.isGlobal() && maxLayer == Integer.MAX_VALUE;
         if ((clip.isInside(tick) || isGlobal) && clip.layer.get() < maxLayer) {
            clipList.add(clip);
         }
      }

      clipList.sort(Comparator.comparingInt(a -> a.layer.get()));
      return clipList;
   }

   public int getIndex(Clip clip) {
      return this.clips.indexOf(clip);
   }

   public void addClip(Clip clip) {
      this.preNotify();
      this.clips.add(clip);
      this.sync();
      this.postNotify();
   }

   public void remove(Clip clip) {
      this.preNotify();
      this.clips.remove(clip);
      this.sync();
      this.postNotify();
   }

   public void copyOver(Clips clips, int tick) {
      this.preNotify();
      this.clips.removeIf(next -> next.tick.get() >= tick);

      for (Clip clip : clips.clips) {
         Clip copy = clip.copy();
         copy.tick.set(Integer.valueOf(tick + copy.tick.get()));
         this.addClip(copy);
      }

      this.sortLayers();
      this.sync();
      this.postNotify();
   }

   public void sync() {
      this.cachedDuration = -1;
      this.removeAll();
      int i = 0;

      for (int c = this.clips.size(); i < c; i++) {
         Clip clip = this.clips.get(i);
         clip.setId(String.valueOf(i));
         this.add(clip);
      }
   }

   public List<Clip> get() {
      return Collections.unmodifiableList(this.clips);
   }

   public int findNextTick(int tick) {
      int output = Integer.MAX_VALUE;

      for (Clip clip : this.clips) {
         int left = clip.tick.get() - tick;
         int right = left + clip.duration.get();
         int a = Math.max(left, 0);
         int b = Math.max(right, 0);
         if (a > 0) {
            output = Math.min(output, a);
         } else if (b > 0) {
            output = Math.min(output, b);
         }
      }

      return tick + (output != Integer.MAX_VALUE ? output : 0);
   }

   public int findPreviousTick(int tick) {
      int output = Integer.MIN_VALUE;

      for (Clip clip : this.clips) {
         int left = clip.tick.get() - tick;
         int right = left + clip.duration.get();
         int a = Math.min(left, 0);
         int b = Math.min(right, 0);
         if (b < 0) {
            output = Math.max(output, b);
         } else if (a < 0) {
            output = Math.max(output, a);
         }
      }

      return tick + (output != Integer.MIN_VALUE ? output : 0);
   }

   public void shift(float tick) {
      for (Clip clip : this.clips) {
         clip.tick.set(Integer.valueOf(Math.round((float)clip.tick.get().intValue() + tick)));
      }
   }

   public void shift(double dx, double dy, double dz) {
      for (Clip clip : this.clips) {
         clip.shift(dx, dy, dz);
      }
   }

   @Override
   public BaseType toData() {
      ListType list = new ListType();

      for (Clip clip : this.clips) {
         list.add(this.factory.toData(clip));
      }

      return list;
   }

   @Override
   public void fromData(BaseType base) {
      this.clips.clear();

      for (BaseType type : base.asList()) {
         if (type.isMap()) {
            MapType map = type.asMap();
            if (map.getString("type").equalsIgnoreCase("bbs:circular")) {
               this.clips.add(readCircular(map));
            } else {
               try {
                  Clip clip = this.factory.fromData(map);
                  if (clip != null) {
                     this.clips.add(clip);
                  }
               } catch (Exception var6) {
                  LOGGER.error("Failed to read a clip out of {}!", map, var6);
               }
            }
         }
      }

      this.sync();
   }

   private static Clip readCircular(MapType map) {
      KeyframeClip clip = new KeyframeClip();
      Point point = new Point(0.0, 0.0, 0.0);
      point.fromData(map.getMap("start"));
      clip.fromData(map);
      clip.x.insert(0.0F, point.x);
      clip.y.insert(0.0F, point.y);
      clip.z.insert(0.0F, point.z);
      clip.yaw.insert(0.0F, (double)map.getFloat("start"));
      clip.yaw.insert((float)clip.duration.get().intValue(), (double)map.getFloat("start") + (double)map.getFloat("circles"));
      clip.pitch.insert(0.0F, (double)map.getFloat("pitch"));
      clip.roll.insert(0.0F, 0.0);
      clip.fov.insert(0.0F, (double)map.getFloat("fov"));
      clip.distance.insert(0.0F, (double)map.getFloat("distance"));
      return clip;
   }
}
