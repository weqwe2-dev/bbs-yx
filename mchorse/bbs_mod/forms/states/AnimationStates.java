package mchorse.bbs_mod.forms.states;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.settings.values.core.ValueList;
import mchorse.bbs_mod.utils.CollectionUtils;

public class AnimationStates extends ValueList<AnimationState> {
   public AnimationStates(String id) {
      super(id);
   }

   public AnimationState getById(String triggerId) {
      for (AnimationState state : this.list) {
         if (state.id.get().equals(triggerId) || state.customId.get().equals(triggerId)) {
            return state;
         }
      }

      return null;
   }

   public AnimationState getMain() {
      for (AnimationState state : this.list) {
         if (state.main.get()) {
            return state;
         }
      }

      return null;
   }

   public AnimationState getMainRandom() {
      List<AnimationState> states = new ArrayList<>();

      for (AnimationState state : this.list) {
         if (state.main.get()) {
            states.add(state);
         }
      }

      if (!states.isEmpty()) {
         int index = (int)(Math.random() * (double)states.size());
         return CollectionUtils.getSafe(states, index);
      } else {
         return null;
      }
   }

   public AnimationState addState() {
      this.preNotify(1);
      AnimationState state = this.create(String.valueOf(this.list.size()));
      this.add(state);
      this.postNotify(1);
      return state;
   }

   public void removeState(int index) {
      this.preNotify(1);
      if (this.list.remove(index) != null) {
         this.sync();
      }

      this.postNotify(1);
   }

   public void cleanUp() {
      for (AnimationState state : this.list) {
         state.properties.cleanUp();
      }
   }

   protected AnimationState create(String id) {
      return new AnimationState(id);
   }
}
