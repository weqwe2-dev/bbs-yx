package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.integration.access.bbs.UIReplayPropertiesPovAccess;
import Glaxium.POV.replay.ReplayPovAccess;
import java.util.function.Consumer;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplayPropertiesPanel;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.forms.UINestedEdit;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIReplayPropertiesPanel.class},
   remap = false
)
public abstract class UIReplayPropertiesPovMixin implements UIReplayPropertiesPovAccess {
   @Shadow
   @Final
   private UIFilmPanel filmPanel;
   @Shadow
   public UIElement properties;
   @Shadow
   public UITextbox nameTag;
   @Shadow
   private Replay replay;
   @Unique
   private UINestedEdit bbsPov$povPickEdit;
   @Unique
   private UIToggle bbsPov$povHardcoreLook;
   @Unique
   private UIToggle bbsPov$povCameraShake;

   @Shadow
   private void edit(Consumer<Replay> var1) {
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsPov$init(UIFilmPanel var1, CallbackInfo var2) {
      this.bbsPov$povPickEdit = new UINestedEdit(var1x -> {
         if (!var1x) {
            this.bbsPov$pickBaseForm();
         } else {
            this.bbsPov$openHandEditor();
         }
      });
      if (this.bbsPov$povPickEdit.pick != null) {
         this.bbsPov$povPickEdit.pick.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_PICK_FORM);
      }

      if (this.bbsPov$povPickEdit.edit != null) {
         this.bbsPov$povPickEdit.edit.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_EDIT_FORM);
         this.bbsPov$povPickEdit.edit.setEnabled(true);
      }

      this.bbsPov$povHardcoreLook = new UIToggle(IKey.constant("Hardcore look"), var1x -> this.edit(var1xx -> {
            if (var1xx instanceof ReplayPovAccess var2x) {
               var2x.bbsPov$getHardcoreLook().set(Boolean.valueOf(var1x.getValue()));
            }
         }));
      this.bbsPov$povHardcoreLook.tooltip(IKey.constant("Show that replay's actual head bone position in POV Camera mode"));
      this.bbsPov$povHardcoreLook.valueBinding(() -> {
         if (this.replay instanceof ReplayPovAccess var2x) {
            this.bbsPov$povHardcoreLook.setValue(var2x.bbsPov$getHardcoreLook().get());
         }
      });
      this.bbsPov$povCameraShake = new UIToggle(IKey.constant("Camera shake"), var1x -> this.edit(var1xx -> {
            if (var1xx instanceof ReplayPovAccess var2x) {
               var2x.bbsPov$getCameraShake().set(Boolean.valueOf(var1x.getValue()));
            }
         }));
      this.bbsPov$povCameraShake.tooltip(IKey.constant("Show baked Camera Shake for this replay in POV Camera mode"));
      this.bbsPov$povCameraShake.valueBinding(() -> {
         if (this.replay instanceof ReplayPovAccess var2x) {
            this.bbsPov$povCameraShake.setValue(var2x.bbsPov$getCameraShake().get());
         }
      });
      UISection var3 = new UISection(IKey.constant("POV"));
      var3.fields.add(this.bbsPov$povPickEdit);
      var3.fields.add(this.bbsPov$povHardcoreLook);
      var3.fields.add(this.bbsPov$povCameraShake);
      var3.setExpanded(false);
      this.properties.addAfter(this.nameTag, var3);
   }

   @Inject(
      method = {"setReplay"},
      at = {@At("TAIL")}
   )
   private void bbsPov$setReplay(Replay var1, CallbackInfo var2) {
      if (this.bbsPov$povPickEdit != null) {
         label28: {
            if (var1 != null) {
               ReplayKeyframes var3 = var1.keyframes;
               if (var1.keyframes instanceof ReplayKeyframesPovAccess) {
                  ReplayKeyframesPovAccess var4 = (ReplayKeyframesPovAccess)var3;
                  RecordedHandData var5 = var4.bbsPov$getHand();
                  Form var6 = var5 != null && var5.baseForm.get() != null ? var5.baseForm.get() : var1.form.get();
                  this.bbsPov$povPickEdit.setForm(var6);
                  break label28;
               }
            }

            if (var1 != null) {
               this.bbsPov$povPickEdit.setForm(var1.form.get());
            } else {
               this.bbsPov$povPickEdit.setForm(null);
            }
         }

         if (this.bbsPov$povPickEdit.edit != null) {
            this.bbsPov$povPickEdit.edit.setEnabled(true);
         }
      }
   }

   @Override
   public void bbsPov$setPovMode(boolean var1) {
   }

   @Unique
   private void bbsPov$pickBaseForm() {
      Replay var2 = this.replay != null ? this.replay : (this.filmPanel.replayEditor != null ? this.filmPanel.replayEditor.getReplay() : null);
      if (var2 != null) {
         if (var2.keyframes instanceof ReplayKeyframesPovAccess var4) {
            RecordedHandData var5 = var4.bbsPov$getHand();
            if (var5 != null) {
               Form var6 = var5.baseForm.get();
               if (var6 == null) {
                  var6 = var2.form.get();
               }

               Object var7 = this.filmPanel;
               if (this.filmPanel.getRoot() != null) {
                  var7 = this.filmPanel.getParentContainer();
               }

               UIFormPalette var1;
               if ((var1 = UIFormPalette.open((UIElement)var7, false, var6, var3 -> {
                  Form var7x = var3 == null ? null : FormUtils.copy(var3);
                  var5.baseForm.set(var7x);
                  if (this.bbsPov$povPickEdit != null) {
                     this.bbsPov$povPickEdit.setForm(var7x);
                     if (this.bbsPov$povPickEdit.edit != null) {
                        this.bbsPov$povPickEdit.edit.setEnabled(true);
                     }
                  }

                  UIFilmPanel var6x = this.filmPanel;
                  UIFilmPanelPovAccess var4x;
                  UIPovEditor var5x;
                  if (this.filmPanel instanceof UIFilmPanelPovAccess && (var5x = (var4x = (UIFilmPanelPovAccess)var6x).bbsPov$getEditor()) != null) {
                     var5x.reloadHandModel();
                  }

                  if (this.filmPanel.replayEditor != null && this.filmPanel.replayEditor.replaysList != null) {
                     this.filmPanel.replayEditor.replaysList.replays.update();
                     this.filmPanel.replayEditor.replaysList.setBodyPartsReplay(var2, "");
                  }
               })) != null) {
                  var1.updatable();
               }
            }
         }
      }
   }

   @Unique
   private void bbsPov$openHandEditor() {
      Replay var2 = this.replay != null ? this.replay : (this.filmPanel.replayEditor != null ? this.filmPanel.replayEditor.getReplay() : null);
      RecordedHandData var3 = null;
      if (var2 != null) {
         ReplayKeyframes var1 = var2.keyframes;
         if (var2.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var4 = (ReplayKeyframesPovAccess)var1;
            var3 = var4.bbsPov$getHand();
         }
      }

      UIPovHandEditor.open(this.filmPanel, var2, var3);
   }
}
