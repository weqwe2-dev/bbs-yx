package mchorse.bbs_mod.particles.components.shape;

import mchorse.bbs_mod.particles.emitter.Particle;
import mchorse.bbs_mod.particles.emitter.ParticleEmitter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_238;

@Environment(EnvType.CLIENT)
public class ParticleComponentShapeEntityAABB extends ParticleComponentShapeBase {
   @Override
   public void apply(ParticleEmitter emitter, Particle particle) {
      float centerX = (float)this.offset[0].get();
      float centerY = (float)this.offset[1].get();
      float centerZ = (float)this.offset[2].get();
      float w = 0.0F;
      float h = 0.0F;
      float d = 0.0F;
      if (emitter.target != null) {
         class_238 box = emitter.target.method_5829();
         w = (float)(box.field_1320 - box.field_1323);
         h = (float)(box.field_1325 - box.field_1322);
         d = (float)(box.field_1324 - box.field_1321);
      }

      particle.position.x = (double)(centerX + ((float)Math.random() - 0.5F) * w);
      particle.position.y = (double)(centerY + ((float)Math.random() - 0.5F) * h);
      particle.position.z = (double)(centerZ + ((float)Math.random() - 0.5F) * d);
      if (this.surface) {
         int roll = (int)(Math.random() * 6.0 * 100.0) % 6;
         if (roll == 0) {
            particle.position.x = (double)(centerX + w / 2.0F);
         } else if (roll == 1) {
            particle.position.x = (double)(centerX - w / 2.0F);
         } else if (roll == 2) {
            particle.position.y = (double)(centerY + h / 2.0F);
         } else if (roll == 3) {
            particle.position.y = (double)(centerY - h / 2.0F);
         } else if (roll == 4) {
            particle.position.z = (double)(centerZ + d / 2.0F);
         } else if (roll == 5) {
            particle.position.z = (double)(centerZ - d / 2.0F);
         }
      }

      this.direction.applyDirection(particle, (double)centerX, (double)centerY, (double)centerZ);
   }
}
