package mchorse.bbs_mod.cubic.render;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.weld.WeldBinding;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class WeldPatchBuffer {
   private static final float EPS_SQ = 1.0E-12F;
   private final int capacity;
   private final List<WeldPatchBuffer.Patch> patches = new ArrayList<>();
   private int patchCount;
   private final List<WeldPatchBuffer.SeamEdge> seamEdges = new ArrayList<>();
   private int seamEdgeCount;
   private final Vector3f[] sharedA;
   private final Vector3f[] sharedB;
   private final Vector3f sample = new Vector3f();

   public WeldPatchBuffer(int subdivisions) {
      this.capacity = (subdivisions + 1) * (subdivisions + 1);
      this.sharedA = vectors(subdivisions + 1);
      this.sharedB = vectors(subdivisions + 1);
   }

   public WeldPatchBuffer.Patch add(ModelGroup group, int nS, int nT) {
      if (this.patchCount == this.patches.size()) {
         this.patches.add(new WeldPatchBuffer.Patch(this.capacity));
      }

      WeldPatchBuffer.Patch patch = this.patches.get(this.patchCount++);
      patch.group = group;
      patch.nS = nS;
      patch.nT = nT;
      return patch;
   }

   public void addSeamEdge(WeldPatchBuffer.Patch patch, WeldBinding.Layer layer, boolean source, WeldPatchBuffer.Edge edge, int seamA, int seamB) {
      if (this.seamEdgeCount == this.seamEdges.size()) {
         this.seamEdges.add(new WeldPatchBuffer.SeamEdge());
      }

      WeldPatchBuffer.SeamEdge seamEdge = this.seamEdges.get(this.seamEdgeCount++);
      seamEdge.patch = patch;
      seamEdge.layer = layer;
      seamEdge.source = source;
      seamEdge.edge = edge;
      seamEdge.seamA = seamA;
      seamEdge.seamB = seamB;
   }

   public int size() {
      return this.patchCount;
   }

   public WeldPatchBuffer.Patch get(int index) {
      return this.patches.get(index);
   }

   public void clear() {
      this.patchCount = 0;
      this.seamEdgeCount = 0;
   }

   public void resolveSeams() {
      for (int i = 0; i < this.seamEdgeCount; i++) {
         WeldPatchBuffer.SeamEdge target = this.seamEdges.get(i);
         if (!target.source && target.layer.smooth) {
            for (int j = 0; j < this.seamEdgeCount; j++) {
               WeldPatchBuffer.SeamEdge source = this.seamEdges.get(j);
               if (source.source && source.layer == target.layer && target.sameSeam(source)) {
                  this.shareNormals(target, source);
               }
            }
         }
      }
   }

   private void shareNormals(WeldPatchBuffer.SeamEdge a, WeldPatchBuffer.SeamEdge b) {
      boolean reversed = a.seamA != b.seamA;
      int segmentsA = a.segments();
      int segmentsB = b.segments();

      for (int i = 0; i <= segmentsA; i++) {
         float p = (float)i / (float)segmentsA;
         this.average(a.normal(i), this.sampleNormal(b, reversed ? 1.0F - p : p), this.sharedA[i]);
      }

      for (int j = 0; j <= segmentsB; j++) {
         float p = (float)j / (float)segmentsB;
         this.average(b.normal(j), this.sampleNormal(a, reversed ? 1.0F - p : p), this.sharedB[j]);
      }

      for (int i = 0; i <= segmentsA; i++) {
         a.normal(i).set(this.sharedA[i]);
      }

      for (int j = 0; j <= segmentsB; j++) {
         b.normal(j).set(this.sharedB[j]);
      }
   }

   private Vector3f sampleNormal(WeldPatchBuffer.SeamEdge edge, float p) {
      int segments = edge.segments();
      float x = p * (float)segments;
      int j0 = Math.max(0, Math.min(segments, (int)Math.floor((double)x)));
      int j1 = Math.min(segments, j0 + 1);
      return this.sample.set(edge.normal(j0)).lerp(edge.normal(j1), x - (float)j0).normalize();
   }

   private void average(Vector3f own, Vector3f other, Vector3f dest) {
      dest.set(own).add(other);
      if (dest.lengthSquared() < 1.0E-12F) {
         dest.set(own);
      } else {
         dest.normalize();
      }
   }

   private static Vector3f[] vectors(int count) {
      Vector3f[] vectors = new Vector3f[count];

      for (int i = 0; i < count; i++) {
         vectors[i] = new Vector3f();
      }

      return vectors;
   }

   @Environment(EnvType.CLIENT)
   public static enum Edge {
      ROW_0,
      ROW_N,
      COL_0,
      COL_N;
   }

   @Environment(EnvType.CLIENT)
   public static class Patch {
      public ModelGroup group;
      public int nS;
      public int nT;
      public final Vector3f[] pos;
      public final Vector3f[] normal;
      public final float[] u;
      public final float[] v;

      private Patch(int capacity) {
         this.pos = WeldPatchBuffer.vectors(capacity);
         this.normal = WeldPatchBuffer.vectors(capacity);
         this.u = new float[capacity];
         this.v = new float[capacity];
      }

      public int index(int col, int row) {
         return row * (this.nS + 1) + col;
      }

      public int edgePoint(WeldPatchBuffer.Edge edge, int i) {
         switch (edge) {
            case ROW_0:
               return this.index(i, 0);
            case ROW_N:
               return this.index(i, this.nT);
            case COL_0:
               return this.index(0, i);
            default:
               return this.index(this.nS, i);
         }
      }

      public int edgeSegments(WeldPatchBuffer.Edge edge) {
         return edge != WeldPatchBuffer.Edge.ROW_0 && edge != WeldPatchBuffer.Edge.ROW_N ? this.nT : this.nS;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class SeamEdge {
      private WeldPatchBuffer.Patch patch;
      private WeldBinding.Layer layer;
      private boolean source;
      private WeldPatchBuffer.Edge edge;
      private int seamA;
      private int seamB;

      private boolean sameSeam(WeldPatchBuffer.SeamEdge other) {
         return this.seamA == other.seamA && this.seamB == other.seamB || this.seamA == other.seamB && this.seamB == other.seamA;
      }

      private int segments() {
         return this.patch.edgeSegments(this.edge);
      }

      private Vector3f normal(int i) {
         return this.patch.normal[this.patch.edgePoint(this.edge, i)];
      }
   }
}
