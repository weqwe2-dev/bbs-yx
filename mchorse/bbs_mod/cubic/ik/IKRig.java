package mchorse.bbs_mod.cubic.ik;

import java.util.List;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.model.bobj.BOBJModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
interface IKRig {
   Vector3f restDirection(List<String> var1, int var2);

   void buildChainOrientations(List<String> var1, List<Vector3f> var2, Quaternionf var3, float var4, Quaternionf var5, Vector3f var6, Vector3f var7);

   static IKRig of(IModel model) {
      if (model instanceof Model cubic) {
         return new IKRig.CubicIKRig(cubic);
      } else {
         return model instanceof BOBJModel bobj ? new IKRig.BobjIKRig(bobj) : null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class BobjIKRig implements IKRig {
      private final BOBJModel model;

      private BobjIKRig(BOBJModel model) {
         this.model = model;
      }

      @Override
      public Vector3f restDirection(List<String> chainIds, int i) {
         return ClassicLimbSolver.bobjRestDirection(this.model, chainIds, i);
      }

      @Override
      public void buildChainOrientations(
         List<String> chainIds,
         List<Vector3f> solved,
         Quaternionf rootParentRotation,
         float weight,
         Quaternionf tipTarget,
         Vector3f stretchGap,
         Vector3f bendSeed
      ) {
         ClassicLimbSolver.buildChainOrientationsBobj(this.model, chainIds, solved, rootParentRotation, weight, tipTarget, stretchGap, bendSeed);
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class CubicIKRig implements IKRig {
      private final Model model;

      private CubicIKRig(Model model) {
         this.model = model;
      }

      @Override
      public Vector3f restDirection(List<String> chainIds, int i) {
         return ClassicLimbSolver.cubicRestDirection(this.model, chainIds, i);
      }

      @Override
      public void buildChainOrientations(
         List<String> chainIds,
         List<Vector3f> solved,
         Quaternionf rootParentRotation,
         float weight,
         Quaternionf tipTarget,
         Vector3f stretchGap,
         Vector3f bendSeed
      ) {
         ClassicLimbSolver.buildChainOrientations(this.model, chainIds, solved, rootParentRotation, weight, tipTarget, stretchGap, bendSeed);
      }
   }
}
