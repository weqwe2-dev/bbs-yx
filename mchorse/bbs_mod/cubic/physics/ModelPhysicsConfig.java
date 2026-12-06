package mchorse.bbs_mod.cubic.physics;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record ModelPhysicsConfig(Map<String, ModelPhysicsConfig.Bone> bones, ModelPhysicsConfig.Wind wind) {
   public static final float DEFAULT_WEIGHT = 1.0F;
   public static final float DEFAULT_STIFFNESS = 0.0F;
   public static final float DEFAULT_TURBULENCE = 0.5F;
   public static final float DEFAULT_TURBULENCE_SPEED = 1.0F;
   public static final float DEFAULT_TURBULENCE_SCALE = 1.0F;

   public ModelPhysicsConfig(Map<String, ModelPhysicsConfig.Bone> bones, ModelPhysicsConfig.Wind wind) {
      if (wind == null) {
         wind = ModelPhysicsConfig.Wind.NONE;
      }

      this.bones = bones;
      this.wind = wind;
   }

   @Environment(EnvType.CLIENT)
   public static record Bone(
      String end,
      String targetBone,
      float gravity,
      float damping,
      float stiffness,
      int iterations,
      boolean relativeGravity,
      float relativeGravityRotateX,
      float relativeGravityRotateY,
      float relativeGravityRotateZ,
      boolean collisions,
      float radius,
      float weight
   ) {
      public Bone(
         String end,
         String targetBone,
         float gravity,
         float damping,
         float stiffness,
         int iterations,
         boolean relativeGravity,
         float relativeGravityRotateX,
         float relativeGravityRotateY,
         float relativeGravityRotateZ,
         boolean collisions,
         float radius,
         float weight
      ) {
         targetBone = targetBone == null ? "" : targetBone;
         stiffness = clamp01(stiffness);
         iterations = Math.max(1, iterations);
         radius = Math.max(0.0F, radius);
         weight = clamp01(weight);
         this.end = end;
         this.targetBone = targetBone;
         this.gravity = gravity;
         this.damping = damping;
         this.stiffness = stiffness;
         this.iterations = iterations;
         this.relativeGravity = relativeGravity;
         this.relativeGravityRotateX = relativeGravityRotateX;
         this.relativeGravityRotateY = relativeGravityRotateY;
         this.relativeGravityRotateZ = relativeGravityRotateZ;
         this.collisions = collisions;
         this.radius = radius;
         this.weight = weight;
      }

      public Bone(String end, String targetBone, float gravity, float damping, int iterations, boolean collisions, float radius) {
         this(end, targetBone, gravity, damping, 0.0F, iterations, false, 0.0F, 0.0F, 0.0F, collisions, radius, 1.0F);
      }

      public Bone(
         String end,
         String targetBone,
         float gravity,
         float damping,
         int iterations,
         boolean relativeGravity,
         float relativeGravityRotateX,
         float relativeGravityRotateY,
         float relativeGravityRotateZ,
         boolean collisions,
         float radius
      ) {
         this(
            end,
            targetBone,
            gravity,
            damping,
            0.0F,
            iterations,
            relativeGravity,
            relativeGravityRotateX,
            relativeGravityRotateY,
            relativeGravityRotateZ,
            collisions,
            radius,
            1.0F
         );
      }

      public boolean hasRelativeGravityRotation() {
         return this.relativeGravityRotateX != 0.0F || this.relativeGravityRotateY != 0.0F || this.relativeGravityRotateZ != 0.0F;
      }

      private static float clamp01(float value) {
         return value < 0.0F ? 0.0F : Math.min(value, 1.0F);
      }
   }

   @Environment(EnvType.CLIENT)
   public static record Wind(float strength, float x, float y, float z, float turbulence, float turbulenceSpeed, float turbulenceScale, boolean local) {
      public static final ModelPhysicsConfig.Wind NONE = new ModelPhysicsConfig.Wind(0.0F, 1.0F, 0.0F, 0.0F, 0.5F, 1.0F, 1.0F, false);

      public Wind(float strength, float x, float y, float z, float turbulence, float turbulenceSpeed, float turbulenceScale, boolean local) {
         strength = Math.max(0.0F, strength);
         turbulence = turbulence < 0.0F ? 0.0F : Math.min(turbulence, 1.0F);
         turbulenceSpeed = Math.max(0.0F, turbulenceSpeed);
         turbulenceScale = Math.max(0.0F, turbulenceScale);
         this.strength = strength;
         this.x = x;
         this.y = y;
         this.z = z;
         this.turbulence = turbulence;
         this.turbulenceSpeed = turbulenceSpeed;
         this.turbulenceScale = turbulenceScale;
         this.local = local;
      }

      public boolean active() {
         return this.strength > 0.0F && (this.x != 0.0F || this.y != 0.0F || this.z != 0.0F);
      }

      public boolean isDefault() {
         return this.equals(NONE);
      }
   }
}
