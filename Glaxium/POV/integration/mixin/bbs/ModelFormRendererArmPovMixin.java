package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.bodypart.PovBodyPartRenderer;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.playback.PovHandPlayback;
import Glaxium.POV.hand.render.PovHandMatrices;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.animation.IAnimator;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.model.ArmorSlot;
import mchorse.bbs_mod.cubic.model.bobj.BOBJModel;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.pose.Pose;
import net.minecraft.class_1268;
import net.minecraft.class_284;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5944;
import net.minecraft.class_765;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {ModelFormRenderer.class},
   remap = false
)
public abstract class ModelFormRendererArmPovMixin extends FormRenderer<ModelForm> implements PovBodyPartRenderer {
   @Shadow
   private MatrixCache bones;
   @Shadow
   private IEntity entity;
   @Unique
   private ModelInstance bbsPov$armModel;
   @Unique
   private Map<ModelGroup, Boolean> bbsPov$armVisibility;
   @Unique
   private Map<BOBJBone, Boolean> bbsPov$armBobjVisibility;
   @Unique
   private Matrix4f bbsPov$armRenderBase;
   @Unique
   private Matrix4f bbsPov$editorSceneBase;
   @Unique
   private class_1268 bbsPov$renderedHand;
   @Unique
   private float bbsPov$renderTransition;
   @Unique
   private FormRenderingContext bbsPov$activeFormContext;
   @Unique
   private int bbsPov$activeBaseTarget;

   public ModelFormRendererArmPovMixin(ModelForm var1) {
      super(var1);
   }

   @Inject(
      method = {"renderFirstPersonHand"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$captureModelState(class_4587 var1, int var2, class_1268 var3, CallbackInfoReturnable<Boolean> var4) {
      ((ModelFormRenderer)this).ensureAnimator(0.0F);
      if (PovHandPlayback.isActive() && !PovHandPlayback.shouldRenderModelHand(var3)) {
         var4.setReturnValue(true);
      } else {
         ModelInstance var5 = ((ModelFormRenderer)this).getModel();
         if (var5 != null && var5.getModel() != null) {
            this.bbsPov$armModel = var5;
            this.bbsPov$renderedHand = var3;
            this.bbsPov$armVisibility = new IdentityHashMap<>();
            this.bbsPov$armBobjVisibility = new IdentityHashMap<>();

            for (ModelGroup var7 : var5.getModel().getAllGroups()) {
               this.bbsPov$armVisibility.put(var7, var7.visible);
            }

            if (var5.getModel() instanceof BOBJModel var8) {
               for (BOBJBone var10 : var8.getAllBOBJBones()) {
                  this.bbsPov$armBobjVisibility.put(var10, var10.visible);
               }

               ArmorSlot var13 = var3 == class_1268.field_5808 ? var5.getFpMain() : var5.getFpOffhand();
               if (var13 != null && var13.group != null && !var13.group.isBlank()) {
                  for (BOBJBone var11 : var8.getAllBOBJBones()) {
                     var11.visible = bbsPov$belongsToSlot(var11, var13.group);
                  }
               }
            }
         }
      }
   }

   @Inject(
      method = {"renderFirstPersonHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/forms/renderers/ModelFormRenderer;renderModel(Lmchorse/bbs_mod/forms/entities/IEntity;Ljava/util/function/Supplier;Lnet/minecraft/class_4587;Lmchorse/bbs_mod/cubic/ModelInstance;IILmchorse/bbs_mod/utils/colors/Color;Lmchorse/bbs_mod/utils/colors/Color;ZLmchorse/bbs_mod/ui/framework/elements/utils/StencilMap;FLnet/minecraft/class_4587;)V",
         shift = Shift.BEFORE
      )}
   )
   private void bbsPov$captureRenderBase(class_4587 var1, int var2, class_1268 var3, CallbackInfoReturnable<Boolean> var4) {
      if ((PovHandPlayback.isActive() || UIPovHandEditor.isActive()) && !PovHandPicking.isStencilPass()) {
         this.bbsPov$armRenderBase = new Matrix4f(var1.method_23760().method_23761());
      }
   }

   @Inject(
      method = {"renderModel"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/cubic/ModelInstance;render(Lnet/minecraft/class_4587;Ljava/util/function/Supplier;Lmchorse/bbs_mod/utils/colors/Color;IILmchorse/bbs_mod/ui/framework/elements/utils/StencilMap;Lmchorse/bbs_mod/obj/shapes/ShapeKeys;Ljava/util/function/Function;)V",
         shift = Shift.BEFORE
      )}
   )
   private void bbsPov$applyFinalHandPose(
      IEntity var1,
      Supplier<class_5944> var2,
      class_4587 var3,
      ModelInstance var4,
      int var5,
      int var6,
      Color var7,
      Color var8,
      boolean var9,
      StencilMap var10,
      float var11,
      class_4587 var12,
      CallbackInfo var13
   ) {
      this.bbsPov$renderTransition = var11;
      boolean var14 = var4 == this.bbsPov$armModel;
      if (var14) {
         IModel var16 = var4.getModel();
         if (var16 != null) {
            ModelFormRenderer var17 = (ModelFormRenderer)this;
            IAnimator var18 = var17.getAnimator();
            IEntity var19 = var1 != null ? var1 : this.entity;
            if (!PovHandPlayback.isActive() && !UIPovHandEditor.isActive()) {
               if (var18 != null && var19 != null) {
                  var18.applyActions(var19, var4, var11);
               }

               Pose var25 = var17.getPose();
               if (var25 != null) {
                  var16.applyPose(var25);
               }
            } else {
               var16.resetPose();
               if (var18 != null && var19 != null) {
                  var18.applyActions(var19, var4, var11);
               }

               Pose var20 = PovHandPlayback.getRenderPose();
               if (var20 == null) {
                  var20 = var17.getPose();
               }

               if (var20 != null) {
                  var16.applyPose(var20);
               }
            }

            if (var16 instanceof BOBJModel var26 && this.bbsPov$renderedHand != null) {
               ArmorSlot var21 = this.bbsPov$renderedHand == class_1268.field_5808 ? var4.getFpMain() : var4.getFpOffhand();
               if (var21 != null && var21.group != null && !var21.group.isBlank()) {
                  for (BOBJBone var24 : var26.getAllBOBJBones()) {
                     var24.visible = bbsPov$belongsToSlot(var24, var21.group);
                  }
               }
            }
         }
      }
   }

   @ModifyArg(
      method = {"renderFirstPersonHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/forms/renderers/ModelFormRenderer;renderModel(Lmchorse/bbs_mod/forms/entities/IEntity;Ljava/util/function/Supplier;Lnet/minecraft/class_4587;Lmchorse/bbs_mod/cubic/ModelInstance;IILmchorse/bbs_mod/utils/colors/Color;Lmchorse/bbs_mod/utils/colors/Color;ZLmchorse/bbs_mod/ui/framework/elements/utils/StencilMap;FLnet/minecraft/class_4587;)V"
      )},
      index = 9
   )
   private StencilMap bbsPov$renderHandStencil(StencilMap var1) {
      if (this.bbsPov$activeFormContext != null && this.bbsPov$activeFormContext.isPicking() && this.bbsPov$activeFormContext.stencilMap != null) {
         return this.bbsPov$activeFormContext.stencilMap;
      } else {
         StencilMap var2 = PovHandPicking.getStencilMap();
         if (PovHandPicking.isStencilPass() && var2 != null) {
            ModelFormRenderer var3 = (ModelFormRenderer)this;
            ModelInstance var4 = var3.getModel();
            if (var4 != null && var4.getModel() != null && PovHandPicking.beginModelMapping(var4)) {
               var4.fillStencilMap(var2, var3.getForm());
            }

            return var2;
         } else {
            return var1;
         }
      }
   }

   @ModifyArg(
      method = {"renderFirstPersonHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/forms/renderers/ModelFormRenderer;renderModel(Lmchorse/bbs_mod/forms/entities/IEntity;Ljava/util/function/Supplier;Lnet/minecraft/class_4587;Lmchorse/bbs_mod/cubic/ModelInstance;IILmchorse/bbs_mod/utils/colors/Color;Lmchorse/bbs_mod/utils/colors/Color;ZLmchorse/bbs_mod/ui/framework/elements/utils/StencilMap;FLnet/minecraft/class_4587;)V"
      )},
      index = 1
   )
   private Supplier<class_5944> bbsPov$useNativePickerShader(Supplier<class_5944> var1) {
      if (this.bbsPov$activeFormContext != null && this.bbsPov$activeFormContext.isPicking()) {
         class_5944 var2 = BBSShaders.getPickerModelsProgram();
         class_284 var3 = var2.method_34582("Target");
         if (var3 != null) {
            var3.method_35649(this.bbsPov$activeBaseTarget);
         }

         return () -> var2;
      } else {
         return PovHandPicking.isStencilPass() ? ModelFormRendererArmPovMixin::bbsPov$getPickerShader : var1;
      }
   }

   @Unique
   private static class_5944 bbsPov$getPickerShader() {
      class_5944 var0 = BBSShaders.getPickerModelsProgram();
      class_284 var1 = var0.method_34582("Target");
      if (var1 != null) {
         var1.method_35649(PovHandPicking.getStencilTarget());
      }

      return var0;
   }

   @Inject(
      method = {"renderFirstPersonHand"},
      at = {@At("RETURN")}
   )
   private void bbsPov$restoreModelState(class_4587 var1, int var2, class_1268 var3, CallbackInfoReturnable<Boolean> var4) {
      ModelInstance var5 = this.bbsPov$armModel;
      Map var6 = this.bbsPov$armVisibility;
      Map var7 = this.bbsPov$armBobjVisibility;
      if (var5 != null
         && this.bbsPov$armRenderBase != null
         && this.bbsPov$renderedHand != null
         && !PovHandPicking.isStencilPass()
         && (this.bbsPov$activeFormContext == null || !this.bbsPov$activeFormContext.isPicking())
         && (PovHandPlayback.isActive() || UIPovHandEditor.isActive())) {
         MatrixCache var8 = new MatrixCache();
         var5.captureMatrices(var8);
         Matrix4f var9 = this.bbsPov$editorSceneBase != null
            ? new Matrix4f(this.bbsPov$editorSceneBase).invert().mul(this.bbsPov$armRenderBase)
            : this.bbsPov$armRenderBase;
         PovHandMatrices.capture(
            var5, this.bbsPov$renderedHand == class_1268.field_5808 ? var5.getFpMain() : var5.getFpOffhand(), var9, var8, ((ModelFormRenderer)this).getPose()
         );
      }

      this.bbsPov$armModel = null;
      this.bbsPov$armVisibility = null;
      this.bbsPov$armBobjVisibility = null;
      this.bbsPov$armRenderBase = null;
      this.bbsPov$renderedHand = null;
      if (var5 != null) {
         if (var6 != null) {
            for (Entry var12 : var6.entrySet()) {
               ((ModelGroup)var12.getKey()).visible = (Boolean)var12.getValue();
            }
         }

         if (var7 != null) {
            for (Entry var13 : var7.entrySet()) {
               ((BOBJBone)var13.getKey()).visible = (Boolean)var13.getValue();
            }
         }
      }
   }

   @Unique
   private static boolean bbsPov$belongsToSlot(BOBJBone var0, String var1) {
      for (BOBJBone var2 = var0; var2 != null; var2 = var2.parentBone) {
         if (var1.equals(var2.name)) {
            return true;
         }
      }

      return false;
   }

   @Inject(
      method = {"render3D"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$renderBothArmsInHandEditor(FormRenderingContext var1, CallbackInfo var2) {
      if (UIPovHandEditor.isActive()) {
         UIPovHandEditor var3 = UIPovHandEditor.getActive();
         if (var3 == null || var3.getRootForm() == null || ((ModelFormRenderer)this).getForm() != var3.getRootForm()) {
            return;
         }

         var2.cancel();
         this.bbsPov$editorSceneBase = new Matrix4f(var1.stack.method_23760().method_23761());
         ModelFormRenderer var4 = (ModelFormRenderer)this;
         var4.ensureAnimator(0.0F);
         this.bbsPov$activeFormContext = var1;
         this.bbsPov$activeBaseTarget = var1.isPicking() && var1.stencilMap != null ? var1.getPickingIndex() : 0;
         boolean var5 = PovHandPlayback.suppressFormTransform;
         PovHandPlayback.suppressFormTransform = true;

         try {
            this.bbsPov$renderFirstPersonArm(var1, class_1268.field_5810);
            this.bbsPov$renderFirstPersonArm(var1, class_1268.field_5808);
            ModelInstance var6;
            if (var1.stencilMap != null && (var6 = var4.getModel()) != null) {
               var6.fillStencilMap(var1.stencilMap, var4.getForm());
            }

            if (var4.getForm() != null && var4.getForm().parts != null) {
               int var7 = 0;

               for (BodyPart var9 : var4.getForm().parts.getAllTyped()) {
                  if (var9.getForm() == null) {
                     var7++;
                  } else {
                     var1.stack.method_22903();
                     if (var1.world != null) {
                        var1.world.method_22903();
                     }

                     String var10;
                     if ((var10 = var9.bone.get()) != null && !var10.isEmpty()) {
                        Matrix4f var11 = var9.filterBoneMatrix(PovHandMatrices.getFull(var10));
                        if (var11 != null) {
                           MatrixStackUtils.multiply(var1.stack, var11);
                           if (var1.world != null) {
                              MatrixStackUtils.multiply(var1.world, var11);
                           }
                        } else {
                           var1.stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
                           if (var1.world != null) {
                              var1.world.method_22907(class_7833.field_40716.rotation((float) Math.PI));
                           }
                        }
                     } else {
                        var1.stack.method_46416(0.0F, -0.75F, -1.2F);
                        var1.stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
                        if (var1.world != null) {
                           var1.world.method_46416(0.0F, -0.75F, -1.2F);
                           var1.world.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
                        }
                     }

                     this.renderBodyPart(var9, var1);
                     Form var19 = var9.getForm();
                     if (var19 instanceof ModelForm) {
                        ModelForm var12 = (ModelForm)var19;
                        FormRenderer var20 = FormUtilsClient.getRenderer(var9.getForm());
                        if (var20 instanceof ModelFormRenderer) {
                           ModelFormRenderer var13 = (ModelFormRenderer)var20;
                           class_4587 var14 = new class_4587();
                           var14.method_34426();
                           if (var10 != null && !var10.isBlank()) {
                              Matrix4f var15 = PovHandMatrices.getFull(var10);
                              if (var15 != null) {
                                 MatrixStackUtils.multiply(var14, var15);
                              }
                           } else {
                              var14.method_46416(0.0F, -0.75F, -1.2F);
                              var14.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
                           }

                           String var21 = FormUtils.getPath(var9.getForm());
                           PovHandMatrices.captureBodyPart(var21, var13, var9.getRenderEntity(this.entity), var14, var9.transform.get());
                           if (var7 >= 0 && !String.valueOf(var7).equals(var21)) {
                              PovHandMatrices.captureBodyPart(String.valueOf(var7), var13, var9.getRenderEntity(this.entity), var14, var9.transform.get());
                           }

                           if (var9.getId() != null && !var9.getId().equals(var21) && !var9.getId().equals(String.valueOf(var7))) {
                              PovHandMatrices.captureBodyPart(var9.getId(), var13, var9.getRenderEntity(this.entity), var14, var9.transform.get());
                           }
                        }
                     }

                     var1.stack.method_22909();
                     if (var1.world != null) {
                        var1.world.method_22909();
                     }

                     var7++;
                  }
               }
            }
         } finally {
            this.bbsPov$activeFormContext = null;
            this.bbsPov$editorSceneBase = null;
            PovHandPlayback.suppressFormTransform = var5;
         }
      }
   }

   @Inject(
      method = {"renderBodyParts"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$cancelNativeBodyPartsInHandEditor(FormRenderingContext var1, CallbackInfo var2) {
      UIPovHandEditor var3;
      if (UIPovHandEditor.isActive()
         && (var3 = UIPovHandEditor.getActive()) != null
         && var3.getRootForm() != null
         && ((ModelFormRenderer)this).getForm() == var3.getRootForm()) {
         if (this.bones != null) {
            this.bones.clear();
         }

         var2.cancel();
      }
   }

   @Unique
   private void bbsPov$renderFirstPersonArm(FormRenderingContext var1, class_1268 var2) {
      class_4587 var3 = var1.stack;
      var3.method_22903();
      boolean var4 = var2 == class_1268.field_5808;
      float var5 = var4 ? 1.0F : -1.0F;
      var3.method_46416(var5 * 0.64000005F, -0.6F, -0.71999997F);
      var3.method_22907(class_7833.field_40716.rotationDegrees(var5 * 45.0F));
      var3.method_46416(var5 * -1.0F, 3.6F, 3.5F);
      var3.method_22907(class_7833.field_40718.rotationDegrees(var5 * 120.0F));
      var3.method_22907(class_7833.field_40714.rotationDegrees(200.0F));
      var3.method_22907(class_7833.field_40716.rotationDegrees(var5 * -135.0F));
      var3.method_46416(var5 * 5.6F, 0.0F, 0.0F);
      ((ModelFormRenderer)this).renderArm(var3, class_765.method_23687(15, 15), null, var2);
      var3.method_22909();
   }

   @Override
   public void bbsPov$renderBodyParts(int var1, StencilMap var2) {
      if (!UIPovHandEditor.isActive() && this.form != null && this.form.parts != null) {
         int var3 = 0;
         boolean var4 = PovHandPlayback.suppressFormTransform;
         PovHandPlayback.suppressFormTransform = true;

         try {
            for (BodyPart var6 : this.form.parts.getAllTyped()) {
               Form var7 = var6.getForm();
               if (var7 != null && var7.visible.get()) {
                  class_4587 var8 = new class_4587();
                  String var9 = var6.bone.get();
                  if (var9 != null && !var9.isBlank()) {
                     Matrix4f var10 = PovHandMatrices.getFull(var9);
                     if (var10 == null) {
                        var3++;
                        continue;
                     }

                     MatrixStackUtils.multiply(var8, var10);
                  } else {
                     var8.method_46416(0.0F, -0.75F, -1.2F);
                     var8.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
                  }

                  float var21 = this.bbsPov$renderTransition;
                  if (var21 == 0.0F) {
                     var21 = PovHandPlayback.getActiveTransition();
                  }

                  FormRenderingContext var11 = new FormRenderingContext()
                     .set(FormRenderType.ITEM_FP, this.entity, var8, var1, class_4608.field_21444, var21)
                     .stencilMap(var2);
                  if (var2 != null) {
                     PovHandPicking.registerBodyPart(var7, var3);
                  }

                  boolean var12 = GL11.glIsEnabled(2929);
                  boolean var13 = GL11.glGetBoolean(2930);
                  int var14 = GL11.glGetInteger(2932);

                  try {
                     RenderSystem.enableDepthTest();
                     RenderSystem.depthMask(true);
                     RenderSystem.depthFunc(515);
                     this.renderBodyPart(var6, var11);
                     RenderSystem.depthFunc(var14 == 519 ? 515 : var14);
                  } catch (Throwable var19) {
                     RenderSystem.depthFunc(var14 == 519 ? 515 : var14);
                     RenderSystem.depthMask(var13);
                     if (var12) {
                        RenderSystem.enableDepthTest();
                     } else {
                        RenderSystem.disableDepthTest();
                     }

                     throw var19;
                  }

                  RenderSystem.depthMask(var13);
                  if (var12) {
                     RenderSystem.enableDepthTest();
                  } else {
                     RenderSystem.disableDepthTest();
                  }

                  var3++;
               } else {
                  var3++;
               }
            }

            if (var2 == null) {
               this.bbsPov$captureBodyPartRecursive(this.form, this.entity, "");
            }
         } finally {
            PovHandPlayback.suppressFormTransform = var4;
         }
      }
   }

   @Unique
   private void bbsPov$captureBodyPartRecursive(Form var1, IEntity var2, String var3) {
      if (var1 != null && var1.parts != null) {
         for (BodyPart var5 : var1.parts.getAllTyped()) {
            Form var7 = var5.getForm();
            if (var7 != null && var7.visible.get()) {
               String var8 = var5.bone.get();
               class_4587 var9 = new class_4587();
               var9.method_34426();
               if (var3 != null && !var3.isEmpty()) {
                  Matrix4f var12 = var8 != null && !var8.isBlank() ? PovHandMatrices.getFull(var3 + "/" + var8) : PovHandMatrices.getFull(var3);
                  if (var12 == null) {
                     var12 = PovHandMatrices.getFull(var3);
                  }

                  if (var12 != null) {
                     MatrixStackUtils.multiply(var9, var12);
                  }
               } else if (var8 != null && !var8.isBlank()) {
                  Matrix4f var10 = PovHandMatrices.getFull(var8);
                  if (var10 != null) {
                     MatrixStackUtils.multiply(var9, var10);
                  }
               } else {
                  var9.method_46416(0.0F, -0.75F, -1.2F);
                  var9.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
               }

               String var13 = FormUtils.getPath(var7);
               FormRenderer var6;
               if (var7 instanceof ModelForm && (var6 = FormUtilsClient.getRenderer(var7)) instanceof ModelFormRenderer) {
                  ModelFormRenderer var11 = (ModelFormRenderer)var6;
                  PovHandMatrices.captureBodyPart(var13, var11, var5.getRenderEntity(var2), var9, var5.transform.get());
                  MatrixStackUtils.applyTransform(var9, var5.transform.get());
                  this.bbsPov$captureBodyPartRecursive(var7, var2, var13);
               }
            }
         }
      }
   }
}
