package mchorse.bbs_mod.film.replays.tracks.behaviours;

import java.util.Map;
import mchorse.bbs_mod.film.replays.tracks.AnchorResolver;
import mchorse.bbs_mod.film.replays.tracks.TrackBehaviour;
import mchorse.bbs_mod.film.replays.tracks.TrackContext;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import org.joml.Vector3f;

public class TargetTrack implements TrackBehaviour {
   private final TrackKind kind;

   public TargetTrack(TrackKind kind) {
      this.kind = kind;
   }

   @Override
   public IKeyframeFactory factory(TrackId track) {
      return KeyframeFactories.ANCHOR;
   }

   @Override
   public void apply(TrackContext context, TrackId track, KeyframeChannel channel, float tick, float blend) {
      if (context.solvers()) {
         AnchorResolver anchors = context.anchors();
         if (anchors != null && FormUtils.getForm(context.root(), track.formPath()) instanceof ModelForm modelForm) {
            KeyframeSegment<?> segment = channel.find(tick);
            if (segment != null && segment.createInterpolated() instanceof Anchor anchor) {
               float weight;
               Anchor bound;
               if (anchor.previous != null && anchor.isFadeIn()) {
                  bound = anchor.copy();
                  weight = anchor.x;
               } else if (anchor.previous != null && anchor.isFadeOut()) {
                  bound = anchor.previous;
                  weight = 1.0F - anchor.x;
               } else {
                  bound = anchor;
                  weight = 1.0F;
               }

               if (!(weight <= 0.0F) && bound.replay != "") {
                  Vector3f position = anchors.resolve(bound, context.transition());
                  if (position != null) {
                     this.positions(modelForm).computeIfAbsent(track.subject(), k -> new Vector3f()).set(position);
                     this.weights(modelForm).put(track.subject(), weight);
                  }
               }
            }
         }
      }
   }

   @Override
   public void clear(ModelForm form) {
      this.positions(form).clear();
      this.weights(form).clear();
   }

   private Map<String, Vector3f> positions(ModelForm form) {
      return switch (this.kind) {
         case IK_TARGET -> form.ikTargetOverrides;
         case POLE_TARGET -> form.poleTargetOverrides;
         default -> form.physicsTargetOverrides;
      };
   }

   private Map<String, Float> weights(ModelForm form) {
      return switch (this.kind) {
         case IK_TARGET -> form.ikTargetWeights;
         case POLE_TARGET -> form.poleTargetWeights;
         default -> form.physicsTargetWeights;
      };
   }
}
