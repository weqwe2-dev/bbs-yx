package mchorse.bbs_mod.film;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.MobForm;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.PlayerUtils;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Recorder extends WorldFilmController {
   private static final Logger LOGGER = LogUtils.getLogger();
   public ReplayKeyframes keyframes = new ReplayKeyframes("keyframes");
   public final List<Recorder.RecordedMob> mobs = new ArrayList<>();
   public float hp;
   public float hunger;
   public int xpLevel;
   public float xpProgress;
   private static Matrix4f perspective = new Matrix4f();
   public Form lastForm;
   public Vector3d lastPosition;
   public Vector4f lastRotation;
   public int countdown;
   public final int initialTick;
   private Vector3d mark;
   private int markWait;
   private static final double MARK_REACHED = 1.0;
   private static final int MARK_TIMEOUT = 20;

   public static void renderCameraPreview(Position position, class_4184 camera, class_4587 stack) {
      if (BBSSettings.recordingOverlays.get()) {
         Vector4f vector = Vectors.TEMP_4F;
         Matrix4f matrix = Matrices.TEMP_4F;
         float x = (float)(position.point.x - camera.method_19326().field_1352);
         float y = (float)(position.point.y - camera.method_19326().field_1351);
         float z = (float)(position.point.z - camera.method_19326().field_1350);
         float fov = MathUtils.toRad(position.angle.fov);
         float aspect = (float)BBSRendering.getVideoWidth() / (float)BBSRendering.getVideoHeight();
         float thickness = 0.025F;
         perspective.identity().perspective(fov, aspect, 0.001F, 100.0F).invert();
         matrix.identity().rotateY(MathUtils.toRad(position.angle.yaw + 180.0F)).rotateX(MathUtils.toRad(-position.angle.pitch));
         RenderSystem.setShader(class_757::method_34540);
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         transformFrustum(vector, matrix, 1.0F, 1.0F);
         Draw.fillBoxTo(builder, stack, x, y, z, x + vector.x, y + vector.y, z + vector.z, thickness, 1.0F, 1.0F, 1.0F, 1.0F);
         transformFrustum(vector, matrix, -1.0F, 1.0F);
         Draw.fillBoxTo(builder, stack, x, y, z, x + vector.x, y + vector.y, z + vector.z, thickness, 1.0F, 1.0F, 1.0F, 1.0F);
         transformFrustum(vector, matrix, 1.0F, -1.0F);
         Draw.fillBoxTo(builder, stack, x, y, z, x + vector.x, y + vector.y, z + vector.z, thickness, 1.0F, 1.0F, 1.0F, 1.0F);
         transformFrustum(vector, matrix, -1.0F, -1.0F);
         Draw.fillBoxTo(builder, stack, x, y, z, x + vector.x, y + vector.y, z + vector.z, thickness, 1.0F, 1.0F, 1.0F, 1.0F);
         transformFrustum(vector, matrix, 0.0F, 0.0F);
         Draw.fillBoxTo(builder, stack, x, y, z, x + vector.x, y + vector.y, z + vector.z, thickness, 0.0F, 0.5F, 1.0F, 1.0F);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }

         RenderSystem.disableDepthTest();
      }
   }

   private static void transformFrustum(Vector4f vector, Matrix4f matrix, float x, float y) {
      vector.set(x, y, 0.0F, 1.0F);
      vector.mul(perspective);
      vector.w = 1.0F;
      vector.normalize().mul(100.0F);
      vector.w = 1.0F;
      vector.mul(matrix);
   }

   public Recorder(Film film, Form form, int replayId, int tick) {
      super(film);
      this.lastForm = FormUtils.copy(form);
      this.exception = replayId;
      this.tick = tick;
      this.countdown = TimeUtils.toTick(BBSSettings.recordingCountdown.get());
      this.initialTick = tick;
   }

   public void awaitMark(Vector3d mark) {
      this.mark = mark;
   }

   public boolean hasNotStarted() {
      return this.countdown > 0 || this.mark != null;
   }

   @Override
   public void update() {
      this.landMark();
      if (this.countdown > 0) {
         this.countdown--;
      } else if (this.mark == null || this.giveUpOnMark()) {
         class_746 player = class_310.method_1551().field_1724;
         if (this.lastPosition == null) {
            this.lastPosition = new Vector3d(player.method_23317(), player.method_23318(), player.method_23321());
            this.lastRotation = new Vector4f(player.method_36454(), player.method_36455(), player.method_5791(), player.method_43078());
            this.hp = player.method_6032();
            this.hunger = (float)player.method_7344().method_7586();
            this.xpLevel = player.field_7520;
            this.xpProgress = player.field_7510;
            this.captureMobs(player);
         }

         if (this.tick >= 0) {
            Morph morph = Morph.getMorph(player);
            this.keyframes.record(this.tick, morph.entity, null);
            this.recordMobs();
         }

         super.update();
      }
   }

   private void landMark() {
      if (this.mark != null) {
         if (this.distanceToMark() <= 1.0) {
            this.mark = null;
         }
      }
   }

   private boolean giveUpOnMark() {
      this.markWait++;
      if (this.markWait < 20) {
         return false;
      } else {
         LOGGER.warn(
            "[BBS film] Recording is starting {} blocks off the replay's mark - the teleport never landed.", String.format("%.2f", this.distanceToMark())
         );
         this.mark = null;
         return true;
      }
   }

   private double distanceToMark() {
      class_746 player = class_310.method_1551().field_1724;
      return player == null ? Double.MAX_VALUE : this.mark.distance(player.method_23317(), player.method_23318(), player.method_23321());
   }

   private void captureMobs(class_746 player) {
      float radius = this.film.mobRecordingRadius.get();
      if (!(radius <= 0.0F)) {
         class_238 box = player.method_5829().method_1014((double)radius);
         double radiusSq = (double)(radius * radius);

         for (class_1309 entity : player.method_37908()
            .method_8390(class_1309.class, box, e -> e != player && e.method_5805() && e.method_5858(player) <= radiusSq)) {
            MobForm form = Morph.createMobForm(entity);
            if (form != null) {
               this.mobs.add(new Recorder.RecordedMob(form, entity));
            }
         }
      }
   }

   private void recordMobs() {
      for (Recorder.RecordedMob mob : this.mobs) {
         if (mob.entity.getMcEntity().method_5805()) {
            mob.keyframes.record(this.tick, mob.entity, null);
         }
      }
   }

   @Override
   public void render(WorldRenderContext context) {
      super.render(context);
      renderCameraPreview(this.position, context.camera(), context.matrixStack());
   }

   @Override
   public void shutdown() {
      Vector3d pos = this.lastPosition;
      if (pos != null) {
         Vector4f rot = this.lastRotation;
         PlayerUtils.teleport(pos.x, pos.y, pos.z, rot.z, rot.y);
         ClientNetwork.sendPlayerForm(this.lastForm);
      }

      super.shutdown();
   }

   @Environment(EnvType.CLIENT)
   public static class RecordedMob {
      public final MobForm form;
      public final MCEntity entity;
      public final ReplayKeyframes keyframes = new ReplayKeyframes("keyframes");

      public RecordedMob(MobForm form, class_1297 mcEntity) {
         this.form = form;
         this.entity = new MCEntity(mcEntity);
      }
   }
}
