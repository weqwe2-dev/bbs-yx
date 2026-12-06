package Glaxium.POV.camera.clip;

import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.replay.PovReplaySettings;
import Glaxium.POV.replay.ReplayPovAccess;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public final class PovCameraClips {
   private PovCameraClips() {
   }

   public static double getStandingEyeHeight(IEntity var0, Form var1) {
      if (var1 != null && var1.hitbox.get()) {
         float var2 = var1.hitboxHeight.get();
         float var3 = var1.hitboxEyeHeight.get();
         if (var3 <= 0.0F) {
            var3 = 0.9F;
         }

         return (double)(var2 * var3);
      } else {
         return var0 != null ? var0.getEyeHeight() : 1.62;
      }
   }

   public static double getSneakingEyeHeight(IEntity var0, Form var1) {
      if (var1 != null && var1.hitbox.get()) {
         float var2 = var1.hitboxHeight.get() * var1.hitboxSneakMultiplier.get();
         float var3 = var1.hitboxEyeHeight.get();
         if (var3 <= 0.0F) {
            var3 = 0.9F;
         }

         return (double)(var2 * var3);
      } else {
         return 1.27;
      }
   }

   public static boolean isSneakingAt(Replay var0, IEntity var1, int var2) {
      if (var0 != null && var0.keyframes != null && var0.keyframes.sneaking != null && !var0.keyframes.sneaking.isEmpty()) {
         int var3 = var0.looping.get();
         int var4 = var3 > 0 ? (var2 % var3 + var3) % var3 : var2;
         return var0.keyframes.sneaking.interpolate((float)var4) > 0.5;
      } else {
         return var1 != null && var1.isSneaking();
      }
   }

   public static double getSmoothPovEyeHeight(Replay var0, IEntity var1, Form var2, float var3) {
      double var6 = getStandingEyeHeight(var1, var2);
      double var4;
      if (Math.abs(var6 - (var4 = getSneakingEyeHeight(var1, var2))) < 1.0E-5) {
         return var6;
      } else {
         int var8 = (int)Math.floor((double)var3);
         float var9 = var3 - (float)var8;
         int var10 = var8 - 8;
         double var11 = isSneakingAt(var0, var1, var10) ? var4 : var6;

         for (int var13 = var10 + 1; var13 <= var8; var13++) {
            double var14 = isSneakingAt(var0, var1, var13) ? var4 : var6;
            var11 += (var14 - var11) * 0.5;
         }

         double var15 = isSneakingAt(var0, var1, var8 + 1) ? var4 : var6;
         double var17 = var11 + (var15 - var11) * 0.5;
         return Lerps.lerp(var11, var17, (double)var9);
      }
   }

   public static double getPovEyeHeight(IEntity var0) {
      return var0 == null ? 1.62 : getPovEyeHeight(var0, var0.getForm());
   }

   public static double getPovEyeHeight(IEntity var0, Form var1) {
      return getSmoothPovEyeHeight(null, var0, var1, 0.0F);
   }

   public static PovCameraClip resolve(Film var0, float var1) {
      if (var0 == null) {
         return null;
      } else {
         int var2 = (int)Math.floor((double)var1);
         PovCameraClip var3 = null;
         int var4 = Integer.MIN_VALUE;

         for (Clip var6 : var0.camera.getClips(var2)) {
            if (var6 instanceof PovCameraClip) {
               PovCameraClip var7 = (PovCameraClip)var6;
               if (var7.enabled.get() && var7.layer.get() >= var4) {
                  var3 = var7;
                  var4 = var7.layer.get();
               }
            }
         }

         return var3;
      }
   }

   public static Replay resolveReplay(Film var0, float var1) {
      return resolveReplay(var0, resolve(var0, var1));
   }

   public static Replay resolveReplay(Film var0, PovCameraClip var1) {
      if (var0 != null && var1 != null) {
         List var2 = var0.replays.getList();
         int var3 = var1.selector.get();
         return var3 >= 0 && var3 < var2.size() ? (Replay)var2.get(var3) : null;
      } else {
         return null;
      }
   }

   public static int indexOfReplay(Film var0, Replay var1) {
      return var0 != null && var1 != null ? var0.replays.getList().indexOf(var1) : -1;
   }

   public static boolean hasAny(Film var0) {
      return var0 != null && !var0.camera.getClips(PovCameraClip.class).isEmpty();
   }

   public static boolean isActive(UIFilmPanel var0) {
      return var0 != null && resolve(var0.getData(), (float)var0.getCursor()) != null;
   }

   public static void ensureLegacyClip(Film var0) {
      if (var0 != null && !hasAny(var0)) {
         List var1 = var0.replays.getList();
         Replay var2 = var0.getFirstPersonReplay();
         if (var2 == null) {
            for (Replay var4 : var1) {
               if (PovReplaySettings.isOverlayEnabled(var4)) {
                  var2 = var4;
                  break;
               }
            }
         }

         if (var2 != null) {
            int var5 = var1.indexOf(var2);
            if (var5 >= 0) {
               var2.fp.set(Boolean.valueOf(false));
               if (var2 instanceof ReplayPovAccess var6) {
                  var6.bbsPov$getOverlayEnabled().set(Boolean.valueOf(false));
               }

               PovCameraClip var7 = new PovCameraClip();
               var7.tick.set(Integer.valueOf(0));
               var7.duration.set(Integer.valueOf(inferDuration(var0)));
               var7.layer.set(Integer.valueOf(Math.max(0, var0.camera.getTopLayer() + 1)));
               var7.selector.set(Integer.valueOf(var5));
               var7.hands.set(Boolean.valueOf(true));
               var7.hud.set(Boolean.valueOf(true));
               var7.crosshair.set(Boolean.valueOf(true));
               var7.actions.set(Boolean.valueOf(true));
               var7.cursor.set(Boolean.valueOf(true));
               var7.headLook.set(Boolean.valueOf(true));
               var0.camera.addClip(var7);
               var0.camera.sync();
            }
         }
      }
   }

   private static int inferDuration(Film var0) {
      int var1 = Math.max(1, var0.camera.calculateDuration());

      for (Replay var3 : var0.replays.getList()) {
         for (KeyframeChannel var6 : var3.keyframes.getChannels()) {
            var1 = Math.max(var1, (int)Math.ceil(var6.getLength()) + 1);
         }

         var1 = Math.max(var1, var3.actions.calculateDuration());
         ReplayKeyframes var7 = var3.keyframes;
         ReplayKeyframesPovAccess var4;
         if (var7 instanceof ReplayKeyframesPovAccess && (var4 = (ReplayKeyframesPovAccess)var7).bbsPov$getActions() != null) {
            var1 = Math.max(var1, var4.bbsPov$getActions().calculateDuration());
         }
      }

      return Math.max(1, var1);
   }
}
