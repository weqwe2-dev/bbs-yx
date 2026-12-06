package mchorse.bbs_mod.particles;

import java.io.File;
import java.util.function.Supplier;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.manager.BaseManager;
import mchorse.bbs_mod.utils.manager.storage.JSONLikeStorage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ParticleManager extends BaseManager<ParticleScheme> {
   public ParticleManager(Supplier<File> folder) {
      super(folder);
      this.storage = new JSONLikeStorage().json();
   }

   protected ParticleScheme createData(String id, MapType data) {
      ParticleScheme scheme = new ParticleScheme();
      if (data != null) {
         try {
            System.out.println("Parsing \"" + id + "\" particle effect.");
            ParticleScheme.PARSER.fromData(scheme, data);
         } catch (Exception var5) {
            var5.printStackTrace();
         }

         scheme.setup();
      } else {
         scheme.setup();
      }

      return scheme;
   }
}
