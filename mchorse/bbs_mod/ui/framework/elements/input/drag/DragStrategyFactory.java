package mchorse.bbs_mod.ui.framework.elements.input.drag;

import mchorse.bbs_mod.utils.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class DragStrategyFactory {
   private DragStrategyFactory() {
   }

   public static DragStrategy create(DragContext ctx, TransformOp op, Axis axis, Axis axis2, DragStrategyFactory.Variant variant) {
      boolean rayAllowed = ctx.drag() != null;
      switch (variant) {
         case SCREEN:
            return (DragStrategy)(rayAllowed ? new ScreenTranslateDrag(ctx) : new AdditiveDrag(ctx, TransformOp.TRANSLATE, axis, axis2, false));
         case UNIFORM_SCALE:
            return (DragStrategy)(rayAllowed ? new UniformScaleDrag(ctx) : new AdditiveDrag(ctx, TransformOp.SCALE, axis, axis2, true));
         case VIEW:
            return (DragStrategy)(rayAllowed ? new ViewRotateDrag(ctx) : new AdditiveDrag(ctx, TransformOp.ROTATE, axis, axis2, false));
         case TRACKBALL:
            return (DragStrategy)(rayAllowed ? new TrackballDrag(ctx) : new AdditiveDrag(ctx, TransformOp.ROTATE, axis, axis2, false));
         case ARCBALL:
            return (DragStrategy)(rayAllowed ? new ArcballDrag(ctx) : new AdditiveDrag(ctx, TransformOp.ROTATE, axis, axis2, false));
         default:
            boolean ray = rayAllowed && (op != TransformOp.ROTATE || axis2 == null);
            if (!ray) {
               return new AdditiveDrag(ctx, op, axis, axis2, false);
            } else {
               switch (op) {
                  case TRANSLATE:
                     return new TranslateDrag(ctx, axis, axis2);
                  case SCALE:
                     return new ScaleDrag(ctx, axis, axis2);
                  default:
                     return new RingRotateDrag(ctx, axis);
               }
            }
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Variant {
      AXIS,
      SCREEN,
      UNIFORM_SCALE,
      VIEW,
      TRACKBALL,
      ARCBALL;
   }
}
