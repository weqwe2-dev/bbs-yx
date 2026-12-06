package mchorse.bbs_mod.cubic.jem;

import java.util.List;
import mchorse.bbs_mod.math.Variable;

public class CemState {
   static final double MAX_TICK_CATCHUP = 4.0;
   static final double MAX_FRAME_TIME = 0.5;
   private static final int FRAME_COUNTER_PERIOD = 27720;
   private final CemVariables variables;
   double lastFrameStamp = Double.NaN;
   long lastNanos;
   int frameCounter;
   boolean warmed;

   public CemState(CemVariables variables) {
      this.variables = variables;
   }

   double advance(double stamp) {
      if (Double.isNaN(stamp)) {
         long now = System.nanoTime();
         double frameTime = this.lastNanos == 0L ? 0.0 : Math.min(0.5, (double)(now - this.lastNanos) / 1.0E9);
         this.lastNanos = now;
         this.frameCounter = (this.frameCounter + 1) % 27720;
         return frameTime;
      } else {
         double frameTime = 0.0;
         if (!Double.isNaN(this.lastFrameStamp)) {
            double delta = stamp - this.lastFrameStamp;
            if (delta <= 0.0 && delta > -1.0) {
               return 0.0;
            }

            if (!(delta < 0.0) && !(delta > 4.0)) {
               frameTime = Math.min(0.5, delta / 20.0);
            } else {
               this.reseed();
            }
         }

         this.lastFrameStamp = stamp;
         this.frameCounter = (this.frameCounter + 1) % 27720;
         return frameTime;
      }
   }

   void reseed() {
      this.variables.clear();
      this.frameCounter = 0;
      this.warmed = false;
   }

   void load(List<Variable> variables) {
      this.variables.load(variables);
   }

   void store(List<Variable> variables) {
      this.variables.store(variables);
   }
}
