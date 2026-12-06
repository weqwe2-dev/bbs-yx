package mchorse.bbs_mod.cubic.ik;

import mchorse.bbs_mod.cubic.chains.ChainControls;

public class IKControls extends ChainControls<IKControl, IKControls> {
   protected IKControls createControls() {
      return new IKControls();
   }

   protected IKControl createControl() {
      return new IKControl();
   }

   @Override
   protected String getDataKey() {
      return "ik";
   }
}
