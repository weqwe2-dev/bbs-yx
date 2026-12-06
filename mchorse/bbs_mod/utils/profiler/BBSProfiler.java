package mchorse.bbs_mod.utils.profiler;

public class BBSProfiler {
   public static boolean enabled;
   private static final long[] LIVE = new long[BBSProfiler.Section.VALUES.length];
   private static final long[] SNAPSHOT = new long[BBSProfiler.Section.VALUES.length];
   private static final long[] TIMER_LIVE = new long[BBSProfiler.Timer.VALUES.length];
   private static final long[] TIMER_SNAPSHOT = new long[BBSProfiler.Timer.VALUES.length];
   private static final long[] TIMER_START = new long[BBSProfiler.Timer.VALUES.length];

   public static void begin(BBSProfiler.Timer timer) {
      if (enabled) {
         TIMER_START[timer.ordinal()] = System.nanoTime();
      }
   }

   public static void end(BBSProfiler.Timer timer) {
      if (enabled) {
         TIMER_LIVE[timer.ordinal()] += System.nanoTime() - TIMER_START[timer.ordinal()];
      }
   }

   public static double getMs(BBSProfiler.Timer timer) {
      return (double)TIMER_SNAPSHOT[timer.ordinal()] / 1000000.0;
   }

   public static void count(BBSProfiler.Section section) {
      if (enabled) {
         LIVE[section.ordinal()]++;
      }
   }

   public static void count(BBSProfiler.Section section, long n) {
      if (enabled) {
         LIVE[section.ordinal()] += n;
      }
   }

   public static long get(BBSProfiler.Section section) {
      return SNAPSHOT[section.ordinal()];
   }

   public static void frame() {
      System.arraycopy(LIVE, 0, SNAPSHOT, 0, LIVE.length);
      System.arraycopy(TIMER_LIVE, 0, TIMER_SNAPSHOT, 0, TIMER_LIVE.length);

      for (int i = 0; i < LIVE.length; i++) {
         LIVE[i] = 0L;
      }

      for (int i = 0; i < TIMER_LIVE.length; i++) {
         TIMER_LIVE[i] = 0L;
      }
   }

   public static enum Section {
      EVALUATE_CHANNELS,
      CAPTURE_MATRICES,
      COLLECT_MATRICES,
      POSE_COPY,
      FORM_RENDER,
      STENCIL_PASS,
      KEYFRAME_FIND_SEGMENT,
      UI_PREVIEW_RENDERS,
      UI_DRAW_CALLS,
      FRAME_CACHE_HIT,
      FRAME_CACHE_MISS,
      CHANNELS_SKIPPED,
      BOBJ_SKINS,
      BOBJ_SKINS_SKIPPED,
      FRAMEBUFFER_RENDERS;

      public static final BBSProfiler.Section[] VALUES = values();
   }

   public static enum Timer {
      WORLD_FORMS,
      FRAMEBUFFER_FORMS,
      STENCIL_PASS,
      GIZMO,
      PICK_PREVIEW,
      ONION,
      MOTION_PATH,
      UI_TIMELINE,
      UI_PREVIEWS,
      WELDS,
      UI_TOTAL;

      public static final BBSProfiler.Timer[] VALUES = values();
   }
}
