package mchorse.bbs_mod.settings.values.ui;

public class ValueIKDebug extends ValueModelDebug {
   public final ValueDebugElement tip = this.element("tip", false, 5088255, 0.1F, 4);
   public final ValueDebugElement target = this.element("target", 16777215, 0.15F, 2);
   public final ValueDebugElement pole = this.element("pole", 16747558, 0.05F, 1);

   public ValueIKDebug(String id) {
      super(id, false, 15133682, 0.05F, false, 15133682, 0.07F);
   }
}
