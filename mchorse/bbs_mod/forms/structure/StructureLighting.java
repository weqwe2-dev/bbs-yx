package mchorse.bbs_mod.forms.structure;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1922;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3558;
import net.minecraft.class_3610;
import net.minecraft.class_2338.class_2339;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class StructureLighting {
   public static final int MAX_LEVEL = 15;
   private static final class_2350[] DIRECTIONS = class_2350.values();
   private final Long2ByteMap blockLight;

   public static float getBrightness(class_2350 direction, boolean shaded) {
      if (!shaded) {
         return 1.0F;
      } else {
         switch (direction) {
            case field_11033:
               return 0.5F;
            case field_11036:
               return 1.0F;
            case field_11043:
            case field_11035:
               return 0.8F;
            default:
               return 0.6F;
         }
      }
   }

   private StructureLighting(Long2ByteMap blockLight) {
      this.blockLight = blockLight;
   }

   public int getLightLevel(class_1944 type, class_2338 pos) {
      return type == class_1944.field_9284 ? 15 : this.blockLight.get(pos.method_10063());
   }

   public static StructureLighting compute(StructureRenderData data) {
      Long2ByteMap levels = new Long2ByteOpenHashMap();
      LongList[] pending = new LongList[16];

      for (Entry<class_2338, class_2680> entry : data.getBlocks().entrySet()) {
         int luminance = entry.getValue().method_26213();
         if (luminance > 0) {
            long packed = entry.getKey().method_10063();
            levels.put(packed, (byte)luminance);
            queue(pending, luminance).add(packed);
         }
      }

      if (!levels.isEmpty()) {
         propagate(data, levels, pending);
      }

      return new StructureLighting(levels);
   }

   private static void propagate(StructureRenderData data, Long2ByteMap levels, LongList[] pending) {
      class_1922 view = new StructureLighting.LightView(data);
      class_2339 source = new class_2339();
      class_2339 target = new class_2339();

      for (int level = 15; level > 1; level--) {
         LongList queue = pending[level];
         if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
               long packed = queue.getLong(i);
               if (levels.get(packed) == level) {
                  source.method_16363(packed);
                  class_2680 sourceState = data.getBlockState(source);

                  for (class_2350 direction : DIRECTIONS) {
                     target.method_25505(source, direction);
                     long targetPacked = target.method_10063();
                     if (levels.get(targetPacked) < level - 1) {
                        class_2680 targetState = data.getBlockState(target);
                        int opacity = class_3558.method_20049(view, sourceState, source, targetState, target, direction, targetState.method_26193(view, target));
                        int next = level - Math.max(1, opacity);
                        if (next > levels.get(targetPacked)) {
                           levels.put(targetPacked, (byte)next);
                           if (next > 1) {
                              queue(pending, next).add(targetPacked);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static LongList queue(LongList[] pending, int level) {
      LongList list = pending[level];
      if (list == null) {
         list = new LongArrayList();
         pending[level] = list;
      }

      return list;
   }

   @Environment(EnvType.CLIENT)
   private static record LightView(StructureRenderData data) implements class_1922 {
      @Nullable
      public class_2586 method_8321(class_2338 pos) {
         return null;
      }

      public class_2680 method_8320(class_2338 pos) {
         return this.data.getBlockState(pos);
      }

      public class_3610 method_8316(class_2338 pos) {
         return this.data.getBlockState(pos).method_26227();
      }

      public int method_31605() {
         return this.data.size.method_10264() + 30;
      }

      public int method_31607() {
         return -15;
      }
   }
}
