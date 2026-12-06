package Glaxium.POV.actions.particle;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ParticleEffectPovActionClip;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.actions.particle.recording.ParticleRecorder;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.FilmsPovAccess;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.render.PovViewportMetrics;
import Glaxium.POV.replay.PovReplaySettings;
import java.util.List;
import java.util.Map;
import java.util.Random;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Films;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1839;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_310;

public final class ParticleActionRenderer {
   private static final Random RANDOM = new Random();
   private static int lastPlayingFilmTick = Integer.MIN_VALUE;

   private ParticleActionRenderer() {
   }

   public static void tick() {
      if (!UIPovHandEditor.isActive() && !ParticleRecorder.isArmed()) {
         class_310 var4 = class_310.method_1551();
         if (var4.field_1687 != null && var4.field_1713 != null) {
            BaseFilmController var5 = activeWorldController();
            UIFilmPanel var6 = PovViewportMetrics.resolveFilmPanel();
            if (var6 == null) {
               var6 = PovReplaySettings.getFilmPanel();
            }

            Map var0;
            boolean var1;
            int var2;
            Film var3;
            if (var5 != null) {
               var3 = var5.film;
               var2 = var5.getTick();
               var1 = !var5.paused;
               var0 = var5.getEntities();
            } else {
               if (var6 == null || var6.getData() == null || var6.getController() == null) {
                  lastPlayingFilmTick = Integer.MIN_VALUE;
                  return;
               }

               var3 = var6.getData();
               var2 = var6.getCursor();
               var1 = var6.getRunner() != null && var6.getRunner().isRunning();
               var0 = var6.getController().getEntities();
            }

            if (var3 != null && var0 != null) {
               if (var1) {
                  if (var2 == lastPlayingFilmTick) {
                     return;
                  }

                  lastPlayingFilmTick = var2;
               } else {
                  lastPlayingFilmTick = Integer.MIN_VALUE;
               }

               List var7 = var3.replays.getList();
               ParticleRecorder.suspendCapture();

               try {
                  for (int var8 = 0; var8 < var7.size(); var8++) {
                     Replay var14 = (Replay)var7.get(var8);
                     ReplayKeyframes var15 = var14.keyframes;
                     ReplayKeyframesPovAccess var12;
                     RecordedPovActions var13;
                     if (var15 instanceof ReplayKeyframesPovAccess && (var13 = (var12 = (ReplayKeyframesPovAccess)var15).bbsPov$getActions()) != null) {
                        IEntity var16 = (IEntity)var0.get(var14.getId());
                        float var9;
                        float var10;
                        class_243 var11;
                        if (var16 != null) {
                           var11 = ParticleSpaces.lerpPos(var16, 1.0F);
                           var10 = ParticleSpaces.width(var16);
                           var9 = ParticleSpaces.height(var16);
                        } else if (var4.field_1724 != null) {
                           var11 = var4.field_1724.method_19538();
                           var10 = var4.field_1724.method_17681();
                           var9 = var4.field_1724.method_17682();
                        } else {
                           if (var4.field_1719 == null) {
                              continue;
                           }

                           var11 = var4.field_1719.method_19538();
                           var10 = var4.field_1719.method_17681();
                           var9 = var4.field_1719.method_17682();
                        }

                        float var17 = (float)var14.getTick(var2);
                        boolean var18 = false;
                        RecordedHandData var19 = var12.bbsPov$getHand();
                        if (var19 != null) {
                           int var20 = (int)Math.floor((double)var17);
                           int var21 = var19.activeHand.interpolate((float)var20, 0);
                           boolean var22 = var19.showUseParticles.interpolate(var17, true);
                           if (var21 != 0 && var22) {
                              emitEatingParticles(var4, var11, var10, var9, var16, var14, var17, var19);
                              var18 = true;
                           }
                        }

                        for (Clip var28 : var13.get()) {
                           ParticleEffectPovActionClip var23;
                           if (var28 instanceof ParticleEffectPovActionClip && (var23 = (ParticleEffectPovActionClip)var28).isActive(var17)) {
                              if (!var18) {
                                 emit(var4, var11, var10, var9, var23, var16, var14, var17);
                                 var18 = true;
                              }
                           } else {
                              ScreenEffectPovActionClip var29;
                              if (var28 instanceof ScreenEffectPovActionClip
                                 && (var29 = (ScreenEffectPovActionClip)var28).isActive(var17)
                                 && var29.hasEffect("totem")) {
                                 emitTotem(var4, var11, var10, var9, var29, var17 - (float)var29.tick.get().intValue());
                              }
                           }
                        }
                     }
                  }
               } finally {
                  ParticleRecorder.resumeCapture();
               }
            }
         }
      }
   }

   private static void emitTotem(class_310 var0, class_243 var1, float var2, float var3, ScreenEffectPovActionClip var4, float var5) {
      boolean var6 = var4.totemParticles.isEmpty() ? false : var4.totemParticles.interpolate(var5);
      if (!var6) {
         var4.lastTotemParticleTick = Integer.MIN_VALUE;
      } else {
         int var8 = (int)var5;
         if (var8 >= 0 && var4.lastTotemParticleTick != var8) {
            var4.lastTotemParticleTick = var8;

            for (int var9 = 0; var9 < 16; var9++) {
               double var14 = (double)(RANDOM.nextFloat() * 2.0F - 1.0F);
               double var10;
               double var12;
               if (var14 * var14 + (var12 = (double)(RANDOM.nextFloat() * 2.0F - 1.0F)) * var12 + (var10 = (double)(RANDOM.nextFloat() * 2.0F - 1.0F)) * var10
                  <= 1.0) {
                  double var16 = var1.field_1352 + var14 / 4.0 * (double)var2;
                  double var18 = var1.field_1351 + (0.5 + var12 / 4.0) * (double)var3;
                  double var20 = var1.field_1350 + var10 / 4.0 * (double)var2;
                  var0.field_1713.method_3056(class_2398.field_11220, var16, var18, var20, var14, var12 + 0.2, var10);
               }
            }
         }
      }
   }

   private static void emitEatingParticles(class_310 var0, class_243 var1, float var2, float var3, IEntity var4, Replay var5, float var6, RecordedHandData var7) {
      int var8 = (int)Math.floor((double)var6);
      class_1799 var9 = var7.activeItem.interpolate((float)var8, class_1799.field_8037);
      if ((var9 == null || var9.method_7960() || var9.method_31574(class_1802.field_8162)) && var5 != null && var5.keyframes != null) {
         class_1799 var10 = var5.keyframes.getMainHandStack(var6);
         if (var10 == null || var10.method_7960() || var10.method_31574(class_1802.field_8162)) {
            var10 = var5.keyframes.offHand.interpolate(var6, class_1799.field_8037);
         }

         if (var10 != null && !var10.method_7960() && !var10.method_31574(class_1802.field_8162)) {
            var9 = var10;
         }
      }

      if (var9 != null && !var9.method_7960() && !var9.method_31574(class_1802.field_8162)) {
         class_1839 var23 = var9.method_7976();
         if (var23 == class_1839.field_8950 || var23 == class_1839.field_8946) {
            class_2392 var11 = new class_2392(class_2398.field_11218, var9);
            float var12 = var4 != null
               ? var4.getHeadYaw()
               : (var5 != null && var5.keyframes != null ? (float)var5.keyframes.yaw.interpolate(var6, 0.0).doubleValue() : 0.0F);
            float var13 = var4 != null
               ? var4.getPitch()
               : (var5 != null && var5.keyframes != null ? (float)var5.keyframes.pitch.interpolate(var6, 0.0).doubleValue() : 0.0F);
            float var14 = -var13 * (float) (Math.PI / 180.0);
            float var15 = -var12 * (float) (Math.PI / 180.0);
            int var16 = 1 + RANDOM.nextInt(3);

            for (int var17 = 0; var17 < var16; var17++) {
               class_243 var18 = new class_243(((double)RANDOM.nextFloat() - 0.5) * 0.1, (double)RANDOM.nextFloat() * 0.1 + 0.1, 0.0)
                  .method_1037(var14)
                  .method_1024(var15);
               double var19 = (double)(-RANDOM.nextFloat()) * 0.4 - 0.2;
               class_243 var21 = new class_243(((double)RANDOM.nextFloat() - 0.5) * 0.3, var19, 0.6).method_1037(var14).method_1024(var15);
               class_243 var22 = var1.method_1031(0.0, (double)var3 * 0.85, 0.0).method_1019(var21);
               var0.field_1713
                  .method_3056(var11, var22.field_1352, var22.field_1351, var22.field_1350, var18.field_1352, var18.field_1351 + 0.05, var18.field_1350);
            }
         }
      }
   }

   private static void emit(class_310 var0, class_243 var1, float var2, float var3, ParticleEffectPovActionClip var4, IEntity var5, Replay var6, float var7) {
      class_2394 var15 = ParticleEffects.fromClip(var4);
      if (var15 != null) {
         if (var15.method_10295() == class_2398.field_11218) {
            class_1799 var21 = null;
            if (var6 != null) {
               ReplayKeyframes var38 = var6.keyframes;
               class_1799 var35;
               ReplayKeyframesPovAccess var36;
               RecordedHandData var37;
               if (var6.keyframes instanceof ReplayKeyframesPovAccess
                  && (var37 = (var36 = (ReplayKeyframesPovAccess)var38).bbsPov$getHand()) != null
                  && (var35 = var37.activeItem.interpolate((float)((int)Math.floor((double)var7)), class_1799.field_8037)) != null
                  && !var35.method_7960()
                  && !var35.method_31574(class_1802.field_8162)) {
                  var21 = var35;
               }
            }

            if (var21 == null || var21.method_7960() || var21.method_31574(class_1802.field_8162)) {
               var21 = var4.extraItem();
            }

            if ((var21 == null || var21.method_7960() || var21.method_31574(class_1802.field_8162)) && var6 != null && var6.keyframes != null) {
               class_1799 var39 = var6.keyframes.getMainHandStack(var7);
               if (var39 == null || var39.method_7960() || var39.method_31574(class_1802.field_8162)) {
                  var39 = var6.keyframes.offHand.interpolate(var7, class_1799.field_8037);
               }

               if (var39 != null && !var39.method_7960() && !var39.method_31574(class_1802.field_8162)) {
                  var21 = var39;
               }
            }

            if (var21 == null || var21.method_7960() || var21.method_31574(class_1802.field_8162)) {
               var21 = new class_1799(class_1802.field_8279);
            }

            class_2392 var33 = new class_2392(class_2398.field_11218, var21);
            float var40 = var5 != null ? var5.getHeadYaw() : (var6 != null ? (float)var6.keyframes.yaw.interpolate(var7, 0.0).doubleValue() : 0.0F);
            float var23 = var5 != null ? var5.getPitch() : (var6 != null ? (float)var6.keyframes.pitch.interpolate(var7, 0.0).doubleValue() : 0.0F);
            float var41 = -var23 * (float) (Math.PI / 180.0);
            float var25 = -var40 * (float) (Math.PI / 180.0);
            int var26 = 1 + RANDOM.nextInt(3);

            for (int var27 = 0; var27 < var26; var27++) {
               class_243 var28 = new class_243(((double)RANDOM.nextFloat() - 0.5) * 0.1, (double)RANDOM.nextFloat() * 0.1 + 0.1, 0.0)
                  .method_1037(var41)
                  .method_1024(var25);
               double var29 = (double)(-RANDOM.nextFloat()) * 0.4 - 0.2;
               class_243 var31 = new class_243(((double)RANDOM.nextFloat() - 0.5) * 0.3, var29, 0.6).method_1037(var41).method_1024(var25);
               class_243 var32 = var1.method_1031(0.0, (double)var3 * 0.85, 0.0).method_1019(var31);
               var0.field_1713
                  .method_3056(var33, var32.field_1352, var32.field_1351, var32.field_1350, var28.field_1352, var28.field_1351 + 0.05, var28.field_1350);
            }
         } else {
            boolean var14 = var15.method_10295() == class_2398.field_11226;
            if (!var14 || RANDOM.nextBoolean()) {
               if (var15.method_10295() != class_2398.field_11217) {
                  class_243 var34 = ParticleSpaces.pointInActorAabb(var1, var2, var3, RANDOM);
                  double var8;
                  double var10;
                  double var12;
                  if (var14) {
                     var12 = (RANDOM.nextDouble() - 0.5) * 0.05;
                     var10 = 0.02 + RANDOM.nextDouble() * 0.03;
                     var8 = (RANDOM.nextDouble() - 0.5) * 0.05;
                  } else {
                     var12 = (RANDOM.nextDouble() - 0.5) * 0.15;
                     var10 = RANDOM.nextDouble() * 0.2;
                     var8 = (RANDOM.nextDouble() - 0.5) * 0.15;
                  }

                  var0.field_1713.method_3056(var15, var34.field_1352, var34.field_1351, var34.field_1350, var12, var10, var8);
               } else {
                  class_243 var17 = var1.method_1031((RANDOM.nextDouble() - 0.5) * (double)var2, 0.1, (RANDOM.nextDouble() - 0.5) * (double)var2);
                  float var18 = var5 != null
                     ? var5.getHeadYaw()
                     : (var6 != null && var6.keyframes != null ? (float)var6.keyframes.yaw.interpolate(var7, 0.0).doubleValue() : 0.0F);
                  float var19 = (float)Math.toRadians((double)var18);
                  double var20 = Math.sin((double)var19) * 0.15 + (RANDOM.nextDouble() - 0.5) * 0.1;
                  double var22 = 0.15 + RANDOM.nextDouble() * 0.1;
                  double var24 = -Math.cos((double)var19) * 0.15 + (RANDOM.nextDouble() - 0.5) * 0.1;
                  var0.field_1713.method_3056(var15, var17.field_1352, var17.field_1351, var17.field_1350, var20, var22, var24);
               }
            }
         }
      }
   }

   public static boolean hidesLivePlayerParticles() {
      if (ParticleRecorder.isArmed() || ParticleRecorder.isPlaybackEmit()) {
         return false;
      } else if (activeWorldController() != null) {
         return true;
      } else {
         UIFilmPanel var0 = PovViewportMetrics.resolveFilmPanel();
         if (var0 == null) {
            var0 = PovReplaySettings.getFilmPanel();
         }

         return var0 != null && var0.getData() != null;
      }
   }

   private static BaseFilmController activeWorldController() {
      Films var0 = BBSModClient.getFilms();
      if (var0 == null) {
         return null;
      } else {
         List var1 = ((FilmsPovAccess)var0).bbsPov$getControllers();
         if (var1 != null && !var1.isEmpty()) {
            for (int var2 = var1.size() - 1; var2 >= 0; var2--) {
               BaseFilmController var3 = (BaseFilmController)var1.get(var2);
               if (var3 != null && !var3.hasFinished()) {
                  return var3;
               }
            }

            return null;
         } else {
            return null;
         }
      }
   }
}
