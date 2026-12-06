package mchorse.bbs_mod.ui;

import mchorse.bbs_mod.ui.utils.keys.KeyCombo;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Keys {
   public static final KeyCombo DESELECT = new KeyCombo("deselect", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_DESELECT, 68, 341);
   public static final KeyCombo KEYBINDS = new KeyCombo("keybinds", UIKeys.KEYS_LIST, 298);
   public static final KeyCombo NEXT = new KeyCombo("next", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_NEXT, 262).repeatable();
   public static final KeyCombo PLAUSE = new KeyCombo("plause", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_PLAUSE, 32);
   public static final KeyCombo PREV = new KeyCombo("prev", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_PREV, 263).repeatable();
   public static final KeyCombo REDO = new KeyCombo("redo", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_REDO, 89, 341);
   public static final KeyCombo UNDO = new KeyCombo("undo", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_UNDO, 90, 341);
   public static final KeyCombo COPY = new KeyCombo("copy", UIKeys.GENERAL_COPY, 67, 341);
   public static final KeyCombo CUT = new KeyCombo("cut", UIKeys.GENERAL_CUT, 88, 341);
   public static final KeyCombo PASTE = new KeyCombo("paste", UIKeys.GENERAL_PASTE, 86, 341);
   public static final KeyCombo PRESETS = new KeyCombo("presets", UIKeys.GENERAL_PRESETS, 86, 340, 341);
   public static final KeyCombo SAVE = new KeyCombo("save", UIKeys.GENERAL_SAVE, 83, 341);
   public static final KeyCombo DELETE = new KeyCombo("delete", UIKeys.GENERAL_REMOVE, 261);
   public static final KeyCombo CONFIRM = new KeyCombo("confirm", UIKeys.GENERAL_CONFIRM, 257, 341);
   public static final KeyCombo CLOSE = new KeyCombo("close", UIKeys.GENERAL_CLOSE, 256);
   public static final KeyCombo UI_SCALE_INC = new KeyCombo("ui_scale_inc", UIKeys.KEYS_UI_SCALE_INC, 61, 341).repeatable();
   public static final KeyCombo UI_SCALE_DEC = new KeyCombo("ui_scale_dec", UIKeys.KEYS_UI_SCALE_DEC, 45, 341).repeatable();
   public static final KeyCombo ADD_AT_CURSOR = new KeyCombo("add_at_cursor", UIKeys.CAMERA_TIMELINE_CONTEXT_ADD_AT_CURSOR, 65, 340).categoryKey("camera");
   public static final KeyCombo ADD_AT_TICK = new KeyCombo("add_at_tick", UIKeys.CAMERA_TIMELINE_CONTEXT_ADD_AT_TICK, 65, 342).categoryKey("camera");
   public static final KeyCombo ADD_ON_TOP = new KeyCombo("add_on_top", UIKeys.CAMERA_TIMELINE_CONTEXT_ADD_ON_TOP, 65, 340, 342).categoryKey("camera");
   public static final KeyCombo CLIP_CUT = new KeyCombo("clip_cut", UIKeys.CAMERA_TIMELINE_CONTEXT_CUT, 67, 342).categoryKey("camera");
   public static final KeyCombo CLIP_DURATION = new KeyCombo("clip_duration", UIKeys.CAMERA_TIMELINE_CONTEXT_SHIFT_DURATION, 77).categoryKey("camera");
   public static final KeyCombo CLIP_ENABLE = new KeyCombo("clip_enable", UIKeys.CAMERA_TIMELINE_KEYS_ENABLED, 74).categoryKey("camera");
   public static final KeyCombo CLIP_SELECT_ALL = new KeyCombo("clip_select_all", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_SELECT_ALL, 65, 341).categoryKey("camera");
   public static final KeyCombo CLIP_SELECT_TRACK = new KeyCombo("clip_select_track", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_SELECT_TRACK, 65, 341, 340)
      .categoryKey("camera");
   public static final KeyCombo CLIP_SELECT_TRACK_BEFORE = new KeyCombo(
         "clip_select_track_before", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_SELECT_TRACK_BEFORE, 44, 341, 340
      )
      .categoryKey("camera");
   public static final KeyCombo CLIP_SELECT_TRACK_AFTER = new KeyCombo(
         "clip_select_track_after", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_SELECT_TRACK_AFTER, 46, 341, 340
      )
      .categoryKey("camera");
   public static final KeyCombo CLIP_LAYER_UP = new KeyCombo("clip_layer_up", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_LAYER_UP, 265, 342)
      .repeatable()
      .categoryKey("camera");
   public static final KeyCombo CLIP_LAYER_DOWN = new KeyCombo("clip_layer_down", UIKeys.CAMERA_EDITOR_KEYS_CLIPS_LAYER_DOWN, 264, 342)
      .repeatable()
      .categoryKey("camera");
   public static final KeyCombo CLIP_SHIFT = new KeyCombo("clip_shift", UIKeys.CAMERA_TIMELINE_CONTEXT_SHIFT, 83, 340).categoryKey("camera");
   public static final KeyCombo CLIP_SELECT_AFTER = new KeyCombo("clip_select_after", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_SELECT_AFTER, 46, 341)
      .categoryKey("camera");
   public static final KeyCombo CLIP_SELECT_BEFORE = new KeyCombo("clip_select_before", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_SELECT_BEFORE, 44, 341)
      .categoryKey("camera");
   public static final KeyCombo FLIGHT = new KeyCombo("flight", UIKeys.CAMERA_EDITOR_KEYS_MODES_FLIGHT, 70).categoryKey("camera");
   public static final KeyCombo LOOPING = new KeyCombo("looping", UIKeys.CAMERA_EDITOR_KEYS_MODES_LOOPING, 76).categoryKey("camera");
   public static final KeyCombo LOOPING_SET_MAX = new KeyCombo("looping_set_max", UIKeys.CAMERA_EDITOR_KEYS_LOOPING_SET_MAX, 93).categoryKey("camera");
   public static final KeyCombo LOOPING_SET_MIN = new KeyCombo("looping_set_min", UIKeys.CAMERA_EDITOR_KEYS_LOOPING_SET_MIN, 91).categoryKey("camera");
   public static final KeyCombo NEXT_CLIP = new KeyCombo("next_clip", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_NEXT_CLIP, 262, 340).repeatable().categoryKey("camera");
   public static final KeyCombo PREV_CLIP = new KeyCombo("prev_clip", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_PREV_CLIP, 263, 340).repeatable().categoryKey("camera");
   public static final KeyCombo JUMP_FORWARD = new KeyCombo("jump_forward", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_JUMP_FORWARD, 265)
      .repeatable()
      .categoryKey("camera");
   public static final KeyCombo JUMP_BACKWARD = new KeyCombo("jump_backward", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_JUMP_BACKWARD, 264)
      .repeatable()
      .categoryKey("camera");
   public static final KeyCombo FADE_IN = new KeyCombo("fade_in", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_FADE_IN, 44).categoryKey("camera");
   public static final KeyCombo FADE_OUT = new KeyCombo("fade_out", UIKeys.CAMERA_EDITOR_KEYS_EDITOR_FADE_OUT, 46).categoryKey("camera");
   public static final KeyCombo MARKER_ADD = new KeyCombo("marker_add", UIKeys.FILM_MARKERS_KEYS_ADD, 77, 341).categoryKey("camera");
   public static final KeyCombo MARKER_NEXT = new KeyCombo("marker_next", UIKeys.FILM_MARKERS_KEYS_NEXT, 262, 341).repeatable().categoryKey("camera");
   public static final KeyCombo MARKER_PREV = new KeyCombo("marker_prev", UIKeys.FILM_MARKERS_KEYS_PREV, 263, 341).repeatable().categoryKey("camera");
   public static final KeyCombo FLIGHT_FORWARD = new KeyCombo("flight_forward", UIKeys.CAMERA_FLIGHT_FLIGHT_FORWARD, 87).categoryKey("flight");
   public static final KeyCombo FLIGHT_BACKWARD = new KeyCombo("flight_backward", UIKeys.CAMERA_FLIGHT_FLIGHT_BACKWARD, 83).categoryKey("flight");
   public static final KeyCombo FLIGHT_LEFT = new KeyCombo("flight_left", UIKeys.CAMERA_FLIGHT_FLIGHT_LEFT, 65).categoryKey("flight");
   public static final KeyCombo FLIGHT_RIGHT = new KeyCombo("flight_right", UIKeys.CAMERA_FLIGHT_FLIGHT_RIGHT, 68).categoryKey("flight");
   public static final KeyCombo FLIGHT_UP = new KeyCombo("flight_up", UIKeys.CAMERA_FLIGHT_FLIGHT_UP, 32).categoryKey("flight");
   public static final KeyCombo FLIGHT_DOWN = new KeyCombo("flight_down", UIKeys.CAMERA_FLIGHT_FLIGHT_DOWN, 340).categoryKey("flight");
   public static final KeyCombo FLIGHT_TILT_UP = new KeyCombo("flight_tilt_up", UIKeys.CAMERA_FLIGHT_FLIGHT_TILT_UP, 265).categoryKey("flight");
   public static final KeyCombo FLIGHT_TILT_DOWN = new KeyCombo("flight_tilt_down", UIKeys.CAMERA_FLIGHT_FLIGHT_TILT_DOWN, 264).categoryKey("flight");
   public static final KeyCombo FLIGHT_PAN_LEFT = new KeyCombo("flight_pan_left", UIKeys.CAMERA_FLIGHT_FLIGHT_PAN_LEFT, 263).categoryKey("flight");
   public static final KeyCombo FLIGHT_PAN_RIGHT = new KeyCombo("flight_pan_right", UIKeys.CAMERA_FLIGHT_FLIGHT_PAN_RIGHT, 262).categoryKey("flight");
   public static final KeyCombo OPEN_UTILITY_PANEL = new KeyCombo("utility_panel", UIKeys.UTILITY_TITLE, 295).categoryKey("dashboard");
   public static final KeyCombo OPEN_SETTINGS = new KeyCombo("settings", UIKeys.CONFIG_TITLE, 83, 341, 342).categoryKey("dashboard");
   public static final KeyCombo OPEN_DATA_MANAGER = new KeyCombo("data_manager", UIKeys.PANELS_KEYS_OPEN_DATA_MANAGER, 78).categoryKey("dashboard");
   public static final KeyCombo OPEN_NEW_TAB = new KeyCombo("new_tab", UIKeys.PANELS_KEYS_OPEN_NEW_TAB, 78, 341).categoryKey("dashboard");
   public static final KeyCombo TOGGLE_VISIBILITY = new KeyCombo("toggle", UIKeys.DASHBOARD_CONTEXT_TOGGLE_VISIBILITY, 290).categoryKey("dashboard");
   public static final KeyCombo TOGGLE_DEBUG = new KeyCombo("toggle_debug", UIKeys.DASHBOARD_KEYS_TOGGLE_DEBUG, 294).categoryKey("dashboard");
   public static final KeyCombo FORMS_FOCUS = new KeyCombo("focus", UIKeys.FORMS_LIST_CONTEXT_FOCUS, 70, 341).categoryKey("forms");
   public static final KeyCombo FORMS_PICK = new KeyCombo("pick", UIKeys.GENERAL_PICK, 80).categoryKey("forms");
   public static final KeyCombo FORMS_EDIT = new KeyCombo("edit", UIKeys.GENERAL_EDIT, 69).categoryKey("forms");
   public static final KeyCombo FORMS_PICK_ALT = new KeyCombo("pick_alt", UIKeys.GENERAL_PICK, 80, 340).categoryKey("forms");
   public static final KeyCombo FORMS_EDIT_ALT = new KeyCombo("edit_alt", UIKeys.GENERAL_EDIT, 69, 340).categoryKey("forms");
   public static final KeyCombo FORMS_PICK_TEXTURE = new KeyCombo("pick_texture", UIKeys.FORMS_EDITOR_MODEL_PICK_TEXTURE, 80, 340).categoryKey("forms");
   public static final KeyCombo FORMS_OPEN_STATES_EDITOR = new KeyCombo("open_states_editor", UIKeys.FORMS_EDITOR_STATES_OPEN, 92).categoryKey("forms");
   public static final KeyCombo FORMS_TOGGLE_BODY_PART_GIZMO = new KeyCombo("toggle_body_part_gizmo", UIKeys.FORMS_EDITOR_BODY_PART_GIZMO, 81, 341)
      .categoryKey("forms");
   public static final KeyCombo FORMS_CENTER_CAMERA = new KeyCombo("center_camera", UIKeys.FORMS_EDITOR_KEYS_CENTER_CAMERA, 67).categoryKey("forms");
   public static final KeyCombo PIXEL_SWAP = new KeyCombo("swap", UIKeys.TEXTURES_KEYS_SWAP, 88).categoryKey("pixels");
   public static final KeyCombo PIXEL_PICK = new KeyCombo("pick", UIKeys.TEXTURES_KEYS_PICK, 82).categoryKey("pixels");
   public static final KeyCombo PIXEL_TOOL_BRUSH = new KeyCombo("tool_brush", UIKeys.TEXTURES_KEYS_TOOL_BRUSH, 66).categoryKey("pixels");
   public static final KeyCombo PIXEL_TOOL_ERASER = new KeyCombo("tool_eraser", UIKeys.TEXTURES_KEYS_TOOL_ERASER, 69).categoryKey("pixels");
   public static final KeyCombo PIXEL_TOOL_MOVE = new KeyCombo("tool_move", UIKeys.TEXTURES_KEYS_TOOL_MOVE, 86).categoryKey("pixels");
   public static final KeyCombo PIXEL_TOOL_FILL = new KeyCombo("tool_fill", UIKeys.TEXTURES_KEYS_TOOL_FILL, 70).categoryKey("pixels");
   public static final KeyCombo PIXEL_TOOL_SELECTION = new KeyCombo("tool_selection", UIKeys.TEXTURES_TOOLS_SELECTION, 77).categoryKey("pixels");
   public static final KeyCombo PIXEL_DESELECT = new KeyCombo("deselect", UIKeys.TEXTURES_DESELECT, 68, 341).categoryKey("pixels");
   public static final KeyCombo PIXEL_COPY_HEX = new KeyCombo("copy_hex", UIKeys.TEXTURES_VIEWER_CONTEXT_COPY_HEX, 67, 341, 340).categoryKey("pixels");
   public static final KeyCombo PIXEL_BRUSH_DEC = new KeyCombo("brush_dec", UIKeys.TEXTURES_KEYS_BRUSH_DEC, 91).repeatable().categoryKey("pixels");
   public static final KeyCombo PIXEL_BRUSH_INC = new KeyCombo("brush_inc", UIKeys.TEXTURES_KEYS_BRUSH_INC, 93).repeatable().categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_PREV = new KeyCombo("frame_prev", UIKeys.TEXTURES_KEYS_FRAME_PREV, 44).repeatable().categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_NEXT = new KeyCombo("frame_next", UIKeys.TEXTURES_KEYS_FRAME_NEXT, 46).repeatable().categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_FIRST = new KeyCombo("frame_first", UIKeys.TEXTURES_KEYS_FRAME_FIRST, 44, 340).categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_LAST = new KeyCombo("frame_last", UIKeys.TEXTURES_KEYS_FRAME_LAST, 46, 340).categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_ADD = new KeyCombo("frame_add", UIKeys.TEXTURES_KEYS_FRAME_ADD, 78, 342).categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_ADD_EMPTY = new KeyCombo("frame_add_empty", UIKeys.TEXTURES_KEYS_FRAME_ADD_EMPTY, 78, 342, 340)
      .categoryKey("pixels");
   public static final KeyCombo PIXEL_FRAME_PLAY = new KeyCombo("frame_play", UIKeys.TEXTURES_FRAMES_PLAY, 32).categoryKey("pixels");
   public static final KeyCombo PIXEL_CLEAR = new KeyCombo("clear", UIKeys.TEXTURES_KEYS_CLEAR, 261).categoryKey("pixels");
   public static final KeyCombo PIXEL_FLIP_H = new KeyCombo("flip_h", UIKeys.TEXTURES_KEYS_FLIP_H, 72, 340).categoryKey("pixels");
   public static final KeyCombo PIXEL_FLIP_V = new KeyCombo("flip_v", UIKeys.TEXTURES_KEYS_FLIP_V, 86, 340).categoryKey("pixels");
   public static final KeyCombo KEYFRAMES_MAXIMIZE = new KeyCombo("maximize", UIKeys.KEYFRAMES_CONTEXT_MAXIMIZE, 268).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_ALL = new KeyCombo("select_all", UIKeys.KEYFRAMES_CONTEXT_SELECT_ALL, 65, 341).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_TRACK = new KeyCombo("select_track", UIKeys.KEYFRAMES_KEYS_SELECT_TRACK, 65, 341, 340)
      .categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_TRACK_LEFT = new KeyCombo("select_track_left", UIKeys.KEYFRAMES_KEYS_SELECT_TRACK_LEFT, 44, 341, 340)
      .categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_TRACK_RIGHT = new KeyCombo("select_track_right", UIKeys.KEYFRAMES_KEYS_SELECT_TRACK_RIGHT, 46, 341, 340)
      .categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_INTERP = new KeyCombo("interp", UIKeys.KEYFRAMES_KEYS_TOGGLE_INTERP, 84, 340).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_LEFT = new KeyCombo("select_left", UIKeys.KEYFRAMES_KEYS_SELECT_LEFT, 44, 341).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_RIGHT = new KeyCombo("select_right", UIKeys.KEYFRAMES_KEYS_SELECT_RIGHT, 46, 341).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_SAME = new KeyCombo("select_same", UIKeys.KEYFRAMES_KEYS_SELECT_SAME, 76).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SCALE_TIME = new KeyCombo("scale_time", UIKeys.KEYFRAMES_KEYS_SCALE_TIME, 86).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_STACK_KEYFRAMES = new KeyCombo("stack_keyframes", UIKeys.KEYFRAMES_KEYS_STACK_KEYFRAMES, 66).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_PREV = new KeyCombo("select_prev", UIKeys.KEYFRAMES_KEYS_SELECT_PREV, 91)
      .repeatable()
      .categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SELECT_NEXT = new KeyCombo("select_next", UIKeys.KEYFRAMES_KEYS_SELECT_NEXT, 93)
      .repeatable()
      .categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_SPREAD = new KeyCombo("spread", UIKeys.KEYFRAMES_CONTEXT_SPREAD, 66, 342).categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_ADJUST_VALUES = new KeyCombo("adjust_values", UIKeys.KEYFRAMES_CONTEXT_ADJUST_VALUES, 78, 340)
      .categoryKey("keyframes");
   public static final KeyCombo KEYFRAMES_FLIP = new KeyCombo("flip", UIKeys.KEYFRAMES_CONTEXT_FLIP, 70, 341).categoryKey("keyframes");
   public static final KeyCombo CYCLE_PANELS = new KeyCombo("cycle_panels", UIKeys.WORLD_KEYS_CYCLE_PANELS, 258).categoryKey("world");
   public static final KeyCombo TRANSFORMATIONS_TRANSLATE = new KeyCombo("translate", UIKeys.TRANSFORMS_TRANSLATE, 71).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_SCALE = new KeyCombo("scale", UIKeys.TRANSFORMS_SCALE, 83).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_ROTATE = new KeyCombo("rotate", UIKeys.TRANSFORMS_ROTATE, 82).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_RESET = new KeyCombo("reset", UIKeys.TRANSFORMS_CONTEXT_RESET, 82, 340).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_X = new KeyCombo("x", UIKeys.GENERAL_X, 88).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_Y = new KeyCombo("y", UIKeys.GENERAL_Y, 89).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_Z = new KeyCombo("z", UIKeys.GENERAL_Z, 90).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_TOGGLE_AXES = new KeyCombo("toggle_axes", UIKeys.TRANSFORMS_KEYS_TOGGLE_AXES, 297)
      .categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_HIDE_GIZMO = new KeyCombo("hide_gizmo", UIKeys.TRANSFORMS_KEYS_HIDE_GIZMO, 342).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_SPACE_MENU = new KeyCombo("toggle_local", UIKeys.TRANSFORMS_SPACE_OPEN, 81).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_ROTATION_MODE = new KeyCombo("rotation_mode", UIKeys.TRANSFORMS_KEYS_ROTATION_MODE, 81, 340)
      .categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_TOGGLE_FIX = new KeyCombo("toggle_fix", UIKeys.TRANSFORMS_KEYS_TOGGLE_FIX, 89).categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_MIRROR_EDIT = new KeyCombo("mirror_edit", UIKeys.TRANSFORMS_KEYS_MIRROR_EDIT, 70, 340)
      .categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_COPY_WORLD = new KeyCombo("copy_world", UIKeys.TRANSFORMS_CONTEXT_COPY_WORLD, 67, 341, 340, 342)
      .categoryKey("transformations");
   public static final KeyCombo TRANSFORMATIONS_PASTE_WORLD = new KeyCombo("paste_world", UIKeys.TRANSFORMS_CONTEXT_PASTE_WORLD, 86, 341, 340, 342)
      .categoryKey("transformations");
   public static final KeyCombo FILM_CONTROLLER_START_RECORDING = new KeyCombo("start_recording", UIKeys.FILM_CONTROLLER_KEYS_START_RECORDING, 82, 341)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_INSERT_FRAME = new KeyCombo("insert_frame", UIKeys.FILM_CONTROLLER_KEYS_INSERT_FRAME, 73)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_CONTROL = new KeyCombo("toggle_control", UIKeys.FILM_CONTROLLER_KEYS_TOGGLE_CONTROL, 72)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_ORBIT_MODE = new KeyCombo("toggle_orbit_mode", UIKeys.FILM_CONTROLLER_KEYS_CHANGE_CAMERA_MODE, 292)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_ORTHO = new KeyCombo("toggle_ortho", UIKeys.FILM_CONTROLLER_KEYS_TOGGLE_ORTHO, 325)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TELEPORT_ORBIT = new KeyCombo("teleport_orbit_record", UIKeys.FILM_CONTROLLER_KEYS_TELEPORT_ORBIT, 67)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_ATTACH_ORBIT = new KeyCombo("attach_orbit_record", UIKeys.FILM_CONTROLLER_KEYS_ATTACH_ORBIT, 90, 340)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_REPLAY_MENU = new KeyCombo("toggle_replay_menu", UIKeys.FILM_CONTROLLER_KEYS_OPEN_REPLAYS, 293)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_MOVE_REPLAY_TO_CURSOR = new KeyCombo(
         "move_replay_to_cursor", UIKeys.FILM_CONTROLLER_KEYS_MOVE_REPLAY_TO_CURSOR, 71, 341
      )
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_RESTART_ACTIONS = new KeyCombo("restart_actions", UIKeys.FILM_CONTROLLER_KEYS_RESTART_ACTIONS, 82, 342)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_ONION_SKIN = new KeyCombo("toggle_onion_skin", UIKeys.FILM_CONTROLLER_ONION_SKIN_KEYS_TOGGLE, 79)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_MOTION_PATH = new KeyCombo("toggle_motion_path", UIKeys.FILM_CONTROLLER_MOTION_PATH_KEYS_TOGGLE, 77)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_MOTION_PATH_PIN = new KeyCombo(
         "toggle_motion_path_pin", UIKeys.FILM_CONTROLLER_MOTION_PATH_KEYS_TOGGLE_PIN, 77, 340
      )
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_OPEN_REPLAYS = new KeyCombo("toggle_replays", UIKeys.FILM_CONTROLLER_KEYS_OPEN_REPLAYS, 344)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_CYCLE_EDITORS = new KeyCombo("cycle_editors", UIKeys.FILM_CONTROLLER_KEYS_CYCLE_EDITORS, 96)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_TOGGLE_ACTIONS = new KeyCombo("toggle_actions", UIKeys.FILM_CONTROLLER_KEYS_TOGGLE_ACTIONS, 96, 340)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_NEXT_DOCK_TAB = new KeyCombo("next_dock_tab", UIKeys.FILM_CONTROLLER_KEYS_CYCLE_EDITORS, 258, 341)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_PREV_DOCK_TAB = new KeyCombo("prev_dock_tab", UIKeys.FILM_CONTROLLER_KEYS_CYCLE_EDITORS, 258, 340, 341)
      .categoryKey("film_controller");
   public static final KeyCombo DOCK_MAXIMIZE = new KeyCombo("dock_maximize", UIKeys.DOCK_KEYS_MAXIMIZE, 32, 341).categoryKey("film_controller");
   public static final KeyCombo DOCK_UNDO_LAYOUT = new KeyCombo("dock_undo_layout", UIKeys.DOCK_UNDO_LAYOUT, 90, 341, 342).categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_PREV_REPLAY = new KeyCombo("prev_replay", UIKeys.FILM_CONTROLLER_KEYS_PREV_REPLAY, 266)
      .categoryKey("film_controller");
   public static final KeyCombo FILM_CONTROLLER_NEXT_REPLAY = new KeyCombo("next_replay", UIKeys.FILM_CONTROLLER_KEYS_NEXT_REPLAY, 267)
      .categoryKey("film_controller");
   public static final KeyCombo REPLAYS_TAB_1 = new KeyCombo("tab_1", UIKeys.FILM_REPLAY_TAB_1, 49).categoryKey("replays_editor");
   public static final KeyCombo REPLAYS_TAB_2 = new KeyCombo("tab_2", UIKeys.FILM_REPLAY_TAB_2, 50).categoryKey("replays_editor");
   public static final KeyCombo REPLAYS_TAB_3 = new KeyCombo("tab_3", UIKeys.FILM_REPLAY_TAB_3, 51).categoryKey("replays_editor");
   public static final KeyCombo REPLAYS_TAB_4 = new KeyCombo("tab_4", UIKeys.FILM_REPLAY_TAB_4, 52).categoryKey("replays_editor");
   public static final KeyCombo REPLAYS_TAB_5 = new KeyCombo("tab_5", UIKeys.FILM_REPLAY_TAB_5, 53).categoryKey("replays_editor");
   public static final KeyCombo REPLAYS_DUPE = new KeyCombo("replays_dupe", UIKeys.SCENE_REPLAYS_CONTEXT_DUPE, 68, 341).categoryKey("replays_editor");
   public static final KeyCombo REPLAYS_SELECT_ALL = new KeyCombo("replays_select_all", UIKeys.KEYFRAMES_CONTEXT_SELECT_ALL, 65, 341)
      .categoryKey("replays_editor");
   public static final KeyCombo RECORDING_GROUP_ALL = new KeyCombo("all", UIKeys.FILM_GROUPS_ALL, 49).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_LEFT_STICK = new KeyCombo("left_stick", UIKeys.FILM_GROUPS_LEFT_STICK, 50).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_RIGHT_STICK = new KeyCombo("right_stick", UIKeys.FILM_GROUPS_RIGHT_STICK, 51).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_TRIGGERS = new KeyCombo("triggers", UIKeys.FILM_GROUPS_TRIGGERS, 52).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_EXTRA_1 = new KeyCombo("extra_1", UIKeys.FILM_GROUPS_EXTRA_1, 53).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_EXTRA_2 = new KeyCombo("extra_2", UIKeys.FILM_GROUPS_EXTRA_2, 54).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_ONLY_POSITION = new KeyCombo("only_position", UIKeys.FILM_GROUPS_ONLY_POSITION, 55)
      .categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_ONLY_ROTATION = new KeyCombo("only_rotation", UIKeys.FILM_GROUPS_ONLY_ROTATION, 56)
      .categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_POS_ROT = new KeyCombo("pos_rot", UIKeys.FILM_GROUPS_ONLY_POS_ROT, 57).categoryKey("recording_groups");
   public static final KeyCombo RECORDING_GROUP_OUTSIDE = new KeyCombo("outside", UIKeys.FILM_GROUPS_OUTSIDE, 82).categoryKey("recording_groups");
   public static final KeyCombo MODEL_BLOCKS_MOVE_TO = new KeyCombo("move_to", UIKeys.MODEL_BLOCKS_KEYS_MOVE_TO, 71, 341).categoryKey("model_blocks");
   public static final KeyCombo MODEL_BLOCKS_TOGGLE_RENDERING = new KeyCombo("toggle_rendering", UIKeys.MODEL_BLOCKS_KEYS_TOGGLE_RENDERING, 296)
      .categoryKey("model_blocks");
   public static final KeyCombo MODEL_BLOCKS_TELEPORT = new KeyCombo("teleport", UIKeys.MODEL_BLOCKS_KEYS_TELEPORT, 84, 341).categoryKey("model_blocks");
   public static final KeyCombo MODEL_BLOCKS_TELEPORT_ORBIT = new KeyCombo("teleport_orbit_block", UIKeys.MODEL_BLOCKS_KEYS_TELEPORT_ORBIT, 67)
      .categoryKey("model_blocks");
   public static final KeyCombo MODEL_EDITOR_NEXT_TAB = new KeyCombo("next_tab", UIKeys.MODEL_EDITOR_KEYS_CYCLE_TABS, 258, 341).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_PREV_TAB = new KeyCombo("prev_tab", UIKeys.MODEL_EDITOR_KEYS_CYCLE_TABS, 258, 340, 341)
      .categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_EXPAND_ALL = new KeyCombo("expand_all", UIKeys.MODEL_EDITOR_KEYS_EXPAND_ALL, 69, 341).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_COLLAPSE_ALL = new KeyCombo("collapse_all", UIKeys.MODEL_EDITOR_KEYS_COLLAPSE_ALL, 69, 341, 340)
      .categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_FIND_BONE = new KeyCombo("find_bone", UIKeys.MODEL_EDITOR_KEYS_FIND_BONE, 70, 341).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_OPEN_HISTORY = new KeyCombo("open_history", UIKeys.MODEL_EDITOR_OPEN_HISTORY, 72, 341).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_GROUP_ADD = new KeyCombo("group_add", UIKeys.MODEL_EDITOR_MODEL_GROUP_ADD, 65, 340).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_CUBE_ADD = new KeyCombo("cube_add", UIKeys.MODEL_EDITOR_MODEL_CUBE_ADD, 67, 340).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_GROUP_DUPE = new KeyCombo("group_dupe", UIKeys.MODEL_EDITOR_MODEL_DUPLICATE, 68, 341).categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_GROUP_RENAME = new KeyCombo("group_rename", UIKeys.MODEL_EDITOR_MODEL_GROUP_RENAME, 291)
      .categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_GROUP_IK_BONES = new KeyCombo("group_ik_bones", UIKeys.MODEL_EDITOR_MODEL_GROUP_IK_BONES, 73, 341)
      .categoryKey("model_editor");
   public static final KeyCombo MODEL_EDITOR_PIVOT_ONLY = new KeyCombo("pivot_only", UIKeys.MODEL_EDITOR_MODEL_PIVOT_ONLY, 80).categoryKey("model_editor");
   public static final KeyCombo TEXTURE_PICKER_FIND = new KeyCombo("find", UIKeys.TEXTURE_KEYS_FIND_ALL, 70, 341).categoryKey("texture_picker");
}
