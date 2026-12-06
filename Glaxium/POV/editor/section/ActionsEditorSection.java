package Glaxium.POV.editor.section;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.editor.UIPovEditor;

public final class ActionsEditorSection implements PovEditorSection {
   public static final ActionsEditorSection INSTANCE = new ActionsEditorSection();

   private ActionsEditorSection() {
   }

   @Override
   public void fillSheets(UIPovEditor var1, boolean var2) {
      RecordedPovActions var3 = var1.getActions();
      var1.actionTimeline.setClips(var3);
   }
}
