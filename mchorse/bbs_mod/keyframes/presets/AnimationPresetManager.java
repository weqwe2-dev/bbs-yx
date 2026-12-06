package mchorse.bbs_mod.keyframes.presets;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.net.CoOpPacket;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public class AnimationPresetManager {
   private static File presetsFolder;

   public static File getPresetsDirectory() {
      if (presetsFolder == null) {
         try {
            presetsFolder = BBSMod.getSettingsPath("presets/keyframes");
         } catch (Throwable var1) {
            presetsFolder = new File("config/bbs/presets/keyframes");
         }
      }

      if (!presetsFolder.exists()) {
         presetsFolder.mkdirs();
      }

      return presetsFolder;
   }

   public static String sanitizeName(String var0) {
      if (var0 == null) {
         return "";
      } else {
         String var1 = var0.trim().replaceAll("[^a-zA-Z0-9_\\-\\s]", "").replaceAll("\\s+", "_");
         return var1.isEmpty() ? "preset" : var1;
      }
   }

   public static List<AnimationPresetSummary> listPresets(String var0) {
      File var1 = getPresetsDirectory();
      File[] var2 = var1.listFiles((var0x, var1x) -> var1x.toLowerCase().endsWith(".json"));
      if (var2 != null && var2.length != 0) {
         ArrayList var3 = new ArrayList();
         String var4 = var0 == null ? "" : var0.trim().toLowerCase();

         for (File var8 : var2) {
            String var9 = var8.getName().substring(0, var8.getName().length() - 5);
            if (var4.isEmpty() || var9.toLowerCase().contains(var4)) {
               try {
                  BaseType var10 = DataToString.read(var8);
                  if (var10.isMap()) {
                     MapType var11 = var10.asMap();
                     int var12 = 0;
                     int var13 = 0;
                     float var14 = Float.MAX_VALUE;
                     float var15 = -Float.MAX_VALUE;
                     ArrayList var16 = new ArrayList();
                     if (var11.has("__meta") && var11.get("__meta").isMap()) {
                        MapType var30 = var11.getMap("__meta");
                        var12 = var30.getInt("keyframes");
                        var13 = var30.getInt("tracks");
                        float var31 = var30.getFloat("duration");

                        for (String var33 : var11.keys()) {
                           if (!var33.equals("__meta")) {
                              var16.add(var33);
                           }
                        }

                        var3.add(new AnimationPresetSummary(var9, var8, var12, var13, var31, var16, var8.lastModified()));
                     } else {
                        for (String var18 : var11.keys()) {
                           if (!var18.equals("__meta")) {
                              BaseType var19 = var11.get(var18);
                              if (var19.isMap()) {
                                 MapType var20 = var19.asMap();
                                 if (var20.has("keyframes") && var20.get("keyframes").isList()) {
                                    ListType var21 = var20.getList("keyframes");
                                    int var22 = var21.size();
                                    if (var22 != 0) {
                                       var16.add(var18);
                                       var13++;
                                       var12 += var22;

                                       for (int var23 = 0; var23 < var22; var23++) {
                                          BaseType var24 = var21.get(var23);
                                          if (var24.isMap()) {
                                             float var25 = var24.asMap().getFloat("tick");
                                             var14 = Math.min(var14, var25);
                                             var15 = Math.max(var15, var25);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        float var29 = var14 <= var15 && var14 != Float.MAX_VALUE ? var15 - var14 : 0.0F;
                        var3.add(new AnimationPresetSummary(var9, var8, var12, var13, var29, var16, var8.lastModified()));
                     }
                  }
               } catch (Throwable var26) {
               }
            }
         }

         var3.sort((var0x, var1x) -> Long.compare(var1x.getLastModified(), var0x.getLastModified()));
         return var3;
      } else {
         return Collections.emptyList();
      }
   }

   public static MapType serializeFromTimeline(UIKeyframes var0, boolean var1) {
      MapType var2 = new MapType();
      if (var0 != null && var0.getGraph() != null) {
         List var3 = var0.getGraph().getSheets();
         if (var3 != null && !var3.isEmpty()) {
            int var4 = 0;
            int var5 = 0;
            float var6 = Float.MAX_VALUE;
            float var7 = -Float.MAX_VALUE;
            Iterator var8 = var3.iterator();

            while (true) {
               UIKeyframeSheet var9;
               List var10;
               while (true) {
                  if (!var8.hasNext()) {
                     if (var5 > 0) {
                        MapType var17 = new MapType();
                        var17.putString("name", "preset");
                        var17.putInt("tracks", var5);
                        var17.putInt("keyframes", var4);
                        var17.putFloat("duration", var6 <= var7 && var6 != Float.MAX_VALUE ? var7 - var6 : 0.0F);
                        var2.put("__meta", var17);
                     }

                     return var2;
                  }

                  var9 = (UIKeyframeSheet)var8.next();
                  if (var9 != null && var9.channel != null) {
                     if (var1 && var9.selection.hasAny()) {
                        var10 = var9.selection.getSelected();
                        break;
                     }

                     if (!var1) {
                        var10 = var9.channel.getKeyframes();
                        break;
                     }
                  }
               }

               if (var10 != null && !var10.isEmpty()) {
                  MapType var11 = new MapType();
                  ListType var12 = new ListType();
                  String var13 = CollectionUtils.getKey(KeyframeFactories.FACTORIES, var9.channel.getFactory());
                  var11.putString("type", var13 == null ? "double" : var13);
                  var11.put("keyframes", var12);

                  for (Keyframe var15 : var10) {
                     var12.add(var15.toData());
                     float var16 = var15.getTick();
                     var6 = Math.min(var6, var16);
                     var7 = Math.max(var7, var16);
                  }

                  var2.put(var9.id, var11);
                  var4 += var10.size();
                  var5++;
               }
            }
         } else {
            return var2;
         }
      } else {
         return var2;
      }
   }

   public static boolean savePreset(String var0, MapType var1) {
      if (var1 != null && !var1.keys().isEmpty()) {
         String var2 = sanitizeName(var0);
         if (var2.isEmpty()) {
            return false;
         } else {
            if (var1.has("__meta") && var1.get("__meta").isMap()) {
               var1.getMap("__meta").putString("name", var2);
            }

            File var3 = new File(getPresetsDirectory(), var2 + ".json");
            File var4 = var3.getParentFile();
            if (var4 != null) {
               var4.mkdirs();
            }

            DataToString.writeSilently(var3, var1, true);
            return true;
         }
      } else {
         return false;
      }
   }

   public static MapType loadPreset(String var0) {
      if (var0 != null && !var0.trim().isEmpty()) {
         String var1 = sanitizeName(var0);
         File var2 = new File(getPresetsDirectory(), var1 + ".json");
         if (!var2.isFile()) {
            return null;
         } else {
            try {
               BaseType var3 = DataToString.read(var2);
               return var3 != null && var3.isMap() ? var3.asMap() : null;
            } catch (Throwable var4) {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   public static boolean deletePreset(String var0) {
      if (var0 != null && !var0.trim().isEmpty()) {
         String var1 = sanitizeName(var0);
         File var2 = new File(getPresetsDirectory(), var1 + ".json");
         return var2.exists() ? var2.delete() : false;
      } else {
         return false;
      }
   }

   public static boolean renamePreset(String var0, String var1) {
      if (var0 != null && var1 != null) {
         String var2 = sanitizeName(var0);
         String var3 = sanitizeName(var1);
         if (!var2.equalsIgnoreCase(var3) && !var3.isEmpty()) {
            MapType var4 = loadPreset(var2);
            if (var4 == null) {
               return false;
            } else if (savePreset(var3, var4)) {
               deletePreset(var2);
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static int applyPresetToTimeline(UIKeyframes var0, MapType var1, float var2) {
      if (var0 != null && var1 != null && var0.getGraph() != null) {
         Map var3 = UIKeyframes.parseKeyframes(var1);
         if (var3 != null && !var3.isEmpty()) {
            float var4 = Float.MAX_VALUE;

            for (UIKeyframes.PastedKeyframes var6 : var3.values()) {
               if (var6.keyframes != null && !var6.keyframes.isEmpty()) {
                  for (Keyframe var8 : var6.keyframes) {
                     var4 = Math.min(var4, var8.getTick());
                  }
               }
            }

            if (var4 == Float.MAX_VALUE) {
               var4 = 0.0F;
            }

            List var17 = var0.getGraph().getSheets();
            if (var17 != null && !var17.isEmpty()) {
               var0.getGraph().clearSelection();
               int var18 = 0;

               for (UIKeyframeSheet var20 : var17) {
                  if (var20 != null && var20.channel != null && var3.containsKey(var20.id)) {
                     UIKeyframes.PastedKeyframes var9 = (UIKeyframes.PastedKeyframes)var3.get(var20.id);
                     if (var9 != null && var9.keyframes != null && !var9.keyframes.isEmpty() && var20.channel.getFactory() == var9.factory) {
                        var20.channel.preNotify();

                        for (Keyframe var11 : var9.keyframes) {
                           float var12 = var11.getTick() - var4;
                           float var13 = var2 + var12;
                           float var14 = var20.channel.getSourceTick(var13);
                           int var15 = var20.channel.insert(var14, var11.getValue());
                           Keyframe var16 = var20.channel.get(var15);
                           var16.copy(var11);
                           var16.setTick(var14);
                           var20.selection.add(var15);
                        }

                        var20.channel.postNotify();
                        var20.sort();
                        var18++;
                     }
                  }
               }

               if (var18 > 0) {
                  var0.triggerChange();
                  var0.getGraph().pickSelected();
               }

               return var18;
            } else {
               return 0;
            }
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static boolean broadcastPresetToStudio(String var0, MapType var1) {
      CoOpSession var2 = CoOpSession.getInstance();
      if (var2.isSessionActive() && var1 != null) {
         String var3 = sanitizeName(var0);
         String var4 = DataToString.toString(var1, false);
         JsonObject var5 = new JsonObject();
         var5.addProperty("name", var3);
         var5.addProperty("data", var4);
         var2.broadcast(new CoOpPacket("preset_share", var5));
         return true;
      } else {
         return false;
      }
   }
}
