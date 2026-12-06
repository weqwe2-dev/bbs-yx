package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import java.util.List;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.Transform;

public final class MenuPovActionClip extends PovActionClip {
   public final KeyframeChannel<String> state = this.channel("state", KeyframeFactories.STRING);
   public final KeyframeChannel<Transform> cursorLayout = this.channel("cursor_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Boolean> cursorVisible = this.channel("cursor_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<String> deathMessage = this.channel("death_message", KeyframeFactories.STRING);
   public final KeyframeChannel<String> score = this.channel("score", KeyframeFactories.STRING);
   public final KeyframeChannel<Float> bgOpacity = this.channel("bg_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> opacity = this.channel("opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> buttonsActive = this.channel("buttons_active", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> leaveBed = this.channel("leave_bed", KeyframeFactories.BOOLEAN);

   @Override
   public PovActionType getActionType() {
      return PovActionType.MENU;
   }

   public String resolveType() {
      return this.state.isEmpty() ? "game_menu" : this.state.get(0).getValue();
   }

   @Override
   public void normalize() {
      super.normalize();
      clamp(this.bgOpacity, 0.0F, 1.0F);
      clamp(this.opacity, 0.0F, 1.0F);
   }

   public void ensureBakingBounds() {
      float var1 = (float)this.duration.get().intValue();
      padChannel(this.state, var1);
      padChannel(this.cursorLayout, var1);
      padChannel(this.cursorVisible, var1);
      padChannel(this.deathMessage, var1);
      padChannel(this.score, var1);
      padChannel(this.bgOpacity, var1, true);
      padChannel(this.opacity, var1, false);
      padChannel(this.buttonsActive, var1, true);
      padChannel(this.leaveBed, var1, true);
      linear(this.opacity);
   }

   private static <T> void padChannel(KeyframeChannel<T> var0, float var1) {
      padChannel(var0, var1, true);
   }

   private static <T> void padChannel(KeyframeChannel<T> var0, float var1, boolean var2) {
      if (var0 != null && !var0.isEmpty() && !(var1 <= 0.0F)) {
         List var3 = var0.getKeyframes();
         Keyframe var4 = (Keyframe)var3.get(0);
         Keyframe var5 = (Keyframe)var3.get(var3.size() - 1);
         if (var4.getTick() > 0.0F) {
            var0.insert(0.0F, var4.getValue());
         }

         if (var5.getTick() < var1) {
            var0.insert(var1, var5.getValue());
         }

         if (var2) {
            constant(var0);
         }
      }
   }

   @Override
   protected Clip create() {
      return new MenuPovActionClip();
   }
}
