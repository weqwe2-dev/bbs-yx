package mchorse.bbs_mod.settings.values.ui;

public class ValuePhysicsDebug extends ValueModelDebug {
   public final ValueDebugElement root = this.element("root", false, 16754732, 0.45F, 3);
   public final ValueDebugElement tip = this.element("tip", false, 5088255, 0.2F, 0);
   public final ValueDebugElement attach = this.element("attach", false, 3724940, 0.12F, 2);
   public final ValueDebugElement wind = this.line("wind", true, 9237247, 2.0F, 0.1F, 5.0F);

   public ValuePhysicsDebug(String id) {
      super(id, false, 15133682, 0.2F, true, 16777215, 0.12F);
   }
}
