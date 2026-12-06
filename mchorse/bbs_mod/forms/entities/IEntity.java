package mchorse.bbs_mod.forms.entities;

import mchorse.bbs_mod.cubic.jem.CemVariables;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.utils.AABB;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_4050;
import net.minecraft.class_8080;

public interface IEntity {
   float FULL_HEALTH = 20.0F;

   void setWorld(class_1937 var1);

   class_1937 getWorld();

   Form getForm();

   void setForm(Form var1);

   class_1799 getEquipmentStack(class_1304 var1);

   void setEquipmentStack(class_1304 var1, class_1799 var2);

   class_1799 getHotbarStack(int var1);

   void setHotbarStack(int var1, class_1799 var2);

   default boolean isMainHandInHotbar() {
      return false;
   }

   int getSelectedSlot();

   boolean isSneaking();

   void setSneaking(boolean var1);

   boolean isSprinting();

   void setSprinting(boolean var1);

   boolean isOnGround();

   void setOnGround(boolean var1);

   boolean isSwimming();

   void setSwimming(boolean var1);

   boolean isRiding();

   void setRiding(boolean var1);

   boolean isFlying();

   void setFlying(boolean var1);

   void swingArm();

   float getHandSwingProgress(float var1);

   int getAge();

   default boolean isStandIn() {
      return false;
   }

   default CemVariables getCemVariables() {
      return null;
   }

   void setAge(int var1);

   float getFallDistance();

   void setFallDistance(float var1);

   int getHurtTimer();

   void setHurtTimer(int var1);

   default int getId() {
      return 0;
   }

   default int getDeathTime() {
      return 0;
   }

   default void setDeathTime(int deathTime) {
   }

   default boolean isRidden() {
      return false;
   }

   default boolean isChild() {
      return false;
   }

   default float getHealth() {
      return 20.0F;
   }

   default float getMaxHealth() {
      return 20.0F;
   }

   default boolean isBurning() {
      return false;
   }

   default boolean isInLava() {
      return false;
   }

   default boolean isClimbing() {
      return false;
   }

   default boolean isCrawling() {
      return false;
   }

   default boolean isSitting() {
      return false;
   }

   default boolean isTamed() {
      return false;
   }

   default boolean isAggressive() {
      return false;
   }

   default boolean isOnShoulder() {
      return false;
   }

   default boolean isRightHanded() {
      return true;
   }

   default boolean isUsingItem() {
      return false;
   }

   default boolean isBlocking() {
      return false;
   }

   default boolean isSwinging() {
      return false;
   }

   default boolean isSwingingOffHand() {
      return false;
   }

   default float getForwardSpeed() {
      return 0.0F;
   }

   default float getSidewaysSpeed() {
      return 0.0F;
   }

   double getX();

   double getPrevX();

   void setPrevX(double var1);

   double getY();

   double getPrevY();

   void setPrevY(double var1);

   double getZ();

   double getPrevZ();

   void setPrevZ(double var1);

   void setPosition(double var1, double var3, double var5);

   double getEyeHeight();

   class_243 getVelocity();

   void setVelocity(float var1, float var2, float var3);

   float getYaw();

   float getPrevYaw();

   void setYaw(float var1);

   void setPrevYaw(float var1);

   float getHeadYaw();

   float getPrevHeadYaw();

   void setHeadYaw(float var1);

   void setPrevHeadYaw(float var1);

   float getPitch();

   float getPrevPitch();

   void setPitch(float var1);

   void setPrevPitch(float var1);

   float getBodyYaw();

   float getPrevBodyYaw();

   float getPrevPrevBodyYaw();

   void setBodyYaw(float var1);

   void setPrevBodyYaw(float var1);

   void setPrevPrevBodyYaw(float var1);

   float[] getExtraVariables();

   float[] getPrevExtraVariables();

   AABB getPickingHitbox();

   void update();

   default void copy(IEntity entity) {
      this.setForm(entity.getForm());

      for (EntityState state : EntityState.values()) {
         state.set(this, state.get(entity));
      }

      this.setFallDistance(entity.getFallDistance());
      this.setHurtTimer(entity.getHurtTimer());
      this.setPrevX(entity.getPrevX());
      this.setPrevY(entity.getPrevY());
      this.setPrevZ(entity.getPrevZ());
      this.setPosition(entity.getX(), entity.getY(), entity.getZ());
      this.setPrevYaw(entity.getPrevYaw());
      this.setPrevHeadYaw(entity.getPrevHeadYaw());
      this.setPrevPitch(entity.getPrevPitch());
      this.setPrevBodyYaw(entity.getPrevBodyYaw());
      this.setPrevPrevBodyYaw(entity.getPrevPrevBodyYaw());
      this.setYaw(entity.getYaw());
      this.setHeadYaw(entity.getHeadYaw());
      this.setPitch(entity.getPitch());
      this.setBodyYaw(entity.getBodyYaw());
      this.setVelocity((float)entity.getVelocity().field_1352, (float)entity.getVelocity().field_1351, (float)entity.getVelocity().field_1350);
      float[] extraVariables = this.getExtraVariables();
      float[] prevExtraVariables = this.getPrevExtraVariables();

      for (int i = 0; i < extraVariables.length; i++) {
         extraVariables[i] = entity.getExtraVariables()[i];
         prevExtraVariables[i] = entity.getPrevExtraVariables()[i];
      }
   }

   class_8080 getLimbAnimator();

   float getLimbPos(float var1);

   float getLimbSpeed(float var1);

   float getLeaningPitch(float var1);

   void setLeaningPitch(float var1);

   boolean isTouchingWater();

   class_4050 getEntityPose();

   int getRoll();

   void setRoll(int var1);

   boolean isFallFlying();

   void setFallFlying(boolean var1);

   class_243 getRotationVec(float var1);

   class_243 lerpVelocity(float var1);

   boolean isUsingRiptide();
}
