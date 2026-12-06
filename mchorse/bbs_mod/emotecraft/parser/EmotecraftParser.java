package mchorse.bbs_mod.emotecraft.parser;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EmotecraftParser {
   public static EmotecraftParser.EmoteResult parse(File var0) throws IOException {
      EmotecraftParser.EmoteResult var2;
      try (FileInputStream var1 = new FileInputStream(var0)) {
         var2 = parse(var1.readAllBytes());
      }

      return var2;
   }

   public static EmotecraftParser.EmoteResult parse(byte[] var0) throws IOException {
      ByteBuffer var1 = ByteBuffer.wrap(var0).order(ByteOrder.BIG_ENDIAN);
      if (var1.remaining() < 6) {
         throw new IOException("File too small for emotecraft header");
      } else {
         int var2 = var1.getInt();
         byte var3 = var1.get();
         int var4 = var1.get() & 255;
         EmotecraftParser.EmoteResult var5 = new EmotecraftParser.EmoteResult();

         for (int var6 = 0; var6 < var4 && var1.remaining() >= 6; var6++) {
            byte var7 = var1.get();
            byte var8 = var1.get();
            int var9 = var1.getInt();
            if (var9 < 0 || var9 > var1.remaining()) {
               throw new IOException("Invalid subpacket size: " + var9);
            }

            int var10 = var1.position() + var9;
            if (var7 == 17) {
               parseHeader(var1, var8, var5);
            } else if (var7 == 0) {
               parseAnimation(var1, var8, var5);
            } else if (var7 == 18) {
               parseIcon(var1, var9, var5);
            }

            var1.position(var10);
         }

         return var5;
      }
   }

   private static void parseHeader(ByteBuffer var0, byte var1, EmotecraftParser.EmoteResult var2) {
      var2.name = readString(var0);
      var2.description = readString(var0);
      var2.author = readString(var0);
   }

   private static void parseIcon(ByteBuffer var0, int var1, EmotecraftParser.EmoteResult var2) {
      if (var1 >= 4) {
         int var3 = var0.getInt();
         if (var3 > 0 && var3 <= var0.remaining()) {
            var2.iconBytes = new byte[var3];
            var0.get(var2.iconBytes);
         }
      }
   }

   private static void parseAnimation(ByteBuffer var0, byte var1, EmotecraftParser.EmoteResult var2) throws IOException {
      int var3 = var0.getInt();
      var2.beginTick = var0.getInt();
      var2.endTick = var0.getInt();
      var2.stopTick = var0.getInt();
      var2.isLooped = var0.get() != 0;
      var2.returnTick = var0.getInt();
      var2.isEasingBefore = var0.get() != 0;
      boolean var4 = var0.get() != 0;
      int var5 = Math.max(9, var0.get() & 255);
      if (var1 >= 2) {
         int var6 = var0.getInt();

         for (int var7 = 0; var7 < var6; var7++) {
            String var8 = readString(var0);
            EmotecraftParser.PartData var9 = new EmotecraftParser.PartData(var8);
            boolean var10 = !var8.equals("head") && !var8.equals("leftItem") && !var8.equals("rightItem");
            ArrayList var11 = new ArrayList<>(Arrays.asList("x", "y", "z", "pitch", "yaw", "roll"));
            if (var10) {
               var11.add("bendDirection");
               var11.add("bend");
            }

            if (var1 >= 3) {
               var11.add("scaleX");
               var11.add("scaleY");
               var11.add("scaleZ");
            }

            for (String var13 : var11) {
               EmotecraftParser.ChannelData var14 = new EmotecraftParser.ChannelData();
               var14.enabled = var0.get() != 0;
               int var15 = var0.getInt();

               for (int var16 = 0; var16 < var15; var16++) {
                  int var17 = var0.position();
                  int var18 = var0.getInt();
                  float var19 = var0.getFloat();
                  byte var20 = var0.get();
                  Float var21 = null;
                  if (var1 >= 4) {
                     float var22 = var0.getFloat();
                     if (!Float.isNaN(var22)) {
                        var21 = var22;
                     }
                  }

                  var14.keyframes.add(new EmotecraftParser.KeyframeData(var18, var19, var20, var21));
                  var0.position(var17 + var5);
               }

               var14.keyframes.sort(Comparator.comparingInt(var0x -> var0x.tick));
               var9.channels.put(var13, var14);
            }

            var2.parts.put(var8, var9);
         }
      } else {
         String[][] var23 = new String[][]{
            {"head", "x", "y", "z", "pitch", "yaw", "roll"},
            {"torso", "x", "y", "z", "pitch", "yaw", "roll", "bendDirection", "bend"},
            {"rightArm", "x", "y", "z", "pitch", "yaw", "roll", "bendDirection", "bend"},
            {"leftArm", "x", "y", "z", "pitch", "yaw", "roll", "bendDirection", "bend"},
            {"rightLeg", "x", "y", "z", "pitch", "yaw", "roll", "bendDirection", "bend"},
            {"leftLeg", "x", "y", "z", "pitch", "yaw", "roll", "bendDirection", "bend"}
         };

         for (String[] var27 : var23) {
            String var28 = var27[0];
            EmotecraftParser.PartData var29 = new EmotecraftParser.PartData(var28);

            for (int var30 = 1; var30 < var27.length; var30++) {
               String var31 = var27[var30];
               if (var0.remaining() < 4) {
                  break;
               }

               int var32 = var0.getInt();
               if (var32 > 0) {
                  EmotecraftParser.ChannelData var33 = new EmotecraftParser.ChannelData();
                  var33.enabled = true;

                  for (int var34 = 0; var34 < var32 && var0.remaining() >= var5; var34++) {
                     int var35 = var0.position();
                     int var36 = var0.getInt();
                     float var37 = var0.getFloat();
                     byte var38 = var0.get();
                     var33.keyframes.add(new EmotecraftParser.KeyframeData(var36, var37, var38, null));
                     var0.position(var35 + var5);
                  }

                  var33.keyframes.sort(Comparator.comparingInt(var0x -> var0x.tick));
                  var29.channels.put(var31, var33);
               }
            }

            var2.parts.put(var28, var29);
         }
      }
   }

   private static String readString(ByteBuffer var0) {
      if (var0.remaining() < 4) {
         return "";
      } else {
         int var1 = var0.getInt();
         if (var1 > 0 && var1 <= var0.remaining()) {
            byte[] var2 = new byte[var1];
            var0.get(var2);
            String var3 = new String(var2, StandardCharsets.UTF_8).trim();
            if (var3.startsWith("\"") && var3.endsWith("\"") && var3.length() >= 2) {
               var3 = var3.substring(1, var3.length() - 1);
            }

            return var3;
         } else {
            return "";
         }
      }
   }

   public static class ChannelData {
      public boolean enabled;
      public final List<EmotecraftParser.KeyframeData> keyframes = new ArrayList<>();
   }

   public static class EmoteResult {
      public String name = "Emote";
      public String description = "";
      public String author = "";
      public int beginTick;
      public int endTick;
      public int stopTick;
      public boolean isLooped;
      public int returnTick;
      public boolean isEasingBefore;
      public byte[] iconBytes;
      public final Map<String, EmotecraftParser.PartData> parts = new LinkedHashMap<>();
   }

   public static class KeyframeData {
      public final int tick;
      public final float value;
      public final byte easeId;
      public final Float easingArg;

      public KeyframeData(int var1, float var2, byte var3, Float var4) {
         this.tick = var1;
         this.value = var2;
         this.easeId = var3;
         this.easingArg = var4;
      }
   }

   public static class PartData {
      public final String name;
      public final Map<String, EmotecraftParser.ChannelData> channels = new HashMap<>();

      public PartData(String var1) {
         this.name = var1;
      }
   }
}
