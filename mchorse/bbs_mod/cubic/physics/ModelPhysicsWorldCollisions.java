package mchorse.bbs_mod.cubic.physics;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_2338.class_2339;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ModelPhysicsWorldCollisions {
   private static final float EPS = 1.0E-5F;
   private static final int RELAXATIONS = 2;
   private static final int DEPENETRATION_STEPS = 4;
   private static final float SEGMENT_SAMPLE_STEP = 0.5F;

   private ModelPhysicsWorldCollisions() {
   }

   public static void resolve(class_1937 world, Vector3f[] pos, Vector3f[] prev, int from, int to, float radius, float friction) {
      if (world != null && pos != null && prev != null && from >= 0 && to <= pos.length && to <= prev.length && from < to && !(radius <= 0.0F)) {
         List<float[]> boxes = gatherSolidBoxes(world, pos, prev, from, to, radius);
         if (!boxes.isEmpty()) {
            float f = class_3532.method_15363(friction, 0.0F, 1.0F);
            Vector3f normal = new Vector3f();
            Vector3f sample = new Vector3f();

            for (int relax = 0; relax < 2; relax++) {
               boolean applyFriction = relax == 1;

               for (int i = from; i < to; i++) {
                  collideSphere(pos[i], prev[i], radius, f, boxes, normal, applyFriction);
               }

               for (int i = from; i < to - 1; i++) {
                  collideSegment(pos[i], pos[i + 1], radius, boxes, normal, sample);
               }
            }
         }
      }
   }

   private static void collideSphere(Vector3f p, Vector3f prev, float radius, float friction, List<float[]> boxes, Vector3f normal, boolean applyFriction) {
      float pushX = 0.0F;
      float pushY = 0.0F;
      float pushZ = 0.0F;

      for (int step = 0; step < 4; step++) {
         float pen = deepestPenetration(p.x, p.y, p.z, radius, boxes, normal);
         if (pen <= 1.0E-5F) {
            break;
         }

         p.x = p.x + normal.x * pen;
         p.y = p.y + normal.y * pen;
         p.z = p.z + normal.z * pen;
         pushX += normal.x * pen;
         pushY += normal.y * pen;
         pushZ += normal.z * pen;
      }

      if (applyFriction) {
         float pushLenSq = pushX * pushX + pushY * pushY + pushZ * pushZ;
         if (!(pushLenSq <= 9.9999994E-11F)) {
            float inv = 1.0F / (float)Math.sqrt((double)pushLenSq);
            applyFriction(p, prev, pushX * inv, pushY * inv, pushZ * inv, friction);
         }
      }
   }

   private static void collideSegment(Vector3f a, Vector3f b, float radius, List<float[]> boxes, Vector3f normal, Vector3f sample) {
      float dx = b.x - a.x;
      float dy = b.y - a.y;
      float dz = b.z - a.z;
      float len = (float)Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
      int samples = (int)Math.ceil((double)(len / (radius * 0.5F)));
      if (samples > 1) {
         for (int s = 1; s < samples; s++) {
            float t = (float)s / (float)samples;
            sample.set(a.x + dx * t, a.y + dy * t, a.z + dz * t);
            float pen = deepestPenetration(sample.x, sample.y, sample.z, radius, boxes, normal);
            if (!(pen <= 1.0E-5F)) {
               float wa = 1.0F - t;
               float distribute = pen / (wa * wa + t * t);
               a.x = a.x + normal.x * wa * distribute;
               a.y = a.y + normal.y * wa * distribute;
               a.z = a.z + normal.z * wa * distribute;
               b.x = b.x + normal.x * t * distribute;
               b.y = b.y + normal.y * t * distribute;
               b.z = b.z + normal.z * t * distribute;
            }
         }
      }
   }

   private static void applyFriction(Vector3f p, Vector3f prev, float nx, float ny, float nz, float friction) {
      float vx = p.x - prev.x;
      float vy = p.y - prev.y;
      float vz = p.z - prev.z;
      float vn = vx * nx + vy * ny + vz * nz;
      float tangentX = vx - nx * vn;
      float tangentY = vy - ny * vn;
      float tangentZ = vz - nz * vn;
      float normalScale = vn > 0.0F ? vn : 0.0F;
      float tangentScale = 1.0F - friction;
      prev.x = p.x - (nx * normalScale + tangentX * tangentScale);
      prev.y = p.y - (ny * normalScale + tangentY * tangentScale);
      prev.z = p.z - (nz * normalScale + tangentZ * tangentScale);
   }

   private static float deepestPenetration(float px, float py, float pz, float radius, List<float[]> boxes, Vector3f outNormal) {
      float best = 0.0F;
      int i = 0;

      for (int n = boxes.size(); i < n; i++) {
         float[] box = boxes.get(i);
         float cx = clamp(px, box[0], box[3]);
         float cy = clamp(py, box[1], box[4]);
         float cz = clamp(pz, box[2], box[5]);
         float dx = px - cx;
         float dy = py - cy;
         float dz = pz - cz;
         float d2 = dx * dx + dy * dy + dz * dz;
         if (!(d2 > radius * radius)) {
            float pen;
            float nx;
            float ny;
            float nz;
            if (d2 > 9.9999994E-11F) {
               float d = (float)Math.sqrt((double)d2);
               float inv = 1.0F / d;
               nx = dx * inv;
               ny = dy * inv;
               nz = dz * inv;
               pen = radius - d;
            } else {
               float dMinX = px - box[0];
               float dMaxX = box[3] - px;
               float dMinY = py - box[1];
               float dMaxY = box[4] - py;
               float dMinZ = pz - box[2];
               float dMaxZ = box[5] - pz;
               float face = dMinX;
               nx = -1.0F;
               ny = 0.0F;
               nz = 0.0F;
               if (dMaxX < dMinX) {
                  face = dMaxX;
                  nx = 1.0F;
                  ny = 0.0F;
                  nz = 0.0F;
               }

               if (dMinY < face) {
                  face = dMinY;
                  nx = 0.0F;
                  ny = -1.0F;
                  nz = 0.0F;
               }

               if (dMaxY < face) {
                  face = dMaxY;
                  nx = 0.0F;
                  ny = 1.0F;
                  nz = 0.0F;
               }

               if (dMinZ < face) {
                  face = dMinZ;
                  nx = 0.0F;
                  ny = 0.0F;
                  nz = -1.0F;
               }

               if (dMaxZ < face) {
                  face = dMaxZ;
                  nx = 0.0F;
                  ny = 0.0F;
                  nz = 1.0F;
               }

               pen = radius + face;
            }

            if (pen > best) {
               best = pen;
               outNormal.set(nx, ny, nz);
            }
         }
      }

      return best;
   }

   private static List<float[]> gatherSolidBoxes(class_1937 world, Vector3f[] pos, Vector3f[] prev, int from, int to, float radius) {
      float minX = Float.POSITIVE_INFINITY;
      float minY = Float.POSITIVE_INFINITY;
      float minZ = Float.POSITIVE_INFINITY;
      float maxX = Float.NEGATIVE_INFINITY;
      float maxY = Float.NEGATIVE_INFINITY;
      float maxZ = Float.NEGATIVE_INFINITY;

      for (int i = from; i < to; i++) {
         minX = Math.min(minX, Math.min(pos[i].x, prev[i].x));
         minY = Math.min(minY, Math.min(pos[i].y, prev[i].y));
         minZ = Math.min(minZ, Math.min(pos[i].z, prev[i].z));
         maxX = Math.max(maxX, Math.max(pos[i].x, prev[i].x));
         maxY = Math.max(maxY, Math.max(pos[i].y, prev[i].y));
         maxZ = Math.max(maxZ, Math.max(pos[i].z, prev[i].z));
      }

      int bx1 = class_3532.method_15375(minX - radius);
      int by1 = class_3532.method_15375(minY - radius);
      int bz1 = class_3532.method_15375(minZ - radius);
      int bx2 = class_3532.method_15375(maxX + radius);
      int by2 = class_3532.method_15375(maxY + radius);
      int bz2 = class_3532.method_15375(maxZ + radius);
      List<float[]> boxes = new ArrayList<>();
      class_2339 mutable = new class_2339();

      for (int x = bx1; x <= bx2; x++) {
         for (int y = by1; y <= by2; y++) {
            for (int z = bz1; z <= bz2; z++) {
               mutable.method_10103(x, y, z);
               if (world.method_22340(mutable)) {
                  class_2680 state = world.method_8320(mutable);
                  if (state != null) {
                     if (state.method_26234(world, mutable)) {
                        boxes.add(new float[]{(float)x, (float)y, (float)z, (float)x + 1.0F, (float)y + 1.0F, (float)z + 1.0F});
                     } else {
                        class_265 shape = state.method_26194(world, mutable, class_3726.method_16194());
                        if (!shape.method_1110()) {
                           for (class_238 box : shape.method_1090()) {
                              boxes.add(
                                 new float[]{
                                    (float)((double)x + box.field_1323),
                                    (float)((double)y + box.field_1322),
                                    (float)((double)z + box.field_1321),
                                    (float)((double)x + box.field_1320),
                                    (float)((double)y + box.field_1325),
                                    (float)((double)z + box.field_1324)
                                 }
                              );
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return boxes;
   }

   public static boolean hasFullCubeInAabb(class_1937 world, class_2339 mutable, int minBX, int minBY, int minBZ, int maxBX, int maxBY, int maxBZ) {
      if (world == null) {
         return false;
      } else {
         for (int x = minBX; x <= maxBX; x++) {
            for (int y = minBY; y <= maxBY; y++) {
               for (int z = minBZ; z <= maxBZ; z++) {
                  mutable.method_10103(x, y, z);
                  if (world.method_22340(mutable)) {
                     class_2680 block = world.method_8320(mutable);
                     if (block != null) {
                        if (block.method_26234(world, mutable)) {
                           return true;
                        }

                        if (!block.method_26194(world, mutable, class_3726.method_16194()).method_1110()) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   private static float clamp(float value, float min, float max) {
      return value < min ? min : (value > max ? max : value);
   }
}
