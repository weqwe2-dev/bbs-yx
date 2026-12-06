package mchorse.bbs_mod.vox.data;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.vox.VoxReader;

public class VoxShape extends VoxBaseNode {
   public List<VoxShape.Attribute> modelAttrs;

   public VoxShape(InputStream stream, VoxReader reader) throws Exception {
      this.id = reader.readInt(stream);
      this.attrs = reader.readDictionary(stream);
      this.num = reader.readInt(stream);
      this.modelAttrs = new ArrayList<>();

      for (int i = 0; i < this.num; i++) {
         this.modelAttrs.add(new VoxShape.Attribute(reader.readInt(stream), reader.readDictionary(stream)));
      }
   }

   public static class Attribute {
      public final int id;
      public final Map<String, String> attrs;

      public Attribute(int id, Map<String, String> attrs) {
         this.id = id;
         this.attrs = attrs;
      }
   }
}
