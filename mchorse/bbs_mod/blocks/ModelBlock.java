package mchorse.bbs_mod.blocks;

import java.util.function.BooleanSupplier;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.blocks.entities.ModelBody;
import mchorse.bbs_mod.network.ServerNetwork;
import net.minecraft.class_1264;
import net.minecraft.class_1269;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2371;
import net.minecraft.class_2464;
import net.minecraft.class_2498;
import net.minecraft.class_2586;
import net.minecraft.class_259;
import net.minecraft.class_2591;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2754;
import net.minecraft.class_2758;
import net.minecraft.class_2769;
import net.minecraft.class_3222;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_3726;
import net.minecraft.class_3737;
import net.minecraft.class_3965;
import net.minecraft.class_4538;
import net.minecraft.class_5558;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.minecraft.class_2689.class_2690;
import net.minecraft.class_4970.class_2251;
import org.jetbrains.annotations.Nullable;

public class ModelBlock extends class_2248 implements class_2343, class_3737 {
   public static final class_2758 LIGHT_LEVEL = class_2758.method_11867("light_level", 0, 15);
   public static final class_2754<ModelBlockSound> SOUND = class_2754.method_11850("sound", ModelBlockSound.class);
   public static BooleanSupplier editingCheck = () -> false;

   public static <E extends class_2586, A extends class_2586> class_5558<A> validateTicker(
      class_2591<A> givenType, class_2591<E> expectedType, class_5558<? super E> ticker
   ) {
      return expectedType == givenType ? ticker : null;
   }

   public ModelBlock(class_2251 settings) {
      super(settings);
      this.method_9590(
         (class_2680)((class_2680)((class_2680)this.method_9564().method_11657(class_2741.field_12508, false)).method_11657(LIGHT_LEVEL, 0))
            .method_11657(SOUND, ModelBlockSound.STONE)
      );
   }

   protected void method_9515(class_2690<class_2248, class_2680> builder) {
      builder.method_11667(new class_2769[]{class_2741.field_12508, LIGHT_LEVEL, SOUND});
   }

   public static void mirrorBlockState(class_1937 world, class_2338 pos) {
      class_2586 be = world.method_8321(pos);
      class_2680 state = world.method_8320(pos);
      if (be instanceof ModelBlockEntity model && state.method_26204() instanceof ModelBlock) {
         ModelBody body = model.getProperties().getBody();
         class_2680 updated = (class_2680)((class_2680)state.method_11657(LIGHT_LEVEL, body.getLightLevel())).method_11657(SOUND, body.getSound());
         if (updated != state) {
            world.method_8652(pos, updated, 3);
         }

         return;
      }
   }

   @Nullable
   private static ModelBlockEntity getModelBlockEntity(class_1922 world, class_2338 pos) {
      return world.method_8321(pos) instanceof ModelBlockEntity model ? model : null;
   }

   public class_265 method_9530(class_2680 state, class_1922 world, class_2338 pos, class_3726 context) {
      ModelBlockEntity model = getModelBlockEntity(world, pos);
      class_265 shape = model == null ? class_259.method_1077() : model.getShape();
      return shape != class_259.method_1077() && editingCheck.getAsBoolean() ? class_259.method_1084(shape, class_259.method_1077()) : shape;
   }

   public class_265 method_9549(class_2680 state, class_1922 world, class_2338 pos, class_3726 context) {
      ModelBlockEntity model = getModelBlockEntity(world, pos);
      return model != null && model.getProperties().getBody().isSolid() ? model.getShape() : class_259.method_1073();
   }

   public class_265 method_26159(class_2680 state, class_1922 world, class_2338 pos, class_3726 context) {
      ModelBlockEntity model = getModelBlockEntity(world, pos);
      return model != null && model.getProperties().getBody().isCameraCollision() ? model.getShape() : class_259.method_1073();
   }

   public class_2498 method_9573(class_2680 state) {
      return ((ModelBlockSound)state.method_11654(SOUND)).group;
   }

   public float method_9594(class_2680 state, class_1657 player, class_1922 world, class_2338 pos) {
      ModelBlockEntity model = getModelBlockEntity(world, pos);
      float hardness = model == null ? 0.0F : model.getProperties().getBody().getHardness();
      if (hardness <= 0.0F) {
         return 1.0F;
      } else {
         int divisor = player.method_7305(state) ? 30 : 100;
         return player.method_7351(state) / hardness / (float)divisor;
      }
   }

   public void method_9567(class_1937 world, class_2338 pos, class_2680 state, class_1309 placer, class_1799 itemStack) {
      super.method_9567(world, pos, state, placer, itemStack);
      if (!world.method_8608()) {
         mirrorBlockState(world, pos);
      }
   }

   @Nullable
   public class_2680 method_9605(class_1750 ctx) {
      return (class_2680)this.method_9564()
         .method_11657(class_2741.field_12508, ctx.method_8045().method_8316(ctx.method_8037()).method_39360(class_3612.field_15910));
   }

   public class_1799 method_9574(class_4538 world, class_2338 pos, class_2680 state) {
      if (world.method_8321(pos) instanceof ModelBlockEntity modelBlock) {
         class_1799 stack = new class_1799(this);
         stack.method_57379(class_9334.field_49611, class_9279.method_57456(modelBlock.method_38243(world.method_30349())));
         return stack;
      } else {
         return super.method_9574(world, pos, state);
      }
   }

   public class_2464 method_9604(class_2680 state) {
      return class_2464.field_11455;
   }

   public boolean method_9579(class_2680 state, class_1922 world, class_2338 pos) {
      return true;
   }

   @Nullable
   public <T extends class_2586> class_5558<T> method_31645(class_1937 world, class_2680 state, class_2591<T> type) {
      return world.method_8608()
         ? validateTicker(type, BBSMod.MODEL_BLOCK_ENTITY, (theWorld, blockPos, blockState, blockEntity) -> blockEntity.tick(theWorld, blockPos, blockState))
         : null;
   }

   @Nullable
   public class_2586 method_10123(class_2338 pos, class_2680 state) {
      return new ModelBlockEntity(pos, state);
   }

   public class_1269 method_55766(class_2680 state, class_1937 world, class_2338 pos, class_1657 player, class_3965 hit) {
      if (player instanceof class_3222 serverPlayer) {
         ServerNetwork.sendClickedModelBlock(serverPlayer, pos);
      }

      return class_1269.field_5812;
   }

   public class_3610 method_9545(class_2680 state) {
      return state.method_11654(class_2741.field_12508) ? class_3612.field_15910.method_15729(false) : super.method_9545(state);
   }

   public void method_9556(class_1937 world, class_1657 player, class_2338 pos, class_2680 state, class_2586 be, class_1799 tool) {
      if (!world.field_9236 && !player.method_31549().field_7477 && be instanceof ModelBlockEntity model) {
         class_1799 stack = new class_1799(this);
         stack.method_57379(class_9334.field_49611, class_9279.method_57456(model.method_38243(world.method_30349())));
         class_1264.method_17349(world, pos, class_2371.method_10213(1, stack));
      }

      super.method_9556(world, player, pos, state, be, tool);
   }
}
