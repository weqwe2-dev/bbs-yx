package mchorse.bbs_mod.ui.film.utils.undo;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.utils.DataPath;
import mchorse.bbs_mod.utils.undo.IUndo;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ValueChangeUndo extends FilmEditorUndo {
   public DataPath name;
   public BaseType oldValue;
   public BaseType newValue;
   public MapType uiBefore;
   public MapType uiAfter;
   private boolean mergable = true;
   private boolean invalid;
   private BaseValue appliedValue;

   public BaseValue getAppliedValue() {
      return this.appliedValue;
   }

   public ValueChangeUndo(DataPath name, BaseType oldValue, BaseType newValue) {
      this.name = name;
      this.oldValue = oldValue;
      this.newValue = newValue;
   }

   public MapType getUIData(boolean redo) {
      return redo ? this.uiAfter : this.uiBefore;
   }

   public void cacheBefore(MapType uiData) {
      this.uiBefore = uiData;
   }

   public void cacheAfter(UIElement editor) {
      this.uiAfter = editor.getRoot() == null ? new MapType() : editor.getRoot().collectAllUndoData();
   }

   public DataPath getName() {
      return this.name;
   }

   @Override
   public IUndo<ValueGroup> noMerging() {
      this.mergable = false;
      return this;
   }

   @Override
   public boolean isMergeable(IUndo<ValueGroup> undo) {
      if (!this.mergable || this.invalid) {
         return false;
      } else {
         return !(undo instanceof ValueChangeUndo valueUndo) ? false : !valueUndo.invalid && this.name.equals(valueUndo.getName());
      }
   }

   @Override
   public void merge(IUndo<ValueGroup> undo) {
      if (!this.invalid) {
         if (undo instanceof ValueChangeUndo prop && !prop.invalid) {
            this.newValue = prop.newValue;
         }
      }
   }

   private BaseValue resolveValue(ValueGroup context) {
      if (this.invalid) {
         return null;
      } else {
         BaseValue value = context.findRecursively(this.name);
         if (value != null && value.getPath().equals(this.name)) {
            return value;
         } else {
            this.invalid = true;
            this.mergable = false;
            return null;
         }
      }
   }

   public void undo(ValueGroup context) {
      BaseValue value = this.appliedValue = this.resolveValue(context);
      if (value != null) {
         value.fromData(this.oldValue);
      }
   }

   public void redo(ValueGroup context) {
      BaseValue value = this.appliedValue = this.resolveValue(context);
      if (value != null) {
         value.fromData(this.newValue);
      }
   }
}
