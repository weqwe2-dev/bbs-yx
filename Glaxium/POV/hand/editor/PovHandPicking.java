package Glaxium.POV.hand.editor;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.Pair;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class PovHandPicking {
   private static boolean stencilPass;
   private static StencilMap stencilMap;
   private static Form pickedForm;
   private static String pickedBone;
   private static int pickedBodyPart = -1;
   private static Matrix4f projection;
   private static ModelInstance mappedModel;
   private static int stencilTarget;
   private static final Map<String, PovHandPicking.ScreenBounds> ITEM_BOUNDS = new LinkedHashMap<>();
   private static final Map<Form, Integer> BODY_PART_FORMS = new IdentityHashMap<>();

   private PovHandPicking() {
   }

   public static void captureProjection(Matrix4f var0) {
      projection = var0 == null ? null : new Matrix4f(var0);
   }

   public static Matrix4f getProjection() {
      return projection == null ? null : new Matrix4f(projection);
   }

   public static void clearItemBounds() {
      ITEM_BOUNDS.clear();
   }

   public static void captureItemBounds(String var0, Matrix4f var1) {
      if (var0 != null && var1 != null && projection != null && !stencilPass) {
         Matrix4f var2 = new Matrix4f(projection).mul(var1);
         float var3 = Float.POSITIVE_INFINITY;
         float var4 = Float.POSITIVE_INFINITY;
         float var5 = Float.NEGATIVE_INFINITY;
         float var6 = Float.NEGATIVE_INFINITY;
         boolean var7 = false;

         for (int var8 = 0; var8 <= 1; var8++) {
            for (int var9 = 0; var9 <= 1; var9++) {
               for (int var10 = 0; var10 <= 1; var10++) {
                  Vector4f var11 = var2.transform(new Vector4f((float)var8, (float)var9, (float)var10, 1.0F));
                  if (!(var11.w <= 1.0E-5F)) {
                     float var12 = var11.x / var11.w;
                     float var13 = var11.y / var11.w;
                     var3 = Math.min(var3, var12);
                     var4 = Math.min(var4, var13);
                     var5 = Math.max(var5, var12);
                     var6 = Math.max(var6, var13);
                     var7 = true;
                  }
               }
            }
         }

         if (var7) {
            ITEM_BOUNDS.put(var0, new PovHandPicking.ScreenBounds(var3, var4, var5, var6));
         }
      }
   }

   public static String pickItem(UIContext var0, Area var1) {
      if (var0 != null && var1 != null && var1.w > 0 && var1.h > 0) {
         float var2 = (float)(var0.mouseX - var1.x) / (float)var1.w * 2.0F - 1.0F;
         float var3 = 1.0F - (float)(var0.mouseY - var1.y) / (float)var1.h * 2.0F;
         String var4 = null;
         float var5 = Float.POSITIVE_INFINITY;

         for (Entry var7 : ITEM_BOUNDS.entrySet()) {
            PovHandPicking.ScreenBounds var8 = (PovHandPicking.ScreenBounds)var7.getValue();
            if (var8.contains(var2, var3) && var8.area() < var5) {
               var4 = (String)var7.getKey();
               var5 = var8.area();
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static void beginStencil(StencilMap var0) {
      stencilPass = true;
      stencilMap = var0;
      pickedForm = null;
      pickedBone = null;
      pickedBodyPart = -1;
      BODY_PART_FORMS.clear();
      mappedModel = null;
      stencilTarget = var0 == null ? 0 : var0.objectIndex;
   }

   public static void finishStencil(Pair<Form, String> var0) {
      pickedForm = var0 == null ? null : (Form)var0.a;
      pickedBone = var0 == null ? null : (String)var0.b;
      pickedBodyPart = var0 == null ? -1 : BODY_PART_FORMS.getOrDefault(var0.a, -1);
      stencilMap = null;
      stencilPass = false;
      mappedModel = null;
      BODY_PART_FORMS.clear();
   }

   public static void abortStencil() {
      pickedForm = null;
      pickedBone = null;
      pickedBodyPart = -1;
      stencilMap = null;
      stencilPass = false;
      mappedModel = null;
      BODY_PART_FORMS.clear();
   }

   public static boolean isStencilPass() {
      return stencilPass;
   }

   public static StencilMap getStencilMap() {
      return stencilMap;
   }

   public static Form getPickedForm() {
      return pickedForm;
   }

   public static String getPickedBone() {
      return pickedBone;
   }

   public static int getPickedBodyPart() {
      return pickedBodyPart;
   }

   public static void registerBodyPart(Form var0, int var1) {
      if (stencilPass && var0 != null) {
         BODY_PART_FORMS.put(var0, var1);
      }
   }

   public static boolean beginModelMapping(ModelInstance var0) {
      if (var0 != null && mappedModel != var0) {
         mappedModel = var0;
         stencilTarget = stencilMap == null ? 0 : stencilMap.objectIndex;
         return true;
      } else {
         return false;
      }
   }

   public static int getStencilTarget() {
      return stencilTarget;
   }

   private static record ScreenBounds(float minX, float minY, float maxX, float maxY) {
      private boolean contains(float var1, float var2) {
         return var1 >= this.minX && var1 <= this.maxX && var2 >= this.minY && var2 <= this.maxY;
      }

      private float area() {
         return Math.max(0.0F, this.maxX - this.minX) * Math.max(0.0F, this.maxY - this.minY);
      }
   }
}
