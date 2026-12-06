package mchorse.bbs_mod.ui.film.replays;

import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ThreadLocalRandom;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.math.IExpression;
import mchorse.bbs_mod.math.MathBuilder;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ReplayBatchProcessor {
   public static ReplayBatchProcessor.Error applyAdvanced(
      List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties, String expressionText
   ) {
      MathBuilder builder = new MathBuilder();
      builder.register("i");
      builder.register("o");
      builder.register("v");
      builder.register("ki");

      IExpression parse;
      try {
         parse = builder.parse(expressionText);
      } catch (Exception var13) {
         return ReplayBatchProcessor.Error.INVALID_EXPRESSION;
      }

      for (ReplayBatchProcessor.VisibleReplay replay : selected) {
         builder.variables.get("i").set((double)replay.i);
         builder.variables.get("o").set((double)replay.o);

         for (String s : selectedProperties) {
            KeyframeChannel channel = (KeyframeChannel)replay.replay.keyframes.get(s);
            if (channel != null) {
               List keyframes = channel.getKeyframes();

               for (int i = 0; i < keyframes.size(); i++) {
                  Keyframe kf = (Keyframe)keyframes.get(i);
                  builder.variables.get("v").set(kf.getFactory().getY(kf.getValue()));
                  builder.variables.get("ki").set((double)i);
                  kf.setValue(kf.getFactory().yToValue(parse.doubleValue()), true);
               }
            }
         }
      }

      return null;
   }

   public static ReplayBatchProcessor.Error applyNormal(
      List<ReplayBatchProcessor.VisibleReplay> selected,
      List<String> selectedProperties,
      ReplayBatchProcessor.Operation operation,
      ReplayBatchProcessor.NormalParams params
   ) {
      if (operation == null) {
         return null;
      } else {
         return switch (operation) {
            case RANDOM -> applyRandom(selected, selectedProperties, params);
            case LINE -> applyLine(selected, selectedProperties, params);
            case SHIFT -> applyShift(selected, selectedProperties, params);
            case SQUARE, SQUARE_OUTLINE, CIRCLE, CIRCLE_OUTLINE -> apply2DShape(selected, selectedProperties, operation, params);
            case CUBE, SPHERE -> apply3DShape(selected, selectedProperties, operation, params);
            case FIT_HEIGHT -> applyFitHeight(selected, selectedProperties, params);
            case LOOK_AT -> applyLookAt(selected, params);
         };
      }
   }

   private static ReplayBatchProcessor.Error apply2DShape(
      List<ReplayBatchProcessor.VisibleReplay> selected,
      List<String> selectedProperties,
      ReplayBatchProcessor.Operation operation,
      ReplayBatchProcessor.NormalParams params
   ) {
      if (selectedProperties.size() < 2) {
         return ReplayBatchProcessor.Error.NEED_TWO_CHANNELS;
      } else {
         String aId = selectedProperties.get(0);
         String bId = selectedProperties.get(1);
         int count = selected.size();

         for (ReplayBatchProcessor.VisibleReplay replay : selected) {
            int o = replay.o;
            double a = 0.0;
            double b = 0.0;
            if (operation == ReplayBatchProcessor.Operation.SQUARE) {
               int side = (int)Math.ceil(Math.sqrt((double)count));
               int rows = (int)Math.ceil((double)count / (double)side);
               double half = (double)(side - 1) / 2.0;
               double step = side > 1 ? params.size / (double)(side - 1) : 0.0;
               int col = o % side;
               int row = o / side;
               a = ((double)col - half) * step;
               if (rows > 1) {
                  double rowScaled = (double)row * ((double)side - 1.0) / ((double)rows - 1.0);
                  b = (rowScaled - half) * step;
               } else {
                  b = 0.0;
               }
            } else if (operation == ReplayBatchProcessor.Operation.SQUARE_OUTLINE) {
               double size = params.size;
               double half = size / 2.0;
               double s = count <= 1 ? 0.0 : (double)o / (double)count * 4.0;
               if (s < 1.0) {
                  a = -half + size * s;
                  b = -half;
               } else if (s < 2.0) {
                  a = half;
                  b = -half + size * (s - 1.0);
               } else if (s < 3.0) {
                  a = half - size * (s - 2.0);
                  b = half;
               } else {
                  a = -half;
                  b = half - size * (s - 3.0);
               }
            } else if (operation == ReplayBatchProcessor.Operation.CIRCLE) {
               double radius = params.size / 2.0;
               double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
               double t = ((double)o + 0.5) / (double)count;
               double r = Math.sqrt(t) * radius;
               double angle = (double)o * goldenAngle;
               a = Math.cos(angle) * r;
               b = Math.sin(angle) * r;
            } else if (operation == ReplayBatchProcessor.Operation.CIRCLE_OUTLINE) {
               double radius = params.size / 2.0;
               double angle = count == 1 ? 0.0 : (double)o / (double)count * Math.PI * 2.0;
               a = Math.cos(angle) * radius;
               b = Math.sin(angle) * radius;
            }

            applyDelta(replay.replay, aId, a);
            applyDelta(replay.replay, bId, b);
         }

         return null;
      }
   }

   private static ReplayBatchProcessor.Error apply3DShape(
      List<ReplayBatchProcessor.VisibleReplay> selected,
      List<String> selectedProperties,
      ReplayBatchProcessor.Operation operation,
      ReplayBatchProcessor.NormalParams params
   ) {
      if (selectedProperties.size() < 3) {
         return ReplayBatchProcessor.Error.NEED_THREE_CHANNELS;
      } else {
         String aId = selectedProperties.get(0);
         String bId = selectedProperties.get(1);
         String cId = selectedProperties.get(2);
         int count = selected.size();
         if (operation == ReplayBatchProcessor.Operation.CUBE) {
            int[] shellCoords = null;
            int side;
            if (params.fill) {
               side = (int)Math.ceil(Math.cbrt((double)count));
            } else {
               side = 2;

               while (count > cubeSurfacePoints(side)) {
                  side++;
               }

               shellCoords = buildCubeShellCoords(count, side);
            }

            double half = (double)(side - 1) / 2.0;
            double step = side > 1 ? params.size / (double)(side - 1) : 0.0;

            for (ReplayBatchProcessor.VisibleReplay replay : selected) {
               int o = replay.o;
               int gx;
               int gy;
               int gz;
               if (params.fill) {
                  gx = o % side;
                  gy = o / side % side;
                  gz = o / (side * side);
               } else {
                  int i = o * 3;
                  gx = shellCoords[i];
                  gy = shellCoords[i + 1];
                  gz = shellCoords[i + 2];
               }

               double a = ((double)gx - half) * step;
               double b = ((double)gy - half) * step;
               double c = ((double)gz - half) * step;
               applyDelta(replay.replay, aId, a);
               applyDelta(replay.replay, bId, b);
               applyDelta(replay.replay, cId, c);
            }
         } else {
            double radius = params.size / 2.0;
            double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));

            for (ReplayBatchProcessor.VisibleReplay replay : selected) {
               int o = replay.o;
               double t = ((double)o + 0.5) / (double)count;
               double theta = goldenAngle * ((double)o + 0.5);
               double y = 1.0 - 2.0 * t;
               double rxy = Math.sqrt(1.0 - y * y);
               double s = params.fill ? Math.cbrt(t) : 1.0;
               double x = Math.cos(theta) * rxy;
               double z = Math.sin(theta) * rxy;
               double a = x * radius * s;
               double b = y * radius * s;
               double c = z * radius * s;
               applyDelta(replay.replay, aId, a);
               applyDelta(replay.replay, bId, b);
               applyDelta(replay.replay, cId, c);
            }
         }

         return null;
      }
   }

   private static ReplayBatchProcessor.Error applyLine(
      List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties, ReplayBatchProcessor.NormalParams params
   ) {
      for (ReplayBatchProcessor.VisibleReplay replay : selected) {
         double delta = (double)replay.o * params.lineOffset;

         for (String s : selectedProperties) {
            applyDelta(replay.replay, s, delta);
         }
      }

      return null;
   }

   private static ReplayBatchProcessor.Error applyShift(
      List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties, ReplayBatchProcessor.NormalParams params
   ) {
      for (ReplayBatchProcessor.VisibleReplay replay : selected) {
         for (String s : selectedProperties) {
            applyDelta(replay.replay, s, params.shift);
         }
      }

      return null;
   }

   private static ReplayBatchProcessor.Error applyRandom(
      List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties, ReplayBatchProcessor.NormalParams params
   ) {
      double minValue = params.randomMin;
      double maxValue = params.randomMax;
      double minRand = Math.min(minValue, maxValue);
      double maxRand = Math.max(minValue, maxValue);
      long seed = ThreadLocalRandom.current().nextLong();

      for (ReplayBatchProcessor.VisibleReplay replay : selected) {
         long replaySeed = mix64(seed + (long)replay.o * -7046029254386353131L);

         for (int ci = 0; ci < selectedProperties.size(); ci++) {
            String s = selectedProperties.get(ci);
            long channelSeed = mix64(replaySeed + (long)ci * -4658895280553007687L);
            SplittableRandom random = new SplittableRandom(channelSeed);
            double delta = minRand + random.nextDouble() * (maxRand - minRand);
            applyDelta(replay.replay, s, delta);
         }
      }

      return null;
   }

   private static ReplayBatchProcessor.Error applyFitHeight(
      List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties, ReplayBatchProcessor.NormalParams params
   ) {
      if (!selectedProperties.contains("y")) {
         return ReplayBatchProcessor.Error.NEED_Y_CHANNEL;
      } else {
         return params.groundProvider == null ? ReplayBatchProcessor.Error.NO_WORLD : fitHeightToGround(selected, params.groundProvider);
      }
   }

   private static ReplayBatchProcessor.Error applyLookAt(List<ReplayBatchProcessor.VisibleReplay> selected, ReplayBatchProcessor.NormalParams params) {
      return params.lookAtTarget == null ? ReplayBatchProcessor.Error.NEED_TARGET : lookAt(selected, params.lookAtTarget);
   }

   private static ReplayBatchProcessor.Error fitHeightToGround(
      List<ReplayBatchProcessor.VisibleReplay> selected, ReplayBatchProcessor.GroundProvider groundProvider
   ) {
      for (ReplayBatchProcessor.VisibleReplay replay : selected) {
         KeyframeChannel xChannel = (KeyframeChannel)replay.replay.keyframes.get("x");
         KeyframeChannel yChannel = (KeyframeChannel)replay.replay.keyframes.get("y");
         KeyframeChannel zChannel = (KeyframeChannel)replay.replay.keyframes.get("z");
         if (xChannel == null || yChannel == null || zChannel == null) {
            return ReplayBatchProcessor.Error.NEED_POSITION_CHANNELS;
         }

         double x = xChannel.getFactory().getY(xChannel.interpolate(0.0F));
         double y = yChannel.getFactory().getY(yChannel.interpolate(0.0F));
         double z = zChannel.getFactory().getY(zChannel.interpolate(0.0F));
         double groundY = groundProvider.getGroundY(x, z);
         if (!Double.isNaN(groundY)) {
            applyDelta(replay.replay, "y", groundY - y);
         }
      }

      return null;
   }

   private static ReplayBatchProcessor.Error lookAt(List<ReplayBatchProcessor.VisibleReplay> selected, Replay target) {
      KeyframeChannel targetX = (KeyframeChannel)target.keyframes.get("x");
      KeyframeChannel targetY = (KeyframeChannel)target.keyframes.get("y");
      KeyframeChannel targetZ = (KeyframeChannel)target.keyframes.get("z");
      if (targetX != null && targetY != null && targetZ != null) {
         for (ReplayBatchProcessor.VisibleReplay replay : selected) {
            if (replay.replay != target) {
               KeyframeChannel srcX = (KeyframeChannel)replay.replay.keyframes.get("x");
               KeyframeChannel srcY = (KeyframeChannel)replay.replay.keyframes.get("y");
               KeyframeChannel srcZ = (KeyframeChannel)replay.replay.keyframes.get("z");
               if (srcX == null || srcY == null || srcZ == null) {
                  return ReplayBatchProcessor.Error.NEED_POSITION_CHANNELS;
               }

               KeyframeChannel yaw = (KeyframeChannel)replay.replay.keyframes.get("yaw");
               KeyframeChannel pitch = (KeyframeChannel)replay.replay.keyframes.get("pitch");
               if (yaw != null && pitch != null) {
                  applyLookAtToChannel(yaw, srcX, srcY, srcZ, targetX, targetY, targetZ, true);
                  applyLookAtToChannel(pitch, srcX, srcY, srcZ, targetX, targetY, targetZ, false);
                  KeyframeChannel headYaw = (KeyframeChannel)replay.replay.keyframes.get("headYaw");
                  if (headYaw != null) {
                     applyLookAtToChannel(headYaw, srcX, srcY, srcZ, targetX, targetY, targetZ, true);
                  }

                  KeyframeChannel bodyYaw = (KeyframeChannel)replay.replay.keyframes.get("bodyYaw");
                  if (bodyYaw != null) {
                     applyLookAtToChannel(bodyYaw, srcX, srcY, srcZ, targetX, targetY, targetZ, true);
                  }
               }
            }
         }

         return null;
      } else {
         return ReplayBatchProcessor.Error.NEED_POSITION_CHANNELS;
      }
   }

   private static void applyLookAtToChannel(
      KeyframeChannel channel,
      KeyframeChannel srcX,
      KeyframeChannel srcY,
      KeyframeChannel srcZ,
      KeyframeChannel targetX,
      KeyframeChannel targetY,
      KeyframeChannel targetZ,
      boolean yaw
   ) {
      List keyframes = channel.getKeyframes();
      if (keyframes.isEmpty()) {
         double value = computeLookAtValue(0.0F, srcX, srcY, srcZ, targetX, targetY, targetZ, yaw);
         channel.insert(0.0F, channel.getFactory().yToValue(value));
      } else {
         double prevAngle = Double.NaN;

         for (int i = 0; i < keyframes.size(); i++) {
            Keyframe kf = (Keyframe)keyframes.get(i);
            float tick = kf.getTick();
            double value = computeLookAtValue(tick, srcX, srcY, srcZ, targetX, targetY, targetZ, yaw);
            if (!Double.isNaN(prevAngle)) {
               double diff = (value - prevAngle) % 360.0;
               if (diff < -180.0) {
                  diff += 360.0;
               } else if (diff > 180.0) {
                  diff -= 360.0;
               }

               value = prevAngle + diff;
            }

            prevAngle = value;
            kf.setValue(kf.getFactory().yToValue(value));
         }
      }
   }

   private static double computeLookAtValue(
      float tick,
      KeyframeChannel srcX,
      KeyframeChannel srcY,
      KeyframeChannel srcZ,
      KeyframeChannel targetX,
      KeyframeChannel targetY,
      KeyframeChannel targetZ,
      boolean isYaw
   ) {
      double sx = srcX.getFactory().getY(srcX.interpolate(tick));
      double sy = srcY.getFactory().getY(srcY.interpolate(tick));
      double sz = srcZ.getFactory().getY(srcZ.interpolate(tick));
      double tx = targetX.getFactory().getY(targetX.interpolate(tick));
      double ty = targetY.getFactory().getY(targetY.interpolate(tick));
      double tz = targetZ.getFactory().getY(targetZ.interpolate(tick));
      double dx = tx - sx;
      double dy = ty - sy;
      double dz = tz - sz;
      if (isYaw) {
         return Math.atan2(dz, dx) * (180.0 / Math.PI) - 90.0;
      } else {
         double h = Math.sqrt(dx * dx + dz * dz);
         return -Math.atan2(dy, h) * (180.0 / Math.PI);
      }
   }

   private static void applyDelta(Replay replay, String id, double delta) {
      KeyframeChannel channel = (KeyframeChannel)replay.keyframes.get(id);
      if (channel != null && KeyframeFactories.isNumeric(channel.getFactory())) {
         List keyframes = channel.getKeyframes();

         for (int i = 0; i < keyframes.size(); i++) {
            Keyframe kf = (Keyframe)keyframes.get(i);
            double v = kf.getFactory().getY(kf.getValue());
            kf.setValue(kf.getFactory().yToValue(v + delta), true);
         }
      }
   }

   private static long mix64(long z) {
      z = (z ^ z >>> 30) * -4658895280553007687L;
      z = (z ^ z >>> 27) * -7723592293110705685L;
      return z ^ z >>> 31;
   }

   private static int cubeSurfacePoints(int side) {
      if (side <= 1) {
         return 1;
      } else {
         int inner = Math.max(0, side - 2);
         return side * side * side - inner * inner * inner;
      }
   }

   private static int[] buildCubeShellCoords(int count, int side) {
      int[] out = new int[count * 3];
      int i = 0;

      for (int z = 0; z < side && i < count; z++) {
         for (int y = 0; y < side && i < count; y++) {
            for (int x = 0; x < side && i < count; x++) {
               if (x == 0 || x == side - 1 || y == 0 || y == side - 1 || z == 0 || z == side - 1) {
                  int j = i * 3;
                  out[j] = x;
                  out[j + 1] = y;
                  out[j + 2] = z;
                  i++;
               }
            }
         }
      }

      return out;
   }

   @Environment(EnvType.CLIENT)
   public static enum Error {
      NEED_TWO_CHANNELS,
      NEED_THREE_CHANNELS,
      NEED_Y_CHANNEL,
      NEED_TARGET,
      NEED_POSITION_CHANNELS,
      INVALID_EXPRESSION,
      NO_WORLD;
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface GroundProvider {
      double getGroundY(double var1, double var3);
   }

   @Environment(EnvType.CLIENT)
   public static class NormalParams {
      public double randomMin;
      public double randomMax;
      public double lineOffset;
      public double size;
      public double shift;
      public boolean fill;
      public Replay lookAtTarget;
      public ReplayBatchProcessor.GroundProvider groundProvider;
   }

   @Environment(EnvType.CLIENT)
   public static enum Operation {
      RANDOM,
      LINE,
      SHIFT,
      SQUARE,
      SQUARE_OUTLINE,
      CIRCLE,
      CIRCLE_OUTLINE,
      CUBE,
      SPHERE,
      FIT_HEIGHT,
      LOOK_AT;
   }

   @Environment(EnvType.CLIENT)
   public static class VisibleReplay {
      public final Replay replay;
      public final int i;
      public final int o;

      public VisibleReplay(Replay replay, int i, int o) {
         this.replay = replay;
         this.i = i;
         this.o = o;
      }
   }
}
