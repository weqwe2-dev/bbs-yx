package mchorse.bbs_mod.mixin.client.emotecraft;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.animation.ActionConfig;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.emotecraft.EmoteLibrary;
import mchorse.bbs_mod.emotecraft.parser.EmotecraftParser;
import mchorse.bbs_mod.emotecraft.ui.IEmoteBrowserHost;
import mchorse.bbs_mod.emotecraft.ui.UIEmoteBrowser;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIStringList;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.pose.UIActionsConfigEditor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({UIActionsConfigEditor.class})
public abstract class MixinUIActionsConfigEditor extends UIElement implements IEmoteBrowserHost {
   @Shadow
   public UIStringList actions;
   @Shadow
   public UISearchList<String> animations;
   @Shadow
   public UIToggle loop;
   @Shadow
   public UITrackpad speed;
   @Shadow
   public UITrackpad fade;
   @Shadow
   public UITrackpad tick;
   @Shadow
   private ActionsConfig configs;
   @Shadow
   private ActionConfig config;
   @Shadow
   private Runnable preCallback;
   @Shadow
   private Runnable postCallback;
   @Unique
   private UIEmoteBrowser browser;
   @Unique
   private UIElement browserLabel;
   @Unique
   private UIElement modelSwitchRow;
   @Unique
   private ModelForm activeForm;
   @Unique
   private final Set<String> bbsMsInjectedListItems = new HashSet<>();
   @Unique
   private boolean bbsMsRefreshingModel;

   @Shadow
   private void callback(Runnable var1) {
      throw new AssertionError();
   }

   @Shadow
   private void pickAction(String var1, boolean var2) {
      throw new AssertionError();
   }

   @Inject(
      method = {"setConfigs(Lmchorse/bbs_mod/cubic/animation/ActionsConfig;Lmchorse/bbs_mod/forms/forms/ModelForm;)V"},
      at = {@At("HEAD")},
      require = 0
   )
   private void onSetConfigsHead(ActionsConfig var1, ModelForm var2, CallbackInfo var3) {
      this.injectModel(var2);
   }

   @Inject(
      method = {"setConfigs(Lmchorse/bbs_mod/cubic/animation/ActionsConfig;Ljava/util/Collection;Ljava/util/Collection;)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void onSetConfigsTail(ActionsConfig var1, Collection<String> var2, Collection<String> var3, CallbackInfo var4) {
      EmoteLibrary.registerHost(this);
      this.ensureDefaultActionsIfEmpty();
      this.mergeEmotesIntoAnimationsList();
      if (this.actions != null && !this.actions.getList().isEmpty()) {
         String var5 = this.actions.getCurrentFirst();
         if (this.config == null || var5 == null) {
            String var6 = this.actions.getList().contains("idle") ? "idle" : this.actions.getList().get(0);
            this.pickAction(var6, true);
         }
      }

      this.bbsMsEnsureBrowserMounted();
   }

   @Inject(
      method = {"pickAction(Ljava/lang/String;Z)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void onPickActionTail(String var1, boolean var2, CallbackInfo var3) {
      if (this.config != null
         && this.config.name != null
         && !this.config.name.isEmpty()
         && this.animations != null
         && this.animations.list != null
         && !this.animations.list.getList().contains(this.config.name)
         && EmoteLibrary.EMOTES.containsKey(this.config.name)) {
         this.mergeEmotesIntoAnimationsList();
      }

      if (this.browser != null) {
         this.browser.setCurrentEmote(this.config != null ? this.config.name : "");
      }
   }

   @Inject(
      method = {"lambda$new$1(Ljava/util/List;)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void onAnimationsPickTail(List<?> var1, CallbackInfo var2) {
      if (this.browser != null) {
         this.browser.setCurrentEmote(this.config != null ? this.config.name : "");
      }
   }

   @Unique
   @Override
   public void bbsMsEnsureBrowserMounted() {
      EmoteLibrary.registerHost(this);
      this.mergeEmotesIntoAnimationsList();
      if (this.browser == null) {
         UIActionsConfigEditor var1 = (UIActionsConfigEditor)this;
         this.browser = new UIEmoteBrowser(var1, this::applyEmote);
         this.browserLabel = UI.label(IKey.constant("BBS MS Emotes:")).marginTop(8);
         UIButton var2 = new UIButton(IKey.constant("Steve Bends"), var1x -> this.switchModel("player/steve_bends"));
         var2.h(18).tooltip(IKey.constant("Switch model to player/steve_bends (full limb bends support)"));
         UIButton var3 = new UIButton(IKey.constant("Alex Bends"), var1x -> this.switchModel("player/alex_bends"));
         var3.h(18).tooltip(IKey.constant("Switch model to player/alex_bends (slim limb bends support)"));
         UIButton var4 = new UIButton(IKey.constant("Steve 3D"), var1x -> this.switchModel("player/steve_bends_3d"));
         var4.h(18).tooltip(IKey.constant("Switch model to player/steve_bends_3d (3D layer with full limb bends)"));
         UIButton var5 = new UIButton(IKey.constant("Alex 3D"), var1x -> this.switchModel("player/alex_bends_3d"));
         var5.h(18).tooltip(IKey.constant("Switch model to player/alex_bends_3d (3D layer with slim limb bends)"));
         this.modelSwitchRow = UI.row(2, var2, var3, var4, var5);
      } else {
         this.browser.refreshEmotes();
      }

      boolean var6 = false;
      if (this.browserLabel.getParent() != this) {
         this.add(this.browserLabel);
         var6 = true;
      }

      if (this.modelSwitchRow.getParent() != this) {
         this.add(this.modelSwitchRow);
         var6 = true;
      }

      if (this.browser.getParent() != this) {
         this.add(this.browser);
         var6 = true;
      }

      this.browser.setCurrentEmote(this.config != null ? this.config.name : "");
      if (var6 && this.area.w > 0) {
         this.resize();
      }
   }

   @Unique
   @Override
   public void bbsMsOnEmotesReloaded() {
      this.injectModel(this.activeForm);
      this.mergeEmotesIntoAnimationsList();
      if (this.browser != null) {
         this.browser.refreshEmotes();
         this.browser.setCurrentEmote(this.config != null ? this.config.name : "");
      }
   }

   @Unique
   @Override
   public void bbsMsOnModelLoaded(ModelInstance var1) {
      if (!this.bbsMsRefreshingModel && this.activeForm != null && this.configs != null && var1 != null) {
         boolean var2 = Objects.equals(this.activeForm.model.get(), var1.id);
         if (!var2) {
            try {
               ModelFormRenderer var3 = (ModelFormRenderer)FormUtilsClient.getRenderer(this.activeForm);
               var2 = var3 != null && var3.getModel() == var1;
            } catch (Throwable var8) {
            }
         }

         if (var2) {
            this.bbsMsRefreshingModel = true;

            try {
               String var9 = this.actions != null ? this.actions.getCurrentFirst() : null;
               ((UIActionsConfigEditor)this).setConfigs(this.configs, this.activeForm);
               if (var9 != null && this.actions != null && this.actions.getList().contains(var9)) {
                  this.pickAction(var9, true);
               }
            } finally {
               this.bbsMsRefreshingModel = false;
            }
         }
      }
   }

   @Unique
   private void ensureDefaultActionsIfEmpty() {
      if (this.activeForm != null && this.actions != null) {
         if (this.actions.getList().isEmpty()) {
            this.actions.add(Arrays.asList("idle", "base_pre", "base_post"));
         } else if (!this.actions.getList().contains("idle")) {
            this.actions.add(Arrays.asList("idle"));
         }

         this.actions.sort();
         this.actions.update();
      }
   }

   @Unique
   private void injectModel(ModelForm var1) {
      this.activeForm = var1;
      EmoteLibrary.injectAllGlobal();
      if (var1 != null) {
         try {
            ModelFormRenderer var2 = (ModelFormRenderer)FormUtilsClient.getRenderer(var1);
            if (var2 != null) {
               ModelInstance var3 = var2.getModel();
               if (var3 != null && var3.animations != null) {
                  EmoteLibrary.injectAll(var3.animations);
               }
            }
         } catch (Throwable var4) {
         }
      }
   }

   @Unique
   private void mergeEmotesIntoAnimationsList() {
      if (this.animations != null && this.animations.list != null) {
         String var1 = UIKeys.GENERAL_NONE.get();
         List var2 = this.animations.list.getList();
         TreeSet var3 = new TreeSet();
         HashSet var4;
         synchronized (EmoteLibrary.class) {
            var4 = new HashSet<>(EmoteLibrary.EMOTES.keySet());
         }

         for (String var6 : var2) {
            if (var6 != null && !var6.isEmpty() && !var6.equals(var1) && (!this.bbsMsInjectedListItems.contains(var6) || var4.contains(var6))) {
               var3.add(var6);
            }
         }

         var3.addAll(var4);
         this.bbsMsInjectedListItems.clear();
         this.bbsMsInjectedListItems.addAll(var4);
         var2.clear();
         var2.add(var1);
         var2.addAll(var3);
         this.animations.list.update();
         if (this.config != null && this.config.name != null && !this.config.name.isEmpty()) {
            this.animations.list.setCurrentScroll(this.config.name);
         } else if (!var2.isEmpty()) {
            this.animations.list.setIndex(0);
         }
      }
   }

   @Unique
   private void applyEmote(String var1) {
      try {
         this.injectModel(this.activeForm);
         this.mergeEmotesIntoAnimationsList();
         String var2 = this.actions != null && this.actions.getCurrentFirst() != null
            ? this.actions.getCurrentFirst()
            : (this.actions != null && !this.actions.getList().isEmpty() ? this.actions.getList().get(0) : "idle");
         if (this.actions != null && (this.actions.getCurrentFirst() == null || !this.actions.getCurrentFirst().equals(var2))) {
            this.actions.setCurrent(var2);
         }

         if (this.config == null && var2 != null) {
            this.pickAction(var2, true);
         }

         if (this.config != null) {
            this.callback(this.preCallback);
            String var3 = var1 == null ? "" : var1;
            this.config.name = var3;
            EmotecraftParser.EmoteResult var4 = EmoteLibrary.getMetadata(var3);
            if (var4 != null) {
               this.config.loop = var4.isLooped;
               this.config.tick = var4.isLooped ? EmoteLibrary.getLoopReturnTick(var3) : 0;
               if (this.loop != null) {
                  this.loop.setValue(this.config.loop);
               }

               if (this.tick != null) {
                  this.tick.setValue((double)this.config.tick);
               }
            }

            if (this.animations != null && this.animations.list != null) {
               if (var3.isEmpty()) {
                  this.animations.list.setIndex(0);
               } else {
                  this.animations.list.setCurrentScroll(var3);
               }
            }

            this.callback(this.postCallback);
         }

         if (this.browser != null) {
            this.browser.setCurrentEmote(this.config != null ? this.config.name : "");
         }
      } catch (Throwable var5) {
      }
   }

   @Unique
   private void switchModel(String var1) {
      if (this.activeForm != null) {
         this.activeForm.model.set(var1);
         EmoteLibrary.injectAllGlobal();
         if (this.configs != null) {
            ((UIActionsConfigEditor)this).setConfigs(this.configs, this.activeForm);
         }
      }
   }
}
