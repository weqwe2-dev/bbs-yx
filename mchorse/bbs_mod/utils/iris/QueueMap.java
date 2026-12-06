package mchorse.bbs_mod.utils.iris;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class QueueMap<K, V> implements Map<K, V> {
   private Map<K, V> map;

   public QueueMap(Map<K, V> map) {
      this.map = map;
   }

   @Override
   public int size() {
      return this.map.size();
   }

   @Override
   public boolean isEmpty() {
      return this.map.isEmpty();
   }

   @Override
   public boolean containsKey(Object key) {
      return this.map.containsKey(key);
   }

   @Override
   public boolean containsValue(Object value) {
      return this.map.containsValue(value);
   }

   @Override
   public V get(Object key) {
      return this.map.get(key);
   }

   @Nullable
   @Override
   public V put(K key, V value) {
      ShaderCurves.ShaderVariable variable = ShaderCurves.variableMap.get(key);
      if (variable != null && value instanceof String string) {
         try {
            variable.defaultValue = Float.parseFloat(string);
         } catch (Exception var6) {
         }
      }

      return this.map.put(key, value);
   }

   @Override
   public V remove(Object key) {
      return this.map.remove(key);
   }

   @Override
   public void putAll(@NotNull Map<? extends K, ? extends V> m) {
      for (K k : m.keySet()) {
         ShaderCurves.ShaderVariable variable = ShaderCurves.variableMap.get(k);
         if (variable != null) {
            Object var6 = m.get(k);
            if (var6 instanceof String) {
               String string = (String)var6;

               try {
                  variable.defaultValue = Float.parseFloat(string);
               } catch (Exception var7) {
               }
            }
         }
      }

      this.map.putAll(m);
   }

   @Override
   public void clear() {
      this.map.clear();
   }

   @NotNull
   @Override
   public Set<K> keySet() {
      return this.map.keySet();
   }

   @NotNull
   @Override
   public Collection<V> values() {
      return this.map.values();
   }

   @NotNull
   @Override
   public Set<Entry<K, V>> entrySet() {
      return this.map.entrySet();
   }
}
