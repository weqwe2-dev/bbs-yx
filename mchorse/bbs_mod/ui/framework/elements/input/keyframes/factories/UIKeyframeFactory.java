package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.context.UIInterpolationContextMenu;
import mchorse.bbs_mod.ui.framework.elements.events.UITrackpadDragEndEvent;
import mchorse.bbs_mod.ui.framework.elements.events.UITrackpadDragStartEvent;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.IUIKeyframeGraph;
import mchorse.bbs_mod.ui.framework.elements.utils.ScrollMemory;
import mchorse.bbs_mod.ui.framework.tooltips.InterpolationTooltip;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.interps.Interpolation;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIKeyframeFactory<T> extends UIElement {
   private static final Map<IKeyframeFactory, UIKeyframeFactory.IUIKeyframeFactoryFactory> FACTORIES = new HashMap<>();
   private static final Map<String, UIKeyframeFactory.IUIKeyframeFactoryFactory> PROPERTIES = new HashMap<>();
   private static final ScrollMemory<IKeyframeFactory> SCROLLS = new ScrollMemory<>();
   public UIScrollView scroll;
   public UITrackpad tick;
   public UITrackpad duration;
   public UITrackpad motionShift;
   private boolean draggingMotionShift;
   public UIIcon interp;
   protected Keyframe<T> keyframe;
   protected UIKeyframes editor;

   public static void setup() {
      register(KeyframeFactories.ANCHOR, UIAnchorKeyframeFactory::new);
      register(KeyframeFactories.BOOLEAN, UIBooleanKeyframeFactory::new);
      register(KeyframeFactories.COLOR, UIColorKeyframeFactory::new);
      register(KeyframeFactories.FLOAT, UIFloatKeyframeFactory::new);
      register(KeyframeFactories.DOUBLE, UIDoubleKeyframeFactory::new);
      register(KeyframeFactories.INTEGER, UIIntegerKeyframeFactory::new);
      register(KeyframeFactories.LINK, UILinkKeyframeFactory::new);
      register(KeyframeFactories.POSE, UIPoseKeyframeFactory::new);
      register(KeyframeFactories.IK, UIIKKeyframeFactory::new);
      register(KeyframeFactories.PHYSICS, UIPhysicsKeyframeFactory::new);
      register(KeyframeFactories.WIND, UIWindKeyframeFactory::new);
      register(KeyframeFactories.POSE_TRANSFORM, UIPoseTransformKeyframeFactory::new);
      register(KeyframeFactories.BONE_CONSTRAINT, UIBoneConstraintKeyframeFactory::new);
      register(KeyframeFactories.STRING, UIStringKeyframeFactory::new);
      register(KeyframeFactories.TRANSFORM, UITransformKeyframeFactory::new);
      register(KeyframeFactories.VECTOR4F, UIVector4fKeyframeFactory::new);
      register(KeyframeFactories.BLOCK_STATE, UIBlockStateKeyframeFactory::new);
      register(KeyframeFactories.ITEM_STACK, UIItemStackKeyframeFactory::new);
      register(KeyframeFactories.ACTIONS_CONFIG, UIActionsConfigKeyframeFactory::new);
      register(KeyframeFactories.SHAPE_KEYS, UIShapeKeysKeyframeFactory::new);
      register(KeyframeFactories.PARTICLE_SETTINGS, UIParticleSettingsKeyframeFactory::new);
      registerProperty("model", UIModelKeyframeFactory::new);
   }

   public static <T> void register(IKeyframeFactory<T> clazz, UIKeyframeFactory.IUIKeyframeFactoryFactory<T> factory) {
      FACTORIES.put(clazz, factory);
   }

   public static <T> void registerProperty(String property, UIKeyframeFactory.IUIKeyframeFactoryFactory<T> factory) {
      PROPERTIES.put(property, factory);
   }

   public static void saveScroll(UIKeyframeFactory editor) {
      if (editor != null) {
         SCROLLS.save(editor.keyframe.getFactory(), editor.scroll);
      }
   }

   public void restoreScroll() {
      SCROLLS.restore(this.keyframe.getFactory(), this.scroll);
   }

   public static <T> UIKeyframeFactory createPanel(Keyframe<T> keyframe, UIKeyframes editor) {
      UIKeyframeFactory.IUIKeyframeFactoryFactory<T> factory = getPropertyFactory(keyframe, editor);
      if (factory == null) {
         factory = FACTORIES.get(keyframe.getFactory());
      }

      return factory == null ? null : factory.create(keyframe, editor);
   }

   private static <T> UIKeyframeFactory.IUIKeyframeFactoryFactory<T> getPropertyFactory(Keyframe<T> keyframe, UIKeyframes editor) {
      IUIKeyframeGraph graph = editor == null ? null : editor.getGraph();
      UIKeyframeSheet sheet = graph == null ? null : graph.getSheet(keyframe);
      return sheet != null && sheet.property != null && !sheet.isBoneTrack ? PROPERTIES.get(StringUtils.fileName(sheet.channel.getId())) : null;
   }

   public UIKeyframeFactory(Keyframe<T> keyframe, UIKeyframes editor) {
      this.keyframe = keyframe;
      this.editor = editor;
      this.scroll = UI.scrollView(3, Math.max(6, 4));
      this.scroll.scroll.cancelScrolling();
      this.scroll.full(this);
      this.tick = new UITrackpad(this::setTick);
      this.tick.tooltip(UIKeys.KEYFRAMES_TICK);
      this.tick.getEvents().register(UITrackpadDragStartEvent.class, e -> this.editor.cacheKeyframes());
      this.tick.getEvents().register(UITrackpadDragEndEvent.class, e -> this.editor.submitKeyframes());
      this.duration = new UITrackpad(v -> this.setDuration(v.floatValue()));
      this.duration.limit(0.0, Float.MAX_VALUE).tooltip(UIKeys.KEYFRAMES_FORCED_DURATION);
      this.interp = new UIIcon(Icons.GRAPH, b -> {
         Interpolation interp = this.keyframe.getInterpolation();
         UIInterpolationContextMenu menu = new UIInterpolationContextMenu(interp);
         this.getContext().replaceContextMenu(menu.callback(() -> this.editor.getGraph().setInterpolation(interp)));
      });
      this.interp.wh(16, 16);
      this.interp.tooltip(new InterpolationTooltip(0.0F, 0.5F, () -> this.keyframe.getInterpolation()));
      this.interp.keys().register(Keys.KEYFRAMES_INTERP, this.interp::clickItself).category(UIKeys.KEYFRAMES_KEYS_CATEGORY);
      this.motionShift = new UITrackpad(v -> this.editor.getGraph().setMotionShift(v.floatValue() / 100.0F, !this.draggingMotionShift));
      this.motionShift.limit(-49.0, 49.0).tooltip(UIKeys.KEYFRAMES_MOTION_SHIFT);
      this.motionShift.getEvents().register(UITrackpadDragStartEvent.class, e -> {
         this.draggingMotionShift = true;
         this.editor.cacheKeyframes();
      });
      this.motionShift.getEvents().register(UITrackpadDragEndEvent.class, e -> {
         this.draggingMotionShift = false;
         this.editor.submitKeyframes();
         this.editor.getGraph().pickSelected();
      });
      this.motionShift.setValue((double)(keyframe.getMotionShift() * 100.0F));
      this.motionShift.setEnabled(keyframe.supportsMotionShift());
      this.scroll.add(UI.row(3, 0, 0, this.interp, this.tick, this.duration, this.motionShift));
      this.add(this.scroll);
      this.tick.setValue(TimeUtils.toTime((double)keyframe.getTick()));
      this.duration.setValue(TimeUtils.toTime((double)keyframe.getDuration()));
   }

   public Keyframe<T> getKeyframe() {
      return this.keyframe;
   }

   public Keyframe<T> getEditTarget() {
      return this.editor.getGraph().getEditTarget(this.keyframe);
   }

   protected boolean followsPlayhead() {
      return this.editor.getGraph().getAutoKeyframeTick() != null;
   }

   protected T getDisplayValue() {
      IUIKeyframeGraph graph = this.editor.getGraph();
      Float tick = graph.getAutoKeyframeTick();
      UIKeyframeSheet sheet = tick == null ? null : graph.getSheet(this.keyframe);
      if (sheet != null && !sheet.channel.isEmpty()) {
         T value = (T)sheet.channel.interpolate(tick);
         return value == null ? this.keyframe.getValue() : value;
      } else {
         return this.keyframe.getValue();
      }
   }

   public void setTick(double tick) {
      double time = BBSSettings.editorSnapToTicks.get() ? TimeUtils.fromTime(tick) : (BBSSettings.editorSeconds.get() ? tick * 20.0 : tick);
      this.editor.getGraph().setTick((float)time, false);
   }

   public void setDuration(float value) {
      this.editor.getGraph().setDuration(value);
   }

   public void setValue(Object value) {
      this.editor.getGraph().setValue(value, true, true);
   }

   public void update() {
      this.tick.setValue(TimeUtils.toTime((double)this.keyframe.getTick()));
      this.motionShift.setValue((double)(this.keyframe.getMotionShift() * 100.0F));
      this.motionShift.setEnabled(this.keyframe.supportsMotionShift());
   }

   @Environment(EnvType.CLIENT)
   public interface IUIKeyframeFactoryFactory<T> {
      UIKeyframeFactory<T> create(Keyframe<T> var1, UIKeyframes var2);
   }
}
