package mchorse.bbs_mod.film.replays.tracks;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.entities.EntityState;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TrackStyle {
   private static final Map<String, Integer> COLORS = new HashMap<>();
   private static final Map<String, Icon> ICONS = new HashMap<>();
   private static final Map<String, IKey> LABELS = new HashMap<>();
   private static final int MODEL_TRACK = 10317055;
   private static final int HOTBAR_FIRST = 16746530;
   private static final int HOTBAR_LAST = 14689374;
   private static final int OFF_HAND = 16726644;
   private static final int ARMOR_HEAD = 9425151;
   private static final int ARMOR_CHEST = 7320816;
   private static final int ARMOR_LEGS = 5675227;
   private static final int ARMOR_FEET = 4226240;

   public static void registerLabel(String property, IKey label) {
      LABELS.put(property, Objects.requireNonNull(label));
   }

   public static IKey label(TrackId id) {
      return id.kind() == TrackKind.PROPERTY && LABELS.containsKey(id.subject()) ? LABELS.get(id.subject()) : IKey.constant(id.label());
   }

   public static void setup() {
      setupColors();
      setupIcons();
   }

   public static void register(String property, Icon icon, int color) {
      ICONS.put(property, icon);
      COLORS.put(property, color & 16777215);
   }

   private static void setupColors() {
      putColors(16728153, "x", "vX", "stick_lx", "stick_rx", "extra1_x", "extra2_x", "user1", "user5", "frequency", "offset_x");
      putColors(5888320, "y", "vY", "stick_ly", "stick_ry", "trigger_l", "trigger_r", "extra1_y", "extra2_y", "user3", "count", "offset_y", "transform");
      putColors(4223999, "z", "vZ", "user4", "offset_z");
      putColors(16777011, "yaw", "lighting");
      putColors(3407871, "pitch");
      putColors(16738047, "bodyYaw", "actions", "settings");
      putColors(16746530, "pose_overlay", "user2", "user6");
      setupItemColors();
      COLORS.put("visible", 16777215);
      COLORS.put("pose", 16728153);
      COLORS.put("physics_targets", 16738047);
      COLORS.put("transform_overlay", 11206400);
      COLORS.put("color", 16759552);
      COLORS.put("color_overlay", 12872447);
      COLORS.put("culling", 8952251);
      putColors(14266943, "smoothness", "metallic", "sss", "pixel_emission", "relief");
      COLORS.put("shape_keys", 16752033);
      COLORS.put("model", 10317055);
   }

   private static void setupItemColors() {
      int last = 8;

      for (int i = 0; i <= last; i++) {
         COLORS.put(ReplayKeyframes.hotbarChannelId(i), Colors.lerp(16746530, 14689374, (float)i / (float)last) & 16777215);
      }

      COLORS.put("item_off_hand", 16726644);
      COLORS.put("item_head", 9425151);
      COLORS.put("item_chest", 7320816);
      COLORS.put("item_legs", 5675227);
      COLORS.put("item_feet", 4226240);
      COLORS.put("selected_slot", 16777215);
   }

   private static void putColors(int color, String... keys) {
      for (String key : keys) {
         COLORS.put(key, color);
      }
   }

   private static void putIcons(Icon icon, String... keys) {
      for (String key : keys) {
         ICONS.put(key, icon);
      }
   }

   private static Icon stateIcon(EntityState state) {
      return switch (state) {
         case SNEAKING -> Icons.ARROW_DOWN;
         case SPRINTING -> Icons.ARROW_RIGHT;
         case GROUNDED -> Icons.SLAB;
         case SWIMMING -> Icons.DROP;
         case RIDING -> Icons.CHICKEN;
         case FLYING -> Icons.HELICOPTER;
         case GLIDING -> Icons.PLANE;
      };
   }

   private static void setupIcons() {
      putIcons(Icons.X, "x", "vX", "offsetX", "offset_x", "anchorX");
      putIcons(Icons.Y, "y", "vY", "offsetY", "offset_y", "anchorY");
      putIcons(Icons.Z, "z", "vZ", "offset_z");
      putIcons(Icons.VERTICAL, "yaw", "pitch", "scattering_pitch");
      putIcons(Icons.HORIZONTAL, "headYaw", "bodyYaw", "scattering_yaw", "max");
      ICONS.put("rotation", Icons.ORBIT);

      for (EntityState state : EntityState.values()) {
         ICONS.put(state.id, stateIcon(state));
      }

      ICONS.put("damage", Icons.SKULL);
      ICONS.put("velocity", Icons.ARROW_RIGHT);
      ICONS.put("leaning", Icons.ARC);
      ICONS.put("roll", Icons.ORBIT);
      ICONS.put("visible", Icons.VISIBLE);
      ICONS.put("texture", Icons.MATERIAL);
      ICONS.put("model", Icons.POSE);
      ICONS.put("color", Icons.BUCKET);
      ICONS.put("color_overlay", Icons.COLOR);
      ICONS.put("lighting", Icons.LIGHT);
      ICONS.put("culling", Icons.CONVERT);
      putIcons(Icons.MATERIAL, "smoothness", "metallic", "sss", "pixel_emission", "relief");
      ICONS.put("actions", Icons.CONVERT);
      ICONS.put("shape_keys", Icons.HEART_ALT);
      ICONS.put("anchor", Icons.LINK);
      ICONS.put("billboard", Icons.CAMERA);
      ICONS.put("shading", Icons.SUN);
      ICONS.put("crop", Icons.FULLSCREEN);
      ICONS.put("block_state", Icons.BLOCK);
      ICONS.put("item_stack", Icons.SHARD);
      ICONS.put("modelTransform", Icons.SPACE_LOCAL);
      ICONS.put("scale", Icons.SCALE);
      ICONS.put("mobId", Icons.CHICKEN);
      ICONS.put("mobNbt", Icons.CODE);
      ICONS.put("length", Icons.LINE);
      ICONS.put("loop", Icons.REFRESH);
      ICONS.put("pose", Icons.POSE);
      ICONS.put("transform", Icons.ALL_DIRECTIONS);
      ICONS.put("text", Icons.FONT);
      ICONS.put("anchorLines", Icons.LIST);
      putIcons(Icons.FADING, "shadowX", "shadowY");
      ICONS.put("shadowColor", Icons.COLOR);
      ICONS.put("background", Icons.SQUARE);
      ICONS.put("offset", Icons.OUTLINE);
      putIcons(Icons.LEFT_STICK, "stick_lx", "stick_ly");
      putIcons(Icons.RIGHT_STICK, "stick_rx", "stick_ry");
      putIcons(Icons.TRIGGER, "trigger_l", "trigger_r");
      putIcons(Icons.CURVES, "extra1_x", "extra1_y", "extra2_x", "extra2_y");
      setupItemIcons();
      putIcons(Icons.PARTICLE, "user1", "user2", "user3", "user4", "user5", "user6");
      ICONS.put("paused", Icons.TIME);
      ICONS.put("frequency", Icons.STOPWATCH);
      ICONS.put("count", Icons.BUCKET);
      ICONS.put("settings", Icons.GEAR);
      ICONS.put("physics_targets", Icons.PHYSICS);
   }

   private static void setupItemIcons() {
      for (int i = 0; i < 9; i++) {
         ICONS.put(ReplayKeyframes.hotbarChannelId(i), Icons.HOTBAR);
      }

      ICONS.put("item_off_hand", Icons.LIMB);
      ICONS.put("item_head", Icons.ARMOR_HELMET);
      ICONS.put("item_chest", Icons.ARMOR_CHESTPLATE);
      ICONS.put("item_legs", Icons.ARMOR_LEGGINGS);
      ICONS.put("item_feet", Icons.ARMOR_BOOTS);
      ICONS.put("selected_slot", Icons.POINTER);
   }

   public static Icon icon(String key) {
      String topLevel = StringUtils.fileName(key);
      if (topLevel.startsWith("pose_overlay")) {
         return ICONS.get("pose");
      } else {
         return topLevel.startsWith("transform_overlay") ? ICONS.get("transform") : ICONS.getOrDefault(topLevel, Icons.NONE);
      }
   }

   public static int color(String key) {
      String topLevel = StringUtils.fileName(key);
      if (topLevel.startsWith("pose_overlay")) {
         return COLORS.get("pose_overlay");
      } else if (topLevel.startsWith("transform_overlay")) {
         return COLORS.get("transform_overlay");
      } else {
         return COLORS.containsKey(topLevel) ? COLORS.get(topLevel) : 4223999;
      }
   }
}
