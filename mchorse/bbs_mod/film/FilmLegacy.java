package mchorse.bbs_mod.film;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import net.minecraft.class_1304;
import net.minecraft.class_1799;

public class FilmLegacy {
   public static final String LEGACY_MAIN_HAND = "item_main_hand";
   public static final String LEGACY_INVENTORY = "inventory";

   public static void migrateHotbar(Film film, BaseType data) {
      if (data.isMap()) {
         MapType map = data.asMap();
         ListType replaysData = map.getList("replays");
         List<class_1799> inventory = readInventory(map.get("inventory"));
         List<Replay> replays = film.replays.getList();

         for (int i = 0; i < replays.size() && i < replaysData.size(); i++) {
            Replay replay = replays.get(i);
            if (!hasHotbar(replay.keyframes)) {
               KeyframeChannel<class_1799> hand = readLegacyHand(replaysData.get(i));
               List<class_1799> start = replay.fp.get() ? inventory : null;
               if (hand != null && !hand.isEmpty() || start != null && !start.isEmpty()) {
                  migrate(replay.keyframes, hand, start);
                  migrateWorn(replay.keyframes, start);
               }
            }
         }
      }
   }

   private static void migrate(ReplayKeyframes keyframes, KeyframeChannel<class_1799> hand, List<class_1799> inventory) {
      class_1799[] hotbar = new class_1799[9];

      for (int i = 0; i < hotbar.length; i++) {
         class_1799 stack = inventory != null && i < inventory.size() ? inventory.get(i) : class_1799.field_8037;
         hotbar[i] = stack;
         if (!stack.method_7960()) {
            keyframes.hotbar.get(i).insert(0.0F, stack.method_7972());
         }
      }

      if (hand != null && !hand.isEmpty()) {
         int last = lastTick(hand, keyframes.selectedSlot);

         for (int tick = 0; tick <= last; tick++) {
            int slot = keyframes.getSelectedSlot((float)tick);
            class_1799 stack = hand.interpolate((float)tick, class_1799.field_8037);
            if (!class_1799.method_7973(hotbar[slot], stack)) {
               keyframes.hotbar.get(slot).insert((float)tick, stack.method_7972());
               hotbar[slot] = stack;
            }
         }
      }
   }

   private static void migrateWorn(ReplayKeyframes keyframes, List<class_1799> inventory) {
      if (inventory != null) {
         for (class_1304 slot : ReplayKeyframes.DRESS_SLOTS) {
            KeyframeChannel<class_1799> channel = keyframes.getEquipmentChannel(slot);
            if (channel.isEmpty()) {
               int index = slot == class_1304.field_6171 ? 40 : 36 + slot.method_5927();
               class_1799 stack = index < inventory.size() ? inventory.get(index) : class_1799.field_8037;
               if (!stack.method_7960()) {
                  channel.insert(0.0F, stack.method_7972());
               }
            }
         }
      }
   }

   private static boolean hasHotbar(ReplayKeyframes keyframes) {
      for (KeyframeChannel<class_1799> slot : keyframes.hotbar) {
         if (!slot.isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static int lastTick(KeyframeChannel<class_1799> hand, KeyframeChannel<Integer> selectedSlot) {
      int last = 0;

      for (Keyframe<?> keyframe : hand.getKeyframes()) {
         last = Math.max(last, (int)Math.ceil((double)keyframe.getTick()));
      }

      for (Keyframe<?> keyframe : selectedSlot.getKeyframes()) {
         last = Math.max(last, (int)Math.ceil((double)keyframe.getTick()));
      }

      return last;
   }

   private static KeyframeChannel<class_1799> readLegacyHand(BaseType replayData) {
      if (replayData != null && replayData.isMap()) {
         MapType keyframes = replayData.asMap().getMap("keyframes");
         if (!keyframes.has("item_main_hand")) {
            return null;
         } else {
            KeyframeChannel<class_1799> hand = new KeyframeChannel<>("item_main_hand", KeyframeFactories.ITEM_STACK);
            hand.fromData(keyframes.get("item_main_hand"));
            return hand;
         }
      } else {
         return null;
      }
   }

   private static List<class_1799> readInventory(BaseType data) {
      List<class_1799> stacks = new ArrayList<>();
      if (data != null && data.isList()) {
         for (BaseType type : data.asList()) {
            class_1799 stack = KeyframeFactories.ITEM_STACK.fromData(type);
            stacks.add(stack == null ? class_1799.field_8037 : stack);
         }
      }

      return stacks;
   }
}
