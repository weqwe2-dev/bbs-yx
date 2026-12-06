package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.forms.forms.utils.ParticleSettings;
import mchorse.bbs_mod.utils.interps.IInterp;

public class ParticleSettingsKeyframeFactory implements IKeyframeFactory<ParticleSettings> {
   public ParticleSettings fromData(BaseType data) {
      ParticleSettings settings = new ParticleSettings();
      if (data.isMap()) {
         settings.fromData(data.asMap());
      }

      return settings;
   }

   public BaseType toData(ParticleSettings value) {
      return value.toData();
   }

   public ParticleSettings createEmpty() {
      return new ParticleSettings();
   }

   public ParticleSettings copy(ParticleSettings value) {
      ParticleSettings configs = new ParticleSettings();
      configs.fromData(value.toData());
      return configs;
   }

   public ParticleSettings interpolate(ParticleSettings preA, ParticleSettings a, ParticleSettings b, ParticleSettings postB, IInterp interpolation, float x) {
      return a;
   }
}
