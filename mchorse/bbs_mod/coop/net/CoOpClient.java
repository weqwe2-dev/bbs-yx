package mchorse.bbs_mod.coop.net;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.StudioRole;

public class CoOpClient {
   private Socket socket;
   private BufferedReader reader;
   private BufferedWriter writer;
   private Thread workerThread;
   private Thread pingThread;
   private volatile boolean connected = false;
   private String hostAddress;
   private int hostPort;
   private int latencyMs = 0;

   public synchronized void connect(String var1, int var2, String var3, String var4, StudioRole var5) throws Exception {
      this.disconnect();
      this.hostAddress = var1;
      this.hostPort = var2;
      this.socket = new Socket(var1, var2);
      this.reader = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), StandardCharsets.UTF_8));
      this.writer = new BufferedWriter(new OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8));
      this.connected = true;
      JsonObject var6 = new JsonObject();
      var6.addProperty("username", var3);
      var6.addProperty("uuid", var4);
      var6.addProperty("role", var5 != null ? var5.getId() : "stunt_actor");
      var6.addProperty("version", "2.7.1-bbs-ms");
      this.send(new CoOpPacket("handshake", var6));
      this.workerThread = new Thread(() -> {
         try {
            String var1x;
            try {
               while (this.connected && (var1x = this.reader.readLine()) != null) {
                  CoOpPacket var2x = CoOpPacket.deserialize(var1x);
                  if (var2x != null) {
                     this.handlePacket(var2x);
                  }
               }
            } catch (Exception var6x) {
            }
         } finally {
            this.disconnect();
         }
      }, "BBS-CoOp-ClientWorker");
      this.workerThread.setDaemon(true);
      this.workerThread.start();
      this.pingThread = new Thread(() -> {
         while (this.connected) {
            try {
               JsonObject var1x = new JsonObject();
               var1x.addProperty("time", System.currentTimeMillis());
               this.send(new CoOpPacket("ping", var1x));
               Thread.sleep(3000L);
            } catch (Exception var2x) {
               break;
            }
         }
      }, "BBS-CoOp-ClientPinger");
      this.pingThread.setDaemon(true);
      this.pingThread.start();
   }

   public synchronized void disconnect() {
      this.connected = false;
      if (this.workerThread != null) {
         this.workerThread.interrupt();
         this.workerThread = null;
      }

      if (this.pingThread != null) {
         this.pingThread.interrupt();
         this.pingThread = null;
      }

      try {
         if (this.socket != null && !this.socket.isClosed()) {
            this.socket.close();
         }
      } catch (Exception var2) {
      }

      this.socket = null;
      this.reader = null;
      this.writer = null;
   }

   public boolean isConnected() {
      return this.connected && this.socket != null && !this.socket.isClosed();
   }

   public String getHostAddress() {
      return this.hostAddress;
   }

   public int getHostPort() {
      return this.hostPort;
   }

   public int getLatencyMs() {
      return this.latencyMs;
   }

   public void send(CoOpPacket var1) {
      if (this.isConnected() && var1 != null && this.writer != null) {
         try {
            synchronized (this) {
               this.writer.write(var1.serialize());
               this.writer.newLine();
               this.writer.flush();
            }
         } catch (Exception var5) {
            this.disconnect();
         }
      }
   }

   private void handlePacket(CoOpPacket var1) {
      String var2 = var1.getType();
      JsonObject var3 = var1.getPayload();
      CoOpSession var4 = CoOpSession.getInstance();
      if ("pong".equals(var2)) {
         long var5 = var3.has("time") ? var3.get("time").getAsLong() : 0L;
         if (var5 > 0L) {
            this.latencyMs = (int)Math.max(0L, System.currentTimeMillis() - var5);
            var4.updateLocalPing(this.latencyMs);
         }
      } else if ("crew_update".equals(var2)) {
         if (var3.has("crew") && var3.get("crew").isJsonArray()) {
            JsonArray var19 = var3.getAsJsonArray("crew");
            ArrayList var6 = new ArrayList();

            for (JsonElement var8 : var19) {
               if (var8.isJsonObject()) {
                  JsonObject var9 = var8.getAsJsonObject();
                  String var10 = var9.has("username") ? var9.get("username").getAsString() : "";
                  String var11 = var9.has("uuid") ? var9.get("uuid").getAsString() : "";
                  String var12 = var9.has("role") ? var9.get("role").getAsString() : "stunt_actor";
                  int var13 = var9.has("ping") ? var9.get("ping").getAsInt() : 0;
                  boolean var14 = var9.has("isHost") && var9.get("isHost").getAsBoolean();
                  boolean var15 = var9.has("micActive") && var9.get("micActive").getAsBoolean();
                  float var16 = var9.has("lipSyncJaw") ? var9.get("lipSyncJaw").getAsFloat() : 0.0F;
                  String var17 = var9.has("currentActorId") ? var9.get("currentActorId").getAsString() : "";
                  CrewMember var18 = new CrewMember(var10, var11, StudioRole.fromString(var12), var14);
                  var18.setPingMs(var13);
                  var18.setMicActive(var15);
                  var18.setLipSyncJaw(var16);
                  var18.setCurrentActorId(var17);
                  var6.add(var18);
               }
            }

            var4.setCrewRoster(var6);
         }
      } else if ("timeline_scrub".equals(var2)) {
         var4.onRemoteTimelineScrub(var3);
      } else if ("rec_countdown".equals(var2)) {
         var4.onRemoteRecordingCountdown(var3);
      } else if ("rec_stop".equals(var2)) {
         var4.onRemoteRecordingStop(var3);
      } else if ("pose_sync".equals(var2)) {
         var4.onRemotePoseSync(var3);
      } else if ("skin_sync".equals(var2)) {
         var4.onRemoteSkinSync(var3);
      } else if ("lip_sync".equals(var2)) {
         var4.onRemoteLipSync(var3);
      } else if ("invite".equals(var2)) {
         var4.onRemoteInvite(var3);
      } else if ("preset_share".equals(var2)) {
         var4.onRemotePresetShare(var3);
      }
   }
}
