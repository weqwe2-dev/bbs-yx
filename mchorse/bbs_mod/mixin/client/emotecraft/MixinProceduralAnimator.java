package mchorse.bbs_mod.mixin.client.emotecraft;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.IModelInstance;
import mchorse.bbs_mod.cubic.animation.ActionConfig;
import mchorse.bbs_mod.cubic.animation.ActionPlayback;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.cubic.animation.ProceduralAnimator;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.animation.Animations;
import mchorse.bbs_mod.emotecraft.EmoteLibrary;
import mchorse.bbs_mod.forms.entities.IEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ProceduralAnimator.class})
public abstract class MixinProceduralAnimator {
   @Shadow
   public ActionPlayback basePre;
   @Shadow
   public ActionPlayback basePost;
   @Shadow
   private IModelInstance model;
   @Unique
   private ActionPlayback customIdle;
   @Unique
   private ActionPlayback lastCustomIdle;
   @Unique
   private IModelInstance lastSetupModel;
   @Unique
   private final List<ActionPlayback> oneShotAnimations = new ArrayList<>();

   @Shadow
   public abstract ActionPlayback createAction(ActionPlayback var1, ActionConfig var2, boolean var3);

   @Inject(
      method = {"getActions()Ljava/util/List;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetActions(CallbackInfoReturnable<List<String>> var1) {
      var1.setReturnValue(Arrays.asList("idle", "base_pre", "base_post"));
   }

   @Inject(
      method = {"setup(Lmchorse/bbs_mod/cubic/IModelInstance;Lmchorse/bbs_mod/cubic/animation/ActionsConfig;Z)V"},
      at = {@At("TAIL")}
   )
   private void onSetup(IModelInstance var1, ActionsConfig var2, boolean var3, CallbackInfo var4) {
      if (var1 != null && var2 != null) {
         if (this.lastSetupModel != var1) {
            this.lastCustomIdle = null;
            this.oneShotAnimations.clear();
            this.lastSetupModel = var1;
         }

         ActionPlayback var5 = this.customIdle;
         ActionPlayback var6 = this.createAction(var5, var2.getConfig("idle"), true);
         if (var5 != null && var6 != var5) {
            if (var5.config == null || !(var5.config.fade > 0.0F)) {
               var5.stopFade();
            } else if (!var5.isFadingModeOut()) {
               var5.fadeOut();
            }

            if (var6 != null) {
               this.lastCustomIdle = var5;
               if (var6.config != null && var6.config.fade > 0.0F) {
                  var6.fadeIn();
               }
            } else {
               this.oneShotAnimations.remove(var5);
               this.oneShotAnimations.add(0, var5);
               this.lastCustomIdle = null;
            }
         } else if (var6 == null) {
            this.lastCustomIdle = null;
         }

         this.customIdle = var6;
      } else {
         this.customIdle = null;
         this.lastCustomIdle = null;
         this.oneShotAnimations.clear();
         this.lastSetupModel = var1;
      }
   }

   @Inject(
      method = {"update(Lmchorse/bbs_mod/forms/entities/IEntity;)V"},
      at = {@At("TAIL")}
   )
   private void onUpdate(IEntity var1, CallbackInfo var2) {
      if (this.lastCustomIdle != null) {
         this.lastCustomIdle.update();
         if (this.lastCustomIdle.finishedFading() && this.lastCustomIdle.isFadingModeOut()) {
            this.lastCustomIdle = null;
         }
      }

      if (this.customIdle != null) {
         this.customIdle.update();
         if (this.customIdle.finishedFading() && this.customIdle.isFadingModeOut()) {
            this.customIdle = null;
         }
      }

      Iterator var3 = this.oneShotAnimations.iterator();

      while (var3.hasNext()) {
         ActionPlayback var4 = (ActionPlayback)var3.next();
         var4.update();
         if (var4.finishedFading() && var4.isFadingModeOut()) {
            var3.remove();
         }
      }
   }

   @Inject(
      method = {"applyActions(Lmchorse/bbs_mod/forms/entities/IEntity;Lmchorse/bbs_mod/cubic/IModelInstance;F)V"},
      at = {@At(
         value = "FIELD",
         target = "Lmchorse/bbs_mod/cubic/animation/ProceduralAnimator;basePost:Lmchorse/bbs_mod/cubic/animation/ActionPlayback;",
         opcode = 180,
         ordinal = 0
      )}
   )
   private void onApplyActionsBeforeBasePost(IEntity var1, IModelInstance var2, float var3, CallbackInfo var4) {
      IModel var5 = var2 != null ? var2.getModel() : null;
      if (var5 != null) {
         if (this.lastCustomIdle != null && this.customIdle != null && this.customIdle.isFading()) {
            float var6 = this.lastCustomIdle.isFading() ? this.lastCustomIdle.getFadeFactor(var3) : 1.0F;
            if (var6 > 0.0F) {
               this.lastCustomIdle.apply(var1, var5, var3, var6, true);
            }
         }

         if (this.customIdle != null) {
            float var9 = this.customIdle.isFading() ? this.customIdle.getFadeFactor(var3) : 1.0F;
            if (var9 > 0.0F) {
               this.customIdle.apply(var1, var5, var3, var9, true);
            }
         }

         for (ActionPlayback var7 : this.oneShotAnimations) {
            float var8 = var7.isFading() ? var7.getFadeFactor(var3) : 1.0F;
            if (var8 > 0.0F) {
               var7.apply(var1, var5, var3, var8, true);
            }
         }
      }
   }

   @Inject(
      method = {"playAnimation(Ljava/lang/String;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onPlayAnimation(String var1, CallbackInfo var2) {
      if (this.model != null && var1 != null && !var1.isEmpty()) {
         Animations var3 = this.model.getAnimations();
         if (var3 != null) {
            Animation var4 = var3.get(var1);
            if (var4 != null) {
               for (ActionPlayback var6 : this.oneShotAnimations) {
                  if (var6.config == null || !(var6.config.fade > 0.0F)) {
                     var6.stopFade();
                     var6.playing = false;
                  } else if (!var6.isFadingModeOut()) {
                     var6.fadeOut();
                  }
               }

               this.oneShotAnimations.removeIf(var1x -> !var1x.playing || var1x.action == var4);
               ActionConfig var8 = new ActionConfig(var1);
               boolean var9 = EmoteLibrary.isLooped(var1);
               var8.loop = var9;
               var8.tick = var9 ? EmoteLibrary.getLoopReturnTick(var1) : 0;
               ActionPlayback var7 = new ActionPlayback(var4, var8, var9, 1);
               if (var8.fade > 0.0F) {
                  var7.fadeIn();
               }

               this.oneShotAnimations.add(var7);
               var2.cancel();
            }
         }
      }
   }
}
