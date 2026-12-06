package mchorse.bbs_mod.film.replays.tracks;

import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;

public interface TrackBehaviour {
   default IKeyframeFactory factory(TrackId track) {
      return null;
   }

   void apply(TrackContext var1, TrackId var2, KeyframeChannel var3, float var4, float var5);

   default void reset(Form root, TrackId track) {
   }

   default void clear(ModelForm form) {
   }
}
