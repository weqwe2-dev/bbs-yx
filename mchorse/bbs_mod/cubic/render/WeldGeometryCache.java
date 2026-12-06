package mchorse.bbs_mod.cubic.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_291;
import net.minecraft.class_291.class_8555;

@Environment(EnvType.CLIENT)
public class WeldGeometryCache {
   private static final int MAX_ENTRIES = 16;
   private final List<WeldGeometryCache.Entry> entries = new ArrayList<>();

   public WeldGeometryCache.Entry find(long key) {
      for (WeldGeometryCache.Entry entry : this.entries) {
         if (entry.valid && entry.key == key) {
            return entry;
         }
      }

      return null;
   }

   public WeldGeometryCache.Entry acquire(long epoch) {
      for (WeldGeometryCache.Entry entry : this.entries) {
         if (entry.lentEpoch != epoch) {
            return entry;
         }
      }

      if (this.entries.size() < 16) {
         WeldGeometryCache.Entry entryx = new WeldGeometryCache.Entry();
         this.entries.add(entryx);
         return entryx;
      } else {
         return null;
      }
   }

   public void invalidate() {
      for (WeldGeometryCache.Entry entry : this.entries) {
         entry.valid = false;
         entry.cpuGroups = null;
      }
   }

   public void delete() {
      for (WeldGeometryCache.Entry entry : this.entries) {
         entry.vbo.close();
      }

      this.entries.clear();
   }

   @Environment(EnvType.CLIENT)
   public static class Entry {
      public final class_291 vbo = new class_291(class_8555.field_44794);
      public long key;
      public boolean valid;
      public Set<ModelGroup> cpuGroups;
      public boolean hasGeometry;
      public long lentEpoch = -1L;
   }
}
