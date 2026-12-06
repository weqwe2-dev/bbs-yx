package mchorse.bbs_mod.particles.components;

import mchorse.bbs_mod.particles.emitter.ParticleEmitter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IComponentEmitterInitialize extends IComponentBase {
   void apply(ParticleEmitter var1);
}
