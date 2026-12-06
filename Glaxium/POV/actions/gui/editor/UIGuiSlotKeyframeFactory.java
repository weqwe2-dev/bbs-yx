package Glaxium.POV.actions.gui.editor;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.film.UIClipsPanel;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIGuiSlotKeyframeFactory extends UIKeyframeFactory<Boolean> {
   private final UIGuiSlotEditor slotEditor;

   public UIGuiSlotKeyframeFactory(Keyframe<Boolean> var1, UIKeyframes var2) {
      super(var1, var2);
      this.scroll.removeAll();
      UIKeyframeSheet var4 = var2 != null && var2.getGraph() != null
         ? var2.getGraph().getSheet(var1)
         : (var2 != null && var2.getDopeSheet() != null ? var2.getDopeSheet().getSheet(var1) : null);
      String var5 = var4 == null ? "" : var4.id;
      UIFilmPanel var6 = PovReplaySettings.getFilmPanel();
      UIClipsPanel var7 = var6 != null ? var6.cameraEditor : null;
      BaseValue var8 = var1.getParent();
      GuiPovActionClip var9 = null;
      BaseValue var3;
      if (var8 != null && (var3 = var8.getParent()) instanceof GuiPovActionClip) {
         GuiPovActionClip var16;
         var9 = var16 = (GuiPovActionClip)var3;
      } else {
         Clip var15;
         if (var6 != null && var6.cameraEditor != null && (var15 = var6.cameraEditor.getClip()) instanceof GuiPovActionClip) {
            GuiPovActionClip var10;
            var9 = var10 = (GuiPovActionClip)var15;
         }
      }

      if (!"crafting_grid".equals(var5) && !"gui_slots".equals(var5)) {
         Replay var12 = null;
         UIFilmPanelPovAccess var19;
         if (var6 instanceof UIFilmPanelPovAccess && (var19 = (UIFilmPanelPovAccess)var6).bbsPov$getEditor() != null) {
            var12 = var19.bbsPov$getEditor().getReplay();
         } else if (var6 != null && var6.replayEditor != null) {
            var12 = var6.replayEditor.getReplay();
         }

         RecordedHudData var13 = null;
         if (var12 != null) {
            ReplayKeyframes var18 = var12.keyframes;
            if (var12.keyframes instanceof ReplayKeyframesPovAccess) {
               ReplayKeyframesPovAccess var14 = (ReplayKeyframesPovAccess)var18;
               var13 = var14.bbsPov$getHud();
            }
         }

         if (var13 != null && var6 != null) {
            this.slotEditor = new UIGuiSlotEditor(null, null);
            this.slotEditor.configure(var13.inventory, var13.inventoryAnchor, var1.getTick());
            this.scroll.add(this.slotEditor);
         } else {
            this.slotEditor = null;
         }
      } else if (var9 != null) {
         String var17 = var9.state.isEmpty() ? "inventory" : var9.state.get(0).getValue();
         UIGuiSlotEditor.Mode var11 = "crafting_grid".equals(var5) ? UIGuiSlotEditor.Mode.CRAFTING : UIGuiSlotEditor.Mode.GUI;
         this.slotEditor = new UIGuiSlotEditor(var9, var7);
         this.slotEditor.configure(var17, var11, var1.getTick());
         this.scroll.add(this.slotEditor);
      } else {
         this.slotEditor = null;
      }
   }
}
