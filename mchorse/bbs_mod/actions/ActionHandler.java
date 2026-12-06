package mchorse.bbs_mod.actions;

import mchorse.bbs_mod.actions.types.blocks.PlaceBlockActionClip;
import mchorse.bbs_mod.actions.types.chat.ChatActionClip;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.ChatMessage;
import net.minecraft.class_1934;
import net.minecraft.class_3222;

public class ActionHandler {
   public static void registerHandlers(ActionManager actions) {
      ServerMessageEvents.CHAT_MESSAGE.register((ChatMessage)(message, sender, params) -> {
         String literalString = message.method_46291().method_54160();
         if (literalString != null) {
            actions.addAction(sender, () -> {
               ChatActionClip clip = new ChatActionClip();
               clip.message.set(literalString);
               return clip;
            });
         }
      });
      PlayerBlockBreakEvents.AFTER.register((After)(world, player, pos, state, blockEntity) -> {
         if (player instanceof class_3222 serverPlayer) {
            actions.addAction(serverPlayer, () -> {
               PlaceBlockActionClip clip = new PlaceBlockActionClip();
               clip.state.set(world.method_8320(pos));
               clip.x.set(Integer.valueOf(pos.method_10263()));
               clip.y.set(Integer.valueOf(pos.method_10264()));
               clip.z.set(Integer.valueOf(pos.method_10260()));
               clip.drop.set(Boolean.valueOf(serverPlayer.field_13974.method_14257() == class_1934.field_9215));
               return clip;
            });
         }
      });
   }
}
