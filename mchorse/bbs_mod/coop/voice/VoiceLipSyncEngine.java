package mchorse.bbs_mod.coop.voice;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.DataLine.Info;
import mchorse.bbs_mod.coop.CoOpSession;

public class VoiceLipSyncEngine {
   private static final VoiceLipSyncEngine INSTANCE = new VoiceLipSyncEngine();
   private Thread captureThread;
   private TargetDataLine line;
   private volatile boolean running = false;
   private volatile boolean enabled = false;
   private float sensitivity = 0.35F;
   private float liveLevel = 0.0F;
   private float smoothedJaw = 0.0F;

   private VoiceLipSyncEngine() {
   }

   public static VoiceLipSyncEngine getInstance() {
      return INSTANCE;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
      if (var1 && !this.running) {
         this.start();
      } else if (!var1 && this.running) {
         this.stop();
      }
   }

   public float getSensitivity() {
      return this.sensitivity;
   }

   public void setSensitivity(float var1) {
      this.sensitivity = Math.clamp(var1, 0.05F, 1.0F);
   }

   public float getLiveLevel() {
      return this.liveLevel;
   }

   public float getSmoothedJaw() {
      return this.smoothedJaw;
   }

   public synchronized void start() {
      if (!this.running) {
         try {
            AudioFormat var1 = new AudioFormat(16000.0F, 16, 1, true, false);
            Info var2 = new Info(TargetDataLine.class, var1);
            if (!AudioSystem.isLineSupported(var2)) {
               return;
            }

            this.line = (TargetDataLine)AudioSystem.getLine(var2);
            this.line.open(var1);
            this.line.start();
            this.running = true;
            this.captureThread = new Thread(this::captureLoop, "BBS-CoOp-VoiceLipSync");
            this.captureThread.setDaemon(true);
            this.captureThread.start();
         } catch (Exception var3) {
            this.running = false;
         }
      }
   }

   public synchronized void stop() {
      this.running = false;
      if (this.captureThread != null) {
         this.captureThread.interrupt();
         this.captureThread = null;
      }

      if (this.line != null) {
         try {
            this.line.stop();
            this.line.close();
         } catch (Exception var2) {
         }

         this.line = null;
      }

      this.liveLevel = 0.0F;
      this.smoothedJaw = 0.0F;
   }

   private void captureLoop() {
      byte[] var1 = new byte[1024];
      long var2 = 0L;

      while (this.running && this.line != null && this.line.isOpen()) {
         int var4 = this.line.read(var1, 0, var1.length);
         if (var4 > 0) {
            long var5 = 0L;
            int var7 = var4 / 2;

            for (byte var8 = 0; var8 < var4 - 1; var8 += 2) {
               short var9 = (short)(var1[var8 + 1] << 8 | var1[var8] & 255);
               var5 += (long)var9 * (long)var9;
            }

            double var15 = Math.sqrt((double)var5 / (double)Math.max(1, var7));
            float var10 = (float)(var15 / 32768.0);
            float var11 = Math.clamp(var10 / Math.max(0.01F, this.sensitivity), 0.0F, 1.0F);
            this.liveLevel = var11;
            this.smoothedJaw = this.smoothedJaw + (var11 - this.smoothedJaw) * 0.45F;
            long var12 = System.currentTimeMillis();
            if (var12 - var2 >= 50L) {
               var2 = var12;
               CoOpSession var14 = CoOpSession.getInstance();
               if (!var14.isOffline()) {
                  var14.broadcastLipSync(this.smoothedJaw);
               }
            }
         }
      }
   }
}
