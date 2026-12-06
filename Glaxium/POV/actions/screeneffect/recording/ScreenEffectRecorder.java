package Glaxium.POV.actions.screeneffect.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.minecraft.InGameHudVignettePovAccess;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2464;
import net.minecraft.class_2680;
import net.minecraft.class_2789;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import net.minecraft.class_2338.class_2339;

public final class ScreenEffectRecorder {
   private ScreenEffectPovActionClip recordingClip;
   private final Set<String> currentlyActiveEffects = new HashSet<>();
   private boolean wasScoping = false;
   private int spyglassReleaseTicksRemaining = 0;
   private float spyglassLastZoom = 1.0F;
   private static class_1799 pendingTotemItem = null;
   private static boolean pendingTotemFlipped = false;
   private static boolean totemTriggered = false;
   private final Map<String, Float> lastFloatValues = new HashMap<>();
   private final Map<String, Integer> lastRecordedTicks = new HashMap<>();

   public static void onFloatingItem(class_1799 var0, boolean var1) {
      pendingTotemItem = var0;
      pendingTotemFlipped = var1;
      totemTriggered = true;
   }

   public void reset() {
      this.recordingClip = null;
      this.currentlyActiveEffects.clear();
      this.wasScoping = false;
      this.spyglassReleaseTicksRemaining = 0;
      this.spyglassLastZoom = 1.0F;
      this.lastFloatValues.clear();
      this.lastRecordedTicks.clear();
      pendingTotemItem = null;
      pendingTotemFlipped = false;
      totemTriggered = false;
   }

   private static class_2680 getSuffocatingBlockState(class_746 var0) {
      if (var0 != null && var0.method_37908() != null) {
         class_2339 var1 = new class_2339();

         for (int var2 = 0; var2 < 8; var2++) {
            double var3 = var0.method_23317() + (double)(((float)((var2 >> 0) % 2) - 0.5F) * var0.method_17681() * 0.8F);
            double var5 = var0.method_23320() + (double)(((float)((var2 >> 1) % 2) - 0.5F) * 0.1F);
            double var7 = var0.method_23321() + (double)(((float)((var2 >> 2) % 2) - 0.5F) * var0.method_17681() * 0.8F);
            var1.method_10102(var3, var5, var7);
            class_2680 var9 = var0.method_37908().method_8320(var1);
            if (var9.method_26217() != class_2464.field_11455 && var9.method_26228(var0.method_37908(), var1)) {
               return var9;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2) {
      if (var1 != null && var2 != null && PovSettings.isBakeScreenEffects()) {
         RecordedPovActions var7 = var1.bbsPov$getActions();
         if (var7 != null) {
            class_310 var8 = class_310.method_1551();
            class_746 var9 = var8.field_1724;
            if (var9 != null) {
               int var10 = var2.tick;
               float var11 = 0.0F;
               if (var8.field_1705 instanceof InGameHudVignettePovAccess var13) {
                  var11 = var13.bbsPov$getVignetteDarkness();
               }

               HashSet var26 = new HashSet();
               class_2680 var14 = getSuffocatingBlockState(var9);
               if (var9.method_5809() || var9.method_5771() || var9.method_5777(class_3486.field_15518)) {
                  var26.add("fire");
               }

               if (var9.method_32313() > 0.05F) {
                  var26.add("frost");
               }

               boolean var15 = var9.method_37908() != null && var9.method_37908().method_8320(var9.method_24515()).method_27852(class_2246.field_10316);
               boolean var6 = var15 || var9.field_44911 > 0.001F && !var9.method_6059(class_1294.field_5916);
               if (var6) {
                  var26.add("portal");
               }

               if (var9.method_6118(class_1304.field_6169).method_31574(class_1802.field_17519)) {
                  var26.add("pumpkin");
               }

               boolean var5 = var9.method_31550() || var9.method_6115() && var9.method_6030().method_31574(class_1802.field_27070);
               if (var5) {
                  var26.add("spyglass");
               }

               if (var14 != null || var9.method_5757()) {
                  var26.add("suffocation");
               }

               if (var9.method_6059(class_1294.field_5916) || var9.field_44911 > 0.001F || var15) {
                  var26.add("nausea");
               }

               if (var9.method_6059(class_1294.field_38092)) {
                  var26.add("darkness");
               }

               if (var9.method_6059(class_1294.field_5919)) {
                  var26.add("blindness");
               }

               if (var9.method_6059(class_1294.field_5925)) {
                  var26.add("night_vision");
               }

               if (var9.method_5777(class_3486.field_15517) || var9.method_5869()) {
                  var26.add("underwater");
               }

               boolean var4 = var9.method_37908() != null
                  && (var9.method_37908().method_8621().method_11979(var9) < 15.0 || var9.method_37908().method_8621().method_11968() == class_2789.field_12756);
               if (var4 || var11 >= 0.95F) {
                  var26.add("vignette");
               }

               boolean var3 = totemTriggered && pendingTotemItem != null;
               if (var3) {
                  var26.add("totem");
               }

               if (this.recordingClip == null) {
                  if (var26.isEmpty()) {
                     return;
                  }

                  this.recordingClip = (ScreenEffectPovActionClip)var7.add(PovActionType.SCREEN_EFFECT, var10, 1);
                  this.recordingClip.title.set("Screen Effects");
                  this.currentlyActiveEffects.clear();
               }

               int var20 = var10 - this.recordingClip.tick.get();
               if (!var26.isEmpty()) {
                  this.recordingClip.duration.set(Integer.valueOf(Math.max(this.recordingClip.duration.get(), var20 + 1)));

                  for (String var22 : var26) {
                     boolean var23 = !this.currentlyActiveEffects.contains(var22);
                     if (var23) {
                        this.recordingClip.addEffect(var22, false);
                        if (var22.equals("totem")) {
                           String var25 = class_7923.field_41178.method_10221(pendingTotemItem.method_7909()).toString();
                           this.recordingClip.totemItem.set(var25);
                           if (var20 > 0) {
                              if (this.recordingClip.totemVisible.isEmpty()) {
                                 this.recordingClip.totemVisible.insert(0.0F, false);
                                 if (var20 > 1) {
                                    this.recordingClip.totemVisible.insert((float)(var20 - 1), false);
                                 }
                              }

                              if (this.recordingClip.totemParticles.isEmpty()) {
                                 this.recordingClip.totemParticles.insert(0.0F, false);
                                 if (var20 > 1) {
                                    this.recordingClip.totemParticles.insert((float)(var20 - 1), false);
                                 }
                              }

                              if (this.recordingClip.totemProgress.isEmpty()) {
                                 this.recordingClip.totemProgress.insert(0.0F, 0.0F);
                                 if (var20 > 1) {
                                    this.recordingClip.totemProgress.insert((float)(var20 - 1), 0.0F);
                                 }
                              }

                              if (this.recordingClip.totemFlipped.isEmpty()) {
                                 this.recordingClip.totemFlipped.insert(0.0F, false);
                                 if (var20 > 1) {
                                    this.recordingClip.totemFlipped.insert((float)(var20 - 1), false);
                                 }
                              }
                           }

                           this.recordingClip.totemVisible.insert((float)var20, true);
                           this.recordingClip.totemProgress.insert((float)var20, 0.0F);
                           this.recordingClip.totemProgress.insert((float)(var20 + 40), 1.0F);
                           this.recordingClip.totemFlipped.insert((float)var20, pendingTotemFlipped);
                           this.recordingClip.totemFlipped.insert((float)(var20 + 40), false);
                           this.recordingClip.totemParticles.insert((float)var20, true);
                           this.recordingClip.totemParticles.insert((float)(var20 + 30), false);
                           this.recordingClip.totemVisible.insert((float)(var20 + 40), false);
                           this.recordingClip.duration.set(Integer.valueOf(Math.max(this.recordingClip.duration.get(), var20 + 40)));
                           totemTriggered = false;
                           pendingTotemItem = null;
                           pendingTotemFlipped = false;
                        } else {
                           recordVisible(this.recordingClip, var22, var20, true);
                        }
                     }

                     if (!var22.equals("totem")) {
                        this.recordEffectKeyframes(this.recordingClip, var22, var20, var9, var11, var14, var15, var23);
                     }
                  }

                  for (String var29 : this.currentlyActiveEffects) {
                     if (!var26.contains(var29) && !var29.equals("totem")) {
                        recordVisible(this.recordingClip, var29, var20, false);
                        this.recordEffectEnd(this.recordingClip, var29, var20);
                     }
                  }

                  this.currentlyActiveEffects.clear();
                  this.currentlyActiveEffects.addAll(var26);
                  this.currentlyActiveEffects.remove("totem");
               } else if (!this.currentlyActiveEffects.isEmpty()) {
                  for (String var30 : this.currentlyActiveEffects) {
                     recordVisible(this.recordingClip, var30, var20, false);
                     this.recordEffectEnd(this.recordingClip, var30, var20);
                  }

                  this.currentlyActiveEffects.clear();
                  this.recordingClip.duration.set(Integer.valueOf(Math.max(this.recordingClip.duration.get(), var20 + 1)));
               }
            }
         }
      }
   }

   private static void recordVisible(ScreenEffectPovActionClip var0, String var1, int var2, boolean var3) {
      KeyframeChannel var4 = getVisibleChannel(var0, var1);
      if (var4 != null) {
         if (var3 && var2 > 0) {
            if (var4.isEmpty()) {
               var4.insert(0.0F, false);
            }

            var4.insert((float)(var2 - 1), false);
         }

         var4.insert((float)var2, var3);
      }
   }

   private static KeyframeChannel<Boolean> getVisibleChannel(ScreenEffectPovActionClip var0, String var1) {
      return switch (var1) {
         case "vignette" -> var0.vignetteVisible;
         case "fire" -> var0.fireVisible;
         case "frost" -> var0.frostVisible;
         case "portal" -> var0.portalVisible;
         case "pumpkin" -> var0.pumpkinVisible;
         case "spyglass" -> var0.spyglassVisible;
         case "suffocation" -> var0.suffocationVisible;
         case "night_vision" -> var0.nightVisionVisible;
         case "blindness" -> var0.blindnessVisible;
         case "totem" -> var0.totemVisible;
         case "nausea" -> var0.nauseaVisible;
         case "darkness" -> var0.darknessVisible;
         case "underwater" -> var0.underwaterVisible;
         default -> null;
      };
   }

   private void recordFloatChannel(KeyframeChannel<Float> var1, String var2, int var3, float var4, float var5, float var6, boolean var7) {
      if (!var7 && !var1.isEmpty()) {
         Float var8 = this.lastFloatValues.get(var2);
         Integer var9 = this.lastRecordedTicks.get(var2);
         if (var8 == null) {
            var8 = (Float)var1.interpolate((float)var3);
         }

         if (var9 == null) {
            var9 = var3;
         }

         if (Math.abs(var4 - var8) >= var6) {
            var1.insert((float)var3, var4);
            this.lastFloatValues.put(var2, var4);
            this.lastRecordedTicks.put(var2, var3);
         }
      } else {
         if (var3 > 0) {
            if (var1.isEmpty()) {
               var1.insert(0.0F, var5);
            }

            var1.insert((float)(var3 - 1), var5);
         }

         var1.insert((float)var3, var4);
         this.lastFloatValues.put(var2, var4);
         this.lastRecordedTicks.put(var2, var3);
      }
   }

   private void recordFloatEnd(KeyframeChannel<Float> var1, String var2, int var3, float var4) {
      if (!var1.isEmpty()) {
         Float var5 = this.lastFloatValues.get(var2);
         Integer var6 = this.lastRecordedTicks.get(var2);
         if (var5 != null && var6 != null && var3 - var6 > 1) {
            var1.insert((float)(var3 - 1), var5);
         }

         var1.insert((float)var3, var4);
         this.lastFloatValues.remove(var2);
         this.lastRecordedTicks.remove(var2);
      }
   }

   private void recordEffectEnd(ScreenEffectPovActionClip var1, String var2, int var3) {
      switch (var2) {
         case "vignette":
            this.recordFloatEnd(var1.vignetteOpacity, "vignetteOpacity", var3, 0.0F);
            break;
         case "nausea":
            this.recordFloatEnd(var1.nauseaDistortion, "nauseaDistortion", var3, 0.0F);
            this.recordFloatEnd(var1.nauseaOpacity, "nauseaOpacity", var3, 0.0F);
            break;
         case "frost":
            this.recordFloatEnd(var1.frostProgress, "frostProgress", var3, 0.0F);
            this.recordFloatEnd(var1.frostZoom, "frostZoom", var3, 1.0F);
            break;
         case "portal":
            this.recordFloatEnd(var1.portalOpacity, "portalOpacity", var3, 0.0F);
            break;
         case "pumpkin":
            this.recordFloatEnd(var1.pumpkinOpacity, "pumpkinOpacity", var3, 0.0F);
            break;
         case "spyglass":
            if (!var1.spyglassZoom.isEmpty()) {
               Integer var6 = this.lastRecordedTicks.get("spyglassZoom");
               if (var6 == null || var3 - 1 > var6) {
                  var1.spyglassZoom.insert((float)(var3 - 1), this.spyglassLastZoom);
               }

               for (int var7 = 0; var7 < 4; var7++) {
                  float var8 = (float)(var7 + 1) / 4.0F;
                  float var9 = (float)Math.sin((double)class_3532.method_15363(var8, 0.0F, 1.0F) * Math.PI / 2.0);
                  float var10 = class_3532.method_16439(var9, this.spyglassLastZoom, 1.0F);
                  var1.spyglassZoom.insert((float)(var3 + var7), var10);
               }

               var1.duration.set(Integer.valueOf(Math.max(var1.duration.get(), var3 + 4)));
               this.lastFloatValues.remove("spyglassZoom");
               this.lastRecordedTicks.remove("spyglassZoom");
            }

            this.recordFloatEnd(var1.spyglassScale, "spyglassScale", var3, 1.12F);
            break;
         case "suffocation":
            this.recordFloatEnd(var1.suffocationOpacity, "suffocationOpacity", var3, 0.0F);
            break;
         case "darkness":
            this.recordFloatEnd(var1.darknessOpacity, "darknessOpacity", var3, 0.0F);
            this.recordFloatEnd(var1.darknessRadius, "darknessRadius", var3, 15.0F);
            break;
         case "blindness":
            this.recordFloatEnd(var1.blindnessOpacity, "blindnessOpacity", var3, 0.0F);
            this.recordFloatEnd(var1.blindnessRadius, "blindnessRadius", var3, 5.0F);
            break;
         case "night_vision":
            this.recordFloatEnd(var1.nightVisionOpacity, "nightVisionOpacity", var3, 0.0F);
            break;
         case "underwater":
            this.recordFloatEnd(var1.underwaterOpacity, "underwaterOpacity", var3, 0.0F);
      }
   }

   private void recordEffectKeyframes(
      ScreenEffectPovActionClip var1, String var2, int var3, class_746 var4, float var5, class_2680 var6, boolean var7, boolean var8
   ) {
      switch (var2) {
         case "vignette":
            this.recordFloatChannel(var1.vignetteOpacity, "vignetteOpacity", var3, var5, 0.0F, 0.01F, var8);
            if (var8 || var1.vignetteColor.isEmpty()) {
               if (var3 > 0 && var1.vignetteColor.isEmpty()) {
                  var1.vignetteColor.insert(0.0F, new Color(0.0F, 0.0F, 0.0F, 1.0F));
                  if (var3 > 1) {
                     var1.vignetteColor.insert((float)var3 - 1.0F, new Color(0.0F, 0.0F, 0.0F, 1.0F));
                  }
               }

               var1.vignetteColor.insert((float)var3, new Color(0.0F, 0.0F, 0.0F, 1.0F));
            }
            break;
         case "nausea":
            float var24 = var4.field_44911;
            this.recordFloatChannel(var1.nauseaDistortion, "nauseaDistortion", var3, var24, 0.0F, 0.01F, var8);
            this.recordFloatChannel(var1.nauseaOpacity, "nauseaOpacity", var3, 1.0F, 0.0F, 0.01F, var8);
            break;
         case "frost":
            float var23 = var4.method_32313();
            boolean var28 = var4.method_31550() || var4.method_6115() && var4.method_6030().method_31574(class_1802.field_27070);
            Float var30 = this.lastFloatValues.get("frostZoom");
            float var32 = var28 ? (var30 != null ? var30 : 1.0F) : var4.method_3118();
            this.recordFloatChannel(var1.frostProgress, "frostProgress", var3, var23, 0.0F, 0.01F, var8);
            this.recordFloatChannel(var1.frostZoom, "frostZoom", var3, var32, 1.0F, 0.005F, var8);
            break;
         case "portal":
            float var22 = var7 && var4.field_44911 <= 0.001F ? 1.0F : var4.field_44911;
            this.recordFloatChannel(var1.portalOpacity, "portalOpacity", var3, var22, 0.0F, 0.01F, var8);
         case "fire":
         default:
            break;
         case "pumpkin":
            this.recordFloatChannel(var1.pumpkinOpacity, "pumpkinOpacity", var3, 1.0F, 0.0F, 0.01F, var8);
            break;
         case "spyglass":
            float var29 = 1.12F;
            class_310 var31 = class_310.method_1551();
            class_329 var15 = var31.field_1705;
            InGameHudVignettePovAccess var21;
            float var27;
            if (var15 instanceof InGameHudVignettePovAccess && (var27 = (var21 = (InGameHudVignettePovAccess)var15).bbsPov$getSpyglassScale()) > 0.001F) {
               var29 = var27;
            }

            this.recordFloatChannel(var1.spyglassScale, "spyglassScale", var3, var29, 0.5F, 0.005F, var8);
            int var16 = var4.method_6048();
            float var17 = (float)(0.102 + 0.898 * Math.pow(0.5, (double)Math.max(0, var16)));
            if (var17 <= 0.1025F) {
               var17 = 0.102F;
            }

            float var33;
            this.spyglassLastZoom = var33 = class_3532.method_15363(var17, 0.102F, 1.0F);
            if (var8) {
               if (var3 > 0) {
                  if (var1.spyglassZoom.isEmpty()) {
                     var1.spyglassZoom.insert(0.0F, 1.0F);
                  }

                  var1.spyglassZoom.insert((float)(var3 - 1), 1.0F);
               }

               var1.spyglassZoom.insert((float)var3, var33);
               this.lastFloatValues.put("spyglassZoom", var33);
               this.lastRecordedTicks.put("spyglassZoom", var3);
            } else {
               Float var18 = this.lastFloatValues.get("spyglassZoom");
               if (var18 == null || Math.abs(var33 - var18) >= 0.005F || var33 == 0.102F && var18 > 0.102F) {
                  var1.spyglassZoom.insert((float)var3, var33);
                  this.lastFloatValues.put("spyglassZoom", var33);
                  this.lastRecordedTicks.put("spyglassZoom", var3);
               }
            }
            break;
         case "suffocation":
            String var26 = "minecraft:stone";
            class_2960 var20;
            if (var6 != null && (var20 = class_7923.field_41175.method_10221(var6.method_26204())) != null) {
               var26 = var20.toString();
            }

            this.recordFloatChannel(var1.suffocationOpacity, "suffocationOpacity", var3, 1.0F, 0.0F, 0.02F, var8);
            if (var8 || var1.suffocationBlock.isEmpty()) {
               if (var3 > 0 && var1.suffocationBlock.isEmpty()) {
                  var1.suffocationBlock.insert(0.0F, var26);
                  if (var3 > 1) {
                     var1.suffocationBlock.insert((float)var3 - 1.0F, var26);
                  }
               }

               var1.suffocationBlock.insert((float)var3, var26);
            }
            break;
         case "darkness":
            float var25 = 1.0F;
            class_1293 var19;
            if (var4.method_6059(class_1294.field_38092) && (var19 = var4.method_6112(class_1294.field_38092)) != null) {
               var25 = var19.method_55653(var4, 1.0F);
            }

            this.recordFloatChannel(var1.darknessOpacity, "darknessOpacity", var3, var25, 0.0F, 0.02F, var8);
            this.recordFloatChannel(var1.darknessRadius, "darknessRadius", var3, 15.0F, 15.0F, 0.1F, var8);
            break;
         case "blindness":
            this.recordFloatChannel(var1.blindnessOpacity, "blindnessOpacity", var3, 1.0F, 0.0F, 0.02F, var8);
            this.recordFloatChannel(var1.blindnessRadius, "blindnessRadius", var3, 5.0F, 5.0F, 0.1F, var8);
            break;
         case "night_vision":
            float var12 = 1.0F;
            class_1293 var11;
            if (var4.method_6059(class_1294.field_5925) && (var11 = var4.method_6112(class_1294.field_5925)) != null && var11.method_5584() <= 200) {
               int var13 = var11.method_5584();
               float var14 = 0.7F + class_3532.method_15374(((float)var13 - 1.0F) * (float) Math.PI * 0.2F) * 0.3F;
               var12 = class_3532.method_15363(var14, 0.0F, 1.0F);
            }

            this.recordFloatChannel(var1.nightVisionOpacity, "nightVisionOpacity", var3, var12, 0.0F, 0.02F, var8);
            break;
         case "underwater":
            this.recordFloatChannel(var1.underwaterOpacity, "underwaterOpacity", var3, 0.1F, 0.0F, 0.02F, var8);
      }
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      if (this.recordingClip != null) {
         if (!this.currentlyActiveEffects.isEmpty()) {
            int var3 = var2 - this.recordingClip.tick.get();

            for (String var5 : this.currentlyActiveEffects) {
               recordVisible(this.recordingClip, var5, var3, false);
               this.recordEffectEnd(this.recordingClip, var5, var3);
            }

            this.currentlyActiveEffects.clear();
            this.recordingClip.duration.set(Integer.valueOf(Math.max(this.recordingClip.duration.get(), var3 + 1)));
         }

         this.recordingClip.ensureBakingBounds();
         this.recordingClip = null;
         this.wasScoping = false;
         this.spyglassReleaseTicksRemaining = 0;
         this.spyglassLastZoom = 1.0F;
         this.lastFloatValues.clear();
         this.lastRecordedTicks.clear();
      }

      if (var1 != null && var1.bbsPov$getActions() != null) {
         for (Clip var7 : var1.bbsPov$getActions().get()) {
            if (var7 instanceof ScreenEffectPovActionClip var8) {
               var8.trimToRecording(var2);
               var8.ensureBakingBounds();
            }
         }
      }
   }
}
