package mchorse.bbs_mod.ui.film.utils;

import java.util.HashSet;
import java.util.Set;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.forms.editors.UIFormUndoHandler;
import mchorse.bbs_mod.utils.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFilmUndoHandler extends UIFormUndoHandler {
   private Timer actionsTimer = new Timer(100L);
   private Set<BaseValue> syncData = new HashSet<>();

   public UIFilmUndoHandler(UIFilmPanel panel) {
      super(panel);
   }

   @Override
   public void handlePreValues(BaseValue baseValue, int flag) {
      if (!baseValue.getPath().getLast().equals("time_spent_active")) {
         if (!baseValue.getPath().getLast().equals("expanded") || !baseValue.getPath().strings.contains("replay_categories")) {
            super.handlePreValues(baseValue, flag);
         }
      }
   }

   @Override
   protected void handleValue(BaseValue value) {
      super.handleValue(value);
      if (value.isSynced()) {
         this.syncData.add(value);
         this.actionsTimer.mark();
      }
   }

   @Override
   protected void handleTimers() {
      super.handleTimers();
      if (this.actionsTimer.checkReset()) {
         for (BaseValue syncData : this.syncData) {
            ClientNetwork.sendSyncData(((UIFilmPanel)this.uiElement).getData().getId(), syncData);
         }

         this.syncData.clear();
      }
   }
}
