package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.PovActionClip;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.clips.UIClip;

public class UIPovActionClip<T extends PovActionClip> extends UIClip<T> {
   public UIPovActionClip(T var1, IUIClipsDelegate var2) {
      super((T)var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
   }

   @Override
   protected void addEnvelopes() {
   }

   @Override
   public void fillData() {
      super.fillData();
   }
}
