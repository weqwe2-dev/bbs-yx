package mchorse.bbs_mod.coop;

public class CoOpFriend {
   private final String username;
   private String nickname;
   private boolean favorite;
   private long lastSeenMs;
   private String note;

   public CoOpFriend(String var1) {
      this.username = var1 != null && !var1.isEmpty() ? var1 : "Unknown";
      this.nickname = "";
      this.favorite = false;
      this.lastSeenMs = System.currentTimeMillis();
      this.note = "";
   }

   public CoOpFriend(String var1, String var2, boolean var3, long var4, String var6) {
      this.username = var1 != null && !var1.isEmpty() ? var1 : "Unknown";
      this.nickname = var2 == null ? "" : var2;
      this.favorite = var3;
      this.lastSeenMs = var4;
      this.note = var6 == null ? "" : var6;
   }

   public String getUsername() {
      return this.username;
   }

   public String getNickname() {
      return this.nickname;
   }

   public void setNickname(String var1) {
      this.nickname = var1 == null ? "" : var1;
   }

   public boolean isFavorite() {
      return this.favorite;
   }

   public void setFavorite(boolean var1) {
      this.favorite = var1;
   }

   public long getLastSeenMs() {
      return this.lastSeenMs;
   }

   public void setLastSeenMs(long var1) {
      this.lastSeenMs = var1;
   }

   public String getNote() {
      return this.note;
   }

   public void setNote(String var1) {
      this.note = var1 == null ? "" : var1;
   }

   public String getDisplayTitle() {
      return !this.nickname.isEmpty() ? this.nickname + " (" + this.username + ")" : this.username;
   }
}
