package mchorse.bbs_mod.film;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.events.FilmEvents;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.renderer.ItemUseEffects;
import mchorse.bbs_mod.client.renderer.LivePlayerItemUse;
import mchorse.bbs_mod.client.renderer.ThirdPersonItemUse;
import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import mchorse.bbs_mod.entity.ActorEntity;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayItemUse;
import mchorse.bbs_mod.film.replays.tracks.AnchorResolver;
import mchorse.bbs_mod.film.replays.tracks.TrackBehaviours;
import mchorse.bbs_mod.film.replays.tracks.TrackContext;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.EntityState;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import mchorse.bbs_mod.mixin.EntityInvoker;
import mchorse.bbs_mod.mixin.LivingEntityRollAccessor;
import mchorse.bbs_mod.mixin.client.ClientPlayerEntityAccessor;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1313;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4604;
import net.minecraft.class_746;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public abstract class BaseFilmController {
   public final Film film;
   public final Map<String, IEntity> entities = new LinkedHashMap<>();
   public boolean paused;
   public int exception = -1;
   private final AnchorResolver anchors = this::resolveAnchor;
   private static final Matrix4f IDENTITY = new Matrix4f();
   private static final Vector3f TEMP_VECTOR = new Vector3f();
   private static final double CULL_RADIUS = 32.0;

   public BaseFilmController(Film film) {
      this.film = film;
   }

   private List<Replay> replays() {
      return this.film == null ? Collections.emptyList() : this.film.replays.getList();
   }

   public Map<String, IEntity> getEntities() {
      return this.entities;
   }

   public void togglePause() {
      this.paused = !this.paused;
   }

   public void createEntities() {
      this.entities.clear();
      if (this.film != null) {
         int i = 0;

         for (Replay replay : this.film.replays.getList()) {
            if (replay.enabled.get()) {
               class_1937 world = class_310.method_1551().field_1687;
               IEntity entity = new StubEntity(world);
               int ticks = replay.getTick(this.getTick());
               entity.setForm(FormUtils.copy(replay.form.get()));
               replay.keyframes.apply(ticks, entity);
               entity.setPrevX(entity.getX());
               entity.setPrevY(entity.getY());
               entity.setPrevZ(entity.getZ());
               entity.setPrevYaw(entity.getYaw());
               entity.setPrevHeadYaw(entity.getHeadYaw());
               entity.setPrevPitch(entity.getPitch());
               entity.setPrevBodyYaw(entity.getBodyYaw());
               this.entities.put(replay.getId(), entity);
            }

            i++;
         }

         ((FilmEvents.Created)FilmEvents.CREATED.invoker()).onFilmCreated(this);
      }
   }

   public abstract Map<String, Integer> getActors();

   public abstract int getTick();

   public boolean hasFinished() {
      return false;
   }

   public void update() {
      this.updateEntities(this.getTick());
   }

   protected void updateEntities(int ticks) {
      ((FilmEvents.Tick)FilmEvents.TICK_BEFORE.invoker()).onFilmTick(this, ticks);
      List<Replay> replays = this.replays();

      for (int i = 0; i < replays.size(); i++) {
         Replay replay = replays.get(i);
         IEntity entity = this.entities.get(replay.getId());
         if (entity != null && this.canUpdate(i, replay, entity, BaseFilmController.UpdateMode.UPDATE) && replay != null) {
            int replayTicks = replay.getTick(ticks);
            this.updateEntityAndForm(entity, replayTicks);
            this.applyReplay(replay, replayTicks, entity);
            ItemUseEffects.tick(replay, entity, replayTicks);
            Map<String, Integer> actors = this.getActors();
            if (actors != null) {
               Integer entityId = actors.get(replay.getId());
               if (entityId != null) {
                  class_1297 anEntity = class_310.method_1551().field_1687.method_8469(entityId);
                  if (anEntity instanceof ActorEntity actor) {
                     float yaw = replay.keyframes.yaw.interpolate((float)replayTicks).floatValue();
                     float pitch = replay.keyframes.pitch.interpolate((float)replayTicks).floatValue();
                     actor.method_36456(yaw);
                     actor.method_5847(replay.keyframes.headYaw.interpolate((float)replayTicks).floatValue());
                     actor.method_5636(replay.keyframes.bodyYaw.interpolate((float)replayTicks).floatValue());
                     actor.method_36457(pitch);
                     double x = replay.keyframes.x.interpolate((float)replayTicks);
                     double y = replay.keyframes.y.interpolate((float)replayTicks);
                     double z = replay.keyframes.z.interpolate((float)replayTicks);
                     actor.method_5759(x, y, z, yaw, pitch, 0);
                     actor.method_5814(x, y, z);
                     entity.setHurtTimer(actor.field_6235);
                     replay.applyClientActions(replayTicks, new MCEntity(anEntity), this.film);
                  } else if (anEntity instanceof class_1657 player) {
                     double x = replay.keyframes.x.interpolate((float)replayTicks);
                     double y = replay.keyframes.y.interpolate((float)replayTicks);
                     double z = replay.keyframes.z.interpolate((float)replayTicks);
                     double prevX = replay.keyframes.x.interpolate((float)(replayTicks - 1));
                     double prevY = replay.keyframes.y.interpolate((float)(replayTicks - 1));
                     double prevZ = replay.keyframes.z.interpolate((float)(replayTicks - 1));
                     player.method_18800(x - prevX, y - prevY, z - prevZ);
                  }
               }
            }
         }
      }

      ((FilmEvents.Tick)FilmEvents.TICK_AFTER.invoker()).onFilmTick(this, ticks);
   }

   public void updateEndWorld() {
      int ticks = this.getTick();
      List<Replay> replays = this.replays();

      for (int i = 0; i < replays.size(); i++) {
         Replay replay = replays.get(i);
         IEntity entity = this.entities.get(replay.getId());
         if (entity != null && this.canUpdate(i, replay, entity, BaseFilmController.UpdateMode.UPDATE) && replay != null) {
            int replayTicks = replay.getTick(ticks);
            Map<String, Integer> actors = this.getActors();
            if (actors != null) {
               Integer entityId = actors.get(replay.getId());
               if (entityId != null) {
                  class_1297 anEntity = class_310.method_1551().field_1687.method_8469(entityId);
                  if (anEntity instanceof class_1657) {
                     class_1657 player = (class_1657)anEntity;
                     double x = replay.keyframes.x.interpolate((float)replayTicks);
                     double y = replay.keyframes.y.interpolate((float)replayTicks);
                     double z = replay.keyframes.z.interpolate((float)replayTicks);
                     boolean sneaking = EntityState.isOn(replay.keyframes.state(EntityState.SNEAKING).interpolate((float)replayTicks));
                     boolean grounded = EntityState.isOn(replay.keyframes.state(EntityState.GROUNDED).interpolate((float)replayTicks));
                     boolean swimming = EntityState.isOn(replay.keyframes.state(EntityState.SWIMMING).interpolate((float)replayTicks));
                     boolean gliding = EntityState.isOn(replay.keyframes.state(EntityState.GLIDING).interpolate((float)replayTicks));
                     class_243 pos = player.method_19538();
                     double dY = y - pos.field_1351 - (grounded ? 0.0784 : 0.0);
                     player.method_5784(class_1313.field_6308, new class_243(x - pos.field_1352, dY, z - pos.field_1350));
                     player.method_5814(x, y, z);
                     player.method_5660(sneaking);
                     player.method_24830(grounded);
                     player.method_5728(EntityState.isOn(replay.keyframes.state(EntityState.SPRINTING).interpolate((float)replayTicks)));
                     player.method_5796(swimming);
                     ((EntityInvoker)player).bbs$setFlag(7, gliding);
                     player.method_18380(EntityState.pose(gliding, swimming, sneaking));
                     ((LivingEntityRollAccessor)player).bbs$setRoll(replay.keyframes.roll.interpolate((float)replayTicks).intValue());
                     float dx = (float)(player.method_23317() - player.field_6014);
                     float dz = (float)(player.method_23321() - player.field_5969);
                     float stride = grounded ? Math.min(0.1F, (float)Math.sqrt((double)(dx * dx + dz * dz))) : 0.0F;
                     player.field_7483 = player.field_7505 + (stride - player.field_7505) * 0.4F;
                     if (player instanceof ClientPlayerEntityAccessor accessor) {
                        accessor.bbs$setIsSneakingPose(sneaking);
                     }

                     if (player instanceof class_746 playerEntity) {
                        playerEntity.field_3913.field_3903 = sneaking;
                     }

                     player.field_6017 = replay.keyframes.fall.interpolate((float)replayTicks).floatValue();
                  }
               }
            }
         }
      }
   }

   protected void updateEntityAndForm(IEntity entity, int tick) {
      entity.update();
      if (entity.getForm() != null) {
         entity.getForm().update(entity);
      }
   }

   protected void applyReplay(Replay replay, int ticks, IEntity entity) {
      replay.keyframes.apply(ticks, entity);
      replay.applyClientActions(ticks, entity, this.film);
   }

   public void startRenderFrame(float transition) {
      List<Replay> replays = this.replays();

      for (int i = 0; i < replays.size(); i++) {
         Replay replay = replays.get(i);
         IEntity entity = this.entities.get(replay.getId());
         if (entity != null && this.canUpdate(i, replay, entity, BaseFilmController.UpdateMode.PROPERTIES)) {
            float delta = this.getTransition(entity, transition);
            int tick = replay.getTick(this.getTick());
            Form form1 = entity.getForm();
            this.applyTracks(replay, form1, (float)tick + delta, delta);
            class_1309 user = ItemUsePose.livingOf(entity);
            ItemUsePose.Use use = ReplayItemUse.compute(replay, (float)tick + delta, true, user);
            ItemUsePose.Use offUse = ReplayItemUse.compute(replay, (float)tick + delta, false, user);
            ThirdPersonItemUse.set(ThirdPersonItemUse.keyOf(entity), use, offUse);
            Map<String, Integer> actors = this.getActors();
            if (actors != null) {
               Integer entityId = actors.get(replay.getId());
               if (entityId != null) {
                  class_1297 anEntity = class_310.method_1551().field_1687.method_8469(entityId);
                  ThirdPersonItemUse.set(anEntity, use, offUse);
                  if (anEntity instanceof ActorEntity actor) {
                     this.applyTracks(replay, actor.getForm(), (float)tick + delta, delta);
                  } else if (anEntity instanceof class_1657) {
                     class_1657 player = (class_1657)anEntity;
                     LivePlayerItemUse.apply(player, use, offUse);
                     Morph morph = Morph.getMorph(player);
                     if (morph != null) {
                        this.applyTracks(replay, morph.getForm(), (float)tick + delta, delta);
                     }

                     float yawHead = replay.keyframes.headYaw.interpolate((float)tick + delta).floatValue();
                     float yawBody = replay.keyframes.bodyYaw.interpolate((float)tick + delta).floatValue();
                     float pitch = replay.keyframes.pitch.interpolate((float)tick + delta).floatValue();
                     player.method_36456(yawHead);
                     player.method_5847(yawHead);
                     player.method_36457(pitch);
                     player.method_5636(yawBody);
                     player.field_5982 = yawHead;
                     player.field_6259 = yawHead;
                     player.field_6004 = pitch;
                     player.field_6220 = yawBody;
                  }
               }
            }
         }
      }
   }

   protected void applyTracks(Replay replay, Form root, float tick, float transition) {
      if (replay != null && root != null) {
         TrackBehaviours.clearOverrides(root);
         replay.properties.apply(TrackContext.frame(root, transition, this.anchors), tick, 1.0F);
      }
   }

   private Vector3f resolveAnchor(Anchor anchor, float transition) {
      return resolveAnchor(this.entities, anchor, transition);
   }

   public static Vector3f resolveAnchor(Map<String, IEntity> entities, Anchor anchor, float transition) {
      if (entities.get(anchor.replay) == null) {
         return null;
      } else {
         Pair<Matrix4f, Float> matrix = FilmMatrices.getTotalMatrix(entities, anchor, IDENTITY, 0.0, 0.0, 0.0, transition, 0, true);
         return (matrix.a != null ? matrix.a : IDENTITY).getTranslation(TEMP_VECTOR);
      }
   }

   protected float getTransition(IEntity entity, float transition) {
      return this.paused ? 0.0F : transition;
   }

   protected boolean canUpdate(int i, Replay replay, IEntity entity, BaseFilmController.UpdateMode updateMode) {
      return this.paused && updateMode == BaseFilmController.UpdateMode.UPDATE ? false : i != this.exception;
   }

   public void render(WorldRenderContext context) {
      RenderSystem.enableDepthTest();
      BBSProfiler.begin(BBSProfiler.Timer.WORLD_FORMS);
      List<Replay> replays = this.replays();
      class_4604 frustum = BBSSettings.frustumCulling.get() && !BBSRendering.isIrisShadowPass() ? context.frustum() : null;

      for (int i = 0; i < replays.size(); i++) {
         Replay replay = replays.get(i);
         IEntity entity = this.entities.get(replay.getId());
         if (entity != null
            && this.canUpdate(i, replay, entity, BaseFilmController.UpdateMode.RENDER)
            && this.claimActor(replay, entity)
            && (frustum == null || !this.isCulled(frustum, replay, entity))) {
            this.renderEntity(context, replay, entity);
         }
      }

      BBSProfiler.end(BBSProfiler.Timer.WORLD_FORMS);
      ((FilmEvents.Render)FilmEvents.RENDER_AFTER.invoker()).onFilmRender(this, context);
   }

   private boolean isCulled(class_4604 frustum, Replay replay, IEntity entity) {
      Form form = entity.getForm();
      if (form != null && !form.anchor.get().hasTarget()) {
         double x = entity.getX();
         double y = entity.getY();
         double z = entity.getZ();
         return !frustum.method_23093(new class_238(x - 32.0, y - 32.0, z - 32.0, x + 32.0, y + 32.0, z + 32.0));
      } else {
         return false;
      }
   }

   private boolean claimActor(Replay replay, IEntity entity) {
      if (!replay.actor.get()) {
         return true;
      } else {
         Map<String, Integer> actors = this.getActors();
         Integer entityId = actors == null ? null : actors.get(replay.getId());
         if (entityId != null) {
            BBSModClient.getFilms().markActorDrawn(entityId);
            if (class_310.method_1551().field_1687.method_8469(entityId) instanceof ActorEntity actor) {
               int recorded = replay.keyframes.damage.interpolate((float)replay.getTick(this.getTick())).intValue();
               entity.setHurtTimer(Math.max(recorded, actor.field_6235));
               entity.setDeathTime(actor.field_6213);
               return true;
            }
         }

         return entity.getDeathTime() <= 0;
      }
   }

   protected void renderEntity(WorldRenderContext context, Replay replay, IEntity entity) {
      FilmControllerContext filmContext = this.getFilmControllerContext(context, replay, entity);
      filmContext.transition = this.getTransition(entity, context.tickCounter().method_60637(false));
      FilmEntityRenderer.renderEntity(filmContext);
   }

   protected FilmControllerContext getFilmControllerContext(WorldRenderContext context, Replay replay, IEntity entity) {
      return FilmControllerContext.instance
         .setup(this.entities, entity, replay, context)
         .shadow(replay.shadow.get(), replay.shadowSize.get())
         .nameTag(replay.nameTag.get())
         .relative(replay.relative.get());
   }

   public void shutdown() {
      ((FilmEvents.Shutdown)FilmEvents.SHUTDOWN.invoker()).onFilmShutdown(this);
      ThirdPersonItemUse.clear();
      ItemUseEffects.clear();
      LivePlayerItemUse.clear();
   }

   @Environment(EnvType.CLIENT)
   public static enum UpdateMode {
      UPDATE,
      RENDER,
      PROPERTIES;
   }
}
