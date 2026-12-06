package mchorse.bbs_mod.blocks.entities;

import mchorse.bbs_mod.blocks.ModelBlockSound;
import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_3532;
import org.joml.Vector3f;

public class ModelBody implements IMapSerializable {
   private static final float SHAPE_LIMIT = 1.0F;
   private static final float MIN_SIZE = 0.01F;
   private ModelBody.HitboxMode hitboxMode = ModelBody.HitboxMode.CUBE;
   private final Vector3f hitboxMin = new Vector3f(0.0F, 0.0F, 0.0F);
   private final Vector3f hitboxMax = new Vector3f(1.0F, 1.0F, 1.0F);
   private boolean solid;
   private boolean cameraCollision;
   private int lightLevel;
   private ModelBlockSound sound = ModelBlockSound.STONE;
   private float hardness;

   public ModelBody.HitboxMode getHitboxMode() {
      return this.hitboxMode;
   }

   public void setHitboxMode(ModelBody.HitboxMode mode) {
      this.hitboxMode = mode == null ? ModelBody.HitboxMode.CUBE : mode;
   }

   public Vector3f getHitboxMin() {
      return this.hitboxMin;
   }

   public Vector3f getHitboxMax() {
      return this.hitboxMax;
   }

   public boolean isSolid() {
      return this.solid;
   }

   public void setSolid(boolean solid) {
      this.solid = solid;
   }

   public boolean isCameraCollision() {
      return this.cameraCollision;
   }

   public void setCameraCollision(boolean cameraCollision) {
      this.cameraCollision = cameraCollision;
   }

   public int getLightLevel() {
      return this.lightLevel;
   }

   public void setLightLevel(int lightLevel) {
      this.lightLevel = class_3532.method_15340(lightLevel, 0, 15);
   }

   public ModelBlockSound getSound() {
      return this.sound;
   }

   public void setSound(ModelBlockSound sound) {
      this.sound = sound == null ? ModelBlockSound.STONE : sound;
   }

   public float getHardness() {
      return this.hardness;
   }

   public void setHardness(float hardness) {
      this.hardness = Math.max(hardness, 0.0F);
   }

   public class_265 buildShape(Form form, Transform transform) {
      if (this.hitboxMode == ModelBody.HitboxMode.FORM && form != null) {
         float halfW = form.hitboxWidth.get() / 2.0F;
         float height = form.hitboxHeight.get();
         Vector3f t = transform.translate;
         Vector3f s = transform.scale;
         return buildBox(
            0.5F + t.x - halfW * Math.abs(s.x),
            t.y,
            0.5F + t.z - halfW * Math.abs(s.z),
            0.5F + t.x + halfW * Math.abs(s.x),
            t.y + height * Math.abs(s.y),
            0.5F + t.z + halfW * Math.abs(s.z)
         );
      } else {
         return this.hitboxMode == ModelBody.HitboxMode.MANUAL
            ? buildBox(this.hitboxMin.x, this.hitboxMin.y, this.hitboxMin.z, this.hitboxMax.x, this.hitboxMax.y, this.hitboxMax.z)
            : class_259.method_1077();
      }
   }

   private static class_265 buildBox(float x1, float y1, float z1, float x2, float y2, float z2) {
      float[] x = orderAndClamp(x1, x2);
      float[] y = orderAndClamp(y1, y2);
      float[] z = orderAndClamp(z1, z2);
      return class_259.method_31943((double)x[0], (double)y[0], (double)z[0], (double)x[1], (double)y[1], (double)z[1]);
   }

   private static float[] orderAndClamp(float a, float b) {
      float min = class_3532.method_15363(Math.min(a, b), -1.0F, 2.0F);
      float max = class_3532.method_15363(Math.max(a, b), -1.0F, 2.0F);
      if (max - min < 0.01F) {
         max = min + 0.01F;
      }

      return new float[]{min, max};
   }

   public void fromData(MapType data) {
      this.hitboxMode = ModelBody.HitboxMode.byId(data.getString("hitbox"));
      this.hitboxMin.set(DataStorageUtils.vector3fFromData(data.getList("min"), new Vector3f(0.0F, 0.0F, 0.0F)));
      this.hitboxMax.set(DataStorageUtils.vector3fFromData(data.getList("max"), new Vector3f(1.0F, 1.0F, 1.0F)));
      this.solid = data.getBool("solid");
      this.cameraCollision = data.getBool("camera");
      this.setLightLevel(data.getInt("light"));
      this.sound = ModelBlockSound.byId(data.getString("sound"));
      this.setHardness(data.getFloat("hardness"));
   }

   @Override
   public void toData(MapType data) {
      data.putString("hitbox", this.hitboxMode.id);
      data.put("min", DataStorageUtils.vector3fToData(this.hitboxMin));
      data.put("max", DataStorageUtils.vector3fToData(this.hitboxMax));
      data.putBool("solid", this.solid);
      data.putBool("camera", this.cameraCollision);
      data.putInt("light", this.lightLevel);
      data.putString("sound", this.sound.id);
      data.putFloat("hardness", this.hardness);
   }

   public static enum HitboxMode {
      CUBE("cube"),
      FORM("form"),
      MANUAL("manual");

      public final String id;

      private HitboxMode(String id) {
         this.id = id;
      }

      public static ModelBody.HitboxMode byId(String id) {
         for (ModelBody.HitboxMode mode : values()) {
            if (mode.id.equals(id)) {
               return mode;
            }
         }

         return CUBE;
      }
   }
}
