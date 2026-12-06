package mchorse.bbs_mod.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1657;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;

public class ServerPacketCrusher extends PacketCrusher {
   @Override
   protected void sendBuffer(class_1657 entity, class_2960 identifier, class_2540 buf) {
      ServerPlayNetworking.send((class_3222)entity, ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(identifier)));
   }
}
