package Glaxium.POV.actions;

import java.util.Locale;

public enum PovActionType {
   GUI("gui", "GUI"),
   MENU("menu", "Menu"),
   CAMERA_SHAKE("camera_shake", "Camera Shake"),
   PARTICLE_EFFECT("particle_effect", "Particle Effect"),
   BOSS_BARS("boss_bars", "Boss Bars"),
   STATUS_EFFECTS("status_effects", "Status Effects"),
   TOASTS("toasts", "Toasts"),
   CHAT("chat", "Chat"),
   SCREEN_EFFECT("screen_effect", "Screen Effect");

   public final String id;
   public final String title;

   private PovActionType(String nullxx, String nullxxx) {
      this.id = nullxx;
      this.title = nullxxx;
   }

   public int seedLayer() {
      return switch (this) {
         case GUI -> 0;
         case MENU -> 1;
         case CAMERA_SHAKE -> 2;
         case PARTICLE_EFFECT -> 6;
         case BOSS_BARS -> 12;
         case STATUS_EFFECTS -> 4;
         case TOASTS -> 7;
         case CHAT -> 3;
         case SCREEN_EFFECT -> 5;
      };
   }

   public static PovActionType fromId(String var0) {
      if (var0 != null) {
         if ("particle".equals(var0.toLowerCase(Locale.ROOT)) || "eating_effect".equals(var0.toLowerCase(Locale.ROOT))) {
            return PARTICLE_EFFECT;
         }

         for (PovActionType var4 : values()) {
            if (var4.id.equals(var0.toLowerCase(Locale.ROOT))) {
               return var4;
            }
         }
      }

      return GUI;
   }
}
