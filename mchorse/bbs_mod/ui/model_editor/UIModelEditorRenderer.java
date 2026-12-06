package mchorse.bbs_mod.ui.model_editor;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.CameraUtils;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelCube;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.utils.UIFormRenderer;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.ui.utils.GizmoInteraction;
import mchorse.bbs_mod.ui.utils.GizmoViewport;
import mchorse.bbs_mod.ui.utils.StencilFormFramebuffer;
import mchorse.bbs_mod.ui.utils.bones.UIBonePicker;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_765;
import net.minecraft.class_7833;
import net.minecraft.class_1304.class_1305;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIModelEditorRenderer extends UIFormRenderer implements GizmoViewport, UIBonePicker.Viewport {
   private static final float FIRST_PERSON_NEAR = 0.05F;
   static final int HOVER_COLOR = Colors.setA(-1, 0.6F);
   private static final float OUTLINE_THICKNESS = 0.00390625F;
   private final StencilFormFramebuffer stencil = new StencilFormFramebuffer();
   private final StencilMap stencilMap = new StencilMap();
   private final GizmoInteraction gizmo = new GizmoInteraction(this);
   private MatrixCache bones;
   private float transition;
   private Supplier<ModelSlotTarget> target = () -> null;
   private UIModelEditorRenderer.Pick onPick;
   private Supplier<List<UIModelEditorRenderer.Outline>> outlines = List::of;
   private boolean cubePicking;
   private ModelNode hovered;
   private int stencilBase;
   private Consumer<String> bonePicking;
   private String highlighted;
   private int proceduralPreview = -1;
   private boolean firstPerson;
   private boolean firstPersonShown;
   private float orbitFov;
   private float orbitNear;
   private static final Map<class_1304, class_1792> EQUIPMENT = Map.of(
      class_1304.field_6173,
      class_1802.field_8802,
      class_1304.field_6171,
      class_1802.field_22022,
      class_1304.field_6169,
      class_1802.field_8090,
      class_1304.field_6174,
      class_1802.field_8678,
      class_1304.field_6172,
      class_1802.field_8348,
      class_1304.field_6166,
      class_1802.field_22030
   );

   public void setProceduralPreview(int preview) {
      if (this.proceduralPreview != preview) {
         this.proceduralPreview = preview;
         this.entity.setHeadYaw(0.0F);
         this.entity.setPitch(0.0F);
         this.entity.setSwimming(false);
         this.entity.setLeaningPitch(0.0F);
         this.entity.getLimbAnimator().method_48567(0.0F);

         for (int i = 0; i < 7; i++) {
            this.entity.update();
         }
      }
   }

   public void setEquipment(boolean armor, boolean items) {
      for (Entry<class_1304, class_1792> entry : EQUIPMENT.entrySet()) {
         boolean worn = entry.getKey().method_5925() != class_1305.field_6177 ? armor : items;
         this.entity.setEquipmentStack(entry.getKey(), worn ? new class_1799((class_1935)entry.getValue()) : class_1799.field_8037);
      }
   }

   public UIModelEditorRenderer target(Supplier<ModelSlotTarget> target) {
      this.target = target;
      return this;
   }

   public UIModelEditorRenderer onPick(UIModelEditorRenderer.Pick callback) {
      this.onPick = callback;
      return this;
   }

   public UIModelEditorRenderer outlines(Supplier<List<UIModelEditorRenderer.Outline>> outlines) {
      this.outlines = outlines;
      return this;
   }

   public void setCubePicking(boolean cubePicking) {
      this.cubePicking = cubePicking;
      this.hovered = null;
   }

   public void highlight(String bone) {
      if (bone != null && !bone.isEmpty()) {
         this.highlighted = bone;
      }
   }

   public boolean isFirstPerson() {
      return this.firstPerson;
   }

   public void setFirstPerson(boolean firstPerson) {
      if (this.firstPerson != firstPerson) {
         this.firstPerson = firstPerson;
         if (firstPerson) {
            this.orbitFov = this.camera.fov;
            this.orbitNear = this.camera.near;
         } else {
            this.camera.fov = this.orbitFov;
            this.camera.near = this.orbitNear;
         }

         this.gizmo.stop();
         this.stencil.clearPicking();
      }
   }

   @Override
   public void startPicking(Consumer<String> callback) {
      this.stopPicking();
      this.bonePicking = callback;
   }

   @Override
   public void stopPicking() {
      Consumer<String> callback = this.bonePicking;
      this.bonePicking = null;
      if (callback != null) {
         callback.accept(null);
      }
   }

   @Override
   public StencilFormFramebuffer getGizmoStencil() {
      return this.stencil;
   }

   @Override
   public Matrix4f getGizmoProjection() {
      return this.camera.projection;
   }

   @Override
   public Area getGizmoArea() {
      return this.area;
   }

   @Override
   public boolean startGizmo(UIContext context, int stencilIndex) {
      ModelSlotTarget target = this.shownTarget();
      return target == null ? false : Gizmo.INSTANCE.start(stencilIndex, context.mouseX, context.mouseY, target.editor(), this.buildGizmoDrag(target));
   }

   @Override
   public void pickGizmoForm(UIContext context, Form form, String bone) {
      if (this.onPick != null && form == this.form && bone != null && !bone.isEmpty()) {
         this.pickAt(context, bone);
      }
   }

   private boolean pickAt(UIContext context, String bone) {
      int cube = -1;
      Model model = this.cubePicking ? this.cubicModel() : null;
      ModelGroup group = model == null ? null : this.hoveredGroup(model);
      if (group != null) {
         bone = group.id;
         cube = Window.isShiftPressed() ? -1 : this.pickCube(context, group);
      }

      return this.onPick.pick(bone, cube);
   }

   private Model cubicModel() {
      if (FormUtilsClient.getRenderer(this.form) instanceof ModelFormRenderer model && model.getModel() != null) {
         IModel var4 = model.getModel().model;
         if (var4 instanceof Model) {
            return (Model)var4;
         }
      }

      return null;
   }

   private ModelGroup hoveredGroup(Model model) {
      Pair<Form, String> pair = this.stencil.hasPicked() ? this.stencil.getPicked() : null;
      if (pair != null && pair.a == this.form) {
         int index = this.stencil.getIndex() - this.stencilBase;
         List<ModelGroup> groups = model.getOrderedGroups();
         return index >= 0 && index < groups.size() ? groups.get(index) : null;
      } else {
         return null;
      }
   }

   private int pickCube(UIContext context, ModelGroup group) {
      MatrixCacheEntry entry = this.boneEntry(group.id);
      if (entry == null) {
         return -1;
      } else {
         Vector3f offset = new Vector3f();
         Vector3f direction = CameraUtils.getMouseRay(
            this.camera.projection, this.camera.view, context.mouseX, context.mouseY, this.area.x, this.area.y, this.area.w, this.area.h, offset
         );
         Vector3d position = new Vector3d(this.camera.position).add(offset);
         Matrix4f toForm = this.toSceneMatrix(new Matrix4f()).invert();
         Vector3f origin = toForm.transformPosition(new Vector3f((float)position.x, (float)position.y, (float)position.z));
         toForm.transformDirection(direction);
         return ModelCubeFrames.pick(entry, group, origin, direction);
      }
   }

   private ModelNode hoveredNode(UIContext context) {
      Model model = this.cubePicking && this.area.isInside(context) ? this.cubicModel() : null;
      ModelGroup group = model == null ? null : this.hoveredGroup(model);
      if (group == null) {
         return null;
      } else if (Window.isShiftPressed()) {
         return ModelNode.group(group.id);
      } else {
         int cube = this.pickCube(context, group);
         return cube < 0 ? null : ModelNode.cube(group.id, cube);
      }
   }

   private void renderOutlines(UIContext context) {
      List<UIModelEditorRenderer.Outline> outlines = this.outlines.get();
      if (!outlines.isEmpty() || this.hovered != null) {
         Model model = this.cubicModel();
         if (model != null && this.bones != null) {
            class_4587 stack = context.render.batcher.getContext().method_51448();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            for (UIModelEditorRenderer.Outline outline : outlines) {
               this.renderOutline(stack, model, outline.node(), outline.color());
            }

            if (this.hovered != null && this.hovered.isGroup()) {
               this.renderSubtreeOutline(stack, model, model.getGroup(this.hovered.group()), HOVER_COLOR);
            } else if (this.hovered != null) {
               this.renderOutline(stack, model, this.hovered, HOVER_COLOR);
            }

            RenderSystem.depthMask(true);
         }
      }
   }

   private void renderSubtreeOutline(class_4587 stack, Model model, ModelGroup group, int color) {
      if (group != null) {
         for (int i = 0; i < group.cubes.size(); i++) {
            this.renderOutline(stack, model, ModelNode.cube(group.id, i), color);
         }

         for (ModelGroup child : group.children) {
            this.renderSubtreeOutline(stack, model, child, color);
         }
      }
   }

   private void renderOutline(class_4587 stack, Model model, ModelNode node, int color) {
      ModelGroup group = model.getGroup(node.group());
      MatrixCacheEntry entry = group == null ? null : this.boneEntry(group.id);
      if (entry != null && node.cube() >= 0 && node.cube() < group.cubes.size()) {
         ModelCube cube = group.cubes.get(node.cube());
         Vector3f min = ModelCubeFrames.boxMin(cube, new Vector3f());
         Vector3f max = ModelCubeFrames.boxMax(cube, new Vector3f());
         stack.method_22903();
         MatrixStackUtils.multiply(stack, ModelCubeFrames.cubeFrame(ModelCubeFrames.groupFrame(entry, group), cube));
         Draw.renderBox(
            stack,
            (double)min.x,
            (double)min.y,
            (double)min.z,
            (double)(max.x - min.x),
            (double)(max.y - min.y),
            (double)(max.z - min.z),
            Colors.getR(color),
            Colors.getG(color),
            Colors.getB(color),
            Colors.getA(color),
            0.00390625F
         );
         stack.method_22909();
      }
   }

   private ModelSlotTarget shownTarget() {
      ModelSlotTarget target = this.target.get();
      if (target != null && target.kind().firstPerson == this.firstPerson && target.editor().getTransform() != null) {
         return this.boneMatrix(target) == null ? null : target;
      } else {
         return null;
      }
   }

   private Matrix4f boneMatrix(ModelSlotTarget target) {
      MatrixCacheEntry entry = this.boneEntry(target.bone());
      return entry == null ? null : entry.matrix();
   }

   private MatrixCacheEntry boneEntry(String bone) {
      return this.bones != null && this.bones.has(bone) ? this.bones.get(bone) : null;
   }

   private MatrixCacheEntry sampleBone(String bone) {
      FormRenderer renderer = FormUtilsClient.getRenderer(this.form);
      if (renderer instanceof ModelFormRenderer model && model.getModel() != null) {
         model.getModel().clearChannels();
      }

      MatrixCache bones = renderer == null ? null : renderer.collectMatrices(this.entity, this.transition);
      return bones != null && bones.has(bone) ? bones.get(bone) : null;
   }

   private void captureBones(UIContext context) {
      FormRenderer renderer = FormUtilsClient.getRenderer(this.form);
      this.transition = context.getTransition();
      this.bones = renderer == null ? null : renderer.collectMatrices(this.entity, this.transition);
   }

   private void captureFirstPersonBones(ModelFormRenderer renderer) {
      ModelInstance instance = renderer.getModel();
      if (this.firstPersonShown && instance != null) {
         MatrixCache bones = new MatrixCache();
         instance.captureMatrices(bones);
         this.bones = bones;
      } else {
         this.bones = null;
      }
   }

   private Matrix4f parentFrame(ModelSlotTarget target) {
      Matrix4f frame = new Matrix4f();
      switch (target.kind()) {
         case FIRST_PERSON_MAIN:
         case FIRST_PERSON_OFF:
            class_4587 stack = new class_4587();
            ModelFormRenderer.applyFirstPersonArm(stack, !target.kind().offHand);
            stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            frame.set(stack.method_23760().method_23761());
            break;
         case ITEM_MAIN:
         case ITEM_OFF:
            Matrix4f bonex = this.boneMatrix(target);
            if (bonex != null) {
               frame.set(bonex).rotateX((float) (Math.PI / 2)).rotateY((float) Math.PI).translate(0.0F, 0.125F, 0.0F);
            }
            break;
         case ARMOR:
            Matrix4f bone = this.boneMatrix(target);
            if (bone != null) {
               frame.set(bone);
            }
            break;
         case POSE:
         case ANCHOR:
            MatrixCacheEntry entry = this.boneEntry(target.bone());
            if (entry != null) {
               frame.set(entry.origin());
            }
      }

      return frame;
   }

   private static Gizmo.HandleMask maskOf(ModelSlotTarget target) {
      return target.mask() == null ? Gizmo.HandleMask.ALL : target.mask();
   }

   private Matrix4f origin(ModelSlotTarget target, TransformSpace space, boolean fresh) {
      if (target.kind() != ModelSlotKind.POSE && target.kind() != ModelSlotKind.ANCHOR) {
         if (target.kind() == ModelSlotKind.CUBE) {
            if (fresh && target.apply() != null) {
               target.apply().run();
            }

            Model model = this.cubicModel();
            ModelGroup group = model == null ? null : model.getGroup(target.bone());
            MatrixCacheEntry entry = fresh ? this.sampleBone(target.bone()) : this.boneEntry(target.bone());
            return entry != null && group != null && target.cube() >= 0 && target.cube() < group.cubes.size()
               ? ModelCubeFrames.cubeGizmoFrame(ModelCubeFrames.groupFrame(entry, group), group.cubes.get(target.cube()), space.placesOnOwnFrame())
               : new Matrix4f();
         } else {
            Transform transform = target.editor().getTransform();
            Matrix4f origin = this.parentFrame(target);
            if (space.placesOnOwnFrame()) {
               transform.setupMatrix(origin);
            } else {
               origin.translate(transform.translate);
            }

            if (target.kind().firstPerson) {
               Matrix4f bone = this.boneMatrix(target);
               if (bone != null) {
                  Matrix4f full = this.parentFrame(target);
                  transform.setupMatrix(full);
                  full.mul(bone);
                  origin.setTranslation(full.getTranslation(new Vector3f()));
               }
            }

            return origin;
         }
      } else {
         if (fresh && target.apply() != null) {
            target.apply().run();
         }

         MatrixCacheEntry entry = fresh ? this.sampleBone(target.bone()) : this.boneEntry(target.bone());
         return entry == null ? new Matrix4f() : new Matrix4f(space.placesOnOwnFrame() ? entry.matrix() : entry.origin());
      }
   }

   public GizmoDrag buildGizmoDrag(ModelSlotTarget target) {
      GizmoDrag drag = GizmoDrag.fromRenderedGizmo(this.camera, this.area);
      if (drag == null) {
         return null;
      } else {
         Transform transform = target.editor().getTransform();
         drag.setGlobalAxes(this.getSceneAxes());
         drag.setJacobian(
            GizmoDrag.computeTranslateJacobian(
               transform, () -> this.toSceneMatrix(this.origin(target, TransformSpace.LOCAL, true)).getTranslation(new Vector3f())
            )
         );
         drag.setRotateAxes(
            GizmoDrag.computeRotateAxes(transform, () -> MatrixStackUtils.stripScale(this.toSceneMatrix(this.origin(target, TransformSpace.LOCAL, true))))
         );
         drag.setAdditiveRotationBase(this.poseRotationBase(target));
         drag.setFrameAxes(
            this.toSceneMatrix(this.origin(target, TransformSpace.LOCAL, true)), this.toSceneMatrix(this.origin(target, TransformSpace.PARENT, true))
         );
         return drag;
      }
   }

   private Vector3f poseRotationBase(ModelSlotTarget target) {
      if (target.kind() != ModelSlotKind.POSE || !(target.editor().getTransform() instanceof PoseTransform pose)) {
         return null;
      } else if (pose.rotationMode != Transform.RotationMode.QUATERNION && pose.fix == 0.0F) {
         MatrixCacheEntry entry = this.sampleBone(target.bone());
         return entry != null && entry.evaluatedRotation() != null ? new Vector3f(entry.evaluatedRotation()).sub(pose.rotate) : null;
      } else {
         return null;
      }
   }

   private void placeGizmo(class_4587 stack, ModelSlotTarget target) {
      TransformSpace space = target.editor().getSpace();
      MatrixStackUtils.multiply(stack, MatrixStackUtils.stripScale(this.origin(target, space, false)));
      Gizmo.INSTANCE.reorientForSpace(stack, space, this.camera.view, this.getSceneAxes());
   }

   private void ensureFramebuffer() {
      this.stencil.setup(Link.bbs("stencil_model_editor"));
      this.stencil.resizeGUI(this.area.w, this.area.h);
   }

   @Override
   public void resize() {
      super.resize();
      this.ensureFramebuffer();
   }

   @Override
   protected void setupViewport(UIContext context) {
      if (this.firstPerson) {
         this.camera.setFov((float)((Integer)class_310.method_1551().field_1690.method_41808().method_41753()).intValue());
         this.camera.near = 0.05F;
         this.camera.position.set(0.0, 0.0, 0.0);
         this.camera.rotation.set(0.0F, 0.0F, 0.0F);
      }

      super.setupViewport(context);
   }

   @Override
   protected void renderGrid(UIContext context) {
      if (!this.firstPerson) {
         super.renderGrid(context);
      }
   }

   @Override
   protected void update() {
      super.update();
      this.entity.setWorld(class_310.method_1551().field_1687);
      this.entity.getLimbAnimator().method_48567(0.0F);
      this.entity.update();
      if (this.proceduralPreview >= 0) {
         float age = (float)this.entity.getAge();
         float speed = this.proceduralPreview != 1 && this.proceduralPreview != 4 ? 0.0F : 1.0F;
         this.entity.getLimbAnimator().method_48567(speed);
         this.entity.getLimbAnimator().method_48568(speed, 1.0F);
         this.entity.setHeadYaw(this.proceduralPreview == 2 ? (float)Math.sin((double)(age * 0.05F)) * 60.0F : 0.0F);
         this.entity.setPitch(this.proceduralPreview == 2 ? (float)Math.sin((double)(age * 0.08F)) * 30.0F : 0.0F);
         this.entity.setSwimming(this.proceduralPreview == 4);
         this.entity.setLeaningPitch(this.proceduralPreview == 4 ? 1.0F : 0.0F);
         if (this.proceduralPreview == 3 && (int)age % 24 == 0) {
            this.entity.swingArm();
         }
      }

      if (this.form != null) {
         this.form.update(this.entity);
      }
   }

   @Override
   protected void renderUserModel(UIContext context) {
      if (this.form != null) {
         FormRenderingContext formContext = new FormRenderingContext()
            .set(
               FormRenderType.PREVIEW,
               this.entity,
               context.batcher.getContext().method_51448(),
               class_765.method_23687(15, 15),
               class_4608.field_21444,
               context.getTransition()
            )
            .camera(this.camera)
            .modelRenderer(context.getTick());
         if (this.firstPerson) {
            this.renderFirstPerson(context);
         } else {
            FormTranslucentQueue.begin();
            FormUtilsClient.render(this.form, formContext);
            FormTranslucentQueue.flush();
            this.captureBones(context);
         }

         this.hovered = this.hoveredNode(context);
         this.renderOutlines(context);
         Gizmo.INSTANCE.setViewportHeight((float)this.area.h);
         ModelSlotTarget shown = this.shownTarget();
         if (shown != null) {
            this.renderAxes(context, shown);
         }

         boolean inside = this.area.isInside(context);
         if (inside || this.highlighted != null && !this.firstPerson) {
            GlStateManager._disableScissorTest();
            this.stencilMap.setup();
            this.stencilBase = this.stencilMap.objectIndex;
            this.stencil.apply();
            if (!this.firstPerson) {
               FormUtilsClient.render(this.form, formContext.stencilMap(this.stencilMap));
            }

            if (shown != null && !UIBaseMenu.isHideGizmoHeld()) {
               class_4587 stack = context.render.batcher.getContext().method_51448();
               stack.method_22903();
               this.placeGizmo(stack, shown);
               Gizmo.INSTANCE.renderStencil(stack, maskOf(shown));
               stack.method_22909();
            }

            if (inside) {
               this.stencil.pickGUI(context, this.area, BBSSettings.gizmoHoverTolerance.get(), 19);
            } else {
               this.stencil.clearIndex();
            }

            this.stencil.unbind(this.stencilMap);
            class_310.method_1551().method_1522().method_1235(true);
            GlStateManager._enableScissorTest();
         } else {
            this.stencil.clearPicking();
         }

         this.gizmo.update(context);
      }
   }

   private void renderFirstPerson(UIContext context) {
      this.firstPersonShown = false;
      this.bones = null;
      if (FormUtilsClient.getRenderer(this.form) instanceof ModelFormRenderer renderer) {
         ModelSlotTarget target = this.target.get();
         boolean mainHand = target == null || !target.kind().firstPerson || !target.kind().offHand;
         class_4587 stack = context.batcher.getContext().method_51448();
         renderer.ensureAnimator(context.getTransition());
         stack.method_22903();
         ModelFormRenderer.applyFirstPersonArm(stack, mainHand);
         this.firstPersonShown = renderer.renderFirstPersonHand(stack, class_765.method_23687(15, 15), mainHand ? class_1268.field_5808 : class_1268.field_5810);
         stack.method_22909();
         this.captureFirstPersonBones(renderer);
      }
   }

   private void renderAxes(UIContext context, ModelSlotTarget target) {
      class_4587 stack = context.render.batcher.getContext().method_51448();
      stack.method_22903();
      this.placeGizmo(stack, target);
      if (UIBaseMenu.shouldRenderAxes()) {
         RenderSystem.disableDepthTest();
         Gizmo.INSTANCE.render(stack, maskOf(target));
         RenderSystem.enableDepthTest();
      }

      stack.method_22909();
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      this.gizmo.renderSphereHighlight(context);
      this.gizmo.renderReadout(context);
      if (this.firstPerson) {
         this.renderFirstPersonOverlay(context);
      }

      int index = this.stencil.hasPicked() ? this.stencil.getIndex() : (this.highlighted == null ? 0 : this.stencil.indexOf(this.form, this.highlighted));
      this.highlighted = null;
      if (index > 0) {
         this.stencil.renderPreview(context, this.area, index);
      }

      if (this.stencil.hasPicked()) {
         Pair<Form, String> pair = this.stencil.getPicked();
         if (pair != null && pair.a != null && !pair.b.isEmpty()) {
            context.batcher.textCard(pair.b, (float)(context.mouseX + 12), (float)(context.mouseY + 8));
         }
      } else if (this.bonePicking != null && this.area.isInside(context)) {
         context.batcher.textCard(UIKeys.BONE_PICKER_CLICK_BONE.get(), (float)(context.mouseX + 12), (float)(context.mouseY + 8));
      }
   }

   private void renderFirstPersonOverlay(UIContext context) {
      int cx = this.area.mx();
      int cy = this.area.my();
      int color = Colors.setA(-1, 0.6F);
      context.batcher.outline((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), Colors.setA(-1, 0.2F));
      context.batcher.box((float)(cx - 5), (float)cy, (float)(cx + 5), (float)(cy + 1), color);
      context.batcher.box((float)cx, (float)(cy - 5), (float)(cx + 1), (float)(cy + 5), color);
      if (!this.firstPersonShown) {
         FontRenderer font = context.batcher.getFont();
         String label = UIKeys.MODEL_EDITOR_FIRST_PERSON_NO_SLOT.get();
         context.batcher.textCard(label, (float)(cx - font.getWidth(label) / 2), (float)(cy + 12), -1, -2013265920);
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (!this.area.isInside(context)) {
         return super.subMouseClicked(context);
      } else {
         if (this.bonePicking != null) {
            if (context.mouseButton == 1) {
               this.stopPicking();
               return true;
            }

            if (context.mouseButton == 0) {
               Consumer<String> callback = this.bonePicking;
               Pair<Form, String> pair = this.stencil.hasPicked() ? this.stencil.getPicked() : null;
               this.bonePicking = null;
               callback.accept(pair != null && pair.a == this.form ? pair.b : null);
               return true;
            }
         }

         if (this.gizmo.mouseClicked(context)) {
            return true;
         } else {
            if (context.mouseButton == 0 && this.stencil.hasPicked() && this.onPick != null) {
               Pair<Form, String> pair = this.stencil.getPicked();
               if (pair != null && pair.a == this.form && !pair.b.isEmpty() && this.pickAt(context, pair.b)) {
                  return true;
               }
            }

            return !this.firstPerson ? super.subMouseClicked(context) : context.mouseButton == 0 || context.mouseButton == 2;
         }
      }
   }

   @Override
   public boolean subMouseScrolled(UIContext context) {
      return this.firstPerson && this.area.isInside(context) ? true : super.subMouseScrolled(context);
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      return this.gizmo.mouseReleased(context) ? true : super.subMouseReleased(context);
   }

   @Environment(EnvType.CLIENT)
   public static record Outline(ModelNode node, int color) {
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface Pick {
      boolean pick(String var1, int var2);
   }
}
