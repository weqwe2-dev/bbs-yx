package mchorse.bbs_mod.coop;

public class InviteNotification {
   private final String id;
   private final String fromUser;
   private final String toUser;
   private final String sessionAddress;
   private final int sessionPort;
   private final String sessionName;
   private final StudioRole role;
   private final long createdMs;
   private final long durationMs;

   public InviteNotification(String var1, String var2, String var3, String var4, int var5, String var6, StudioRole var7) {
      this.id = var1 != null && !var1.isEmpty() ? var1 : String.valueOf(System.currentTimeMillis());
      this.fromUser = var2 == null ? "Director" : var2;
      this.toUser = var3 == null ? "" : var3;
      this.sessionAddress = var4 != null && !var4.isEmpty() ? var4 : "127.0.0.1";
      this.sessionPort = var5 <= 0 ? 25585 : var5;
      this.sessionName = var6 != null && !var6.isEmpty() ? var6 : "BBS Co-Op Studio";
      this.role = var7 == null ? StudioRole.STUNT_ACTOR : var7;
      this.createdMs = System.currentTimeMillis();
      this.durationMs = 15000L;
   }

   public String getId() {
      return this.id;
   }

   public String getFromUser() {
      return this.fromUser;
   }

   public String getToUser() {
      return this.toUser;
   }

   public String getSessionAddress() {
      return this.sessionAddress;
   }

   public int getSessionPort() {
      return this.sessionPort;
   }

   public String getSessionName() {
      return this.sessionName;
   }

   public StudioRole getRole() {
      return this.role;
   }

   public long getCreatedMs() {
      return this.createdMs;
   }

   public float getSlideProgress() {
      long var1 = System.currentTimeMillis() - this.createdMs;
      if (var1 < 300L) {
         return (float)var1 / 300.0F;
      } else {
         long var3 = this.createdMs + this.durationMs - System.currentTimeMillis();
         return var3 < 300L ? Math.max(0.0F, (float)var3 / 300.0F) : 1.0F;
      }
   }

   public boolean isExpired() {
      return System.currentTimeMillis() - this.createdMs > this.durationMs;
   }
}
