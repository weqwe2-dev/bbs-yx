package mchorse.bbs_mod.coop;

public class CrewMember {
   private final String username;
   private final String uuid;
   private StudioRole role;
   private int pingMs;
   private boolean isHost;
   private boolean isMicActive;
   private float lipSyncJaw;
   private String currentActorId;
   private long lastSeenMs;

   public CrewMember(String var1, String var2, StudioRole var3, boolean var4) {
      this.username = var1 != null && !var1.isEmpty() ? var1 : "Player";
      this.uuid = var2 == null ? "" : var2;
      this.role = var3 == null ? StudioRole.STUNT_ACTOR : var3;
      this.isHost = var4;
      this.pingMs = 0;
      this.isMicActive = false;
      this.lipSyncJaw = 0.0F;
      this.currentActorId = "";
      this.lastSeenMs = System.currentTimeMillis();
   }

   public String getUsername() {
      return this.username;
   }

   public String getUuid() {
      return this.uuid;
   }

   public StudioRole getRole() {
      return this.role;
   }

   public void setRole(StudioRole var1) {
      if (var1 != null) {
         this.role = var1;
      }
   }

   public int getPingMs() {
      return this.pingMs;
   }

   public void setPingMs(int var1) {
      this.pingMs = Math.max(0, var1);
   }

   public boolean isHost() {
      return this.isHost;
   }

   public void setHost(boolean var1) {
      this.isHost = var1;
   }

   public boolean isMicActive() {
      return this.isMicActive;
   }

   public void setMicActive(boolean var1) {
      this.isMicActive = var1;
   }

   public float getLipSyncJaw() {
      return this.lipSyncJaw;
   }

   public void setLipSyncJaw(float var1) {
      this.lipSyncJaw = Math.clamp(var1, 0.0F, 1.0F);
   }

   public String getCurrentActorId() {
      return this.currentActorId;
   }

   public void setCurrentActorId(String var1) {
      this.currentActorId = var1 == null ? "" : var1;
   }

   public long getLastSeenMs() {
      return this.lastSeenMs;
   }

   public void touch() {
      this.lastSeenMs = System.currentTimeMillis();
   }
}
