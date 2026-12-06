package Glaxium.POV.editor.section;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.replay.PovReplaySettings;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.FormProperties;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.utils.Pair;

public final class BodyPartEditorSection implements PovEditorSection {
   public static final BodyPartEditorSection INSTANCE = new BodyPartEditorSection();

   private BodyPartEditorSection() {
   }

   @Override
   public void fillSheets(UIPovEditor var1, boolean var2) {
      Replay var3 = var1.getReplay();
      if (var3 != null) {
         if (var3.keyframes instanceof ReplayKeyframesPovAccess var5) {
            RecordedHandData var6 = var5.bbsPov$getHand();
            ModelForm var7 = this.root(var6);
            if (var6 != null && var7 != null) {
               RecordedHandData.ensureOverlays(var7);
               this.enableBoneTracks(var7);
               String var9 = var1.getSelectedBodyPart();
               Object var8;
               if (var9 != null && !var9.isBlank()) {
                  var8 = TrackCatalog.forPart(var7, var6.bodyPartTracks, var9);
               } else {
                  var8 = new ArrayList();
                  collectAllPartDescriptors(var7, var7, var6.bodyPartTracks, (List<TrackDescriptor>)var8);
               }

               ArrayList var10 = new ArrayList();
               UIReplaysEditorUtils.buildSheets((List<TrackDescriptor>)var8, var10);

               for (UIKeyframeSheet var12 : var10) {
                  var1.addPendingSheet(var12);
               }
            }
         }
      }
   }

   private void enableBoneTracks(Form var1) {
      if (var1 != null) {
         if (var1 instanceof ModelForm var2) {
            var2.boneTracks.set(Boolean.valueOf(true));
         }

         for (BodyPart var3 : var1.parts.getAllTyped()) {
            if (var3 != null && var3.getForm() != null) {
               this.enableBoneTracks(var3.getForm());
            }
         }
      }
   }

   public static void collectAllPartDescriptors(Form var0, Form var1, FormProperties var2, List<TrackDescriptor> var3) {
      if (var1 != null) {
         for (BodyPart var5 : var1.parts.getAllTyped()) {
            if (var5 != null && var5.getForm() != null) {
               var3.addAll(TrackCatalog.forPart(var0, var2, FormUtils.getPath(var5.getForm())));
               collectAllPartDescriptors(var0, var5.getForm(), var2, var3);
            }
         }
      }
   }

   public boolean pick(UIPovEditor var1, UIContext var2) {
      if (var2.mouseButton != 0) {
         return false;
      } else {
         String var4 = PovHandPicking.getPickedBone();
         Form var5 = PovHandPicking.getPickedForm();
         if (var5 == null) {
            int var7 = PovHandPicking.getPickedBodyPart();
            if (var7 < 0) {
               return false;
            }

            Replay var8 = var1.getReplay();
            if (var8 == null) {
               return false;
            }

            ReplayKeyframes var6 = var8.keyframes;
            if (!(var8.keyframes instanceof ReplayKeyframesPovAccess)) {
               return false;
            }

            ReplayKeyframesPovAccess var9 = (ReplayKeyframesPovAccess)var6;
            RecordedHandData var10 = var9.bbsPov$getHand();
            ModelForm var11 = this.root(var10);
            if (var10 == null || var11 == null) {
               return false;
            }

            List var12 = var11.parts.getAllTyped();
            if (var7 >= var12.size()) {
               return false;
            }

            BodyPart var13 = (BodyPart)var12.get(var7);
            if (var13 != null) {
               var5 = var13.getForm();
            }
         }

         if (var5 == null) {
            return false;
         } else {
            Film var14 = var1.getFilmPanel().getData();
            if (var14 != null) {
               Form var15 = FormUtils.getRoot(var5);

               for (Replay var17 : var14.replays.getList()) {
                  if (var17 != null && var17.form.get() != null) {
                     Form var18 = FormUtils.getRoot(var17.form.get());
                     if (var17.form.get() == var15 || var18 == var15) {
                        if (var1.getReplay() != var17 && var1.getFilmPanel().replayEditor != null) {
                           var1.getFilmPanel().replayEditor.setReplay(var17);
                        }
                        break;
                     }
                  }
               }
            }

            String var3;
            if ((var3 = FormUtils.getPath(var5)) != null && !var3.isBlank() && !var3.equals(var1.getSelectedBodyPart())) {
               var1.selectBodyPart(var3);
            }

            UIReplaysEditorUtils.pickForm(var1.keyframeEditor, var1.getFilmPanel(), var5, var4, false);
            return true;
         }
      }
   }

   public ModelForm root(RecordedHandData var1) {
      Form var4;
      if (var1 != null && var1.baseForm.get() != null && (var4 = FormUtils.getRoot(var1.baseForm.get())) instanceof ModelForm) {
         return (ModelForm)var4;
      } else {
         UIFilmPanel var5 = PovReplaySettings.getFilmPanel();
         Form var2;
         Form var3;
         return var5 != null
               && var5.replayEditor != null
               && var5.replayEditor.getReplay() != null
               && (var3 = var5.replayEditor.getReplay().form.get()) != null
               && (var2 = FormUtils.getRoot(var3)) instanceof ModelForm
            ? (ModelForm)var2
            : null;
      }
   }

   public String gizmoBone(UIPovEditor var1) {
      Pair var2 = var1.keyframeEditor.getBone();
      String var3 = var1.getSelectedBodyPart();
      if (var2 != null && var2.a != null && !((String)var2.a).isBlank()) {
         String var4 = (String)var2.a;
         if (var3 != null && !var3.isBlank()) {
            if (var4.equals(var3) || var4.startsWith(var3 + "/")) {
               return var4;
            }

            if (!var4.contains("/")) {
               return var3 + "/" + var4;
            }
         }

         return var4;
      } else {
         return var3 != null && !var3.isBlank() ? var3 : null;
      }
   }
}
