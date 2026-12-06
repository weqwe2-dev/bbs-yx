package mchorse.bbs_mod.ui.framework;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.TextureManager;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class UIRenderingContext {
   public Batcher2D batcher;
   private List<Runnable> runnables = new ArrayList<>();

   public UIRenderingContext(class_332 context) {
      this.batcher = new Batcher2D(context);
   }

   public TextureManager getTextures() {
      return BBSModClient.getTextures();
   }

   public void postRunnable(Runnable runnable) {
      this.runnables.add(runnable);
   }

   public void executeRunnables() {
      for (Runnable runnable : this.runnables) {
         runnable.run();
      }

      this.runnables.clear();
   }
}
