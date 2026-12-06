package mchorse.bbs_mod.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_1657;
import net.minecraft.class_2540;
import net.minecraft.class_2960;

@Environment(EnvType.CLIENT)
public class ClientPacketCrusher extends PacketCrusher {
   @Override
   protected void sendBuffer(class_1657 entity, class_2960 identifier, class_2540 buf) {
      ClientPlayNetworking.send(ServerNetwork.BufPayload.from(buf, ServerNetwork.idFor(identifier)));
   }
}
