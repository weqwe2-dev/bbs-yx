package mchorse.bbs_mod.utils;

import com.mojang.authlib.GameProfile;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.network.ClientNetwork;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2940;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.joml.Vector3d;

@Environment(EnvType.CLIENT)
public class PlayerUtils {
   public static void teleport(double x, double y, double z, float yaw, float pitch) {
      teleport(x, y, z, yaw, yaw, pitch);
   }

   public static void teleport(double x, double y, double z, float yaw, float bodyYaw, float pitch) {
      class_746 player = class_310.method_1551().field_1724;
      if (!ClientNetwork.isIsBBSModOnServer()) {
         String command = "tp " + player.method_7334().getName() + " " + x + " " + y + " " + z + " " + yaw + " " + pitch;
         player.field_3944.method_45731(command);
      } else {
         ClientNetwork.sendTeleport(x, y, z, yaw, bodyYaw, pitch);
         player.method_36456(yaw);
         player.method_5847(yaw);
         player.method_5636(bodyYaw);
         player.method_36457(pitch);
      }
   }

   public static Vector3d teleportToReplay(Replay replay, int tick) {
      class_746 player = class_310.method_1551().field_1724;
      ReplayKeyframes keyframes = replay == null ? null : replay.keyframes;
      if (player != null && keyframes != null && (!keyframes.x.isEmpty() || !keyframes.y.isEmpty() || !keyframes.z.isEmpty())) {
         int replayTick = replay.getTick(tick);
         double x = keyframes.x.interpolate((float)replayTick);
         double y = keyframes.y.interpolate((float)replayTick);
         double z = keyframes.z.interpolate((float)replayTick);
         float yaw = keyframes.yaw.interpolate((float)replayTick).floatValue();
         float headYaw = keyframes.headYaw.interpolate((float)replayTick).floatValue();
         float bodyYaw = keyframes.bodyYaw.interpolate((float)replayTick).floatValue();
         float pitch = keyframes.pitch.interpolate((float)replayTick).floatValue();
         teleport(x, y, z, headYaw, pitch);
         player.method_36456(yaw);
         player.method_5847(headYaw);
         player.method_5636(bodyYaw);
         player.method_36457(pitch);
         return new Vector3d(x, y, z);
      } else {
         return null;
      }
   }

   public static void teleport(double x, double y, double z) {
      class_746 player = class_310.method_1551().field_1724;
      if (!ClientNetwork.isIsBBSModOnServer()) {
         player.field_3944.method_45731("tp " + player.method_7334().getName() + " " + x + " " + y + " " + z);
      } else {
         ClientNetwork.sendTeleport(player, x, y, z);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class ProtectedAccess extends class_1657 {
      public static class_2940<Byte> getModelParts() {
         return field_7518;
      }

      public ProtectedAccess(class_1937 world, class_2338 pos, float yaw, GameProfile gameProfile) {
         super(world, pos, yaw, gameProfile);
      }

      public boolean method_7325() {
         return false;
      }

      public boolean method_7337() {
         return false;
      }
   }
}
