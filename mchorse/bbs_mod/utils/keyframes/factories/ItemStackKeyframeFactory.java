package mchorse.bbs_mod.utils.keyframes.factories;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DataResult.Error;
import java.util.Optional;
import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.GameRegistries;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.interps.IInterp;
import net.minecraft.class_1799;
import net.minecraft.class_2520;

public class ItemStackKeyframeFactory implements IKeyframeFactory<class_1799> {
   private static int errorLog;

   public class_1799 fromData(BaseType data) {
      DataResult<Pair<class_1799, class_2520>> decode = class_1799.field_24671.decode(GameRegistries.nbtOps(), DataStorageUtils.toNbt(data));
      Optional<Pair<class_1799, class_2520>> result = decode.result();
      return result.<class_1799>map(Pair::getFirst).orElse(class_1799.field_8037);
   }

   public BaseType toData(class_1799 value) {
      DataResult<class_2520> encoded = class_1799.field_24671.encodeStart(GameRegistries.nbtOps(), value);
      Optional<class_2520> result = encoded.result();
      if (result.isEmpty() && !value.method_7960() && errorLog++ % 200 == 0) {
         System.out.println("[BBS] couldn't write down item stack " + value + ": " + encoded.error().<String>map(Error::message).orElse("unknown error"));
      }

      return result.map(DataStorageUtils::fromNbt).orElse(new MapType());
   }

   public class_1799 createEmpty() {
      return class_1799.field_8037;
   }

   @Override
   public boolean compare(Object a, Object b) {
      if (a instanceof class_1799 itemA && b instanceof class_1799 itemB) {
         return class_1799.method_7973(itemA, itemB);
      }

      return false;
   }

   @Override
   public boolean isStepped() {
      return true;
   }

   public class_1799 copy(class_1799 value) {
      return value.method_7972();
   }

   public class_1799 interpolate(class_1799 preA, class_1799 a, class_1799 b, class_1799 postB, IInterp interpolation, float x) {
      return a;
   }
}
