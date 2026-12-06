package mchorse.bbs_mod.coop.net;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.StudioRole;

public class CoOpServer {
   private final int port;
   private final String hostUsername;
   private final String hostUuid;
   private ServerSocket serverSocket;
   private Thread listenerThread;
   private volatile boolean running = false;
   private final List<CoOpServer.ClientHandler> clients = new CopyOnWriteArrayList<>();

   public CoOpServer(int var1, String var2, String var3) {
      this.port = var1;
      this.hostUsername = var2 != null && !var2.isEmpty() ? var2 : "Director";
      this.hostUuid = var3 == null ? "" : var3;
   }

   public synchronized void start() throws Exception {
      if (!this.running) {
         this.serverSocket = new ServerSocket(this.port);
         this.running = true;
         this.listenerThread = new Thread(() -> {
            while (this.running) {
               try {
                  Socket var1 = this.serverSocket.accept();
                  CoOpServer.ClientHandler var2 = new CoOpServer.ClientHandler(var1);
                  this.clients.add(var2);
                  var2.start();
               } catch (Exception var3) {
                  if (this.running) {
                     continue;
                  }
                  break;
               }
            }
         }, "BBS-CoOp-ServerListener");
         this.listenerThread.setDaemon(true);
         this.listenerThread.start();
         LanDiscovery.getInstance().startAnnouncing(this.hostUsername, this.port, this.clients.size() + 1);
      }
   }

   public synchronized void stop() {
      this.running = false;
      LanDiscovery.getInstance().stopAnnouncing();

      for (CoOpServer.ClientHandler var2 : this.clients) {
         var2.close();
      }

      this.clients.clear();
      if (this.serverSocket != null) {
         try {
            this.serverSocket.close();
         } catch (Exception var3) {
         }

         this.serverSocket = null;
      }

      if (this.listenerThread != null) {
         this.listenerThread.interrupt();
         this.listenerThread = null;
      }
   }

   public boolean isRunning() {
      return this.running;
   }

   public int getPort() {
      return this.port;
   }

   public void broadcast(CoOpPacket var1) {
      if (var1 != null) {
         String var2 = var1.serialize();

         for (CoOpServer.ClientHandler var4 : this.clients) {
            var4.sendRaw(var2);
         }
      }
   }

   public void broadcastExcept(CoOpServer.ClientHandler var1, CoOpPacket var2) {
      if (var2 != null) {
         String var3 = var2.serialize();

         for (CoOpServer.ClientHandler var5 : this.clients) {
            if (var5 != var1) {
               var5.sendRaw(var3);
            }
         }
      }
   }

   public void broadcastCrewRoster() {
      CoOpSession var1 = CoOpSession.getInstance();
      List var2 = var1.getCrewMembers();
      JsonObject var3 = new JsonObject();
      JsonArray var4 = new JsonArray();

      for (CrewMember var6 : var2) {
         JsonObject var7 = new JsonObject();
         var7.addProperty("username", var6.getUsername());
         var7.addProperty("uuid", var6.getUuid());
         var7.addProperty("role", var6.getRole().getId());
         var7.addProperty("ping", var6.getPingMs());
         var7.addProperty("isHost", var6.isHost());
         var7.addProperty("micActive", var6.isMicActive());
         var7.addProperty("lipSyncJaw", var6.getLipSyncJaw());
         var7.addProperty("currentActorId", var6.getCurrentActorId());
         var4.add(var7);
      }

      var3.add("crew", var4);
      this.broadcast(new CoOpPacket("crew_update", var3));
      LanDiscovery.getInstance().startAnnouncing(this.hostUsername, this.port, var2.size());
   }

   public class ClientHandler extends Thread {
      private final Socket socket;
      private BufferedReader reader;
      private BufferedWriter writer;
      private volatile boolean active = true;
      private CrewMember member;

      public ClientHandler(Socket nullx) {
         super("BBS-CoOp-ClientWorker");
         this.socket = nullx;
         this.setDaemon(true);
      }

      @Override
      public void run() {
         try {
            this.reader = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), StandardCharsets.UTF_8));
            this.writer = new BufferedWriter(new OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8));

            String var1;
            while (this.active && (var1 = this.reader.readLine()) != null) {
               CoOpPacket var2 = CoOpPacket.deserialize(var1);
               if (var2 != null) {
                  this.handlePacket(var2);
               }
            }
         } catch (Exception var6) {
         } finally {
            this.close();
         }
      }

      private void handlePacket(CoOpPacket var1) {
         String var2 = var1.getType();
         JsonObject var3 = var1.getPayload();
         CoOpSession var4 = CoOpSession.getInstance();
         if ("handshake".equals(var2)) {
            String var5 = var3.has("username") ? var3.get("username").getAsString() : "Actor";
            String var6 = var3.has("uuid") ? var3.get("uuid").getAsString() : "";
            String var7 = var3.has("role") ? var3.get("role").getAsString() : "stunt_actor";
            StudioRole var8 = StudioRole.fromString(var7);
            this.member = new CrewMember(var5, var6, var8, false);
            var4.addCrewMember(this.member);
            CoOpServer.this.broadcastCrewRoster();
         } else if ("ping".equals(var2)) {
            long var9 = var3.has("time") ? var3.get("time").getAsLong() : 0L;
            JsonObject var13 = new JsonObject();
            var13.addProperty("time", var9);
            this.sendRaw(new CoOpPacket("pong", var13).serialize());
         } else if ("timeline_scrub".equals(var2)) {
            CoOpServer.this.broadcastExcept(this, var1);
            var4.onRemoteTimelineScrub(var3);
         } else if ("rec_countdown".equals(var2)) {
            CoOpServer.this.broadcast(var1);
            var4.onRemoteRecordingCountdown(var3);
         } else if ("rec_stop".equals(var2)) {
            CoOpServer.this.broadcast(var1);
            var4.onRemoteRecordingStop(var3);
         } else if ("pose_sync".equals(var2)) {
            CoOpServer.this.broadcastExcept(this, var1);
            var4.onRemotePoseSync(var3);
         } else if ("skin_sync".equals(var2)) {
            CoOpServer.this.broadcast(var1);
            var4.onRemoteSkinSync(var3);
         } else if ("lip_sync".equals(var2)) {
            if (this.member != null) {
               float var10 = var3.has("jaw") ? var3.get("jaw").getAsFloat() : 0.0F;
               this.member.setLipSyncJaw(var10);
               this.member.setMicActive(var10 > 0.05F);
            }

            CoOpServer.this.broadcastExcept(this, var1);
            var4.onRemoteLipSync(var3);
         } else if ("role_change".equals(var2)) {
            String var11 = var3.has("username") ? var3.get("username").getAsString() : "";
            String var12 = var3.has("role") ? var3.get("role").getAsString() : "";
            var4.setMemberRole(var11, StudioRole.fromString(var12));
            CoOpServer.this.broadcastCrewRoster();
         } else if ("invite".equals(var2)) {
            CoOpServer.this.broadcast(var1);
            var4.onRemoteInvite(var3);
         } else if ("preset_share".equals(var2)) {
            CoOpServer.this.broadcastExcept(this, var1);
            var4.onRemotePresetShare(var3);
         }
      }

      public void sendRaw(String var1) {
         if (this.active && this.writer != null) {
            try {
               synchronized (this) {
                  this.writer.write(var1);
                  this.writer.newLine();
                  this.writer.flush();
               }
            } catch (Exception var5) {
               this.close();
            }
         }
      }

      public void close() {
         this.active = false;
         CoOpServer.this.clients.remove(this);
         if (this.member != null) {
            CoOpSession.getInstance().removeCrewMember(this.member.getUsername());
            CoOpServer.this.broadcastCrewRoster();
         }

         try {
            if (this.socket != null && !this.socket.isClosed()) {
               this.socket.close();
            }
         } catch (Exception var2) {
         }
      }
   }
}
