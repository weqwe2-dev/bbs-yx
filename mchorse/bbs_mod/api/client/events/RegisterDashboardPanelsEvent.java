package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterDashboardPanelsEvent {
   public final UIDashboard dashboard;

   public RegisterDashboardPanelsEvent(UIDashboard dashboard) {
      this.dashboard = dashboard;
   }
}
