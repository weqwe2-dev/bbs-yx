package mchorse.bbs_mod.cubic.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Predicate;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelCube;
import mchorse.bbs_mod.cubic.data.model.ModelData;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.data.model.ModelMesh;
import mchorse.bbs_mod.cubic.data.model.ModelQuad;
import mchorse.bbs_mod.cubic.data.model.ModelVertex;
import mchorse.bbs_mod.cubic.weld.WeldBinding;
import mchorse.bbs_mod.obj.shapes.ShapeKeys;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_4587;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class CubicCubeRenderer implements ICubicRenderer {
   private static final Vector3f v1 = new Vector3f();
   private static final Vector3f v2 = new Vector3f();
   private static final Vector3f v3 = new Vector3f();
   private static final Vector3f n1 = new Vector3f();
   private static final Vector3f n2 = new Vector3f();
   private static final Vector3f n3 = new Vector3f();
   private static final Vector2f u1 = new Vector2f();
   private static final Vector2f u2 = new Vector2f();
   private static final Vector2f u3 = new Vector2f();
   private static Matrix4f modelM = new Matrix4f();
   private static Matrix3f normalM = new Matrix3f();
   protected float r = 1.0F;
   protected float g = 1.0F;
   protected float b = 1.0F;
   protected float a = 1.0F;
   protected int light;
   protected int overlay;
   protected StencilMap stencilMap;
   protected Predicate<String> materialVisibility = material -> true;
   protected boolean cpuOverlayActive;
   protected Vector3f normal = new Vector3f();
   protected Vector4f vertex = new Vector4f();
   private ModelVertex modelVertex = new ModelVertex();
   private ShapeKeys shapeKeys;
   protected List<WeldBinding> welds;
   private final List<WeldBinding.Layer> targetLayers = new ArrayList<>();
   private final List<WeldBinding.Layer> sourceLayers = new ArrayList<>();
   private boolean captureOnly;
   private static final int WELD_SUBDIVISIONS = 8;
   private static final float WELD_PLANE_EPS = 1.0E-4F;
   private final Vector3f[] rigidPos = new Vector3f[]{new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
   private final Vector3f[] cornerNormal = new Vector3f[]{new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
   private final float[] cornerU = new float[4];
   private final float[] cornerV = new float[4];
   private final Vector3f seamPosition = new Vector3f();
   private final WeldPatchBuffer patches = new WeldPatchBuffer(8);
   private final Vector3f gridTangentS = new Vector3f();
   private final Vector3f gridTangentT = new Vector3f();
   private final Vector3f quadNormal = new Vector3f();
   private static final float GRID_NORMAL_EPS_SQ = 1.0E-12F;
   private final List<CubicCubeRenderer.WeldSnap> snapPool = new ArrayList<>();
   private int snapCount;

   public static void moveToPivot(class_4587 stack, Vector3f pivot) {
      stack.method_46416(pivot.x / 16.0F, pivot.y / 16.0F, pivot.z / 16.0F);
   }

   public static void rotate(class_4587 stack, Vector3f rotation) {
      if (rotation.x != 0.0F || rotation.y != 0.0F || rotation.z != 0.0F) {
         Matrix4f matrix4f = new Matrix4f();
         Matrix3f matrix3f = new Matrix3f();
         modelM.identity();
         matrix4f.identity().rotateZ(MathUtils.toRad(rotation.z));
         modelM.mul(matrix4f);
         matrix4f.identity().rotateY(MathUtils.toRad(rotation.y));
         modelM.mul(matrix4f);
         matrix4f.identity().rotateX(MathUtils.toRad(rotation.x));
         modelM.mul(matrix4f);
         normalM.identity();
         matrix3f.identity().rotateZ(MathUtils.toRad(rotation.z));
         normalM.mul(matrix3f);
         matrix3f.identity().rotateY(MathUtils.toRad(rotation.y));
         normalM.mul(matrix3f);
         matrix3f.identity().rotateX(MathUtils.toRad(rotation.x));
         normalM.mul(matrix3f);
         stack.method_23760().method_23761().mul(modelM);
         stack.method_23760().method_23762().mul(normalM);
      }
   }

   public static void moveBackFromPivot(class_4587 stack, Vector3f pivot) {
      stack.method_46416(-pivot.x / 16.0F, -pivot.y / 16.0F, -pivot.z / 16.0F);
   }

   public CubicCubeRenderer(int light, int overlay, StencilMap stencilMap, ShapeKeys shapeKeys) {
      this.light = light;
      this.overlay = overlay;
      this.stencilMap = stencilMap;
      this.shapeKeys = shapeKeys;
   }

   public void setCpuOverlayActive(boolean active) {
      this.cpuOverlayActive = active;
   }

   public void setMaterialVisibility(Predicate<String> visibility) {
      this.materialVisibility = visibility;
   }

   public void setColor(float r, float g, float b, float a) {
      this.r = r;
      this.g = g;
      this.b = b;
      this.a = a;
   }

   public void setWelds(List<WeldBinding> welds) {
      this.welds = welds;
   }

   public void setCaptureOnly(boolean captureOnly) {
      this.captureOnly = captureOnly;
   }

   @Override
   public boolean renderGroup(class_287 builder, class_4587 stack, ModelGroup group, Model model) {
      for (ModelCube cube : group.cubes) {
         this.renderCube(builder, stack, group, cube);
      }

      for (ModelMesh mesh : group.meshes) {
         this.renderMesh(builder, stack, model, group, mesh);
      }

      return false;
   }

   protected void renderCube(class_287 builder, class_4587 stack, ModelGroup group, ModelCube cube) {
      if (this.captureOnly) {
         this.captureCube(stack, cube);
      } else if (this.materialVisibility.test(cube.material)) {
         stack.method_22903();
         moveToPivot(stack, cube.pivot);
         rotate(stack, cube.rotate);
         moveBackFromPivot(stack, cube.pivot);
         this.pickWelds(cube);
         this.collectSnaps();
         boolean subdivide = this.snapCount > 0;

         for (ModelQuad quad : cube.quads) {
            int count = quad.vertices.size();
            if (count == 3 || count == 4) {
               if (subdivide && this.nearSeam(quad)) {
                  this.renderQuadSubdivided(stack, group, quad);
               } else {
                  this.writeVertex(builder, stack, group, quad.vertices.get(0));
                  this.writeVertex(builder, stack, group, quad.vertices.get(1));
                  this.writeVertex(builder, stack, group, quad.vertices.get(2));
                  if (count == 4) {
                     this.writeVertex(builder, stack, group, quad.vertices.get(0));
                     this.writeVertex(builder, stack, group, quad.vertices.get(2));
                     this.writeVertex(builder, stack, group, quad.vertices.get(3));
                  }
               }
            }
         }

         stack.method_22909();
      }
   }

   private void collectSnaps() {
      this.snapCount = 0;

      for (WeldBinding.Layer layer : this.targetLayers) {
         if (layer.seamReady) {
            this.addSnap(layer, false, layer.targetFaceNormal, layer.targetWeldPlane, layer.falloff * layer.targetAxisExtent);
         }
      }

      for (WeldBinding.Layer layerx : this.sourceLayers) {
         if (layerx.seamReady) {
            this.addSnap(layerx, true, layerx.sourceFaceNormal, layerx.sourceWeldPlane, layerx.falloff * layerx.sourceAxisExtent);
         }
      }
   }

   private void addSnap(WeldBinding.Layer layer, boolean source, Vector3f faceNormal, float weldPlane, float band) {
      if (this.snapCount == this.snapPool.size()) {
         this.snapPool.add(new CubicCubeRenderer.WeldSnap());
      }

      CubicCubeRenderer.WeldSnap snap = this.snapPool.get(this.snapCount++);
      snap.layer = layer;
      snap.source = source;
      snap.faceNormal = faceNormal;
      snap.weldPlane = weldPlane;
      snap.band = band;
   }

   private boolean nearSeam(ModelQuad quad) {
      for (ModelVertex vertex : quad.vertices) {
         for (int i = 0; i < this.snapCount; i++) {
            CubicCubeRenderer.WeldSnap snap = this.snapPool.get(i);
            if (Math.abs(vertex.vertex.dot(snap.faceNormal) - snap.weldPlane) <= snap.band + 1.0E-4F) {
               return true;
            }
         }
      }

      return false;
   }

   protected void renderMesh(class_287 builder, class_4587 stack, Model model, ModelGroup group, ModelMesh mesh) {
      if (!this.captureOnly) {
         if (this.materialVisibility.test(mesh.material)) {
            this.targetLayers.clear();
            this.sourceLayers.clear();
            this.snapCount = 0;
            stack.method_22903();
            moveToPivot(stack, mesh.origin);
            rotate(stack, mesh.rotate);
            moveBackFromPivot(stack, mesh.origin);
            ModelData baseData = mesh.baseData;
            int i = 0;

            for (int c = baseData.vertices.size() / 3; i < c; i++) {
               v1.set((Vector3fc)baseData.vertices.get(i * 3));
               v2.set((Vector3fc)baseData.vertices.get(i * 3 + 1));
               v3.set((Vector3fc)baseData.vertices.get(i * 3 + 2));
               n1.set((Vector3fc)baseData.normals.get(i * 3));
               n2.set((Vector3fc)baseData.normals.get(i * 3 + 1));
               n3.set((Vector3fc)baseData.normals.get(i * 3 + 2));
               u1.set((Vector2fc)baseData.uvs.get(i * 3));
               u2.set((Vector2fc)baseData.uvs.get(i * 3 + 1));
               u3.set((Vector2fc)baseData.uvs.get(i * 3 + 2));

               for (Entry<String, Float> entry : this.shapeKeys.shapeKeys.entrySet()) {
                  ModelData data = mesh.data.get(entry.getKey());
                  float value = entry.getValue();
                  if (data != null) {
                     this.relativeShift(v1, baseData.vertices.get(i * 3), data.vertices.get(i * 3), value);
                     this.relativeShift(v2, baseData.vertices.get(i * 3 + 1), data.vertices.get(i * 3 + 1), value);
                     this.relativeShift(v3, baseData.vertices.get(i * 3 + 2), data.vertices.get(i * 3 + 2), value);
                     this.relativeShift(n1, baseData.normals.get(i * 3), data.normals.get(i * 3), value);
                     this.relativeShift(n2, baseData.normals.get(i * 3 + 1), data.normals.get(i * 3 + 1), value);
                     this.relativeShift(n3, baseData.normals.get(i * 3 + 2), data.normals.get(i * 3 + 2), value);
                     this.relativeShift(u1, baseData.uvs.get(i * 3), data.uvs.get(i * 3), value);
                     this.relativeShift(u2, baseData.uvs.get(i * 3 + 1), data.uvs.get(i * 3 + 1), value);
                     this.relativeShift(u3, baseData.uvs.get(i * 3 + 2), data.uvs.get(i * 3 + 2), value);
                  }
               }

               this.normal.set(n1.x, n1.y, n1.z);
               stack.method_23760().method_23762().transform(this.normal);
               this.modelVertex.set(v1, u1, model);
               this.writeVertex(builder, stack, group, this.modelVertex, this.normal);
               this.normal.set(n2.x, n2.y, n2.z);
               stack.method_23760().method_23762().transform(this.normal);
               this.modelVertex.set(v2, u2, model);
               this.writeVertex(builder, stack, group, this.modelVertex, this.normal);
               this.normal.set(n3.x, n3.y, n3.z);
               stack.method_23760().method_23762().transform(this.normal);
               this.modelVertex.set(v3, u3, model);
               this.writeVertex(builder, stack, group, this.modelVertex, this.normal);
            }

            stack.method_22909();
         }
      }
   }

   private void relativeShift(Vector3f temp, Vector3f initial, Vector3f current, float x) {
      temp.x = temp.x + Lerps.lerp(initial.x, current.x, x) - initial.x;
      temp.y = temp.y + Lerps.lerp(initial.y, current.y, x) - initial.y;
      temp.z = temp.z + Lerps.lerp(initial.z, current.z, x) - initial.z;
   }

   private void relativeShift(Vector2f temp, Vector2f initial, Vector2f current, float x) {
      temp.x = temp.x + Lerps.lerp(initial.x, current.x, x) - initial.x;
      temp.y = temp.y + Lerps.lerp(initial.y, current.y, x) - initial.y;
   }

   private void pickWelds(ModelCube cube) {
      this.targetLayers.clear();
      this.sourceLayers.clear();
      if (this.welds != null) {
         for (WeldBinding weld : this.welds) {
            for (WeldBinding.Layer layer : weld.layers) {
               if (layer.targetCube == cube) {
                  this.targetLayers.add(layer);
               }

               if (layer.sourceCube == cube) {
                  this.sourceLayers.add(layer);
               }
            }
         }
      }
   }

   protected void writeVertex(class_287 builder, class_4587 stack, ModelGroup group, ModelVertex vertex) {
      this.normal.set(vertex.normal.x, vertex.normal.y, vertex.normal.z);
      stack.method_23760().method_23762().transform(this.normal);
      this.writeVertex(builder, stack, group, vertex, this.normal);
   }

   protected void writeVertex(class_287 builder, class_4587 stack, ModelGroup group, ModelVertex vertex, Vector3f normal) {
      this.vertex.set(vertex.vertex.x, vertex.vertex.y, vertex.vertex.z, 1.0F);
      stack.method_23760().method_23761().transform(this.vertex);
      this.snapWeldCorner(vertex.vertex);
      this.emit(builder, group, this.vertex.x, this.vertex.y, this.vertex.z, vertex.uv.x, vertex.uv.y, normal);
   }

   private void emit(class_287 builder, ModelGroup group, float x, float y, float z, float u, float v, Vector3f normal) {
      builder.method_22912(x, y, z)
         .method_22915(this.r * group.color.r, this.g * group.color.g, this.b * group.color.b, this.a * group.color.a)
         .method_22913(u, v)
         .method_22922(this.cpuOverlayActive ? 0 : this.overlay);
      if (this.stencilMap != null) {
         builder.method_22921(this.stencilMap.increment ? group.index : 0, 0);
      } else {
         int lu = (int)Lerps.lerp((float)(this.light & 65535), 240.0F, MathUtils.clamp(group.lighting, 0.0F, 1.0F));
         int lv = this.light >> 16 & 65535;
         builder.method_22921(lu, lv);
      }

      builder.method_22914(normal.x, normal.y, normal.z);
   }

   private void renderQuadSubdivided(class_4587 stack, ModelGroup group, ModelQuad quad) {
      Matrix4f matrix = stack.method_23760().method_23761();
      Matrix3f normalMatrix = stack.method_23760().method_23762();
      int count = quad.vertices.size();

      for (int i = 0; i < 4; i++) {
         ModelVertex corner = quad.vertices.get(Math.min(i, count - 1));
         this.vertex.set(corner.vertex.x, corner.vertex.y, corner.vertex.z, 1.0F);
         matrix.transform(this.vertex);
         this.rigidPos[i].set(this.vertex.x, this.vertex.y, this.vertex.z);
         this.cornerNormal[i].set(corner.normal);
         normalMatrix.transform(this.cornerNormal[i]);

         for (int k = 0; k < this.snapCount; k++) {
            CubicCubeRenderer.WeldSnap snap = this.snapPool.get(k);
            snap.cornerDist[i] = Math.abs(corner.vertex.dot(snap.faceNormal) - snap.weldPlane);
         }

         boolean claimed = false;

         for (int k = 0; k < this.snapCount; k++) {
            CubicCubeRenderer.WeldSnap snap = this.snapPool.get(k);
            Vector3f disp = snap.cornerDisp[i];
            if (!claimed && snap.cornerDist[i] < 1.0E-4F) {
               Vector3f seam = snap.source
                  ? snap.layer.seamAtSource(corner.vertex, this.seamPosition)
                  : snap.layer.seamAtTarget(corner.vertex, this.seamPosition);
               disp.set(seam).sub(this.rigidPos[i]);
               claimed = true;
            } else {
               disp.set(0.0F, 0.0F, 0.0F);
            }
         }

         this.cornerU[i] = corner.uv.x;
         this.cornerV[i] = corner.uv.y;
      }

      int nS = 1;
      int nT = 1;
      Vector3f c0 = quad.vertices.get(0).vertex;
      Vector3f cS = quad.vertices.get(1).vertex;
      Vector3f cT = quad.vertices.get(Math.min(3, count - 1)).vertex;

      for (int kx = 0; kx < this.snapCount; kx++) {
         CubicCubeRenderer.WeldSnap snap = this.snapPool.get(kx);
         Vector3f axis = snap.faceNormal;
         float alongS = Math.abs((cS.x - c0.x) * axis.x + (cS.y - c0.y) * axis.y + (cS.z - c0.z) * axis.z);
         float alongT = Math.abs((cT.x - c0.x) * axis.x + (cT.y - c0.y) * axis.y + (cT.z - c0.z) * axis.z);
         if (!(Math.max(alongS, alongT) <= 1.0E-4F)) {
            boolean boneAlongS = alongS >= alongT;
            boolean twisted = this.leavesPlaneAcross(snap.cornerDisp, boneAlongS);
            if (boneAlongS || twisted) {
               nS = 8;
            }

            if (!boneAlongS || twisted) {
               nT = 8;
            }
         }
      }

      WeldPatchBuffer.Patch patch = this.patches.add(group, nS, nT);

      for (int row = 0; row <= nT; row++) {
         for (int col = 0; col <= nS; col++) {
            this.resolveGridPoint(patch, patch.index(col, row), (float)col / (float)nS, (float)row / (float)nT);
         }
      }

      this.resolveGridNormals(patch);
      this.registerSeamEdges(patch, quad, count);
   }

   private void registerSeamEdges(WeldPatchBuffer.Patch patch, ModelQuad quad, int count) {
      if (count == 4) {
         for (int k = 0; k < this.snapCount; k++) {
            CubicCubeRenderer.WeldSnap snap = this.snapPool.get(k);
            int onPlane = 0;

            for (int i = 0; i < 4; i++) {
               if (snap.cornerDist[i] < 1.0E-4F) {
                  onPlane |= 1 << i;
               }
            }

            int start;
            int end;
            WeldPatchBuffer.Edge edge;
            switch (onPlane) {
               case 3:
                  edge = WeldPatchBuffer.Edge.ROW_0;
                  start = 0;
                  end = 1;
                  break;
               case 4:
               case 5:
               case 7:
               case 8:
               case 10:
               case 11:
               default:
                  continue;
               case 6:
                  edge = WeldPatchBuffer.Edge.COL_N;
                  start = 1;
                  end = 2;
                  break;
               case 9:
                  edge = WeldPatchBuffer.Edge.COL_0;
                  start = 0;
                  end = 3;
                  break;
               case 12:
                  edge = WeldPatchBuffer.Edge.ROW_N;
                  start = 3;
                  end = 2;
            }

            int seamA = this.seamCorner(snap, quad.vertices.get(start).vertex);
            int seamB = this.seamCorner(snap, quad.vertices.get(end).vertex);
            if (seamA >= 0 && seamB >= 0 && seamA != seamB) {
               this.patches.addSeamEdge(patch, snap.layer, snap.source, edge, seamA, seamB);
            }
         }
      }
   }

   private int seamCorner(CubicCubeRenderer.WeldSnap snap, Vector3f local) {
      Vector3f[] corners = snap.source ? snap.layer.sourceCorners : snap.layer.targetCorners;

      for (int c = 0; c < corners.length; c++) {
         if (corners[c].distanceSquared(local) < 9.999999E-9F) {
            return snap.source ? snap.layer.sourceToTarget[c] : c;
         }
      }

      return -1;
   }

   private boolean leavesPlaneAcross(Vector3f[] disp, boolean boneAlongS) {
      Vector3f n = this.quadNormal.set(this.cornerNormal[0]).normalize();
      int across0 = boneAlongS ? 3 : 1;
      int across1 = boneAlongS ? 1 : 3;
      return Math.abs(disp[0].dot(n) - disp[across0].dot(n)) > 1.0E-4F || Math.abs(disp[across1].dot(n) - disp[2].dot(n)) > 1.0E-4F;
   }

   private void resolveGridPoint(WeldPatchBuffer.Patch patch, int index, float s, float t) {
      Vector3f[] r = this.rigidPos;
      float x = bilerp(r[0].x, r[1].x, r[2].x, r[3].x, s, t);
      float y = bilerp(r[0].y, r[1].y, r[2].y, r[3].y, s, t);
      float z = bilerp(r[0].z, r[1].z, r[2].z, r[3].z, s, t);

      for (int i = 0; i < this.snapCount; i++) {
         CubicCubeRenderer.WeldSnap snap = this.snapPool.get(i);
         float distance = bilerp(snap.cornerDist[0], snap.cornerDist[1], snap.cornerDist[2], snap.cornerDist[3], s, t);
         float w = falloffWeight(distance, snap.band);
         if (w > 0.0F) {
            Vector3f[] d = snap.cornerDisp;
            x += w * bilerp(d[0].x, d[1].x, d[2].x, d[3].x, s, t);
            y += w * bilerp(d[0].y, d[1].y, d[2].y, d[3].y, s, t);
            z += w * bilerp(d[0].z, d[1].z, d[2].z, d[3].z, s, t);
         }
      }

      patch.pos[index].set(x, y, z);
      patch.u[index] = bilerp(this.cornerU[0], this.cornerU[1], this.cornerU[2], this.cornerU[3], s, t);
      patch.v[index] = bilerp(this.cornerV[0], this.cornerV[1], this.cornerV[2], this.cornerV[3], s, t);
      Vector3f[] n = this.cornerNormal;
      patch.normal[index]
         .set(bilerp(n[0].x, n[1].x, n[2].x, n[3].x, s, t), bilerp(n[0].y, n[1].y, n[2].y, n[3].y, s, t), bilerp(n[0].z, n[1].z, n[2].z, n[3].z, s, t))
         .normalize();
   }

   private void resolveGridNormals(WeldPatchBuffer.Patch patch) {
      int nS = patch.nS;
      int nT = patch.nT;

      for (int row = 0; row <= nT; row++) {
         for (int col = 0; col <= nS; col++) {
            Vector3f normal = patch.normal[patch.index(col, row)];
            Vector3f alongS = this.gridTangentS.set(patch.pos[patch.index(Math.min(col + 1, nS), row)]).sub(patch.pos[patch.index(Math.max(col - 1, 0), row)]);
            Vector3f alongT = this.gridTangentT.set(patch.pos[patch.index(col, Math.min(row + 1, nT))]).sub(patch.pos[patch.index(col, Math.max(row - 1, 0))]);
            Vector3f cross = alongS.cross(alongT);
            if (!(cross.lengthSquared() < 1.0E-12F)) {
               if (cross.dot(normal) < 0.0F) {
                  cross.negate();
               }

               normal.set(cross).normalize();
            }
         }
      }
   }

   public void finish(class_287 builder) {
      this.patches.resolveSeams();

      for (int p = 0; p < this.patches.size(); p++) {
         WeldPatchBuffer.Patch patch = this.patches.get(p);

         for (int row = 0; row < patch.nT; row++) {
            for (int col = 0; col < patch.nS; col++) {
               int i00 = patch.index(col, row);
               int i10 = i00 + 1;
               int i01 = patch.index(col, row + 1);
               int i11 = i01 + 1;
               this.emitPatchPoint(builder, patch, i00);
               this.emitPatchPoint(builder, patch, i10);
               this.emitPatchPoint(builder, patch, i11);
               this.emitPatchPoint(builder, patch, i00);
               this.emitPatchPoint(builder, patch, i11);
               this.emitPatchPoint(builder, patch, i01);
            }
         }
      }

      this.patches.clear();
   }

   private void emitPatchPoint(class_287 builder, WeldPatchBuffer.Patch patch, int index) {
      Vector3f position = patch.pos[index];
      this.emit(builder, patch.group, position.x, position.y, position.z, patch.u[index], patch.v[index], patch.normal[index]);
   }

   private static float bilerp(float c0, float c1, float c2, float c3, float s, float t) {
      float bottom = c0 + (c1 - c0) * s;
      float top = c3 + (c2 - c3) * s;
      return bottom + (top - bottom) * t;
   }

   private static float falloffWeight(float distance, float band) {
      if (band <= 1.0E-5F) {
         return distance <= 1.0E-5F ? 1.0F : 0.0F;
      } else {
         float x = distance / band;
         if (x <= 0.0F) {
            return 1.0F;
         } else {
            return x >= 1.0F ? 0.0F : 1.0F - x * x * (3.0F - 2.0F * x);
         }
      }
   }

   private void captureCube(class_4587 stack, ModelCube cube) {
      this.pickWelds(cube);
      if (!this.targetLayers.isEmpty() || !this.sourceLayers.isEmpty()) {
         Matrix4f bone = stack.method_23760().method_23761();
         stack.method_22903();
         moveToPivot(stack, cube.pivot);
         rotate(stack, cube.rotate);
         moveBackFromPivot(stack, cube.pivot);
         Matrix4f cubeMatrix = stack.method_23760().method_23761();

         for (WeldBinding.Layer layer : this.targetLayers) {
            if (!layer.targetCaptured) {
               for (int i = 0; i < layer.targetCorners.length; i++) {
                  cubeMatrix.transformPosition(layer.targetCorners[i], layer.capturedTargetWorld[i]);
               }

               cubeMatrix.transformDirection(layer.capturedTargetNormalWorld.set(layer.targetFaceNormal)).normalize();
               bone.transformDirection(layer.capturedTargetBoneAxis.set(layer.targetFaceNormal)).normalize();
               layer.targetCaptured = true;
            }
         }

         for (WeldBinding.Layer layerx : this.sourceLayers) {
            if (!layerx.sourceCaptured) {
               for (int i = 0; i < layerx.sourceCorners.length; i++) {
                  cubeMatrix.transformPosition(layerx.sourceCorners[i], layerx.capturedSourceWorld[i]);
               }

               bone.transformDirection(layerx.capturedSourceBoneAxis.set(layerx.sourceFaceNormal)).normalize();
               layerx.sourceCaptured = true;
            }
         }

         stack.method_22909();
      }
   }

   private void snapWeldCorner(Vector3f local) {
      for (int i = 0; i < this.snapCount; i++) {
         CubicCubeRenderer.WeldSnap snap = this.snapPool.get(i);
         if (Math.abs(local.dot(snap.faceNormal) - snap.weldPlane) < 1.0E-4F) {
            Vector3f seam = snap.source ? snap.layer.seamAtSource(local, this.seamPosition) : snap.layer.seamAtTarget(local, this.seamPosition);
            this.vertex.set(seam.x, seam.y, seam.z, 1.0F);
            return;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static class WeldSnap {
      private WeldBinding.Layer layer;
      private boolean source;
      private Vector3f faceNormal;
      private float weldPlane;
      private float band;
      private final float[] cornerDist = new float[4];
      private final Vector3f[] cornerDisp = new Vector3f[]{new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
   }
}
