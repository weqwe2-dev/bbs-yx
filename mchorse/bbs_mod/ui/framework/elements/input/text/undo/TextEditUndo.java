package mchorse.bbs_mod.ui.framework.elements.input.text.undo;

import mchorse.bbs_mod.ui.framework.elements.input.text.UITextarea;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.Cursor;
import mchorse.bbs_mod.utils.undo.IUndo;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextEditUndo implements IUndo<UITextarea> {
   public String text;
   public Cursor cursor = new Cursor(-1, 0);
   public Cursor selection = new Cursor(-1, 0);
   public String postText = "";
   public Cursor postCursor = new Cursor(-1, 0);
   public Cursor postSelection = new Cursor(-1, 0);
   public boolean ready;

   public TextEditUndo(UITextarea element) {
      this(element.getSelectedText(), element.cursor, element.selection);
   }

   public TextEditUndo(String text, Cursor cursor, Cursor selection) {
      this.text = text;
      this.cursor.copy(cursor);
      this.selection.copy(selection);
   }

   public void post(String postText, Cursor postCursor, Cursor postSelection) {
      this.postText = postText;
      this.postCursor.copy(postCursor);
      this.postSelection.copy(postSelection);
   }

   public TextEditUndo ready() {
      this.ready = true;
      return this;
   }

   @Override
   public IUndo<UITextarea> noMerging() {
      return this;
   }

   @Override
   public boolean isMergeable(IUndo<UITextarea> undo) {
      if (!(undo instanceof TextEditUndo text) || this.getType() != text.getType() || text.getType() == TextEditUndo.UndoType.REPLACE) {
         return false;
      }

      if (this.postCursor.line != text.postCursor.line) {
         return false;
      } else if (this.getType() == TextEditUndo.UndoType.INSERT && text.cursor.offset != this.cursor.offset + this.postText.length()) {
         return false;
      } else {
         if (this.getType() == TextEditUndo.UndoType.DELETE) {
            if (this.isBackspace() && text.isBackspace()) {
               if (!this.cursor.isEqualTo(text.cursor)) {
                  return false;
               }
            } else if (text.cursor.offset != this.cursor.offset - this.text.length()) {
               return false;
            }
         }

         return this.isBackspace() == text.isBackspace() && !text.wasSelecting() && !this.wasSelecting();
      }
   }

   @Override
   public void merge(IUndo<UITextarea> undo) {
      TextEditUndo text = (TextEditUndo)undo;
      if (text.getType() == TextEditUndo.UndoType.INSERT) {
         this.mergeInsert(text);
      } else if (text.getType() == TextEditUndo.UndoType.DELETE) {
         this.mergeDelete(text);
      }
   }

   private void mergeInsert(TextEditUndo text) {
      this.postCursor.copy(text.postCursor);
      this.postSelection.copy(text.postSelection);
      this.postText = this.postText + text.postText;
   }

   private void mergeDelete(TextEditUndo text) {
      if (this.isBackspace()) {
         this.postCursor.copy(text.postCursor);
         this.postSelection.copy(text.postSelection);
         this.text = this.text + text.text;
      } else {
         this.postCursor.copy(text.postCursor);
         this.postSelection.copy(text.postSelection);
         this.text = text.text + this.text;
      }
   }

   public void undo(UITextarea element) {
      element.cursor.copy(this.cursor);
      element.selection.copy(this.selection);
      TextEditUndo.UndoType type = this.getType();
      if (type == TextEditUndo.UndoType.REPLACE || type == TextEditUndo.UndoType.INSERT) {
         if (element.selection.isThisLessTo(element.cursor)) {
            element.swapSelection();
         }

         element.selectTextful(this.postText, false);
         element.deleteSelection();
      }

      if (type == TextEditUndo.UndoType.REPLACE || type == TextEditUndo.UndoType.DELETE) {
         if (!this.wasSelecting() || type == TextEditUndo.UndoType.DELETE) {
            element.cursor.copy(this.postCursor);
            element.selection.copy(this.postSelection);
         }

         element.writeString(this.text);
      }

      element.cursor.copy(this.cursor);
      element.selection.copy(this.selection);
   }

   public void redo(UITextarea element) {
      element.cursor.copy(this.cursor);
      element.selection.copy(this.selection);
      TextEditUndo.UndoType type = this.getType();
      if (type == TextEditUndo.UndoType.REPLACE || type == TextEditUndo.UndoType.DELETE) {
         if (element.cursor.isThisLessTo(element.selection)) {
            element.swapSelection();
         }

         if (element.isSelected()) {
            element.deleteSelection();
         } else {
            boolean backspace = this.isBackspace();

            for (int i = 0; i < this.text.length(); i++) {
               if (backspace) {
                  element.moveCursor(1, 0);
               }

               element.deleteCharacter();
            }
         }
      }

      if (type == TextEditUndo.UndoType.REPLACE || type == TextEditUndo.UndoType.INSERT) {
         element.writeString(this.postText);
      }

      element.cursor.copy(this.postCursor);
      element.selection.copy(this.postSelection);
   }

   public boolean isBackspace() {
      return this.getType() == TextEditUndo.UndoType.DELETE && this.cursor.isEqualTo(this.postCursor);
   }

   public TextEditUndo.UndoType getType() {
      if (!this.text.isEmpty() && this.postText.isEmpty()) {
         return TextEditUndo.UndoType.DELETE;
      } else {
         return this.text.isEmpty() && !this.postText.isEmpty() ? TextEditUndo.UndoType.INSERT : TextEditUndo.UndoType.REPLACE;
      }
   }

   public boolean wasSelecting() {
      return !this.selection.isEmpty();
   }

   @Environment(EnvType.CLIENT)
   public static enum UndoType {
      REPLACE,
      DELETE,
      INSERT;
   }
}
