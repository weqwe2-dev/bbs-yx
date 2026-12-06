package mchorse.bbs_mod.coop.model;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RemoteCursorTracker {
   private static final RemoteCursorTracker INSTANCE = new RemoteCursorTracker();
   private static final int[] PALETTE = new int[]{-16718337, -28416, -8978685, -2080517, -10752, -16718218, -44462, -8630785};
   private final Map<String, RemoteCursor> cursors = new ConcurrentHashMap<>();

   public static RemoteCursorTracker getInstance() {
      return INSTANCE;
   }

   private RemoteCursorTracker() {
   }

   public int getColor(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         int var2 = Math.abs(var1.toLowerCase().hashCode());
         return PALETTE[var2 % PALETTE.length];
      } else {
         return PALETTE[0];
      }
   }

   public void update(String var1, String var2, int var3, int var4, float var5, float var6, String var7, List<Integer> var8) {
      if (var1 != null && !var1.trim().isEmpty()) {
         String var9 = var1.trim().toLowerCase();
         int var10 = this.getColor(var1);
         RemoteCursor var11 = this.cursors.computeIfAbsent(var9, var2x -> new RemoteCursor(var1.trim(), var10));
         var11.setColor(var10);
         var11.update(var2, var3, var4, var5, var6, var7, var8);
      }
   }

   public RemoteCursor getCursor(String var1) {
      return var1 == null ? null : this.cursors.get(var1.trim().toLowerCase());
   }

   public Collection<RemoteCursor> getActiveCursors() {
      return Collections.unmodifiableCollection(this.cursors.values());
   }

   public void remove(String var1) {
      if (var1 != null) {
         this.cursors.remove(var1.trim().toLowerCase());
      }
   }

   public void clear() {
      this.cursors.clear();
   }
}
