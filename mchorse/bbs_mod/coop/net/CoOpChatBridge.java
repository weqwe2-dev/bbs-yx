package mchorse.bbs_mod.coop.net;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.InviteNotification;
import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.coop.model.RemoteCursorTracker;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_634;

public class CoOpChatBridge {
   public static final String PREFIX = "[BBS-COOP:";
   public static final String SUFFIX = "]";
   private static final Map<String, CoOpChatBridge.ChunkGroup> pendingChunks = new ConcurrentHashMap<>();

   private static synchronized String assembleChunk(String var0, int var1, int var2, String var3) {
      long var4 = System.currentTimeMillis();
      pendingChunks.entrySet().removeIf(var2x -> var4 - var2x.getValue().created > 30000L);
      CoOpChatBridge.ChunkGroup var6 = pendingChunks.computeIfAbsent(var0, var1x -> new CoOpChatBridge.ChunkGroup(var2));
      if (var1 >= 0 && var1 < var6.parts.length && var6.parts[var1] == null) {
         var6.parts[var1] = var3;
         var6.received++;
      }

      if (var6.received >= var2) {
         pendingChunks.remove(var0);
         StringBuilder var7 = new StringBuilder();

         for (String var11 : var6.parts) {
            if (var11 != null) {
               var7.append(var11);
            }
         }

         return var7.toString();
      } else {
         return null;
      }
   }

   public static boolean handleIncomingChat(String var0) {
      if (var0 != null && var0.contains("[BBS-COOP:")) {
         int var1 = var0.indexOf("[BBS-COOP:") + "[BBS-COOP:".length();
         int var2 = var0.lastIndexOf("]");
         if (var2 <= var1) {
            return false;
         } else {
            String var3 = var0.substring(var1, var2).trim();

            String var4;
            try {
               if (var3.startsWith("{")) {
                  var4 = var3;
               } else {
                  byte[] var5 = Base64.getUrlDecoder().decode(var3);
                  var4 = new String(var5, StandardCharsets.UTF_8);
               }
            } catch (Throwable var13) {
               var4 = var3;
            }

            try {
               JsonElement var15 = JsonParser.parseString(var4);
               if (!var15.isJsonObject()) {
                  return false;
               } else {
                  JsonObject var6 = var15.getAsJsonObject();
                  String var7 = var6.has("type") ? var6.get("type").getAsString() : (var6.has("t") ? var6.get("t").getAsString() : "");
                  if ("inv".equals(var7)) {
                     var7 = "invite";
                  }

                  if ("acc".equals(var7)) {
                     var7 = "accept";
                  }

                  if ("cur".equals(var7)) {
                     var7 = "cursor";
                  }

                  if ("scrub".equals(var7)) {
                     var7 = "timeline_scrub";
                  }

                  if ("rec".equals(var7)) {
                     var7 = "rec_countdown";
                  }

                  if ("stop".equals(var7)) {
                     var7 = "rec_stop";
                  }

                  if ("chk".equals(var7)) {
                     String var16 = var6.has("id") ? var6.get("id").getAsString() : "";
                     int var9 = var6.has("i") ? var6.get("i").getAsInt() : 0;
                     int var10 = var6.has("n") ? var6.get("n").getAsInt() : 1;
                     String var11 = var6.has("s") ? var6.get("s").getAsString() : "";
                     if (!var16.isEmpty() && var10 > 0 && var9 >= 0 && var9 < var10) {
                        String var12 = assembleChunk(var16, var9, var10, var11);
                        if (var12 != null) {
                           return handleIncomingChat("[BBS-COOP:" + var12 + "]");
                        }
                     }

                     return true;
                  } else {
                     JsonObject var8 = var6.has("data") && var6.get("data").isJsonObject()
                        ? var6.getAsJsonObject("data")
                        : (var6.has("d") && var6.get("d").isJsonObject() ? var6.getAsJsonObject("d") : var6);
                     dispatchPacket(var7, var8);
                     return true;
                  }
               }
            } catch (Throwable var14) {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static void dispatchPacket(String var0, JsonObject var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null) {
         CoOpSession var2 = CoOpSession.getInstance();
         String var3 = var2.getLocalUsername();
         if ("invite".equals(var0)) {
            String var18 = var1.has("toUser") ? var1.get("toUser").getAsString() : (var1.has("to") ? var1.get("to").getAsString() : "");
            if (var18.isEmpty() || var18.equalsIgnoreCase(var3)) {
               String var21 = var1.has("fromUser") ? var1.get("fromUser").getAsString() : (var1.has("f") ? var1.get("f").getAsString() : "Host");
               if (!var21.equalsIgnoreCase(var3)) {
                  String var24 = var1.has("sessionName") ? var1.get("sessionName").getAsString() : "BBS Studio";
                  StudioRole var27 = StudioRole.STUNT_ACTOR;
                  if (var1.has("role")) {
                     var27 = StudioRole.fromString(var1.get("role").getAsString());
                  } else if (var1.has("r")) {
                     var27 = StudioRole.fromString(var1.get("r").getAsString());
                  }

                  InviteNotification var30 = new InviteNotification(UUID.randomUUID().toString(), var21, var3, "same_world", 0, var24, var27);
                  InviteManager.getInstance().receiveInvite(var30);
                  printLocalNotification("§d[BBS Co-Op] §f" + var21 + " invited you to Co-Op Studio! Open Co-Op Studio (F6) to accept.");
               }
            }
         } else if ("join".equals(var0) || "accept".equals(var0)) {
            String var17 = var1.has("user")
               ? var1.get("user").getAsString()
               : (var1.has("u") ? var1.get("u").getAsString() : (var1.has("fromUser") ? var1.get("fromUser").getAsString() : ""));
            if (!var17.isEmpty() && !var17.equalsIgnoreCase(var3)) {
               StudioRole var20 = StudioRole.STUNT_ACTOR;
               if (var1.has("role")) {
                  var20 = StudioRole.fromString(var1.get("role").getAsString());
               } else if (var1.has("r")) {
                  var20 = StudioRole.fromString(var1.get("r").getAsString());
               }

               if (!var2.isActive()) {
                  var2.hostSameWorldSession(StudioRole.CO_DIRECTOR);
               }

               var2.addCrewMember(new CrewMember(var17, UUID.randomUUID().toString(), var20, false));
               printLocalNotification("§a[BBS Co-Op] §f" + var17 + " joined your Co-Op Studio session!");
               JsonObject var23 = new JsonObject();
               var23.addProperty("hostUser", var3);
               var23.addProperty("take", var2.getTakeCount());
               JsonArray var26 = new JsonArray();

               for (CrewMember var32 : var2.getCrewMembers()) {
                  JsonObject var34 = new JsonObject();
                  var34.addProperty("username", var32.getUsername());
                  var34.addProperty("role", var32.getRole().getId());
                  var34.addProperty("isHost", var32.isHost());
                  var26.add(var34);
               }

               var23.add("roster", var26);
               sendPacket(var17, new CoOpPacket("welcome", var23));
            }
         } else if ("welcome".equals(var0)) {
            String var16 = var1.has("hostUser") ? var1.get("hostUser").getAsString() : "";
            ArrayList var19 = new ArrayList();
            if (var1.has("roster") && var1.get("roster").isJsonArray()) {
               for (JsonElement var25 : var1.getAsJsonArray("roster")) {
                  if (var25.isJsonObject()) {
                     JsonObject var28 = var25.getAsJsonObject();
                     String var31 = var28.get("username").getAsString();
                     String var33 = var28.has("uuid") ? var28.get("uuid").getAsString() : "";
                     StudioRole var35 = var28.has("role") ? StudioRole.fromString(var28.get("role").getAsString()) : StudioRole.STUNT_ACTOR;
                     boolean var36 = var28.has("isHost") && var28.get("isHost").getAsBoolean();
                     var19.add(new CrewMember(var31, var33, var35, var36));
                  }
               }
            }

            var2.onSameWorldSessionConnected(var16, var19);
            printLocalNotification("§a[BBS Co-Op] §fConnected to Co-Op Studio hosted by " + var16 + "!");
         } else if ("timeline_scrub".equals(var0)) {
            int var15 = var1.has("tick") ? var1.get("tick").getAsInt() : 0;
            var2.onRemoteTimelineScrub(var15);
         } else if ("rec_countdown".equals(var0)) {
            var2.onRemoteRecordingCountdown(var1);
         } else if ("rec_stop".equals(var0)) {
            int var14 = var1.has("take") ? var1.get("take").getAsInt() : var2.getTakeCount() + 1;
            var2.onRemoteTakeStop(var14);
         } else if ("preset_share".equals(var0)) {
            var2.onRemotePresetShare(var1);
         } else if ("cursor".equals(var0)) {
            String var4 = var1.has("user") ? var1.get("user").getAsString() : "";
            if (!var4.isEmpty() && !var4.equalsIgnoreCase(var3)) {
               String var5 = var1.has("filmId") ? var1.get("filmId").getAsString() : "";
               int var6 = var1.has("panel") ? var1.get("panel").getAsInt() : 0;
               int var7 = var1.has("replay") ? var1.get("replay").getAsInt() : -1;
               float var8 = var1.has("tick") ? var1.get("tick").getAsFloat() : 0.0F;
               float var9 = var1.has("normY") ? var1.get("normY").getAsFloat() : 0.0F;
               String var10 = var1.has("sheet") ? var1.get("sheet").getAsString() : "";
               ArrayList var11 = new ArrayList();
               if (var1.has("selected") && var1.get("selected").isJsonArray()) {
                  for (JsonElement var13 : var1.getAsJsonArray("selected")) {
                     var11.add(var13.getAsInt());
                  }
               }

               RemoteCursorTracker.getInstance().update(var4, var5, var6, var7, var8, var9, var10, var11);
            }
         }
      }
   }

   public static void sendPacket(String var0, CoOpPacket var1) {
      if (var0 != null && !var0.trim().isEmpty() && var1 != null) {
         JsonObject var2 = new JsonObject();
         String var3 = var1.getType();
         String var4 = var3;
         if ("invite".equals(var3)) {
            var4 = "inv";
         } else if ("accept".equals(var3) || "join".equals(var3)) {
            var4 = "acc";
         } else if ("cursor".equals(var3)) {
            var4 = "cur";
         } else if ("timeline_scrub".equals(var3)) {
            var4 = "scrub";
         } else if ("rec_countdown".equals(var3)) {
            var4 = "rec";
         } else if ("rec_stop".equals(var3)) {
            var4 = "stop";
         }

         var2.addProperty("t", var4);
         JsonObject var5 = var1.getPayload();
         if (var5 != null) {
            if ("invite".equals(var3)) {
               if (var5.has("fromUser")) {
                  var2.addProperty("f", var5.get("fromUser").getAsString());
               }

               if (var5.has("toUser")) {
                  var2.addProperty("to", var5.get("toUser").getAsString());
               }

               if (var5.has("role")) {
                  var2.addProperty("r", var5.get("role").getAsString());
               }
            } else if (!"accept".equals(var3) && !"join".equals(var3)) {
               var2.add("d", var5);
            } else {
               if (var5.has("user")) {
                  var2.addProperty("u", var5.get("user").getAsString());
               } else if (var5.has("fromUser")) {
                  var2.addProperty("u", var5.get("fromUser").getAsString());
               }

               if (var5.has("role")) {
                  var2.addProperty("r", var5.get("role").getAsString());
               }
            }
         }

         String var6 = var2.toString();
         String var7 = "msg " + var0.trim() + " [BBS-COOP:" + var6 + "]";
         if (var7.length() <= 200) {
            dispatchRawCommand(var7);
         } else {
            String var8 = Integer.toHexString((int)(System.currentTimeMillis() & 65535L));
            byte var9 = 90;
            int var10 = (var6.length() + var9 - 1) / var9;

            for (int var11 = 0; var11 < var10; var11++) {
               int var12 = var11 * var9;
               int var13 = Math.min(var6.length(), var12 + var9);
               String var14 = var6.substring(var12, var13);
               JsonObject var15 = new JsonObject();
               var15.addProperty("t", "chk");
               var15.addProperty("id", var8);
               var15.addProperty("i", var11);
               var15.addProperty("n", var10);
               var15.addProperty("s", var14);
               String var16 = "msg " + var0.trim() + " [BBS-COOP:" + var15.toString() + "]";
               dispatchRawCommand(var16);
            }
         }
      }
   }

   private static void dispatchRawCommand(String var0) {
      if (var0 != null && var0.length() <= 256) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null) {
            try {
               class_634 var2 = var1.method_1562();
               if (var2 != null) {
                  var2.method_45730(var0);
                  return;
               }
            } catch (Throwable var4) {
            }

            try {
               var1.execute(() -> {
                  try {
                     class_634 var2x = var1.method_1562();
                     if (var2x != null) {
                        var2x.method_45730(var0);
                     }
                  } catch (Throwable var3x) {
                  }
               });
            } catch (Throwable var3) {
            }
         }
      }
   }

   public static void broadcastToCrew(CoOpPacket var0) {
      if (var0 != null) {
         CoOpSession var1 = CoOpSession.getInstance();
         String var2 = var1.getLocalUsername();

         for (CrewMember var4 : var1.getCrewMembers()) {
            if (var4 != null && var4.getUsername() != null && !var4.getUsername().equalsIgnoreCase(var2)) {
               sendPacket(var4.getUsername(), var0);
            }
         }
      }
   }

   public static void broadcastCursor(String var0, int var1, int var2, float var3, float var4, String var5, List<Integer> var6) {
      CoOpSession var7 = CoOpSession.getInstance();
      if (var7.isActive() && var7.getCrewMembers().size() > 1) {
         JsonObject var8 = new JsonObject();
         var8.addProperty("user", var7.getLocalUsername());
         var8.addProperty("filmId", var0 == null ? "" : var0);
         var8.addProperty("panel", var1);
         var8.addProperty("replay", var2);
         var8.addProperty("tick", var3);
         var8.addProperty("normY", var4);
         var8.addProperty("sheet", var5 == null ? "" : var5);
         if (var6 != null && !var6.isEmpty()) {
            JsonArray var9 = new JsonArray();

            for (int var11 : var6) {
               var9.add(var11);
            }

            var8.add("selected", var9);
         }

         broadcastToCrew(new CoOpPacket("cursor", var8));
      }
   }

   public static void printLocalNotification(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null) {
            try {
               if (var1.field_1705 != null && var1.field_1705.method_1743() != null) {
                  var1.field_1705.method_1743().method_1812(class_2561.method_30163(var0));
                  return;
               }
            } catch (Throwable var4) {
            }

            try {
               var1.execute(() -> {
                  try {
                     if (var1.field_1705 != null && var1.field_1705.method_1743() != null) {
                        var1.field_1705.method_1743().method_1812(class_2561.method_30163(var0));
                     }
                  } catch (Throwable var3x) {
                  }
               });
            } catch (Throwable var3) {
            }
         }
      }
   }

   private static class ChunkGroup {
      final long created = System.currentTimeMillis();
      final String[] parts;
      int received = 0;

      ChunkGroup(int var1) {
         this.parts = new String[var1];
      }
   }
}
