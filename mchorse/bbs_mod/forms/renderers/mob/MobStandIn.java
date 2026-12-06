package mchorse.bbs_mod.forms.renderers.mob;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import java.util.UUID;
import mchorse.bbs_mod.forms.entities.EntityState;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.mixin.EntityInvoker;
import mchorse.bbs_mod.mixin.LimbAnimatorAccessor;
import mchorse.bbs_mod.utils.PlayerUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_2487;
import net.minecraft.class_2522;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_745;
import net.minecraft.class_7923;

@Environment(EnvType.CLIENT)
public class MobStandIn {
   public static final GameProfile WIDE = new GameProfile(UUID.fromString("b99a2400-28a8-4288-92dc-924beafbf756"), "McHorseYT");
   public static final GameProfile SLIM = new GameProfile(UUID.fromString("5477bd28-e672-4f87-a209-c03cf75f3606"), "osmiq");
   private class_1297 entity;
   private String lastId = "";
   private String lastNbt = "";
   private boolean lastSlim;
   private float prevHandSwing;
   private float prevYawHead;
   private float prevPitch;

   public class_1297 entity() {
      return this.entity;
   }

   public class_1297 ensure(String id, String nbt, boolean slim, boolean player) {
      if (!this.lastId.equals(id) || !this.lastNbt.equals(nbt) || slim != this.lastSlim) {
         this.lastId = id;
         this.lastNbt = nbt;
         this.lastSlim = slim;
         this.entity = null;
      }

      class_638 world = class_310.method_1551().field_1687;
      if (this.entity == null && world != null) {
         class_2487 compound = new class_2487();

         try {
            compound = new class_2522(new StringReader(nbt)).method_10727();
         } catch (Exception var9) {
         }

         class_2960 identifier = class_2960.method_12829(id);
         class_1299<?> type = identifier != null && class_7923.field_41177.method_10250(identifier)
            ? (class_1299)class_7923.field_41177.method_10223(identifier)
            : null;
         this.entity = type == null ? null : type.method_5883(world);
         if (this.entity == null && player) {
            this.entity = new class_745(world, slim ? SLIM : WIDE);
            this.entity.method_5841().method_12778(PlayerUtils.ProtectedAccess.getModelParts(), (byte)127);
         }

         if (this.entity != null) {
            compound.method_10582("id", id);
            this.entity.method_5651(compound);
            this.entity.field_5960 = true;
         }

         return this.entity;
      } else {
         return this.entity;
      }
   }

   public void tick(IEntity source) {
      if (this.entity != null) {
         this.entity.method_5773();
         this.entity.field_6004 = this.prevPitch;
         this.entity.field_5982 = 0.0F;
         if (this.entity instanceof class_1309 livingEntity) {
            livingEntity.field_6259 = this.prevYawHead;
            livingEntity.field_6220 = 0.0F;
            if (livingEntity.field_42108 instanceof LimbAnimatorAccessor a && source.getLimbAnimator() instanceof LimbAnimatorAccessor b) {
               a.setPrevSpeed(b.getPrevSpeed());
               a.setSpeed(b.getSpeed());
               a.setPos(b.getPos());
            }

            float handSwingProgress = source.getHandSwingProgress(0.0F);
            if (handSwingProgress < this.prevHandSwing) {
               this.prevHandSwing = 0.0F;
            }

            if (handSwingProgress > 0.0F && this.prevHandSwing == 0.0F) {
               livingEntity.method_6104(class_1268.field_5808);
            }

            this.prevHandSwing = handSwingProgress;
         }

         this.entity.method_36456(0.0F);
         this.entity.method_5847(source.getHeadYaw() - source.getBodyYaw());
         this.entity.method_36457(source.getPitch());
         this.entity.method_5636(0.0F);
         this.entity.method_23327(source.getX(), source.getY(), source.getZ());
         this.entity.method_24830(source.isOnGround());
         this.entity.method_5660(source.isSneaking());
         this.entity.method_5728(source.isSprinting());
         this.entity.method_5796(source.isSwimming());
         ((EntityInvoker)this.entity).bbs$setFlag(7, source.isFallFlying());
         this.entity.method_18380(EntityState.pose(source));
         if (this.entity instanceof class_1309 living) {
            living.method_5673(class_1304.field_6173, source.getEquipmentStack(class_1304.field_6173));
            living.method_5673(class_1304.field_6171, source.getEquipmentStack(class_1304.field_6171));
            living.method_5673(class_1304.field_6169, source.getEquipmentStack(class_1304.field_6169));
            living.method_5673(class_1304.field_6174, source.getEquipmentStack(class_1304.field_6174));
            living.method_5673(class_1304.field_6172, source.getEquipmentStack(class_1304.field_6172));
            living.method_5673(class_1304.field_6166, source.getEquipmentStack(class_1304.field_6166));
         }

         this.entity.field_6012 = source.getAge();
         this.entity.field_5960 = true;
         this.prevYawHead = source.getHeadYaw() - source.getBodyYaw();
         this.prevPitch = source.getPitch();
      }
   }
}
