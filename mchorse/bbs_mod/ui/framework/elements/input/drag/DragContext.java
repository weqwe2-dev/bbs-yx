package mchorse.bbs_mod.ui.framework.elements.input.drag;

import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public interface DragContext {
   Transform transform();

   Transform cache();

   GizmoDrag drag();

   void setDrag(GizmoDrag var1);

   GizmoDrag freshHotkeyDrag();

   TransformSpace space();

   boolean isModel();

   default boolean rotationConstrained() {
      return false;
   }

   default boolean rotationChannelOnly() {
      return false;
   }

   default String targetName() {
      return "?";
   }

   boolean shouldSnap(TransformOp var1);

   float additiveFactor(TransformOp var1);

   Vector3f localTranslateVector(double var1, Axis var3);

   float sphereWorldRadius();

   void refreshFields();

   void writeTranslate(float var1, float var2, float var3);

   void writeScale(float var1, float var2, float var3);

   void writeRotateDeg(float var1, float var2, float var3);

   void writeRotationQuat(Quaternionf var1);
}
