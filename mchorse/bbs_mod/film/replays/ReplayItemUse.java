package mchorse.bbs_mod.film.replays;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.actions.types.item.UseItemActionClip;
import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1839;

public class ReplayItemUse {
   public static ItemUsePose.Use compute(Replay replay, float tick, boolean mainHand, class_1309 user) {
      class_1799 displayed = mainHand
         ? itemAt(replay.keyframes.hotbar.get(replay.keyframes.getSelectedSlot(tick)), tick)
         : itemAt(replay.keyframes.offHand, tick);
      ItemUsePose.Use state = null;
      float latest = Float.NEGATIVE_INFINITY;
      List<Float> fires = new ArrayList<>();

      for (Clip clip : replay.actions.get()) {
         if (clip instanceof UseItemActionClip) {
            UseItemActionClip useClip = (UseItemActionClip)clip;
            if (useClip.hand.get() == mainHand) {
               class_1799 clipStack = useClip.itemStack.get();
               class_1839 action = displayed.method_7976() != class_1839.field_8952 ? displayed.method_7976() : clipStack.method_7976();
               if (action != class_1839.field_8952) {
                  class_1799 timing = displayed.method_7976() != class_1839.field_8952 ? displayed : clipStack;
                  float window = useClip.duration.get() > 1 ? (float)useClip.duration.get().intValue() : naturalWindow(action, timing, user);
                  fires.clear();
                  collectFires(useClip, tick, fires);

                  for (float fire : fires) {
                     if (tick < fire + window && fire > latest) {
                        latest = fire;
                        state = new ItemUsePose.Use(action, tick - fire, timing, window, user);
                     }
                  }
               }
            }
         }
      }

      return state;
   }

   public static class_1799 itemAt(KeyframeChannel<class_1799> channel, float tick) {
      KeyframeSegment<class_1799> segment = channel.find(tick);
      return segment == null ? class_1799.field_8037 : segment.a.getValue();
   }

   private static float naturalWindow(class_1839 action, class_1799 stack, class_1309 user) {
      switch (action) {
         case field_8950:
         case field_8946:
            int eating = ItemUsePose.maxUseTime(stack, user);
            return eating > 0 ? (float)eating : 32.0F;
         case field_8947:
            return (float)Math.max(1, ItemUsePose.pullTime(stack, user));
         case field_8951:
            return 10.0F;
         default:
            return 20.0F;
      }
   }

   private static void collectFires(ActionClip clip, float tick, List<Float> fires) {
      if (clip.enabled.get()) {
         int start = clip.tick.get();
         if (!(tick < (float)start)) {
            int frequency = clip.frequency.get();
            if (frequency <= 0) {
               fires.add((float)start);
            } else {
               float inside = Math.min(tick, (float)(start + clip.duration.get() - 1)) - (float)start;

               for (int k = 0; (float)(k * frequency) <= inside; k++) {
                  fires.add((float)(start + k * frequency));
               }
            }
         }
      }
   }
}
