package Glaxium.POV.actions.particle.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.ParticleEffectPovActionClip;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.film.Recorder;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import org.joml.Vector3f;

public final class ParticleRecorder {
   private static final int BURST_GRACE = 2;
   private static final double PLAYER_RANGE = 4.5;
   private static ParticleRecorder current;
   private static int captureSuspended;
   private final List<ParticleRecorder.Spawn> pending = new ArrayList<>();
   private ParticleRecorder.OpenEffect openClip;
   private ReplayKeyframesPovAccess access;
   private Recorder recorder;

   public void reset() {
      this.pending.clear();
      this.openClip = null;
      this.access = null;
      this.recorder = null;
      if (current == this) {
         current = null;
      }
   }

   public void arm() {
      current = this;
   }

   public void finish(int var1) {
      if (this.openClip != null) {
         this.openClip.clip.duration.set(Integer.valueOf(Math.max(1, this.openClip.lastTick - this.openClip.clip.tick.get() + 1)));
         this.openClip = null;
      }

      this.pending.clear();
      if (current == this) {
         current = null;
      }
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2, class_746 var3) {
      if (!PovSettings.isBakeParticles()) {
         this.pending.clear();
      } else {
         this.access = var1;
         this.recorder = var2;
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            current = this;
            int var7 = var2.tick;
            ParticleRecorder.Spawn var8 = null;

            for (ParticleRecorder.Spawn var10 : this.pending) {
               if (var3 == null || var3.method_5649(var10.x, var10.y, var10.z) <= 20.25) {
                  var8 = var10;
                  break;
               }
            }

            this.pending.clear();
            if (var8 != null) {
               ParticleRecorder.Spawn var13 = var8;
               String var11 = effectKey(var13.parameters);
               this.activateEffect(var7, var11, var1x -> {
                  String var2x = class_7923.field_41180.method_10221(var13.parameters.method_10295()).toString();
                  var1x.particle.set(var2x);
                  fillExtra(var1x, var13.parameters);
               });
            } else {
               class_2680 var5;
               if (var3 != null && var3.method_5624() && var3.method_24828() && (var5 = var3.method_25936()) != null && !var5.method_26215()) {
                  class_2960 var12 = class_7923.field_41175.method_10221(var5.method_26204());
                  String var14 = "sprint:block:" + var12;
                  this.activateEffect(var7, var14, var1x -> {
                     var1x.particle.set(class_7923.field_41180.method_10221(class_2398.field_11217).toString());
                     var1x.blockId.set(var12.toString());
                  });
               } else {
                  int var4;
                  if (var3 != null && (var4 = visibleStatusColor(var3)) >= 0) {
                     String var6 = "status:entity_effect:" + var4;
                     this.activateEffect(var7, var6, var1x -> {
                        var1x.particle.set(class_7923.field_41180.method_10221(class_2398.field_11226).toString());
                        var1x.dustR.set(Float.valueOf((float)(var4 >> 16 & 0xFF) / 255.0F));
                        var1x.dustG.set(Float.valueOf((float)(var4 >> 8 & 0xFF) / 255.0F));
                        var1x.dustB.set(Float.valueOf((float)(var4 & 0xFF) / 255.0F));
                     });
                  } else {
                     if (this.openClip != null && var7 - this.openClip.lastTick > 2) {
                        this.openClip.clip.duration.set(Integer.valueOf(Math.max(1, this.openClip.lastTick - this.openClip.clip.tick.get() + 1)));
                        this.openClip = null;
                     }
                  }
               }
            }
         } else {
            this.pending.clear();
         }
      }
   }

   private void activateEffect(int var1, String var2, Consumer<ParticleEffectPovActionClip> var3) {
      if (this.access != null) {
         if (this.openClip != null) {
            if (this.openClip.key.equals(var2)) {
               this.openClip.clip.duration.set(Integer.valueOf(Math.max(1, var1 - this.openClip.clip.tick.get() + 1)));
               this.openClip.lastTick = var1;
               return;
            }

            this.openClip.clip.duration.set(Integer.valueOf(Math.max(1, this.openClip.lastTick - this.openClip.clip.tick.get() + 1)));
            this.openClip = null;
         }

         ParticleEffectPovActionClip var4 = (ParticleEffectPovActionClip)this.access.bbsPov$getActions().add(PovActionType.PARTICLE_EFFECT, var1, 1);
         var3.accept(var4);
         this.openClip = new ParticleRecorder.OpenEffect(var4, var2, var1);
      }
   }

   public static boolean isArmed() {
      return current != null;
   }

   public static boolean isPlaybackEmit() {
      return captureSuspended > 0;
   }

   public static void suspendCapture() {
      captureSuspended++;
   }

   public static void resumeCapture() {
      captureSuspended = Math.max(0, captureSuspended - 1);
   }

   public static void capture(class_2394 var0, double var1, double var3, double var5) {
      if (captureSuspended <= 0) {
         ParticleRecorder var7 = current;
         if (var7 != null && PovSettings.isBakeParticles() && var0 != null) {
            class_2396 var8 = var0.method_10295();
            if (var8 != class_2398.field_11226 && var8 != class_2398.field_11245 && var8 != class_2398.field_11220 && isBurstEffect(var8)) {
               var7.pending.add(new ParticleRecorder.Spawn(var0, var1, var3, var5));
            }
         }
      }
   }

   private static String effectKey(class_2394 var0) {
      String var1 = class_7923.field_41180.method_10221(var0.method_10295()).toString();
      return var0 instanceof class_2388 var2 ? var1 + ":" + class_7923.field_41175.method_10221(var2.method_10278().method_26204()) : var1;
   }

   private static int visibleStatusColor(class_746 var0) {
      int var1 = -1;

      for (class_1293 var3 : var0.method_6026()) {
         if (var3 != null && var3.method_5581()) {
            var1 = ((class_1291)var3.method_5579().comp_349()).method_5556();
         }
      }

      return var1;
   }

   private static boolean isBurstEffect(class_2396<?> var0) {
      return var0 == class_2398.field_11217
         || var0 == class_2398.field_35434
         || var0 == class_2398.field_11206
         || var0 == class_2398.field_11205
         || var0 == class_2398.field_11208
         || var0 == class_2398.field_11227
         || var0 == class_2398.field_11209
         || var0 == class_2398.field_11201
         || var0 == class_2398.field_11224
         || var0 == class_2398.field_23114
         || var0 == class_2398.field_11249
         || var0 == class_2398.field_11213
         || var0 == class_2398.field_11202
         || var0 == class_2398.field_11241
         || var0 == class_2398.field_11236
         || var0 == class_2398.field_11221
         || var0 == class_2398.field_11231
         || var0 == class_2398.field_11211
         || var0 == class_2398.field_11203
         || var0 == class_2398.field_11248
         || var0 == class_2398.field_17909;
   }

   private static void fillExtra(ParticleEffectPovActionClip var0, class_2394 var1) {
      if (var1 instanceof class_2388 var2) {
         class_2960 var3 = class_7923.field_41175.method_10221(var2.method_10278().method_26204());
         var0.blockId.set(var3.toString());
      } else if (var1 instanceof class_2390 var4) {
         Vector3f var5 = var4.method_59843();
         var0.dustR.set(Float.valueOf(var5.x()));
         var0.dustG.set(Float.valueOf(var5.y()));
         var0.dustB.set(Float.valueOf(var5.z()));
         var0.dustScale.set(Float.valueOf(var4.method_59846()));
      }
   }

   private static final class OpenEffect {
      final ParticleEffectPovActionClip clip;
      final String key;
      int lastTick;

      OpenEffect(ParticleEffectPovActionClip var1, String var2, int var3) {
         this.clip = var1;
         this.key = var2;
         this.lastTick = var3;
      }
   }

   private static final class Spawn {
      final class_2394 parameters;
      final double x;
      final double y;
      final double z;

      Spawn(class_2394 var1, double var2, double var4, double var6) {
         this.parameters = var1;
         this.x = var2;
         this.y = var4;
         this.z = var6;
      }
   }
}
