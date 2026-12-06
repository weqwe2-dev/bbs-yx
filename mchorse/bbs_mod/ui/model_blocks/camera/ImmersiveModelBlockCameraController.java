package mchorse.bbs_mod.ui.model_blocks.camera;

import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.controller.ICameraController;
import mchorse.bbs_mod.ui.framework.elements.utils.UIModelRenderer;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;

@Environment(EnvType.CLIENT)
public class ImmersiveModelBlockCameraController implements ICameraController {
   private UIModelRenderer modelRenderer;
   private ModelBlockEntity modelBlock;

   public ImmersiveModelBlockCameraController(UIModelRenderer modelRenderer, ModelBlockEntity modelBlock) {
      this.modelRenderer = modelRenderer;
      this.modelBlock = modelBlock;
   }

   @Override
   public void setup(Camera camera, float transition) {
      UIModelRenderer renderer = this.modelRenderer;
      Transform transform = this.modelBlock.getProperties().getTransform();
      renderer.setupPosition();
      class_2338 pos = this.modelBlock.method_11016();
      camera.position
         .set(
            (double)((float)pos.method_10263() + transform.translate.x) + 0.5,
            (double)((float)pos.method_10264() + transform.translate.y),
            (double)((float)pos.method_10260() + transform.translate.z) + 0.5
         );
      camera.rotation.set(0.0F, 0.0F, 0.0F);
      Camera rendererCamera = renderer.camera;
      camera.position.add(rendererCamera.position);
      camera.rotation.add(rendererCamera.rotation);
      camera.fov = rendererCamera.fov;
   }

   @Override
   public int getPriority() {
      return 100500;
   }

   @Override
   public void update() {
   }
}
