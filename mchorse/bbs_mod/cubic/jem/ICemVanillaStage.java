package mchorse.bbs_mod.cubic.jem;

import mchorse.bbs_mod.forms.entities.IEntity;

public interface ICemVanillaStage {
   void tick(IEntity var1);

   CemVanillaSeed seed(IEntity var1, float var2);
}
