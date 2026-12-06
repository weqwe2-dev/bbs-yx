package mchorse.bbs_mod.utils.undo;

public interface IUndoListener<T> {
   void handleUndo(IUndo<T> var1, boolean var2);
}
