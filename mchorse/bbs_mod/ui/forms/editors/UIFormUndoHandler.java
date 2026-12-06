package mchorse.bbs_mod.ui.forms.editors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.api.client.events.FilmEditEvents;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.ui.film.utils.undo.ValueChangeUndo;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.utils.Timer;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.undo.CompoundUndo;
import mchorse.bbs_mod.utils.undo.IUndo;
import mchorse.bbs_mod.utils.undo.UndoManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFormUndoHandler {
   private static final long BATCH_TIMEOUT = 500L;
   protected UndoManager<ValueGroup> undoManager;
   protected Map<BaseValue, BaseType> cachedValues = new HashMap<>();
   protected boolean cacheMarkLastUndoNoMerging;
   protected MapType uiData;
   protected Timer undoTimer = new Timer(1000L);
   protected boolean batching;
   protected Timer batchTimer = new Timer(500L);
   protected UIElement uiElement;

   public static void reduceUndoRedundancy(Map<BaseValue, BaseType> cachedValues) {
      Iterator<BaseValue> it = cachedValues.keySet().iterator();

      while (it.hasNext()) {
         BaseValue value = it.next().getParent();

         boolean remove;
         for (remove = false; value != null; value = value.getParent()) {
            if (cachedValues.containsKey(value)) {
               remove = true;
               break;
            }
         }

         if (remove) {
            it.remove();
         }
      }
   }

   public UIFormUndoHandler(UIElement uiElement) {
      this.uiElement = uiElement;
      this.reset();
   }

   public UndoManager<ValueGroup> getUndoManager() {
      return this.undoManager;
   }

   public void reset() {
      this.undoManager = new UndoManager<>(100);
      this.undoManager.setCallback(this::handleUndos);
      this.batching = false;
      this.batchTimer.reset();
   }

   private void handleUndos(IUndo<ValueGroup> undo, boolean redo) {
      List<BaseValue> applied = new ArrayList<>();
      collectAppliedValues(undo, applied);
      FilmEditEvents.notifyChanges(applied, redo ? FilmEditEvents.Cause.REDO : FilmEditEvents.Cause.UNDO);
      IUndo<ValueGroup> anotherUndo = undo;
      if (undo instanceof CompoundUndo) {
         anotherUndo = ((CompoundUndo)undo).getFirst(ValueChangeUndo.class);
      }

      if (anotherUndo instanceof ValueChangeUndo change) {
         this.uiElement.getRoot().applyAllUndoData(change.getUIData(redo));
      }
   }

   private static void collectAppliedValues(IUndo<ValueGroup> undo, List<BaseValue> values) {
      if (undo instanceof CompoundUndo<ValueGroup> compound) {
         for (IUndo<ValueGroup> child : compound.getUndos()) {
            collectAppliedValues(child, values);
         }
      } else if (undo instanceof ValueChangeUndo change && change.getAppliedValue() != null) {
         values.add(change.getAppliedValue());
      }
   }

   public void handlePreValues(BaseValue baseValue, int flag) {
      if ((flag & 2) != 0) {
         this.batching = true;
         this.batchTimer.mark();
      }

      if (this.batching) {
         baseValue = promoteToChannel(baseValue);
      }

      if (this.uiData == null && this.uiElement.getRoot() != null) {
         this.uiData = this.uiElement.getRoot().collectAllUndoData();
      }

      if (!this.cachedValues.containsKey(baseValue)) {
         this.cachedValues.put(baseValue, baseValue.toData());
      }

      if ((flag & 1) != 0) {
         this.cacheMarkLastUndoNoMerging = true;
      }
   }

   private static BaseValue promoteToChannel(BaseValue value) {
      for (BaseValue parent = value; parent != null; parent = parent.getParent()) {
         if (parent instanceof KeyframeChannel) {
            return parent;
         }
      }

      return value;
   }

   public void submitUndo() {
      this.submitUndo(false);
   }

   public void submitUndo(boolean force) {
      this.handleTimers();
      boolean batched = this.batching;
      if (this.batching) {
         if (!force && !this.batchTimer.checkReset()) {
            return;
         }

         this.batching = false;
         this.batchTimer.reset();
      }

      if (!this.cachedValues.isEmpty()) {
         reduceUndoRedundancy(this.cachedValues);
         List<ValueChangeUndo> changeUndos = new ArrayList<>();
         List<BaseValue> changedValues = new ArrayList<>();

         for (Entry<BaseValue, BaseType> entry : this.cachedValues.entrySet()) {
            BaseValue value = entry.getKey();
            BaseType after = value.toData();
            if (!batched || !entry.getValue().equals(after)) {
               ValueChangeUndo undo = new ValueChangeUndo(value.getPath(), entry.getValue(), after);
               undo.cacheAfter(this.uiElement);
               undo.cacheBefore(this.uiData);
               changeUndos.add(undo);
               this.handleValue(value);
               changedValues.add(value);
            }
         }

         if (changeUndos.size() == 1) {
            this.undoManager.pushUndo(changeUndos.get(0));
         } else if (!changeUndos.isEmpty()) {
            this.undoManager.pushUndo(new CompoundUndo<>(changeUndos.toArray(new IUndo[0])));
         }

         this.cachedValues.clear();
         this.uiData = null;
         this.undoTimer.mark();
         if (this.cacheMarkLastUndoNoMerging) {
            this.cacheMarkLastUndoNoMerging = false;
            this.undoManager.markLastUndoNoMerging();
         }

         FilmEditEvents.notifyChanges(changedValues, FilmEditEvents.Cause.EDIT);
      }
   }

   protected void handleValue(BaseValue value) {
   }

   protected void handleTimers() {
      if (this.undoTimer.checkReset()) {
         this.undoManager.markLastUndoNoMerging();
      }
   }
}
