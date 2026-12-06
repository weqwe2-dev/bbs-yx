package mchorse.bbs_mod.ui.framework.elements.input.text;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IFocusedUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.text.undo.TextEditUndo;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.Cursor;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.TextLine;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.ITextColoring;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scroll;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import mchorse.bbs_mod.ui.utils.StringGroupMatcher;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.undo.UndoManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2d;

@Environment(EnvType.CLIENT)
public class UITextarea<T extends TextLine> extends UIElement implements IFocusedUIElement, ITextColoring {
   public Scroll horizontal = new Scroll(new Area());
   public Scroll vertical = new Scroll(this.area);
   public Consumer<String> callback;
   private boolean background;
   protected int padding = 10;
   protected int lineHeight = 12;
   protected int textColor = -1;
   protected boolean textShadow;
   protected boolean wrapping;
   private boolean focused;
   private int dragging;
   protected List<T> text = new ArrayList<>();
   public final Cursor cursor = new Cursor();
   public final Cursor selection = new Cursor(-1, 0);
   private int lastMX;
   private int lastMY;
   private long lastClick;
   private long update;
   private long lastUpdate;
   private UndoManager<UITextarea> undo;
   private int lastW;

   public static List<String> splitNewlineString(String string) {
      List<String> splits = new ArrayList<>();
      StringBuilder builder = new StringBuilder();
      int i = 0;

      for (int c = string.length(); i < c; i++) {
         char character = string.charAt(i);
         if (character == '\n') {
            splits.add(builder.toString());
            builder = new StringBuilder();
         } else {
            builder.append(character);
         }
      }

      splits.add(builder.toString());
      return splits;
   }

   public UITextarea(Consumer<String> callback) {
      this.callback = callback;
      this.horizontal.direction = ScrollDirection.HORIZONTAL;
      this.horizontal.cancelScrollEdge = true;
      this.horizontal.scrollSpeed = this.lineHeight * 2;
      this.vertical.cancelScrollEdge = true;
      this.vertical.scrollSpeed = this.lineHeight * 2;
      this.clear();
   }

   protected FontRenderer getFont() {
      return Batcher2D.getDefaultTextRenderer();
   }

   public UITextarea<T> background() {
      return this.background(true);
   }

   public UITextarea<T> background(boolean background) {
      this.background = background;
      return this;
   }

   public UITextarea<T> padding(int padding) {
      this.padding = padding;
      return this;
   }

   public UITextarea<T> lineHeight(int lineHeight) {
      this.lineHeight = lineHeight;
      return this;
   }

   public UITextarea<T> wrap() {
      return this.wrap(!this.wrapping);
   }

   public UITextarea<T> wrap(boolean wrapping) {
      this.wrapping = wrapping;
      return this;
   }

   @Override
   public void setColor(int textColor, boolean textShadow) {
      this.textColor = textColor;
      this.textShadow = textShadow;
   }

   public void setText(String text) {
      this.text.clear();

      for (String line : text.split("\n")) {
         this.text.add(this.createTextLine(line));
      }

      this.cursor.set(0, 0);
      this.selection.set(-1, 0);
      this.horizontal.scrollTo(0.0);
      this.vertical.scrollTo(0.0);
      this.undo = new UndoManager<UITextarea>(100).simpleMerge();
      if (this.area.w > 0) {
         this.recalculateWrapping();
         this.recalculateSizes();
      }
   }

   protected T createTextLine(String line) {
      return (T)(new TextLine(line));
   }

   public String getText() {
      return this.text.stream().map(t -> t.text).collect(Collectors.joining("\n"));
   }

   public List<T> getLines() {
      return this.text;
   }

   public int getWrappedWidth() {
      return this.area.w - this.padding * 3 - this.getShiftX();
   }

   public boolean isSelected() {
      return !this.selection.isEmpty();
   }

   public void startSelecting() {
      this.selection.copy(this.cursor);
   }

   public void deselect() {
      this.selection.set(-1, 0);
   }

   public void swapSelection() {
      if (this.isSelected()) {
         Cursor temp = new Cursor();
         temp.copy(this.selection);
         this.selection.copy(this.cursor);
         this.cursor.copy(temp);
      }
   }

   public void selectAll() {
      this.cursor.set(0, 0);
      this.startSelecting();
      this.cursor.line = this.text.size() - 1;
      this.moveCursorToLineEnd();
   }

   public String getSelectedText() {
      return !this.isSelected() ? "" : this.getText(this.cursor, this.selection);
   }

   public String getText(Cursor a, Cursor b) {
      StringJoiner joiner = new StringJoiner("\n");
      Cursor min = a.isThisLessTo(b) ? a : b;
      Cursor max = a.isThisLessTo(b) ? b : a;

      for (int i = min.line; i <= Math.min(max.line, this.text.size() - 1); i++) {
         String line = this.text.get(i).text;
         if (i == min.line && i == max.line) {
            joiner.add(line.substring(min.getOffset(line), max.getOffset(line)));
         } else if (i == min.line) {
            joiner.add(min.end(line));
         } else if (i == max.line) {
            joiner.add(max.start(line));
         } else {
            joiner.add(line);
         }
      }

      return joiner.toString();
   }

   public boolean selectGroup(int direction, boolean select) {
      Pair<Cursor, Cursor> group = this.findGroup(direction, this.cursor);
      if (group == null) {
         return false;
      } else {
         Cursor min = group.a;
         Cursor max = group.b;
         if (select) {
            if (direction == 0) {
               this.cursor.offset = max.offset;
               this.selection.set(this.cursor.line, min.offset);
            } else {
               if (!this.isSelected()) {
                  this.selection.copy(this.cursor);
               }

               this.cursor.offset = direction < 0 ? min.offset : max.offset;
            }
         } else {
            this.deselect();
            this.cursor.offset = direction < 0 ? min.offset : max.offset;
         }

         return true;
      }
   }

   public int measureGroup(int direction, Cursor cursor) {
      if (direction == 0) {
         return 0;
      } else {
         Pair<Cursor, Cursor> group = this.findGroup(direction, cursor);
         if (group == null) {
            return 0;
         } else {
            Cursor other = direction < 0 ? group.a : group.b;
            return other.offset - cursor.offset;
         }
      }
   }

   public Pair<Cursor, Cursor> findGroup(int direction, Cursor cursor) {
      StringGroupMatcher matcher = new StringGroupMatcher();
      Pair<Integer, Integer> group = matcher.findGroup(direction, this.text.get(cursor.line).text, cursor.offset);
      return group == null ? null : new Pair<>(new Cursor(cursor.line, group.a), new Cursor(cursor.line, group.b));
   }

   public boolean selectTextful(String text, boolean reverse) {
      this.deselect();
      List<String> splits = splitNewlineString(text);
      this.selection.copy(this.cursor);

      for (int i = 0; i < splits.size(); i++) {
         String line = this.text.get(this.selection.line).text;
         int l = splits.get(reverse ? splits.size() - (i + 1) : i).length();
         this.selection.offset += reverse ? -l : l;
         if (i < splits.size() - 1) {
            if (reverse && this.selection.offset < 0) {
               return false;
            }

            if (!reverse && this.selection.offset + l < line.length()) {
               return false;
            }

            this.selection.line += reverse ? -1 : 1;
            this.selection.offset = reverse ? this.text.get(this.selection.line).text.length() : 0;
         }
      }

      return true;
   }

   public void checkSelection(boolean selecting) {
      if (selecting && !this.isSelected()) {
         this.startSelecting();
      } else if (!selecting && this.isSelected()) {
         this.deselect();
      }
   }

   public void clear() {
      this.setText("");
   }

   protected void changedLine(int i) {
      this.calculateWrappedLine(this.text.get(i));
      this.recalculateSizes();
   }

   protected void changedLineAfter(int i) {
      while (i < this.text.size()) {
         this.calculateWrappedLine(this.text.get(i));
         i++;
      }

      this.recalculateSizes();
   }

   public void writeNewLine() {
      if (this.hasLine(this.cursor.line)) {
         String line = this.text.get(this.cursor.line).text;
         if (this.cursor.offset != 0 && !line.isEmpty()) {
            if (this.cursor.offset >= line.length()) {
               this.text.add(this.cursor.line + 1, this.createTextLine(""));
            } else {
               this.text.get(this.cursor.line).set(this.cursor.start(line));
               this.text.add(this.cursor.line + 1, this.createTextLine(this.cursor.end(line)));
               this.moveCursorToLineStart();
            }
         } else {
            this.text.add(this.cursor.line, this.createTextLine(""));
         }

         this.changedLineAfter(this.cursor.line);
         this.cursor.line++;
         this.cursor.offset = 0;
      }
   }

   public void writeCharacter(String character) {
      if (this.hasLine(this.cursor.line)) {
         String line = this.text.get(this.cursor.line).text;
         int index = this.cursor.offset;
         if (index >= line.length()) {
            line = line + character;
         } else if (index == 0) {
            line = character + line;
         } else {
            line = this.cursor.start(line) + character + this.cursor.end(line);
         }

         this.text.get(this.cursor.line).set(line);
         this.changedLine(this.cursor.line);
      }
   }

   public void writeString(String string) {
      List<String> splits = splitNewlineString(string);
      int size = splits.size();
      if (size == 1) {
         this.writeCharacter(string);
         this.cursor.offset = this.cursor.offset + string.length();
      } else {
         int line = this.cursor.line;
         String remainder = this.cursor.end(this.text.get(line).text);
         this.text.get(line).set(this.cursor.start(this.text.get(line).text));

         for (int i = 0; i < size; i++) {
            if (i != 0 && i <= size - 1) {
               this.cursor.line++;
               this.moveCursorToLineStart();
               this.text.add(this.cursor.line, this.createTextLine(""));
            }

            this.writeCharacter(splits.get(i));
         }

         this.cursor.offset = splits.get(size - 1).length();
         this.writeCharacter(remainder);
         this.changedLineAfter(line);
      }
   }

   public String deleteCharacter() {
      if (this.hasLine(this.cursor.line)) {
         String line = this.text.get(this.cursor.line).text;
         int index = Math.min(this.cursor.offset, line.length());
         if (line.isEmpty()) {
            if (this.cursor.line > 0) {
               this.text.remove(this.cursor.line);
               this.cursor.line--;
               this.moveCursorToLineEnd();
               this.changedLineAfter(this.cursor.line);
               return "\n";
            }
         } else {
            if (index >= line.length()) {
               String deleted = line.substring(line.length() - 1);
               line = line.substring(0, line.length() - 1);
               this.text.get(this.cursor.line).set(line);
               this.moveCursorToLineEnd();
               this.changedLine(this.cursor.line);
               return deleted;
            }

            if (index != 0) {
               String deleted = line.substring(this.cursor.getOffset(line, -1), this.cursor.getOffset(line));
               line = this.cursor.start(line, -1) + this.cursor.end(line);
               this.text.get(this.cursor.line).text = line;
               this.moveCursor(-1, 0);
               this.changedLine(this.cursor.line);
               return deleted;
            }

            if (this.cursor.line > 0) {
               String text = this.text.remove(this.cursor.line).text;
               this.cursor.line--;
               this.moveCursorToLineEnd();
               this.text.get(this.cursor.line).text = this.text.get(this.cursor.line).text + text;
               this.changedLineAfter(this.cursor.line);
               return "\n";
            }
         }
      }

      return "";
   }

   public void deleteSelection() {
      if (this.isSelected()) {
         Cursor min = this.getMin();
         Cursor max = this.getMax();
         if (min.line == max.line) {
            String line = this.text.get(min.line).text;
            if (min.offset <= 0 && max.offset >= line.length()) {
               this.text.get(min.line).set("");
            } else {
               this.text.get(min.line).set(min.start(line) + max.end(line));
            }
         } else {
            String end = "";

            for (int i = max.line; i >= min.line; i--) {
               String line = this.text.get(i).text;
               if (i == max.line) {
                  end = max.end(line);
                  this.text.remove(i);
               } else if (i == min.line) {
                  this.text.get(i).set(min.start(line) + end);
               } else {
                  this.text.remove(i);
               }
            }
         }

         this.changedLineAfter(min.line);
         this.cursor.copy(min);
         this.deselect();
      }
   }

   public boolean hasLine(int line) {
      return line >= 0 && line < this.text.size();
   }

   public Cursor getMin() {
      return this.selection.isThisLessTo(this.cursor) ? this.selection : this.cursor;
   }

   public Cursor getMax() {
      return this.selection.isThisLessTo(this.cursor) ? this.cursor : this.selection;
   }

   public void moveCursor(int x, int y) {
      this.moveCursor(x, y, true);
   }

   public void moveCursor(int x, int y, boolean jumpLine) {
      if (this.hasLine(this.cursor.line)) {
         String line = this.text.get(this.cursor.line).text;
         if (x != 0) {
            int nx = this.cursor.offset + (x > 0 ? 1 : -1);
            if (nx < 0) {
               if (jumpLine) {
                  if (this.hasLine(this.cursor.line - 1)) {
                     this.cursor.line--;
                     this.moveCursorToLineEnd();
                  }
               } else {
                  this.moveCursorToLineStart();
               }
            } else if (nx > line.length()) {
               if (jumpLine) {
                  if (this.hasLine(this.cursor.line + 1)) {
                     this.cursor.line++;
                     this.moveCursorToLineStart();
                  }
               } else {
                  this.moveCursorToLineEnd();
               }
            } else {
               this.cursor.offset = nx;
            }
         }

         if (y != 0) {
            int ny = this.cursor.line + (y > 0 ? 1 : -1);
            if (this.hasLine(ny)) {
               this.cursor.line = ny;
               this.cursor.offset = MathUtils.clamp(this.cursor.offset, 0, this.text.get(this.cursor.line).text.length());
            }
         }
      }
   }

   public void moveCursorToLineStart() {
      this.cursor.offset = 0;
   }

   public void moveCursorToLineEnd() {
      if (this.hasLine(this.cursor.line)) {
         this.cursor.offset = this.text.get(this.cursor.line).text.length();
      }
   }

   public void moveCursorTo(FontRenderer font, Cursor cursor, int x, int y) {
      x -= this.area.x + this.padding;
      y -= this.area.y + this.padding;
      x = (int)((double)x + (this.horizontal.getScroll() - (double)this.getShiftX()));
      y = (int)((double)y + this.vertical.getScroll());
      if (this.wrapping) {
         this.moveToCursorWrapped(font, cursor, x, y);
      } else {
         this.moveCursorToUnwrapped(font, cursor, x, y);
      }
   }

   private void moveToCursorWrapped(FontRenderer font, Cursor cursor, int x, int y) {
      if (!this.text.isEmpty()) {
         T current = null;
         int line = y < 0 ? 0 : y / this.lineHeight;
         int l = 0;
         int s = 0;
         int i = 0;

         for (int c = this.text.size(); i < c; i++) {
            T textLine = this.text.get(i);
            if (line >= l && line < l + textLine.getLines()) {
               current = textLine;
               cursor.line = i;
               s = line - l;
               break;
            }

            l += textLine.getLines();
         }

         if (current == null) {
            current = this.text.get(this.text.size() - 1);
            cursor.line = this.text.size() - 1;
            s = current.getLines() - 1;
         }

         cursor.offset = 0;
         String lineText = current.text;
         if (current.wrappedLines != null) {
            for (int ix = 0; ix < s; ix++) {
               cursor.offset = cursor.offset + current.wrappedLines.get(ix).length();
            }

            lineText = current.wrappedLines.get(s);
         }

         int w = 0;
         if (x > font.getWidth(lineText)) {
            cursor.offset = cursor.offset + lineText.length();
         } else if (x >= 0) {
            for (int ix = 0; x > w; ix++) {
               w = font.getWidth(lineText.substring(0, ix));
               cursor.offset++;
            }

            if (cursor.offset > 0) {
               cursor.offset -= 2;
            }
         }
      }
   }

   private void moveCursorToUnwrapped(FontRenderer font, Cursor cursor, int x, int y) {
      cursor.line = MathUtils.clamp(y / this.lineHeight, 0, this.text.size() - 1);
      String line = this.text.get(cursor.line).text;
      int w = font.getWidth(line);
      if (x <= 0) {
         this.moveCursorToLineStart();
      } else if (x > w) {
         this.moveCursorToLineEnd();
      } else {
         cursor.offset = 0;

         for (int var7 = font.getWidth(cursor.start(line)); x > var7; cursor.offset++) {
            var7 = font.getWidth(cursor.start(line, 1));
         }

         if (cursor.offset > 0) {
            cursor.offset--;
         }
      }
   }

   public void moveViewportToCursor() {
      if (this.hasLine(this.cursor.line)) {
         Vector2d pos = this.getCursorPosition(this.getFont(), this.cursor);
         pos.x = pos.x + this.horizontal.getScroll();
         pos.y = pos.y + this.vertical.getScroll();
         int w = 4;
         int h = this.lineHeight;
         this.horizontal.scrollIntoView((int)pos.x, w + this.padding * 2, this.getShiftX());
         this.vertical.scrollIntoView((int)pos.y, h + this.padding * 2, this.getShiftX());
      }
   }

   @Override
   public boolean isFocused() {
      return this.focused;
   }

   @Override
   public void focus(UIContext context) {
      this.focused = true;
   }

   @Override
   public void unfocus(UIContext context) {
      this.focused = false;
   }

   @Override
   public void selectAll(UIContext context) {
      this.selectAll();
   }

   @Override
   public void unselect(UIContext context) {
      this.deselect();
   }

   @Override
   public void resize() {
      super.resize();
      if (this.lastW != this.area.w) {
         this.lastW = this.area.w;
         this.recalculateWrapping();
      }

      this.recalculateSizes();
      this.horizontal.clamp();
      this.vertical.clamp();
   }

   protected void recalculateWrapping() {
      if (this.wrapping) {
         for (T textLine : this.text) {
            this.calculateWrappedLine(textLine);
         }
      }
   }

   protected void calculateWrappedLine(T textLine) {
      if (this.wrapping) {
         textLine.calculateWrappedLines(this.getFont(), this.getWrappedWidth());
      } else {
         textLine.resetWrapping();
      }
   }

   protected void recalculateSizes() {
      int w = 0;
      int h = 0;

      for (T textLine : this.text) {
         if (!this.wrapping) {
            w = Math.max(this.getFont().getWidth(textLine.text), w);
         }

         h += textLine.getLines() * this.lineHeight;
      }

      int offset = this.getShiftX();
      this.horizontal.area.copy(this.area);
      this.horizontal.area.x += offset;
      this.horizontal.area.w -= offset;
      this.horizontal.scrollSize = this.wrapping ? w : this.getHorizontalSize(w);
      this.vertical.scrollSize = h - (this.lineHeight - this.getFont().getHeight()) + this.padding * 2;
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (!this.horizontal.mouseClicked(context) && !this.vertical.mouseClicked(context)) {
         boolean wasFocused = this.focused;
         boolean shift = Window.isShiftPressed();
         this.focused = this.area.isInside(context);
         if (this.focused) {
            if (context.mouseButton == 0) {
               if (System.currentTimeMillis() < this.lastClick) {
                  this.selectGroup(0, true);
                  this.lastClick -= 500L;
               } else {
                  if (!shift) {
                     this.deselect();
                     this.dragging = 1;
                  } else if (!this.isSelected()) {
                     this.startSelecting();
                  }

                  this.moveCursorTo(this.getFont(), this.cursor, context.mouseX, context.mouseY);
                  this.lastClick = System.currentTimeMillis() + 200L;
               }
            } else if (context.mouseButton == 2) {
               this.dragging = 3;
            }

            this.lastMX = context.mouseX;
            this.lastMY = context.mouseY;
         }

         if (wasFocused != this.focused) {
            context.focus(wasFocused ? null : this);
         }

         return this.focused && context.mouseButton != 1;
      } else {
         return true;
      }
   }

   @Override
   public boolean subMouseScrolled(UIContext context) {
      return Window.isShiftPressed() ? this.horizontal.mouseScroll(context) : this.vertical.scrollSize >= this.area.h && this.vertical.mouseScroll(context);
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      this.horizontal.mouseReleased(context);
      this.vertical.mouseReleased(context);
      this.dragging = 0;
      return super.subMouseReleased(context);
   }

   @Override
   public boolean subKeyPressed(UIContext context) {
      if (!this.focused) {
         return false;
      } else if (context.isPressed(256)) {
         context.unfocus();
         return true;
      } else {
         boolean ctrl = Window.isCtrlPressed();
         boolean shift = Window.isShiftPressed();
         TextEditUndo undo = new TextEditUndo(this);
         boolean handled = this.handleKeys(context, undo, ctrl, shift);
         if (handled) {
            this.moveViewportToCursor();
         }

         if (undo.ready) {
            this.undo.pushUndo(undo);
         }

         this.update = context.getTick() + 20L;
         this.horizontal.clamp();
         this.vertical.clamp();
         return handled || super.subKeyPressed(context);
      }
   }

   @Override
   public boolean subTextInput(UIContext context) {
      if (this.focused) {
         TextEditUndo undo = new TextEditUndo(this);
         String character = this.getFromChar(context.getInputCharacter());
         if (!character.isEmpty()) {
            this.deleteSelection();
            this.deselect();
            this.writeCharacter(character);
            this.moveCursor(1, 0);
            undo.ready().post(character, this.cursor, this.selection);
            this.playSound("input");
            this.moveViewportToCursor();
            this.undo.pushUndo(undo);
         }

         return true;
      } else {
         return false;
      }
   }

   protected boolean handleKeys(UIContext context, TextEditUndo undo, boolean ctrl, boolean shift) {
      if (ctrl && context.isPressed(90)) {
         boolean result = this.undo.undo(this);
         if (result) {
            this.playSound("undo");
         }

         return result;
      } else if (ctrl && context.isPressed(89)) {
         boolean result = this.undo.redo(this);
         if (result) {
            this.playSound("redo");
         }

         return result;
      } else if (ctrl && context.isPressed(65)) {
         this.selectAll();
         return true;
      } else if (!context.isHeld(265) && !context.isHeld(264) && !context.isHeld(262) && !context.isHeld(263)) {
         if (context.isPressed(268)) {
            this.checkSelection(shift);
            this.moveCursorToLineStart();
            this.playSound("jump_beginning");
            return true;
         } else if (context.isPressed(269)) {
            this.checkSelection(shift);
            this.moveCursorToLineEnd();
            this.playSound("jump_end");
            return true;
         } else if (ctrl && (context.isPressed(67) || context.isPressed(88)) && this.isSelected()) {
            Window.setClipboard(this.getSelectedText());
            if (context.isPressed(88)) {
               this.deleteSelection();
               this.deselect();
               undo.ready().post("", this.cursor, this.selection);
               this.playSound("cut");
            } else {
               this.playSound("copy");
            }

            return context.isPressed(88);
         } else if (ctrl && context.isPressed(86)) {
            String pasted = Window.getClipboard().replaceAll("\r", "");
            this.deleteSelection();
            this.deselect();
            this.writeString(pasted);
            undo.ready().post(pasted, this.cursor, this.selection);
            this.playSound("paste");
            return true;
         } else if (context.isPressed(258)) {
            this.keyTab(shift, undo.ready());
            undo.post(undo.postText, this.cursor, this.selection);
            this.playSound(shift ? "untab" : "tab");
            return true;
         } else if (context.isHeld(257)) {
            this.keyNewLine(undo.ready());
            undo.post(undo.postText, this.cursor, this.selection);
            this.playSound("newline");
            return true;
         } else if (!context.isHeld(259) && !context.isHeld(261)) {
            return false;
         } else {
            boolean delete = context.isHeld(261);
            if (this.isSelected()) {
               this.deleteSelection();
               this.deselect();
               this.playSound("delete_selection");
            } else {
               if (delete) {
                  int measure = ctrl ? Math.max(this.measureGroup(1, this.cursor), 1) : 1;

                  for (int i = 0; i < measure; i++) {
                     this.moveCursor(1, 0);
                     undo.text = undo.text + this.deleteCharacter();
                  }
               } else {
                  this.keyBackspace(undo, ctrl);
               }

               this.playSound("delete");
            }

            undo.ready().post("", this.cursor, this.selection);
            return true;
         }
      } else {
         int x = context.isHeld(262) ? 1 : (context.isHeld(263) ? -1 : 0);
         int y = context.isHeld(265) ? -1 : (context.isHeld(264) ? 1 : 0);
         if (x == 0 || !ctrl) {
            this.checkSelection(shift);
            this.moveCursor(x, y);
         } else if (!this.selectGroup(x, shift)) {
            this.checkSelection(shift);
            this.moveCursor(x, 0);
         }

         this.playSound("move");
         return true;
      }
   }

   protected void playSound(String event) {
   }

   protected String getFromChar(char typedChar) {
      return String.valueOf(typedChar);
   }

   protected void keyNewLine(TextEditUndo undo) {
      this.deleteSelection();
      this.deselect();
      this.writeNewLine();
      undo.postText = undo.postText + "\n";
   }

   protected void keyBackspace(TextEditUndo undo, boolean ctrl) {
      int measure = ctrl ? Math.max(Math.abs(this.measureGroup(-1, this.cursor)), 1) : 1;

      for (int i = 0; i < measure; i++) {
         undo.text = this.deleteCharacter() + undo.text;
      }
   }

   protected void keyTab(boolean shift, TextEditUndo undo) {
      undo.ready = false;
      this.getContext().focus(this, shift ? -1 : 1);
   }

   @Override
   public void render(UIContext context) {
      if (this.isEnabled() && (this.focused || this.area.isInside(context))) {
         context.requestCursor(221186);
      }

      this.handleLogic(context);
      if (this.background) {
         this.renderBackground(context);
      }

      super.render(context);
      context.batcher.clip(this.area, context);
      int x = this.area.x + this.padding;
      int y = this.area.y + this.padding;
      boolean renderCursor = false;
      int cx = -1;
      int cy = -1;
      FontRenderer font = this.getFont();
      Cursor min = this.getMin();
      Cursor max = this.getMax();
      if (this.isSelected()) {
         this.renderSelectionBar(font, context, x, y, min, max);
      }

      context.batcher.flush();
      int i = 0;

      for (int ci = this.text.size(); i < ci; i++) {
         T textLine = this.text.get(i);
         String line = textLine.text;
         int newX = x - (int)this.horizontal.getScroll() + this.getShiftX();
         int newY = y - (int)this.vertical.getScroll();
         if (newY > this.area.ey()) {
            break;
         }

         if (this.cursor.line == i && this.focused) {
            renderCursor = true;
         }

         int lines = textLine.getLines() - 1;
         if (newY + font.getHeight() + lines * this.lineHeight >= this.area.y) {
            int cursorW = 0;
            if (renderCursor) {
               cursorW = line.isEmpty() ? 0 : font.getWidth(this.cursor.start(line));
            }

            if (textLine.wrappedLines == null) {
               if (renderCursor && cx < 0) {
                  cx = newX + cursorW;
                  cy = newY;
               }

               this.renderTextLine(context, line, i, 0, newX, newY);
            } else {
               int wrappedW = 0;
               int j = 0;

               for (int cj = textLine.wrappedLines.size(); j < cj; j++) {
                  String wrappedLine = textLine.wrappedLines.get(j);
                  int lineW = font.getWidth(wrappedLine);
                  int lineY = newY + j * this.lineHeight;
                  if (renderCursor && cx < 0 && cursorW >= wrappedW && cursorW <= wrappedW + lineW) {
                     cx = newX + cursorW - wrappedW;
                     cy = lineY;
                  }

                  this.renderTextLine(context, wrappedLine, i, j, newX, lineY);
                  wrappedW += lineW;
               }
            }
         }

         y += textLine.getLines() * this.lineHeight;
      }

      if (renderCursor) {
         float a = (float)Math.sin((double)context.getTickTransition() / 2.0);
         int c = Colors.setA(-1, a * 0.5F + 0.5F);
         context.batcher.box((float)cx, (float)(cy - 1), (float)(cx + 1), (float)(cy + font.getHeight() + 1), c);
      }

      this.horizontal.renderScrollbar(context.batcher);
      this.vertical.renderScrollbar(context.batcher);
      this.renderForeground(font, context);
      context.batcher.unclip(context);
   }

   protected int getShiftX() {
      return 0;
   }

   protected int getHorizontalSize(int w) {
      return w + this.padding * 2 + this.getShiftX();
   }

   protected void renderTextLine(UIContext context, String line, int i, int j, int nx, int ny) {
      context.batcher.text(line, (float)nx, (float)ny, -1, true);
   }

   protected void renderBackground(UIContext context) {
      this.area.render(context.batcher, BBSSettings.inputSurface());
      if (this.focused) {
         context.batcher
            .box((float)this.area.x, (float)(this.area.ey() - 1), (float)this.area.ex(), (float)this.area.ey(), Colors.opaque(BBSSettings.primaryColor.get()));
      }
   }

   protected void renderForeground(FontRenderer font, UIContext context) {
   }

   private void handleLogic(UIContext context) {
      if (this.update > this.lastUpdate) {
         this.lastUpdate = this.update;
         if (this.callback != null) {
            this.callback.accept(this.getText());
         }
      }

      if (this.dragging == 1 && (Math.abs(context.mouseX - this.lastMX) > 4 || Math.abs(context.mouseY - this.lastMY) > 4)) {
         this.startSelecting();
         this.dragging = 2;
      }

      if (this.focused && this.dragging == 2) {
         this.moveCursorTo(this.getFont(), this.cursor, context.mouseX, context.mouseY);
         this.moveViewportToCursor();
      }

      if (this.dragging == 3) {
         this.horizontal.scrollBy((double)(this.lastMX - context.mouseX));
         this.vertical.scrollBy((double)(this.lastMY - context.mouseY));
         this.lastMX = context.mouseX;
         this.lastMY = context.mouseY;
      }

      this.horizontal.drag(context);
      this.vertical.drag(context);
   }

   private void renderSelectionBar(FontRenderer font, UIContext context, int x, int y, Cursor min, Cursor max) {
      Vector2d minPos = this.getCursorPosition(font, min);
      Vector2d maxPos = this.getCursorPosition(font, max);
      this.renderSelectionArea(font, context, x + (int)minPos.x, y + (int)minPos.y, x + (int)maxPos.x, y + (int)maxPos.y);
   }

   protected Vector2d getCursorPosition(FontRenderer font, Cursor cursor) {
      Vector2d pos = new Vector2d();
      if (this.wrapping) {
         this.getCusrorPositionWrapped(font, cursor, pos);
      } else {
         String line = this.text.get(cursor.line).text;
         pos.x = (double)font.getWidth(cursor.start(line));
         pos.y = (double)(cursor.line * this.lineHeight);
      }

      pos.x = pos.x - this.horizontal.getScroll() + (double)this.getShiftX();
      pos.y = pos.y - this.vertical.getScroll();
      return pos;
   }

   private void getCusrorPositionWrapped(FontRenderer font, Cursor cursor, Vector2d pos) {
      int lines = 0;
      int offset = 0;
      int i = 0;

      for (int c = this.text.size(); i < c; i++) {
         T textLine = this.text.get(i);
         int textLines = textLine.getLines();
         if (i == cursor.line) {
            if (textLine.wrappedLines == null) {
               offset = font.getWidth(cursor.start(textLine.text));
            } else {
               int textOffset = 0;

               for (int j = 0; j < textLine.wrappedLines.size(); j++) {
                  String wrappedLine = textLine.wrappedLines.get(j);
                  if (cursor.offset >= textOffset && cursor.offset < textOffset + wrappedLine.length()) {
                     offset = font.getWidth(wrappedLine.substring(0, cursor.offset - textOffset));
                     break;
                  }

                  lines++;
                  textOffset += wrappedLine.length();
               }

               if (cursor.offset >= textLine.text.length()) {
                  lines--;
                  offset = font.getWidth(textLine.wrappedLines.get(textLine.wrappedLines.size() - 1));
               }
            }
            break;
         }

         lines += textLines;
      }

      pos.x = (double)offset;
      pos.y = (double)(lines * this.lineHeight);
   }

   private void renderSelectionArea(FontRenderer font, UIContext context, int x1, int y1, int x2, int y2) {
      int selectionPad = 2;
      int color = BBSSettings.primaryColor(-2013265920);
      boolean middle = y2 > y1 + this.lineHeight;
      boolean bottom = y2 > y1;
      int endX = !bottom && !middle ? x2 + 2 : this.area.ex();
      int endY = bottom && !middle ? y2 : y1 + font.getHeight();
      if (!bottom && !middle) {
         endY += 2;
      }

      context.batcher.box((float)(x1 - 2), (float)(y1 - 2), (float)endX, (float)endY, color);
      if (middle) {
         context.batcher.box((float)this.area.x, (float)(y1 + font.getHeight()), (float)this.area.ex(), (float)y2, color);
      }

      if (bottom) {
         context.batcher.box((float)this.area.x, (float)y2, (float)(x2 + 2), (float)(y2 + font.getHeight() + 2), color);
      }
   }
}
