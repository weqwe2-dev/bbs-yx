package mchorse.bbs_mod.forms.structure;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_1087;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2464;
import net.minecraft.class_2680;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_296;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_4722;
import net.minecraft.class_5819;
import net.minecraft.class_776;
import net.minecraft.class_777;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_9801.class_4574;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class BakedStructure {
   public static final class_1921 OVERLAY_LAYER = class_1921.method_24293(class_1059.field_5275, false);
   private static int globalGeneration;
   private static final class_2350[] DIRECTIONS = class_2350.values();
   private final List<BakedStructure.BakedLayer> layers = new ArrayList<>();
   private final Set<class_1058> sprites = new HashSet<>();
   private final StructureRenderWorld world;
   private final int generation;

   private BakedStructure(StructureRenderWorld world) {
      this.world = world;
      this.generation = globalGeneration;
   }

   public static void invalidateAll() {
      globalGeneration++;
   }

   public boolean isValidFor(StructureRenderWorld world) {
      return this.world == world && this.generation == globalGeneration;
   }

   public static BakedStructure bake(StructureRenderData data, StructureRenderWorld world) {
      BakedStructure result = new BakedStructure(world);
      class_776 manager = class_310.method_1551().method_1541();
      class_5819 random = class_5819.method_43047();
      class_4587 matrices = new class_4587();
      TransformingVertexConsumer fluidConsumer = new TransformingVertexConsumer(new Matrix4f(), new Matrix3f());

      for (Entry<class_2338, class_2680> e : data.getBlocks().entrySet()) {
         result.collectSprites(manager, world, e.getKey(), e.getValue(), random);
      }

      for (class_1921 layer : class_1921.method_22720()) {
         class_287 builder = beginBuffer(layer.method_23033(), layer.method_23031());

         for (Entry<class_2338, class_2680> e : data.getBlocks().entrySet()) {
            class_2338 pos = e.getKey();
            class_2680 state = e.getValue();
            class_3610 fluid = state.method_26227();
            if (!fluid.method_15769() && class_4696.method_23680(fluid) == layer) {
               fluidConsumer.target(builder, (float)(pos.method_10263() & -16), (float)(pos.method_10264() & -16), (float)(pos.method_10260() & -16));
               manager.method_3352(pos, world, fluidConsumer, state, fluid);
            }

            if (state.method_26217() == class_2464.field_11458 && class_4696.method_23679(state) == layer) {
               matrices.method_22903();
               matrices.method_46416((float)pos.method_10263(), (float)pos.method_10264(), (float)pos.method_10260());
               manager.method_3355(state, pos, world, matrices, builder, true, random);
               matrices.method_22909();
            }
         }

         BakedBuffer baked = endAndNormalize(builder);
         if (baked != null && baked.data() != null) {
            ByteBuffer copy = baked.data();
            int vertexCount = baked.vertexCount();
            if (!isTranslucent(layer)) {
               forceOpaque(copy, vertexCount);
            }

            result.layers.add(new BakedStructure.BakedLayer(layer, copy, vertexCount));
         }
      }

      return result;
   }

   private void collectSprites(class_776 manager, StructureRenderWorld world, class_2338 pos, class_2680 state, class_5819 random) {
      if (state.method_26217() == class_2464.field_11458) {
         class_1087 model = manager.method_3349(state);
         random.method_43052(state.method_26190(pos));

         for (class_2350 direction : DIRECTIONS) {
            for (class_777 quad : model.method_4707(state, direction, random)) {
               this.sprites.add(quad.method_35788());
            }
         }

         for (class_777 quad : model.method_4707(state, null, random)) {
            this.sprites.add(quad.method_35788());
         }
      }

      class_3610 fluid = state.method_26227();
      if (!fluid.method_15769()) {
         FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid.method_15772());
         if (handler != null) {
            for (class_1058 sprite : handler.getFluidSprites(world, pos, fluid)) {
               if (sprite != null) {
                  this.sprites.add(sprite);
               }
            }
         }
      }
   }

   private static void forceOpaque(ByteBuffer copy, int count) {
      for (int i = 0; i < count; i++) {
         copy.put(i * 32 + 15, (byte)-1);
      }
   }

   private static boolean isTranslucent(class_1921 layer) {
      return layer == class_1921.method_23583() || layer == class_1921.method_29997();
   }

   public static boolean usesEntityLayers() {
      return BBSRendering.isIrisShadersEnabled();
   }

   private static class_1921 getEntityLayer(class_1921 blockLayer) {
      return isTranslucent(blockLayer) ? class_4722.method_24076() : class_4722.method_24074();
   }

   public void render(class_4665 entry, CustomVertexConsumerProvider consumers, int contextLight, int tint) {
      SodiumSpriteHook.markActive(this.sprites);
      Matrix4f pose = entry.method_23761();
      Matrix3f normalMatrix = entry.method_23762();
      int contextBlock = contextLight & 65535;
      int contextSky = contextLight >> 16 & 65535;
      boolean shaders = usesEntityLayers();

      for (BakedStructure.BakedLayer baked : this.layers) {
         class_1921 target;
         if (shaders) {
            target = getEntityLayer(baked.layer());
         } else if (isTranslucent(baked.layer())) {
            target = class_4722.method_24076();
         } else {
            target = baked.layer();
         }

         replay(consumers.getBuffer(target), baked, pose, normalMatrix, contextBlock, contextSky, tint);
      }
   }

   public void renderOverlay(class_4665 entry, CustomVertexConsumerProvider consumers, int contextLight, float strength) {
      int alpha = (int)(MathUtils.clamp(strength, 0.0F, 1.0F) * 255.0F);
      if (alpha > 0) {
         SodiumSpriteHook.markActive(this.sprites);
         class_4588 out = consumers.getBuffer(OVERLAY_LAYER);
         Matrix4f pose = entry.method_23761();
         Matrix3f normalMatrix = entry.method_23762();
         int contextBlock = contextLight & 65535;
         int contextSky = contextLight >> 16 & 65535;
         int tint = alpha << 24 | 16777215;

         for (BakedStructure.BakedLayer baked : this.layers) {
            replay(out, baked, pose, normalMatrix, contextBlock, contextSky, tint);
         }
      }
   }

   private static void replay(class_4588 out, BakedStructure.BakedLayer baked, Matrix4f pose, Matrix3f normalMatrix, int contextBlock, int contextSky, int tint) {
      Vector4f position = new Vector4f();
      Vector3f normal = new Vector3f();
      ByteBuffer buf = baked.data();
      int count = baked.vertexCount();
      int tintA = tint >>> 24;
      int tintR = tint >> 16 & 0xFF;
      int tintG = tint >> 8 & 0xFF;
      int tintB = tint & 0xFF;

      for (int i = 0; i < count; i++) {
         int base = i * 32;
         position.set(buf.getFloat(base), buf.getFloat(base + 4), buf.getFloat(base + 8), 1.0F);
         pose.transform(position);
         int r = (buf.get(base + 12) & 255) * tintR / 255;
         int g = (buf.get(base + 13) & 255) * tintG / 255;
         int b = (buf.get(base + 14) & 255) * tintB / 255;
         int a = (buf.get(base + 15) & 255) * tintA / 255;
         float u = buf.getFloat(base + 16);
         float v = buf.getFloat(base + 20);
         int bakedBlock = buf.getInt(base + 24) & 65535;
         normal.set((float)buf.get(base + 28) / 127.0F, (float)buf.get(base + 29) / 127.0F, (float)buf.get(base + 30) / 127.0F);
         normalMatrix.transform(normal);
         emitVertex(
            out,
            position.x,
            position.y,
            position.z,
            r,
            g,
            b,
            a,
            u,
            v,
            class_4608.field_21444,
            Math.max(bakedBlock, contextBlock),
            contextSky,
            normal.x,
            normal.y,
            normal.z
         );
      }
   }

   private static class_287 beginBuffer(class_5596 mode, class_293 format) {
      return class_289.method_1348().method_60827(mode, format);
   }

   private static BakedBuffer endAndNormalize(class_287 builder) {
      class_9801 built = builder.method_60794();
      if (built == null) {
         return null;
      } else {
         class_4574 parameters = built.method_60822();
         int count = parameters.comp_750();
         ByteBuffer copy = normalize(built.method_60818(), parameters.comp_749(), count);
         built.close();
         return new BakedBuffer(copy, count);
      }
   }

   private static ByteBuffer normalize(ByteBuffer source, class_293 format, int count) {
      int stride = format.method_1362();
      int base = source.position();
      ByteBuffer copy = ByteBuffer.allocate(count * 32).order(ByteOrder.nativeOrder());
      if (stride == 32 && class_290.field_1590.equals(format)) {
         copy.put(0, source, base, count * 32);
         return copy;
      } else {
         int posOffset = format.method_60835(class_296.field_52107);
         int colorOffset = format.method_60835(class_296.field_52108);
         int uvOffset = format.method_60835(class_296.field_52109);
         int lightOffset = format.method_60835(class_296.field_52112);
         int normalOffset = format.method_60835(class_296.field_52113);
         if (posOffset >= 0 && colorOffset >= 0 && uvOffset >= 0 && lightOffset >= 0 && normalOffset >= 0) {
            for (int i = 0; i < count; i++) {
               int src = base + i * stride;
               int dst = i * 32;
               copy.put(dst, source, src + posOffset, 12);
               copy.put(dst + 12, source, src + colorOffset, 4);
               copy.put(dst + 16, source, src + uvOffset, 8);
               copy.put(dst + 24, source, src + lightOffset, 4);
               copy.put(dst + 28, source, src + normalOffset, 3);
            }

            return copy;
         } else {
            return null;
         }
      }
   }

   private static void emitVertex(
      class_4588 out,
      float x,
      float y,
      float z,
      int r,
      int g,
      int b,
      int a,
      float u,
      float v,
      int overlay,
      int blockLight,
      int skyLight,
      float nx,
      float ny,
      float nz
   ) {
      out.method_22912(x, y, z).method_1336(r, g, b, a).method_22913(u, v).method_22922(overlay).method_22921(blockLight, skyLight).method_22914(nx, ny, nz);
   }

   @Environment(EnvType.CLIENT)
   private static record BakedLayer(class_1921 layer, ByteBuffer data, int vertexCount) {
   }
}
