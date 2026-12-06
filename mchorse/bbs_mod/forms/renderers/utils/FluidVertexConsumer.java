package mchorse.bbs_mod.forms.renderers.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class FluidVertexConsumer implements class_4588 {
   private final class_4588 consumer;
   private final Matrix4f position;
   private final Matrix3f normal;
   private final int overlay;
   private final Vector3f temporary = new Vector3f();

   public FluidVertexConsumer(class_4588 consumer, class_4665 entry, int overlay) {
      this.consumer = consumer;
      this.position = entry.method_23761();
      this.normal = entry.method_23762();
      this.overlay = overlay;
   }

   public class_4588 method_22912(float x, float y, float z) {
      this.position.transformPosition(x, y, z, this.temporary);
      this.consumer.method_22912(this.temporary.x, this.temporary.y, this.temporary.z);
      return this;
   }

   public class_4588 method_1336(int red, int green, int blue, int alpha) {
      this.consumer.method_1336(red, green, blue, alpha);
      return this;
   }

   public class_4588 method_22913(float u, float v) {
      this.consumer.method_22913(u, v);
      this.consumer.method_60796(this.overlay & 65535, this.overlay >> 16 & 65535);
      return this;
   }

   public class_4588 method_60796(int u, int v) {
      return this;
   }

   public class_4588 method_22921(int u, int v) {
      this.consumer.method_22921(u, v);
      return this;
   }

   public class_4588 method_22914(float x, float y, float z) {
      this.normal.transform(x, y, z, this.temporary);
      this.consumer.method_22914(this.temporary.x, this.temporary.y, this.temporary.z);
      return this;
   }
}
