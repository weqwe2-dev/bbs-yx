package mchorse.bbs_mod.particles.components.shape.directions;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.StringType;
import mchorse.bbs_mod.particles.emitter.Particle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3d;

@Environment(EnvType.CLIENT)
public class ShapeDirectionInwards extends ShapeDirection {
   public static final ShapeDirection INWARDS = new ShapeDirectionInwards(-1.0F);
   public static final ShapeDirection OUTWARDS = new ShapeDirectionInwards(1.0F);
   private float factor;

   public ShapeDirectionInwards(float factor) {
      this.factor = factor;
   }

   public static ShapeDirection fromString(String value) {
      return value.equals("inwards") ? INWARDS : OUTWARDS;
   }

   @Override
   public void applyDirection(Particle particle, double x, double y, double z) {
      Vector3d vector = new Vector3d(particle.position);
      vector.sub(new Vector3d(x, y, z));
      if (vector.length() <= 0.0) {
         vector.set(0.0, 0.0, 0.0);
      } else {
         vector.normalize();
         vector.mul((double)this.factor);
      }

      particle.speed.set(vector);
   }

   @Override
   public BaseType toData() {
      return new StringType(this.factor < 0.0F ? "inwards" : "outwards");
   }
}
