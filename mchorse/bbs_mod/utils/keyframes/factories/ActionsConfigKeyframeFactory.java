package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.utils.interps.IInterp;

public class ActionsConfigKeyframeFactory implements IKeyframeFactory<ActionsConfig> {
   public ActionsConfig fromData(BaseType data) {
      ActionsConfig configs = new ActionsConfig();
      if (data.isMap()) {
         configs.fromData(data.asMap());
      }

      return configs;
   }

   public BaseType toData(ActionsConfig value) {
      return value.toData();
   }

   public ActionsConfig createEmpty() {
      return new ActionsConfig();
   }

   public ActionsConfig copy(ActionsConfig value) {
      ActionsConfig configs = new ActionsConfig();
      configs.fromData(value.toData());
      return configs;
   }

   public ActionsConfig interpolate(ActionsConfig preA, ActionsConfig a, ActionsConfig b, ActionsConfig postB, IInterp interpolation, float x) {
      return a;
   }
}
