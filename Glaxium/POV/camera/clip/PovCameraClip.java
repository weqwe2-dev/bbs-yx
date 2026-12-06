package Glaxium.POV.camera.clip;

import java.util.List;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.clips.CameraClipContext;
import mchorse.bbs_mod.camera.clips.misc.TrackerFrame;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import org.joml.Vector3d;

public class PovCameraClip extends CameraClip {
   public static final int VIEW_FIRST_PERSON = 0;
   public static final int VIEW_THIRD_PERSON_BACK = 1;
   public static final int VIEW_THIRD_PERSON_FRONT = 2;
   public static final String[] PERSPECTIVE_LABELS = new String[]{"First Person View", "Third Person (Back)", "Third Person (Front)"};
   public final ValueInt selector = new ValueInt("selector", -1);
   public final ValueBoolean hands = new ValueBoolean("hands", true);
   public final ValueBoolean hud = new ValueBoolean("hud", true);
   public final ValueBoolean crosshair = new ValueBoolean("crosshair", true);
   public final ValueBoolean actions = new ValueBoolean("actions", true);
   public final ValueBoolean screenEffects = new ValueBoolean("screen_effects", true);
   public final ValueBoolean cursor = new ValueBoolean("cursor", true);
   public final ValueBoolean cameraShake = new ValueBoolean("camera_shake", true);
   public final ValueBoolean headLook = new ValueBoolean("head_look", true);
   public final ValueBoolean hardcoreLook = new ValueBoolean("hardcore_look", false);
   public final ValueBoolean blockOutline = new ValueBoolean("block_outline", true);
   public final ValueInt perspective = new ValueInt("perspective", 0);
   public final ValueFloat fov = new ValueFloat("fov", 70.0F, 1.0F, 180.0F);

   public PovCameraClip() {
      this.add(this.selector);
      this.add(this.hands);
      this.add(this.hud);
      this.add(this.crosshair);
      this.add(this.actions);
      this.add(this.screenEffects);
      this.add(this.cursor);
      this.add(this.cameraShake);
      this.add(this.headLook);
      this.add(this.hardcoreLook);
      this.add(this.blockOutline);
      this.add(this.perspective);
      this.add(this.fov);
   }

   public static String getPerspectiveLabel(int var0) {
      return var0 >= 0 && var0 < PERSPECTIVE_LABELS.length ? PERSPECTIVE_LABELS[var0] : PERSPECTIVE_LABELS[0];
   }

   public static int nextPerspective(int var0) {
      return (var0 + 1) % PERSPECTIVE_LABELS.length;
   }

   public boolean isFirstPerson() {
      return this.perspective.get() == 0;
   }

   @Override
   protected void applyClip(ClipContext var1, Position var2) {
      if (this.isTopPovClip(var1)) {
         if (this.headLook.get() && var1 instanceof CameraClipContext var3) {
            int var4 = this.selector.get();
            IEntity var5 = null;
            Replay var6 = null;
            if (var4 >= 0 && var3.entities != null) {
               BaseValue var7;
               if (var1.clips != null && (var7 = var1.clips.getParent()) instanceof Film) {
                  Film var8 = (Film)var7;
                  List var9 = var8.replays.getList();
                  if (var4 < var9.size()) {
                     var6 = (Replay)var9.get(var4);
                     var5 = var3.entities.get(var6.getId());
                  }
               }

               if (var5 == null) {
                  int var52 = 0;

                  for (IEntity var10 : var3.entities.values()) {
                     if (var52 == var4) {
                        var5 = var10;
                        break;
                     }

                     var52++;
                  }
               }
            }

            if (var5 != null) {
               float var55 = var1.transition;
               Form var56 = var5.getForm();
               float var11 = (float)var1.ticks + var55;
               double var12 = PovCameraClips.getSmoothPovEyeHeight(var6, var5, var56, var11);
               double var14 = Lerps.lerp(var5.getPrevX(), var5.getX(), (double)var55);
               double var16 = Lerps.lerp(var5.getPrevY(), var5.getY(), (double)var55) + var12;
               double var18 = Lerps.lerp(var5.getPrevZ(), var5.getZ(), (double)var55);
               float var20 = (float)Lerps.lerpYaw((double)var5.getPrevHeadYaw(), (double)var5.getHeadYaw(), (double)var55);
               float var21 = Lerps.lerp(var5.getPrevPitch(), var5.getPitch(), var55);
               float var22 = var20 + 180.0F;
               float var23 = 0.0F;
               TrackerFrame var53;
               if (this.hardcoreLook.get() && (var53 = this.resolveHardcoreHeadFrame(var3, var5, var2, var55)) != null) {
                  double var24 = 1.0;
                  if (var56 != null && var56.transform != null && var56.transform.get() != null) {
                     var24 = Math.max(0.001, (double)var56.transform.get().scale.y);
                  }

                  double var26 = (var12 - 1.5) / var24;
                  Point var28 = new Point(0.0, var26, 0.0);
                  Vector3d var29 = var53.position(var28);
                  Angle var30 = var53.angles(new Point(0.0, 0.0, 0.0));
                  var14 = var29.x;
                  var16 = var29.y;
                  var18 = var29.z;
                  var22 = var30.yaw;
                  var21 = var30.pitch;
                  var23 = var30.roll;
                  var20 = var22 - 180.0F;
               }

               int var51;
               if ((var51 = this.perspective.get()) != 1 && var51 != 2) {
                  var2.point.set(var14, var16, var18);
                  var2.angle.yaw = var22;
                  var2.angle.pitch = var21;
               } else {
                  float var57 = var20 * (float) (Math.PI / 180.0);
                  float var25 = var21 * (float) (Math.PI / 180.0);
                  float var58 = (float)Math.cos((double)var25);
                  float var27 = (float)Math.sin((double)var25);
                  float var59 = (float)Math.cos((double)var57);
                  float var60 = (float)Math.sin((double)var57);
                  double var61 = (double)(-var60 * var58);
                  double var32 = (double)(-var27);
                  double var34 = (double)(var59 * var58);
                  double var36 = 4.0;
                  class_310 var38 = class_310.method_1551();
                  if (var51 == 1) {
                     double var42 = var36;
                     class_243 var40;
                     class_3965 var41;
                     if (var38.field_1687 != null
                        && (
                              var41 = RayTracing.rayTrace(
                                 var38.field_1687, var40 = new class_243(var14, var16, var18), new class_243(-var61, -var32, -var34), var36
                              )
                           )
                           != null
                        && var41.method_17783() == class_240.field_1332) {
                        var42 = Math.max(0.0, var40.method_1022(var41.method_17784()) - 0.15);
                     }

                     var2.point.set(var14 - var42 * var61, var16 - var42 * var32, var18 - var42 * var34);
                     var2.angle.yaw = var22;
                     var2.angle.pitch = var21;
                  } else {
                     double var64 = var36;
                     class_243 var62;
                     class_3965 var63;
                     if (var38.field_1687 != null
                        && (
                              var63 = RayTracing.rayTrace(
                                 var38.field_1687, var62 = new class_243(var14, var16, var18), new class_243(var61, var32, var34), var36
                              )
                           )
                           != null
                        && var63.method_17783() == class_240.field_1332) {
                        var64 = Math.max(0.0, var62.method_1022(var63.method_17784()) - 0.15);
                     }

                     double var44 = var14 + var64 * var61;
                     double var46 = var16 + var64 * var32;
                     double var48 = var18 + var64 * var34;
                     var2.point.set(var44, var46, var48);
                     if (var64 > 0.05) {
                        Angle var50 = Angle.angle(var14 - var44, var16 - var46, var18 - var48);
                        var2.angle.yaw = var50.yaw;
                        var2.angle.pitch = var50.pitch;
                     } else {
                        var2.angle.yaw = var20;
                        var2.angle.pitch = -var21;
                     }
                  }
               }

               var2.angle.roll = var23;
            }
         }

         if (this.headLook.get()) {
            var2.angle.fov = this.fov.get();
         }
      }
   }

   private TrackerFrame resolveHardcoreHeadFrame(CameraClipContext var1, IEntity var2, Position var3, float var4) {
      Form var5 = var2.getForm();
      if (var5 == null) {
         return null;
      } else {
         FormRenderer var6 = FormUtilsClient.getRenderer(var5);
         if (var6 instanceof ModelFormRenderer var7) {
            var7.ensureAnimator(var4);
         }

         String var12 = "head";
         if (var6 != null) {
            MatrixCache var8 = var6.collectMatrices(var2, var4);
            if (!var8.has(var12)) {
               for (String var10 : var8.keySet()) {
                  if (var10.equalsIgnoreCase("head") || var10.toLowerCase().endsWith("/head") || var10.toLowerCase().endsWith(".head")) {
                     var12 = var10;
                     break;
                  }
               }
            }

            if (!var8.has(var12)) {
               for (String var11 : var6.getBones()) {
                  if (var11.equalsIgnoreCase("head") || var11.toLowerCase().endsWith("head")) {
                     var12 = var11;
                     break;
                  }
               }
            }
         }

         return TrackerFrame.resolve(var1.entities, var2, var12, var3.point.x, var3.point.y, var3.point.z, var4);
      }
   }

   private boolean isTopPovClip(ClipContext var1) {
      if (var1.clips == null) {
         return true;
      } else {
         PovCameraClip var2 = null;
         int var3 = Integer.MIN_VALUE;

         for (Clip var5 : var1.clips.getClips(var1.ticks)) {
            if (var5 instanceof PovCameraClip) {
               PovCameraClip var6 = (PovCameraClip)var5;
               if (var6.enabled.get() && var6.layer.get() >= var3) {
                  var2 = var6;
                  var3 = var6.layer.get();
               }
            }
         }

         return var2 == this;
      }
   }

   @Override
   protected Clip create() {
      return new PovCameraClip();
   }
}
