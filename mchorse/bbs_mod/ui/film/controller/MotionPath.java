package mchorse.bbs_mod.ui.film.controller;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeSet;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.animation.ActionConfig;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.film.FilmMatrices;
import mchorse.bbs_mod.film.FilmTarget;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.settings.values.ui.ValueMotionPath;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1937;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class MotionPath {
   private static final float[] COLOR_A = new float[3];
   private static final float[] COLOR_B = new float[3];
   private static final float[] DOT_COLOR = new float[3];
   private static final float[] SCRATCH = new float[3];
   private static final Vector3d POINT_A = new Vector3d();
   private static final Vector3d POINT_B = new Vector3d();
   private static String boneCacheSignature;
   private static MotionPath.BoneTrajectory boneCache;
   private static final Vector3d LIVE = new Vector3d();
   private static final Vector3f TEMP = new Vector3f();
   private static Form scratchForm;
   private static StubEntity scratchEntity;
   private static final String[] ACTION_KEYS = new String[]{
      "idle",
      "running",
      "sprinting",
      "crouching",
      "crouching_idle",
      "dying",
      "falling",
      "swimming",
      "swimming_idle",
      "riding",
      "riding_idle",
      "flying",
      "flying_idle",
      "swipe",
      "jump",
      "jump_alt",
      "hurt",
      "land",
      "shoot",
      "consume",
      "base_pre",
      "base_post"
   };

   public static void render(
      WorldRenderContext context, ValueMotionPath config, UIFilmController controller, Replay replay, FilmTarget target, float currentTick
   ) {
      if (replay != null && !replay.relative.get()) {
         MotionPath.Trajectory trajectory = target != null && !target.is(FilmTarget.Kind.ROOT) && !target.isNone()
            ? sampledTrajectory(controller, replay, target)
            : null;
         if (trajectory == null) {
            trajectory = rootTrajectory(replay);
         }

         if (trajectory != null) {
            draw(context, config, trajectory, currentTick);
         }
      }
   }

   private static void draw(WorldRenderContext context, ValueMotionPath config, MotionPath.Trajectory trajectory, float currentTick) {
      float first = trajectory.first();
      float last = trajectory.last();
      if (config.aroundCurrent.get()) {
         first = Math.max(first, currentTick - (float)config.before.get().intValue());
         last = Math.min(last, currentTick + (float)config.after.get().intValue());
         if (first > last) {
            return;
         }
      }

      class_4184 camera = context.camera();
      class_4587 stack = context.matrixStack();
      double cx = camera.method_19326().field_1352;
      double cy = camera.method_19326().field_1351;
      double cz = camera.method_19326().field_1350;
      Matrix4f matrix = stack.method_23760().method_23761();
      float halfWidth = config.width.get() * 0.5F;
      RenderSystem.setShader(class_757::method_34540);
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      trajectory.worldAt(first, POINT_A);
      POINT_A.sub(cx, cy, cz);
      gradient(config, first, currentTick, first, last, COLOR_A);
      if (config.frames.get()) {
         dot(builder, stack, POINT_A, config.frameSize.get(), brighten(COLOR_A, DOT_COLOR));
      }

      float tick = first;

      while (tick < last) {
         tick = Math.min(tick + 1.0F, last);
         trajectory.worldAt(tick, POINT_B);
         POINT_B.sub(cx, cy, cz);
         gradient(config, tick, currentTick, first, last, COLOR_B);
         ribbon(builder, matrix, POINT_A, POINT_B, COLOR_A, COLOR_B, halfWidth);
         if (config.frames.get()) {
            dot(builder, stack, POINT_B, config.frameSize.get(), brighten(COLOR_B, DOT_COLOR));
         }

         POINT_A.set(POINT_B);
         System.arraycopy(COLOR_B, 0, COLOR_A, 0, 3);
      }

      if (config.keyframes.get()) {
         unpack(config.keyframeColor.get(), SCRATCH);

         for (float tickx : trajectory.keyframeTicks()) {
            if (tickx >= first && tickx <= last) {
               trajectory.worldAt(tickx, POINT_B);
               POINT_B.sub(cx, cy, cz);
               dot(builder, stack, POINT_B, config.keyframeSize.get(), SCRATCH);
            }
         }
      }

      if (config.current.get() && currentTick >= first && currentTick <= last) {
         unpack(config.currentColor.get(), SCRATCH);
         trajectory.worldAt(currentTick, POINT_B);
         POINT_B.sub(cx, cy, cz);
         dot(builder, stack, POINT_B, config.currentSize.get(), SCRATCH);
      }

      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }

      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
   }

   private static void gradient(ValueMotionPath config, float tick, float current, float first, float last, float[] out) {
      unpack(config.color.get(), out);
      if (config.gradient.get()) {
         float factor;
         if (tick <= current) {
            factor = current <= first ? 0.0F : -(current - tick) / (current - first);
         } else {
            factor = current >= last ? 0.0F : (tick - current) / (last - current);
         }

         unpack(factor < 0.0F ? config.pastColor.get() : config.futureColor.get(), SCRATCH);
         float weight = Math.abs(factor);
         out[0] += (SCRATCH[0] - out[0]) * weight;
         out[1] += (SCRATCH[1] - out[1]) * weight;
         out[2] += (SCRATCH[2] - out[2]) * weight;
      }
   }

   private static float[] brighten(float[] src, float[] out) {
      out[0] = src[0] + (1.0F - src[0]) * 0.45F;
      out[1] = src[1] + (1.0F - src[1]) * 0.45F;
      out[2] = src[2] + (1.0F - src[2]) * 0.45F;
      return out;
   }

   private static void dot(class_287 builder, class_4587 stack, Vector3d point, float radius, float[] color) {
      float half = radius * BBSSettings.getScreenSizeScale((float)point.length());
      Draw.fillBox(
         builder,
         stack,
         (float)point.x - half,
         (float)point.y - half,
         (float)point.z - half,
         (float)point.x + half,
         (float)point.y + half,
         (float)point.z + half,
         color[0],
         color[1],
         color[2],
         1.0F
      );
   }

   private static void ribbon(class_287 builder, Matrix4f matrix, Vector3d a, Vector3d b, float[] colorA, float[] colorB, float halfWidth) {
      double dx = b.x - a.x;
      double dy = b.y - a.y;
      double dz = b.z - a.z;
      double mx = (a.x + b.x) * 0.5;
      double my = (a.y + b.y) * 0.5;
      double mz = (a.z + b.z) * 0.5;
      double sx = dy * mz - dz * my;
      double sy = dz * mx - dx * mz;
      double sz = dx * my - dy * mx;
      double length = Math.sqrt(sx * sx + sy * sy + sz * sz);
      if (!(length < 1.0E-6)) {
         double half = (double)(halfWidth * BBSSettings.getScreenSizeScale((float)Math.sqrt(mx * mx + my * my + mz * mz))) / length;
         sx *= half;
         sy *= half;
         sz *= half;
         float ax1 = (float)(a.x + sx);
         float ay1 = (float)(a.y + sy);
         float az1 = (float)(a.z + sz);
         float ax2 = (float)(a.x - sx);
         float ay2 = (float)(a.y - sy);
         float az2 = (float)(a.z - sz);
         float bx1 = (float)(b.x + sx);
         float by1 = (float)(b.y + sy);
         float bz1 = (float)(b.z + sz);
         float bx2 = (float)(b.x - sx);
         float by2 = (float)(b.y - sy);
         float bz2 = (float)(b.z - sz);
         builder.method_22918(matrix, ax1, ay1, az1).method_22915(colorA[0], colorA[1], colorA[2], 1.0F);
         builder.method_22918(matrix, ax2, ay2, az2).method_22915(colorA[0], colorA[1], colorA[2], 1.0F);
         builder.method_22918(matrix, bx2, by2, bz2).method_22915(colorB[0], colorB[1], colorB[2], 1.0F);
         builder.method_22918(matrix, ax1, ay1, az1).method_22915(colorA[0], colorA[1], colorA[2], 1.0F);
         builder.method_22918(matrix, bx2, by2, bz2).method_22915(colorB[0], colorB[1], colorB[2], 1.0F);
         builder.method_22918(matrix, bx1, by1, bz1).method_22915(colorB[0], colorB[1], colorB[2], 1.0F);
      }
   }

   private static void unpack(int color, float[] out) {
      out[0] = Colors.getR(color);
      out[1] = Colors.getG(color);
      out[2] = Colors.getB(color);
   }

   private static MotionPath.Trajectory rootTrajectory(Replay replay) {
      KeyframeChannel<Double> x = replay.keyframes.x;
      KeyframeChannel<Double> y = replay.keyframes.y;
      KeyframeChannel<Double> z = replay.keyframes.z;
      float[] range = range(x, y, z);
      if (range == null) {
         return null;
      } else {
         TreeSet<Float> ticks = new TreeSet<>();
         collectTicks(ticks, x);
         collectTicks(ticks, y);
         collectTicks(ticks, z);
         return new MotionPath.RootTrajectory(replay, range[0], range[1], ticks);
      }
   }

   private static MotionPath.Trajectory sampledTrajectory(UIFilmController controller, Replay replay, FilmTarget target) {
      class_1937 world = class_310.method_1551().field_1687;
      Form form = replay.form.get();
      if (!ensureScratch(world, form)) {
         return null;
      } else {
         Map<String, IEntity> entities = controller.getEntities();
         String signature = signature(replay, target);
         if (boneCache == null || !signature.equals(boneCacheSignature)) {
            boneCache = computeSampledTrajectory(entities, replay, target);
            boneCacheSignature = signature;
         }

         return boneCache;
      }
   }

   private static boolean ensureScratch(class_1937 world, Form form) {
      if (world != null && form != null) {
         if (scratchEntity == null || scratchForm != form) {
            Form copy = FormUtils.copy(form);
            if (copy == null) {
               scratchEntity = null;
               scratchForm = null;
               return false;
            }

            disableActions(copy);
            scratchEntity = new StubEntity(world);
            scratchEntity.setForm(copy);
            scratchForm = form;
         }

         return true;
      } else {
         return false;
      }
   }

   private static MotionPath.BoneTrajectory computeSampledTrajectory(Map<String, IEntity> entities, Replay replay, FilmTarget target) {
      float[] range = range(replay);
      if (range == null) {
         return null;
      } else {
         int base = (int)Math.floor((double)range[0]);
         int end = (int)Math.ceil((double)range[1]);
         int count = end - base + 1;
         double[] points = new double[count * 3];

         try {
            for (int i = 0; i < count; i++) {
               if (!sampleTargetWorld(entities, replay, target, base + i, LIVE)) {
                  return null;
               }

               points[i * 3] = LIVE.x;
               points[i * 3 + 1] = LIVE.y;
               points[i * 3 + 2] = LIVE.z;
            }
         } finally {
            RenderFrame.invalidate();
         }

         TreeSet var14 = new TreeSet();
         String var15 = trackMarker(target);

         for (KeyframeChannel<?> channel : replay.properties.tracks.values()) {
            if (channel.getId() != null && channel.getId().contains(var15)) {
               collectTicks(var14, channel);
            }
         }

         return new MotionPath.BoneTrajectory(base, count, points, range[0], range[1], var14);
      }
   }

   private static String trackMarker(FilmTarget target) {
      if (target.is(FilmTarget.Kind.ANCHOR)) {
         return "anchor";
      } else {
         String bonePath = target.bone();
         return bonePath.contains(".") ? bonePath.substring(bonePath.lastIndexOf(46) + 1) : bonePath;
      }
   }

   private static boolean sampleTargetWorld(Map<String, IEntity> entities, Replay replay, FilmTarget target, int tick, Vector3d out) {
      StubEntity entity = scratchEntity;
      replay.keyframes.apply(tick, entity);
      entity.update();
      entity.getForm().update(entity);
      replay.properties.applyProperties(entity.getForm(), (float)tick);
      RenderFrame.invalidate();
      Matrix4f matrix = target.is(FilmTarget.Kind.ANCHOR)
         ? FilmMatrices.getGizmoAnchorCompositeMatrix(entities, entity, replay, 0.0, 0.0, 0.0, 0.0F)
         : FilmMatrices.getBoneCompositeMatrix(entities, entity, replay, 0.0, 0.0, 0.0, 0.0F, target.bone(), false);
      if (matrix == null) {
         return false;
      } else {
         matrix.getTranslation(TEMP);
         out.set((double)TEMP.x, (double)TEMP.y, (double)TEMP.z);
         return true;
      }
   }

   private static void disableActions(Form form) {
      if (form instanceof ModelForm model) {
         ActionsConfig actions = model.actions.get();

         for (String key : ACTION_KEYS) {
            actions.actions.put(key, new ActionConfig(""));
         }
      }

      for (BodyPart part : form.parts.getAllTyped()) {
         Form child = part.getForm();
         if (child != null) {
            disableActions(child);
         }
      }
   }

   private static float[] range(Replay replay) {
      float first = Float.MAX_VALUE;
      float last = -Float.MAX_VALUE;

      for (KeyframeChannel<?> channel : Arrays.asList(replay.keyframes.x, replay.keyframes.y, replay.keyframes.z)) {
         first = Math.min(first, firstTick(channel));
         last = Math.max(last, lastTick(channel));
      }

      for (KeyframeChannel<?> channel : replay.properties.tracks.values()) {
         first = Math.min(first, firstTick(channel));
         last = Math.max(last, lastTick(channel));
      }

      return last < first ? null : new float[]{first, last};
   }

   private static float[] range(KeyframeChannel<?>... channels) {
      float first = Float.MAX_VALUE;
      float last = -Float.MAX_VALUE;

      for (KeyframeChannel<?> channel : channels) {
         first = Math.min(first, firstTick(channel));
         last = Math.max(last, lastTick(channel));
      }

      return last < first ? null : new float[]{first, last};
   }

   private static float firstTick(KeyframeChannel<?> channel) {
      return channel.isEmpty() ? Float.MAX_VALUE : channel.get(0).getTick();
   }

   private static float lastTick(KeyframeChannel<?> channel) {
      return channel.isEmpty() ? -Float.MAX_VALUE : (float)channel.getLength();
   }

   private static String signature(Replay replay, FilmTarget target) {
      StringBuilder builder = new StringBuilder(replay.getId()).append('|').append(target.kind()).append('|').append(target.bone());
      signature(builder, replay.keyframes.x);
      signature(builder, replay.keyframes.y);
      signature(builder, replay.keyframes.z);

      for (KeyframeChannel<?> channel : replay.properties.tracks.values()) {
         builder.append('#').append(channel.getId());
         signature(builder, channel);
      }

      return builder.toString();
   }

   private static void signature(StringBuilder builder, KeyframeChannel<?> channel) {
      int hash = 1;

      for (Keyframe<?> keyframe : channel.getKeyframes()) {
         hash = 31 * hash + keyframe.contentHash();
      }

      hash = 31 * hash + channel.getLoops().hashCode();
      builder.append(':').append(hash);
   }

   private static void collectTicks(TreeSet<Float> ticks, KeyframeChannel<?> channel) {
      for (Keyframe<?> keyframe : channel.getKeyframes()) {
         ticks.add(keyframe.getTick());
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class BoneTrajectory implements MotionPath.Trajectory {
      private final int base;
      private final int count;
      private final double[] points;
      private final float first;
      private final float last;
      private final TreeSet<Float> keyframeTicks;

      private BoneTrajectory(int base, int count, double[] points, float first, float last, TreeSet<Float> keyframeTicks) {
         this.base = base;
         this.count = count;
         this.points = points;
         this.first = first;
         this.last = last;
         this.keyframeTicks = keyframeTicks;
      }

      @Override
      public float first() {
         return this.first;
      }

      @Override
      public float last() {
         return this.last;
      }

      @Override
      public TreeSet<Float> keyframeTicks() {
         return this.keyframeTicks;
      }

      @Override
      public void worldAt(float tick, Vector3d out) {
         float local = tick - (float)this.base;
         int i0 = (int)Math.floor((double)local);
         if (i0 < 0) {
            i0 = 0;
         }

         if (i0 > this.count - 1) {
            i0 = this.count - 1;
         }

         int i1 = Math.min(i0 + 1, this.count - 1);
         float frac = local - (float)i0;
         if (frac < 0.0F) {
            frac = 0.0F;
         }

         if (frac > 1.0F) {
            frac = 1.0F;
         }

         int a = i0 * 3;
         int b = i1 * 3;
         out.set(
            this.points[a] + (this.points[b] - this.points[a]) * (double)frac,
            this.points[a + 1] + (this.points[b + 1] - this.points[a + 1]) * (double)frac,
            this.points[a + 2] + (this.points[b + 2] - this.points[a + 2]) * (double)frac
         );
      }
   }

   @Environment(EnvType.CLIENT)
   private static record RootTrajectory(Replay replay, float first, float last, TreeSet<Float> keyframeTicks) implements MotionPath.Trajectory {
      @Override
      public void worldAt(float tick, Vector3d out) {
         out.set(this.replay.keyframes.x.interpolate(tick), this.replay.keyframes.y.interpolate(tick), this.replay.keyframes.z.interpolate(tick));
      }
   }

   @Environment(EnvType.CLIENT)
   private interface Trajectory {
      float first();

      float last();

      TreeSet<Float> keyframeTicks();

      void worldAt(float var1, Vector3d var2);
   }
}
