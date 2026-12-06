package mchorse.bbs_mod.film;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.RigBone;
import mchorse.bbs_mod.cubic.ik.IKControls;
import mchorse.bbs_mod.cubic.ik.ModelIKRuntime;
import mchorse.bbs_mod.cubic.render.CubicRenderer;
import mchorse.bbs_mod.cubic.render.ModelPivotFrames;
import mchorse.bbs_mod.film.replays.FormProperties;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.tracks.AnchorResolver;
import mchorse.bbs_mod.film.replays.tracks.TrackBehaviours;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackContext;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class IKBake {
   private static final float MOVED_EPSILON = 1.0E-4F;

   public static boolean bake(Film film, Replay replay, Collection<String> tips, int start, int end, int step, boolean disable) {
      class_1937 world = class_310.method_1551().field_1687;
      if (film != null && replay != null && world != null && tips != null && !tips.isEmpty() && replay.form.get() instanceof ModelForm form) {
         ModelInstance instance = ModelFormRenderer.getModel(form);
         if (instance != null && instance.model != null) {
            Map<String, List<String>> chains = ModelIKRuntime.getChains(instance.model, form);
            LinkedHashSet<String> bones = new LinkedHashSet<>();
            List<String> baked = new ArrayList<>();

            for (String tip : tips) {
               List<String> chain = chains.get(tip);
               if (chain != null) {
                  bones.addAll(chain);
                  baked.add(tip);
               }
            }

            if (bones.isEmpty()) {
               return false;
            } else {
               if (end < start) {
                  int swap = start;
                  start = end;
                  end = swap;
               }

               int first = Math.max(0, start);
               int last = end;
               int every = Math.max(1, step);
               IKBake.Sampler sampler = IKBake.Sampler.create(film, replay, world);
               if (sampler == null) {
                  return false;
               } else {
                  Map<String, List<IKBake.Keyed>> keys = new LinkedHashMap<>();
                  Set<String> moved = new HashSet<>();

                  for (String bone : bones) {
                     keys.put(bone, new ArrayList<>());
                  }

                  for (int tick = 0; tick <= last; tick++) {
                     sampler.step(tick);
                     if (tick >= first && (tick - first) % every == 0) {
                        sampler.sample(tick, bones, keys, moved);
                     }
                  }

                  RenderFrame.invalidate();
                  float lastKeyframe = replay.getLastKeyframeTick();
                  BaseValue.edit(replay.properties, properties -> {
                     for (Entry<String, List<IKBake.Keyed>> entry : keys.entrySet()) {
                        if (moved.contains(entry.getKey())) {
                           KeyframeChannel<PoseTransform> channel = properties.getOrCreate(TrackId.bone("", entry.getKey()));

                           for (IKBake.Keyed keyed : entry.getValue()) {
                              channel.insertInheriting(keyed.tick(), keyed.value());
                           }
                        }
                     }

                     if (disable) {
                        disableChains(properties, form, baked, first, last, lastKeyframe);
                     }
                  });
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void disableChains(FormProperties properties, ModelForm form, List<String> tips, int start, int end, float lastKeyframe) {
      KeyframeChannel<IKControls> channel = properties.getOrCreate(TrackId.ikControls(""));
      IKControls atStart = controlsAt(channel, form, (float)start);
      IKControls afterEnd = (float)end < lastKeyframe ? controlsAt(channel, form, (float)(end + 1)) : null;

      for (Keyframe<IKControls> keyframe : channel.getKeyframes()) {
         float tick = keyframe.getTick();
         if (tick > (float)start && tick <= (float)end) {
            switchOff(keyframe.getValue(), tips);
         }
      }

      switchOff(atStart, tips);
      channel.insertInheriting((float)start, atStart);
      if (afterEnd != null) {
         channel.insertInheriting((float)(end + 1), afterEnd);
      }
   }

   private static IKControls controlsAt(KeyframeChannel<IKControls> channel, ModelForm form, float tick) {
      KeyframeSegment<IKControls> segment = channel.find(tick);
      return segment == null ? TrackCatalog.ikControls(form) : segment.createInterpolated();
   }

   private static void switchOff(IKControls controls, List<String> tips) {
      for (String tip : tips) {
         controls.get(tip).enabled = false;
      }
   }

   private static void applyDelta(PoseTransform value, PoseTransform total, IKBake.Captured fk, Quaternionf delta, Quaternionf solved) {
      if (total != null && total.rotationMode == Transform.RotationMode.QUATERNION) {
         if (value.rotationMode == Transform.RotationMode.QUATERNION) {
            value.quat.mul(delta);
         } else {
            Quaternionf turned = Matrices.toLocalRotationZYXRadians(value.rotate).mul(delta);
            Matrices.toCompatibleEulerZYXRadians(turned, value.rotate, value.rotate);
         }
      } else if (fk.additive()) {
         Vector3f target = Matrices.toCompatibleEulerZYXRadians(solved, fk.channels(), new Vector3f());
         value.rotate.add(target.sub(fk.channels()));
      } else {
         Vector3f base = total == null ? new Vector3f() : total.rotate;
         Quaternionf turned = Matrices.toLocalRotationZYXRadians(base).mul(delta);
         Vector3f after = Matrices.toCompatibleEulerZYXRadians(turned, base, new Vector3f());
         value.rotate.add(after.sub(base));
      }
   }

   private static Vector3f stretchTranslate(RigBone bone, Vector3f offset, Map<String, CubicRenderer.PivotFrame> frames) {
      if (!bone.usesWorldStretchOffset()) {
         return new Vector3f(-offset.x, offset.y, offset.z).mul(16.0F);
      } else {
         CubicRenderer.PivotFrame frame = frames == null ? null : frames.get(bone.getBoneName());
         if (frame == null) {
            return null;
         } else {
            Vector3f share = new Vector3f(offset);
            RigBone parent = bone.getParentBone();
            if (parent != null && parent.getOffset() != null) {
               share.sub(parent.getOffset());
            }

            Vector3f local = new Quaternionf(frame.parentRotation()).conjugate().transform(share);
            Vector3f scale = frame.scale();
            if (scale != null) {
               local.set(divide(local.x, scale.x), divide(local.y, scale.y), divide(local.z, scale.z));
            }

            return local;
         }
      }
   }

   private static float divide(float value, float by) {
      return Math.abs(by) < 1.0E-6F ? value : value / by;
   }

   private static boolean sameRotation(Quaternionf a, Quaternionf b) {
      return Math.abs(a.dot(b)) >= 0.999999F;
   }

   private static float turn(Quaternionf rotation) {
      float w = Math.min(1.0F, Math.abs(new Quaternionf(rotation).normalize().w));
      return 2.0F * (float)Math.acos((double)w);
   }

   @Environment(EnvType.CLIENT)
   private static record Captured(Vector3f channels, Quaternionf evaluated, boolean additive) {
      static IKBake.Captured of(RigBone bone) {
         Quaternionf orient = bone.getOrient();
         boolean additive = orient == null || IKBake.sameRotation(orient, bone.orientFromEuler(bone.getBoneTransform().rotate));
         return new IKBake.Captured(bone.getChannelRotation(new Vector3f()), bone.evaluatedRotation(), additive);
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Keyed(float tick, PoseTransform value) {
   }

   @Environment(EnvType.CLIENT)
   private static final class Sampler {
      private final Film film;
      private final Replay replay;
      private final Map<String, IEntity> entities = new LinkedHashMap<>();
      private final AnchorResolver anchors = (anchor, transition) -> BaseFilmController.resolveAnchor(this.entities, anchor, transition);
      private IEntity entity;
      private ModelFormRenderer renderer;

      private Sampler(Film film, Replay replay) {
         this.film = film;
         this.replay = replay;
      }

      static IKBake.Sampler create(Film film, Replay replay, class_1937 world) {
         IKBake.Sampler sampler = new IKBake.Sampler(film, replay);

         for (Replay other : film.replays.getList()) {
            if (other.enabled.get()) {
               StubEntity entity = new StubEntity(world);
               entity.setForm(FormUtils.copy(other.form.get()));
               sampler.entities.put(other.getId(), entity);
               if (other == replay) {
                  sampler.entity = entity;
               }
            }
         }

         if (sampler.entity != null && FormUtilsClient.getRenderer(sampler.entity.getForm()) instanceof ModelFormRenderer renderer) {
            sampler.renderer = renderer;
            return sampler;
         } else {
            return null;
         }
      }

      void step(int tick) {
         for (Replay other : this.film.replays.getList()) {
            IEntity entity = this.entities.get(other.getId());
            if (entity != null) {
               entity.update();
               if (entity == this.entity) {
                  entity.getForm().update(entity);
               }

               other.keyframes.apply(other.getTick(tick), entity);
            }
         }
      }

      void sample(int tick, Set<String> bones, Map<String, List<IKBake.Keyed>> keys, Set<String> moved) {
         RenderFrame.invalidate();

         for (Replay other : this.film.replays.getList()) {
            if (other != this.replay) {
               this.applyTracks(other, tick);
            }
         }

         this.applyTracks(this.replay, tick);
         Matrix4f world = this.entityWorld();
         Form root = this.entity.getForm();
         int ticks = this.replay.getTick(tick);
         root.applyStates(0.0F);
         ModelInstance model = this.renderer.evaluateChannels(this.entity, 0.0F);
         if (model != null) {
            Pose pose = this.renderer.getPose();
            Map<String, IKBake.Captured> before = new HashMap<>();

            for (String bone : bones) {
               RigBone rig = model.model.getBone(bone);
               if (rig != null) {
                  before.put(bone, IKBake.Captured.of(rig));
               }
            }

            this.renderer.solveIK(model, world, 0.0F);
            Map<String, CubicRenderer.PivotFrame> frames = null;

            for (Entry<String, IKBake.Captured> entry : before.entrySet()) {
               String bonex = entry.getKey();
               IKBake.Captured fk = entry.getValue();
               RigBone rig = model.model.getBone(bonex);
               Quaternionf solved = rig.evaluatedRotation();
               Quaternionf delta = new Quaternionf(fk.evaluated()).conjugate().mul(solved);
               if (IKBake.turn(delta) > 1.0E-4F) {
                  moved.add(bonex);
               }

               PoseTransform value = this.trackValue(bonex, ticks);
               IKBake.applyDelta(value, pose.get(bonex), fk, delta, solved);
               Vector3f offset = rig.getOffset();
               if (offset != null && offset.lengthSquared() > 9.999999E-9F) {
                  if (rig.usesWorldStretchOffset() && frames == null) {
                     frames = new HashMap<>();
                     ModelPivotFrames.collect(model.model, bones, frames, null);
                  }

                  Vector3f shift = IKBake.stretchTranslate(rig, offset, frames);
                  if (shift != null) {
                     value.translate.add(shift);
                     moved.add(bonex);
                  }
               }

               keys.get(bonex).add(new IKBake.Keyed((float)ticks, value));
            }
         }

         root.unapplyStates();
      }

      private void applyTracks(Replay other, int tick) {
         IEntity entity = this.entities.get(other.getId());
         Form root = entity == null ? null : entity.getForm();
         if (root != null) {
            TrackBehaviours.clearOverrides(root);
            other.properties.apply(TrackContext.frame(root, 0.0F, this.anchors), (float)other.getTick(tick), 1.0F);
         }
      }

      private Matrix4f entityWorld() {
         if (this.replay.relative.get()) {
            Vector3d origin = this.replay.getRelativeOrigin();
            return FilmMatrices.getMatrixForRenderWithRotation(this.entity, origin.x, origin.y, origin.z, 0.0F);
         } else {
            Matrix4f base = FilmMatrices.getMatrixForRenderWithRotation(this.entity, 0.0, 0.0, 0.0, 0.0F);
            Pair<Matrix4f, Float> pair = FilmMatrices.getTotalMatrix(
               this.entities, this.entity.getForm().anchor.get(), base, 0.0, 0.0, 0.0, 0.0F, 0, false, null
            );
            return pair.a != null ? pair.a : base;
         }
      }

      private PoseTransform trackValue(String bone, int tick) {
         KeyframeChannel<PoseTransform> channel = this.replay.properties.get(TrackId.bone("", bone));
         KeyframeSegment<PoseTransform> segment = channel == null ? null : channel.find((float)tick);
         return segment == null ? new PoseTransform() : segment.createInterpolated();
      }
   }
}
