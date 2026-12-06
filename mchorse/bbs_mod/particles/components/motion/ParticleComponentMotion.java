package mchorse.bbs_mod.particles.components.motion;

import mchorse.bbs_mod.particles.components.ParticleComponentBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ParticleComponentMotion extends ParticleComponentBase {
   public boolean drivesPosition = true;
   public boolean drivesRotation = true;
}
