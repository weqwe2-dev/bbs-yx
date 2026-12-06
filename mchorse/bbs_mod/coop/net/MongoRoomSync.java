package mchorse.bbs_mod.coop.net;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.StudioRole;
import net.minecraft.class_310;
import org.bson.Document;

public class MongoRoomSync {
   public static final String ATLAS_URI = "mongodb://shreyash34545465_db_user:jkJ9BWeRpe53d6eY@ac-x4ck3dr-shard-00-00.vblrtlv.mongodb.net:27017,ac-x4ck3dr-shard-00-01.vblrtlv.mongodb.net:27017,ac-x4ck3dr-shard-00-02.vblrtlv.mongodb.net:27017/?ssl=true&replicaSet=atlas-wqaui1-shard-0&authSource=admin";
   private static final String DATABASE_NAME = "bbs_coop";
   private static final String COLLECTION_NAME = "rooms";
   private static final MongoRoomSync INSTANCE = new MongoRoomSync();
   private MongoRoomSync.CloudState cloudState = MongoRoomSync.CloudState.OFFLINE;
   private String roomCode = "";
   private boolean hosting = false;
   private String statusMessage = "Cloud Sync Standby";
   private MongoClient mongoClient;
   private MongoDatabase database;
   private MongoCollection<Document> roomsCollection;
   private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1, var0 -> {
      Thread var1 = new Thread(var0, "BBS-MongoRoomSync");
      var1.setDaemon(true);
      return var1;
   });
   private ScheduledFuture<?> syncTask;
   private int lastAppliedTick = -1;
   private boolean lastAppliedRecording = false;
   private int lastAppliedCountdown = 0;
   private long lastEventTimestamp = 0L;

   private MongoRoomSync() {
   }

   public static MongoRoomSync getInstance() {
      return INSTANCE;
   }

   public static String generateRoomCode() {
      int var0 = 1000 + new Random().nextInt(9000);
      return "BBS-" + var0;
   }

   public synchronized String getRoomCode() {
      return this.roomCode;
   }

   public synchronized boolean isHosting() {
      return this.hosting;
   }

   public synchronized MongoRoomSync.CloudState getCloudState() {
      return this.cloudState;
   }

   public synchronized String getStatusMessage() {
      return this.statusMessage;
   }

   public synchronized boolean isCloudConnected() {
      return this.cloudState == MongoRoomSync.CloudState.CONNECTED;
   }

   public synchronized void hostRoom(String var1, StudioRole var2) {
      String var3 = var1 != null && !var1.trim().isEmpty() ? var1.trim().toUpperCase() : generateRoomCode();
      this.roomCode = var3;
      this.hosting = true;
      this.lastAppliedTick = -1;
      this.lastEventTimestamp = System.currentTimeMillis();
      CoOpSession var4 = CoOpSession.getInstance();
      var4.hostSameWorldSession(var2 != null ? var2 : StudioRole.CO_DIRECTOR);
      this.startSyncLoop();
      this.connectAsync();
   }

   public synchronized void joinRoom(String var1, StudioRole var2) {
      if (var1 != null && !var1.trim().isEmpty()) {
         String var3 = var1.trim().toUpperCase();
         this.roomCode = var3;
         this.hosting = false;
         this.lastAppliedTick = -1;
         this.lastEventTimestamp = System.currentTimeMillis();
         CoOpSession var4 = CoOpSession.getInstance();
         var4.joinSameWorldSession("CloudHost", var2 != null ? var2 : StudioRole.STUNT_ACTOR);
         this.startSyncLoop();
         this.connectAsync();
      }
   }

   public synchronized void leaveRoom() {
      this.stopSyncLoop();
      if (this.cloudState == MongoRoomSync.CloudState.CONNECTED && this.roomsCollection != null && !this.roomCode.isEmpty()) {
         String var1 = this.roomCode;
         boolean var2 = this.hosting;
         this.scheduler.execute(() -> {
            try {
               if (var2) {
                  this.roomsCollection.deleteOne(Filters.eq("_id", var1));
               } else {
                  CoOpSession var3 = CoOpSession.getInstance();
                  String var4 = var3.getLocalUsername();
                  this.roomsCollection.updateOne(Filters.eq("_id", var1), Updates.pull("participants", new Document("user", var4)));
               }
            } catch (Throwable var5) {
            }
         });
      }

      this.roomCode = "";
      this.hosting = false;
      this.cloudState = MongoRoomSync.CloudState.OFFLINE;
      this.statusMessage = "Cloud Sync Offline";
      CoOpSession.getInstance().disconnect();
   }

   private synchronized void startSyncLoop() {
      this.stopSyncLoop();
      this.syncTask = this.scheduler.scheduleWithFixedDelay(this::tickSync, 200L, 300L, TimeUnit.MILLISECONDS);
   }

   private synchronized void stopSyncLoop() {
      if (this.syncTask != null) {
         this.syncTask.cancel(false);
         this.syncTask = null;
      }
   }

   private void connectAsync() {
      this.cloudState = MongoRoomSync.CloudState.CONNECTING;
      this.statusMessage = "Connecting to Atlas Cloud (" + this.roomCode + ")...";
      this.scheduler
         .execute(
            () -> {
               try {
                  if (this.mongoClient == null) {
                     MongoClientSettings var1 = MongoClientSettings.builder()
                        .applyConnectionString(
                           new ConnectionString(
                              "mongodb://shreyash34545465_db_user:jkJ9BWeRpe53d6eY@ac-x4ck3dr-shard-00-00.vblrtlv.mongodb.net:27017,ac-x4ck3dr-shard-00-01.vblrtlv.mongodb.net:27017,ac-x4ck3dr-shard-00-02.vblrtlv.mongodb.net:27017/?ssl=true&replicaSet=atlas-wqaui1-shard-0&authSource=admin"
                           )
                        )
                        .applyToSocketSettings(var0 -> var0.connectTimeout(4L, TimeUnit.SECONDS).readTimeout(4L, TimeUnit.SECONDS))
                        .applyToClusterSettings(var0 -> var0.serverSelectionTimeout(4L, TimeUnit.SECONDS))
                        .build();
                     this.mongoClient = MongoClients.create(var1);
                     this.database = this.mongoClient.getDatabase("bbs_coop");
                     this.roomsCollection = this.database.getCollection("rooms");
                  }

                  Document var8 = this.database.runCommand(new Document("ping", 1));
                  if (var8 != null && var8.containsKey("ok")) {
                     synchronized (this) {
                        this.cloudState = MongoRoomSync.CloudState.CONNECTED;
                        this.statusMessage = "Atlas Online · Room " + this.roomCode;
                     }

                     CoOpChatBridge.printLocalNotification("§a[BBS Cloud] §fConnected to MongoDB Cloud Room §b" + this.roomCode);
                     return;
                  }
               } catch (Throwable var7) {
                  String var2 = var7.getMessage();
                  synchronized (this) {
                     if (var2 == null || !var2.contains("internal_error") && !var2.contains("fatal alert") && !var2.contains("ServerSelector")) {
                        this.cloudState = MongoRoomSync.CloudState.ERROR;
                        this.statusMessage = "Atlas Standby · Local/Chat Bridge Active";
                     } else {
                        this.cloudState = MongoRoomSync.CloudState.WHITELIST_REQUIRED;
                        this.statusMessage = "Atlas IP Whitelist Required (0.0.0.0/0) · Local/Chat Bridge Active";
                     }
                  }
               }
            }
         );
   }

   private void tickSync() {
      if (!this.roomCode.isEmpty()) {
         if (this.cloudState == MongoRoomSync.CloudState.CONNECTED && this.roomsCollection != null) {
            try {
               if (this.hosting) {
                  this.syncAsHost();
               } else {
                  this.syncAsClient();
               }
            } catch (Throwable var2) {
            }
         }
      }
   }

   private void syncAsHost() {
      CoOpSession var1 = CoOpSession.getInstance();
      String var2 = var1.getLocalUsername();
      int var3 = var1.getTakeCount();
      boolean var4 = var1.isRecording();
      int var5 = var1.getCountdownTicks();
      ArrayList var6 = new ArrayList();

      for (CrewMember var8 : var1.getCrewMembers()) {
         var6.add(
            new Document("user", var8.getUsername())
               .append("role", var8.getRole().getId())
               .append("isHost", var8.isHost())
               .append("lastSeen", System.currentTimeMillis())
         );
      }

      Document var9 = new Document("host", var2)
         .append("recording", var4)
         .append("countdown", var5)
         .append("take", var3)
         .append("lastActive", System.currentTimeMillis())
         .append("participants", var6);
      this.roomsCollection.updateOne(Filters.eq("_id", this.roomCode), new Document("$set", var9), new UpdateOptions().upsert(true));
      Document var10 = this.roomsCollection.find(Filters.eq("_id", this.roomCode)).first();
      if (var10 != null) {
         this.processRemoteEvents(var10);
      }
   }

   private void syncAsClient() {
      CoOpSession var1 = CoOpSession.getInstance();
      String var2 = var1.getLocalUsername();
      Document var3 = this.roomsCollection.find(Filters.eq("_id", this.roomCode)).first();
      if (var3 != null) {
         long var4 = var3.getLong("lastActive");
         if (System.currentTimeMillis() - var4 <= 60000L) {
            String var6 = var3.getString("host");
            if (var6 != null && !var6.isEmpty()) {
               List var7 = var3.getList("participants", Document.class);
               if (var7 != null) {
                  ArrayList var8 = new ArrayList();

                  for (Document var10 : var7) {
                     String var11 = var10.getString("user");
                     String var12 = var10.getString("role");
                     boolean var13 = Boolean.TRUE.equals(var10.getBoolean("isHost"));
                     StudioRole var14 = StudioRole.fromString(var12);
                     var8.add(new CrewMember(var11, UUID.randomUUID().toString(), var14, var13));
                  }

                  var1.setCrewRoster(var8);
               }
            }

            if (var3.containsKey("tick")) {
               int var15 = var3.getInteger("tick");
               if (var15 != this.lastAppliedTick) {
                  this.lastAppliedTick = var15;
                  this.executeOnClient(() -> var1.onRemoteTimelineScrub(var15));
               }
            }

            if (var3.containsKey("recording")) {
               boolean var16 = Boolean.TRUE.equals(var3.getBoolean("recording"));
               if (var16 != this.lastAppliedRecording) {
                  this.lastAppliedRecording = var16;
                  var1.setRecordingState(var16);
               }
            }

            if (var3.containsKey("countdown")) {
               int var17 = var3.getInteger("countdown");
               if (var17 != this.lastAppliedCountdown) {
                  this.lastAppliedCountdown = var17;
                  if (var17 > 0) {
                     this.executeOnClient(() -> var1.startRecordingCountdown(var17));
                  }
               }
            }

            if (var3.containsKey("take")) {
               int var18 = var3.getInteger("take");
               var1.setTakeCount(var18);
            }

            this.processRemoteEvents(var3);
            Document var19 = new Document("user", var2)
               .append("role", var1.getLocalRole().getId())
               .append("isHost", false)
               .append("lastSeen", System.currentTimeMillis());
            this.roomsCollection.updateOne(Filters.eq("_id", this.roomCode), Updates.addToSet("participants", var19));
         }
      }
   }

   private void processRemoteEvents(Document var1) {
      if (var1.containsKey("events")) {
         List var2 = var1.getList("events", Document.class);
         if (var2 != null && !var2.isEmpty()) {
            String var3 = CoOpSession.getInstance().getLocalUsername();

            for (Document var5 : var2) {
               long var6 = var5.getLong("ts");
               if (var6 > this.lastEventTimestamp) {
                  this.lastEventTimestamp = var6;
                  String var8 = var5.getString("from");
                  if (var8 == null || !var8.equalsIgnoreCase(var3)) {
                     String var9 = var5.getString("type");
                     String var10 = var5.getString("data");
                     if (var9 != null && var10 != null) {
                        try {
                           JsonObject var11 = JsonParser.parseString(var10).getAsJsonObject();
                           if ("preset_share".equals(var9)) {
                              CoOpSession.getInstance().onRemotePresetShare(var11);
                           } else if ("timeline_scrub".equals(var9)) {
                              int var12 = var11.has("tick") ? var11.get("tick").getAsInt() : 0;
                              this.executeOnClient(() -> CoOpSession.getInstance().onRemoteTimelineScrub(var12));
                           } else if ("rec_countdown".equals(var9)) {
                              int var14 = var11.has("ticks") ? var11.get("ticks").getAsInt() : 60;
                              this.executeOnClient(() -> CoOpSession.getInstance().startRecordingCountdown(var14));
                           }
                        } catch (Throwable var13) {
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void broadcastPacket(CoOpPacket var1) {
      if (var1 != null) {
         CoOpChatBridge.broadcastToCrew(var1);
         if (this.cloudState == MongoRoomSync.CloudState.CONNECTED && this.roomsCollection != null && !this.roomCode.isEmpty()) {
            String var2 = this.roomCode;
            String var3 = var1.getType();
            JsonObject var4 = var1.getPayload();
            String var5 = CoOpSession.getInstance().getLocalUsername();
            this.scheduler
               .execute(
                  () -> {
                     try {
                        if ("timeline_scrub".equals(var3) && var4 != null && var4.has("tick")) {
                           int var9 = var4.get("tick").getAsInt();
                           this.roomsCollection.updateOne(Filters.eq("_id", var2), Updates.set("tick", var9));
                           return;
                        }

                        if ("rec_countdown".equals(var3) && var4 != null && var4.has("ticks")) {
                           int var8 = var4.get("ticks").getAsInt();
                           this.roomsCollection.updateOne(Filters.eq("_id", var2), Updates.set("countdown", var8));
                           return;
                        }

                        if ("rec_stop".equals(var3) && var4 != null && var4.has("take")) {
                           int var7 = var4.get("take").getAsInt();
                           this.roomsCollection
                              .updateOne(
                                 Filters.eq("_id", var2),
                                 Updates.combine(Updates.set("recording", false), Updates.set("countdown", 0), Updates.set("take", var7))
                              );
                           return;
                        }

                        Document var5x = new Document("from", var5)
                           .append("type", var3)
                           .append("data", var4 != null ? var4.toString() : "{}")
                           .append("ts", System.currentTimeMillis());
                        this.roomsCollection.updateOne(Filters.eq("_id", var2), Updates.push("events", var5x));
                     } catch (Throwable var6) {
                     }
                  }
               );
         }
      }
   }

   private void executeOnClient(Runnable var1) {
      if (var1 != null) {
         class_310 var2 = class_310.method_1551();
         if (var2 != null) {
            var2.execute(var1);
         } else {
            var1.run();
         }
      }
   }

   public static enum CloudState {
      OFFLINE,
      CONNECTING,
      CONNECTED,
      WHITELIST_REQUIRED,
      ERROR;
   }
}
