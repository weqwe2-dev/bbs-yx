package mchorse.bbs_mod.api.client.events;

import java.util.Objects;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.film.FilmControllerContext;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class FormPoseEvents {
   public static final Event<FormPoseEvents.TransformPose> TRANSFORM = EventFactory.createArrayBacked(
      FormPoseEvents.TransformPose.class, listeners -> (form, transform, transition) -> {
            for (FormPoseEvents.TransformPose listener : listeners) {
               listener.apply(form, transform, transition);
            }
         }
   );
   public static final Event<FormPoseEvents.ParentFrame> PARENT_FRAME = EventFactory.createArrayBacked(
      FormPoseEvents.ParentFrame.class, listeners -> (form, entity, parent, path, transition) -> {
            for (FormPoseEvents.ParentFrame listener : listeners) {
               listener.capture(form, entity, parent, path, transition);
            }
         }
   );
   public static final Event<FormPoseEvents.ModelPose> MODEL_POSE = EventFactory.createArrayBacked(
      FormPoseEvents.ModelPose.class, listeners -> (form, entity, model, transition, base, pass) -> {
            for (FormPoseEvents.ModelPose listener : listeners) {
               listener.apply(form, entity, model, transition, base, pass);
            }
         }
   );
   public static final Event<FormPoseEvents.ChainClaim> CLAIM_CHAIN = EventFactory.createArrayBacked(
      FormPoseEvents.ChainClaim.class, listeners -> (form, model, bone) -> {
            for (FormPoseEvents.ChainClaim listener : listeners) {
               if (listener.claims(form, model, bone)) {
                  return true;
               }
            }

            return false;
         }
   );
   public static final Event<FormPoseEvents.PivotOffsets> PIVOT_OFFSETS = EventFactory.createArrayBacked(
      FormPoseEvents.PivotOffsets.class, listeners -> model -> {
            for (FormPoseEvents.PivotOffsets listener : listeners) {
               if (listener.include(model)) {
                  return true;
               }
            }

            return false;
         }
   );
   public static final Event<FormPoseEvents.ResolveAnchor> ANCHOR = EventFactory.createArrayBacked(FormPoseEvents.ResolveAnchor.class, listeners -> anchor -> {
         for (FormPoseEvents.ResolveAnchor listener : listeners) {
            anchor = Objects.requireNonNull(listener.resolve(anchor));
         }

         return anchor;
      });
   public static final Event<FormPoseEvents.ActorPrepare> ACTOR_BEFORE = EventFactory.createArrayBacked(
      FormPoseEvents.ActorPrepare.class, listeners -> context -> {
            for (FormPoseEvents.ActorPrepare listener : listeners) {
               listener.prepare(context);
            }
         }
   );

   private FormPoseEvents() {
   }

   @Environment(EnvType.CLIENT)
   public interface ActorPrepare {
      void prepare(FilmControllerContext var1);
   }

   @Environment(EnvType.CLIENT)
   public interface ChainClaim {
      boolean claims(ModelForm var1, IModel var2, FormBone var3);
   }

   @Environment(EnvType.CLIENT)
   public interface ModelPose {
      void apply(ModelForm var1, IEntity var2, ModelInstance var3, float var4, Matrix4f var5, FormPoseEvents.Pass var6);
   }

   @Environment(EnvType.CLIENT)
   public interface ParentFrame {
      void capture(Form var1, IEntity var2, Matrix4f var3, String var4, float var5);
   }

   @Environment(EnvType.CLIENT)
   public static enum Pass {
      RENDER,
      MATRICES;
   }

   @Environment(EnvType.CLIENT)
   public interface PivotOffsets {
      boolean include(IModel var1);
   }

   @Environment(EnvType.CLIENT)
   public interface ResolveAnchor {
      Anchor resolve(Anchor var1);
   }

   @Environment(EnvType.CLIENT)
   public interface TransformPose {
      void apply(Form var1, Transform var2, float var3);
   }
}
