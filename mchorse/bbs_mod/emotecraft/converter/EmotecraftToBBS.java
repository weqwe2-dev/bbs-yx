package mchorse.bbs_mod.emotecraft.converter;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.Map.Entry;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.animation.AnimationPart;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.emotecraft.parser.EmotecraftParser;
import mchorse.bbs_mod.math.molang.MolangParser;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public class EmotecraftToBBS {
   private static final Map<String, float[]> DEFAULT_OFFSETS = new HashMap<>();
   private static final Map<String, String> PART_TARGET_MAP = new LinkedHashMap<>();
   private static final Map<String, String> BEND_TARGET_MAP = new LinkedHashMap<>();

   public static Animation convert(String var0, EmotecraftParser.EmoteResult var1, MolangParser var2) {
      MapType var3 = toBBSMap(var1);
      Animation var4 = new Animation(var0, var2);
      var4.fromData(var3);
      fixSwappedInterpolations(var4);
      return var4;
   }

   private static void fixSwappedInterpolations(Animation var0) {
      if (var0 != null && var0.parts != null) {
         for (AnimationPart var2 : var0.parts.values()) {
            if (var2 != null && var2.channels != null) {
               for (KeyframeChannel var4 : var2.channels) {
                  if (var4 != null) {
                     for (Keyframe var6 : var4.getKeyframes()) {
                        IInterp var7 = var6.getInterpolation().getInterp();
                        if (var7 == Interpolations.ELASTIC_OUT) {
                           var6.getInterpolation().setInterp(Interpolations.ELASTIC_IN);
                        } else if (var7 == Interpolations.ELASTIC_IN) {
                           var6.getInterpolation().setInterp(Interpolations.ELASTIC_OUT);
                        } else if (var7 == Interpolations.BOUNCE_OUT) {
                           var6.getInterpolation().setInterp(Interpolations.BOUNCE_IN);
                        } else if (var7 == Interpolations.BOUNCE_IN) {
                           var6.getInterpolation().setInterp(Interpolations.BOUNCE_OUT);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static MapType toBBSMap(EmotecraftParser.EmoteResult var0) {
      int var1 = 0;

      for (EmotecraftParser.PartData var3 : var0.parts.values()) {
         for (EmotecraftParser.ChannelData var5 : var3.channels.values()) {
            if (isChannelActive(var5)) {
               for (EmotecraftParser.KeyframeData var7 : var5.keyframes) {
                  if (var7.tick > var1) {
                     var1 = var7.tick;
                  }
               }
            }
         }
      }

      int var19 = var0.isLooped ? Math.max(var0.endTick, var0.stopTick) : (var0.stopTick <= var0.endTick ? var0.endTick + 3 : var0.stopTick);
      int var20 = Math.max(1, Math.max(var19, var1));
      double var21 = (double)Math.round((double)var20 / 20.0 * 10000.0) / 10000.0;
      if (Math.floor(var21 * 20.0) < (double)var20) {
         var21 = ((double)var20 + 0.001) / 20.0;
      }

      MapType var22 = new MapType();
      var22.putDouble("duration", var21);
      MapType var23 = new MapType();
      var22.put("groups", var23);
      boolean var8 = var0.parts.containsKey("torso") && isPartActive(var0.parts.get("torso"));
      EmotecraftParser.PartData var9 = var0.parts.get("body");
      if (var9 != null && isPartActive(var9)) {
         float[] var10 = DEFAULT_OFFSETS.getOrDefault("body", new float[]{0.0F, 0.0F, 0.0F});
         ListType var11 = buildTripletList(
            var9.channels.get("x"),
            var9.channels.get("y"),
            var9.channels.get("z"),
            var10[0],
            var10[1],
            var10[2],
            false,
            true,
            false,
            true,
            false,
            var0.isEasingBefore,
            var20
         );
         if (var11.size() > 0) {
            MapType var12 = new MapType();
            var12.put("translate", var11);
            var23.put("anchor_low", var12);
         }

         if (!var8) {
            MapType var30 = new MapType();
            ListType var13 = buildTripletList(
               var9.channels.get("pitch"),
               var9.channels.get("yaw"),
               var9.channels.get("roll"),
               0.0F,
               0.0F,
               0.0F,
               false,
               false,
               false,
               false,
               true,
               var0.isEasingBefore,
               var20
            );
            if (var13.size() > 0) {
               var30.put("rotate", var13);
            }

            ListType var14 = buildTripletList(
               var9.channels.get("scaleX"),
               var9.channels.get("scaleY"),
               var9.channels.get("scaleZ"),
               1.0F,
               1.0F,
               1.0F,
               false,
               false,
               false,
               false,
               false,
               var0.isEasingBefore,
               var20
            );
            if (var14.size() > 0) {
               var30.put("scale", var14);
            }

            if (var30.size() > 0) {
               var23.put("body", var30);
            }
         }
      }

      if (var8) {
         EmotecraftParser.PartData var24 = var0.parts.get("torso");
         MapType var27 = convertPartMap("torso", var24, var0.isEasingBefore, var20);
         if (var27.size() > 0) {
            var23.put("torso", var27);
         }
      }

      for (Entry var28 : PART_TARGET_MAP.entrySet()) {
         String var31 = (String)var28.getKey();
         if (!"body".equals(var31) && !"torso".equals(var31)) {
            String var33 = (String)var28.getValue();
            EmotecraftParser.PartData var35 = var0.parts.get(var31);
            if (var35 != null) {
               MapType var15 = convertPartMap(var31, var35, var0.isEasingBefore, var20);
               if (var15.size() > 0) {
                  var23.put(var33, var15);
               }
            }
         }
      }

      boolean var26 = hasActiveChannel(var0.parts.get("torso"), "bend");

      for (Entry var32 : BEND_TARGET_MAP.entrySet()) {
         String var34 = (String)var32.getKey();
         String var36 = (String)var32.getValue();
         if (!"body".equals(var34) || !var26) {
            EmotecraftParser.PartData var37 = var0.parts.get(var34);
            if (var37 != null) {
               EmotecraftParser.ChannelData var16 = var37.channels.get("bend");
               if (isChannelActive(var16)) {
                  EmotecraftParser.ChannelData var17 = var37.channels.get("bendDirection");
                  if (!isChannelActive(var17)) {
                     var17 = null;
                  }

                  MapType var18 = convertBendPartMap(var36, var16, var17, var0.isEasingBefore, var20);
                  if (var18.size() > 0) {
                     var23.put(var36, var18);
                  }
               }
            }
         }
      }

      return var22;
   }

   private static boolean isPartActive(EmotecraftParser.PartData var0) {
      if (var0 == null) {
         return false;
      } else {
         for (EmotecraftParser.ChannelData var2 : var0.channels.values()) {
            if (isChannelActive(var2)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean isChannelActive(EmotecraftParser.ChannelData var0) {
      return var0 != null && var0.enabled && !var0.keyframes.isEmpty();
   }

   private static boolean hasActiveChannel(EmotecraftParser.PartData var0, String var1) {
      return var0 == null ? false : isChannelActive(var0.channels.get(var1));
   }

   private static MapType convertPartMap(String var0, EmotecraftParser.PartData var1, boolean var2, int var3) {
      MapType var4 = new MapType();
      float[] var5 = DEFAULT_OFFSETS.getOrDefault(var0, new float[]{0.0F, 0.0F, 0.0F});
      ListType var6 = buildTripletList(
         var1.channels.get("x"), var1.channels.get("y"), var1.channels.get("z"), var5[0], var5[1], var5[2], false, true, false, true, false, var2, var3
      );
      if (var6.size() > 0) {
         var4.put("translate", var6);
      }

      ListType var7 = buildTripletList(
         var1.channels.get("pitch"), var1.channels.get("yaw"), var1.channels.get("roll"), 0.0F, 0.0F, 0.0F, false, false, false, false, true, var2, var3
      );
      if (var7.size() > 0) {
         var4.put("rotate", var7);
      }

      ListType var8 = buildTripletList(
         var1.channels.get("scaleX"), var1.channels.get("scaleY"), var1.channels.get("scaleZ"), 1.0F, 1.0F, 1.0F, false, false, false, false, false, var2, var3
      );
      if (var8.size() > 0) {
         var4.put("scale", var8);
      }

      return var4;
   }

   private static ListType buildTripletList(
      EmotecraftParser.ChannelData var0,
      EmotecraftParser.ChannelData var1,
      EmotecraftParser.ChannelData var2,
      float var3,
      float var4,
      float var5,
      boolean var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10,
      boolean var11,
      int var12
   ) {
      EmotecraftParser.ChannelData var13 = isChannelActive(var0) ? var0 : null;
      EmotecraftParser.ChannelData var14 = isChannelActive(var1) ? var1 : null;
      EmotecraftParser.ChannelData var15 = isChannelActive(var2) ? var2 : null;
      TreeSet var16 = new TreeSet();
      collectTicks(var16, var13);
      collectTicks(var16, var14);
      collectTicks(var16, var15);
      if (!var16.isEmpty() && !var16.contains(0)) {
         var16.add(0);
      }

      ListType var17 = new ListType();
      Integer var18 = null;

      for (int var20 : var16) {
         double var21 = sampleChannel(var13, var20, var3, var11);
         double var23 = sampleChannel(var14, var20, var4, var11);
         double var25 = sampleChannel(var15, var20, var5, var11);
         if (var9) {
            var21 -= (double)var3;
            var23 -= (double)var4;
            var25 -= (double)var5;
         }

         if (var6) {
            var21 = -var21;
         }

         if (var7) {
            var23 = -var23;
         }

         if (var8) {
            var25 = -var25;
         }

         if (var10) {
            var21 = Math.toDegrees(var21);
            var23 = Math.toDegrees(var23);
            var25 = Math.toDegrees(var25);
         }

         byte var27 = var11 ? pickEaseId(var20, var13, var14, var15) : (var18 == null ? 0 : pickEaseId(var18, var13, var14, var15));
         ListType var28 = new ListType();
         var28.addDouble(round4((double)var20 / 20.0));
         var28.addString(mapEasingString(var27));
         var28.addDouble(round4(var21));
         var28.addDouble(round4(var23));
         var28.addDouble(round4(var25));
         var17.add(var28);
         var18 = var20;
      }

      return var17;
   }

   private static void collectTicks(TreeSet<Integer> var0, EmotecraftParser.ChannelData var1) {
      if (var1 != null) {
         for (EmotecraftParser.KeyframeData var3 : var1.keyframes) {
            var0.add(var3.tick);
         }
      }
   }

   private static double sampleChannel(EmotecraftParser.ChannelData var0, int var1, float var2, boolean var3) {
      if (var0 != null && !var0.keyframes.isEmpty()) {
         List var4 = var0.keyframes;
         EmotecraftParser.KeyframeData var5 = (EmotecraftParser.KeyframeData)var4.get(0);
         if (var1 <= var5.tick) {
            return (double)var5.value;
         } else {
            EmotecraftParser.KeyframeData var6 = (EmotecraftParser.KeyframeData)var4.get(var4.size() - 1);
            if (var1 >= var6.tick) {
               return (double)var6.value;
            } else {
               for (int var7 = 0; var7 < var4.size() - 1; var7++) {
                  EmotecraftParser.KeyframeData var8 = (EmotecraftParser.KeyframeData)var4.get(var7);
                  EmotecraftParser.KeyframeData var9 = (EmotecraftParser.KeyframeData)var4.get(var7 + 1);
                  if (var1 == var8.tick) {
                     return (double)var8.value;
                  }

                  if (var1 == var9.tick) {
                     return (double)var9.value;
                  }

                  if (var1 > var8.tick && var1 < var9.tick) {
                     byte var10 = var3 ? var9.easeId : var8.easeId;
                     if (var10 != 1 && var10 != 37) {
                        double var11 = (double)(var9.tick - var8.tick);
                        if (var11 <= 0.0) {
                           return (double)var8.value;
                        }

                        double var13 = (double)(var1 - var8.tick) / var11;
                        return (double)var8.value + (double)(var9.value - var8.value) * var13;
                     }

                     return (double)var8.value;
                  }
               }

               return (double)var6.value;
            }
         }
      } else {
         return (double)var2;
      }
   }

   private static byte pickEaseId(int var0, EmotecraftParser.ChannelData var1, EmotecraftParser.ChannelData var2, EmotecraftParser.ChannelData var3) {
      Byte var4 = findEaseAtTick(var1, var0);
      if (var4 != null) {
         return var4;
      } else {
         var4 = findEaseAtTick(var2, var0);
         if (var4 != null) {
            return var4;
         } else {
            var4 = findEaseAtTick(var3, var0);
            return var4 != null ? var4 : 0;
         }
      }
   }

   private static Byte findEaseAtTick(EmotecraftParser.ChannelData var0, int var1) {
      if (var0 == null) {
         return null;
      } else {
         for (EmotecraftParser.KeyframeData var3 : var0.keyframes) {
            if (var3.tick == var1) {
               return var3.easeId;
            }
         }

         return null;
      }
   }

   private static MapType convertBendPartMap(String var0, EmotecraftParser.ChannelData var1, EmotecraftParser.ChannelData var2, boolean var3, int var4) {
      MapType var5 = new MapType();
      ListType var6 = new ListType();
      TreeSet var7 = new TreeSet();
      collectTicks(var7, var1);
      collectTicks(var7, var2);
      if (!var7.isEmpty() && !var7.contains(0)) {
         var7.add(0);
      }

      boolean var8 = "right_knee".equals(var0) || "left_knee".equals(var0);
      boolean var9 = "left_elbow".equals(var0) || "left_knee".equals(var0);
      Integer var10 = null;

      for (int var12 : var7) {
         double var13 = sampleChannel(var1, var12, 0.0F, var3);
         double var15 = sampleChannel(var2, var12, 0.0F, var3);
         double var17 = var8 ? Math.toDegrees(var13 * Math.cos(var15)) : -Math.toDegrees(var13 * Math.cos(var15));
         double var19 = 0.0;
         double var21 = Math.toDegrees(var13 * Math.sin(var15));
         if (var9) {
            var21 = -var21;
         }

         byte var23 = var3 ? pickEaseId(var12, var1, var2, null) : (var10 == null ? 0 : pickEaseId(var10, var1, var2, null));
         ListType var24 = new ListType();
         var24.addDouble(round4((double)var12 / 20.0));
         var24.addString(mapEasingString(var23));
         var24.addDouble(round4(var17));
         var24.addDouble(round4(var19));
         var24.addDouble(round4(var21));
         var6.add(var24);
         var10 = var12;
      }

      if (var6.size() > 0) {
         var5.put("rotate", var6);
      }

      return var5;
   }

   private static double round4(double var0) {
      return (double)Math.round(var0 * 10000.0) / 10000.0;
   }

   public static String mapEasingString(byte var0) {
      return switch (var0) {
         case 0 -> "linear";
         case 1, 37 -> "step";
         case 2, 12 -> "easeInQuad";
         case 3, 13 -> "easeOutQuad";
         case 4, 14 -> "easeInOutQuad";
         case 5, 9 -> "easeInCubic";
         case 6 -> "easeInSine";
         case 7 -> "easeOutSine";
         case 8 -> "easeInOutSine";
         case 10 -> "easeOutCubic";
         case 11, 38 -> "easeInOutCubic";
         case 15 -> "easeInQuart";
         case 16 -> "easeOutQuart";
         case 17 -> "easeInOutQuart";
         case 18 -> "easeInQuint";
         case 19 -> "easeOutQuint";
         case 20 -> "easeInOutQuint";
         case 21 -> "easeInExpo";
         case 22 -> "easeOutExpo";
         case 23 -> "easeInOutExpo";
         case 24 -> "easeInCirc";
         case 25 -> "easeOutCirc";
         case 26 -> "easeInOutCirc";
         case 27 -> "easeInBack";
         case 28 -> "easeOutBack";
         case 29 -> "easeInOutBack";
         case 30 -> "easeInElastic";
         case 31 -> "easeOutElastic";
         case 32 -> "easeInOutElastic";
         case 33 -> "easeInBounce";
         case 34 -> "easeOutBounce";
         case 35 -> "easeInOutBounce";
         case 36 -> "catmullrom";
         default -> "linear";
      };
   }

   static {
      DEFAULT_OFFSETS.put("head", new float[]{0.0F, 0.0F, 0.0F});
      DEFAULT_OFFSETS.put("body", new float[]{0.0F, 0.0F, 0.0F});
      DEFAULT_OFFSETS.put("torso", new float[]{0.0F, 0.0F, 0.0F});
      DEFAULT_OFFSETS.put("anchor_low", new float[]{0.0F, 0.0F, 0.0F});
      DEFAULT_OFFSETS.put("rightArm", new float[]{-5.0F, 2.0F, 0.0F});
      DEFAULT_OFFSETS.put("leftArm", new float[]{5.0F, 2.0F, 0.0F});
      DEFAULT_OFFSETS.put("right_arm", new float[]{-5.0F, 2.0F, 0.0F});
      DEFAULT_OFFSETS.put("left_arm", new float[]{5.0F, 2.0F, 0.0F});
      DEFAULT_OFFSETS.put("rightLeg", new float[]{-1.9F, 12.0F, 0.1F});
      DEFAULT_OFFSETS.put("leftLeg", new float[]{1.9F, 12.0F, -0.1F});
      DEFAULT_OFFSETS.put("right_leg", new float[]{-1.9F, 12.0F, 0.1F});
      DEFAULT_OFFSETS.put("left_leg", new float[]{1.9F, 12.0F, -0.1F});
      DEFAULT_OFFSETS.put("rightItem", new float[]{0.0F, 0.0F, 0.0F});
      DEFAULT_OFFSETS.put("leftItem", new float[]{0.0F, 0.0F, 0.0F});
      PART_TARGET_MAP.put("head", "head");
      PART_TARGET_MAP.put("body", "body");
      PART_TARGET_MAP.put("torso", "torso");
      PART_TARGET_MAP.put("rightArm", "right_arm");
      PART_TARGET_MAP.put("leftArm", "left_arm");
      PART_TARGET_MAP.put("rightLeg", "right_leg");
      PART_TARGET_MAP.put("leftLeg", "left_leg");
      PART_TARGET_MAP.put("rightItem", "right_arm_item");
      PART_TARGET_MAP.put("leftItem", "left_arm_item");
      BEND_TARGET_MAP.put("rightArm", "right_elbow");
      BEND_TARGET_MAP.put("leftArm", "left_elbow");
      BEND_TARGET_MAP.put("rightLeg", "right_knee");
      BEND_TARGET_MAP.put("leftLeg", "left_knee");
      BEND_TARGET_MAP.put("torso", "torso_lower");
      BEND_TARGET_MAP.put("body", "torso_lower");
   }
}
