package mchorse.bbs_mod.actions;

import com.google.common.collect.MapMaker;
import com.mojang.authlib.GameProfile;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1263;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1496;
import net.minecraft.class_2338;
import net.minecraft.class_2625;
import net.minecraft.class_268;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3445;
import net.minecraft.class_3908;
import net.minecraft.class_8791;
import org.jetbrains.annotations.Nullable;

public class SuperFakePlayer extends class_3222 {
   private static final GameProfile PROFILE = new GameProfile(UUID.fromString("12345678-9ABC-DEF1-2345-6789ABCDEF69"), "[BBS Player]");
   private static final Map<SuperFakePlayer.FakePlayerKey, SuperFakePlayer> FAKE_PLAYER_MAP = new MapMaker().weakValues().makeMap();
   private final Set<class_2338> openLids = new HashSet<>();
   private final Set<class_2338> wantedLids = new HashSet<>();

   public static SuperFakePlayer get(class_3218 world) {
      Objects.requireNonNull(world, "World may not be null.");
      return FAKE_PLAYER_MAP.computeIfAbsent(new SuperFakePlayer.FakePlayerKey(world, PROFILE), key -> new SuperFakePlayer(key.world, key.profile));
   }

   @Nullable
   public static SuperFakePlayer getIfPresent(class_3218 world) {
      return world == null ? null : FAKE_PLAYER_MAP.get(new SuperFakePlayer.FakePlayerKey(world, PROFILE));
   }

   public void wantLidOpen(class_2338 pos) {
      if (ContainerLid.isLidded(this.method_37908(), pos)) {
         this.wantedLids.add(pos.method_10062());
      }
   }

   public void flushLids() {
      for (class_2338 pos : this.wantedLids) {
         if (this.openLids.add(pos)) {
            ContainerLid.setOpen(this.method_37908(), pos, true);
         }
      }

      Iterator<class_2338> it = this.openLids.iterator();

      while (it.hasNext()) {
         class_2338 posx = it.next();
         if (!this.wantedLids.contains(posx)) {
            ContainerLid.setOpen(this.method_37908(), posx, false);
            it.remove();
         }
      }

      this.wantedLids.clear();
   }

   protected SuperFakePlayer(class_3218 world, GameProfile profile) {
      super(world.method_8503(), world, profile, class_8791.method_53821());
      this.field_13987 = new SuperFakePlayerNetworkHandler(this);
   }

   protected int method_5691() {
      return 2;
   }

   public boolean method_9201() {
      return false;
   }

   public boolean method_9200() {
      return false;
   }

   public void method_5773() {
   }

   public void method_14213(class_8791 settings) {
   }

   public void method_7342(class_3445<?> stat, int amount) {
   }

   public void method_7266(class_3445<?> stat) {
   }

   public boolean method_5679(class_1282 damageSource) {
      return true;
   }

   @Nullable
   public class_268 method_5781() {
      return null;
   }

   public void method_18403(class_2338 pos) {
   }

   public boolean method_5873(class_1297 entity, boolean force) {
      return false;
   }

   public void method_7311(class_2625 sign, boolean front) {
   }

   public OptionalInt method_17355(@Nullable class_3908 factory) {
      return OptionalInt.empty();
   }

   public void method_7291(class_1496 horse, class_1263 inventory) {
   }

   private static record FakePlayerKey(class_3218 world, GameProfile profile) {
   }
}
