package mchorse.bbs_mod.forms.entities;

import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.class_4050;

public enum EntityState {
   SNEAKING("sneaking", IEntity::isSneaking, IEntity::setSneaking),
   SPRINTING("sprinting", IEntity::isSprinting, IEntity::setSprinting),
   GROUNDED("grounded", IEntity::isOnGround, IEntity::setOnGround),
   SWIMMING("swimming", IEntity::isSwimming, IEntity::setSwimming),
   RIDING("riding", IEntity::isRiding, IEntity::setRiding),
   FLYING("flying", IEntity::isFlying, IEntity::setFlying),
   GLIDING("gliding", IEntity::isFallFlying, IEntity::setFallFlying);

   public static final int FALL_FLYING_FLAG = 7;
   public final String id;
   private final Predicate<IEntity> getter;
   private final BiConsumer<IEntity, Boolean> setter;

   private EntityState(String id, Predicate<IEntity> getter, BiConsumer<IEntity, Boolean> setter) {
      this.id = id;
      this.getter = getter;
      this.setter = setter;
   }

   public boolean get(IEntity entity) {
      return this.getter.test(entity);
   }

   public void set(IEntity entity, boolean value) {
      this.setter.accept(entity, value);
   }

   public static boolean isOn(double value) {
      return value > 0.0;
   }

   public static class_4050 pose(IEntity entity) {
      return pose(entity.isFallFlying(), entity.isSwimming(), entity.isSneaking());
   }

   public static class_4050 pose(boolean gliding, boolean swimming, boolean sneaking) {
      if (gliding) {
         return class_4050.field_18077;
      } else if (swimming) {
         return class_4050.field_18079;
      } else {
         return sneaking ? class_4050.field_18081 : class_4050.field_18076;
      }
   }
}
