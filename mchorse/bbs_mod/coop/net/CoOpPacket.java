package mchorse.bbs_mod.coop.net;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class CoOpPacket {
   public static final String TYPE_HANDSHAKE = "handshake";
   public static final String TYPE_CREW_UPDATE = "crew_update";
   public static final String TYPE_ROLE_CHANGE = "role_change";
   public static final String TYPE_TIMELINE_SCRUB = "timeline_scrub";
   public static final String TYPE_RECORDING_COUNTDOWN = "rec_countdown";
   public static final String TYPE_RECORDING_STOP = "rec_stop";
   public static final String TYPE_POSE_SYNC = "pose_sync";
   public static final String TYPE_SKIN_SYNC = "skin_sync";
   public static final String TYPE_LIP_SYNC = "lip_sync";
   public static final String TYPE_PING = "ping";
   public static final String TYPE_PONG = "pong";
   public static final String TYPE_CHAT = "chat";
   public static final String TYPE_INVITE = "invite";
   public static final String TYPE_INVITE_RESPONSE = "invite_response";
   public static final String TYPE_PRESET_SHARE = "preset_share";
   public static final String TYPE_CURSOR = "cursor";
   private static final Gson GSON = new Gson();
   private final String type;
   private final JsonObject payload;

   public CoOpPacket(String var1) {
      this.type = var1 == null ? "" : var1;
      this.payload = new JsonObject();
   }

   public CoOpPacket(String var1, JsonObject var2) {
      this.type = var1 == null ? "" : var1;
      this.payload = var2 == null ? new JsonObject() : var2;
   }

   public String getType() {
      return this.type;
   }

   public JsonObject getPayload() {
      return this.payload;
   }

   public String serialize() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", this.type);
      var1.add("payload", this.payload);
      return GSON.toJson(var1);
   }

   public static CoOpPacket deserialize(String var0) {
      if (var0 != null && !var0.trim().isEmpty()) {
         try {
            JsonObject var1 = JsonParser.parseString(var0).getAsJsonObject();
            String var2 = var1.has("type") ? var1.get("type").getAsString() : "";
            JsonObject var3 = var1.has("payload") && var1.get("payload").isJsonObject() ? var1.getAsJsonObject("payload") : new JsonObject();
            return new CoOpPacket(var2, var3);
         } catch (Exception var4) {
            return null;
         }
      } else {
         return null;
      }
   }
}
