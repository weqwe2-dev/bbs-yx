package Glaxium.POV.replay;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;

public final class PovReplayData {
   public final RecordedHudData hud;
   public final RecordedHandData hand;
   public final RecordedPovActions actions;

   public PovReplayData(RecordedHudData var1, RecordedHandData var2, RecordedPovActions var3) {
      this.hud = var1;
      this.hand = var2;
      this.actions = var3;
   }

   public static PovReplayData of(ReplayKeyframesPovAccess var0) {
      return new PovReplayData(var0.bbsPov$getHud(), var0.bbsPov$getHand(), var0.bbsPov$getActions());
   }
}
