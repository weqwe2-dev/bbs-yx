package mchorse.bbs_mod.forms.entities;

import mchorse.bbs_mod.cubic.jem.CemVariables;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.mixin.EntityInvoker;
import mchorse.bbs_mod.mixin.LivingEntityRollAccessor;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.utils.AABB;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1306;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1321;
import net.minecraft.class_1420;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_4019;
import net.minecraft.class_4050;
import net.minecraft.class_8080;

public class MCEntity implements IEntity {
   private class_1297 mcEntity;
   private float prevPrevBodyYaw;
   private class_243 lastVelocity = class_243.field_1353;
   private float[] extraVariables = new float[10];
   private float[] prevExtraVariables = new float[10];
   private CemVariables cemVariables;

   public MCEntity(class_1297 mcEntity) {
      this.mcEntity = mcEntity;
   }

   public class_1297 getMcEntity() {
      return this.mcEntity;
   }

   @Override
   public void setWorld(class_1937 world) {
   }

   @Override
   public class_1937 getWorld() {
      return this.mcEntity.method_37908();
   }

   @Override
   public Form getForm() {
      Morph morph = Morph.getMorph(this.mcEntity);
      return morph == null ? null : morph.getForm();
   }

   @Override
   public void setForm(Form form) {
      Morph morph = Morph.getMorph(this.mcEntity);
      if (morph != null) {
         morph.setForm(form);
      }
   }

   @Override
   public class_1799 getEquipmentStack(class_1304 slot) {
      return this.mcEntity instanceof class_1309 living ? living.method_6118(slot) : class_1799.field_8037;
   }

   @Override
   public void setEquipmentStack(class_1304 slot, class_1799 stack) {
      if (this.mcEntity instanceof class_1309 living && !class_1799.method_7973(living.method_6118(slot), stack)) {
         living.method_5673(slot, stack == null ? class_1799.field_8037 : stack.method_7972());
      }
   }

   @Override
   public class_1799 getHotbarStack(int slot) {
      if (this.mcEntity instanceof class_1657 player) {
         return player.method_31548().method_5438(slot);
      } else {
         return slot == 0 ? this.getEquipmentStack(class_1304.field_6173) : class_1799.field_8037;
      }
   }

   @Override
   public void setHotbarStack(int slot, class_1799 stack) {
      if (stack == null) {
         stack = class_1799.field_8037;
      }

      if (this.mcEntity instanceof class_1657 player) {
         if (!class_1799.method_7973(player.method_31548().method_5438(slot), stack)) {
            player.method_31548().method_5447(slot, stack.method_7972());
         }
      } else if (slot == 0) {
         this.setEquipmentStack(class_1304.field_6173, stack);
      }
   }

   @Override
   public boolean isMainHandInHotbar() {
      return this.mcEntity instanceof class_1657;
   }

   @Override
   public int getSelectedSlot() {
      return this.mcEntity instanceof class_1657 player ? player.method_31548().field_7545 : 0;
   }

   @Override
   public boolean isSneaking() {
      return this.mcEntity.method_5715();
   }

   @Override
   public void setSneaking(boolean sneaking) {
      this.mcEntity.method_5660(sneaking);
   }

   @Override
   public boolean isSprinting() {
      return this.mcEntity.method_5624();
   }

   @Override
   public void setSprinting(boolean sprinting) {
      this.mcEntity.method_5728(sprinting);
   }

   @Override
   public boolean isOnGround() {
      return this.mcEntity.method_24828();
   }

   @Override
   public void setOnGround(boolean ground) {
      this.mcEntity.method_24830(ground);
   }

   @Override
   public boolean isSwimming() {
      return this.mcEntity.method_5681();
   }

   @Override
   public void setSwimming(boolean swimming) {
      this.mcEntity.method_5796(swimming);
   }

   @Override
   public boolean isRiding() {
      return this.mcEntity.method_5765();
   }

   @Override
   public void setRiding(boolean riding) {
   }

   @Override
   public boolean isFlying() {
      if (this.mcEntity instanceof class_1657 player && player.method_31549().field_7479) {
         return true;
      }

      return false;
   }

   @Override
   public void setFlying(boolean flying) {
   }

   @Override
   public void swingArm() {
      if (this.mcEntity instanceof class_1309 living) {
         living.method_6104(class_1268.field_5808);
      }
   }

   @Override
   public float getHandSwingProgress(float tickDelta) {
      return this.mcEntity instanceof class_1309 living ? living.method_6055(tickDelta) : 0.0F;
   }

   @Override
   public CemVariables getCemVariables() {
      if (this.cemVariables == null) {
         this.cemVariables = new CemVariables();
      }

      return this.cemVariables;
   }

   @Override
   public int getAge() {
      return this.mcEntity.field_6012;
   }

   @Override
   public void setAge(int ticks) {
      this.mcEntity.field_6012 = ticks;
   }

   @Override
   public float getFallDistance() {
      return this.mcEntity.field_6017;
   }

   @Override
   public void setFallDistance(float fallDistance) {
      this.mcEntity.field_6017 = fallDistance;
   }

   @Override
   public int getHurtTimer() {
      return this.mcEntity instanceof class_1309 living ? living.field_6235 : 0;
   }

   @Override
   public void setHurtTimer(int hurtTimer) {
      if (this.mcEntity instanceof class_1309 living) {
         living.field_6235 = hurtTimer;
      }
   }

   @Override
   public int getId() {
      return this.mcEntity.method_5628();
   }

   @Override
   public int getDeathTime() {
      return this.mcEntity instanceof class_1309 living ? living.field_6213 : 0;
   }

   @Override
   public boolean isRidden() {
      return this.mcEntity.method_5782();
   }

   @Override
   public boolean isChild() {
      if (this.mcEntity instanceof class_1309 living && living.method_6109()) {
         return true;
      }

      return false;
   }

   @Override
   public float getHealth() {
      return this.mcEntity instanceof class_1309 living ? living.method_6032() : 20.0F;
   }

   @Override
   public float getMaxHealth() {
      float max = this.mcEntity instanceof class_1309 living ? living.method_6063() : 0.0F;
      return max > 0.0F ? max : 20.0F;
   }

   @Override
   public boolean isBurning() {
      return this.mcEntity.method_5809();
   }

   @Override
   public boolean isInLava() {
      return this.mcEntity.method_5771();
   }

   @Override
   public boolean isClimbing() {
      if (this.mcEntity instanceof class_1309 living && living.method_6101()) {
         return true;
      }

      return false;
   }

   @Override
   public boolean isCrawling() {
      return this.mcEntity.method_20448();
   }

   @Override
   public boolean isSitting() {
      if (this.mcEntity instanceof class_1321 tameable) {
         return tameable.method_6172();
      } else if (this.mcEntity instanceof class_4019 fox) {
         return fox.method_18272();
      } else {
         if (this.mcEntity instanceof class_1420 bat && bat.method_6450()) {
            return true;
         }

         return false;
      }
   }

   @Override
   public boolean isTamed() {
      if (this.mcEntity instanceof class_1321 tameable && tameable.method_6181()) {
         return true;
      }

      return false;
   }

   @Override
   public boolean isAggressive() {
      if (this.mcEntity instanceof class_1308 mob && mob.method_6510()) {
         return true;
      }

      return false;
   }

   @Override
   public boolean isRightHanded() {
      if (this.mcEntity instanceof class_1309 living && living.method_6068() != class_1306.field_6183) {
         return false;
      }

      return true;
   }

   @Override
   public boolean isUsingItem() {
      if (this.mcEntity instanceof class_1309 living && living.method_6115()) {
         return true;
      }

      return false;
   }

   @Override
   public boolean isBlocking() {
      if (this.mcEntity instanceof class_1309 living && living.method_6039()) {
         return true;
      }

      return false;
   }

   @Override
   public boolean isSwinging() {
      if (this.mcEntity instanceof class_1309 living && living.field_6252) {
         return true;
      }

      return false;
   }

   @Override
   public boolean isSwingingOffHand() {
      if (this.mcEntity instanceof class_1309 living && living.field_6266 == class_1268.field_5810) {
         return true;
      }

      return false;
   }

   @Override
   public float getForwardSpeed() {
      return this.mcEntity instanceof class_1309 living ? living.field_6250 : 0.0F;
   }

   @Override
   public float getSidewaysSpeed() {
      return this.mcEntity instanceof class_1309 living ? living.field_6212 : 0.0F;
   }

   @Override
   public double getX() {
      return this.mcEntity.method_23317();
   }

   @Override
   public double getPrevX() {
      return this.mcEntity.field_6014;
   }

   @Override
   public void setPrevX(double x) {
      this.mcEntity.field_6014 = x;
   }

   @Override
   public double getY() {
      return this.mcEntity.method_23318();
   }

   @Override
   public double getPrevY() {
      return this.mcEntity.field_6036;
   }

   @Override
   public void setPrevY(double y) {
      this.mcEntity.field_6036 = y;
   }

   @Override
   public double getZ() {
      return this.mcEntity.method_23321();
   }

   @Override
   public double getPrevZ() {
      return this.mcEntity.field_5969;
   }

   @Override
   public void setPrevZ(double z) {
      this.mcEntity.field_5969 = z;
   }

   @Override
   public void setPosition(double x, double y, double z) {
      this.mcEntity.method_5814(x, y, z);
   }

   @Override
   public double getEyeHeight() {
      return (double)this.mcEntity.method_18381(this.mcEntity.method_18376());
   }

   @Override
   public class_243 getVelocity() {
      return this.mcEntity.method_18798();
   }

   @Override
   public void setVelocity(float x, float y, float z) {
      this.mcEntity.method_18800((double)x, (double)y, (double)z);
   }

   @Override
   public float getYaw() {
      return this.mcEntity.method_36454();
   }

   @Override
   public float getPrevYaw() {
      return this.mcEntity.field_5982;
   }

   @Override
   public void setYaw(float yaw) {
      this.mcEntity.method_36456(yaw);
   }

   @Override
   public void setPrevYaw(float prevYaw) {
      this.mcEntity.field_5982 = prevYaw;
   }

   @Override
   public float getHeadYaw() {
      return this.mcEntity instanceof class_1309 living ? living.method_5791() : this.mcEntity.method_36454();
   }

   @Override
   public float getPrevHeadYaw() {
      return this.mcEntity instanceof class_1309 living ? living.field_6259 : this.mcEntity.field_5982;
   }

   @Override
   public void setHeadYaw(float headYaw) {
      this.mcEntity.method_5847(headYaw);
   }

   @Override
   public void setPrevHeadYaw(float prevHeadYaw) {
      if (this.mcEntity instanceof class_1309 living) {
         living.field_6259 = prevHeadYaw;
      }
   }

   @Override
   public float getPitch() {
      return this.mcEntity.method_36455();
   }

   @Override
   public float getPrevPitch() {
      return this.mcEntity.field_6004;
   }

   @Override
   public void setPitch(float pitch) {
      this.mcEntity.method_36457(pitch);
   }

   @Override
   public void setPrevPitch(float prevPitch) {
      this.mcEntity.field_6004 = prevPitch;
   }

   @Override
   public float getBodyYaw() {
      return this.mcEntity instanceof class_1309 living ? living.field_6283 : this.getHeadYaw();
   }

   @Override
   public float getPrevBodyYaw() {
      return this.mcEntity instanceof class_1309 living ? living.field_6220 : this.getPrevHeadYaw();
   }

   @Override
   public float getPrevPrevBodyYaw() {
      return this.prevPrevBodyYaw;
   }

   @Override
   public void setBodyYaw(float bodyYaw) {
      this.mcEntity.method_5636(bodyYaw);
   }

   @Override
   public void setPrevBodyYaw(float prevBodyYaw) {
      if (this.mcEntity instanceof class_1309 living) {
         living.field_6220 = prevBodyYaw;
      }
   }

   @Override
   public void setPrevPrevBodyYaw(float prevPrevBodyYaw) {
      this.prevPrevBodyYaw = prevPrevBodyYaw;
   }

   @Override
   public float[] getExtraVariables() {
      return this.extraVariables;
   }

   @Override
   public float[] getPrevExtraVariables() {
      return this.prevExtraVariables;
   }

   @Override
   public AABB getPickingHitbox() {
      float w = this.mcEntity.method_17681();
      float h = this.mcEntity.method_17682();
      return new AABB(this.getX() - (double)(w / 2.0F), this.getY(), this.getZ() - (double)(w / 2.0F), (double)w, (double)h, (double)w);
   }

   @Override
   public void update() {
      this.lastVelocity = this.mcEntity.method_18798();
      this.prevPrevBodyYaw = this.getPrevBodyYaw();

      for (int i = 0; i < this.extraVariables.length; i++) {
         this.prevExtraVariables[i] = this.extraVariables[i];
      }
   }

   @Override
   public class_8080 getLimbAnimator() {
      return this.mcEntity instanceof class_1309 living ? living.field_42108 : null;
   }

   @Override
   public float getLimbPos(float tickDelta) {
      return this.mcEntity instanceof class_1309 living ? living.field_42108.method_48572(tickDelta) : 0.0F;
   }

   @Override
   public float getLimbSpeed(float tickDelta) {
      return this.mcEntity instanceof class_1309 living ? living.field_42108.method_48570(tickDelta) : 0.0F;
   }

   @Override
   public float getLeaningPitch(float tickDelta) {
      return this.mcEntity instanceof class_1309 living ? living.method_6024(tickDelta) : 0.0F;
   }

   @Override
   public void setLeaningPitch(float leaningPitch) {
   }

   @Override
   public boolean isTouchingWater() {
      return this.mcEntity.method_5799();
   }

   @Override
   public class_4050 getEntityPose() {
      return this.mcEntity.method_18376();
   }

   @Override
   public int getRoll() {
      return 0;
   }

   @Override
   public void setRoll(int roll) {
      if (this.mcEntity instanceof class_1309 living) {
         ((LivingEntityRollAccessor)living).bbs$setRoll(roll);
      }
   }

   @Override
   public boolean isFallFlying() {
      return this.mcEntity instanceof class_1309 living ? living.method_6128() : false;
   }

   @Override
   public void setFallFlying(boolean fallFlying) {
      ((EntityInvoker)this.mcEntity).bbs$setFlag(7, fallFlying);
   }

   @Override
   public class_243 getRotationVec(float transition) {
      return this.mcEntity.method_5828(transition);
   }

   @Override
   public class_243 lerpVelocity(float transition) {
      return this.lastVelocity.method_35590(this.mcEntity.method_18798(), (double)transition);
   }

   @Override
   public boolean isUsingRiptide() {
      return this.mcEntity instanceof class_1309 living ? living.method_6123() : false;
   }
}
