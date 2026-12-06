package mchorse.bbs_mod.forms.renderers.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4588;

@Environment(EnvType.CLIENT)
public class MobPickerVertexConsumer implements class_4588 {
   private final class_4588 consumer;

   public MobPickerVertexConsumer(class_4588 consumer) {
      this.consumer = consumer;
   }

   public class_4588 method_22912(float x, float y, float z) {
      return this.consumer.method_22912(x, y, z);
   }

   public class_4588 method_1336(int red, int green, int blue, int alpha) {
      return this.consumer.method_1336(red, green, blue, alpha);
   }

   public class_4588 method_22913(float u, float v) {
      return this.consumer.method_22913(u, v);
   }

   public class_4588 method_60796(int u, int v) {
      return this.consumer.method_60796(u, v);
   }

   public class_4588 method_22921(int u, int v) {
      return this.consumer.method_22921(u, v);
   }

   public class_4588 method_22914(float x, float y, float z) {
      return this.consumer.method_22914(x, y, z);
   }
}
