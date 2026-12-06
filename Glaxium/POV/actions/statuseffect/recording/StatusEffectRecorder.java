package Glaxium.POV.actions.statuseffect.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.StatusEffectsPovActionClip;
import Glaxium.POV.actions.statuseffect.StatusEffectEntry;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import mchorse.bbs_mod.film.Recorder;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_7923;

public final class StatusEffectRecorder {
   private StatusEffectsPovActionClip recordingClip;
   private Set<String> currentEffectIds = new HashSet<>();

   public void reset() {
      this.recordingClip = null;
      this.currentEffectIds.clear();
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      this.finalizeClip(var2);
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2) {
      if (PovSettings.isBakeStatusEffects()) {
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            class_746 var3 = class_310.method_1551().field_1724;
            if (var3 == null) {
               this.finalizeClip(var2.tick);
            } else {
               Collection var4 = var3.method_6026();
               if (var4 != null && !var4.isEmpty()) {
                  HashSet var5 = new HashSet();

                  for (class_1293 var7 : var4) {
                     class_2960 var8 = class_7923.field_41174.method_10221((class_1291)var7.method_5579().comp_349());
                     if (var8 != null) {
                        var5.add(var8.toString());
                     }
                  }

                  if (this.recordingClip != null && !this.currentEffectIds.equals(var5)) {
                     this.finalizeClip(var2.tick);
                  }

                  if (this.recordingClip == null) {
                     this.recordingClip = (StatusEffectsPovActionClip)var1.bbsPov$getActions().add(PovActionType.STATUS_EFFECTS, var2.tick, 1);
                     this.currentEffectIds = var5;
                     ArrayList var14 = new ArrayList(var4);
                     var14.sort(null);

                     for (class_1293 var17 : var14) {
                        class_2960 var9 = class_7923.field_41174.method_10221((class_1291)var17.method_5579().comp_349());
                        if (var9 != null) {
                           boolean var10 = var17.method_48559();
                           int var11 = var10 ? 100 : Math.max(1, var17.method_5584() / 20);
                           int var12 = var17.method_5578();
                           StatusEffectEntry var13 = new StatusEffectEntry(var9.toString(), var10, var11, var12);
                           this.recordingClip.addEffect(var13);
                        }
                     }
                  }

                  float var15 = (float)(var2.tick - this.recordingClip.tick.get());
                  this.recordingClip.duration.set(Integer.valueOf(Math.max(1, (int)var15 + 1)));
               } else {
                  this.finalizeClip(var2.tick);
               }
            }
         }
      }
   }

   private void finalizeClip(int var1) {
      if (this.recordingClip != null) {
         this.recordingClip.duration.set(Integer.valueOf(Math.max(1, var1 - this.recordingClip.tick.get())));
         this.recordingClip = null;
         this.currentEffectIds.clear();
      }
   }
}
