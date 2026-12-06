package mchorse.bbs_mod.forms.structure;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1845;
import net.minecraft.class_1863;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_22;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_269;
import net.minecraft.class_2802;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_3610;
import net.minecraft.class_3611;
import net.minecraft.class_5577;
import net.minecraft.class_5712;
import net.minecraft.class_638;
import net.minecraft.class_6756;
import net.minecraft.class_6880;
import net.minecraft.class_7699;
import net.minecraft.class_8921;
import net.minecraft.class_9209;
import net.minecraft.class_5712.class_7397;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class StructureWorld extends class_1937 {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static boolean reportedFailure;
   private final class_638 delegate;
   private final StructureRenderData data;
   private final Map<class_2338, class_2586> blockEntities;

   private StructureWorld(class_638 delegate, StructureRenderData data, Map<class_2338, class_2586> blockEntities) {
      super(delegate.method_28104(), delegate.method_27983(), delegate.method_30349(), delegate.method_40134(), delegate.method_24367(), true, false, 0L, 0);
      this.delegate = delegate;
      this.data = data;
      this.blockEntities = blockEntities;
   }

   @Nullable
   public static class_1937 create(StructureRenderData data, Map<class_2338, class_2586> blockEntities) {
      class_638 world = class_310.method_1551().field_1687;
      if (world == null) {
         return null;
      } else {
         try {
            return new StructureWorld(world, data, blockEntities);
         } catch (Exception var4) {
            if (!reportedFailure) {
               reportedFailure = true;
               LOGGER.warn("Couldn't build a structure-backed world, block entities will see the real world instead", var4);
            }

            return null;
         }
      }
   }

   public class_2680 method_8320(class_2338 pos) {
      return this.data.getBlockState(pos);
   }

   public class_3610 method_8316(class_2338 pos) {
      return this.data.getBlockState(pos).method_26227();
   }

   @Nullable
   public class_2586 method_8321(class_2338 pos) {
      return this.blockEntities.get(pos);
   }

   public class_2802 method_8398() {
      return this.delegate.method_2935();
   }

   public class_6756<class_2248> method_8397() {
      return this.delegate.method_8397();
   }

   public class_6756<class_3611> method_8405() {
      return this.delegate.method_8405();
   }

   public class_8921 method_54719() {
      return this.delegate.method_54719();
   }

   public class_1863 method_8433() {
      return this.delegate.method_8433();
   }

   public class_269 method_8428() {
      return this.delegate.method_8428();
   }

   public class_7699 method_45162() {
      return this.delegate.method_45162();
   }

   public float method_24852(class_2350 direction, boolean shaded) {
      return StructureLighting.getBrightness(direction, shaded);
   }

   public int method_8314(class_1944 type, class_2338 pos) {
      return this.data.getLighting().getLightLevel(type, pos);
   }

   public class_6880<class_1959> method_22387(int biomeX, int biomeY, int biomeZ) {
      return this.delegate.method_22387(biomeX, biomeY, biomeZ);
   }

   public List<? extends class_1657> method_18456() {
      return List.of();
   }

   protected class_5577<class_1297> method_31592() {
      return null;
   }

   @Nullable
   public class_1297 method_8469(int id) {
      return null;
   }

   @Nullable
   public class_22 method_17891(class_9209 id) {
      return null;
   }

   public void method_17890(class_9209 id, class_22 state) {
   }

   public class_9209 method_17889() {
      return new class_9209(0);
   }

   public class_1845 method_59547() {
      return this.delegate.method_59547();
   }

   public void method_8413(class_2338 pos, class_2680 oldState, class_2680 newState, int flags) {
   }

   public void method_8517(int entityId, class_2338 pos, int progress) {
   }

   public void method_8465(
      @Nullable class_1657 except, double x, double y, double z, class_6880<class_3414> sound, class_3419 category, float volume, float pitch, long seed
   ) {
   }

   public void method_8449(
      @Nullable class_1657 except, class_1297 entity, class_6880<class_3414> sound, class_3419 category, float volume, float pitch, long seed
   ) {
   }

   public void method_8444(@Nullable class_1657 player, int eventId, class_2338 pos, int data) {
   }

   public void method_32888(class_6880<class_5712> event, class_243 emitterPos, class_7397 emitter) {
   }

   public String method_31419() {
      return "StructureWorld";
   }
}
