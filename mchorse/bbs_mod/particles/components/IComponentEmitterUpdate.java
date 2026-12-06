package mchorse.bbs_mod.particles.components;

import mchorse.bbs_mod.particles.emitter.ParticleEmitter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IComponentEmitterUpdate extends IComponentBase {
   void update(ParticleEmitter var1);
}
