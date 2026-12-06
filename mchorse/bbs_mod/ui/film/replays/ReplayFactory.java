package mchorse.bbs_mod.ui.film.replays;

import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.blocks.entities.ModelProperties;
import mchorse.bbs_mod.camera.clips.CameraClipContext;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.AnchorForm;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ReplayFactory {
   public static Replay atPosition(Film film, Vector3d position, float pitch, float yaw) {
      Replay replay = film.replays.addReplay();
      replay.category.set("");
      replay.keyframes.x.insert(0.0F, position.x);
      replay.keyframes.y.insert(0.0F, position.y);
      replay.keyframes.z.insert(0.0F, position.z);
      replay.keyframes.pitch.insert(0.0F, (double)pitch);
      replay.keyframes.yaw.insert(0.0F, (double)yaw);
      replay.keyframes.headYaw.insert(0.0F, (double)yaw);
      replay.keyframes.bodyYaw.insert(0.0F, (double)yaw);
      return replay;
   }

   public static Replay fromCamera(Film film, int duration) {
      Position position = new Position();
      Clips camera = film.camera;
      CameraClipContext context = new CameraClipContext();
      Replay replay = film.replays.addReplay();
      replay.category.set("");
      context.clips = camera;

      for (int i = 0; i < duration; i++) {
         context.clipData.clear();
         context.setup(i, 0.0F);

         for (Clip clip : context.clips.getClips(i)) {
            context.apply(clip, position);
         }

         context.currentLayer = 0;
         float yaw = position.angle.yaw - 180.0F;
         replay.keyframes.x.insert((float)i, position.point.x);
         replay.keyframes.y.insert((float)i, position.point.y);
         replay.keyframes.z.insert((float)i, position.point.z);
         replay.keyframes.yaw.insert((float)i, (double)yaw);
         replay.keyframes.headYaw.insert((float)i, (double)yaw);
         replay.keyframes.bodyYaw.insert((float)i, (double)yaw);
         replay.keyframes.pitch.insert((float)i, (double)position.angle.pitch);
      }

      return replay;
   }

   public static Replay fromModelBlock(Film film, ModelBlockEntity modelBlock) {
      Replay replay = film.replays.addReplay();
      replay.category.set("");
      class_2338 blockPos = modelBlock.method_11016();
      ModelProperties properties = modelBlock.getProperties();
      Transform transform = properties.getTransform().copy();
      double x = (double)((float)blockPos.method_10263() + transform.translate.x) + 0.5;
      double y = (double)((float)blockPos.method_10264() + transform.translate.y);
      double z = (double)((float)blockPos.method_10260() + transform.translate.z) + 0.5;
      transform.translate.set(0.0F, 0.0F, 0.0F);
      replay.shadow.set(Boolean.valueOf(properties.isShadow()));
      replay.form.set(FormUtils.copy(properties.getForm()));
      replay.keyframes.x.insert(0.0F, x);
      replay.keyframes.y.insert(0.0F, y);
      replay.keyframes.z.insert(0.0F, z);
      Vector3f rotation = transform.getEulerRotation(new Vector3f());
      if (!transform.isDefault()) {
         if (rotation.x == 0.0F && rotation.z == 0.0F && transform.scale.x == 1.0F && transform.scale.y == 1.0F && transform.scale.z == 1.0F) {
            double yaw = -Math.toDegrees((double)rotation.y);
            replay.keyframes.yaw.insert(0.0F, yaw);
            replay.keyframes.headYaw.insert(0.0F, yaw);
            replay.keyframes.bodyYaw.insert(0.0F, yaw);
         } else {
            AnchorForm form = new AnchorForm();
            BodyPart part = new BodyPart("");
            part.setForm(replay.form.get());
            form.transform.set(transform);
            form.parts.addBodyPart(part);
            replay.form.set(form);
         }
      }

      return replay;
   }

   public static Replay fromStructure(Film film, String id, class_2338 min, class_2382 size) {
      StructureForm form = new StructureForm();
      form.structure.set(id);
      form.name.set(id.substring(id.lastIndexOf(47) + 1));
      Replay replay = film.replays.addReplay();
      replay.category.set("");
      replay.form.set(form);
      replay.keyframes.x.insert(0.0F, (double)min.method_10263() + (double)size.method_10263() / 2.0);
      replay.keyframes.y.insert(0.0F, (double)min.method_10264());
      replay.keyframes.z.insert(0.0F, (double)min.method_10260() + (double)size.method_10260() / 2.0);
      return replay;
   }
}
