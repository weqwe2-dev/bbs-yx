package mchorse.bbs_mod.forms;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.IPosedForm;
import mchorse.bbs_mod.forms.states.AnimationState;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Vector3f;
import org.slf4j.Logger;

public class FormUtils {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String PATH_SEPARATOR = "/";
   private static final Map<String, String[]> SPLIT_PATHS = new ConcurrentHashMap<>();

   public static boolean isPoseProperty(String name) {
      return name.startsWith("transform") || name.startsWith("pose") || name.startsWith("pose_overlay") || name.startsWith("shape_keys");
   }

   public static Vector3f additivePoseRotationBase(ValuePose editedTrack, String bone) {
      return additivePoseRotationBase(editedTrack, bone, null);
   }

   public static Vector3f additivePoseRotationBase(ValuePose editedTrack, String bone, Vector3f evaluatedRadians) {
      Form form = getForm(editedTrack);
      List<ValuePose> tracks = new ArrayList<>();
      if (!(form instanceof IPosedForm posedForm)) {
         return null;
      } else {
         tracks.add(posedForm.getPose());
         tracks.add(posedForm.getPoseOverlay());
         form.syncOverlayTracks();
         tracks.addAll(form.additionalOverlays);
         if (!tracks.contains(editedTrack)) {
            return null;
         } else {
            Vector3f trackSum = new Vector3f();
            Vector3f editedContribution = new Vector3f();

            for (ValuePose track : tracks) {
               PoseTransform transform = track.get().transforms.get(bone);
               if (transform != null) {
                  if (transform.rotationMode == Transform.RotationMode.QUATERNION || transform.fix != 0.0F) {
                     return null;
                  }

                  if (track == editedTrack) {
                     editedContribution.set(transform.rotate);
                  } else {
                     trackSum.add(transform.rotate);
                  }
               }
            }

            return evaluatedRadians == null ? trackSum : new Vector3f(evaluatedRadians).sub(editedContribution);
         }
      }
   }

   public static Form fromData(BaseType data) {
      return data instanceof MapType map ? fromData(map) : null;
   }

   public static Form fromData(MapType data) {
      if (data == null) {
         return null;
      } else {
         try {
            return BBSMod.getForms().fromData(data);
         } catch (Exception var2) {
            LOGGER.error("Failed to read a form out of {}!", data, var2);
            return null;
         }
      }
   }

   public static MapType toData(Form form) {
      return form == null ? null : BBSMod.getForms().toData(form);
   }

   public static Form copy(Form form) {
      if (form != null) {
         FormArchitect forms = BBSMod.getForms();
         return forms.fromData(forms.toData(form));
      } else {
         return null;
      }
   }

   public static Form getRoot(Form form) {
      while (form.getParent() != null) {
         form = form.getParentForm();
      }

      return form;
   }

   public static Form getForm(BaseValue property) {
      BaseValue var2 = property.getParent();
      return var2 instanceof Form ? (Form)var2 : null;
   }

   private static String[] splitPath(String path) {
      if (SPLIT_PATHS.size() > 4096) {
         SPLIT_PATHS.clear();
      }

      return SPLIT_PATHS.computeIfAbsent(path, p -> p.split("/"));
   }

   public static Form getForm(Form form, String path) {
      for (String s : splitPath(path)) {
         BodyPart part = form.parts.get(s) instanceof BodyPart bodyPart ? bodyPart : null;
         if (part == null || part.getForm() == null) {
            break;
         }

         form = part.getForm();
      }

      return form;
   }

   public static String getPath(Form form) {
      List<String> path = new ArrayList<>();
      appendPartPath(form, path);
      Collections.reverse(path);
      return String.join("/", path);
   }

   public static String getPropertyPath(BaseValue property) {
      List<String> path = new ArrayList<>();
      path.add(property.getId());
      appendPartPath(getForm(property), path);
      Collections.reverse(path);
      return String.join("/", path);
   }

   private static void appendPartPath(Form form, List<String> path) {
      for (BaseValue value = form; value != null; value = value.getParent()) {
         if (value instanceof BodyPart part) {
            path.add(part.getId());
         }
      }
   }

   public static List<String> collectPropertyPaths(Form form) {
      List<String> properties = new ArrayList<>();
      collectPropertyPaths(form, properties, "");
      Iterator<String> it = properties.iterator();

      while (it.hasNext()) {
         if (it.next().endsWith("/anchor")) {
            it.remove();
         }
      }

      return properties;
   }

   public static void collectPropertyPaths(Form form, List<String> properties, String prefix) {
      if (form != null) {
         for (BaseValue property : form.getAll()) {
            if (property.isVisible()) {
               properties.add(StringUtils.combinePaths(prefix, property.getId()));
            }
         }

         for (BodyPart part : form.parts.getAllTyped()) {
            String newPrefix = StringUtils.combinePaths(prefix, part.getId());
            collectPropertyPaths(part.getForm(), properties, newPrefix);
         }
      }
   }

   public static BaseValueBasic getProperty(Form form, String path) {
      if (form == null) {
         return null;
      } else {
         for (String segment : splitPath(path)) {
            BaseValueBasic property = form.getBasic(segment);
            if (property != null) {
               return property;
            }

            BodyPart part = form.parts.get(segment) instanceof BodyPart bodyPart ? bodyPart : null;
            if (part == null || part.getForm() == null) {
               return null;
            }

            form = part.getForm();
         }

         return null;
      }
   }

   public static void readOldStateTriggers(Form form, MapType map) {
      if (map.has("stateTriggers") && map.getMap("stateTriggers").has("list")) {
         for (BaseType type : map.getMap("stateTriggers").getList("list")) {
            if (type.isMap()) {
               MapType stateTrigger = type.asMap();
               AnimationState state = new AnimationState("");
               MapType states = stateTrigger.getMap("states");
               state.id.set(stateTrigger.getString("id"));
               state.keybind.set(Integer.valueOf(stateTrigger.getInt("hotkey")));

               for (String key : states.keys()) {
                  BaseType stateData = states.get(key);
                  KeyframeChannel channel = state.properties.getOrCreate(form, key);
                  if (channel != null) {
                     Object o = channel.getFactory().fromData(stateData);
                     channel.insert(0.0F, o);
                  }
               }

               form.states.add(state);
            }
         }
      }

      form.states.sync();
   }
}
