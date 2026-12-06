package mchorse.bbs_mod.api.client.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_276;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class ClientVanillaAccess {
   private ClientVanillaAccess() {
   }

   public static class_276 getFramebuffer(class_310 client) {
      return client.field_1689;
   }

   public static void setFramebuffer(class_310 client, class_276 framebuffer) {
      client.field_1689 = framebuffer;
   }
}
