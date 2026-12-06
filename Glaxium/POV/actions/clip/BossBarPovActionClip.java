package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.bossbar.BossBarLooks;
import Glaxium.POV.actions.bossbar.BossBarTypeEntry;
import java.util.List;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public final class BossBarPovActionClip extends PovActionClip {
   public final KeyframeChannel<String> state = this.channel("state", KeyframeFactories.STRING);
   public final KeyframeChannel<String> name = this.channel("name", KeyframeFactories.STRING);
   public final KeyframeChannel<Float> percent = this.channel("percent", KeyframeFactories.FLOAT);
   public final KeyframeChannel<String> color = this.channel("color", KeyframeFactories.STRING);
   public final KeyframeChannel<String> style = this.channel("style", KeyframeFactories.STRING);

   public BossBarPovActionClip() {
      this.ensureDefaults();
   }

   @Override
   public PovActionType getActionType() {
      return PovActionType.BOSS_BARS;
   }

   public String resolveType() {
      BossBarTypeEntry var1 = BossBarTypeEntry.findById(this.state.isEmpty() ? "" : this.state.get(0).getValue());
      return var1 == null ? BossBarTypeEntry.DRAGON.id : var1.id;
   }

   public void applyTypeDefaults(BossBarTypeEntry var1) {
      if (var1 == null) {
         var1 = BossBarTypeEntry.DRAGON;
      }

      setConstant(this.state, var1.id);
      setConstant(this.name, var1.defaultTitle);
      setConstant(this.color, var1.defaultColor);
      setConstant(this.style, var1.defaultStyle);
      if (this.percent.isEmpty()) {
         this.percent.insert(0.0F, 1.0F);
      }
   }

   public void ensureDefaults() {
      if (this.state.isEmpty()) {
         this.applyTypeDefaults(BossBarTypeEntry.DRAGON);
      }

      if (this.name.isEmpty()) {
         this.name.insert(0.0F, BossBarTypeEntry.DRAGON.defaultTitle);
      }

      if (this.percent.isEmpty()) {
         this.percent.insert(0.0F, 1.0F);
      }

      if (this.color.isEmpty()) {
         this.color.insert(0.0F, BossBarTypeEntry.DRAGON.defaultColor);
      }

      if (this.style.isEmpty()) {
         this.style.insert(0.0F, BossBarTypeEntry.DRAGON.defaultStyle);
      }
   }

   @Override
   public void normalize() {
      super.normalize();
      this.ensureDefaults();
      clamp(this.percent, 0.0F, 1.0F);

      for (Keyframe var2 : this.color.getKeyframes()) {
         var2.setValue(BossBarLooks.COLORS[BossBarLooks.colorIndex((String)var2.getValue())]);
      }

      for (Keyframe var4 : this.style.getKeyframes()) {
         var4.setValue(BossBarLooks.STYLES[BossBarLooks.styleIndex((String)var4.getValue())]);
      }
   }

   public void ensureBakingBounds() {
      float var1 = (float)this.duration.get().intValue();
      padChannel(this.state, var1, true);
      padChannel(this.name, var1, true);
      padChannel(this.percent, var1, false);
      padChannel(this.color, var1, true);
      padChannel(this.style, var1, true);
      linear(this.percent);
      constant(this.state);
      constant(this.name);
      constant(this.color);
      constant(this.style);
   }

   private static <T> void setConstant(KeyframeChannel<T> var0, T var1) {
      if (var0.isEmpty()) {
         var0.insert(0.0F, var1);
      } else {
         var0.get(0).setValue(var1);
      }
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
      return new BossBarPovActionClip();
   }
}
