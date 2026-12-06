package mchorse.bbs_mod.cubic.physics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
final class PhysicsForces {
   private static final float EPS = 1.0E-6F;
   private static final float GUST_TIME_SCALE = 0.04F;

   private PhysicsForces() {
   }

   static void computeGravityDirection(ModelPhysicsCache.CompiledChain chain, Quaternionf parentRotation, float gravity, Vector3f out) {
      out.set(0.0F, -1.0F, 0.0F);
      if (chain.relativeGravity() && parentRotation != null) {
         parentRotation.transform(out);
      }

      if (chain.hasGravityRotation()) {
         if (parentRotation != null) {
            Quaternionf inverseParent = new Quaternionf(parentRotation).invert();
            inverseParent.transform(out);
            chain.applyGravityRotation(out);
            parentRotation.transform(out);
         } else {
            chain.applyGravityRotation(out);
         }
      }

      if (out.lengthSquared() < 1.0E-12F) {
         out.set(0.0F, -1.0F, 0.0F);
      }

      out.normalize().mul(gravity);
   }

   static float prepareWind(ModelPhysicsConfig.Wind wind, float base, Vector3f dirOut) {
      if (wind != null && wind.active()) {
         dirOut.set(wind.x(), wind.y(), wind.z());
         if (dirOut.lengthSquared() < 1.0E-12F) {
            return 0.0F;
         } else {
            dirOut.normalize();
            return base * wind.strength();
         }
      } else {
         return 0.0F;
      }
   }

   static void windForceAt(Vector3f dir, float baseMagnitude, ModelPhysicsConfig.Wind wind, float time, Vector3f pos, Vector3f out) {
      float turbulence = wind.turbulence();
      float factor = 1.0F;
      if (turbulence > 0.0F) {
         float scale = wind.turbulenceScale();
         float drift = time * wind.turbulenceSpeed() * 0.04F;
         float n = fbm(pos.x * scale - dir.x * drift, pos.y * scale - dir.y * drift, pos.z * scale - dir.z * drift);
         factor = 1.0F + turbulence * n;
         if (factor < 0.0F) {
            factor = 0.0F;
         }
      }

      out.set(dir).mul(baseMagnitude * factor);
   }

   private static float fbm(float x, float y, float z) {
      return valueNoise(x, y, z) * 0.65F + valueNoise(x * 2.3F + 11.1F, y * 2.3F + 7.7F, z * 2.3F + 3.3F) * 0.35F;
   }

   private static float valueNoise(float x, float y, float z) {
      int xi = floor(x);
      int yi = floor(y);
      int zi = floor(z);
      float xf = fade(x - (float)xi);
      float yf = fade(y - (float)yi);
      float zf = fade(z - (float)zi);
      float x00 = lerp(hash(xi, yi, zi), hash(xi + 1, yi, zi), xf);
      float x10 = lerp(hash(xi, yi + 1, zi), hash(xi + 1, yi + 1, zi), xf);
      float x01 = lerp(hash(xi, yi, zi + 1), hash(xi + 1, yi, zi + 1), xf);
      float x11 = lerp(hash(xi, yi + 1, zi + 1), hash(xi + 1, yi + 1, zi + 1), xf);
      float y0 = lerp(x00, x10, yf);
      float y1 = lerp(x01, x11, yf);
      return lerp(y0, y1, zf);
   }

   private static float hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      h ^= h >>> 16;
      return (float)(h & 65535) / 32767.5F - 1.0F;
   }

   private static float fade(float t) {
      return t * t * t * (t * (t * 6.0F - 15.0F) + 10.0F);
   }

   private static float lerp(float a, float b, float t) {
      return a + (b - a) * t;
   }

   private static int floor(float v) {
      int i = (int)v;
      return v < (float)i ? i - 1 : i;
   }
}
