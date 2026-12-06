package mchorse.bbs_mod.vox.data;

import java.io.InputStream;
import mchorse.bbs_mod.vox.VoxReader;

public class VoxGroup extends VoxBaseNode {
   public int[] ids;

   public VoxGroup(InputStream stream, VoxReader reader) throws Exception {
      this.id = reader.readInt(stream);
      this.attrs = reader.readDictionary(stream);
      this.num = reader.readInt(stream);
      this.ids = new int[this.num];

      for (int i = 0; i < this.num; i++) {
         this.ids[i] = reader.readInt(stream);
      }
   }
}
