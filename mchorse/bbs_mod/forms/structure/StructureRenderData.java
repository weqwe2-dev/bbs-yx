package mchorse.bbs_mod.forms.structure;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2512;
import net.minecraft.class_2680;
import net.minecraft.class_7923;

@Environment(EnvType.CLIENT)
public class StructureRenderData {
   public final String id;
   public final class_2382 size;
   private final Map<class_2338, class_2680> blocks;
   private final Map<class_2338, class_2487> blockEntities;
   private StructureLighting lighting;

   private StructureRenderData(String id, class_2382 size, Map<class_2338, class_2680> blocks, Map<class_2338, class_2487> blockEntities) {
      this.id = id;
      this.size = size;
      this.blocks = Collections.unmodifiableMap(blocks);
      this.blockEntities = Collections.unmodifiableMap(blockEntities);
   }

   public static StructureRenderData create(String id, class_2382 size, Map<class_2338, class_2680> blocks, Map<class_2338, class_2487> entities) {
      Map<class_2338, class_2680> blockCopy = new LinkedHashMap<>();
      Map<class_2338, class_2487> entityCopy = new LinkedHashMap<>();
      blocks.forEach((pos, state) -> blockCopy.put(pos.method_10062(), state));
      entities.forEach((pos, nbt) -> entityCopy.put(pos.method_10062(), nbt.method_10553()));
      return new StructureRenderData(id, new class_2382(size.method_10263(), size.method_10264(), size.method_10260()), blockCopy, entityCopy);
   }

   public Map<class_2338, class_2680> getBlocks() {
      return this.blocks;
   }

   public Map<class_2338, class_2487> getBlockEntities() {
      return this.blockEntities;
   }

   public StructureLighting getLighting() {
      if (this.lighting == null) {
         this.lighting = StructureLighting.compute(this);
      }

      return this.lighting;
   }

   public class_2680 getBlockState(class_2338 pos) {
      class_2680 state = this.blocks.get(pos);
      return state == null ? class_2246.field_10124.method_9564() : state;
   }

   public boolean isEmpty() {
      return this.blocks.isEmpty();
   }

   public static StructureRenderData parse(String id, class_2487 root) {
      class_2499 sizeList = root.method_10554("size", 3);
      class_2382 size = new class_2382(sizeList.method_10600(0), sizeList.method_10600(1), sizeList.method_10600(2));
      class_2499 paletteNbt;
      if (root.method_10573("palette", 9)) {
         paletteNbt = root.method_10554("palette", 10);
      } else {
         class_2499 palettes = root.method_10554("palettes", 9);
         paletteNbt = palettes.isEmpty() ? new class_2499() : palettes.method_10603(0);
      }

      class_2680[] palette = new class_2680[paletteNbt.size()];

      for (int i = 0; i < palette.length; i++) {
         palette[i] = class_2512.method_10681(class_7923.field_41175.method_46771(), paletteNbt.method_10602(i));
      }

      Map<class_2338, class_2680> blocks = new LinkedHashMap<>();
      Map<class_2338, class_2487> blockEntities = new LinkedHashMap<>();
      class_2499 blocksNbt = root.method_10554("blocks", 10);

      for (int i = 0; i < blocksNbt.size(); i++) {
         class_2487 block = blocksNbt.method_10602(i);
         int stateIndex = block.method_10550("state");
         if (stateIndex >= 0 && stateIndex < palette.length) {
            class_2680 state = palette[stateIndex];
            if (!state.method_26215() && !state.method_27852(class_2246.field_10369)) {
               class_2499 posList = block.method_10554("pos", 3);
               class_2338 pos = new class_2338(posList.method_10600(0), posList.method_10600(1), posList.method_10600(2));
               blocks.put(pos, state);
               if (block.method_10573("nbt", 10)) {
                  blockEntities.put(pos, block.method_10562("nbt"));
               }
            }
         }
      }

      return new StructureRenderData(id, size, blocks, blockEntities);
   }
}
