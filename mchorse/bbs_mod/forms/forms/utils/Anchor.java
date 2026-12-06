package mchorse.bbs_mod.forms.forms.utils;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Matrix4f;

public class Anchor implements IMapSerializable {
   public static final String NO_ATTACHMENT = "";
   public String replay = "";
   public String attachment = "";
   public boolean inheritPosition = true;
   public boolean inheritRotation = true;
   public boolean inheritScale = true;
   public final Transform transform = new Transform();
   public Anchor previous;
   public float x;

   public Anchor() {
   }

   public Anchor(String replay, String attachment, boolean inheritPosition, boolean inheritRotation, boolean inheritScale) {
      this.replay = replay;
      this.attachment = attachment;
      this.inheritPosition = inheritPosition;
      this.inheritRotation = inheritRotation;
      this.inheritScale = inheritScale;
   }

   public boolean hasTarget() {
      return !this.replay.isEmpty();
   }

   public boolean inheritsWholeTarget() {
      return this.inheritPosition && this.inheritRotation && this.inheritScale;
   }

   public Matrix4f filterMatrix(Matrix4f matrix, Matrix4f fallback) {
      return matrix != null && fallback != null && !this.inheritsWholeTarget()
         ? Matrices.compose(this.inheritPosition ? matrix : fallback, this.inheritRotation ? matrix : fallback, this.inheritScale ? matrix : fallback)
         : matrix;
   }

   public boolean isFadeIn() {
      return this.previous != null && this.hasTarget() && !this.previous.hasTarget();
   }

   public boolean isFadeOut() {
      return this.previous != null && !this.hasTarget() && this.previous.hasTarget();
   }

   public boolean hasSameTarget(Anchor anchor) {
      return anchor != null
         && this.replay.equals(anchor.replay)
         && this.attachment.equals(anchor.attachment)
         && this.inheritPosition == anchor.inheritPosition
         && this.inheritRotation == anchor.inheritRotation
         && this.inheritScale == anchor.inheritScale;
   }

   public Anchor copy() {
      Anchor anchor = new Anchor(this.replay, this.attachment, this.inheritPosition, this.inheritRotation, this.inheritScale);
      anchor.transform.copy(this.transform);
      return anchor;
   }

   @Override
   public boolean equals(Object obj) {
      if (super.equals(obj)) {
         return true;
      } else {
         return !(obj instanceof Anchor anchor) ? false : this.hasSameTarget(anchor) && this.transform.equals(anchor.transform);
      }
   }

   public void fromData(MapType data) {
      this.replay = data.getString("actor");
      this.attachment = data.getString("attachment");
      if (!data.has("inheritPosition") && !data.has("inheritRotation") && !data.has("inheritScale")) {
         boolean translate = data.getBool("translate", false);
         boolean scale = data.getBool("scale", false);
         this.inheritPosition = true;
         this.inheritRotation = !translate;
         this.inheritScale = !translate && !scale;
      } else {
         this.inheritPosition = data.getBool("inheritPosition", true);
         this.inheritRotation = data.getBool("inheritRotation", true);
         this.inheritScale = data.getBool("inheritScale", true);
      }

      if (data.has("transform")) {
         this.transform.fromData(data.getMap("transform"));
      } else {
         this.transform.identity();
      }
   }

   @Override
   public void toData(MapType data) {
      data.putString("actor", this.replay);
      data.putString("attachment", this.attachment);
      data.putBool("inheritPosition", this.inheritPosition);
      data.putBool("inheritRotation", this.inheritRotation);
      data.putBool("inheritScale", this.inheritScale);
      if (!this.transform.isDefault()) {
         data.put("transform", this.transform.toData());
      }
   }
}
