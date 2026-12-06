package mchorse.bbs_mod.cubic.jem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.math.IExpression;
import mchorse.bbs_mod.math.Variable;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import org.joml.Vector3f;

public class CemAnimation {
   private static final float Y_OFFSET = 24.0F;
   private static final int SPAWN_SETTLED = 100;
   private static final int WARM_UP_TICKS = 40;
   private static final int WARM_UP_STEP = 2;
   private static final int TOP = 0;
   private static final int SUB1 = 1;
   private static final int SUBN = 2;
   public final CemParser parser;
   public String jem = "";
   private final List<CemAnimation.Statement> statements = new ArrayList<>();
   private final List<CemAnimation.Binding> bindings = new ArrayList<>();
   private final Map<ModelGroup, CemAnimation.Binding> byGroup = new HashMap<>();
   private List<ModelGroup> roots = Collections.emptyList();
   private final List<Variable> entityVariables = new ArrayList<>();
   private final Set<ModelGroup> parts = new HashSet<>();
   private final Set<ModelGroup> parentRelative = new HashSet<>();
   private final Set<ModelGroup> shells = new HashSet<>();

   public CemAnimation() {
      this.parser = new CemParser();
      this.parser.setValue("health", 20.0);
      this.parser.setValue("max_health", 20.0);
   }

   public void markPart(ModelGroup group) {
      this.parts.add(group);
   }

   public void markParentRelative(ModelGroup group) {
      this.parentRelative.add(group);
   }

   public void markShell(ModelGroup group) {
      this.shells.add(group);
   }

   public boolean isEmpty() {
      return this.statements.isEmpty();
   }

   public boolean mentions(String bone) {
      String prefix = bone + ".";

      for (CemAnimation.Statement statement : this.statements) {
         if (statement.target.getName().startsWith(prefix)) {
            return true;
         }
      }

      return false;
   }

   public void addStatement(String target, String expression) {
      this.statements.add(new CemAnimation.Statement(this.parser.getOrCreateVariable(target), this.parser.parseExpression(expression)));
   }

   public void setup(Model model) {
      this.bindings.clear();
      this.byGroup.clear();
      this.roots = model.topGroups;

      for (ModelGroup group : model.getAllGroups()) {
         CemAnimation.Binding binding = new CemAnimation.Binding(group, this.kind(group));
         this.bindings.add(binding);
         this.byGroup.put(group, binding);
      }

      this.entityVariables.clear();

      for (Variable variable : this.parser.variables.values()) {
         if (isEntityVariable(variable.getName())) {
            this.entityVariables.add(variable);
         }
      }

      this.entityVariables.sort(Comparator.comparing(Variable::getName));
   }

   private static boolean isEntityVariable(String name) {
      return name.startsWith("var.") || name.startsWith("varb.");
   }

   private int kind(ModelGroup group) {
      if (this.parts.contains(group)) {
         return this.parentRelative.contains(group) ? 2 : 0;
      } else {
         return this.parts.contains(group.parent) ? 1 : 2;
      }
   }

   public CemState createState() {
      return new CemState(new CemVariables());
   }

   public void apply(CemState state, IEntity target, float transition) {
      this.apply(state, target, transition, target == null, null);
   }

   public void apply(CemState state, IEntity target, float transition, boolean inGui, CemStatus status) {
      this.apply(state, target, transition, inGui, status, null);
   }

   public void apply(CemState state, IEntity target, float transition, boolean inGui, CemStatus status, CemVanillaSeed seed) {
      if (!this.statements.isEmpty()) {
         double frameTime = state.advance(target == null ? Double.NaN : (double)((float)target.getAge() + transition));
         state.load(this.entityVariables);
         if (!state.warmed) {
            state.warmed = true;
            if (target != null && target.isStandIn()) {
               for (int ticksAgo = 40; ticksAgo > 0; ticksAgo -= 2) {
                  this.evaluate(state, target, transition, inGui, status, seed, 0.1, -ticksAgo);
               }
            }
         }

         this.evaluate(state, target, transition, inGui, status, seed, frameTime, 0);
         state.store(this.entityVariables);
      }
   }

   private void evaluate(CemState state, IEntity target, float transition, boolean inGui, CemStatus status, CemVanillaSeed seed, double frameTime, int ticksAgo) {
      this.parser.setValue("frame_time", frameTime);
      this.parser.setValue("frame_counter", (double)(state.frameCounter + ticksAgo));
      this.parser.setValue("is_in_gui", inGui ? 1.0 : 0.0);
      if (target != null) {
         this.setParameters(target, transition, status, ticksAgo);
      }

      for (CemAnimation.Binding binding : this.bindings) {
         binding.reset(seed);
      }

      for (CemAnimation.Statement statement : this.statements) {
         statement.target.set(statement.expression.get().doubleValue());
      }

      for (CemAnimation.Binding binding : this.bindings) {
         binding.writeback();
      }

      for (ModelGroup root : this.roots) {
         this.show(root, true);
      }
   }

   private void show(ModelGroup group, boolean parentShown) {
      CemAnimation.Binding binding = this.byGroup.get(group);
      boolean shown = parentShown && (binding == null || binding.visible.doubleValue() != 0.0);
      group.visible = shown && (binding == null || binding.visibleBoxes.doubleValue() != 0.0);

      for (ModelGroup child : group.children) {
         this.show(child, shown);
      }
   }

   private void setParameters(IEntity target, float transition, CemStatus status, int ticksAgo) {
      float headYaw = Lerps.lerp(target.getPrevHeadYaw(), target.getHeadYaw(), transition);
      float bodyYaw = Lerps.lerp(target.getPrevBodyYaw(), target.getBodyYaw(), transition);
      float pitch = Lerps.lerp(target.getPrevPitch(), target.getPitch(), transition);
      float yaw = Lerps.lerp(target.getPrevYaw(), target.getYaw(), transition);
      double age = (double)((float)target.getAge() + transition + (float)ticksAgo + (float)(target.isStandIn() ? 100 : 0));
      boolean child = target.isChild() || CemNames.baby(this.jem);
      this.parser.setValue("limb_swing", (double)(target.getLimbPos(transition) * (child ? 3.0F : 1.0F)));
      this.parser.setValue("limb_speed", (double)target.getLimbSpeed(transition));
      this.parser.setValue("age", age);
      this.parser.setValue("time", age);
      this.parser.setValue("head_yaw", (double)(headYaw - bodyYaw));
      this.parser.setValue("head_pitch", (double)pitch);
      this.parser.setValue("swing_progress", (double)target.getHandSwingProgress(transition));
      double x = Lerps.lerp(target.getPrevX(), target.getX(), (double)transition);
      double y = Lerps.lerp(target.getPrevY(), target.getY(), (double)transition);
      double z = Lerps.lerp(target.getPrevZ(), target.getZ(), (double)transition);
      this.parser.setValue("pos_x", x);
      this.parser.setValue("pos_y", y);
      this.parser.setValue("pos_z", z);
      this.parser.setValue("rot_x", Math.toRadians((double)pitch));
      this.parser.setValue("rot_y", Math.toRadians((double)yaw));
      int hurtTime = target.getHurtTimer();
      int deathTime = target.getDeathTime();
      this.parser.setValue("id", (double)target.getId());
      this.parser.setValue("hurt_time", (double)hurtTime);
      this.parser.setValue("is_hurt", hurtTime > 0 ? 1.0 : 0.0);
      this.parser.setValue("death_time", (double)deathTime);
      this.parser.setValue("is_alive", deathTime == 0 ? 1.0 : 0.0);
      this.parser.setValue("is_sneaking", target.isSneaking() ? 1.0 : 0.0);
      this.parser.setValue("is_sprinting", target.isSprinting() ? 1.0 : 0.0);
      this.parser.setValue("is_on_ground", target.isOnGround() ? 1.0 : 0.0);
      this.parser.setValue("is_in_water", target.isTouchingWater() ? 1.0 : 0.0);
      this.parser.setValue("is_swimming", target.isSwimming() ? 1.0 : 0.0);
      this.parser.setValue("is_gliding", target.isFallFlying() ? 1.0 : 0.0);
      this.parser.setValue("is_riding", target.isRiding() ? 1.0 : 0.0);
      this.parser.setValue("is_ridden", target.isRidden() ? 1.0 : 0.0);
      this.parser.setValue("is_child", child ? 1.0 : 0.0);
      this.parser.setValue("health", (double)(target.getHealth() * (status == null ? 1.0F : status.health)));
      this.parser.setValue("max_health", (double)target.getMaxHealth());
      this.parser.setValue("is_burning", (double)flag(target.isBurning(), status != null && status.burning));
      this.parser.setValue("is_in_lava", (double)flag(target.isInLava(), status != null && status.inLava));
      this.parser.setValue("is_climbing", (double)flag(target.isClimbing(), status != null && status.climbing));
      this.parser.setValue("is_crawling", (double)flag(target.isCrawling(), status != null && status.crawling));
      this.parser.setValue("is_sitting", (double)flag(target.isSitting(), status != null && status.sitting));
      this.parser.setValue("is_tamed", (double)flag(target.isTamed(), status != null && status.tamed));
      this.parser.setValue("is_aggressive", (double)flag(target.isAggressive(), status != null && status.aggressive));
      this.parser.setValue("is_on_shoulder", (double)flag(target.isOnShoulder(), status != null && status.onShoulder));
      this.setHands(target);
      this.parser.setValue("rule_index", 0.0);
      class_1937 world = target.getWorld();
      class_1657 player = world == null ? null : world.method_18459(x, y, z, -1.0, false);
      if (player != null) {
         class_243 position = player.method_30950(transition);
         this.parser.setValue("player_pos_x", position.field_1352);
         this.parser.setValue("player_pos_y", position.field_1351);
         this.parser.setValue("player_pos_z", position.field_1350);
         this.parser.setValue("player_rot_x", Math.toRadians((double)player.method_5695(transition)));
         this.parser.setValue("player_rot_y", Math.toRadians((double)player.method_5705(transition)));
      } else {
         this.parser.setValue("player_pos_x", x);
         this.parser.setValue("player_pos_y", y);
         this.parser.setValue("player_pos_z", z);
         this.parser.setValue("player_rot_x", Math.toRadians((double)pitch));
         this.parser.setValue("player_rot_y", Math.toRadians((double)yaw));
      }
   }

   private void setHands(IEntity target) {
      boolean right = target.isRightHanded();
      boolean swingingMain = target.isSwinging() && !target.isSwingingOffHand();
      boolean swingingOff = target.isSwinging() && target.isSwingingOffHand();
      this.parser.setValue("is_right_handed", right ? 1.0 : 0.0);
      this.parser.setValue("is_using_item", target.isUsingItem() ? 1.0 : 0.0);
      this.parser.setValue("is_blocking", target.isBlocking() ? 1.0 : 0.0);
      this.parser.setValue("is_swinging_right_arm", (double)arm(right, swingingMain, swingingOff));
      this.parser.setValue("is_swinging_left_arm", (double)arm(!right, swingingMain, swingingOff));
      boolean main = held(target, class_1304.field_6173);
      boolean off = held(target, class_1304.field_6171);
      this.parser.setValue("is_holding_item_right", (double)arm(right, main, off));
      this.parser.setValue("is_holding_item_left", (double)arm(!right, main, off));
      this.parser.setValue("move_forward", (double)target.getForwardSpeed());
      this.parser.setValue("move_strafing", (double)target.getSidewaysSpeed());
   }

   private static int arm(boolean isMainArm, boolean mainHand, boolean offHand) {
      return (isMainArm ? !mainHand : !offHand) ? 0 : 1;
   }

   private static boolean held(IEntity target, class_1304 slot) {
      class_1799 stack = target.getEquipmentStack(slot);
      return stack != null && !stack.method_7960();
   }

   private static int flag(boolean entity, boolean form) {
      return !entity && !form ? 0 : 1;
   }

   private class Binding {
      private final ModelGroup group;
      private final int kind;
      private final boolean empty;
      private final Variable tx;
      private final Variable ty;
      private final Variable tz;
      private final Variable rx;
      private final Variable ry;
      private final Variable rz;
      private final Variable sx;
      private final Variable sy;
      private final Variable sz;
      private final Variable visible;
      private final Variable visibleBoxes;

      public Binding(ModelGroup group, int kind) {
         this.group = group;
         this.kind = kind;
         this.empty = CemAnimation.this.shells.contains(group);
         CemParser p = CemAnimation.this.parser;
         String id = group.id;
         this.tx = p.getOrCreateVariable(id + ".tx");
         this.ty = p.getOrCreateVariable(id + ".ty");
         this.tz = p.getOrCreateVariable(id + ".tz");
         this.rx = p.getOrCreateVariable(id + ".rx");
         this.ry = p.getOrCreateVariable(id + ".ry");
         this.rz = p.getOrCreateVariable(id + ".rz");
         this.sx = p.getOrCreateVariable(id + ".sx");
         this.sy = p.getOrCreateVariable(id + ".sy");
         this.sz = p.getOrCreateVariable(id + ".sz");
         this.visible = p.getOrCreateVariable(id + ".visible");
         this.visibleBoxes = p.getOrCreateVariable(id + ".visible_boxes");
      }

      public void reset(CemVanillaSeed seed) {
         CemVanillaSeed.Part part = seed == null ? null : seed.get(this.group.id);
         if (part != null) {
            this.seed(part);
         } else {
            Transform current = this.group.current;
            this.resetPosition();
            this.rx.set(-Math.toRadians((double)current.rotate.x));
            this.ry.set(-Math.toRadians((double)current.rotate.y));
            this.rz.set(Math.toRadians((double)current.rotate.z));
            this.sx.set((double)current.scale.x);
            this.sy.set((double)current.scale.y);
            this.sz.set((double)current.scale.z);
            this.visible.set(1.0);
            this.visibleBoxes.set(1.0);
         }
      }

      private void seed(CemVanillaSeed.Part part) {
         boolean local = this.kind == 2;
         this.tx.set(local ? (double)part.tx : (double)part.ax);
         this.ty.set(local ? (double)part.ty : (double)part.ay);
         this.tz.set(local ? (double)part.tz : (double)part.az);
         this.rx.set((double)part.rx);
         this.ry.set((double)part.ry);
         this.rz.set((double)part.rz);
         this.sx.set((double)part.sx);
         this.sy.set((double)part.sy);
         this.sz.set((double)part.sz);
         this.visible.set(part.visible ? 1.0 : 0.0);
         this.visibleBoxes.set(1.0);
      }

      private void resetPosition() {
         Vector3f translate = this.group.current.translate;
         Vector3f pivot = this.group.initial.translate;
         float x = 2.0F * pivot.x - translate.x;
         switch (this.kind) {
            case 1:
               this.tx.set((double)(-x));
               this.ty.set((double)(-translate.y));
               this.tz.set((double)translate.z);
               break;
            case 2:
               Vector3f parent = this.group.parent.initial.translate;
               this.tx.set((double)(parent.x - x));
               this.ty.set((double)(parent.y - translate.y));
               this.tz.set((double)(translate.z - parent.z));
               break;
            default:
               this.tx.set((double)(-x));
               this.ty.set((double)(24.0F - translate.y));
               this.tz.set((double)translate.z);
         }
      }

      public void writeback() {
         Transform current = this.group.current;
         Vector3f pivot = this.group.initial.translate;
         float x;
         float y;
         float z;
         switch (this.kind) {
            case 1:
               x = this.safe(-this.tx.doubleValue());
               y = this.safe(-this.ty.doubleValue());
               z = this.safe(this.tz.doubleValue());
               break;
            case 2:
               Vector3f parent = this.group.parent.initial.translate;
               x = this.safe((double)parent.x - this.tx.doubleValue());
               y = this.safe((double)parent.y - this.ty.doubleValue());
               z = this.safe((double)parent.z + this.tz.doubleValue());
               break;
            default:
               x = this.safe(-this.tx.doubleValue());
               y = this.safe(24.0 - this.ty.doubleValue());
               z = this.safe(this.tz.doubleValue());
         }

         current.translate.set(2.0F * pivot.x - x, y, z);
         current.rotate
            .set(
               this.safe(-Math.toDegrees(this.rx.doubleValue())),
               this.safe(-Math.toDegrees(this.ry.doubleValue())),
               this.safe(Math.toDegrees(this.rz.doubleValue()))
            );
         current.scale.set(this.safeScale(this.sx.doubleValue()), this.safeScale(this.sy.doubleValue()), this.safeScale(this.sz.doubleValue()));
      }

      private float safe(double value) {
         return Double.isFinite(value) ? (float)value : 0.0F;
      }

      private float safeScale(double value) {
         return Double.isFinite(value) ? (float)value : 1.0F;
      }
   }

   private static record Statement(Variable target, IExpression expression) {
   }
}
