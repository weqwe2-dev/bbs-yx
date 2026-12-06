package mchorse.bbs_mod.cubic.animation;

import java.util.List;
import mchorse.bbs_mod.cubic.IModelInstance;
import mchorse.bbs_mod.forms.entities.IEntity;

public interface IAnimator {
   List<String> getActions();

   void setup(IModelInstance var1, ActionsConfig var2, boolean var3);

   void applyActions(IEntity var1, IModelInstance var2, float var3);

   void playAnimation(String var1);

   void update(IEntity var1);
}
