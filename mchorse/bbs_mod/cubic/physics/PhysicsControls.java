package mchorse.bbs_mod.cubic.physics;

import mchorse.bbs_mod.cubic.chains.ChainControls;

public class PhysicsControls extends ChainControls<PhysicsControl, PhysicsControls> {
   protected PhysicsControls createControls() {
      return new PhysicsControls();
   }

   protected PhysicsControl createControl() {
      return new PhysicsControl();
   }

   @Override
   protected String getDataKey() {
      return "physics";
   }
}
