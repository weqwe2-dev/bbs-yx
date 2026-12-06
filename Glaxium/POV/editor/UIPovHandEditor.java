package Glaxium.POV.editor;

import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hand.editor.HandBoneHierarchy;
import Glaxium.POV.hand.editor.HandBoneUtils;
import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import java.util.List;
import java.util.Objects;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.forms.UIFormList;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.forms.editors.UIForms;
import mchorse.bbs_mod.ui.forms.editors.forms.UIModelForm;
import mchorse.bbs_mod.ui.forms.editors.panels.UIFormPanel;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIModelPoseEditor;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.EventPropagation;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_310;
import org.joml.Matrix4f;

public class UIPovHandEditor extends UIElement {
   private static UIPovHandEditor active;
   private final UIFilmPanel filmPanel;
   private final UIDashboard dashboard;
   private Replay replay;
   private RecordedHandData hand;
   private UIFormPalette palette;
   private UIFormEditor formEditor;
   private String filteredModel = "";
   private Form lastConfiguredForm;
   private String lastConfiguredModel;
   private boolean configuredCamera;

   public static boolean isActive() {
      return active != null;
   }

   public static UIPovHandEditor getActive() {
      return active;
   }

   public static UIPovHandEditor open(UIFilmPanel var0, Replay var1, RecordedHandData var2) {
      if (var0 == null) {
         return null;
      } else {
         UIDashboard var3 = var0.dashboard;
         if (active != null) {
            active.closeEditor();
         }

         if (var0.getContext() != null) {
            var0.getContext().closeContextMenu();
         }

         Object var4 = var3 != null && var3.main != null ? var3.main : var0.getRoot();
         if (var4 == null) {
            return null;
         } else {
            UIPovHandEditor var5 = new UIPovHandEditor(var0, var3, var1, var2);
            var5.resetFlex().relative((UIElement)var4).full((UIElement)var4);
            ((UIElement)var4).add(var5);
            var5.resize();
            active = var5;
            return var5;
         }
      }
   }

   public UIPovHandEditor(UIFilmPanel var1, UIDashboard var2, Replay var3, RecordedHandData var4) {
      active = this;
      this.eventPropagataion(EventPropagation.BLOCK).markContainer();
      this.filmPanel = var1;
      this.dashboard = var2;
      this.replay = var3;
      this.hand = var4;
      Form var5 = var4 == null ? null : var4.ensureBaseForm(var3 == null ? null : var3.form.get());
      this.palette = new UIFormPalette(var1x -> {
         if (var1x != null && this.hand != null) {
            this.hand.baseForm.set(FormUtils.copy(var1x));
         }
      });
      this.palette.noBackground();
      this.palette.cantExit();
      this.palette.setSelected(var5);
      this.palette.edit(true);
      this.formEditor = this.palette.editor;
      this.formEditor.resetFlex().relative(this).full(this);
      this.configureEditor();
      this.add(this.formEditor);
   }

   private void configureEditor() {
      if (this.formEditor != null) {
         this.formEditor.renderer.setVisible(true);
         this.formEditor.renderer.grid = false;
         this.formEditor.renderer.updatable();
         Area var2 = this.getGapArea();
         this.formEditor.renderer.area.set(var2.x, var2.y, var2.w, var2.h);
         this.formEditor.renderer.resetFlex().relative(this).xy(var2.x, var2.y).wh(var2.w, var2.h);
         this.formEditor.renderer.setPosition(0.0F, 0.0F, 0.0F);
         this.formEditor.renderer.setDistance(0.0F);
         this.formEditor.renderer.setRotation(0.0F, 0.0F);
         this.formEditor.icons.setVisible(false);
         this.formEditor.statesEditor.setVisible(false);
         this.formEditor.finish.setVisible(false);
         this.formEditor.openStateEditor.setVisible(false);
         this.formEditor.bodyPartEditor.useTarget.setVisible(false);
         this.formEditor.forms.x(0);
         UIForms.FormEntry var3 = this.formEditor.formsList != null ? this.formEditor.formsList.getCurrentFirst() : null;
         boolean var4 = var3 == null || var3.part == null;
         Form var5 = var4 ? this.getRootForm() : (var3 != null ? var3.getForm() : this.formEditor.form);
         String var1;
         if (var5 instanceof ModelForm var6) {
            var1 = var6.model.get();
         } else {
            var1 = "";
         }

         if (this.formEditor.editor instanceof UIModelForm var8 && var8.modelPanel != null) {
            if (var4) {
               if (var8.modelPanel.shapeKeysSection != null) {
                  var8.modelPanel.shapeKeysSection.removeFromParent();
               }

               if (var8.modelPanel.poseEditor != null
                  && (var5 != this.lastConfiguredForm || !Objects.equals(var1, this.lastConfiguredModel))
                  && var5 instanceof ModelForm var10) {
                  filterModelPoseEditor(var8.modelPanel.poseEditor, var10);
               }
            } else {
               ModelInstance var9;
               ModelForm var11;
               if (var8.modelPanel.poseEditor != null
                  && (var5 != this.lastConfiguredForm || !Objects.equals(var1, this.lastConfiguredModel))
                  && var5 instanceof ModelForm
                  && (var9 = ModelFormRenderer.getModel(var11 = (ModelForm)var5)) != null
                  && var9.getModel() != null) {
                  var8.modelPanel.poseEditor.fillGroups(var9.getModel(), var9.getFlippedParts(), false, null);
               }
            }
         }

         this.lastConfiguredForm = var5;
         this.lastConfiguredModel = var1;
      }
   }

   public static void filterModelPoseEditor(UIModelPoseEditor var0, ModelForm var1) {
      if (var0 != null && var1 != null) {
         ModelInstance var2 = ModelFormRenderer.getModel(var1);
         if (var2 != null && var2.getModel() != null) {
            HandBoneUtils.HandBones var3 = HandBoneUtils.collect(var2);
            if (!var3.depths().isEmpty()) {
               HandBoneHierarchy var4 = new HandBoneHierarchy(var2.getModel(), var3);
               var0.fillGroups(var4, var2.getFlippedParts(), false, null);
               String var5 = var0.getGroup();
               if (var5 != null && !var3.contains(var5)) {
                  String var6 = var3.mainRoot() != null && var3.contains(var3.mainRoot()) ? var3.mainRoot() : var3.depths().keySet().iterator().next();
                  var0.selectBone(var6);
               }
            }
         }
      }
   }

   public UIFilmPanel getFilmPanel() {
      return this.filmPanel;
   }

   public UIFormEditor getFormEditor() {
      return this.formEditor;
   }

   public Form getRootForm() {
      List var1;
      if (this.formEditor != null
         && this.formEditor.formsList != null
         && (var1 = this.formEditor.formsList.getList()) != null
         && !var1.isEmpty()
         && var1.get(0) != null
         && ((UIForms.FormEntry)var1.get(0)).getForm() != null) {
         return ((UIForms.FormEntry)var1.get(0)).getForm();
      } else if (this.formEditor != null && this.formEditor.form != null) {
         return FormUtils.getRoot(this.formEditor.form);
      } else {
         return this.hand != null ? this.hand.baseForm.get() : null;
      }
   }

   public Form getPreviewForm() {
      return this.getRootForm();
   }

   public static BodyPart findBodyPart(Form var0) {
      if (var0 == null) {
         return null;
      } else {
         UIPovHandEditor var1 = getActive();
         if (var1 == null) {
            return null;
         } else {
            Form var2 = var1.getRootForm();
            if (var2 != null && var2.parts != null) {
               for (BodyPart var4 : var2.parts.getAllTyped()) {
                  if (var4.getForm() == var0) {
                     return var4;
                  }
               }

               return null;
            } else {
               return null;
            }
         }
      }
   }

   public static int findBodyPartIndex(Form var0) {
      UIPovHandEditor var1 = getActive();
      if (var1 == null) {
         return -1;
      } else {
         Form var2 = var1.getRootForm();
         if (var2 != null && var2.parts != null) {
            int var3 = 0;

            for (BodyPart var5 : var2.parts.getAllTyped()) {
               if (var5.getForm() == var0) {
                  return var3;
               }

               var3++;
            }

            return -1;
         } else {
            return -1;
         }
      }
   }

   public static Matrix4f getBodyPartParent(BodyPart var0) {
      Matrix4f var1 = new Matrix4f();
      if (var0 == null) {
         return var1;
      } else {
         String var2 = var0.bone.get();
         if (var2 != null && !var2.isEmpty()) {
            Matrix4f var3 = PovHandMatrices.getFull(var2);
            if (var3 != null) {
               var1.set(var3);
            } else {
               var1.rotateY((float) Math.PI);
            }
         } else {
            var1.translate(0.0F, -0.75F, -1.2F);
            var1.rotateY((float)Math.toRadians(180.0));
         }

         return var1;
      }
   }

   public static Matrix4f getBodyPartBase(BodyPart var0) {
      Matrix4f var1 = getBodyPartParent(var0);
      if (var0 != null && var0.transform != null && var0.transform.get() != null) {
         Matrix4f var2 = new Matrix4f();
         var0.transform.get().setupMatrix(var2);
         var1.mul(var2);
      }

      return var1;
   }

   public static Matrix4f getBodyPartBoneMatrix(ModelForm var0, String var1, boolean var2, Matrix4f var3) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         ModelInstance var4 = ModelFormRenderer.getModel(var0);
         if (var4 != null && var4.getModel() != null) {
            MatrixCache var5 = new MatrixCache();
            var4.captureMatrices(var5);
            MatrixCacheEntry var6 = var5.get(var1);
            if (var6 != null) {
               Matrix4f var7 = var2 ? var6.matrix() : var6.origin();
               if (var7 != null) {
                  return new Matrix4f(var3).rotateY((float) Math.PI).mul(var7);
               }
            }

            return var3;
         } else {
            return var3;
         }
      } else {
         return var3;
      }
   }

   public static Matrix4f evaluateBodyPartBoneMatrix(ModelForm var0, String var1, Matrix4f var2) {
      return getBodyPartBoneMatrix(var0, var1, true, var2);
   }

   public static Matrix4f evaluateBodyPartBoneMatrix(ModelForm var0, String var1, Transform var2, Transform var3, Matrix4f var4) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         ModelInstance var5 = ModelFormRenderer.getModel(var0);
         if (var5 != null && var5.getModel() != null) {
            IModel var6 = var5.getModel();
            Pose var7 = var0.pose.get();
            Pose var8 = var7 == null ? new Pose() : var7.copy();
            Pose var9 = var8.copy();
            if (var2 != null && var3 != null) {
               PoseTransform var10 = var9.transforms.computeIfAbsent(var1, var0x -> new PoseTransform());
               var10.translate.add(var3.translate.x - var2.translate.x, var3.translate.y - var2.translate.y, var3.translate.z - var2.translate.z);
               Transform var11 = new Transform();
               var11.setModeQuaternion();
               var11.quat.set(var2.createRotation()).invert().mul(var3.createRotation());
               var10.addRotation(var11);
            }

            Matrix4f var13;
            try {
               var6.resetPose();
               var6.applyPose(var9);
               MatrixCache var17 = new MatrixCache();
               var5.captureMatrices(var17);
               MatrixCacheEntry var18 = var17.get(var1);
               if (var18 == null || var18.matrix() == null) {
                  return var4;
               }

               Matrix4f var12 = new Matrix4f(var4).rotateY((float) Math.PI).mul(var18.matrix());
               var13 = var12;
            } finally {
               var6.resetPose();
               var6.applyPose(var8);
            }

            return var13;
         } else {
            return var4;
         }
      } else {
         return var4;
      }
   }

   public void closeEditor() {
      if (active == this) {
         active = null;
      }

      if (this.filmPanel != null && this.filmPanel.getContext() != null) {
         this.filmPanel.getContext().closeContextMenu();
      }

      this.syncToBaseForm();
      this.removeFromParent();
      if (this.dashboard != null) {
         this.dashboard.resize(this.dashboard.width, this.dashboard.height);
      }

      UIFilmPanel var2 = this.filmPanel;
      UIFilmPanelPovAccess var1;
      if (this.filmPanel instanceof UIFilmPanelPovAccess && (var1 = (UIFilmPanelPovAccess)var2).bbsPov$getEditor() != null) {
         var1.bbsPov$getEditor().reloadHandModel();
      }
   }

   public void syncToBaseForm() {
      Form var1 = this.getRootForm();
      if (var1 != null && this.hand != null) {
         this.hand.baseForm.set(FormUtils.copy(var1));
      }
   }

   public Replay getReplay() {
      return this.replay;
   }

   public Area getGapArea() {
      int var1 = this.area.w > 0 ? this.area.w : class_310.method_1551().method_22683().method_4486();
      int var2 = this.area.h > 0 ? this.area.h : class_310.method_1551().method_22683().method_4502();
      int var3 = this.formEditor != null && this.formEditor.forms != null && this.formEditor.forms.isVisible() ? this.formEditor.forms.area.ex() : this.area.x;
      int var4 = this.area.ex() > 0 ? this.area.ex() : var1;
      if (this.formEditor != null && this.formEditor.editor != null) {
         UIFormPanel var5 = this.formEditor.editor.view instanceof UIFormPanel ? this.formEditor.editor.view : null;
         if (var5 != null && var5.options != null && var5.options.isVisible()) {
            var4 = var5.options.area.x;
         } else if (this.formEditor.editor instanceof UIModelForm var6
            && var6.modelPanel != null
            && var6.modelPanel.options != null
            && var6.modelPanel.options.isVisible()) {
            var4 = var6.modelPanel.options.area.x;
         }
      }

      if (var3 <= 0) {
         var3 = (int)((float)var1 * 0.15F);
      }

      if (var4 >= var1 || var4 <= var3) {
         var4 = (int)((float)var1 * 0.85F);
      }

      int var9 = this.area.y;
      int var10 = Math.max(1, var4 - var3);
      int var8 = Math.max(1, this.area.h > 0 ? this.area.h : var2);
      return new Area(var3, var9, var10, var8);
   }

   public Area getFrameArea() {
      Area var1 = this.getGapArea();
      int var2 = var1.w;
      float var3 = 1.7777778F;
      int var4 = Math.round((float)var2 / var3);
      if (var4 > var1.h) {
         var4 = var1.h;
         var2 = Math.round((float)var4 * var3);
      }

      int var5 = var1.x + (var1.w - var2) / 2;
      int var6 = var1.y + (var1.h - var4) / 2;
      return new Area(var5, var6, var2, var4);
   }

   @Override
   public void render(UIContext var1) {
      this.configureEditor();
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15198184);
      Area var2 = this.getGapArea();
      Area var3 = this.getFrameArea();
      if (this.formEditor != null && this.formEditor.renderer != null) {
         this.formEditor.renderer.area.set(var2.x, var2.y, var2.w, var2.h);
         if (this.formEditor.renderer.getGizmoStencil() != null) {
            this.formEditor.renderer.getGizmoStencil().resizeGUI(var2.w, var2.h);
         }

         float var5 = (float)Math.tan(Math.toRadians(35.0));
         this.formEditor.renderer.camera.fov = 2.0F * (float)Math.atan((double)(var5 * ((float)var2.h / (float)var3.h)));
      }

      boolean var4 = BBSSettings.lightInputs;
      BBSSettings.lightInputs = true;

      try {
         super.render(var1);
      } finally {
         BBSSettings.lightInputs = var4;
      }

      if (!this.isFormPickerOpen()) {
         if (var3.y > var2.y) {
            var1.batcher.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var3.y, -2013265920);
         }

         if (var3.ey() < var2.ey()) {
            var1.batcher.box((float)var2.x, (float)var3.ey(), (float)var2.ex(), (float)var2.ey(), -2013265920);
         }

         if (var3.x > var2.x) {
            var1.batcher.box((float)var2.x, (float)var3.y, (float)var3.x, (float)var3.ey(), -2013265920);
         }

         if (var3.ex() < var2.ex()) {
            var1.batcher.box((float)var3.ex(), (float)var3.y, (float)var2.ex(), (float)var3.ey(), -2013265920);
         }

         var1.batcher.outline((float)var3.x, (float)var3.y, (float)var3.ex(), (float)var3.ey(), -1996488705);
      }
   }

   public boolean isFormPickerOpen() {
      if (this.formEditor != null) {
         for (UIFormList var2 : this.formEditor.getChildren(UIFormList.class)) {
            if (var2.isVisible()) {
               return true;
            }
         }
      }

      for (UIFormList var5 : this.getChildren(UIFormList.class)) {
         if (var5.isVisible()) {
            return true;
         }
      }

      if (this.palette != null) {
         for (UIFormList var6 : this.palette.getChildren(UIFormList.class)) {
            if (var6.isVisible()) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public boolean subMouseReleased(UIContext var1) {
      this.syncToBaseForm();
      return super.subMouseReleased(var1);
   }

   @Override
   public boolean subKeyPressed(UIContext var1) {
      if (var1.isPressed(256)) {
         this.closeEditor();
         return true;
      } else {
         return super.subKeyPressed(var1);
      }
   }
}
