package mchorse.bbs_mod.utils.undo;

public interface IUndo<T> {
   IUndo<T> noMerging();

   boolean isMergeable(IUndo<T> var1);

   void merge(IUndo<T> var1);

   void undo(T var1);

   void redo(T var1);
}
