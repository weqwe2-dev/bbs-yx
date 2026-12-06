package mchorse.bbs_mod.forms.renderers.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class MatrixCache {
   private static final MatrixCacheEntry EMPTY = new MatrixCacheEntry(null, null);
   private Map<String, MatrixCacheEntry> entries = new HashMap<>();

   public void clear() {
      this.entries.clear();
   }

   public boolean has(String path) {
      return this.entries.containsKey(path);
   }

   public MatrixCacheEntry get(String path) {
      return this.entries.getOrDefault(path, EMPTY);
   }

   public void put(String path, Matrix4f matrix, Matrix4f origin) {
      this.entries.put(path, new MatrixCacheEntry(matrix, origin));
   }

   public void put(String path, Matrix4f matrix, Matrix4f origin, Vector3f evaluatedRotation) {
      this.entries.put(path, new MatrixCacheEntry(matrix, origin, evaluatedRotation));
   }

   public Set<String> keySet() {
      return this.entries.keySet();
   }

   public Iterable<Entry<String, MatrixCacheEntry>> entrySet() {
      return this.entries.entrySet();
   }
}
