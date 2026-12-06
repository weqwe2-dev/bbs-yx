package mchorse.bbs_mod.ui.utils.pose;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.utils.bones.UIBoneTreeList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIPoseBoneStringList extends UIBoneTreeList {
   public UIPoseBoneStringList(Consumer<List<String>> callback) {
      super(callback);
      this.multi();
   }
}
