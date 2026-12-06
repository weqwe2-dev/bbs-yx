package mchorse.bbs_mod.settings.values.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.MathUtils;

public abstract class EditorLayoutNode {
   public static final String TYPE_SPLITTER = "splitter";
   public static final String TYPE_PANEL = "panel";
   public static final String TYPE_STACK = "stack";
   public static final String DIR_V = "v";
   public static final String DIR_H = "h";
   public static final float MIN_RATIO = 0.05F;
   public static final float MAX_RATIO = 0.95F;
   public static final float SPLIT_RATIO = 0.5F;
   public static final int EDGE_LEFT = 0;
   public static final int EDGE_RIGHT = 1;
   public static final int EDGE_TOP = 2;
   public static final int EDGE_BOTTOM = 3;

   public abstract BaseType toData();

   public static EditorLayoutNode fromData(BaseType data) {
      if (data != null && data.isMap()) {
         MapType map = data.asMap();
         String type = map.getString("type", "");
         if ("splitter".equals(type)) {
            String dir = map.getString("dir", "v");
            float ratio = MathUtils.clamp(map.getFloat("ratio", 0.5F), 0.05F, 0.95F);
            EditorLayoutNode first = fromData(map.get("first"));
            EditorLayoutNode second = fromData(map.get("second"));
            if (first != null && second != null) {
               return new EditorLayoutNode.SplitterNode("h".equals(dir), ratio, first, second);
            } else {
               return first == null ? second : first;
            }
         } else if ("panel".equals(type)) {
            String id = map.getString("id", "");
            return id.isEmpty() ? null : new EditorLayoutNode.PanelNode(id);
         } else if (!"stack".equals(type)) {
            return null;
         } else {
            List<String> panelIds = new ArrayList<>();
            if (map.has("ids", 1)) {
               for (BaseType typeId : map.getList("ids")) {
                  if (typeId != null && typeId.isString()) {
                     String id = typeId.asString();
                     if (!id.isEmpty()) {
                        panelIds.add(id);
                     }
                  }
               }
            } else if (map.has("id", 2)) {
               String id = map.getString("id", "");
               if (!id.isEmpty()) {
                  panelIds.add(id);
               }
            }

            panelIds = normalizePanelIds(panelIds);
            if (panelIds.isEmpty()) {
               return null;
            } else {
               String active = map.getString("active", panelIds.get(0));
               return new EditorLayoutNode.StackNode(panelIds, active);
            }
         }
      } else {
         return null;
      }
   }

   public static EditorLayoutNode defaultFilmLayout() {
      return new EditorLayoutNode.SplitterNode(
         false,
         0.7916667F,
         new EditorLayoutNode.SplitterNode(
            false,
            0.25294888F,
            new EditorLayoutNode.SplitterNode(true, 0.28479657F, new EditorLayoutNode.PanelNode("replayProps"), new EditorLayoutNode.PanelNode("replaysList")),
            new EditorLayoutNode.SplitterNode(true, 0.6167024F, new EditorLayoutNode.PanelNode("preview"), new EditorLayoutNode.PanelNode("main"))
         ),
         new EditorLayoutNode.PanelNode("editArea")
      );
   }

   public static EditorLayoutNode defaultParticleLayout() {
      List<String> tabs = new ArrayList<>();
      tabs.add("general");
      tabs.add("emitter");
      tabs.add("particle");
      tabs.add("appearance");
      return new EditorLayoutNode.SplitterNode(
         false,
         0.77553195F,
         new EditorLayoutNode.SplitterNode(true, 0.7408994F, new EditorLayoutNode.PanelNode("preview"), new EditorLayoutNode.PanelNode("molang")),
         new EditorLayoutNode.StackNode(tabs, "general")
      );
   }

   public static EditorLayoutNode copyWithRemovedPanel(EditorLayoutNode root, String panelId) {
      if (root == null) {
         return null;
      } else {
         EditorLayoutNode.RemoveResult result = removePanel(root, panelId);
         return result.changed ? result.node : root;
      }
   }

   public static EditorLayoutNode copyWithInsertSplitAt(EditorLayoutNode root, String targetPanelId, String droppedPanelId, int edge) {
      EditorLayoutNode root2 = copyWithRemovedPanel(root, droppedPanelId);
      if (root2 == null) {
         return root;
      } else {
         boolean horizontal = edge == 2 || edge == 3;
         boolean droppedFirst = edge == 0 || edge == 2;
         return copyWithInsertedSplitAroundTarget(root2, targetPanelId, droppedPanelId, horizontal, droppedFirst);
      }
   }

   public static EditorLayoutNode copyWithInsertSplitAtRoot(EditorLayoutNode root, String droppedPanelId, int edge, float ratio) {
      EditorLayoutNode rest = copyWithRemovedPanel(root, droppedPanelId);
      EditorLayoutNode dropped = new EditorLayoutNode.PanelNode(droppedPanelId);
      if (rest == null) {
         return dropped;
      } else {
         boolean horizontal = edge == 2 || edge == 3;
         boolean droppedFirst = edge == 0 || edge == 2;
         return droppedFirst
            ? new EditorLayoutNode.SplitterNode(horizontal, ratio, dropped, rest)
            : new EditorLayoutNode.SplitterNode(horizontal, 1.0F - ratio, rest, dropped);
      }
   }

   public static EditorLayoutNode copyWithInsertStackAt(EditorLayoutNode root, String targetPanelId, String droppedPanelId) {
      EditorLayoutNode root2 = copyWithRemovedPanel(root, droppedPanelId);
      return root2 == null ? root : copyWithInsertedIntoStack(root2, targetPanelId, droppedPanelId);
   }

   public static EditorLayoutNode copyWithStackActivePanel(EditorLayoutNode root, String panelId, String activePanelId) {
      if (root == null || panelId == null || activePanelId == null) {
         return root;
      } else if (root instanceof EditorLayoutNode.StackNode stack) {
         if (!stack.containsPanel(panelId)) {
            return root;
         } else if (!stack.containsPanel(activePanelId)) {
            return root;
         } else {
            return (EditorLayoutNode)(activePanelId.equals(stack.getActivePanelId()) ? root : stack.copyWithActivePanel(activePanelId));
         }
      } else {
         if (root instanceof EditorLayoutNode.SplitterNode splitter) {
            if (containsPanel(splitter.first, panelId)) {
               EditorLayoutNode first = copyWithStackActivePanel(splitter.first, panelId, activePanelId);
               if (first != splitter.first) {
                  return new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, first, splitter.second);
               }
            }

            if (containsPanel(splitter.second, panelId)) {
               EditorLayoutNode second = copyWithStackActivePanel(splitter.second, panelId, activePanelId);
               if (second != splitter.second) {
                  return new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, splitter.first, second);
               }
            }
         }

         return root;
      }
   }

   public static EditorLayoutNode copyWithSplitterRatios(EditorLayoutNode root, Map<EditorLayoutNode.SplitterNode, Float> ratios) {
      if (root == null || ratios == null || ratios.isEmpty()) {
         return root;
      } else if (!(root instanceof EditorLayoutNode.SplitterNode splitter)) {
         return root;
      } else {
         Float ratio = ratios.get(splitter);
         EditorLayoutNode first = copyWithSplitterRatios(splitter.first, ratios);
         EditorLayoutNode second = copyWithSplitterRatios(splitter.second, ratios);
         float newRatio = ratio == null ? splitter.ratio : MathUtils.clamp(ratio, 0.05F, 0.95F);
         return (EditorLayoutNode)(newRatio == splitter.ratio && first == splitter.first && second == splitter.second
            ? root
            : new EditorLayoutNode.SplitterNode(splitter.horizontal, newRatio, first, second));
      }
   }

   public static EditorLayoutNode copyWithSwappedPanels(EditorLayoutNode root, String id1, String id2) {
      return root != null && id1 != null && id2 != null && !id1.equals(id2) ? swapPanels(root, id1, id2) : root;
   }

   private static EditorLayoutNode swapPanels(EditorLayoutNode node, String id1, String id2) {
      if (node instanceof EditorLayoutNode.PanelNode) {
         String id = ((EditorLayoutNode.PanelNode)node).getPanelId();
         String swapped = swapId(id, id1, id2);
         return (EditorLayoutNode)(swapped.equals(id) ? node : new EditorLayoutNode.PanelNode(swapped));
      } else if (!(node instanceof EditorLayoutNode.StackNode stack)) {
         if (node instanceof EditorLayoutNode.SplitterNode splitter) {
            EditorLayoutNode first = swapPanels(splitter.first, id1, id2);
            EditorLayoutNode second = swapPanels(splitter.second, id1, id2);
            return (EditorLayoutNode)(first == splitter.first && second == splitter.second
               ? node
               : new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, first, second));
         } else {
            return node;
         }
      } else if (!stack.containsPanel(id1) && !stack.containsPanel(id2)) {
         return node;
      } else {
         List<String> ids = new ArrayList<>();

         for (String id : stack.getPanelIds()) {
            ids.add(swapId(id, id1, id2));
         }

         return new EditorLayoutNode.StackNode(ids, swapId(stack.getActivePanelId(), id1, id2));
      }
   }

   private static String swapId(String id, String id1, String id2) {
      return id.equals(id1) ? id2 : (id.equals(id2) ? id1 : id);
   }

   public static void collectPanelIds(EditorLayoutNode node, Set<String> out) {
      if (node instanceof EditorLayoutNode.PanelNode) {
         out.add(((EditorLayoutNode.PanelNode)node).getPanelId());
      } else if (node instanceof EditorLayoutNode.StackNode) {
         out.addAll(((EditorLayoutNode.StackNode)node).getPanelIds());
      } else if (node instanceof EditorLayoutNode.SplitterNode splitter) {
         collectPanelIds(splitter.first, out);
         collectPanelIds(splitter.second, out);
      }
   }

   private static EditorLayoutNode.RemoveResult removePanel(EditorLayoutNode node, String panelId) {
      if (node == null) {
         return new EditorLayoutNode.RemoveResult(null, false);
      } else if (node instanceof EditorLayoutNode.PanelNode panel) {
         return panel.getPanelId().equals(panelId) ? new EditorLayoutNode.RemoveResult(null, true) : new EditorLayoutNode.RemoveResult(node, false);
      } else if (node instanceof EditorLayoutNode.StackNode stack) {
         if (!stack.containsPanel(panelId)) {
            return new EditorLayoutNode.RemoveResult(node, false);
         } else {
            List<String> ids = new ArrayList<>(stack.getPanelIds());
            ids.remove(panelId);
            if (ids.isEmpty()) {
               return new EditorLayoutNode.RemoveResult(null, true);
            } else if (ids.size() == 1) {
               return new EditorLayoutNode.RemoveResult(new EditorLayoutNode.PanelNode(ids.get(0)), true);
            } else {
               String active = stack.getActivePanelId();
               if (active.equals(panelId) || !ids.contains(active)) {
                  active = ids.get(0);
               }

               return new EditorLayoutNode.RemoveResult(new EditorLayoutNode.StackNode(ids, active), true);
            }
         }
      } else {
         EditorLayoutNode.SplitterNode splitter = (EditorLayoutNode.SplitterNode)node;
         EditorLayoutNode.RemoveResult first = removePanel(splitter.first, panelId);
         if (first.changed) {
            return first.node == null
               ? new EditorLayoutNode.RemoveResult(splitter.second, true)
               : new EditorLayoutNode.RemoveResult(new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, first.node, splitter.second), true);
         } else {
            EditorLayoutNode.RemoveResult second = removePanel(splitter.second, panelId);
            if (second.changed) {
               return second.node == null
                  ? new EditorLayoutNode.RemoveResult(splitter.first, true)
                  : new EditorLayoutNode.RemoveResult(new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, splitter.first, second.node), true);
            } else {
               return new EditorLayoutNode.RemoveResult(node, false);
            }
         }
      }
   }

   private static EditorLayoutNode copyWithInsertedSplitAroundTarget(
      EditorLayoutNode node, String targetPanelId, String droppedPanelId, boolean horizontal, boolean droppedFirst
   ) {
      if (node == null) {
         return null;
      } else if (node instanceof EditorLayoutNode.SplitterNode splitter) {
         if (containsPanel(splitter.first, targetPanelId)) {
            EditorLayoutNode first = copyWithInsertedSplitAroundTarget(splitter.first, targetPanelId, droppedPanelId, horizontal, droppedFirst);
            if (first != splitter.first) {
               return new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, first, splitter.second);
            }
         }

         if (containsPanel(splitter.second, targetPanelId)) {
            EditorLayoutNode second = copyWithInsertedSplitAroundTarget(splitter.second, targetPanelId, droppedPanelId, horizontal, droppedFirst);
            if (second != splitter.second) {
               return new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, splitter.first, second);
            }
         }

         return node;
      } else if (!containsPanel(node, targetPanelId)) {
         return node;
      } else {
         EditorLayoutNode dropped = new EditorLayoutNode.PanelNode(droppedPanelId);
         return droppedFirst
            ? new EditorLayoutNode.SplitterNode(horizontal, 0.5F, dropped, node)
            : new EditorLayoutNode.SplitterNode(horizontal, 0.5F, node, dropped);
      }
   }

   private static EditorLayoutNode copyWithInsertedIntoStack(EditorLayoutNode node, String targetPanelId, String droppedPanelId) {
      if (node == null) {
         return null;
      } else if (node instanceof EditorLayoutNode.PanelNode panel) {
         if (!panel.getPanelId().equals(targetPanelId)) {
            return node;
         } else {
            List<String> ids = new ArrayList<>();
            ids.add(panel.getPanelId());
            ids.add(droppedPanelId);
            return new EditorLayoutNode.StackNode(ids, droppedPanelId);
         }
      } else if (!(node instanceof EditorLayoutNode.StackNode stack)) {
         EditorLayoutNode.SplitterNode splitter = (EditorLayoutNode.SplitterNode)node;
         if (containsPanel(splitter.first, targetPanelId)) {
            EditorLayoutNode first = copyWithInsertedIntoStack(splitter.first, targetPanelId, droppedPanelId);
            if (first != splitter.first) {
               return new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, first, splitter.second);
            }
         }

         if (containsPanel(splitter.second, targetPanelId)) {
            EditorLayoutNode second = copyWithInsertedIntoStack(splitter.second, targetPanelId, droppedPanelId);
            if (second != splitter.second) {
               return new EditorLayoutNode.SplitterNode(splitter.horizontal, splitter.ratio, splitter.first, second);
            }
         }

         return node;
      } else if (!stack.containsPanel(targetPanelId)) {
         return node;
      } else {
         List<String> ids = new ArrayList<>(stack.getPanelIds());
         if (ids.contains(droppedPanelId)) {
            return stack.copyWithActivePanel(droppedPanelId);
         } else {
            int targetIndex = ids.indexOf(targetPanelId);
            if (targetIndex >= 0 && targetIndex < ids.size()) {
               ids.add(targetIndex + 1, droppedPanelId);
            } else {
               ids.add(droppedPanelId);
            }

            return new EditorLayoutNode.StackNode(ids, droppedPanelId);
         }
      }
   }

   private static boolean containsPanel(EditorLayoutNode node, String panelId) {
      if (node == null) {
         return false;
      } else if (node instanceof EditorLayoutNode.PanelNode) {
         return ((EditorLayoutNode.PanelNode)node).getPanelId().equals(panelId);
      } else if (node instanceof EditorLayoutNode.StackNode) {
         return ((EditorLayoutNode.StackNode)node).containsPanel(panelId);
      } else {
         EditorLayoutNode.SplitterNode splitter = (EditorLayoutNode.SplitterNode)node;
         return containsPanel(splitter.first, panelId) || containsPanel(splitter.second, panelId);
      }
   }

   private static List<String> normalizePanelIds(List<String> panelIds) {
      List<String> ids = new ArrayList<>();
      HashSet<String> seen = new HashSet<>();

      for (String id : panelIds) {
         if (id != null && !id.isEmpty() && !seen.contains(id)) {
            seen.add(id);
            ids.add(id);
         }
      }

      return ids;
   }

   public static class PanelNode extends EditorLayoutNode {
      private final String panelId;

      public PanelNode(String panelId) {
         this.panelId = panelId;
      }

      public String getPanelId() {
         return this.panelId;
      }

      @Override
      public BaseType toData() {
         MapType map = new MapType();
         map.putString("type", "panel");
         map.putString("id", this.panelId);
         return map;
      }
   }

   private static class RemoveResult {
      public final EditorLayoutNode node;
      public final boolean changed;

      public RemoveResult(EditorLayoutNode node, boolean changed) {
         this.node = node;
         this.changed = changed;
      }
   }

   public static class SplitterNode extends EditorLayoutNode {
      private final boolean horizontal;
      private final float ratio;
      private final EditorLayoutNode first;
      private final EditorLayoutNode second;

      public SplitterNode(boolean horizontal, float ratio, EditorLayoutNode first, EditorLayoutNode second) {
         this.horizontal = horizontal;
         this.ratio = MathUtils.clamp(ratio, 0.05F, 0.95F);
         this.first = first;
         this.second = second;
      }

      public boolean isHorizontal() {
         return this.horizontal;
      }

      public float getRatio() {
         return this.ratio;
      }

      public EditorLayoutNode getFirst() {
         return this.first;
      }

      public EditorLayoutNode getSecond() {
         return this.second;
      }

      @Override
      public BaseType toData() {
         MapType map = new MapType();
         map.putString("type", "splitter");
         map.putString("dir", this.horizontal ? "h" : "v");
         map.putFloat("ratio", this.ratio);
         map.put("first", this.first.toData());
         map.put("second", this.second.toData());
         return map;
      }
   }

   public static class StackNode extends EditorLayoutNode {
      private final List<String> panelIds;
      private final String activePanelId;

      public StackNode(List<String> panelIds, String activePanelId) {
         this.panelIds = EditorLayoutNode.normalizePanelIds(panelIds);
         String active = activePanelId;
         if (activePanelId == null || activePanelId.isEmpty() || !this.panelIds.contains(activePanelId)) {
            active = this.panelIds.isEmpty() ? "" : this.panelIds.get(0);
         }

         this.activePanelId = active;
      }

      public List<String> getPanelIds() {
         return this.panelIds;
      }

      public String getActivePanelId() {
         return this.activePanelId;
      }

      public boolean containsPanel(String panelId) {
         return this.panelIds.contains(panelId);
      }

      public EditorLayoutNode.StackNode copyWithActivePanel(String panelId) {
         return new EditorLayoutNode.StackNode(this.panelIds, panelId);
      }

      @Override
      public BaseType toData() {
         MapType map = new MapType();
         ListType ids = new ListType();

         for (String id : this.panelIds) {
            ids.addString(id);
         }

         map.putString("type", "stack");
         map.put("ids", ids);
         map.putString("active", this.activePanelId);
         return map;
      }
   }
}
