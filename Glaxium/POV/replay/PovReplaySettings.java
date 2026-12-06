package Glaxium.POV.replay;

import java.lang.ref.WeakReference;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.controller.RunnerCameraController;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIScreen;

public final class PovReplaySettings {
   private static WeakReference<UIFilmPanel> lastFilmPanel = new WeakReference<>(null);

   private PovReplaySettings() {
   }

   public static boolean isOverlayEnabled(Replay var0) {
      ReplayPovAccess var1;
      return var0 instanceof ReplayPovAccess && (var1 = (ReplayPovAccess)var0).bbsPov$getOverlayEnabled().get();
   }

   public static boolean isCameraShakeEnabled(Replay var0) {
      ReplayPovAccess var1;
      return var0 instanceof ReplayPovAccess && (var1 = (ReplayPovAccess)var0).bbsPov$getCameraShake().get();
   }

   public static Replay getSelectedReplay() {
      UIFilmPanel var0 = getFilmPanel();
      return var0 == null ? null : var0.replayEditor.getReplay();
   }

   public static UIFilmPanel getFilmPanel() {
      if (UIScreen.getCurrentMenu() instanceof UIDashboard var2 && var2.getPanels().panel instanceof UIFilmPanel var4) {
         lastFilmPanel = new WeakReference<>(var4);
         return var4;
      }

      UIFilmPanel var0;
      return (var0 = lastFilmPanel.get()) != null && BBSModClient.getCameraController().getCurrent() instanceof RunnerCameraController ? var0 : null;
   }

   public static boolean isPovMode() {
      UIFilmPanel var0 = getFilmPanel();
      return var0 != null && var0.getController() != null && var0.getController().getPovMode() == 6;
   }
}
