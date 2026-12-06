package mchorse.bbs_mod.ui.framework.elements.input.drag;

import java.util.Locale;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class TransformGestureHud {
   public static void render(UIContext context, TransformGesture gesture, Area area) {
      if (gesture.isEditing()) {
         FontRenderer font = context.batcher.getFont();
         TransformOp editOp = gesture.getOp();
         String op = (editOp == TransformOp.TRANSLATE
               ? UIKeys.TRANSFORMS_TRANSLATE
               : (editOp == TransformOp.SCALE ? UIKeys.TRANSFORMS_SCALE : UIKeys.TRANSFORMS_ROTATE))
            .get();
         String target = targetLabel(gesture);
         String space = spaceLabel(gesture);
         int gap = 2;
         int rowWidth = font.getWidth(op) + 5 + gap + font.getWidth(target) + 5;
         if (space != null) {
            rowWidth += gap + font.getWidth(space) + 5;
         }

         int x = area.mx(rowWidth) + 3;
         int y = area.my(font.getHeight());
         context.batcher.textCard(op, (float)x, (float)y, -1, BBSSettings.primaryColor(-2013265920));
         x += font.getWidth(op) + 5 + gap;
         context.batcher.textCard(target, (float)x, (float)y, targetColor(gesture), -2013265920);
         if (space != null) {
            x += font.getWidth(target) + 5 + gap;
            context.batcher.textCard(space, (float)x, (float)y, -3355444, -2013265920);
         }

         String numericLabel = null;
         Axis axis = gesture.getAxis();
         Axis axis2 = gesture.getAxis2();
         if (axis != null) {
            Vector3f v = liveValue(gesture);
            float val = axis == Axis.X ? v.x : (axis == Axis.Y ? v.y : v.z);
            if (editOp == TransformOp.ROTATE) {
               val = MathUtils.toDeg(val);
            }

            String valueLabel = String.format(Locale.US, "%.2f", val);
            if (axis2 != null) {
               float val2 = axis2 == Axis.X ? v.x : (axis2 == Axis.Y ? v.y : v.z);
               if (editOp == TransformOp.ROTATE) {
                  val2 = MathUtils.toDeg(val2);
               }

               valueLabel = valueLabel + ", " + String.format(Locale.US, "%.2f", val2);
            }

            String cursorLabel = gesture.isNumericActive() ? gesture.numericDisplay() + " (" + valueLabel + ")" : valueLabel;
            if (gesture.isNumericActive()) {
               numericLabel = cursorLabel;
            }

            context.batcher.textCard(cursorLabel, (float)(context.mouseX + 12), (float)(context.mouseY + 12), -1, -2013265920);
         } else if (gesture.isNumericActive()) {
            DragStrategy strategy = gesture.getStrategy();
            String prefix = strategy == null ? "" : strategy.numericPrefix();
            numericLabel = prefix + gesture.numericDisplay() + "°";
            context.batcher.textCard(numericLabel, (float)(context.mouseX + 12), (float)(context.mouseY + 12), -1, -2013265920);
         }

         if (numericLabel != null) {
            int nx = area.mx(font.getWidth(numericLabel));
            int ny = y + font.getHeight() + 8;
            context.batcher.textCard(numericLabel, (float)nx, (float)ny, -1, BBSSettings.primaryColor(-2013265920));
         }
      }
   }

   private static String targetLabel(TransformGesture gesture) {
      DragStrategy strategy = gesture.getStrategy();
      String special = strategy == null ? null : strategy.editingTargetLabel();
      if (special != null) {
         return special;
      } else if (gesture.getOp() == TransformOp.SCALE && gesture.isScaleAll()) {
         return "XYZ";
      } else {
         Axis axis = gesture.getAxis();
         String label = axis == null ? "" : axis.name();
         if (gesture.getAxis2() != null) {
            label = label + gesture.getAxis2().name();
         }

         return label;
      }
   }

   private static int targetColor(TransformGesture gesture) {
      Axis axis = gesture.getAxis();
      boolean singleAxis = axis != null
         && gesture.getAxis2() == null
         && !gesture.isScreenTranslate()
         && (gesture.getOp() != TransformOp.SCALE || !gesture.isScaleAll());
      if (!singleAxis) {
         return -1;
      } else if (axis == Axis.X) {
         return -49063;
      } else {
         return axis == Axis.Y ? -10888896 : -12553217;
      }
   }

   private static String spaceLabel(TransformGesture gesture) {
      return gesture.getOp() == TransformOp.SCALE ? null : gesture.space().label.get();
   }

   private static Vector3f liveValue(TransformGesture gesture) {
      Transform transform = gesture.transform();
      if (transform == null) {
         return new Vector3f();
      } else {
         TransformOp op = gesture.getOp();
         if (op == TransformOp.SCALE) {
            return transform.scale;
         } else if (op == TransformOp.ROTATE) {
            return transform.rotationMode == Transform.RotationMode.QUATERNION ? transform.getEulerRotation(new Vector3f()) : transform.rotate;
         } else {
            return transform.translate;
         }
      }
   }
}
