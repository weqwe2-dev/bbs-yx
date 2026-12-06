package mchorse.bbs_mod.ui.utils.bones;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIStringList;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.framework.tooltips.ITooltip;
import mchorse.bbs_mod.ui.framework.tooltips.LabelTooltip;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.StringUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBoneTreeList extends UIStringList {
   public static final int INDENT = 8;
   private static final int MARKER = 4;
   private static final int MARKER_GAP = 2;
   private final Map<String, UIBoneTreeList.Meta> metas = new HashMap<>();
   private Predicate<String> disabled;
   private Function<String, UIBoneTreeList.Marker[]> markers;
   private int laneX = Integer.MAX_VALUE;
   private boolean flat;

   public UIBoneTreeList(Consumer<List<String>> callback) {
      super(callback);
   }

   public UIBoneTreeList disabled(Predicate<String> predicate) {
      this.disabled = predicate;
      return this;
   }

   public boolean isDisabled(String id) {
      return this.disabled != null && id != null && !id.isEmpty() && this.disabled.test(id);
   }

   public UIBoneTreeList markers(Function<String, UIBoneTreeList.Marker[]> markers) {
      this.markers = markers;
      return this;
   }

   public UIBoneTreeList markers(Function<String, UIBoneTreeList.Marker[]> markers, IKey legend) {
      this.tooltip(new UIBoneTreeList.MarkerLegend(legend));
      return this.markers(markers);
   }

   public void flat(boolean flat) {
      this.flat = flat;
   }

   public String getFirstVisible() {
      return this.getElementAt(0);
   }

   public void prepend(String id, String label) {
      this.list.add(0, id);
      this.metas.put(id, new UIBoneTreeList.Meta(0, 0, true, label, label));
      this.update();
   }

   public void setHierarchy(IBoneHierarchy model, Predicate<String> hidden) {
      this.metas.clear();
      if (model != null) {
         this.emit(boneNodes(model, model.getRootGroupKeys(), hidden), 0, 0, false);
      }
   }

   public void fillBones(IBoneHierarchy model, Collection<String> hidden) {
      this.clear();
      this.metas.clear();
      if (model != null) {
         Predicate<String> predicate = hidden == null ? null : hidden::contains;
         this.emit(boneNodes(model, model.getRootGroupKeys(), predicate), 0, 0, true);
      }

      this.update();
   }

   public void fillFlat(Collection<String> bones) {
      this.clear();
      this.metas.clear();
      this.list.addAll(bones);
      this.update();
   }

   public void fillAttachments(Form form, Collection<String> keys) {
      this.clear();
      this.metas.clear();
      Set<String> keySet = new HashSet<>(keys);
      if (form != null) {
         this.emit(formNodes(form, "", keySet), 0, 0, true);
      }

      List<String> missed = new ArrayList<>();

      for (String key : keySet) {
         if (!this.list.contains(key)) {
            missed.add(key);
         }
      }

      missed.sort(String::compareToIgnoreCase);
      this.list.addAll(missed);
      this.update();
   }

   private static List<UIBoneTreeList.Node> boneNodes(IBoneHierarchy model, Collection<String> bones, Predicate<String> hidden) {
      List<UIBoneTreeList.Node> nodes = new ArrayList<>();

      for (String bone : bones) {
         List<UIBoneTreeList.Node> children = boneNodes(model, model.getDirectChildrenKeys(bone), hidden);
         if (hidden != null && hidden.test(bone)) {
            nodes.addAll(children);
         } else {
            UIBoneTreeList.Node node = new UIBoneTreeList.Node(bone, bone, bone);
            node.children.addAll(children);
            nodes.add(node);
         }
      }

      return nodes;
   }

   private static List<UIBoneTreeList.Node> formNodes(Form form, String path, Set<String> keys) {
      List<UIBoneTreeList.Node> children = new ArrayList<>();
      if (form instanceof ModelForm modelForm) {
         ModelInstance instance = ModelFormRenderer.getModel(modelForm);
         if (instance != null && instance.model != null) {
            children.addAll(formBoneNodes(form, instance.model, instance.model.getRootGroupKeys(), path, keys));
         }
      }

      for (BodyPart part : form.parts.getAllTyped()) {
         Form child = part.getForm();
         if (child != null) {
            children.addAll(formNodes(child, StringUtils.combinePaths(path, part.getId()), keys));
         }
      }

      if (!keys.contains(path)) {
         return children;
      } else {
         String trackName = form.getTrackName("");
         String label = trackName.isEmpty() ? form.getFormIdOrName() : trackName;
         UIBoneTreeList.Node node = new UIBoneTreeList.Node(path, label, label);
         node.children.addAll(children);
         return new ArrayList<>(List.of(node));
      }
   }

   private static List<UIBoneTreeList.Node> formBoneNodes(Form owner, IBoneHierarchy model, Collection<String> bones, String formPath, Set<String> keys) {
      List<UIBoneTreeList.Node> nodes = new ArrayList<>();

      for (String bone : bones) {
         String key = StringUtils.combinePaths(formPath, bone);
         List<UIBoneTreeList.Node> children = formBoneNodes(owner, model, model.getDirectChildrenKeys(bone), formPath, keys);
         if (keys.contains(key)) {
            UIBoneTreeList.Node node = new UIBoneTreeList.Node(key, bone, owner.getTrackName(key));
            node.children.addAll(children);
            nodes.add(node);
         } else {
            nodes.addAll(children);
         }
      }

      return nodes;
   }

   private void emit(List<UIBoneTreeList.Node> nodes, int depth, int lines, boolean fill) {
      for (int i = 0; i < nodes.size(); i++) {
         UIBoneTreeList.Node node = nodes.get(i);
         boolean last = i == nodes.size() - 1;
         this.metas.put(node.id, new UIBoneTreeList.Meta(depth, lines, last, node.treeLabel, node.fullLabel));
         if (fill) {
            this.list.add(node.id);
         }

         int childLines = childGuideLines(lines, depth, last);
         this.emit(node.children, depth + 1, childLines, fill);
      }
   }

   @Override
   protected String elementToString(UIContext context, int i, String element) {
      UIBoneTreeList.Meta meta = this.metas.get(element);
      return meta == null ? element : meta.fullLabel;
   }

   private UIBoneTreeList.Meta shownMeta(String element) {
      return !this.flat && !this.isFiltering() ? this.metas.get(element) : null;
   }

   protected int indent(String element) {
      UIBoneTreeList.Meta meta = this.shownMeta(element);
      return meta == null ? 0 : meta.depth * 8;
   }

   @Override
   protected int indentStep() {
      return 8;
   }

   protected void renderElementPart(UIContext context, String element, int i, int x, int y, boolean hover, boolean selected) {
      boolean filtering = this.flat || this.isFiltering();
      UIBoneTreeList.Meta meta = this.shownMeta(element);
      int depth = meta == null ? 0 : meta.depth;
      int h = this.scroll.scrollItemSize;
      if (meta != null) {
         this.renderTreeGuides(context, x, y, depth, meta.lines, meta.last, x + this.rowContentX(element));
      }

      String label = meta == null ? (filtering ? this.elementToString(context, i, element) : element) : meta.treeLabel;
      boolean lit = hover || selected;
      int color = this.isDisabled(element) ? RowStyle.textColor(lit, -7829368) : RowStyle.textColor(lit);
      int textX = x + this.rowContentX(element);
      int right = this.renderMarkers(context, element, x, y, h);
      if (right < x + this.area.w) {
         label = context.batcher.getFont().limitToWidth(label, right - textX - 2);
      }

      context.batcher.textShadow(label, (float)textX, (float)(y + (h - context.batcher.getFont().getHeight()) / 2), color);
   }

   private int renderMarkers(UIContext context, String element, int x, int y, int h) {
      int right = x + this.area.w - 3 - this.scroll.getScrollbarArea().w;
      if (this.markers == null) {
         return x + this.area.w;
      } else {
         UIBoneTreeList.Marker[] markers = this.markers.apply(element);
         if (markers != null && markers.length != 0) {
            this.laneX = right - markers.length * 6;

            for (int slot = 0; slot < markers.length; slot++) {
               UIBoneTreeList.Marker marker = markers[slot];
               if (marker != null) {
                  int cell = right - (slot + 1) * 6 + 2;
                  int size = marker.small ? 2 : 4;
                  int inset = (4 - size) / 2;
                  int top = y + (h - size) / 2;
                  context.batcher.box((float)(cell + inset), (float)top, (float)(cell + inset + size), (float)(top + size), marker.color);
               }
            }

            return this.laneX;
         } else {
            return x + this.area.w;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static record Marker(int color, boolean small) {
   }

   @Environment(EnvType.CLIENT)
   private class MarkerLegend implements ITooltip {
      private final LabelTooltip label;

      public MarkerLegend(IKey legend) {
         this.label = new LabelTooltip(legend, 200, Direction.LEFT);
      }

      @Override
      public IKey getLabel() {
         return this.label.getLabel();
      }

      @Override
      public void renderTooltip(UIContext context) {
         if (context.mouseX >= UIBoneTreeList.this.laneX) {
            this.label.renderTooltip(context);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Meta {
      public final int depth;
      public final int lines;
      public final boolean last;
      public final String treeLabel;
      public final String fullLabel;

      public Meta(int depth, int lines, boolean last, String treeLabel, String fullLabel) {
         this.depth = depth;
         this.lines = lines;
         this.last = last;
         this.treeLabel = treeLabel;
         this.fullLabel = fullLabel;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Node {
      public final String id;
      public final String treeLabel;
      public final String fullLabel;
      public final List<UIBoneTreeList.Node> children = new ArrayList<>();

      public Node(String id, String treeLabel, String fullLabel) {
         this.id = id;
         this.treeLabel = treeLabel;
         this.fullLabel = fullLabel;
      }
   }
}
