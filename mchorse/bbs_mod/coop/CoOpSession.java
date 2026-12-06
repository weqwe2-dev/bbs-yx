package mchorse.bbs_mod.coop;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import mchorse.bbs_mod.coop.net.CoOpChatBridge;
import mchorse.bbs_mod.coop.net.CoOpClient;
import mchorse.bbs_mod.coop.net.CoOpPacket;
import mchorse.bbs_mod.coop.net.CoOpServer;
import mchorse.bbs_mod.coop.net.MongoRoomSync;
import mchorse.bbs_mod.coop.net.P2PRelayManager;
import mchorse.bbs_mod.coop.world.WorldPlayerScanner;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetManager;
import net.minecraft.class_310;

public class CoOpSession {
   private static final CoOpSession INSTANCE = new CoOpSession();
   private CoOpSession.SessionState state = CoOpSession.SessionState.OFFLINE;
   private String localUsername = "Player";
   private String localUuid = "";
   private StudioRole localRole = StudioRole.CO_DIRECTOR;
   private int localPing = 0;
   private CoOpServer server;
   private CoOpClient client;
   private final List<CrewMember> crewMembers = new CopyOnWriteArrayList<>();
   private boolean timelineSyncEnabled = true;
   private boolean poseSyncEnabled = true;
   private boolean povSyncEnabled = true;
   private boolean countdownActive = false;
   private int countdownTicks = 0;
   private boolean isRecording = false;
   private int takeCount = 1;
   private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

   private CoOpSession() {
      this.resolveLocalIdentity();
   }

   public static CoOpSession getInstance() {
      return INSTANCE;
   }

   public void addListener(Runnable var1) {
      if (var1 != null && !this.listeners.contains(var1)) {
         this.listeners.add(var1);
      }
   }

   public void removeListener(Runnable var1) {
      if (var1 != null) {
         this.listeners.remove(var1);
      }
   }

   private void notifyListeners() {
      for (Runnable var2 : this.listeners) {
         try {
            var2.run();
         } catch (Exception var4) {
         }
      }
   }

   public void resolveLocalIdentity() {
      try {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.method_1548() != null) {
            this.localUsername = var1.method_1548().method_1676();
            UUID var2 = var1.method_1548().method_44717();
            this.localUuid = var2 != null ? var2.toString() : UUID.randomUUID().toString();
            return;
         }
      } catch (Throwable var3) {
      }

      this.localUsername = System.getProperty("user.name", "Player");
      this.localUuid = UUID.randomUUID().toString();
   }

   public synchronized void hostSession(int var1, StudioRole var2) throws Exception {
      this.disconnect();
      this.resolveLocalIdentity();
      this.localRole = var2 != null ? var2 : StudioRole.CO_DIRECTOR;
      this.server = new CoOpServer(var1, this.localUsername, this.localUuid);
      this.server.start();
      CrewMember var3 = new CrewMember(this.localUsername, this.localUuid, this.localRole, true);
      this.crewMembers.clear();
      this.crewMembers.add(var3);
      P2PRelayManager.getInstance().openAutoRelay(var1, var0 -> {
      });
      this.state = CoOpSession.SessionState.HOSTING;
      this.notifyListeners();
   }

   public synchronized void joinSession(String var1, int var2, StudioRole var3) throws Exception {
      this.disconnect();
      this.resolveLocalIdentity();
      this.localRole = var3 != null ? var3 : StudioRole.STUNT_ACTOR;
      this.client = new CoOpClient();
      this.client.connect(var1, var2, this.localUsername, this.localUuid, this.localRole);
      CrewMember var4 = new CrewMember(this.localUsername, this.localUuid, this.localRole, false);
      this.crewMembers.clear();
      this.crewMembers.add(var4);
      this.state = CoOpSession.SessionState.CONNECTED;
      this.notifyListeners();
   }

   public synchronized void hostSameWorldSession(StudioRole var1) {
      this.disconnect();
      this.resolveLocalIdentity();
      this.localRole = var1 != null ? var1 : StudioRole.CO_DIRECTOR;
      CrewMember var2 = new CrewMember(this.localUsername, this.localUuid, this.localRole, true);
      this.crewMembers.clear();
      this.crewMembers.add(var2);
      this.state = CoOpSession.SessionState.HOSTING;
      this.notifyListeners();
   }

   public synchronized void joinSameWorldSession(String var1, StudioRole var2) {
      this.disconnect();
      this.resolveLocalIdentity();
      this.localRole = var2 != null ? var2 : StudioRole.STUNT_ACTOR;
      this.crewMembers.clear();
      this.crewMembers.add(new CrewMember(var1, UUID.randomUUID().toString(), StudioRole.CO_DIRECTOR, true));
      this.crewMembers.add(new CrewMember(this.localUsername, this.localUuid, this.localRole, false));
      this.state = CoOpSession.SessionState.CONNECTED;
      JsonObject var3 = new JsonObject();
      var3.addProperty("user", this.localUsername);
      var3.addProperty("uuid", this.localUuid);
      var3.addProperty("role", this.localRole.getId());
      CoOpPacket var4 = new CoOpPacket("join", var3);
      CoOpChatBridge.sendPacket(var1, var4);
      this.notifyListeners();
   }

   public synchronized void onSameWorldSessionConnected(String var1, List<CrewMember> var2) {
      this.disconnect();
      this.resolveLocalIdentity();
      this.crewMembers.clear();
      if (var2 != null && !var2.isEmpty()) {
         this.crewMembers.addAll(var2);
      } else {
         this.crewMembers.add(new CrewMember(var1, UUID.randomUUID().toString(), StudioRole.CO_DIRECTOR, true));
         this.crewMembers.add(new CrewMember(this.localUsername, this.localUuid, this.localRole, false));
      }

      this.state = CoOpSession.SessionState.CONNECTED;
      this.notifyListeners();
   }

   public boolean isActive() {
      return this.state != CoOpSession.SessionState.OFFLINE;
   }

   public synchronized void disconnect() {
      if (this.server != null) {
         this.server.stop();
         this.server = null;
      }

      if (this.client != null) {
         this.client.disconnect();
         this.client = null;
      }

      this.crewMembers.clear();
      this.state = CoOpSession.SessionState.OFFLINE;
      this.countdownActive = false;
      this.countdownTicks = 0;
      this.isRecording = false;
      this.notifyListeners();
   }

   public CoOpSession.SessionState getState() {
      return this.state;
   }

   public boolean isOffline() {
      return this.state == CoOpSession.SessionState.OFFLINE;
   }

   public boolean isHosting() {
      return this.state == CoOpSession.SessionState.HOSTING;
   }

   public boolean isConnectedClient() {
      return this.state == CoOpSession.SessionState.CONNECTED;
   }

   public boolean isSessionActive() {
      return this.state == CoOpSession.SessionState.HOSTING || this.state == CoOpSession.SessionState.CONNECTED;
   }

   public String getLocalUsername() {
      return this.localUsername;
   }

   public StudioRole getLocalRole() {
      return this.localRole;
   }

   public void setLocalRole(StudioRole var1) {
      if (var1 != null) {
         this.localRole = var1;

         for (CrewMember var3 : this.crewMembers) {
            if (var3.getUsername().equalsIgnoreCase(this.localUsername)) {
               var3.setRole(var1);
               break;
            }
         }

         if (this.isHosting() && this.server != null) {
            this.server.broadcastCrewRoster();
         } else if (this.isConnectedClient() && this.client != null) {
            JsonObject var4 = new JsonObject();
            var4.addProperty("username", this.localUsername);
            var4.addProperty("role", var1.getId());
            this.client.send(new CoOpPacket("role_change", var4));
         }

         this.notifyListeners();
      }
   }

   public List<CrewMember> getCrewMembers() {
      return Collections.unmodifiableList(new ArrayList<>(this.crewMembers));
   }

   public void addCrewMember(CrewMember var1) {
      if (var1 != null) {
         this.crewMembers.removeIf(var1x -> var1x.getUsername().equalsIgnoreCase(var1.getUsername()));
         this.crewMembers.add(var1);
         this.notifyListeners();
      }
   }

   public void removeCrewMember(String var1) {
      if (var1 != null) {
         this.crewMembers.removeIf(var1x -> var1x.getUsername().equalsIgnoreCase(var1));
         this.notifyListeners();
      }
   }

   public void setCrewRoster(List<CrewMember> var1) {
      if (var1 != null) {
         this.crewMembers.clear();
         this.crewMembers.addAll(var1);

         for (CrewMember var3 : this.crewMembers) {
            if (var3.getUsername().equalsIgnoreCase(this.localUsername)) {
               this.localRole = var3.getRole();
               break;
            }
         }

         this.notifyListeners();
      }
   }

   public void setMemberRole(String var1, StudioRole var2) {
      if (var1 != null && var2 != null) {
         for (CrewMember var4 : this.crewMembers) {
            if (var4.getUsername().equalsIgnoreCase(var1)) {
               var4.setRole(var2);
               break;
            }
         }

         if (var1.equalsIgnoreCase(this.localUsername)) {
            this.localRole = var2;
         }

         this.notifyListeners();
      }
   }

   public void updateLocalPing(int var1) {
      this.localPing = var1;

      for (CrewMember var3 : this.crewMembers) {
         if (var3.getUsername().equalsIgnoreCase(this.localUsername)) {
            var3.setPingMs(var1);
            break;
         }
      }

      this.notifyListeners();
   }

   public int getLocalPing() {
      return this.localPing;
   }

   public boolean isTimelineSyncEnabled() {
      return this.timelineSyncEnabled;
   }

   public void setTimelineSyncEnabled(boolean var1) {
      this.timelineSyncEnabled = var1;
      this.notifyListeners();
   }

   public boolean isPoseSyncEnabled() {
      return this.poseSyncEnabled;
   }

   public void setPoseSyncEnabled(boolean var1) {
      this.poseSyncEnabled = var1;
      this.notifyListeners();
   }

   public boolean isPovSyncEnabled() {
      return this.povSyncEnabled;
   }

   public void setPovSyncEnabled(boolean var1) {
      this.povSyncEnabled = var1;
      this.notifyListeners();
   }

   public boolean isCountdownActive() {
      return this.countdownActive;
   }

   public int getCountdownTicks() {
      return this.countdownTicks;
   }

   public boolean isRecording() {
      return this.isRecording;
   }

   public int getTakeCount() {
      return this.takeCount;
   }

   public void setRecordingState(boolean var1) {
      this.isRecording = var1;
      this.notifyListeners();
   }

   public void setTakeCount(int var1) {
      this.takeCount = var1;
      this.notifyListeners();
   }

   public void startRecordingCountdown(int var1) {
      this.countdownActive = true;
      this.countdownTicks = var1;
      this.isRecording = false;
      this.notifyListeners();
   }

   public void broadcastTimelineScrub(String var1, int var2, boolean var3) {
      if (this.timelineSyncEnabled && this.localRole.canScrubTimeline()) {
         JsonObject var4 = new JsonObject();
         var4.addProperty("filmId", var1 == null ? "" : var1);
         var4.addProperty("tick", var2);
         var4.addProperty("isPlaying", var3);
         CoOpPacket var5 = new CoOpPacket("timeline_scrub", var4);
         this.broadcastPacket(var5);
      }
   }

   public void onRemoteTimelineScrub(int var1) {
      if (this.timelineSyncEnabled) {
         this.notifyListeners();
      }
   }

   public void triggerSyncRecording(String var1) {
      if (this.localRole.canTriggerRecording()) {
         this.countdownActive = true;
         this.countdownTicks = 60;
         this.isRecording = false;
         JsonObject var2 = new JsonObject();
         var2.addProperty("filmId", var1 == null ? "" : var1);
         var2.addProperty("countdownTicks", 60);
         var2.addProperty("take", this.takeCount);
         CoOpPacket var3 = new CoOpPacket("rec_countdown", var2);
         this.broadcastPacket(var3);
         this.notifyListeners();
      }
   }

   public void stopSyncRecording(String var1) {
      this.countdownActive = false;
      this.countdownTicks = 0;
      this.isRecording = false;
      this.takeCount++;
      JsonObject var2 = new JsonObject();
      var2.addProperty("filmId", var1 == null ? "" : var1);
      var2.addProperty("take", this.takeCount);
      CoOpPacket var3 = new CoOpPacket("rec_stop", var2);
      this.broadcastPacket(var3);
      this.notifyListeners();
   }

   public void onRemoteTakeStop(int var1) {
      this.countdownActive = false;
      this.countdownTicks = 0;
      this.isRecording = false;
      if (var1 > this.takeCount) {
         this.takeCount = var1;
      } else {
         this.takeCount++;
      }

      this.notifyListeners();
   }

   public void broadcastPose(String var1, String var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (this.poseSyncEnabled && this.localRole.canPoseActors()) {
         JsonObject var9 = new JsonObject();
         var9.addProperty("username", this.localUsername);
         var9.addProperty("actorId", var1 == null ? "" : var1);
         var9.addProperty("bone", var2 == null ? "" : var2);
         var9.addProperty("x", var3);
         var9.addProperty("y", var4);
         var9.addProperty("z", var5);
         var9.addProperty("pitch", var6);
         var9.addProperty("yaw", var7);
         var9.addProperty("roll", var8);
         CoOpPacket var10 = new CoOpPacket("pose_sync", var9);
         if (this.isHosting() && this.server != null) {
            this.server.broadcast(var10);
         } else if (this.isConnectedClient() && this.client != null) {
            this.client.send(var10);
         }
      }
   }

   public void broadcastSkin(String var1, String var2, String var3) {
      JsonObject var4 = new JsonObject();
      var4.addProperty("username", var1 == null ? "" : var1);
      var4.addProperty("skinUrl", var2 == null ? "" : var2);
      var4.addProperty("skinBase64", var3 == null ? "" : var3);
      CoOpPacket var5 = new CoOpPacket("skin_sync", var4);
      if (this.isHosting() && this.server != null) {
         this.server.broadcast(var5);
      } else if (this.isConnectedClient() && this.client != null) {
         this.client.send(var5);
      }
   }

   public void broadcastLipSync(float var1) {
      JsonObject var2 = new JsonObject();
      var2.addProperty("username", this.localUsername);
      var2.addProperty("jaw", var1);
      CoOpPacket var3 = new CoOpPacket("lip_sync", var2);
      if (this.isHosting() && this.server != null) {
         this.server.broadcast(var3);
      } else if (this.isConnectedClient() && this.client != null) {
         this.client.send(var3);
      }
   }

   public void onRemoteTimelineScrub(JsonObject var1) {
      this.notifyListeners();
   }

   public void onRemoteRecordingCountdown(JsonObject var1) {
      this.countdownActive = true;
      this.countdownTicks = var1.has("countdownTicks") ? var1.get("countdownTicks").getAsInt() : 60;
      this.isRecording = false;
      if (var1.has("take")) {
         this.takeCount = var1.get("take").getAsInt();
      }

      this.notifyListeners();
   }

   public void onRemoteRecordingStop(JsonObject var1) {
      this.countdownActive = false;
      this.countdownTicks = 0;
      this.isRecording = false;
      this.takeCount++;
      this.notifyListeners();
   }

   public void onRemotePoseSync(JsonObject var1) {
      this.notifyListeners();
   }

   public void onRemoteSkinSync(JsonObject var1) {
      this.notifyListeners();
   }

   public void onRemoteLipSync(JsonObject var1) {
      String var2 = var1.has("username") ? var1.get("username").getAsString() : "";
      float var3 = var1.has("jaw") ? var1.get("jaw").getAsFloat() : 0.0F;

      for (CrewMember var5 : this.crewMembers) {
         if (var5.getUsername().equalsIgnoreCase(var2)) {
            var5.setLipSyncJaw(var3);
            var5.setMicActive(var3 > 0.05F);
            break;
         }
      }

      this.notifyListeners();
   }

   public void onRemoteInvite(JsonObject var1) {
      String var2 = var1.has("toUser") ? var1.get("toUser").getAsString() : "";
      if (var2.isEmpty() || var2.equalsIgnoreCase(this.localUsername)) {
         String var3 = var1.has("inviteId") ? var1.get("inviteId").getAsString() : "";
         String var4 = var1.has("fromUser") ? var1.get("fromUser").getAsString() : "Director";
         String var5 = var1.has("address") ? var1.get("address").getAsString() : "127.0.0.1";
         int var6 = var1.has("port") ? var1.get("port").getAsInt() : 25585;
         String var7 = var1.has("sessionName") ? var1.get("sessionName").getAsString() : "BBS Studio";
         StudioRole var8 = StudioRole.fromString(var1.has("role") ? var1.get("role").getAsString() : "stunt_actor");
         InviteManager.getInstance().receiveInvite(new InviteNotification(var3, var4, var2, var5, var6, var7, var8));
      }
   }

   public void onRemotePresetShare(JsonObject var1) {
      if (var1 != null) {
         String var2 = var1.has("name") ? var1.get("name").getAsString() : "";
         String var3 = var1.has("data") ? var1.get("data").getAsString() : "";
         if (!var2.isEmpty() && !var3.isEmpty()) {
            BaseType var4 = DataToString.fromString(var3);
            if (var4 != null && var4.isMap()) {
               AnimationPresetManager.savePreset(var2, var4.asMap());
            }
         }
      }
   }

   public void broadcast(CoOpPacket var1) {
      this.broadcastPacket(var1);
   }

   public void broadcastPacket(CoOpPacket var1) {
      if (var1 != null) {
         if (this.isHosting() && this.server != null) {
            this.server.broadcast(var1);
         } else if (this.isConnectedClient() && this.client != null) {
            this.client.send(var1);
         }

         if (WorldPlayerScanner.isConnectedToWorld()) {
            CoOpChatBridge.broadcastToCrew(var1);
         }

         MongoRoomSync.getInstance().broadcastPacket(var1);
      }
   }

   public void tickCountdown() {
      if (this.countdownActive) {
         this.countdownTicks--;
         if (this.countdownTicks <= 0) {
            this.countdownActive = false;
            this.countdownTicks = 0;
            this.isRecording = true;
         }

         this.notifyListeners();
      }
   }

   public static enum SessionState {
      OFFLINE,
      HOSTING,
      CONNECTED;
   }
}
