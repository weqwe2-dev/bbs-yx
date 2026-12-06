package mchorse.bbs_mod.cubic.data.model;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.data.IDataSerializable;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.utils.Quad;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class ModelUV implements IDataSerializable<ListType> {
   public Vector2f origin = new Vector2f();
   public Vector2f size = new Vector2f();
   public float rotation;

   public static ModelUV fromXY(float x1, float y1, float x2, float y2) {
      ModelUV uv = new ModelUV();
      uv.from(x1, y1, x2, y2);
      return uv;
   }

   public void from(float x1, float y1, float x2, float y2) {
      this.origin.x = x1;
      this.origin.y = y1;
      this.size.x = x2 - x1;
      this.size.y = y2 - y1;
   }

   public void flipX() {
      this.origin.x = this.origin.x + this.size.x;
      this.size.x = -this.size.x;
   }

   public void flipY() {
      this.origin.y = this.origin.y + this.size.y;
      this.size.y = -this.size.y;
   }

   public void rotate90() {
      this.rotation = (this.rotation + 90.0F) % 360.0F;
   }

   public float sx() {
      return this.origin.x;
   }

   public float sy() {
      return this.origin.y;
   }

   public float ex() {
      return this.origin.x + this.size.x;
   }

   public float ey() {
      return this.origin.y + this.size.y;
   }

   public Quad createQuad() {
      Quad quad = new Quad();
      quad.p1.set(this.sx(), this.sy(), 0.0F);
      quad.p2.set(this.ex(), this.sy(), 0.0F);
      quad.p3.set(this.ex(), this.ey(), 0.0F);
      quad.p4.set(this.sx(), this.ey(), 0.0F);
      if (this.rotation != 0.0F) {
         List<Vector3f> points = new ArrayList<>();

         for (Vector3f p : quad.points) {
            points.add(new Vector3f(p));
         }

         for (int i = 0; (float)i < this.rotation / 90.0F; i++) {
            points.add(0, points.remove(points.size() - 1));
         }

         for (int i = 0; i < points.size(); i++) {
            quad.points.get(i).set((Vector3fc)points.get(i));
         }
      }

      return quad;
   }

   public ListType toData() {
      ListType list = new ListType();
      list.addFloat(this.origin.x);
      list.addFloat(this.origin.y);
      list.addFloat(this.origin.x + this.size.x);
      list.addFloat(this.origin.y + this.size.y);
      if (this.rotation != 0.0F) {
         list.addFloat(this.rotation);
      }

      return list;
   }

   public void fromData(ListType data) {
      float a = data.getFloat(0);
      float b = data.getFloat(1);
      float c = data.getFloat(2);
      float d = data.getFloat(3);
      this.from(a, b, c, d);
      if (data.has(4)) {
         this.rotation = data.getFloat(4);
      }
   }
}
