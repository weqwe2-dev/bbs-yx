package Glaxium.POV.actions.bossbar.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.bossbar.BossBarLooks;
import Glaxium.POV.actions.bossbar.BossBarTypeEntry;
import Glaxium.POV.actions.clip.BossBarPovActionClip;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.minecraft.BossBarHudPovAccess;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_310;
import net.minecraft.class_345;
import net.minecraft.class_1259.class_1260;

public final class BossBarRecorder {
   private static final int MAX_BOSSBARS = 9;
   private final Map<UUID, BossBarRecorder.OpenBossBar> recordingClips = new LinkedHashMap<>();

   public void reset() {
      this.recordingClips.clear();
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      for (BossBarRecorder.OpenBossBar var4 : this.recordingClips.values()) {
         this.finalizeClip(var4, var2);
      }

      this.recordingClips.clear();
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2) {
      if (PovSettings.isBakeBossBars()) {
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            class_310 var4 = class_310.method_1551();
            if (!((var4.field_1705 == null ? null : var4.field_1705.method_1740()) instanceof BossBarHudPovAccess var6)) {
               this.finish(var1, var2.tick);
            } else {
               Map var7 = var6.bbsPov$getBossBars();
               if (var7 != null && !var7.isEmpty()) {
                  LinkedHashSet var8 = new LinkedHashSet();
                  int var9 = 0;
                  int var10 = PovActionType.BOSS_BARS.seedLayer();

                  for (Entry var12 : var7.entrySet()) {
                     if (var9 >= 9) {
                        break;
                     }

                     UUID var13 = (UUID)var12.getKey();
                     class_345 var14 = (class_345)var12.getValue();
                     if (var13 != null && var14 != null) {
                        var8.add(var13);
                        var9++;
                        String var15 = inferType(var14);
                        BossBarRecorder.OpenBossBar var16 = this.recordingClips.get(var13);
                        if (var16 != null && !Objects.equals(var16.currentType, var15)) {
                           this.finalizeClip(var16, var2.tick);
                           this.recordingClips.remove(var13);
                           var16 = null;
                        }

                        if (var16 == null) {
                           int var17 = this.findAvailableLayer(var10, var1.bbsPov$getActions(), var2.tick);
                           BossBarPovActionClip var18 = (BossBarPovActionClip)var1.bbsPov$getActions().add(PovActionType.BOSS_BARS, var2.tick, 1);
                           var18.layer.set(Integer.valueOf(var17));
                           var18.state.insert(0.0F, var15);
                           var16 = new BossBarRecorder.OpenBossBar(var13, var18, var17, var15);
                           this.recordingClips.put(var13, var16);
                        }

                        float var21 = (float)(var2.tick - var16.clip.tick.get());
                        var16.clip.duration.set(Integer.valueOf(Math.max(1, (int)var21 + 1)));
                        this.recordValue(var16.clip.state, var15, var21);
                        this.recordValue(var16.clip.name, var14.method_5414().getString(), var21);
                        this.recordValue(var16.clip.percent, clamp(var14.method_5412()), var21);
                        this.recordValue(var16.clip.color, BossBarLooks.colorId(var14.method_5420()), var21);
                        this.recordValue(var16.clip.style, BossBarLooks.styleId(var14.method_5415()), var21);
                     }
                  }

                  Iterator var19 = this.recordingClips.entrySet().iterator();

                  while (var19.hasNext()) {
                     Entry var20 = (Entry)var19.next();
                     if (!var8.contains(var20.getKey())) {
                        this.finalizeClip((BossBarRecorder.OpenBossBar)var20.getValue(), var2.tick);
                        var19.remove();
                     }
                  }
               } else {
                  this.finish(var1, var2.tick);
               }
            }
         }
      }
   }

   private int findAvailableLayer(int var1, RecordedPovActions var2, int var3) {
      boolean[] var4 = new boolean[9];

      for (BossBarRecorder.OpenBossBar var6 : this.recordingClips.values()) {
         int var7 = var6.layer - var1;
         if (var7 >= 0 && var7 < 9) {
            var4[var7] = true;
         }
      }

      if (var2 != null) {
         for (Clip var13 : var2.get()) {
            if (var13 instanceof BossBarPovActionClip) {
               BossBarPovActionClip var8 = (BossBarPovActionClip)var13;
               int var9 = var8.tick.get();
               int var10 = var9 + var8.duration.get();
               int var14;
               if (var3 >= var9 && var3 < var10 && (var14 = var8.layer.get() - var1) >= 0 && var14 < 9) {
                  var4[var14] = true;
               }
            }
         }
      }

      for (int var12 = 0; var12 < 9; var12++) {
         if (!var4[var12]) {
            return var1 + var12;
         }
      }

      return var1;
   }

   private void finalizeClip(BossBarRecorder.OpenBossBar var1, int var2) {
      if (var1 != null && var1.clip != null) {
         var1.clip.duration.set(Integer.valueOf(Math.max(1, var2 - var1.clip.tick.get())));
         var1.clip.ensureBakingBounds();
      }
   }

   private static String inferType(class_345 var0) {
      String var1 = var0.method_5414() == null ? "" : var0.method_5414().getString().toLowerCase(Locale.ROOT);
      if (var1.contains("raid")) {
         return BossBarTypeEntry.RAID.id;
      } else if (var1.contains("wither")) {
         return BossBarTypeEntry.WITHER.id;
      } else if (var1.contains("dragon")) {
         return BossBarTypeEntry.DRAGON.id;
      } else {
         class_1260 var3 = var0.method_5420();
         if (var3 == class_1260.field_5784) {
            return BossBarTypeEntry.RAID.id;
         } else {
            return var3 == class_1260.field_5783 ? BossBarTypeEntry.WITHER.id : BossBarTypeEntry.DRAGON.id;
         }
      }
   }

   private static float clamp(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private <T> void recordValue(KeyframeChannel<T> var1, T var2, float var3) {
      if (var1 != null) {
         if (var1.isEmpty()) {
            var1.insert(0.0F, var2);
         } else {
            List var4 = var1.getKeyframes();
            Keyframe var5 = (Keyframe)var4.get(var4.size() - 1);
            if (!Objects.equals(var5.getValue(), var2)) {
               if (var3 - var5.getTick() > 1.0F) {
                  var1.insert(var3 - 1.0F, var5.getValue());
               }

               var1.insert(var3, var2);
            }
         }
      }
   }

   private static final class OpenBossBar {
      final UUID uuid;
      final BossBarPovActionClip clip;
      final int layer;
      final String currentType;

      OpenBossBar(UUID var1, BossBarPovActionClip var2, int var3, String var4) {
         this.uuid = var1;
         this.clip = var2;
         this.layer = var3;
         this.currentType = var4;
      }
   }
}
