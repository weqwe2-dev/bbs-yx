package mchorse.bbs_mod.utils.undo;

import mchorse.bbs_mod.data.types.MapType;

public interface IUndoElement {
   String getUndoId();

   void applyUndoData(MapType var1);

   void collectUndoData(MapType var1);
}
