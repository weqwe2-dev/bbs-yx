package mchorse.bbs_mod.actions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.entity.ActorEntity;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_1297.class_5529;

public class DamageControl {
   private static final int PRUNE_FLOOR = 256;
   private Map<class_2338, DamageControl.BlockCapture> blocks = new LinkedHashMap<>();
   private List<class_1297> entities = new ArrayList<>();
   private int pruneAt = 256;
   private Set<Object> owners = Collections.newSetFromMap(new IdentityHashMap<>());
   private int manualHolds;
   private class_3218 world;
   public boolean enable;

   public DamageControl(class_3218 world) {
      this.world = world;
      this.enable = BBSSettings.damageControl.get();
   }

   public void acquire(Object owner) {
      if (owner == null) {
         this.manualHolds++;
      } else {
         this.owners.add(owner);
      }
   }

   public boolean release(Object owner) {
      if (owner == null) {
         if (this.manualHolds > 0) {
            this.manualHolds--;
         }
      } else {
         this.owners.remove(owner);
      }

      return this.owners.isEmpty() && this.manualHolds <= 0;
   }

   public void addBlock(class_2338 pos, class_2680 state, class_2487 blockEntity) {
      if (this.enable && !this.blocks.containsKey(pos)) {
         class_2338 key = new class_2338(pos);
         this.blocks.put(key, new DamageControl.BlockCapture(key, state, blockEntity));
      }
   }

   public void forget(class_2338 min, class_2338 max) {
      this.blocks
         .keySet()
         .removeIf(
            pos -> pos.method_10263() >= min.method_10263()
                  && pos.method_10263() <= max.method_10263()
                  && pos.method_10264() >= min.method_10264()
                  && pos.method_10264() <= max.method_10264()
                  && pos.method_10260() >= min.method_10260()
                  && pos.method_10260() <= max.method_10260()
         );
   }

   public void addEntity(class_1297 entity) {
      if (this.enable) {
         if (!(entity instanceof ActorEntity)) {
            if (this.entities.size() >= this.pruneAt) {
               this.entities.removeIf(class_1297::method_31481);
               this.pruneAt = Math.max(256, this.entities.size() * 2);
            }

            this.entities.add(entity);
         }
      }
   }

   public void restore() {
      try {
         for (DamageControl.BlockCapture block : new ArrayList<>(this.blocks.values())) {
            this.restoreBlock(block);
         }

         for (class_1297 entity : new ArrayList<>(this.entities)) {
            try {
               if (!entity.method_31481()) {
                  entity.method_5650(class_5529.field_26999);
               }
            } catch (Exception var7) {
               var7.printStackTrace();
            }
         }
      } finally {
         this.blocks.clear();
         this.entities.clear();
      }
   }

   private void restoreBlock(DamageControl.BlockCapture block) {
      try {
         this.world.method_8652(block.pos, block.lastState, 2);
         if (block.blockEntity != null) {
            class_2586 blockEntity = class_2586.method_11005(block.pos, block.lastState, block.blockEntity, this.world.method_30349());
            if (blockEntity != null) {
               this.world.method_8438(blockEntity);
            }
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   private static class BlockCapture {
      public class_2338 pos;
      public class_2680 lastState;
      public class_2487 blockEntity;

      public BlockCapture(class_2338 pos, class_2680 lastState, class_2487 blockEntity) {
         this.pos = pos;
         this.lastState = lastState;
         this.blockEntity = blockEntity;
      }
   }
}
