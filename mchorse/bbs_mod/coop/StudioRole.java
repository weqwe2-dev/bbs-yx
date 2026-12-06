package mchorse.bbs_mod.coop;

public enum StudioRole {
   CO_DIRECTOR("co_director", "Co-Director", -19712, true, true, true),
   ANIMATOR("animator", "Animator", -16718337, false, false, true),
   STUNT_ACTOR("stunt_actor", "Stunt Actor", -16718218, false, false, false),
   REVIEWER("reviewer", "Reviewer", -5011201, false, false, false);

   private final String id;
   private final String title;
   private final int color;
   private final boolean canScrubTimeline;
   private final boolean canTriggerRecording;
   private final boolean canPoseActors;

   private StudioRole(String nullxx, String nullxxx, int nullxxxx, boolean nullxxxxx, boolean nullxxxxxx, boolean nullxxxxxxx) {
      this.id = nullxx;
      this.title = nullxxx;
      this.color = nullxxxx;
      this.canScrubTimeline = nullxxxxx;
      this.canTriggerRecording = nullxxxxxx;
      this.canPoseActors = nullxxxxxxx;
   }

   public String getId() {
      return this.id;
   }

   public String getTitle() {
      return this.title;
   }

   public int getColor() {
      return this.color;
   }

   public boolean canScrubTimeline() {
      return this.canScrubTimeline;
   }

   public boolean canTriggerRecording() {
      return this.canTriggerRecording;
   }

   public boolean canPoseActors() {
      return this.canPoseActors;
   }

   public StudioRole next() {
      StudioRole[] var1 = values();
      int var2 = (this.ordinal() + 1) % var1.length;
      return var1[var2];
   }

   public static StudioRole fromString(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         for (StudioRole var4 : values()) {
            if (var4.id.equalsIgnoreCase(var0) || var4.name().equalsIgnoreCase(var0)) {
               return var4;
            }
         }

         return STUNT_ACTOR;
      } else {
         return STUNT_ACTOR;
      }
   }
}
