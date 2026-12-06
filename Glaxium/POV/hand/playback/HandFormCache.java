package Glaxium.POV.hand.playback;

import java.util.Map;
import java.util.WeakHashMap;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;

public final class HandFormCache {
   private static final Map<Replay, ModelForm> FORMS = new WeakHashMap<>();
   private static final Map<Replay, HandFormCache.PlaybackState> STATES = new WeakHashMap<>();
   private static final HandFormCache.PlaybackState FALLBACK_STATE = new HandFormCache.PlaybackState();

   private HandFormCache() {
   }

   public static ModelForm get(Replay var0) {
      return FORMS.computeIfAbsent(var0, var0x -> new ModelForm());
   }

   public static void updateIfNeeded(ModelForm var0, IEntity var1, Replay var2, float var3, boolean var4) {
      if (var0 != null) {
         int var5 = (int)Math.floor((double)var3);
         HandFormCache.PlaybackState var6 = var2 != null ? STATES.computeIfAbsent(var2, var0x -> new HandFormCache.PlaybackState()) : FALLBACK_STATE;
         if (var6.lastTick == Integer.MIN_VALUE) {
            var6.lastTick = var5;
            var6.lastPlaying = var4;
            var0.update(var1);
         } else {
            if (var5 != var6.lastTick) {
               int var7 = var5 - var6.lastTick;
               var6.lastTick = var5;
               var6.lastPlaying = var4;
               if (var4 && var7 > 0 && var7 <= 4) {
                  for (int var10 = 0; var10 < var7; var10++) {
                     var0.update(var1);
                  }
               } else {
                  if (var7 < 0 && FormUtilsClient.getRenderer(var0) instanceof ModelFormRenderer var9) {
                     var9.resetAnimator();
                  }

                  var0.update(var1);
               }
            } else if (var4 != var6.lastPlaying) {
               var6.lastPlaying = var4;
               var0.update(var1);
            }
         }
      }
   }

   private static final class PlaybackState {
      int lastTick = Integer.MIN_VALUE;
      boolean lastPlaying = false;
   }
}
