package mchorse.bbs_mod.settings.values.ui;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.MathUtils;

public class ValueEditorLayout extends BaseValue {
   private static final int VERSION = 1;
   public static final String FILM = "film";
   public static final String FILM_CAMERA = "film.camera";
   public static final String FILM_REPLAY = "film.replay";
   public static final String PARTICLE = "particle";
   private final Map<String, EditorLayoutNode> layouts = new LinkedHashMap<>();
   private final Set<String> bound = new HashSet<>();
   private final Map<String, Set<String>> hiddenByLayout = new LinkedHashMap<>();
   private final Set<String> unlockedDocks = new HashSet<>();
   private float stateEditorSizeH = 0.7F;
   private float stateEditorSizeV = 0.25F;
   private int keyframeLabelWidth = 120;
   private final Map<String, Float> splitSizes = new LinkedHashMap<>();

   public ValueEditorLayout(String id) {
      super(id);
   }

   public EditorLayoutNode getLayout(String id, Supplier<EditorLayoutNode> defaultSupplier) {
      EditorLayoutNode root = this.layouts.get(id);
      return root == null ? defaultSupplier.get() : root;
   }

   public void setLayout(String id, EditorLayoutNode root) {
      BaseValue.edit(this, v -> {
         if (root == null) {
            this.layouts.remove(id);
         } else {
            this.layouts.put(id, root);
         }
      });
   }

   public boolean isBound(String id) {
      return this.bound.contains(id);
   }

   public void setBound(String id, boolean isBound, EditorLayoutNode seed) {
      BaseValue.edit(this, v -> {
         if (isBound) {
            this.bound.add(id);
            if (!this.layouts.containsKey(id) && seed != null) {
               this.layouts.put(id, seed);
            }
         } else {
            this.bound.remove(id);
            this.layouts.remove(id);
         }
      });
   }

   public Set<String> getHiddenPanels(String id) {
      Set<String> hidden = this.hiddenByLayout.get(id);
      return hidden == null ? new HashSet<>() : new HashSet<>(hidden);
   }

   public void setHiddenPanels(String id, Set<String> hidden) {
      BaseValue.edit(this, v -> {
         if (hidden != null && !hidden.isEmpty()) {
            this.hiddenByLayout.put(id, new HashSet<>(hidden));
         } else {
            this.hiddenByLayout.remove(id);
         }
      });
   }

   public boolean isDockUnlocked(String dockId) {
      return this.unlockedDocks.contains(dockId);
   }

   public void setDockUnlocked(String dockId, boolean unlocked) {
      BaseValue.edit(this, v -> {
         if (unlocked) {
            this.unlockedDocks.add(dockId);
         } else {
            this.unlockedDocks.remove(dockId);
         }
      });
   }

   public void setStateEditorSizeH(float stateEditorSizeH) {
      BaseValue.edit(this, v -> this.stateEditorSizeH = stateEditorSizeH);
   }

   public void setStateEditorSizeV(float stateEditorSizeV) {
      BaseValue.edit(this, v -> this.stateEditorSizeV = stateEditorSizeV);
   }

   public float getStateEditorSizeH() {
      return MathUtils.clamp(this.stateEditorSizeH, 0.1F, 0.9F);
   }

   public float getStateEditorSizeV() {
      return MathUtils.clamp(this.stateEditorSizeV, 0.1F, 0.9F);
   }

   public int getKeyframeLabelWidth() {
      return MathUtils.clamp(this.keyframeLabelWidth, 40, 400);
   }

   public void setKeyframeLabelWidth(int keyframeLabelWidth) {
      BaseValue.edit(this, v -> this.keyframeLabelWidth = MathUtils.clamp(keyframeLabelWidth, 40, 400));
   }

   public float getSplitSize(String key, float defaultValue) {
      Float size = this.splitSizes.get(key);
      return size == null ? defaultValue : size;
   }

   public void setSplitSize(String key, float value) {
      BaseValue.edit(this, v -> this.splitSizes.put(key, value));
   }

   @Override
   public BaseType toData() {
      MapType data = new MapType();
      MapType layouts = new MapType();
      ListType bound = new ListType();

      for (Entry<String, EditorLayoutNode> entry : this.layouts.entrySet()) {
         layouts.put(entry.getKey(), entry.getValue().toData());
      }

      for (String id : this.bound) {
         bound.addString(id);
      }

      data.putInt("version", 1);
      data.put("layouts", layouts);
      if (!bound.isEmpty()) {
         data.put("bound", bound);
      }

      MapType hidden = new MapType();

      for (Entry<String, Set<String>> entry : this.hiddenByLayout.entrySet()) {
         ListType ids = new ListType();

         for (String id : entry.getValue()) {
            ids.addString(id);
         }

         hidden.put(entry.getKey(), ids);
      }

      if (!hidden.isEmpty()) {
         data.put("hidden", hidden);
      }

      ListType unlocked = new ListType();

      for (String id : this.unlockedDocks) {
         unlocked.addString(id);
      }

      if (!unlocked.isEmpty()) {
         data.put("unlocked_docks", unlocked);
      }

      data.putFloat("state_editor_size_h", this.stateEditorSizeH);
      data.putFloat("state_editor_size_v", this.stateEditorSizeV);
      data.putInt("keyframe_label_width", this.keyframeLabelWidth);
      MapType splits = new MapType();

      for (Entry<String, Float> entry : this.splitSizes.entrySet()) {
         splits.putFloat(entry.getKey(), entry.getValue());
      }

      if (!splits.isEmpty()) {
         data.put("splits", splits);
      }

      return data;
   }

   @Override
   public void fromData(BaseType data) {
      this.layouts.clear();
      this.bound.clear();
      this.hiddenByLayout.clear();
      this.unlockedDocks.clear();
      this.splitSizes.clear();
      if (data.isMap()) {
         MapType map = data.asMap();
         if (map.has("layouts")) {
            MapType layouts = map.getMap("layouts");

            for (String id : layouts.keys()) {
               EditorLayoutNode root = EditorLayoutNode.fromData(layouts.get(id));
               if (root != null) {
                  this.layouts.put(id, root);
               }
            }

            for (BaseType idx : map.getList("bound")) {
               if (idx != null && idx.isString()) {
                  this.bound.add(idx.asString());
               }
            }
         } else {
            this.readLegacyLayouts(map);
         }

         MapType hiddenMap = map.getMap("hidden");

         for (String idxx : hiddenMap.keys()) {
            Set<String> ids = new HashSet<>();

            for (BaseType panelId : hiddenMap.getList(idxx)) {
               if (panelId != null && panelId.isString()) {
                  ids.add(panelId.asString());
               }
            }

            if (!ids.isEmpty()) {
               this.hiddenByLayout.put(idxx, ids);
            }
         }

         for (BaseType idxx : map.getList("unlocked_docks")) {
            if (idxx != null && idxx.isString()) {
               this.unlockedDocks.add(idxx.asString());
            }
         }

         this.stateEditorSizeH = map.getFloat("state_editor_size_h", 0.7F);
         this.stateEditorSizeV = map.getFloat("state_editor_size_v", 0.25F);
         this.keyframeLabelWidth = map.getInt("keyframe_label_width", 120);
         MapType splits = map.getMap("splits");

         for (String key : splits.keys()) {
            BaseType size = splits.get(key);
            if (BaseType.isNumeric(size)) {
               this.splitSizes.put(key, size.asNumeric().floatValue());
            }
         }
      }
   }

   private void readLegacyLayouts(MapType map) {
      EditorLayoutNode particle = EditorLayoutNode.fromData(map.get("particle_layout"));
      if (particle != null) {
         this.layouts.put("particle", particle);
      }

      EditorLayoutNode film = EditorLayoutNode.fromData(map.get("film_layout"));
      if (film == null && (map.has("main_size_v") || map.has("editor_size_v"))) {
         film = migrateLegacyFilmRatios(map.getFloat("main_size_v", 0.66F), map.getFloat("editor_size_v", 0.5F));
      }

      if (film != null) {
         this.layouts.put("film", film);
      }

      MapType editorLayouts = map.getMap("film_editor_layouts");
      MapType bindings = map.getMap("film_editor_layout_bindings");
      this.readLegacyFilmEditor(editorLayouts, bindings, "camera", "film.camera");
      this.readLegacyFilmEditor(editorLayouts, bindings, "replay", "film.replay");
   }

   private void readLegacyFilmEditor(MapType layouts, MapType bindings, String legacyId, String id) {
      EditorLayoutNode root = EditorLayoutNode.fromData(layouts.get(legacyId));
      if (root != null) {
         this.layouts.put(id, root);
      }

      if (bindings.getBool(legacyId)) {
         this.bound.add(id);
      }
   }

   private static EditorLayoutNode migrateLegacyFilmRatios(float mainRatio, float smallRatio) {
      EditorLayoutNode root = EditorLayoutNode.defaultFilmLayout();
      if (!(root instanceof EditorLayoutNode.SplitterNode splitter)) {
         return root;
      } else {
         Map<EditorLayoutNode.SplitterNode, Float> ratios = new HashMap<>();
         ratios.put(splitter, mainRatio);
         if (splitter.getSecond() instanceof EditorLayoutNode.SplitterNode) {
            ratios.put((EditorLayoutNode.SplitterNode)splitter.getSecond(), smallRatio);
         }

         return EditorLayoutNode.copyWithSplitterRatios(root, ratios);
      }
   }
}
