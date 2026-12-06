package mchorse.bbs_mod.ui.model_blocks;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.blocks.ModelBlockSound;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.blocks.entities.ModelBody;
import mchorse.bbs_mod.blocks.entities.ModelEquipment;
import mchorse.bbs_mod.blocks.entities.ModelProperties;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.CameraUtils;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.dashboard.panels.UIDashboardPanel;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.forms.UINestedEdit;
import mchorse.bbs_mod.ui.forms.UIToggleEditorEvent;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIItemStack;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UICirculate;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.events.UIRemovedEvent;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.framework.elements.utils.UISplitter;
import mchorse.bbs_mod.ui.model_blocks.camera.ImmersiveModelBlockCameraController;
import mchorse.bbs_mod.ui.model_blocks.camera.OrbitModelBlockCameraController;
import mchorse.bbs_mod.ui.onboarding.TourAnchors;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.ui.utils.GizmoInteraction;
import mchorse.bbs_mod.ui.utils.GizmoViewport;
import mchorse.bbs_mod.ui.utils.StencilFormFramebuffer;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.AABB;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.PlayerUtils;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1304;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_284;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_239.class_240;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIModelBlockPanel extends UIDashboardPanel implements GizmoViewport {
   private boolean toggleRendering;
   private static final class_1304[] EQUIPMENT_SLOTS = new class_1304[]{
      class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166, class_1304.field_6173, class_1304.field_6171
   };
   private static final Map<String, Boolean> sectionFolds = new HashMap<>();
   public UIScrollView scrollView;
   public UISplitter draggable;
   public UIElement editor;
   public UIModelBlockEntityList modelBlocks;
   public UISearchList<ModelBlockEntity> modelBlocksSearch;
   public UINestedEdit pickEdit;
   public UIToggle enabled;
   public UIToggle shadow;
   public UIToggle global;
   public UIToggle lookAt;
   public UIPropTransform transform;
   public UISection bodySection;
   public UISection equipmentSection;
   public UICirculate hitboxMode;
   public UIElement hitboxManual;
   public UITrackpad hitboxMinX;
   public UITrackpad hitboxMinY;
   public UITrackpad hitboxMinZ;
   public UITrackpad hitboxMaxX;
   public UITrackpad hitboxMaxY;
   public UITrackpad hitboxMaxZ;
   public UIToggle solid;
   public UIToggle cameraCollision;
   public UITrackpad hardness;
   public UITrackpad lightLevel;
   public UICirculate sound;
   public Map<class_1304, UIItemStack> equipmentSlots = new EnumMap<>(class_1304.class);
   private final StencilFormFramebuffer gizmoStencil = new StencilFormFramebuffer();
   private final StencilMap gizmoStencilMap = new StencilMap();
   private final GizmoInteraction gizmo = new GizmoInteraction(this);
   private final Camera gizmoCamera = new Camera();
   private final Matrix4f gizmoProjection = new Matrix4f();
   private ModelBlockEntity modelBlock;
   private ModelBlockEntity hovered;
   private Vector3f mouseDirection = new Vector3f();
   private Set<ModelBlockEntity> toSave = new HashSet<>();
   private ImmersiveModelBlockCameraController cameraController;
   public final OrbitModelBlockCameraController orbit = new OrbitModelBlockCameraController(this);
   private UIElement keyDude = new UIElement().noCulling();

   public boolean isRenderingToggled() {
      return this.toggleRendering;
   }

   public UIModelBlockPanel(UIDashboard dashboard) {
      super(dashboard);
      this.keyDude
         .keys()
         .register(
            Keys.MODEL_BLOCKS_MOVE_TO,
            () -> {
               class_310 mc = class_310.method_1551();
               class_4184 camera = mc.field_1773.method_19418();
               class_3965 blockHitResult = RayTracing.rayTrace(mc.field_1687, camera.method_19326(), RayTracing.fromVector3f(this.mouseDirection), 512.0);
               if (blockHitResult.method_17783() != class_240.field_1333) {
                  class_243 hit = blockHitResult.method_17784();
                  class_2338 pos = this.modelBlock.method_11016();
                  this.modelBlock
                     .getProperties()
                     .getTransform()
                     .translate
                     .set(
                        hit.field_1352 - (double)pos.method_10263() - 0.5,
                        hit.field_1351 - (double)pos.method_10264(),
                        hit.field_1350 - (double)pos.method_10260() - 0.5
                     );
                  this.fillData();
               }
            }
         )
         .active(() -> this.modelBlock != null);
      this.modelBlocks = new UIModelBlockEntityList(l -> this.fill(l.get(0), false));
      this.modelBlocks.context(menu -> {
         if (this.modelBlock != null) {
            menu.action(UIKeys.MODEL_BLOCKS_KEYS_TELEPORT, this::teleport);
         }
      });
      this.modelBlocks.background();
      this.modelBlocksSearch = new UISearchList<>(this.modelBlocks);
      this.modelBlocksSearch.label(UIKeys.GENERAL_SEARCH);
      this.modelBlocksSearch.h(100).expand();
      TourAnchors.register("model_blocks.list", () -> this.modelBlocksSearch);
      TourAnchors.register("model_blocks.form", () -> this.pickEdit);
      TourAnchors.register("model_blocks.transform", () -> this.transform);
      this.pickEdit = new UINestedEdit(editing -> {
         UIFormPalette palette = UIFormPalette.open(this, editing, this.modelBlock.getProperties().getForm(), f -> {
            this.pickEdit.setForm(f);
            if (this.modelBlock != null) {
               this.modelBlock.getProperties().setForm(f);
            }
         });
         palette.immersive();
         palette.editor.keys().register(Keys.MODEL_BLOCKS_TOGGLE_RENDERING, () -> this.toggleRendering = !this.toggleRendering);
         palette.editor.renderer.full(dashboard.getRoot());
         palette.editor.renderer.setTarget(this.modelBlock.getEntity());
         palette.editor.renderer.setRenderForm(() -> !this.toggleRendering);
         palette.getEvents().register(UIToggleEditorEvent.class, e -> {
            if (e.editing) {
               this.addCameraController(palette);
            } else {
               this.removeCameraController();
            }
         });
         palette.getEvents().register(UIRemovedEvent.class, e -> {
            this.scrollView.setVisible(true);
            this.draggable.setVisible(true);
         });
         palette.resize();
         if (editing) {
            this.addCameraController(palette);
         }

         this.scrollView.setVisible(false);
         this.draggable.setVisible(false);
      });
      this.pickEdit.keybinds();
      this.enabled = new UIToggle(UIKeys.CAMERA_PANELS_ENABLED, b -> this.modelBlock.getProperties().setEnabled(b.getValue()));
      this.shadow = new UIToggle(UIKeys.MODEL_BLOCKS_SHADOW, b -> this.modelBlock.getProperties().setShadow(b.getValue()));
      this.global = new UIToggle(UIKeys.MODEL_BLOCKS_GLOBAL, b -> {
         this.modelBlock.getProperties().setGlobal(b.getValue());
         class_310.method_1551().field_1769.method_3279();
      });
      this.lookAt = new UIToggle(UIKeys.CAMERA_PANELS_LOOK_AT, b -> this.modelBlock.getProperties().setLookAt(b.getValue()));
      this.transform = new UIPropTransform();
      this.transform.enableHotkeys();
      this.transform.hotkeyDrag(this::buildGizmoDrag);
      this.hitboxMode = new UICirculate(b -> {
         this.getBody().setHitboxMode(ModelBody.HitboxMode.values()[b.getValue()]);
         this.updateHitboxManualVisibility();
      });
      this.hitboxMode.addLabel(UIKeys.MODEL_BLOCKS_BODY_HITBOX_CUBE);
      this.hitboxMode.addLabel(UIKeys.MODEL_BLOCKS_BODY_HITBOX_FORM);
      this.hitboxMode.addLabel(UIKeys.MODEL_BLOCKS_BODY_HITBOX_MANUAL);
      this.hitboxMinX = new UITrackpad(v -> this.getBody().getHitboxMin().x = v.floatValue());
      this.hitboxMinY = new UITrackpad(v -> this.getBody().getHitboxMin().y = v.floatValue());
      this.hitboxMinZ = new UITrackpad(v -> this.getBody().getHitboxMin().z = v.floatValue());
      this.hitboxMaxX = new UITrackpad(v -> this.getBody().getHitboxMax().x = v.floatValue());
      this.hitboxMaxY = new UITrackpad(v -> this.getBody().getHitboxMax().y = v.floatValue());
      this.hitboxMaxZ = new UITrackpad(v -> this.getBody().getHitboxMax().z = v.floatValue());
      this.hitboxManual = UI.column(
         UI.label(UIKeys.MODEL_BLOCKS_BODY_HITBOX_MIN),
         UI.row(this.hitboxMinX, this.hitboxMinY, this.hitboxMinZ),
         UI.label(UIKeys.MODEL_BLOCKS_BODY_HITBOX_MAX),
         UI.row(this.hitboxMaxX, this.hitboxMaxY, this.hitboxMaxZ)
      );
      this.hitboxManual.setVisible(false);
      this.solid = new UIToggle(UIKeys.MODEL_BLOCKS_BODY_SOLID, b -> this.getBody().setSolid(b.getValue()));
      this.cameraCollision = new UIToggle(UIKeys.MODEL_BLOCKS_BODY_CAMERA, b -> this.getBody().setCameraCollision(b.getValue()));
      this.hardness = new UITrackpad(v -> {
         this.getBody().setHardness(v.floatValue());
         this.save(this.modelBlock);
      });
      this.hardness.limit(0.0).tooltip(UIKeys.MODEL_BLOCKS_BODY_HARDNESS_TOOLTIP);
      this.lightLevel = new UITrackpad(v -> {
         this.getBody().setLightLevel(v.intValue());
         this.save(this.modelBlock);
      });
      this.lightLevel.limit(0.0, 15.0, true);
      this.sound = new UICirculate(b -> {
         this.getBody().setSound(ModelBlockSound.values()[b.getValue()]);
         this.save(this.modelBlock);
      });
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_STONE);
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_WOOD);
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_METAL);
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_GLASS);
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_WOOL);
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_GRASS);
      this.sound.addLabel(UIKeys.MODEL_BLOCKS_BODY_SOUND_NONE);
      this.bodySection = new UISection(UIKeys.MODEL_BLOCKS_BODY).remember(sectionFolds, "body", false);
      this.bodySection
         .fields
         .add(
            this.hitboxMode,
            this.hitboxManual,
            this.solid,
            this.cameraCollision,
            UI.labelRow(UIKeys.MODEL_BLOCKS_BODY_HARDNESS, this.hardness),
            UI.labelRow(UIKeys.MODEL_BLOCKS_BODY_LIGHT, this.lightLevel),
            this.sound
         );
      IKey[] slotTooltips = new IKey[]{
         UIKeys.MODEL_BLOCKS_EQUIPMENT_HEAD,
         UIKeys.MODEL_BLOCKS_EQUIPMENT_CHEST,
         UIKeys.MODEL_BLOCKS_EQUIPMENT_LEGS,
         UIKeys.MODEL_BLOCKS_EQUIPMENT_FEET,
         UIKeys.MODEL_BLOCKS_EQUIPMENT_MAINHAND,
         UIKeys.MODEL_BLOCKS_EQUIPMENT_OFFHAND
      };
      Icon[] slotIcons = new Icon[]{Icons.ARMOR_HELMET, Icons.ARMOR_CHESTPLATE, Icons.ARMOR_LEGGINGS, Icons.ARMOR_BOOTS, Icons.HOTBAR, Icons.LIMB};

      for (int i = 0; i < EQUIPMENT_SLOTS.length; i++) {
         class_1304 slot = EQUIPMENT_SLOTS[i];
         UIItemStack stackUI = new UIItemStack(stack -> this.getEquipment().set(slot, stack));
         stackUI.placeholder(slotIcons[i]).tooltip(slotTooltips[i]);
         this.equipmentSlots.put(slot, stackUI);
      }

      this.equipmentSection = new UISection(UIKeys.MODEL_BLOCKS_EQUIPMENT).remember(sectionFolds, "equipment", false);
      this.equipmentSection
         .fields
         .add(
            UI.row(this.equipmentSlots.get(class_1304.field_6169), this.equipmentSlots.get(class_1304.field_6174)),
            UI.row(this.equipmentSlots.get(class_1304.field_6172), this.equipmentSlots.get(class_1304.field_6166)),
            UI.row(this.equipmentSlots.get(class_1304.field_6173), this.equipmentSlots.get(class_1304.field_6171))
         );
      this.editor = UI.column(this.pickEdit, this.enabled, this.shadow, this.global, this.lookAt, this.transform);
      this.scrollView = UI.scrollView(3, 6, this.modelBlocksSearch, this.editor, this.bodySection, this.equipmentSection);
      this.scrollView.scroll.cancelScrolling();
      this.draggable = UISplitter.fraction("model_blocks.options", 0.2F, 0.0F, 0.5F);
      this.draggable.measure(this).fromEnd().onChange(() -> {
         this.scrollView.w(this.draggable.getValue()).resize();
         this.draggable.resize();
      });
      this.scrollView.relative(this).x(1.0F).anchorX(1.0F).w(this.draggable.getValue()).minW(120).h(1.0F);
      this.draggable.relative(this.scrollView).x(0.0F).y(0.5F).w(6).h(40).anchor(0.5F, 0.5F);
      this.fill(null, false);
      this.keys().register(Keys.MODEL_BLOCKS_TELEPORT, this::teleport);
      this.keys().register(Keys.MODEL_BLOCKS_TELEPORT_ORBIT, () -> {
         this.orbit.teleportPivotToSubject();
         UIUtils.playClick();
      }).strict().active(() -> this.modelBlock != null);
      this.add(new IUIElement[]{this.scrollView, this.draggable});
      this.onOpen(this::refreshBlocks);
      this.onAppear(this::enterEditing);
      this.onDisappear(this::leaveEditing);
      this.onClose(this::saveTouchedBlocks);
   }

   private void refreshBlocks() {
      this.updateList();
      if (this.modelBlock != null && this.modelBlock.method_11015()) {
         this.fill(null, true);
      }
   }

   private void enterEditing() {
      this.getContext().menu.main.add(this.keyDude);
      this.orbit.enabled = true;
      BBSModClient.getCameraController().add(this.orbit);
      if (this.cameraController != null) {
         BBSModClient.getCameraController().add(this.cameraController);
      }
   }

   private void leaveEditing() {
      this.keyDude.removeFromParent();
      this.gizmo.stop();
      this.orbit.enabled = false;
      BBSModClient.getCameraController().remove(this.orbit);
      if (this.cameraController != null) {
         BBSModClient.getCameraController().remove(this.cameraController);
      }
   }

   private void saveTouchedBlocks() {
      this.removeCameraController();

      for (ModelBlockEntity entity : this.toSave) {
         this.save(entity);
      }

      this.toSave.clear();
   }

   private void teleport() {
      if (this.modelBlock != null) {
         class_2338 pos = this.modelBlock.method_11016();
         PlayerUtils.teleport((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5);
         UIUtils.playClick();
      }
   }

   public ModelBlockEntity getModelBlock() {
      return this.modelBlock;
   }

   @Override
   public StencilFormFramebuffer getGizmoStencil() {
      return this.gizmoStencil;
   }

   @Override
   public Matrix4f getGizmoProjection() {
      return this.gizmoProjection;
   }

   @Override
   public Area getGizmoArea() {
      UIContext context = this.getContext();
      return context != null ? context.menu.viewport : this.area;
   }

   @Override
   public boolean startGizmo(UIContext context, int stencilIndex) {
      return this.modelBlock == null ? false : Gizmo.INSTANCE.start(stencilIndex, context.mouseX, context.mouseY, this.transform, this.buildGizmoDrag());
   }

   @Override
   public void pickGizmoForm(UIContext context, Form form, String bone) {
   }

   private GizmoDrag buildGizmoDrag() {
      if (this.modelBlock == null) {
         return null;
      } else {
         GizmoDrag drag = GizmoDrag.fromRenderedGizmo(this.gizmoCamera, this.getGizmoArea());
         Transform transform = this.modelBlock.getProperties().getTransform();
         if (drag != null && transform != null) {
            class_2338 pos = this.modelBlock.method_11016();
            drag.setJacobian(
               GizmoDrag.computeTranslateJacobian(
                  transform,
                  () -> new Vector3f(
                        (float)pos.method_10263() + 0.5F + transform.translate.x,
                        (float)pos.method_10264() + transform.translate.y,
                        (float)pos.method_10260() + 0.5F + transform.translate.z
                     )
               )
            );
            drag.setRotateAxes(GizmoDrag.computeRotateAxes(transform, () -> MatrixStackUtils.stripScale(transform.createMatrix())));
            drag.setFrameAxes(new Matrix4f().set(transform.createRotationMatrix()), new Matrix4f());
         }

         return drag;
      }
   }

   public boolean isShowingGizmo(ModelBlockEntity entity) {
      return this.modelBlock == entity && this.canShowGizmo();
   }

   private boolean canShowGizmo() {
      return this.modelBlock != null && BBSSettings.gizmos.get() && !UIBaseMenu.isHideGizmoHeld() && this.getChildren(UIFormPalette.class).isEmpty();
   }

   private void renderGizmo(WorldRenderContext context, class_243 cameraPos) {
      if (this.canShowGizmo()) {
         class_4587 stack = context.matrixStack();
         this.gizmoProjection.set(RenderSystem.getProjectionMatrix());
         this.gizmoCamera.projection.set(this.gizmoProjection);
         this.gizmoCamera.view.set(context.positionMatrix());
         this.gizmoCamera.position.set(cameraPos.field_1352, cameraPos.field_1351, cameraPos.field_1350);
         stack.method_22903();
         this.applyGizmoOrigin(stack, cameraPos);
         TransformSpace space = this.transform.getSpace();
         Gizmo.INSTANCE.reorientForSpace(stack, space == TransformSpace.PARENT ? TransformSpace.GLOBAL : space, this.gizmoCamera.view, null);
         Gizmo.INSTANCE.captureVisual(stack);
         stack.method_22909();
      }
   }

   private void applyGizmoOrigin(class_4587 stack, class_243 cameraPos) {
      class_2338 pos = this.modelBlock.method_11016();
      Transform transform = this.modelBlock.getProperties().getTransform();
      stack.method_22904(
         (double)pos.method_10263() + 0.5 + (double)transform.translate.x - cameraPos.field_1352,
         (double)((float)pos.method_10264() + transform.translate.y) - cameraPos.field_1351,
         (double)pos.method_10260() + 0.5 + (double)transform.translate.z - cameraPos.field_1350
      );
      if (this.transform.getSpace().placesOnOwnFrame()) {
         MatrixStackUtils.multiply(stack, new Matrix4f().set(transform.createRotationMatrix()));
      }
   }

   private void renderGizmoStencilInterface(UIContext context) {
      if (!this.canShowGizmo()) {
         this.gizmoStencil.clearPicking();
      } else {
         class_310 mc = class_310.method_1551();
         this.gizmoStencil.setup(Link.bbs("stencil_model_block"));
         int[] previousViewport = UIUtils.currentViewport();
         int w = mc.method_22683().method_4480();
         int h = mc.method_22683().method_4507();
         Texture texture = this.gizmoStencil.getFramebuffer().getMainTexture();
         if (texture.width != w || texture.height != h) {
            this.gizmoStencil.resize(w, h);
         }

         this.gizmoStencilMap.setup();
         context.batcher.flush();
         this.gizmoStencil.apply();
         Gizmo.INSTANCE.renderStencilInterface(context, this.gizmoProjection, this.getGizmoArea());
         this.gizmoStencil
            .pick(
               (int)mc.field_1729.method_1603(),
               (int)((double)h - mc.field_1729.method_1604()),
               Math.round((float)BBSSettings.gizmoHoverTolerance.get().intValue() * BBSModClient.getGUIScale()),
               19
            );
         this.gizmoStencil.unbind(this.gizmoStencilMap);
         mc.method_1522().method_1235(false);
         UIUtils.restoreViewport(previousViewport);
      }
   }

   private void addCameraController(UIFormPalette palette) {
      if (this.cameraController == null) {
         this.cameraController = new ImmersiveModelBlockCameraController(palette.editor.renderer, this.modelBlock);
         BBSModClient.getCameraController().add(this.cameraController);
         Transform transform = this.modelBlock.getProperties().getTransform().copy();
         transform.translate.set(0.0F, 0.0F, 0.0F);
         palette.editor.renderer.setTransform(transform.createMatrix());
      }
   }

   private void removeCameraController() {
      if (this.cameraController != null) {
         BBSModClient.getCameraController().remove(this.cameraController);
         this.cameraController = null;
      }
   }

   @Override
   public boolean needsBackground() {
      return false;
   }

   @Override
   public boolean canPause() {
      return false;
   }

   private void updateList() {
      this.modelBlocks.setBlocks(BBSRendering.capturedModelBlocks);
      this.modelBlocks.filter(this.modelBlocksSearch.search.getText());
      this.fill(this.modelBlock, true);
   }

   public void fill(ModelBlockEntity modelBlock, boolean select) {
      if (modelBlock != null) {
         this.toSave.add(modelBlock);
      }

      boolean switched = modelBlock != null && modelBlock != this.modelBlock;
      this.modelBlock = modelBlock;
      if (switched) {
         this.orbit.teleportPivotToSubject();
      }

      if (modelBlock != null) {
         this.fillData();
      }

      this.setEditorVisible(modelBlock != null);
      if (select) {
         this.modelBlocks.setCurrentScroll(modelBlock);
      }
   }

   private void setEditorVisible(boolean visible) {
      if (this.editor.isVisible() != visible) {
         this.editor.setVisible(visible);
         this.bodySection.setVisible(visible);
         this.equipmentSection.setVisible(visible);
         this.scrollView.resize();
      }
   }

   private ModelBody getBody() {
      return this.modelBlock.getProperties().getBody();
   }

   private ModelEquipment getEquipment() {
      return this.modelBlock.getProperties().getEquipment();
   }

   private void updateHitboxManualVisibility() {
      boolean manual = this.getBody().getHitboxMode() == ModelBody.HitboxMode.MANUAL;
      if (this.hitboxManual.isVisible() != manual) {
         this.hitboxManual.setVisible(manual);
         this.scrollView.resize();
      }
   }

   private void fillData() {
      ModelProperties properties = this.modelBlock.getProperties();
      this.pickEdit.setForm(properties.getForm());
      this.transform.setTransform(properties.getTransform());
      this.enabled.setValue(properties.isEnabled());
      this.shadow.setValue(properties.isShadow());
      this.global.setValue(properties.isGlobal());
      this.lookAt.setValue(properties.isLookAt());
      ModelBody body = properties.getBody();
      this.hitboxMode.setValue(body.getHitboxMode().ordinal());
      this.hitboxMinX.setValue((double)body.getHitboxMin().x);
      this.hitboxMinY.setValue((double)body.getHitboxMin().y);
      this.hitboxMinZ.setValue((double)body.getHitboxMin().z);
      this.hitboxMaxX.setValue((double)body.getHitboxMax().x);
      this.hitboxMaxY.setValue((double)body.getHitboxMax().y);
      this.hitboxMaxZ.setValue((double)body.getHitboxMax().z);
      this.solid.setValue(body.isSolid());
      this.cameraCollision.setValue(body.isCameraCollision());
      this.hardness.setValue((double)body.getHardness());
      this.lightLevel.setValue((double)body.getLightLevel());
      this.sound.setValue(body.getSound().ordinal());
      this.updateHitboxManualVisibility();
      ModelEquipment equipment = properties.getEquipment();

      for (class_1304 slot : EQUIPMENT_SLOTS) {
         this.equipmentSlots.get(slot).setStack(equipment.get(slot));
      }
   }

   private void save(ModelBlockEntity modelBlock) {
      if (modelBlock != null) {
         ClientNetwork.sendModelBlockForm(modelBlock.method_11016(), modelBlock);
      }
   }

   private boolean canOrbit() {
      return this.getChildren(UIFormPalette.class).isEmpty();
   }

   private void startOrbit(UIContext context) {
      if (this.canOrbit() && this.area.isInside(context)) {
         this.orbit.start(context);
      }
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      if (super.subMouseClicked(context)) {
         return true;
      } else if (this.canShowGizmo() && this.gizmo.mouseClickedHandle(context)) {
         return true;
      } else {
         boolean sphereHovered = this.canShowGizmo() && this.gizmo.isSphereHovered();
         if (this.hovered != null && context.mouseButton == 0 && BBSSettings.clickModelBlocks.get() && !sphereHovered) {
            this.fill(this.hovered, true);
            this.startOrbit(context);
            return false;
         } else if (this.canShowGizmo() && this.gizmo.mouseClickedSphere(context)) {
            return true;
         } else {
            this.startOrbit(context);
            return false;
         }
      }
   }

   @Override
   protected boolean subMouseScrolled(UIContext context) {
      return this.canOrbit() && this.area.isInside(context) && this.orbit.zoom(context.mouseWheel) ? true : super.subMouseScrolled(context);
   }

   @Override
   protected boolean subMouseReleased(UIContext context) {
      boolean consumed = this.canShowGizmo() && this.gizmo.mouseReleased(context);
      this.gizmo.stop();
      this.orbit.stop();
      return super.subMouseReleased(context) || consumed;
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      return this.canOrbit() && this.orbit.keyPressed(context, this.area) ? true : super.subKeyPressed(context);
   }

   @Override
   public void render(UIContext context) {
      if (this.canOrbit()) {
         this.orbit.handleOrbiting(context);
         this.orbit.update(context);
      }

      this.renderGizmoStencilInterface(context);
      if (this.canShowGizmo()) {
         this.gizmo.renderGizmo(context);
         this.gizmo.update(context);
      }

      String label = UIKeys.FILM_CONTROLLER_SPEED.format(this.dashboard.orbit.speed.getValue()).get();
      FontRenderer font = context.batcher.getFont();
      int w = font.getWidth(label);
      int x = (this.scrollView.isVisible() ? this.scrollView.area.x : this.area.ex()) - w - 5;
      int y = this.area.ey() - font.getHeight() - 5;
      context.batcher.textCard(label, (float)x, (float)y, -1, -2013265920);
      if (this.scrollView.isVisible()) {
         this.scrollView.area.render(context.batcher, BBSSettings.deepSurface());
      }

      BBSSettings.lightInputs = true;

      try {
         super.render(context);
      } finally {
         BBSSettings.lightInputs = false;
      }

      this.renderGizmoHover(context);
      if (this.canShowGizmo()) {
         this.gizmo.renderSphereHighlight(context);
         this.gizmo.renderReadout(context);
      }
   }

   private void renderGizmoHover(UIContext context) {
      if (this.canShowGizmo() && this.gizmoStencil.hasPicked()) {
         Texture texture = this.gizmoStencil.getFramebuffer().getMainTexture();
         int w = texture.width;
         int h = texture.height;
         class_5944 previewProgram = BBSShaders.getPickerPreviewProgram();
         class_284 target = previewProgram.method_34582("Target");
         if (target != null) {
            target.method_35649(this.gizmoStencil.getIndex());
         }

         class_284 highlight = previewProgram.method_34582("HighlightColor");
         if (highlight != null) {
            int color = BBSSettings.stencilHighlightColor.get();
            highlight.method_35657(Colors.getR(color), Colors.getG(color), Colors.getB(color), Colors.getA(color));
         }

         RenderSystem.enableBlend();
         context.batcher
            .texturedBox(
               BBSShaders::getPickerPreviewProgram,
               texture.id,
               -1,
               0.0F,
               0.0F,
               (float)context.menu.width,
               (float)context.menu.height,
               0.0F,
               (float)h,
               (float)w,
               0.0F,
               w,
               h
            );
      }
   }

   @Override
   public void renderInWorld(WorldRenderContext context) {
      super.renderInWorld(context);
      class_4184 camera = context.camera();
      class_243 pos = camera.method_19326();
      class_310 mc = class_310.method_1551();
      double x = mc.field_1729.method_1603();
      double y = mc.field_1729.method_1604();
      this.mouseDirection
         .set(
            CameraUtils.getMouseDirection(
               RenderSystem.getProjectionMatrix(),
               context.positionMatrix(),
               (int)x,
               (int)y,
               0,
               0,
               mc.method_22683().method_4480(),
               mc.method_22683().method_4507()
            )
         );
      this.hovered = this.getClosestObject(new Vector3d(pos.field_1352, pos.field_1351, pos.field_1350), this.mouseDirection);
      RenderSystem.enableDepthTest();

      for (ModelBlockEntity entity : this.modelBlocks.getList()) {
         class_2338 blockPos = entity.method_11016();
         if (!this.isEditing(entity)) {
            context.matrixStack().method_22903();
            context.matrixStack()
               .method_22904(
                  (double)blockPos.method_10263() - pos.field_1352,
                  (double)blockPos.method_10264() - pos.field_1351,
                  (double)blockPos.method_10260() - pos.field_1350
               );
            class_238 box = entity.getShape().method_1107();
            if (this.hovered != entity && entity != this.modelBlock) {
               Draw.renderBox(
                  context.matrixStack(),
                  box.field_1323,
                  box.field_1322,
                  box.field_1321,
                  box.field_1320 - box.field_1323,
                  box.field_1325 - box.field_1322,
                  box.field_1324 - box.field_1321
               );
            } else {
               Draw.renderBox(
                  context.matrixStack(),
                  box.field_1323,
                  box.field_1322,
                  box.field_1321,
                  box.field_1320 - box.field_1323,
                  box.field_1325 - box.field_1322,
                  box.field_1324 - box.field_1321,
                  0.0F,
                  0.5F,
                  1.0F
               );
            }

            context.matrixStack().method_22909();
         }
      }

      RenderSystem.disableDepthTest();
      this.renderGizmo(context, pos);
   }

   private ModelBlockEntity getClosestObject(Vector3d finalPosition, Vector3f mouseDirection) {
      ModelBlockEntity closest = null;

      for (ModelBlockEntity object : this.modelBlocks.getList()) {
         AABB aabb = this.getHitbox(object);
         if (aabb.intersectsRay(finalPosition, mouseDirection)) {
            if (closest == null) {
               closest = object;
            } else {
               AABB aabb2 = this.getHitbox(closest);
               if (finalPosition.distanceSquared(aabb.x, aabb.y, aabb.z) < finalPosition.distanceSquared(aabb2.x, aabb2.y, aabb2.z)) {
                  closest = object;
               }
            }
         }
      }

      return closest;
   }

   private AABB getHitbox(ModelBlockEntity closest) {
      class_2338 pos = closest.method_11016();
      class_238 box = closest.getShape().method_1107();
      return new AABB(
         (double)pos.method_10263() + box.field_1323,
         (double)pos.method_10264() + box.field_1322,
         (double)pos.method_10260() + box.field_1321,
         box.field_1320 - box.field_1323,
         box.field_1325 - box.field_1322,
         box.field_1324 - box.field_1321
      );
   }

   public boolean isEditing(ModelBlockEntity entity) {
      if (this.modelBlock == entity) {
         List<UIFormPalette> children = this.getChildren(UIFormPalette.class);
         if (!children.isEmpty()) {
            return children.get(0).editor.isEditing();
         }
      }

      return false;
   }
}
