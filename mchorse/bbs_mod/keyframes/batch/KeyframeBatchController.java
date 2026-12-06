package mchorse.bbs_mod.keyframes.batch;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.IUIKeyframeGraph;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.KeyframeType;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelineCanvas;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Marquee;
import mchorse.bbs_mod.ui.utils.renderers.TimelineRulerRenderer;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public class KeyframeBatchController {
   private static final Map<UIKeyframes, Map<UIKeyframeSheet, Set<Integer>>> INITIAL_SELECTIONS = new WeakHashMap<>();
   private static MapType inMemoryClipboard;

   public static Marquee getMarquee(UIKeyframes var0) {
      if (var0 instanceof IKeyframeMarqueeAccess) {
         return ((IKeyframeMarqueeAccess)var0).bbs$getMarquee();
      } else {
         try {
            Field var1 = UITimelineCanvas.class.getDeclaredField("marquee");
            var1.setAccessible(true);
            return (Marquee)var1.get(var0);
         } catch (Throwable var2) {
            return null;
         }
      }
   }

   public static boolean hasAnySelected(UIKeyframes var0) {
      if (var0 != null && var0.getGraph() != null) {
         for (UIKeyframeSheet var2 : var0.getGraph().getSheets()) {
            if (var2.selection != null && var2.selection.hasAny()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static Map<UIKeyframeSheet, Set<Integer>> captureSelection(IUIKeyframeGraph var0) {
      HashMap var1 = new HashMap();
      if (var0 != null && var0.getSheets() != null) {
         for (UIKeyframeSheet var3 : var0.getSheets()) {
            if (var3.selection != null && var3.selection.hasAny()) {
               var1.put(var3, new HashSet<>(var3.selection.getIndices()));
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   public static void restoreSelection(IUIKeyframeGraph var0, Map<UIKeyframeSheet, Set<Integer>> var1) {
      if (var0 != null) {
         var0.clearSelection();
         if (var1 != null && !var1.isEmpty()) {
            for (Entry var3 : var1.entrySet()) {
               UIKeyframeSheet var4 = (UIKeyframeSheet)var3.getKey();
               if (var4 != null && var4.selection != null) {
                  var4.selection.addAll((Collection<Integer>)var3.getValue());
               }
            }
         }
      }
   }

   public static boolean onMouseClicked(UIKeyframes var0, UIContext var1) {
      if (var0 == null || var0.getGraph() == null) {
         return false;
      } else if (var1.mouseButton != 0) {
         return false;
      } else if (!var0.graphArea.isInside(var1)) {
         return false;
      } else if (var1.mouseY < TimelineRulerRenderer.getRulerBottom(var0.area)) {
         return false;
      } else if (!var0.isDuplicatingAtPlayhead() && !var0.isCreatingAtPlayhead() && !var0.isRemovingKeyframe()) {
         Pair var2 = var0.getGraph().findKeyframe(var1.mouseX, var1.mouseY);
         if (var2 != null && var2.a != null) {
            Keyframe var6 = (Keyframe)var2.a;
            UIKeyframeSheet var7 = var0.getGraph().getSheet(var6);
            boolean var5 = Window.isShiftPressed();
            if (!var5 && (var7 == null || !var7.selection.has(var6))) {
               var0.getGraph().clearSelection();
            }

            if (var7 != null) {
               var7.selection.add(var6);
            }

            var0.pickKeyframe(var6);
            return false;
         } else {
            Marquee var3 = getMarquee(var0);
            if (var3 == null) {
               return false;
            } else {
               var3.press(var1.mouseX, var1.mouseY);
               boolean var4 = Window.isShiftPressed();
               if (!var4) {
                  var0.getGraph().clearSelection();
                  var0.pickKeyframe(null);
                  INITIAL_SELECTIONS.remove(var0);
               } else {
                  INITIAL_SELECTIONS.put(var0, captureSelection(var0.getGraph()));
               }

               var0.triggerChange();
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static void onMouseMovedOrDragged(UIKeyframes var0, UIContext var1) {
      if (var0 != null && var0.getGraph() != null) {
         Marquee var2 = getMarquee(var0);
         if (var2 != null && var2.isPressed()) {
            var2.update(var1.mouseX, var1.mouseY);
            if (var2.isActive()) {
               Map var3 = INITIAL_SELECTIONS.get(var0);
               if (var3 != null && !var3.isEmpty()) {
                  restoreSelection(var0.getGraph(), var3);
               } else {
                  var0.getGraph().clearSelection();
               }

               Area var4 = var0.getGrabbingArea(var1);
               var0.getGraph().selectInArea(var4);
               var0.getGraph().pickSelected();
               var0.triggerChange();
            }
         }
      }
   }

   public static boolean onMouseReleased(UIKeyframes var0, UIContext var1) {
      if (var0 == null || var0.getGraph() == null) {
         return false;
      } else if (var1.mouseButton != 0) {
         return false;
      } else {
         Marquee var2 = getMarquee(var0);
         if (var2 != null && var2.isPressed()) {
            var2.update(var1.mouseX, var1.mouseY);
            boolean var3 = var2.isActive();
            if (var3) {
               Map var4 = INITIAL_SELECTIONS.get(var0);
               if (var4 != null && !var4.isEmpty()) {
                  restoreSelection(var0.getGraph(), var4);
               } else {
                  var0.getGraph().clearSelection();
               }

               Area var5 = var0.getGrabbingArea(var1);
               var0.getGraph().selectInArea(var5);
               var0.getGraph().pickSelected();
               var0.triggerChange();
            } else {
               boolean var6 = Window.isShiftPressed();
               if (!var6) {
                  var0.getGraph().clearSelection();
                  var0.pickKeyframe(null);
                  var0.triggerChange();
               }
            }

            var2.reset();
            INITIAL_SELECTIONS.remove(var0);
            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean onKeyPressed(UIKeyframes var0, UIContext var1) {
      if (var0 == null || var0.getGraph() == null) {
         return false;
      } else if (var1.isFocused()) {
         return false;
      } else if (!var0.area.isInside(var1) && !hasAnySelected(var0)) {
         return false;
      } else if ((var1.isPressed(261) || var1.isPressed(259)) && hasAnySelected(var0)) {
         batchDelete(var0);
         return true;
      } else {
         if (Window.isCtrlPressed()) {
            if (var1.isPressed(67) && hasAnySelected(var0)) {
               batchCopy(var0);
               return true;
            }

            if (var1.isPressed(88) && hasAnySelected(var0)) {
               batchCut(var0);
               return true;
            }

            if (var1.isPressed(86)) {
               batchPaste(var0, var1);
               return true;
            }

            if (var1.isPressed(65)) {
               batchSelectAll(var0);
               return true;
            }

            if (var1.isPressed(68)) {
               batchDeselect(var0);
               return true;
            }
         }

         if (var1.isPressed(256) && hasAnySelected(var0)) {
            batchDeselect(var0);
            return true;
         } else if (var1.isPressed(263) && hasAnySelected(var0)) {
            float var3 = Window.isShiftPressed() ? -5.0F : -1.0F;
            batchNudge(var0, var3);
            return true;
         } else if (var1.isPressed(262) && hasAnySelected(var0)) {
            float var2 = Window.isShiftPressed() ? 5.0F : 1.0F;
            batchNudge(var0, var2);
            return true;
         } else {
            return false;
         }
      }
   }

   public static void batchDelete(UIKeyframes var0) {
      if (hasAnySelected(var0)) {
         var0.cacheKeyframes();
         var0.getGraph().removeSelected();
         var0.submitKeyframes();
         var0.pickKeyframe(null);
         var0.triggerChange();
      }
   }

   public static void batchCopy(UIKeyframes var0) {
      MapType var1 = serializeSelection(var0);
      if (var1 != null) {
         Window.setClipboard(var1, "_CopyKeyframes");
         Window.setClipboard(var1, "Keyframes");
         Window.setClipboard(var1);
         inMemoryClipboard = var1;
      }
   }

   public static void batchCut(UIKeyframes var0) {
      if (hasAnySelected(var0)) {
         batchCopy(var0);
         batchDelete(var0);
      }
   }

   public static void batchPaste(UIKeyframes var0, UIContext var1) {
      MapType var2 = Window.getClipboardMap("_CopyKeyframes");
      if (var2 == null) {
         var2 = Window.getClipboardMap("Keyframes");
      }

      if (var2 == null) {
         var2 = Window.getClipboardMap();
      }

      if (var2 == null) {
         var2 = inMemoryClipboard;
      }

      if (var2 != null && !var2.isEmpty()) {
         Map var3 = UIKeyframes.parseKeyframes(var2);
         if (var3 != null && !var3.isEmpty()) {
            float var4 = Float.MAX_VALUE;

            for (UIKeyframes.PastedKeyframes var6 : var3.values()) {
               if (var6.keyframes != null && !var6.keyframes.isEmpty()) {
                  for (Keyframe var8 : var6.keyframes) {
                     if (var8.getTick() < var4) {
                        var4 = var8.getTick();
                     }
                  }
               }
            }

            if (var4 == Float.MAX_VALUE) {
               var4 = 0.0F;
            }

            float var17 = var0.getPlayheadTick(var1);
            if (var17 < 0.0F) {
               var17 = var0.getTick();
            }

            var0.cacheKeyframes();
            var0.getGraph().clearSelection();

            for (Entry var19 : var3.entrySet()) {
               String var20 = (String)var19.getKey();
               UIKeyframes.PastedKeyframes var9 = (UIKeyframes.PastedKeyframes)var19.getValue();
               if (var9.keyframes != null && !var9.keyframes.isEmpty()) {
                  UIKeyframeSheet var10 = var0.getGraph().getSheet(var20);
                  if (var10 == null && var3.size() == 1) {
                     var10 = var0.getGraph().getFirstTrackSheet();
                  }

                  if (var10 != null && var10.channel.getFactory() == var9.factory) {
                     for (Keyframe var12 : var9.keyframes) {
                        float var13 = var12.getTick() - var4;
                        float var14 = var10.channel.getSourceTick(var17 + var13);
                        int var15 = var10.channel.insert(var14, var12.getValue());
                        Keyframe var16 = var10.channel.get(var15);
                        var16.copy(var12);
                        var16.setTick(var14);
                        var10.selection.add(var15);
                     }

                     var10.sort();
                  }
               }
            }

            var0.submitKeyframes();
            var0.getGraph().pickSelected();
            var0.triggerChange();
         }
      }
   }

   public static void batchSelectAll(UIKeyframes var0) {
      if (var0 != null && var0.getGraph() != null) {
         for (UIKeyframeSheet var2 : var0.getGraph().getSheets()) {
            var2.selection.all();
         }

         var0.getGraph().pickSelected();
         var0.triggerChange();
      }
   }

   public static void batchDeselect(UIKeyframes var0) {
      if (var0 != null && var0.getGraph() != null) {
         var0.getGraph().clearSelection();
         var0.pickKeyframe(null);
         var0.triggerChange();
      }
   }

   public static void batchNudge(UIKeyframes var0, float var1) {
      if (var0 != null && var0.getGraph() != null && hasAnySelected(var0)) {
         var0.cacheKeyframes();
         var0.getGraph().moveSelectedBy(var1, false);
         var0.submitKeyframes();
         var0.triggerChange();
      }
   }

   public static MapType serializeSelection(UIKeyframes var0) {
      if (var0 != null && var0.getGraph() != null) {
         MapType var1 = new MapType();

         for (UIKeyframeSheet var3 : var0.getGraph().getSheets()) {
            List var4 = var3.selection.getSelected();
            if (var4 != null && !var4.isEmpty()) {
               MapType var5 = new MapType();
               ListType var6 = new ListType();
               String var7 = CollectionUtils.getKey(KeyframeFactories.FACTORIES, var3.channel.getFactory());
               if (var7 != null) {
                  var5.putString("type", var7);
               }

               var5.put("keyframes", var6);

               for (Keyframe var9 : var4) {
                  var6.add(var9.toData());
               }

               if (!var6.isEmpty()) {
                  var1.put(var3.id, var5);
               }
            }
         }

         return var1.isEmpty() ? null : var1;
      } else {
         return null;
      }
   }

   public static boolean handleDragKeyframes(
      UIKeyframeDopeSheet var0, UIContext var1, Pair<Keyframe, KeyframeType> var2, int var3, int var4, float var5, Object var6
   ) {
      if (var0 != null && var2 != null && var2.a != null) {
         UIKeyframes var7 = var0.getKeyframes();
         if (var7 == null) {
            return false;
         } else {
            Keyframe var8 = (Keyframe)var2.a;
            float var9 = (float)(var7.fromGraphX(var3) - (double)var5);
            float var10 = (float)var7.fromGraphX(var1.mouseX) - var9;
            if (var7.isSnappingToTicks()) {
               var10 = (float)Math.round(var10);
            }

            float var11 = var10 - var8.getTick();
            if (var11 != 0.0F) {
               for (UIKeyframeSheet var13 : var0.getSheets()) {
                  var13.setTickBy(var11, false);
               }

               var7.triggerChange();
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
