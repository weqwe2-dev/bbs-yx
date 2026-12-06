package mchorse.bbs_mod.particles.components;

import mchorse.bbs_mod.particles.emitter.Particle;
import mchorse.bbs_mod.particles.emitter.ParticleEmitter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_293;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface IComponentParticleRender extends IComponentBase {
   void preRender(ParticleEmitter var1, float var2);

   void render(ParticleEmitter var1, class_293 var2, Particle var3, class_287 var4, Matrix4f var5, int var6, float var7);

   void renderUI(Particle var1, class_287 var2, Matrix4f var3, float var4);

   void postRender(ParticleEmitter var1, float var2);
}
