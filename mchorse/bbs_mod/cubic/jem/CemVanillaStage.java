package mchorse.bbs_mod.cubic.jem;

import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.renderers.mob.MobRig;
import mchorse.bbs_mod.forms.renderers.mob.MobRigs;
import mchorse.bbs_mod.forms.renderers.mob.MobStandIn;
import mchorse.bbs_mod.forms.renderers.mob.VanillaPose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_630;
import net.minecraft.class_922;

@Environment(EnvType.CLIENT)
public class CemVanillaStage implements ICemVanillaStage {
   private static final String PLAYER = "player";
   private static final String PLAYER_SLIM = "player_slim";
   private final String entity;
   private final boolean baby;
   private final boolean player;
   private final boolean slim;
   private final CemPartNames names;
   private final MobStandIn standIn = new MobStandIn();
   private final CemVanillaSeed seed = new CemVanillaSeed();
   private class_1297 last;

   public CemVanillaStage(String jem) {
      this.entity = CemNames.entity(jem);
      this.baby = CemNames.baby(jem);
      this.player = this.entity.equals("player") || this.entity.equals("player_slim");
      this.slim = this.entity.equals("player_slim");
      this.names = CemPartNames.of(this.entity);
   }

   private class_1297 entity() {
      class_1297 entity = this.standIn.ensure(this.player ? "player" : this.entity, "", this.slim, this.player);
      if (entity != null && entity != this.last) {
         this.last = entity;
         if (this.baby && entity instanceof class_1308 mob) {
            mob.method_7217(true);
         }
      }

      return entity;
   }

   @Override
   public void tick(IEntity source) {
      if (this.entity() != null) {
         this.standIn.tick(source);
      }
   }

   @Override
   public CemVanillaSeed seed(IEntity source, float transition) {
      class_1297 entity = this.entity();
      class_922 renderer = entity == null ? null : VanillaPose.renderer(entity);
      if (renderer == null) {
         return null;
      } else {
         MobRig rig = MobRigs.of(renderer.method_4038());
         VanillaPose.animate(renderer, (class_1309)entity, transition);

         for (String root : rig.getRootGroupKeys()) {
            this.read(rig, root, 0.0F, 0.0F, 0.0F);
         }

         return this.seed;
      }
   }

   private void read(MobRig rig, String name, float ox, float oy, float oz) {
      class_630 part = rig.part(name);
      if (part != null) {
         float ax = ox + part.field_3657;
         float ay = oy + part.field_3656;
         float az = oz + part.field_3655;
         String optifine = this.names.optifine(name);
         this.fill(this.seed.part(optifine), part, ax, ay, az);
         if (!optifine.equals(name)) {
            this.fill(this.seed.part(name), part, ax, ay, az);
         }

         for (String child : rig.getDirectChildrenKeys(name)) {
            this.read(rig, child, ax, ay, az);
         }
      }
   }

   private void fill(CemVanillaSeed.Part slot, class_630 part, float ax, float ay, float az) {
      slot.tx = part.field_3657;
      slot.ty = part.field_3656;
      slot.tz = part.field_3655;
      slot.ax = ax;
      slot.ay = ay;
      slot.az = az;
      slot.rx = part.field_3654;
      slot.ry = part.field_3675;
      slot.rz = part.field_3674;
      slot.sx = part.field_37938;
      slot.sy = part.field_37939;
      slot.sz = part.field_37940;
      slot.visible = part.field_3665;
   }
}
